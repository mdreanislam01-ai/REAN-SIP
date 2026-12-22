package com.callerx.app

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * v1.5.111 — second wave of "Smart extras": look & feel, navigation, call handling,
 * SIP network policy, profiles and more exports. Same rules as CallerXMore.kt: every option
 * is opt-in / default-off and every hook fails silently so a preference can never break a call.
 */
object More2 {
    private fun p(c: Context) = c.getSharedPreferences("callerx", Context.MODE_PRIVATE)

    /** Bumped whenever a visual option changes so open screens recompose at once. */
    var uiTick by mutableIntStateOf(0)

    /* ---------- fonts ---------- */
    fun fontKey(c: Context): Int = p(c).getInt("more:font", 0).coerceIn(0, 4)
    fun fontName(c: Context): String = when (fontKey(c)) {
        1 -> lx("Sans serif", "স্যান্স সেরিফ")
        2 -> lx("Serif", "সেরিফ")
        3 -> lx("Monospace", "মোনোস্পেস")
        4 -> lx("Handwriting", "হাতের লেখা")
        else -> lx("System default", "সিস্টেম ডিফল্ট")
    }
    fun fontFamily(c: Context): FontFamily? = when (fontKey(c)) {
        1 -> FontFamily.SansSerif
        2 -> FontFamily.Serif
        3 -> FontFamily.Monospace
        4 -> FontFamily.Cursive
        else -> null
    }

    /** Applies the chosen font to every Material 3 text style, leaving sizes and weights alone. */
    fun applyFont(base: Typography, family: FontFamily?): Typography {
        if (family == null) return base
        return Typography(
            displayLarge = base.displayLarge.copy(fontFamily = family),
            displayMedium = base.displayMedium.copy(fontFamily = family),
            displaySmall = base.displaySmall.copy(fontFamily = family),
            headlineLarge = base.headlineLarge.copy(fontFamily = family),
            headlineMedium = base.headlineMedium.copy(fontFamily = family),
            headlineSmall = base.headlineSmall.copy(fontFamily = family),
            titleLarge = base.titleLarge.copy(fontFamily = family),
            titleMedium = base.titleMedium.copy(fontFamily = family),
            titleSmall = base.titleSmall.copy(fontFamily = family),
            bodyLarge = base.bodyLarge.copy(fontFamily = family),
            bodyMedium = base.bodyMedium.copy(fontFamily = family),
            bodySmall = base.bodySmall.copy(fontFamily = family),
            labelLarge = base.labelLarge.copy(fontFamily = family),
            labelMedium = base.labelMedium.copy(fontFamily = family),
            labelSmall = base.labelSmall.copy(fontFamily = family)
        )
    }

    /* ---------- contact avatars ---------- */
    // 0 circle · 1 rounded square · 2 square
    fun avatarShape(c: Context): Int = p(c).getInt("more:avatarShape", 0).coerceIn(0, 2)
    fun avatarShapeName(c: Context): String = when (avatarShape(c)) {
        1 -> lx("Rounded square", "গোলাকার কোণা")
        2 -> lx("Square", "চৌকো")
        else -> lx("Circle", "গোল")
    }
    fun hidePhotos(c: Context): Boolean = p(c).getBoolean("more:hidePhotos", false)

    /* ---------- dialer ---------- */
    fun dialerCompact(c: Context): Boolean = p(c).getBoolean("more:dialerCompact", false)
    fun showLastDialed(c: Context): Boolean = p(c).getBoolean("more:showLastDialed", false)

    /* ---------- bottom navigation ---------- */
    fun hideFavorites(c: Context): Boolean = p(c).getBoolean("more:hideFavorites", false)
    fun hideMessages(c: Context): Boolean = p(c).getBoolean("more:hideMessages", false)

    fun startTab(c: Context): String {
        val t = MoreOpt.startTab(c)
        if (t == "Favorites" && hideFavorites(c)) return "Calls"
        if (t == "Messages" && hideMessages(c)) return "Calls"
        return t
    }

    /* ---------- call screen ---------- */
    fun hideCallTimer(c: Context): Boolean = p(c).getBoolean("more:hideCallTimer", false)

    /* ---------- notifications ---------- */
    fun notifPrivacy(c: Context): Boolean = p(c).getBoolean("more:notifPrivacy", false)

    /* ---------- automatic backup interval ---------- */
    fun backupHours(c: Context): Int = p(c).getInt("more:backupHours", 6).coerceIn(1, 72)
    fun backupHoursName(c: Context): String = when (backupHours(c)) {
        1 -> lx("Every hour", "প্রতি ঘণ্টায়")
        3 -> lx("Every 3 hours", "প্রতি ৩ ঘণ্টায়")
        12 -> lx("Every 12 hours", "প্রতি ১২ ঘণ্টায়")
        24 -> lx("Once a day", "দিনে একবার")
        else -> lx("Every 6 hours", "প্রতি ৬ ঘণ্টায়")
    }

    /* ---------- SIP network policy ---------- */
    // 0 any network · 1 Wi-Fi / Ethernet only · 2 mobile data only
    fun networkPolicy(c: Context): Int = p(c).getInt("more:netPolicy", 0).coerceIn(0, 2)
    fun networkPolicyName(c: Context): String = when (networkPolicy(c)) {
        1 -> lx("Wi-Fi only", "শুধু Wi-Fi")
        2 -> lx("Mobile data only", "শুধু মোবাইল ডাটা")
        else -> lx("Any network", "যেকোনো নেটওয়ার্ক")
    }
    fun networkPolicyPausedLabel(c: Context): String = when (networkPolicy(c)) {
        1 -> lx("Wi-Fi only · SIP paused", "শুধু Wi-Fi · SIP থামানো")
        2 -> lx("Mobile data only · SIP paused", "শুধু মোবাইল ডাটা · SIP থামানো")
        else -> "SIP Offline"
    }
    fun networkPolicyBlockedMessage(c: Context): String = when (networkPolicy(c)) {
        1 -> lx("Wi-Fi only mode is on — connect to Wi-Fi to make SIP calls.", "শুধু Wi-Fi মোড চালু — SIP কলে করতে Wi-Fi-তে যুক্ত হন।")
        2 -> lx("Mobile data only mode is on — turn off Wi-Fi to make SIP calls.", "শুধু মোবাইল ডাটা মোড চালু — SIP কলে করতে Wi-Fi বন্ধ করুন।")
        else -> ""
    }

    fun sipAllowedNow(c: Context): Boolean {
        val policy = networkPolicy(c)
        if (policy == 0) return true
        return try {
            val cm = c.getSystemService(ConnectivityManager::class.java) ?: return true
            val caps = cm.getNetworkCapabilities(cm.activeNetwork ?: return false) ?: return false
            if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return false
            val vpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            when (policy) {
                1 -> caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) || vpn
                2 -> caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || vpn
                else -> true
            }
        } catch (_: Throwable) { true }
    }

    /* ---------- hardware keys ---------- */
    fun volumeAnswer(c: Context): Boolean = p(c).getBoolean("more:volumeAnswer", false)

    /* ---------- SIP caller name & registration expiry ---------- */
    fun showSipName(c: Context): Boolean = p(c).getBoolean("more:showSipName", true)
    fun sipExpirySec(c: Context): Int = p(c).getInt("more:sipExpiry", 120).let { if (it in listOf(120, 300, 600, 1800)) it else 120 }
    fun sipExpiryName(c: Context): String = when (sipExpirySec(c)) {
        300 -> lx("5 minutes", "৫ মিনিট")
        600 -> lx("10 minutes", "১০ মিনিট")
        1800 -> lx("30 minutes", "৩০ মিনিট")
        else -> lx("2 minutes (recommended)", "২ মিনিট (প্রস্তাবিত)")
    }

    /* ---------- Work / Personal profiles ---------- */
    private val PROFILE_KEYS = listOf(
        "route:default", "setting:quietOn", "setting:quietStart", "setting:quietEnd",
        "more:quietDays", "more:quietAlways", "more:schedOn", "more:schedRoute",
        "more:schedStart", "more:schedEnd", "more:schedDays",
        "fwd:always", "fwd:busy", "fwd:noanswer", "fwd:delay",
        "setting:blockUnknown", "more:whitelist", "more:whiteList",
        "more:dialPrefix", "more:dialSuffix", "more:countryAssist",
        "more:incognito", "setting:autoRecordMode"
    )

    fun activeProfile(c: Context): Int = p(c).getInt("profile:active", 0).coerceIn(0, 2)
    fun profileName(c: Context, id: Int): String = when (id) {
        1 -> lx("Work", "অফিস")
        2 -> lx("Personal", "ব্যক্তিগত")
        else -> lx("Off · single setup", "বন্ধ · একক সেটআপ")
    }

    private fun snapshot(c: Context): String {
        val sp = p(c)
        val all = sp.all
        val o = JSONObject()
        for (k in PROFILE_KEYS) {
            val v = all[k] ?: continue
            try {
                when (v) {
                    is Boolean -> o.put("b:$k", v)
                    is Int -> o.put("i:$k", v)
                    is Long -> o.put("l:$k", v)
                    is String -> o.put("s:$k", v)
                }
            } catch (_: Throwable) { }
        }
        return o.toString()
    }

    private fun applySnapshot(c: Context, raw: String) {
        val sp = p(c)
        val o = try { JSONObject(raw) } catch (_: Throwable) { JSONObject() }
        val ed = sp.edit()
        for (k in PROFILE_KEYS) ed.remove(k)
        val keys = o.keys()
        while (keys.hasNext()) {
            val tk = keys.next()
            val k = tk.substringAfter(':', tk)
            if (k !in PROFILE_KEYS) continue
            try {
                when {
                    tk.startsWith("b:") -> ed.putBoolean(k, o.optBoolean(tk))
                    tk.startsWith("i:") -> ed.putInt(k, o.optInt(tk))
                    tk.startsWith("l:") -> ed.putLong(k, o.optLong(tk))
                    tk.startsWith("s:") -> ed.putString(k, o.optString(tk))
                }
            } catch (_: Throwable) { }
        }
        ed.apply()
    }

    /** Saves the current setup into the active profile, then loads the target one. */
    fun switchProfile(c: Context, target: Int) {
        if (target == activeProfile(c)) return
        val sp = p(c)
        val cur = activeProfile(c)
        if (cur != 0) sp.edit().putString("profile:$cur", snapshot(c)).apply()
        val stored = if (target != 0) sp.getString("profile:$target", "") ?: "" else ""
        if (target != 0 && stored.isNotBlank()) applySnapshot(c, stored)
        sp.edit().putInt("profile:active", target).apply()
        uiTick++
        try { CallBridge.activity?.resumeTick = (CallBridge.activity?.resumeTick ?: 0) + 1 } catch (_: Throwable) { }
    }

    /* ---------- notes CSV export ---------- */
    fun exportNotesCsv(activity: MainActivity) {
        try {
            val notes = CallNotesStore.all(activity)
            val dir = File(activity.filesDir, "exports")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "callerx-notes.csv")
            val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            val sb = StringBuilder("time,name,number,note\n")
            notes.forEach { n ->
                sb.append(csv(if (n.ts > 0L) fmt.format(Date(n.ts)) else "")).append(',')
                    .append(csv(n.name)).append(',')
                    .append(csv(n.number)).append(',')
                    .append(csv(n.text)).append('\n')
            }
            file.writeText(sb.toString())
            val uri = androidx.core.content.FileProvider.getUriForFile(activity, activity.packageName + ".files", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.startActivity(Intent.createChooser(intent, "CallerX notes CSV"))
            Toast.makeText(activity, lx("Exported ${notes.size} note(s)", "${notes.size}টি নোট এক্সপোর্ট হয়েছে"), Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(activity, lx("Export failed: ${e.message ?: "error"}", "এক্সপোর্ট ব্যর্থ: ${e.message ?: "ত্রুটি"}"), Toast.LENGTH_LONG).show()
        }
    }

    private fun csv(s: String): String = "\"" + s.replace("\"", "\"\"") + "\""
}

/* ============================ Settings UI, part 2 ============================ */

@Composable
internal fun MoreOptions2Body(activity: MainActivity) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var version by remember { mutableIntStateOf(0) }
    var dlg by remember { mutableStateOf("") }
    fun bump() { version++; More2.uiTick++; activity.resumeTick++ }
    val tick = version

    MoreSection(lx("LOOK & FEEL", "চেহারা ও অনুভূতি"))
    MoreRow(
        Icons.Filled.TextFields,
        lx("App font", "অ্যাপের ফন্ট"),
        remember(tick) { More2.fontName(context) },
        onClick = { dlg = "font" }
    )
    MoreRow(
        Icons.Filled.AccountCircle,
        lx("Contact avatar shape", "কন্ট্যাক্ট অ্যাভাটারের আকার"),
        remember(tick) { More2.avatarShapeName(context) },
        onClick = { dlg = "avatarShape" }
    )
    MoreRow(
        Icons.Filled.ImageNotSupported,
        lx("Hide contact photos (initials only)", "কন্ট্যাক্ট ছবি লুকান (শুধু নামের আদ্যক্ষর)"),
        remember(tick) { if (More2.hidePhotos(context)) lx("On · initials shown", "চালু · আদ্যক্ষর দেখাবে") else lx("Off · contact photos shown", "বন্ধ · কন্ট্যাক্ট ছবি দেখাবে") },
        toggle = true, checked = remember(tick) { More2.hidePhotos(context) },
        onClick = { prefs.edit().putBoolean("more:hidePhotos", !More2.hidePhotos(context)).apply(); bump() }
    )
    MoreRow(
        Icons.Filled.Dialpad,
        lx("Compact dialer keypad", "কম্প্যাক্ট ডায়ালপ্যাড"),
        remember(tick) { if (More2.dialerCompact(context)) lx("On · smaller keys, more room above", "চালু · ছোট বাটন, উপরে বেশি জায়গা") else lx("Off · standard key size", "বন্ধ · স্বাভাবিক বাটন") },
        toggle = true, checked = remember(tick) { More2.dialerCompact(context) },
        onClick = { prefs.edit().putBoolean("more:dialerCompact", !More2.dialerCompact(context)).apply(); bump() }
    )
    MoreRow(
        Icons.Filled.History,
        lx("Last dialed preview on keypad", "কীপ্যাডে শেষ ডায়াল করা নম্বর"),
        remember(tick) { if (More2.showLastDialed(context)) lx("On · chip above the keypad when empty", "চালু · খালি থাকলে কীপ্যাডের উপরে দেখাবে") else lx("Off", "বন্ধ") },
        toggle = true, checked = remember(tick) { More2.showLastDialed(context) },
        onClick = { prefs.edit().putBoolean("more:showLastDialed", !More2.showLastDialed(context)).apply(); bump() }
    )
    MoreRow(
        Icons.Filled.Timer,
        lx("Show call timer during a call", "কলে থাকা অবস্থায় টাইমার দেখান"),
        remember(tick) { if (More2.hideCallTimer(context)) lx("Hidden", "লুকানো") else lx("Shown", "দেখানো") },
        toggle = true, checked = remember(tick) { !More2.hideCallTimer(context) },
        onClick = { prefs.edit().putBoolean("more:hideCallTimer", !More2.hideCallTimer(context)).apply(); bump() }
    )

    MoreSection(lx("NAVIGATION", "নেভিগেশন"))
    MoreRow(
        Icons.Filled.Star,
        lx("Show Favorites tab", "প্রিয় ট্যাব দেখান"),
        remember(tick) { if (More2.hideFavorites(context)) lx("Hidden from the bottom bar", "নিচের বারে লুকানো") else lx("Shown in the bottom bar", "নিচের বারে দেখানো") },
        toggle = true, checked = remember(tick) { !More2.hideFavorites(context) },
        onClick = { prefs.edit().putBoolean("more:hideFavorites", !More2.hideFavorites(context)).apply(); bump() }
    )
    MoreRow(
        Icons.AutoMirrored.Filled.Message,
        lx("Show Messages tab", "মেসেজ ট্যাব দেখান"),
        remember(tick) { if (More2.hideMessages(context)) lx("Hidden from the bottom bar", "নিচের বারে লুকানো") else lx("Shown in the bottom bar", "নিচের বারে দেখানো") },
        toggle = true, checked = remember(tick) { !More2.hideMessages(context) },
        onClick = { prefs.edit().putBoolean("more:hideMessages", !More2.hideMessages(context)).apply(); bump() }
    )

    MoreSection(lx("CALL HANDLING & NETWORK", "কল ও নেটওয়ার্ক"))
    MoreRow(
        Icons.Filled.VolumeUp,
        lx("Volume up answers an incoming call", "ভলিউম আপ চাপলে কল রিসিভ"),
        remember(tick) { if (More2.volumeAnswer(context)) lx("On · press Vol+ while ringing", "চালু · রিং হলে Vol+ চাপুন") else lx("Off", "বন্ধ") },
        toggle = true, checked = remember(tick) { More2.volumeAnswer(context) },
        onClick = { prefs.edit().putBoolean("more:volumeAnswer", !More2.volumeAnswer(context)).apply(); bump() }
    )
    MoreRow(
        Icons.Filled.Badge,
        lx("Show SIP caller name", "SIP কলারের নাম দেখান"),
        remember(tick) { if (More2.showSipName(context)) lx("On · provider display name shown", "চালু · প্রোভাইডারের দেওয়া নাম দেখাবে") else lx("Off · number shown instead", "বন্ধ · নামের বদলে নম্বর দেখাবে") },
        toggle = true, checked = remember(tick) { More2.showSipName(context) },
        onClick = { prefs.edit().putBoolean("more:showSipName", !More2.showSipName(context)).apply(); bump() }
    )
    MoreRow(
        Icons.Filled.Timer,
        lx("SIP registration expiry", "SIP রেজিস্ট্রেশনের মেয়াদ"),
        remember(tick) { More2.sipExpiryName(context) },
        onClick = { dlg = "sipExpiry" }
    )
    MoreRow(
        Icons.Filled.WifiTethering,
        lx("SIP network policy", "SIP নেটওয়ার্ক নীতি"),
        remember(tick) { More2.networkPolicyName(context) },
        onClick = { dlg = "netPolicy" }
    )
    MoreRow(
        Icons.Filled.CloudSync,
        lx("Automatic backup interval", "অটো ব্যাকআপের বিরতি"),
        remember(tick) { More2.backupHoursName(context) },
        onClick = { dlg = "backupHours" }
    )
    MoreRow(
        Icons.Filled.VisibilityOff,
        lx("Hide details in lock-screen notifications", "লক স্ক্রিন নোটিফিকেশনে বিস্তারিত লুকান"),
        remember(tick) { if (More2.notifPrivacy(context)) lx("On · missed-call notification shows only “Missed call”", "চালু · মিসড নোটিফিকেশনে শুধু “মিসড কল” দেখাবে") else lx("Off · name and number shown", "বন্ধ · নাম ও নম্বর দেখাবে") },
        toggle = true, checked = remember(tick) { More2.notifPrivacy(context) },
        onClick = { prefs.edit().putBoolean("more:notifPrivacy", !More2.notifPrivacy(context)).apply(); bump() }
    )
    MoreRow(
        Icons.Filled.SwitchAccount,
        lx("Work / Personal profile", "অফিস / ব্যক্তিগত প্রোফাইল"),
        remember(tick) { More2.profileName(context, More2.activeProfile(context)) },
        onClick = { dlg = "profile" }
    )

    MoreSection(lx("DATA & EXPORT", "ডেটা ও এক্সপোর্ট"))
    MoreRow(
        Icons.Filled.Description,
        lx("Export call notes (CSV)", "কল নোট এক্সপোর্ট (CSV)"),
        remember(tick) { "${CallNotesStore.all(context).size} ${lx("note(s) · share as spreadsheet file", "টি নোট · CSV ফাইল হিসেবে শেয়ার")}" },
        onClick = { More2.exportNotesCsv(activity) }
    )
    Spacer(Modifier.height(6.dp))

    when (dlg) {
        "font" -> MoreChoiceDialog(
            title = lx("App font", "অ্যাপের ফন্ট"),
            options = listOf("0", "1", "2", "3", "4").map { v ->
                v to when (v) {
                    "1" -> lx("Sans serif", "স্যান্স সেরিফ")
                    "2" -> lx("Serif", "সেরিফ")
                    "3" -> lx("Monospace", "মোনোস্পেস")
                    "4" -> lx("Handwriting", "হাতের লেখা")
                    else -> lx("System default", "সিস্টেম ডিফল্ট")
                }
            },
            selected = More2.fontKey(context).toString(),
            onPick = { prefs.edit().putInt("more:font", it.toIntOrNull() ?: 0).apply(); bump(); dlg = ""; More2.uiTick++ },
            onDismiss = { dlg = "" }
        )
        "avatarShape" -> MoreChoiceDialog(
            title = lx("Contact avatar shape", "কন্ট্যাক্ট অ্যাভাটারের আকার"),
            options = listOf(
                "0" to lx("Circle", "গোল"),
                "1" to lx("Rounded square", "গোলাকার কোণা"),
                "2" to lx("Square", "চৌকো")
            ),
            selected = More2.avatarShape(context).toString(),
            onPick = { prefs.edit().putInt("more:avatarShape", it.toIntOrNull() ?: 0).apply(); bump(); dlg = "" },
            onDismiss = { dlg = "" }
        )
        "sipExpiry" -> MoreChoiceDialog(
            title = lx("SIP registration expiry", "SIP রেজিস্ট্রেশনের মেয়াদ"),
            note = lx("How long the provider keeps the registration before CallerX refreshes it. 2 minutes keeps mobile-data NAT bindings warm; longer values reduce traffic on stable Wi-Fi.", "প্রোভাইডারে রেজিস্ট্রেশন কতক্ষণ থাকবে তার মেয়াদ। ২ মিনিট মোবাইল ডাটার NAT বাইন্ডিং সচল রাখে; স্থির Wi-Fi-তে বেশি মেয়াদে ট্রাফিক কমে।"),
            options = listOf("120", "300", "600", "1800").map { v ->
                v to when (v) {
                    "300" -> lx("5 minutes", "৫ মিনিট")
                    "600" -> lx("10 minutes", "১০ মিনিট")
                    "1800" -> lx("30 minutes", "৩০ মিনিট")
                    else -> lx("2 minutes (recommended)", "২ মিনিট (প্রস্তাবিত)")
                }
            },
            selected = More2.sipExpirySec(context).toString(),
            onPick = {
                prefs.edit().putInt("more:sipExpiry", it.toIntOrNull() ?: 120).apply()
                bump(); dlg = ""
                try { SipEngine.applyNetworkSettings() } catch (_: Throwable) { }
            },
            onDismiss = { dlg = "" }
        )
        "netPolicy" -> MoreChoiceDialog(
            title = lx("SIP network policy", "SIP নেটওয়ার্ক নীতি"),
            note = lx("Controls when SIP accounts stay registered. SIM calls are never affected.", "SIP অ্যাকাউন্ট কখন চালু থাকবে তা ঠিক করে। SIM কলে কোনো প্রভাব নেই।"),
            options = listOf(
                "0" to lx("Any network (Wi-Fi or mobile data)", "যেকোনো নেটওয়ার্ক (Wi-Fi বা মোবাইল ডাটা)"),
                "1" to lx("Wi-Fi / Ethernet only — pause SIP on mobile data", "শুধু Wi-Fi / ইথারনেট — মোবাইল ডাটায় SIP বন্ধ"),
                "2" to lx("Mobile data only — pause SIP on Wi-Fi", "শুধু মোবাইল ডাটা — Wi-Fi-তে SIP বন্ধ")
            ),
            selected = More2.networkPolicy(context).toString(),
            onPick = {
                prefs.edit().putInt("more:netPolicy", it.toIntOrNull() ?: 0).apply()
                bump(); dlg = ""
                try { SipEngine.applyNetworkPolicy() } catch (_: Throwable) { }
            },
            onDismiss = { dlg = "" }
        )
        "backupHours" -> MoreChoiceDialog(
            title = lx("Automatic backup interval", "অটো ব্যাকআপের বিরতি"),
            note = lx("How often CallerX writes a backup into the chosen automatic-backup folder.", "বেছে নেওয়া অটো-ব্যাকআপ ফোল্ডারে কত সময় পরপর ব্যাকআপ লেখা হবে।"),
            options = listOf("1", "3", "6", "12", "24").map { v ->
                v to when (v) {
                    "1" -> lx("Every hour", "প্রতি ঘণ্টায়")
                    "3" -> lx("Every 3 hours", "প্রতি ৩ ঘণ্টায়")
                    "12" -> lx("Every 12 hours", "প্রতি ১২ ঘণ্টায়")
                    "24" -> lx("Once a day", "দিনে একবার")
                    else -> lx("Every 6 hours", "প্রতি ৬ ঘণ্টায়")
                }
            },
            selected = More2.backupHours(context).toString(),
            onPick = { prefs.edit().putInt("more:backupHours", it.toIntOrNull() ?: 6).apply(); bump(); dlg = "" },
            onDismiss = { dlg = "" }
        )
        "profile" -> {
            val cur = More2.activeProfile(context)
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.SwitchAccount, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Work / Personal profile", "অফিস / ব্যক্তিগত প্রোফাইল")) },
                text = {
                    Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                        Text(lx("Switching saves the current route, quiet hours, forwarding, whitelist, dial rules and recording mode into the old profile and loads the chosen one. Each profile remembers its own setup after the first switch.", "প্রোফাইল বদলালে বর্তমান রুট, কোয়ায়েট আওয়ার, ফরওয়ার্ডিং, হোয়াইটলিস্ট, ডায়াল নিয়ম ও রেকর্ডিং মোড আগের প্রোফাইলে সেভ হয়ে নতুন প্রোফাইল লোড হবে। প্রথমবার বদলানোর পর প্রতিটি প্রোফাইল নিজের সেটআপ মনে রাখে।"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        listOf(0, 1, 2).forEach { id ->
                            Row(
                                Modifier.fillMaxWidth().clickable {
                                    More2.switchProfile(context, id)
                                    bump(); dlg = ""
                                }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = cur == id, onClick = {
                                    More2.switchProfile(context, id)
                                    bump(); dlg = ""
                                })
                                Text(More2.profileName(context, id), fontSize = 14.sp)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Close", "বন্ধ")) } }
            )
        }
    }
}
