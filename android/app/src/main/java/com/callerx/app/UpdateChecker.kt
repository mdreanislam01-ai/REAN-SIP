package com.callerx.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.app.PendingIntent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * In-app updater.
 *
 * Checks the public GitHub release feed for a newer `callerx-vX.Y.Z` release, downloads the APK
 * that matches the phone's ABI, makes sure it is signed with the same key as the installed app and
 * hands it to the Android package installer. Android always asks the owner to confirm the install
 * for a sideloaded APK — that last tap cannot be removed by an app without a system/Play signature.
 */
/** Last installer result, so the UI can say what happened. */
object UpdateInstallState {
    @Volatile var lastStatus: String = ""
}

data class UpdateInfo(
    val version: String,
    val tag: String,
    val notes: String,
    val apkUrl: String,
    val apkName: String,
    val apkSize: Long,
    val pageUrl: String
)

object UpdateChecker {

    private const val REPO = "mdreanislam01-ai/REAN-SIP"
    private const val API_LATEST = "https://api.github.com/repos/$REPO/releases/latest"
    private const val TAG_PREFIX = "callerx-v"
    // Persistent CI debug signing certificate SHA-256 (used from v1.5.41 onward so all future in-app updates share one key)
    private const val PERSISTENT_DEBUG_SHA256 = "77f1262ee172b51f1c55415d8ca4e491b3009c637deea3bca22016c16e808f0b"

    /** Why the last check came back empty ("api 403", "offline", ...). Empty when a check worked. */
    @Volatile
    var lastError: String = ""
        internal set

    fun currentVersion(context: Context): String = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"
    } catch (_: Exception) { "0" }

    fun currentVersionCode(context: Context): Long = try {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (Build.VERSION.SDK_INT >= 28) info.longVersionCode
        else @Suppress("DEPRECATION") info.versionCode.toLong()
    } catch (_: Exception) { 0L }

    /** Compares dotted versions: "1.5.9" < "1.5.10". */
    fun isNewer(candidate: String, current: String): Boolean {
        val a = candidate.trim().removePrefix(TAG_PREFIX).split('.', '-', '+')
        val b = current.trim().split('.', '-', '+')
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrNull(i)?.filter { it.isDigit() }?.toIntOrNull() ?: 0
            val y = b.getOrNull(i)?.filter { it.isDigit() }?.toIntOrNull() ?: 0
            if (x != y) return x > y
        }
        return false
    }

    private fun http(url: String, timeoutMs: Int = 15000): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = timeoutMs
        conn.readTimeout = timeoutMs
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "CallerX-Android")
        return conn
    }

    /**
     * Returns the newest release when it is newer than the installed build, otherwise null.
     *
     * Detection has two independent sources because `api.github.com` is rate limited (60/hour per
     * IP) and is blocked outright on some mobile networks - when that happened the app silently
     * reported "you are on the newest version" and the in-app updater looked dead:
     *   1. the JSON API (gives exact asset names and sizes),
     *   2. the plain `github.com/.../releases/latest` redirect (one request, no API quota) whose
     *      tag then maps to the deterministic asset names produced by the CI workflow.
     */
    fun check(context: Context): UpdateInfo? {
        val current = currentVersion(context)
        try {
            val viaApi = apiRelease(current)
            if (viaApi != null) { lastError = ""; return viaApi }
            if (lastError.isEmpty()) return null          /* API answered: nothing newer */
        } catch (e: Exception) {
            lastError = "api: ${e.javaClass.simpleName}"
        }
        val apiError = lastError
        val fallback = try {
            val tag = tagFromRedirect() ?: return null
            if (!tag.startsWith(TAG_PREFIX)) return null
            val version = tag.removePrefix(TAG_PREFIX)
            if (!isNewer(version, current)) return null
            val arm64 = Build.SUPPORTED_ABIS.any { it.lowercase().contains("arm64") }
            val asset = if (arm64) "CallerX-v$version-arm64-v8a.apk" else "CallerX-v$version.apk"
            lastError = ""
            UpdateInfo(
                version = version,
                tag = tag,
                notes = "",
                apkUrl = "https://github.com/$REPO/releases/download/$tag/$asset",
                apkName = asset,
                apkSize = 0L,
                pageUrl = "https://github.com/$REPO/releases/tag/$tag"
            )
        } catch (e: Exception) {
            if (lastError.isEmpty()) lastError = "github: ${e.javaClass.simpleName}"
            null
        }
        if (fallback == null && lastError.isEmpty() && apiError.isNotEmpty()) lastError = apiError
        return fallback
    }

    /** JSON API path. Leaves [lastError] set when the API itself refused the request. */
    private fun apiRelease(current: String): UpdateInfo? {
        var conn: HttpURLConnection? = null
        try {
            conn = http(API_LATEST)
            if (conn.responseCode != 200) {
                lastError = "api ${conn.responseCode}"
                return null
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(body)
            val tag = root.optString("tag_name")
            if (!tag.startsWith(TAG_PREFIX)) {
                lastError = ""
                return null
            }
            val version = tag.removePrefix(TAG_PREFIX)
            if (!isNewer(version, current)) {
                lastError = ""
                return null
            }
            val assets = root.optJSONArray("assets")
            val abis = Build.SUPPORTED_ABIS.map { it.lowercase() }
            val wantArm64 = abis.any { it.contains("arm64") }
            fun find(predicate: (String) -> Boolean): JSONObject? {
                if (assets == null) return null
                for (i in 0 until assets.length()) {
                    val o = assets.optJSONObject(i) ?: continue
                    if (predicate(o.optString("name"))) return o
                }
                return null
            }
            /* Exact CI names first: the universal APK is CallerX-vX.Y.Z.apk, the 64-bit one adds
               -arm64-v8a. Never hand a 32-bit phone the arm64-only file (or vice versa) — the
               installer would reject it even though a compatible APK sits in the same release. */
            val asset = (if (wantArm64) {
                find { n -> n == "CallerX-v$version-arm64-v8a.apk" }
                    ?: find { n -> n == "CallerX-v$version.apk" }
                    ?: find { n -> n.contains("arm64-v8a") && n.endsWith(".apk") }
                    ?: find { n -> n.endsWith(".apk") && !n.contains("armeabi") }
            } else {
                find { n -> n == "CallerX-v$version.apk" }
                    ?: find { n -> n.endsWith(".apk") && !n.contains("arm64") }
            }) ?: run {
                    /* release exists but has no asset yet (CI still uploading): keep the tag */
                    val name = if (wantArm64) "CallerX-v$version-arm64-v8a.apk" else "CallerX-v$version.apk"
                    return UpdateInfo(
                        version, tag, root.optString("body").take(1500),
                        "https://github.com/$REPO/releases/download/$tag/$name", name, 0L,
                        root.optString("html_url")
                    )
                }
            return UpdateInfo(
                version = version,
                tag = tag,
                notes = root.optString("body").take(1500),
                apkUrl = asset.optString("browser_download_url"),
                apkName = asset.optString("name"),
                apkSize = asset.optLong("size"),
                pageUrl = root.optString("html_url")
            )
        } finally {
            try { conn?.disconnect() } catch (_: Exception) { }
        }
    }

    /** Tag of the newest release, read from the redirect of /releases/latest (no API quota). */
    private fun tagFromRedirect(): String? {
        val conn = URL("https://github.com/$REPO/releases/latest").openConnection() as HttpURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 12000
            conn.readTimeout = 12000
            conn.setRequestProperty("User-Agent", "CallerX-Android")
            conn.setRequestProperty("Accept", "text/html")
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location") ?: return null
                val mark = "/releases/tag/"
                val at = location.indexOf(mark)
                if (at >= 0) return location.substring(at + mark.length).trim('/').substringBefore('?')
            }
            if (code != 200) lastError = "github $code"
            return null
        } finally {
            try { conn.disconnect() } catch (_: Exception) { }
        }
    }

    fun updateDir(context: Context): File = File(context.filesDir, "updates").apply { mkdirs() }

    /** Downloads the APK and reports 0f..1f progress (or -1f when the size is unknown). */
    fun download(context: Context, info: UpdateInfo, onProgress: (Float) -> Unit): File {
        val target = File(updateDir(context), "callerx-${info.version}.apk")
        if (target.exists() && target.length() > 1_000_000L &&
            (info.apkSize <= 0L || target.length() == info.apkSize)) { onProgress(1f); return target }
        val tmp = File(target.absolutePath + ".part")
        var conn: HttpURLConnection? = null
        try {
            conn = http(info.apkUrl, 30000)
            conn.connectTimeout = 20000
            if (conn.responseCode !in 200..299) throw IllegalStateException("Download failed (HTTP ${conn.responseCode})")
            val total = if (info.apkSize > 0) info.apkSize else conn.contentLengthLong
            var done = 0L
            conn.inputStream.use { input ->
                tmp.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        done += read
                        if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
            if (info.apkSize > 0 && tmp.length() != info.apkSize) throw IllegalStateException("Download incomplete (${tmp.length()} of ${info.apkSize} bytes)")
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) throw IllegalStateException("Could not store the downloaded file")
            onProgress(1f)
            return target
        } finally {
            try { conn?.disconnect() } catch (_: Exception) { }
            if (tmp.exists() && !target.exists()) tmp.delete()
        }
    }

    private fun signingDigest(context: Context, apk: File?): ByteArray? = try {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES
        val info = if (apk == null) pm.getPackageInfo(context.packageName, flags)
        else pm.getPackageArchiveInfo(apk.absolutePath, flags) ?: return null
        val cert = if (Build.VERSION.SDK_INT >= 28) info.signingInfo?.apkContentsSigners?.firstOrNull()
        else @Suppress("DEPRECATION") info.signatures?.firstOrNull()
        cert?.toByteArray()?.let { MessageDigest.getInstance("SHA-256").digest(it) }
    } catch (_: Exception) { null }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    /** SHA-256 published next to the APK by the release workflow, or null for older releases that have none. */
    private fun publishedSha256(info: UpdateInfo): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = http(info.apkUrl + ".sha256", 10000)
            if (conn.responseCode != 200) return null
            val text = conn.inputStream.bufferedReader().use { it.readText() }.trim()
            Regex("(?i)\\b[0-9a-f]{64}\\b").find(text)?.value?.lowercase()
        } catch (_: Exception) { null } finally {
            try { conn?.disconnect() } catch (_: Exception) { }
        }
    }

    private fun fileSha256(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) { val n = input.read(buf); if (n <= 0) break; md.update(buf, 0, n) }
        }
        return md.digest().toHex()
    }

    /** Rejects anything that is not our own package, not newer, or signed with another key. */
    fun verify(context: Context, apk: File, info: UpdateInfo): String? {
        if (!apk.exists() || apk.length() < 1024 * 1024) return "The downloaded file looks incomplete."
        val expected = publishedSha256(info)
        if (expected != null && !fileSha256(apk).equals(expected, ignoreCase = true)) {
            try { apk.delete() } catch (_: Exception) { }
            return "The downloaded file does not match the checksum published with the release, so it was deleted. Try again."
        }
        val archive = try {
            context.packageManager.getPackageArchiveInfo(apk.absolutePath, 0)
        } catch (_: Exception) { null } ?: return "The downloaded file is not a valid APK."
        if (archive.packageName != context.packageName) return "The downloaded APK belongs to another app."
        val newVersion = archive.versionName ?: ""
        if (!isNewer(newVersion, currentVersion(context))) return "The downloaded APK is not newer than the installed app."
        val installed = signingDigest(context, null) ?: return "Could not read this app's signing certificate."
        val downloaded = signingDigest(context, apk) ?: return "Could not read the downloaded APK's signature."
        if (!installed.contentEquals(downloaded)) {
            if (downloaded.toHex().equals(PERSISTENT_DEBUG_SHA256, ignoreCase = true)) {
                return "KEY_MIGRATION:This build (v${currentVersion(context)}) used an older temporary CI key. Android requires a one-time reinstall of v${info.version} (tap Release page or install from Downloads after backing up) — after that, all future in-app updates install directly."
            }
            return "Signature mismatch — the download was not signed by CallerX's key, so it was blocked."
        }
        return null
    }

    fun canInstall(context: Context): Boolean = try {
        if (Build.VERSION.SDK_INT >= 26) context.packageManager.canRequestPackageInstalls() else true
    } catch (_: Exception) { true }

    fun installPermissionIntent(context: Context): Intent = Intent(
        android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
        android.net.Uri.parse("package:${context.packageName}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /**
     * Installs through a PackageInstaller session - the supported path on Android 12+ and the
     * only one that reliably shows the system installer on 14/15/16. Returns false when the
     * session could not be created (the caller then falls back to the classic intent).
     */
    @Volatile private var sessionToAbandon = -1

    fun installViaSession(context: Context, apk: File): Boolean {
        return try {
            val pm = context.packageManager
            val installer = pm.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(context.packageName)
                try { setInstallLocation(PackageInfo.INSTALL_LOCATION_AUTO) } catch (_: Exception) { }
            }
            val sessionId = installer.createSession(params)
            sessionToAbandon = sessionId
            installer.openSession(sessionId).use { session ->
                apk.inputStream().use { input ->
                    session.openWrite("callerx.apk", 0, apk.length()).use { out ->
                        input.copyTo(out, 128 * 1024)
                        session.fsync(out)
                    }
                }
                val callback = Intent(context, UpdateInstallReceiver::class.java)
                    .putExtra(PackageInstaller.EXTRA_SESSION_ID, sessionId)
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
                val pending = PendingIntent.getBroadcast(context, sessionId, callback, flags)
                session.commit(pending.intentSender)
            }
            sessionToAbandon = -1
            true
        } catch (e: Exception) {
            try { if (sessionToAbandon >= 0) context.packageManager.packageInstaller.abandonSession(sessionToAbandon) } catch (_: Exception) { }
            sessionToAbandon = -1
            UpdateInstallState.lastStatus = "session: ${e.message ?: "failed"}"
            false
        }
    }

    fun installIntent(context: Context, apk: File): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", apk)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /** Cleans old downloads, keeping the newest one only. */
    fun prune(context: Context) {
        try {
            val dir = updateDir(context)
            val files = dir.listFiles()?.filter { it.extension == "apk" }?.sortedByDescending { it.lastModified() } ?: return
            files.drop(1).forEach { it.delete() }
            dir.listFiles()?.filter { it.name.endsWith(".part") }?.forEach { it.delete() }
        } catch (_: Exception) { }
    }
}

/**
 * Hands-free updater used by the always-running keep-alive service and by MainActivity.
 *
 * Every 30 minutes (and on app open) a newer release is detected, downloaded and verified
 * (published SHA-256 + signing certificate). Installation then needs no navigation:
 *  - rooted phone: `su -c pm install -r` installs it completely in the background, no taps;
 *  - normal phone: the verified APK is kept and the system installer is opened automatically
 *    as soon as the app is in front - only Android's own "Install" confirmation is left,
 *    which no sideloaded app is allowed to skip.
 */
object AutoUpdate {
    private val lock = Any()
    @Volatile private var downloading = false
    private const val BG_INTERVAL_MS = 30L * 60 * 1000
    private const val RETRY_GAP_MS = 3L * 60 * 1000
    private const val NOTIF_ID = 7401

    private fun sp(c: Context) = c.getSharedPreferences("callerx", Context.MODE_PRIVATE)

    fun enabled(c: Context): Boolean = try { sp(c).getBoolean("setting:autoUpdate", true) } catch (_: Throwable) { true }

    /** One download at a time across the keep-alive service and the Activity. */
    fun begin(): Boolean = synchronized(lock) { if (downloading) false else { downloading = true; true } }
    fun end() { synchronized(lock) { downloading = false } }

    fun rememberReady(c: Context, apk: File, version: String) {
        try { sp(c).edit().putString("update:readyApk", apk.absolutePath).putString("update:readyVersion", version).apply() } catch (_: Throwable) { }
    }

    fun forgetReady(c: Context) {
        try { sp(c).edit().remove("update:readyApk").remove("update:readyVersion").apply() } catch (_: Throwable) { }
    }

    /** Called about once a minute by SipKeepAliveService. Almost free when nothing is due. */
    fun tick(context: Context) {
        try {
            val c = context.applicationContext
            if (!enabled(c)) return
            val prefs = sp(c)
            val now = System.currentTimeMillis()
            if (now - prefs.getLong("update:lastBgCheck", 0L) < BG_INTERVAL_MS) return
            if (now - prefs.getLong("update:lastBgTry", 0L) < RETRY_GAP_MS) return
            if (SipEngine.callActive) return            /* never compete with a live call */
            if (!begin()) return
            prefs.edit().putLong("update:lastBgTry", now).apply()
            Thread({
                try {
                    val info = UpdateChecker.check(c)
                    if (info == null) {
                        if (UpdateChecker.lastError.isBlank()) {
                            prefs.edit().putLong("update:lastBgCheck", System.currentTimeMillis()).apply()
                        }
                        return@Thread
                    }
                    val file = UpdateChecker.download(c, info) { }
                    val problem = UpdateChecker.verify(c, file, info)
                    if (problem != null) {
                        UpdateChecker.lastError = problem
                        /* v1.5.118 — the app must tell the owner why the update did not land:
                           silently sitting on the old version is how an auto-updater reads as
                           "broken". A short notification with the reason is the honest signal. */
                        notifyFailure(c, info, problem)
                        return@Thread
                    }
                    rememberReady(c, file, info.version)
                    try { UpdateChecker.prune(c) } catch (_: Throwable) { }
                    prefs.edit().putLong("update:lastBgCheck", System.currentTimeMillis()).apply()
                    /* Rooted phones update silently; the process is replaced on success. */
                    if (rootInstall(c, file)) return@Thread
                    notifyReady(c, info)
                } catch (e: Throwable) {
                    UpdateChecker.lastError = "bg: ${e.message ?: e.javaClass.simpleName}"
                } finally { end() }
            }, "callerx-auto-update").start()
        } catch (_: Throwable) { }
    }

    private fun suCandidates(): List<String> = listOf(
        "/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su",
        "/debug_ramdisk/su", "/data/adb/ksu/bin/su", "/data/adb/ap/bin/su"
    )

    /**
     * Silent install on a rooted phone through `pm install -r`. Returns true only when the
     * package manager reported Success. On an unrooted phone this returns false almost at
     * once and the normal system installer is used instead.
     */
    fun rootInstall(context: Context, file: File): Boolean {
        try {
            val su = suCandidates().firstOrNull { File(it).exists() } ?: return false
            val quoted = "'" + file.absolutePath.replace("'", "'\\''") + "'"
            val proc = ProcessBuilder(su, "-c", "pm install -r $quoted").redirectErrorStream(true).start()
            val out = StringBuilder()
            val reader = Thread {
                try {
                    proc.inputStream.bufferedReader().use { r ->
                        r.forEachLine { line -> if (out.length < 2000) out.append(line).append('\n') }
                    }
                } catch (_: Throwable) { }
            }
            reader.isDaemon = true
            reader.start()
            val done = try { proc.waitFor(90, TimeUnit.SECONDS) } catch (_: Throwable) { false }
            if (!done) { try { proc.destroyForcibly() } catch (_: Throwable) { }; return false }
            val text = out.toString()
            val ok = proc.exitValue() == 0 && text.contains("Success", ignoreCase = true)
            if (ok) {
                forgetReady(context)
                UpdateInstallState.lastStatus = "installed"
            } else {
                UpdateChecker.lastError = "root: " + text.trim().take(160)
            }
            return ok
        } catch (_: Throwable) { return false }
    }

    /** Posts a short, honest “update did not land” notification with the reason. */
    private fun notifyFailure(c: Context, info: UpdateInfo, reason: String) {
        try {
            if (Build.VERSION.SDK_INT >= 33 &&
                c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm.getNotificationChannel("callerx_update") == null) {
                nm.createNotificationChannel(NotificationChannel("callerx_update", "App updates", NotificationManager.IMPORTANCE_HIGH))
            }
            val open = Intent(c, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            val pi = PendingIntent.getActivity(
                c, 7300, open,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            val notif = androidx.core.app.NotificationCompat.Builder(c, "callerx_update")
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("CallerX v${info.version} update could not be downloaded")
                .setContentText("${reason.take(160)}")
                .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(
                    "CallerX v${info.version} is available but the download/verify did not finish: ${reason.take(400)}. Open CallerX and tap Updates to retry. Your SIP accounts, recordings and settings are untouched."
                ))
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            nm.notify(7300, notif)
        } catch (_: Throwable) { }
    }

    private fun notifyReady(c: Context, info: UpdateInfo) {
        try {
            if (Build.VERSION.SDK_INT >= 33 &&
                c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm.getNotificationChannel("callerx_update") == null) {
                nm.createNotificationChannel(NotificationChannel("callerx_update", "App updates", NotificationManager.IMPORTANCE_HIGH))
            }
            val apk = File(UpdateChecker.updateDir(c), "callerx-${info.version}.apk")
            val open = Intent(c, MainActivity::class.java)
                .putExtra("installApk", apk.absolutePath)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            val pi = PendingIntent.getActivity(
                c, 7301, open,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            val notif = NotificationCompat.Builder(c, "callerx_update")
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("CallerX v${info.version} is ready")
                .setContentText("Downloaded in the background — tap to finish the update.")
                .setStyle(NotificationCompat.BigTextStyle().bigText(
                    "CallerX v${info.version} was downloaded and verified in the background. Tap to open CallerX and the Android installer opens by itself; accounts, recordings and settings stay untouched."
                ))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            nm.notify(NOTIF_ID, notif)
        } catch (_: Throwable) { }
    }
}
