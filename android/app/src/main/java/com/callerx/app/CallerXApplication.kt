package com.callerx.app

import android.app.Application
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.DateFormat
import java.util.Date

/**
 * Installs an uncaught-exception handler so a crash leaves a readable log inside
 * the app (files/crash-log.txt). The log can be shared from Settings → Send crash log,
 * which keeps debugging possible without any crash-reporting service or account.
 *
 * The log is APPENDED to (the previous one was overwritten on every crash, so the
 * interesting first report was lost as soon as the app was reopened and crashed again).
 * It is trimmed from the top when it grows past 256 KB.
 */
class CallerXApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        keepUninstallClean(this)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                val sw = StringWriter()
                error.printStackTrace(PrintWriter(sw))
                val file = File(filesDir, "crash-log.txt")
                if (file.exists() && file.length() > 256 * 1024) {
                    /* Keep the newest half so a long-lived log stays shareable. */
                    val kept = file.readText().takeLast(128 * 1024)
                    file.writeText(kept.substringAfter('\n', kept) + "\n")
                }
                val stamp = DateFormat.getDateTimeInstance().format(Date())
                val version = try {
                    packageManager.getPackageInfo(packageName, 0).versionName
                } catch (_: Exception) { "?" }
                file.appendText(
                    "\nCallerX crash · $stamp · v$version\n" +
                        "thread: ${thread.name}\n\n$sw\n"
                )
            } catch (_: Exception) { }
            try { previous?.uncaughtException(thread, error) } catch (_: Exception) { }
        }
    }

    /**
     * A reinstall must behave like a brand-new app.
     *
     * Backups are disabled in the manifest, but OEM "phone clone" tools and older restore
     * paths can still copy the Preferences file back into a fresh install - and that file
     * carries the SIP account list and portal passwords, which is why the previous account
     * seemed to survive an uninstall. The install marker lives in noBackupFilesDir, which is
     * never backed up and is deleted with the app, so a missing marker means "this exact
     * data did not come from this installation".
     *
     * To avoid wiping a normal update, the marker-less case is only treated as a fresh
     * install when firstInstallTime and lastUpdateTime match (an update moves lastUpdateTime).
     */
    private fun keepUninstallClean(context: Application) {
        try {
            val marker = File(context.noBackupFilesDir, "cx-install.marker")
            if (marker.exists()) return

            val pkg = try { context.packageManager.getPackageInfo(context.packageName, 0) } catch (_: Exception) { null }
            val freshInstall = pkg != null && pkg.firstInstallTime > 0L &&
                (pkg.lastUpdateTime - pkg.firstInstallTime) < 60_000L

            if (freshInstall) {
                val prefs = context.getSharedPreferences("callerx", MODE_PRIVATE)
                val staleKeys = prefs.all.keys.filter { key ->
                    key == "sip_accounts" || key == "sip_log" ||
                        key.startsWith("portal:") || key.startsWith("route:") ||
                        key.startsWith("blf:") || key.startsWith("speed:")
                }
                if (staleKeys.isNotEmpty()) {
                    /* Restored leftovers from a previous install: start with no SIP account. */
                    val e = prefs.edit()
                    staleKeys.forEach { e.remove(it) }
                    e.apply()
                }
            }
            marker.parentFile?.mkdirs()
            marker.writeText(System.currentTimeMillis().toString())
        } catch (_: Throwable) { }
    }
}
