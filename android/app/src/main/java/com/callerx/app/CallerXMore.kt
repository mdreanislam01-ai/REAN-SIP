package com.callerx.app

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.ContactsContract
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * v1.5.111 — "Smart extras": a second wave of small, opt-in customisation options that live on
 * their own Settings page and hook into the existing engine at the few points where it matters
 * (ringing, incoming screening, dialling, lock, theme, cleanup). Everything is off/default unless
 * the user changes it, and every hook swallows its own exceptions so a setting can never break a
 * call.
 */
object MoreOpt {
    const val PREFS = "callerx"
    fun p(c: Context): SharedPreferences = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /* ---------- dialer haptics ---------- */
    // 0 off · 1 light · 2 normal · 3 strong
    fun hapticMode(c: Context): Int = p(c).getInt("more:haptic", 2).coerceIn(0, 3)

    fun keyHaptic(c: Context) {
        val mode = hapticMode(c)
        if (mode <= 0) return
        try {
            val v = c.getSystemService(Vibrator::class.java) ?: return
            if (!v.hasVibrator()) return
            val dur = when (mode) { 1 -> 12L; 3 -> 36L; else -> 22L }
            val amp = when (mode) { 1 -> 40; 3 -> 200; else -> 110 }
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(dur, amp))
            else {
                @Suppress("DEPRECATION")
                v.vibrate(dur)
            }
        } catch (_: Throwable) { }
    }

    /* ---------- ringtone volume & crescendo ---------- */
    fun ringVolume(c: Context): Float {
        val sp = p(c)
        if (sp.contains("more:ringVolume")) return (sp.getInt("more:ringVolume", 80).coerceIn(10, 100)) / 100f
        return if (sp.getBoolean("setting:ringLouder", false)) 1f else 0.6f
    }

    fun ringVolumePct(c: Context): Int = (ringVolume(c) * 100f).roundToInt().coerceIn(10, 100)
    fun increasingRing(c: Context): Boolean = p(c).getBoolean("more:increasingRing", false)

    /* ---------- vibration patterns (shared by SIP ring and ringtone helper) ---------- */
    fun vibrationPattern(c: Context): LongArray = when (p(c).getInt("setting:vibration", 1)) {
        0 -> longArrayOf(0, 400)                                     // short buzz
        2 -> longArrayOf(0, 1400)                                    // long buzz
        3 -> longArrayOf(0, 220, 180, 220, 180, 750)                 // heartbeat
        4 -> longArrayOf(0, 140, 110, 140, 110, 140, 110, 600)       // rapid
        5 -> longArrayOf(0, 300, 1300)                               // gentle
        else -> longArrayOf(0, 800, 600)                             // double buzz (default)
    }

    fun vibrationName(c: Context): String = when (p(c).getInt("setting:vibration", 1)) {
        0 -> lx("Short buzz", "ছোট ভাইব্রেশন")
        2 -> lx("Long buzz", "দীর্ঘ ভাইব্রেশন")
        3 -> lx("Heartbeat", "হার্টবিট")
        4 -> lx("Rapid", "দ্রুত")
        5 -> lx("Gentle", "মৃদু")
        else -> lx("Double buzz", "ডাবল ভাইব্রেশন")
    }

    /* ---------- quiet hours: days + always-ring numbers ---------- */
    // bit (1 shl Calendar.DAY_OF_WEEK): Sunday = bit 1 … Saturday = bit 64
    fun quietDayMask(c: Context): Int = p(c).getInt("more:quietDays", 254)   // all 7 days (bits 1..7)
    fun setQuietDayMask(c: Context, mask: Int) { p(c).edit().putInt("more:quietDays", mask).apply() }
    fun quietDayEnabled(c: Context, cal: Calendar): Boolean {
        val bit = 1 shl cal.get(Calendar.DAY_OF_WEEK)
        return (quietDayMask(c) and bit) != 0
    }

    fun quietAlways(c: Context): List<String> = try {
        (p(c).getString("more:quietAlways", "") ?: "")
            .split(',', '\n', ';')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    } catch (_: Throwable) { emptyList() }

    fun isQuietAlways(c: Context, number: String): Boolean {
        if (number.isBlank()) return false
        return quietAlways(c).any { rule -> try { blockedEntryMatches(rule, number) } catch (_: Throwable) { false } }
    }

    /* ---------- caller announce (used inside VoiceAnnounce) ---------- */
    fun announceRate(c: Context): Float = p(c).getFloat("more:announceRate", 1.0f).coerceIn(0.6f, 1.6f)
    fun announcePitch(c: Context): Float = p(c).getFloat("more:announcePitch", 1.0f).coerceIn(0.6f, 1.6f)
    fun announceContactsOnly(c: Context): Boolean = p(c).getBoolean("more:announceContactsOnly", false)
    fun announceHeadsetOnly(c: Context): Boolean = p(c).getBoolean("more:announceHeadsetOnly", false)

    fun isContact(context: Context, number: String): Boolean {
        val clean = number.trim()
        if (clean.isBlank() || clean.none { it.isDigit() }) return false
        return try {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(clean))
            context.contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup._ID), null, null, null)?.use { c -> c.moveToFirst() } ?: false
        } catch (_: Throwable) { false }
    }

    fun headsetConnected(context: Context): Boolean {
        return try {
            val am = context.getSystemService(AudioManager::class.java) ?: return false
            val devices = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            devices.any { d ->
                val t = d.type
                t == AudioDeviceInfo.TYPE_WIRED_HEADSET || t == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                    t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    (Build.VERSION.SDK_INT >= 26 && t == AudioDeviceInfo.TYPE_USB_HEADSET)
            }
        } catch (_: Throwable) { false }
    }

    /* ---------- auto answer timing ---------- */
    fun autoAnswerDelayMs(c: Context): Long = p(c).getInt("more:autoAnswerDelay", 1500).coerceIn(0, 10000).toLong()
    fun autoAnswerHeadsetOnly(c: Context): Boolean = p(c).getBoolean("more:autoAnswerHeadset", false)

    /* ---------- time-based routing ---------- */
    fun scheduleEnabled(c: Context): Boolean = p(c).getBoolean("more:schedOn", false)
    fun scheduleStartMin(c: Context): Int = p(c).getInt("more:schedStart", 9 * 60).coerceIn(0, 1439)
    fun scheduleEndMin(c: Context): Int = p(c).getInt("more:schedEnd", 18 * 60).coerceIn(0, 1439)
    fun scheduleDays(c: Context): Int = p(c).getInt("more:schedDays", 124)   // Mon–Fri = bits 2..6
    fun scheduleRoute(c: Context): String = p(c).getString("more:schedRoute", "") ?: ""

    fun scheduledRouteNow(c: Context): String? {
        if (!scheduleEnabled(c)) return null
        val route = scheduleRoute(c).trim()
        if (route.isBlank()) return null
        val now = Calendar.getInstance()
        val bit = 1 shl now.get(Calendar.DAY_OF_WEEK)
        if ((scheduleDays(c) and bit) == 0) return null
        val mins = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val s = scheduleStartMin(c)
        val e = scheduleEndMin(c)
        val active = when {
            s == e -> false
            s < e -> mins in s until e
            else -> mins >= s || mins < e
        }
        return if (active) route else null
    }

    fun hhmm(min: Int): String = "%02d:%02d".format(Locale.US, (min / 60) % 24, min % 60)

    /* ---------- dial rules & outgoing guard ---------- */
    fun countryAssist(c: Context): Boolean = p(c).getBoolean("more:countryAssist", false)
    fun dialPrefix(c: Context): String = p(c).getString("more:dialPrefix", "") ?: ""
    fun dialSuffix(c: Context): String = p(c).getString("more:dialSuffix", "") ?: ""

    fun applyDialRules(c: Context, raw: String): String {
        var n = raw.trim()
        if (countryAssist(c) && n.startsWith("0") && !n.startsWith("00") && n.length >= 6) {
            n = "+880" + n.drop(1)
        }
        val pre = dialPrefix(c).trim()
        val suf = dialSuffix(c).trim()
        if (pre.isNotEmpty()) n = pre + n
        if (suf.isNotEmpty()) n = n + suf
        return n
    }

    fun blockedPrefixes(c: Context): List<String> = try {
        (p(c).getString("more:blockOut", "") ?: "")
            .split(',', '\n', ';')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    } catch (_: Throwable) { emptyList() }

    fun outgoingBlocked(c: Context, number: String): String? {
        val rules = blockedPrefixes(c)
        if (rules.isEmpty()) return null
        val digits = number.filter { it.isDigit() }
        return rules.firstOrNull { rule ->
            try {
                if (rule.endsWith("*")) numberStartsWith(rule.dropLast(1), number)
                else {
                    val rd = rule.filter { it.isDigit() }
                    rd.isNotEmpty() && (digits.startsWith(rd) || number.startsWith(rule))
                }
            } catch (_: Throwable) { false }
        }
    }

    fun durationWarnMin(c: Context): Int = p(c).getInt("more:warnMin", 0).coerceIn(0, 240)
    fun dailyLimitMin(c: Context): Int = p(c).getInt("more:dailyLimit", 0).coerceIn(0, 1440)
    fun vibrateOnEnd(c: Context): Boolean = p(c).getBoolean("more:vibrateEnd", false)

    /** Two short pulses for the end of a call / a duration warning. */
    fun endVibrate(c: Context) {
        try {
            val v = c.getSystemService(Vibrator::class.java) ?: return
            if (!v.hasVibrator()) return
            val pattern = longArrayOf(0, 90, 90, 90)
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createWaveform(pattern, -1))
            else {
                @Suppress("DEPRECATION")
                v.vibrate(pattern, -1)
            }
        } catch (_: Throwable) { }
    }

    /* ---------- whitelist / private callers ---------- */
    fun whitelistOn(c: Context): Boolean = p(c).getBoolean("more:whitelist", false)
    fun whitelistNumbers(c: Context): List<String> = try {
        (p(c).getString("more:whiteList", "") ?: "")
            .split(',', '\n', ';')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    } catch (_: Throwable) { emptyList() }

    fun whitelistAllows(c: Context, number: String, contactName: String? = null): Boolean {
        if (!whitelistOn(c)) return true
        val name = contactName ?: if (isContact(c, number)) "contact" else ""
        if (name.isNotBlank()) return true
        if (number.isBlank()) return false
        return whitelistNumbers(c).any { rule -> try { blockedEntryMatches(rule, number) } catch (_: Throwable) { false } }
    }

    fun blockPrivate(c: Context): Boolean = p(c).getBoolean("more:blockPrivate", false)

    /* ---------- incognito calls ---------- */
    fun incognito(c: Context): Boolean = p(c).getBoolean("more:incognito", false)

    /* ---------- lock screen delay & secure window ---------- */
    // 0 immediate · 1 5 s · 2 30 s (default) · 3 1 min · 4 5 min
    fun lockTimeoutMs(p: SharedPreferences): Long = when (p.getInt("more:lockTimeout", 2)) {
        0 -> 0L
        1 -> 5_000L
        3 -> 60_000L
        4 -> 300_000L
        else -> 30_000L
    }

    fun lockTimeoutName(p: SharedPreferences): String = when (p.getInt("more:lockTimeout", 2)) {
        0 -> lx("Immediately", "সাথে সাথে")
        1 -> lx("After 5 seconds", "৫ সেকেন্ড পর")
        3 -> lx("After 1 minute", "১ মিনিট পর")
        4 -> lx("After 5 minutes", "৫ মিনিট পর")
        else -> lx("After 30 seconds", "৩০ সেকেন্ড পর")
    }

    fun secureScreen(c: Context): Boolean = p(c).getBoolean("more:secureScreen", false)

    /* ---------- auto-delete old recordings & SIP history ---------- */
    fun autoDeleteDays(c: Context): Int = p(c).getInt("more:autoDeleteDays", 0).coerceIn(0, 3650)

    fun cleanupOldData(c: Context) {
        val days = autoDeleteDays(c)
        if (days <= 0) return
        try {
            val cutoff = System.currentTimeMillis() - days * 86_400_000L
            val dir = File(c.filesDir, "recordings")
            dir.listFiles()?.forEach { f -> if (f.isFile && f.lastModified() < cutoff) { try { f.delete() } catch (_: Throwable) { } } }
            val sp = p(c)
            val arr = JSONArray(sp.getString("sip_log", "[]") ?: "[]")
            val kept = JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (o.optLong("ts", 0L) >= cutoff) kept.put(o)
            }
            sp.edit().putString("sip_log", kept.toString()).apply()
        } catch (_: Throwable) { }
    }

    /* ---------- date format ---------- */
    fun datePattern(c: Context): String = when (p(c).getInt("more:dateFmt", 0)) {
        1 -> "dd/MM/yyyy"
        2 -> "yyyy-MM-dd"
        3 -> "MM/dd/yyyy"
        4 -> "dd MMM yyyy"
        else -> ""
    }

    /** A formatted date for call history when the user chose a fixed pattern, else null. */
    fun dateLabel(c: Context, ts: Long): String? {
        val pat = datePattern(c)
        if (pat.isBlank() || ts <= 0L) return null
        return try { SimpleDateFormat(pat, Locale.getDefault()).format(Date(ts)) } catch (_: Throwable) { null }
    }

    fun dateFormatName(c: Context): String = when (p(c).getInt("more:dateFmt", 0)) {
        1 -> "dd/MM/yyyy"
        2 -> "yyyy-MM-dd"
        3 -> "MM/dd/yyyy"
        4 -> "dd MMM yyyy"
        else -> lx("Follow phone", "ফোনের সেটিং")
    }

    /* ---------- appearance ---------- */
    fun customAccent(c: Context): Int = p(c).getInt("theme:customAccent", 0)
    fun dynamicColor(c: Context): Boolean = p(c).getBoolean("theme:dynamic", false)
    fun startTab(c: Context): String = p(c).getString("ui:startTab", "Calls")
        ?.takeIf { it in listOf("Calls", "Contacts", "Favorites", "Messages") } ?: "Calls"

    /* ---------- call log CSV export ---------- */
    private fun csvCell(s: String): String = "\"" + s.replace("\"", "\"\"") + "\""

    fun exportCallLogCsv(activity: MainActivity, list: List<Person>) {
        try {
            val dir = File(activity.filesDir, "exports")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "callerx-call-log.csv")
            val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            val sb = StringBuilder("time,name,number,type,source,duration_sec\n")
            list.forEach { p ->
                val type = when (p.callType) {
                    1 -> "incoming"
                    2 -> "outgoing"
                    3 -> "missed"
                    4 -> "voicemail"
                    5 -> "rejected"
                    else -> "call"
                }
                sb.append(csvCell(if (p.ts > 0L) fmt.format(Date(p.ts)) else p.time)).append(',')
                    .append(csvCell(p.name)).append(',')
                    .append(csvCell(p.number)).append(',')
                    .append(type).append(',')
                    .append(csvCell(p.source)).append(',')
                    .append(p.dur).append('\n')
            }
            file.writeText(sb.toString())
            val uri = androidx.core.content.FileProvider.getUriForFile(activity, activity.packageName + ".files", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.startActivity(Intent.createChooser(intent, "CallerX call log CSV"))
            Toast.makeText(activity, lx("Call log exported (${list.size} calls)", "কল লগ এক্সপোর্ট হয়েছে (${list.size}টি কল)"), Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(activity, lx("Export failed: ${e.message ?: "error"}", "এক্সপোর্ট ব্যর্থ: ${e.message ?: "ত্রুটি"}"), Toast.LENGTH_LONG).show()
        }
    }
}

/* ============================ Settings page UI ============================ */

@Composable
internal fun MoreSection(label: String) {
    Text(
        label,
        Modifier.fillMaxWidth().padding(start = 20.dp, top = 16.dp, bottom = 4.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp
    )
}

/* A collapsible More-options section (v1.5.119): the header row toggles the section,
   the first section starts expanded, and while the Settings search is active every
   section expands on its own so a matching row is never hidden inside a closed one. */
@Composable
internal fun MoreCollapsibleSection(
    label: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clickable { onToggle() }.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp
            )
            Icon(
                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        androidx.compose.animation.AnimatedVisibility(expanded) {
            Column(Modifier.fillMaxWidth()) { content() }
        }
    }
}

/* Settings search (v1.5.119): titles of the rows that matched the query. Tapping a
   search result opens its group and every row whose title is in this set gets a soft
   accent background, so the eye lands on the option that was searched for. */
internal val LocalSettingsSearchHighlight = compositionLocalOf<Set<String>> { emptySet() }

/* SettingsIndex keeps searchable keywords and a few display aliases, while the actual rows
   use slightly different labels (for example "Profile" vs "Profile & backup account").
   Compare normalized words as well as exact titles so a search result still highlights the
   row the user tapped, in both the regular settings rows and the More options rows. */
@Composable
internal fun settingsSearchTitleMatches(title: String): Boolean {
    val highlights = LocalSettingsSearchHighlight.current
    if (highlights.isEmpty()) return false
    if (highlights.contains(title)) return true
    fun normalized(value: String): String = value.lowercase(Locale.ROOT)
        .replace("colour", "color")
        .replace("optimisation", "optimization")
    fun words(value: String): Set<String> = Regex("[\\p{L}\\p{N}]+")
        .findAll(normalized(value)).map { it.value }.filter { it.length >= 3 }.toSet()
    val row = normalized(title)
    val rowWords = words(title)
    return highlights.any { candidate ->
        val c = normalized(candidate)
        c.isNotBlank() && (c == row || row.contains(c) || c.contains(row) ||
            words(candidate).any { it in rowWords })
    }
}

@Composable
internal fun MoreRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    toggle: Boolean = false,
    checked: Boolean = false,
    toggleEnabled: Boolean = true,
    onClick: () -> Unit
) {
    val tint = MaterialTheme.colorScheme.primary
    val highlighted = settingsSearchTitleMatches(title)
    /* Whole row tappable: flips a toggle row anywhere, opens a navigation row as before. */
    Row(
        Modifier.fillMaxWidth()
            .background(if (highlighted) tint.copy(alpha = 0.10f) else Color.Transparent)
            .clickable { onClick() }.padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(MaterialTheme.shapes.medium).background(tint.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (toggle) {
            /* ON/OFF in words beside the switch, so the state reads at a glance. */
            Text(
                if (checked) lx("ON", "চালু") else lx("OFF", "বন্ধ"),
                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                color = if (checked) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(34.dp)
            )
            Switch(checked = checked, onCheckedChange = { onClick() }, enabled = toggleEnabled, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
        }
        else Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    HorizontalDivider(Modifier.padding(start = 75.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
}

@Composable
internal fun MoreChoiceDialog(
    title: String,
    note: String = "",
    options: List<Pair<String, String>>,
    selected: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Tune, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(title) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                if (note.isNotBlank()) {
                    Text(note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 6.dp))
                }
                options.forEach { (value, label) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onPick(value) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = value == selected, onClick = { onPick(value) })
                        Text(label, fontSize = 13.5.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(lx("Close", "বন্ধ")) } }
    )
}

@Composable
internal fun DayChipRow(
    mask: Int,
    onToggle: (Int) -> Unit
) {
    val days = remember {
        listOf(
            Calendar.MONDAY to lx("Mon", "সোম"),
            Calendar.TUESDAY to lx("Tue", "মঙ্গল"),
            Calendar.WEDNESDAY to lx("Wed", "বুধ"),
            Calendar.THURSDAY to lx("Thu", "বৃহঃ"),
            Calendar.FRIDAY to lx("Fri", "শুক্র"),
            Calendar.SATURDAY to lx("Sat", "শনি"),
            Calendar.SUNDAY to lx("Sun", "রবি")
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        days.forEach { (day, label) ->
            val bit = 1 shl day
            val on = (mask and bit) != 0
            Surface(
                onClick = { onToggle(bit) },
                shape = RoundedCornerShape(50),
                color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    label,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.padding(vertical = 6.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun MoreOptionsBody(activity: MainActivity, searching: Boolean = false) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var version by remember { mutableIntStateOf(0) }
    var dlg by remember { mutableStateOf("") }
    fun bump() { version++; More2.uiTick++; activity.resumeTick++ }
    // read `version` so every row recomposes after a save
    val tick = version
    /* Collapsible sections: the first one starts open; while the Settings search is
       active every section expands so a matching row is never hidden. */
    var expandedSections by remember { mutableStateOf(setOf(0)) }
    fun sectionExpanded(i: Int) = searching || expandedSections.contains(i)
    fun toggleSection(i: Int) {
        expandedSections = if (expandedSections.contains(i)) expandedSections - i else expandedSections + i
    }
    val startTabOptions = listOf(
        "Calls" to lx("Calls", "কল তালিকা"),
        "Contacts" to lx("Contacts", "কন্টাক্ট"),
        "Favorites" to lx("Favorites", "প্রিয়"),
        "Messages" to lx("Messages", "মেসেজ")
    )

    MoreCollapsibleSection(lx("DIALER & FEEL", "ডায়ালার ও অনুভূতি"), sectionExpanded(0), { toggleSection(0) }) {
    val hapticLabels = listOf(lx("Off", "বন্ধ"), lx("Light", "হালকা"), lx("Normal", "স্বাভাবিক"), lx("Strong", "জোরালো"))
    MoreRow(
        Icons.Filled.Vibration,
        lx("Keypad vibration", "কীপ্যাড কম্পন"),
        remember(tick) { hapticLabels[MoreOpt.hapticMode(context)] },
        onClick = { dlg = "haptic" }
    )
    MoreRow(
        Icons.Filled.Home,
        lx("Start tab", "শুরুর ট্যাব"),
        remember(tick) { startTabOptions.firstOrNull { it.first == MoreOpt.startTab(context) }?.second ?: "Calls" },
        onClick = { dlg = "startTab" }
    )
    MoreRow(
        Icons.Filled.DateRange,
        lx("Date format in call history", "কল ইতিহাসে তারিখের ফরম্যাট"),
        remember(tick) { MoreOpt.dateFormatName(context) },
        onClick = { dlg = "dateFmt" }
    )
    MoreRow(
        Icons.Filled.ColorLens,
        lx("Custom accent & Material You", "কাস্টম রঙ ও Material You"),
        remember(tick) {
            when {
                MoreOpt.dynamicColor(context) -> "Material You"
                MoreOpt.customAccent(context) != 0 -> String.format(Locale.US, "#%06X", MoreOpt.customAccent(context) and 0xFFFFFF)
                else -> lx("App palette", "অ্যাপের প্যালেট")
            }
        },
        onClick = { dlg = "accent" }
    )

    }
    MoreCollapsibleSection(lx("RING & ALERTS", "রিং ও অ্যালার্ট"), sectionExpanded(1), { toggleSection(1) }) {
    MoreRow(
        Icons.Filled.VolumeUp,
        lx("Ring volume & increasing ring", "রিং ভলিউম ও ক্রমে বাড়া রিং"),
        remember(tick) {
            "${MoreOpt.ringVolumePct(context)}% · " + if (MoreOpt.increasingRing(context)) lx("crescendo on", "ধীরে বাড়বে") else lx("fixed", "একই ভলিউম")
        },
        onClick = { dlg = "ring" }
    )
    MoreRow(
        Icons.Filled.NotificationsActive,
        lx("Vibration pattern", "ভাইব্রেশনের ধরন"),
        remember(tick) { MoreOpt.vibrationName(context) },
        onClick = { dlg = "vibration" }
    )
    MoreRow(
        Icons.Filled.Bedtime,
        lx("Quiet hours: days & always-ring numbers", "কোয়ায়েট আওয়ার: দিন ও ব্যতিক্রম নম্বর"),
        remember(tick) {
            val m = MoreOpt.quietDayMask(context)
            val days = (1..7).count { (m and (1 shl it)) != 0 }
            "$days ${lx("day(s)", "দিন")} · ${MoreOpt.quietAlways(context).size} ${lx("always-ring", "ব্যতিক্রম")}"
        },
        onClick = { dlg = "quiet" }
    )
    MoreRow(
        Icons.Filled.RecordVoiceOver,
        lx("Caller announce voice", "কলার অ্যানাউন্স ভয়েস"),
        remember(tick) {
            val extra = buildList {
                if (MoreOpt.announceContactsOnly(context)) add(lx("contacts only", "শুধু কন্ট্যাক্ট"))
                if (MoreOpt.announceHeadsetOnly(context)) add(lx("headset only", "শুধু হেডসেট"))
            }.joinToString(" · ")
            "rate %.1f · pitch %.1f".format(Locale.US, MoreOpt.announceRate(context), MoreOpt.announcePitch(context)) +
                (if (extra.isNotBlank()) " · $extra" else "")
        },
        onClick = { dlg = "announce" }
    )
    MoreRow(
        Icons.Filled.Timer,
        lx("Auto-answer delay", "অটো-আনসারের দেরি"),
        remember(tick) {
            "${MoreOpt.autoAnswerDelayMs(context) / 1000}s" + (if (MoreOpt.autoAnswerHeadsetOnly(context)) " · " + lx("headset only", "শুধু হেডসেট") else "")
        },
        onClick = { dlg = "autoAnswer" }
    )

    }
    MoreCollapsibleSection(lx("CALLING & ROUTING", "কলিং ও রাউটিং"), sectionExpanded(2), { toggleSection(2) }) {
    MoreRow(
        Icons.Filled.AltRoute,
        lx("Time-based call route", "সময়ভিত্তিক কল রুট"),
        remember(tick) {
            if (MoreOpt.scheduleEnabled(context) && MoreOpt.scheduleRoute(context).isNotBlank()) {
                val m = MoreOpt.scheduleDays(context)
                val days = (1..7).count { (m and (1 shl it)) != 0 }
                "$days ${lx("day(s)", "দিন")} ${MoreOpt.hhmm(MoreOpt.scheduleStartMin(context))}–${MoreOpt.hhmm(MoreOpt.scheduleEndMin(context))} · ${MoreOpt.scheduleRoute(context)}"
            } else lx("Off · default routing applies", "বন্ধ · ডিফল্ট রুট চলবে")
        },
        onClick = { dlg = "schedule" }
    )
    MoreRow(
        Icons.Filled.Dialpad,
        lx("Dial rules (prefix / suffix / +880)", "ডায়াল নিয়ম (প্রিফিক্স / সাফিক্স / +880)"),
        remember(tick) {
            val pre = MoreOpt.dialPrefix(context)
            val suf = MoreOpt.dialSuffix(context)
            val parts = buildList {
                if (MoreOpt.countryAssist(context)) add("0→+880")
                if (pre.isNotBlank()) add("+$pre")
                if (suf.isNotBlank()) add("…$suf")
            }
            parts.joinToString(" · ").ifBlank { lx("None", "কিছু নেই") }
        },
        onClick = { dlg = "dialRules" }
    )
    MoreRow(
        Icons.Filled.Block,
        lx("Outgoing block & duration warning", "আউটগোয়িং ব্লক ও সময়ের সতর্কতা"),
        remember(tick) {
            val n = MoreOpt.blockedPrefixes(context).size
            val w = MoreOpt.durationWarnMin(context)
            val d = MoreOpt.dailyLimitMin(context)
            "$n ${lx("blocked prefix(es)", "ব্লকড প্রিফিক্স")} · " +
                (if (w > 0) "$w min" else lx("no warning", "সতর্কতা নেই")) +
                (if (d > 0) " · $d min/day" else "")
        },
        onClick = { dlg = "outBlock" }
    )
    MoreRow(
        Icons.Filled.VisibilityOff,
        lx("Incognito calls (SIP)", "ইনকগনিটো কল (SIP)"),
        lx("New SIP calls are not saved to history", "নতুন SIP কল হিস্টোরিতে সেভ হবে না"),
        toggle = true, checked = remember(tick) { MoreOpt.incognito(context) },
        onClick = { prefs.edit().putBoolean("more:incognito", !MoreOpt.incognito(context)).apply(); bump() }
    )

    }
    MoreCollapsibleSection(lx("SECURITY & PRIVACY", "নিরাপত্তা ও গোপনীয়তা"), sectionExpanded(3), { toggleSection(3) }) {
    MoreRow(
        Icons.Filled.Shield,
        lx("Whitelist mode (contacts + allowed numbers only)", "হোয়াইটলিস্ট মোড (শুধু কন্টাক্ট ও অনুমোদিত নম্বর)"),
        remember(tick) { if (MoreOpt.whitelistOn(context)) lx("On · everyone else is declined", "চালু · বাকিরা কাটবে") + " · ${MoreOpt.whitelistNumbers(context).size}" else lx("Off · normal blocking applies", "বন্ধ · সাধারণ ব্লকিং চলবে") },
        onClick = { dlg = "whitelist" }
    )
    MoreRow(
        Icons.Filled.PhoneDisabled,
        lx("Block private / hidden numbers", "প্রাইভেট / হিডেন নম্বর ব্লক"),
        lx("Callers without a number are declined", "নম্বর ছাড়া কলার কাটবে"),
        toggle = true, checked = remember(tick) { MoreOpt.blockPrivate(context) },
        onClick = { prefs.edit().putBoolean("more:blockPrivate", !MoreOpt.blockPrivate(context)).apply(); bump() }
    )
    MoreRow(
        Icons.Filled.Lock,
        lx("App lock timeout", "অ্যাপ লক টাইমআউট"),
        remember(tick) { MoreOpt.lockTimeoutName(prefs) },
        onClick = { dlg = "lockTimeout" }
    )
    MoreRow(
        Icons.Filled.Security,
        lx("Screenshot protection", "স্ক্রিনশট প্রোটেকশন"),
        lx("Screenshots and recents preview are blocked", "স্ক্রিনশট ও রিসেন্ট প্রিভিউ বন্ধ থাকবে"),
        toggle = true, checked = remember(tick) { MoreOpt.secureScreen(context) },
        onClick = { prefs.edit().putBoolean("more:secureScreen", !MoreOpt.secureScreen(context)).apply(); bump() }
    )

    }
    MoreCollapsibleSection(lx("DATA & EXPORT", "ডেটা ও এক্সপোর্ট"), sectionExpanded(4), { toggleSection(4) }) {
    MoreRow(
        Icons.Filled.Delete,
        lx("Auto-delete old recordings & SIP history", "পুরনো রেকর্ডিং ও SIP হিস্টোরি অটো-ডিলিট"),
        remember(tick) { val d = MoreOpt.autoDeleteDays(context); if (d > 0) lx("After $d days", "$d দিন পর") else lx("Off · keep everything", "বন্ধ · সব রাখা হবে") },
        onClick = { dlg = "autoDelete" }
    )
    MoreRow(
        Icons.Filled.FileDownload,
        lx("Export call log (CSV)", "কল লগ এক্সপোর্ট (CSV)"),
        remember(tick) { "${activity.callsCache.size} ${lx("calls · share as spreadsheet file", "টি কল · CSV ফাইল হিসেবে শেয়ার")}" },
        onClick = { MoreOpt.exportCallLogCsv(activity, activity.callsCache) }
    )
    }
    MoreOptions2Body(activity, searching)
    Spacer(Modifier.height(20.dp))

    /* ---------------- dialogs ---------------- */
    when (dlg) {
        "haptic" -> MoreChoiceDialog(
            title = lx("Keypad vibration", "কীপ্যাড কম্পন"),
            options = listOf("0" to lx("Off", "বন্ধ"), "1" to lx("Light", "হালকা"), "2" to lx("Normal", "স্বাভাবিক"), "3" to lx("Strong", "জোরালো")),
            selected = MoreOpt.hapticMode(context).toString(),
            onPick = { prefs.edit().putInt("more:haptic", it.toIntOrNull() ?: 2).apply(); bump(); dlg = ""; MoreOpt.keyHaptic(context) },
            onDismiss = { dlg = "" }
        )
        "startTab" -> MoreChoiceDialog(
            title = lx("Start tab", "শুরুর ট্যাব"),
            note = lx("The tab CallerX opens on (after the next app restart).", "অ্যাপ খুললে যে ট্যাব আগে দেখাবে (পরের বার খোলার সময়)।"),
            options = startTabOptions,
            selected = MoreOpt.startTab(context),
            onPick = { prefs.edit().putString("ui:startTab", it).apply(); bump(); dlg = "" },
            onDismiss = { dlg = "" }
        )
        "dateFmt" -> MoreChoiceDialog(
            title = lx("Date format in call history", "কল ইতিহাসে তারিখের ফরম্যাট"),
            options = listOf("0", "1", "2", "3", "4").map { v ->
                v to when (v) {
                    "1" -> "dd/MM/yyyy"
                    "2" -> "yyyy-MM-dd"
                    "3" -> "MM/dd/yyyy"
                    "4" -> "dd MMM yyyy"
                    else -> lx("Follow phone setting", "ফোনের সেটিং অনুযায়ী")
                }
            },
            selected = prefs.getInt("more:dateFmt", 0).toString(),
            onPick = { prefs.edit().putInt("more:dateFmt", it.toIntOrNull() ?: 0).apply(); bump(); dlg = "" },
            onDismiss = { dlg = "" }
        )
        "accent" -> {
            val cur = MoreOpt.customAccent(context)
            var hex by remember { mutableStateOf(if (cur != 0) String.format(Locale.US, "#%06X", cur and 0xFFFFFF) else "#3B82F6") }
            var dyn by remember { mutableStateOf(MoreOpt.dynamicColor(context)) }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.ColorLens, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Custom accent colour", "কাস্টম অ্যাকসেন্ট রঙ")) },
                text = {
                    Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                        Text(lx("Use any hex colour (#RRGGBB) or let Android 12+ pick colours from your wallpaper.", "যেকোনো hex রঙ (#RRGGBB) দিন, অথবা Android 12+ এ ওয়ালপেপার থেকে রঙ নিতে Material You চালু করুন।"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        val presets = listOf("#2563EB", "#16A34A", "#7C3AED", "#EA580C", "#DB2777", "#0D9488", "#DC2626", "#0891B2")
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            presets.forEach { h ->
                                val c = try { Color(android.graphics.Color.parseColor(h)) } catch (_: Throwable) { Color.Gray }
                                Box(
                                    Modifier.size(30.dp).clickable { hex = h; dyn = false }.padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(shape = RoundedCornerShape(50), color = c, modifier = Modifier.fillMaxSize()) {}
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = hex,
                            onValueChange = { hex = it.take(7) },
                            singleLine = true,
                            label = { Text(lx("Hex colour", "Hex রঙ")) },
                            shape = RoundedCornerShape(14.dp)
                        )
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Material You", fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text(lx("Android 12+ wallpaper colours", "Android 12+ ওয়ালপেপারের রঙ"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = dyn, onCheckedChange = { dyn = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (!dyn) {
                            try {
                                val parsed = android.graphics.Color.parseColor(hex.trim())
                                prefs.edit().putInt("theme:customAccent", parsed).apply()
                            } catch (_: Throwable) {
                                activity.errorMessage = lx("Colour must look like #RRGGBB", "রঙ #RRGGBB এর মতো হতে হবে")
                            }
                        }
                        prefs.edit().putBoolean("theme:dynamic", dyn).apply()
                        bump(); dlg = ""
                    }) { Text(lx("Apply", "প্রয়োগ")) }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "ring" -> {
            var vol by remember { mutableFloatStateOf(MoreOpt.ringVolumePct(context).toFloat()) }
            var inc by remember { mutableStateOf(MoreOpt.increasingRing(context)) }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.VolumeUp, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Ring volume", "রিং ভলিউম")) },
                text = {
                    Column {
                        Text("${vol.roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Slider(value = vol, onValueChange = { vol = it }, valueRange = 10f..100f, steps = 8)
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(lx("Increasing ring", "ক্রমে বাড়া রিং"), fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text(lx("Starts softly and rises to full over ~8 seconds", "ধীরে শুরু হয়ে ~৮ সেকেন্ডে পূর্ণ ভলিউমে ওঠে"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = inc, onCheckedChange = { inc = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val pct = vol.roundToInt().coerceIn(10, 100)
                        /* 95%+ is "Louder ringtone" in Settings → Audio: keep the two in sync. */
                        prefs.edit().putInt("more:ringVolume", pct)
                            .putBoolean("setting:ringLouder", pct >= 95)
                            .putBoolean("more:increasingRing", inc).apply()
                        bump(); dlg = ""
                    }) { Text(lx("Save", "সেভ")) }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "vibration" -> MoreChoiceDialog(
            title = lx("Vibration pattern", "ভাইব্রেশনের ধরন"),
            options = listOf("0" to lx("Short buzz", "ছোট ভাইব্রেশন"), "1" to lx("Double buzz", "ডাবল ভাইব্রেশন"), "2" to lx("Long buzz", "দীর্ঘ ভাইব্রেশন"), "3" to lx("Heartbeat", "হার্টবিট"), "4" to lx("Rapid", "দ্রুত"), "5" to lx("Gentle", "মৃদু")),
            selected = prefs.getInt("setting:vibration", 1).toString(),
            onPick = { prefs.edit().putInt("setting:vibration", it.toIntOrNull() ?: 1).apply(); bump(); dlg = "" },
            onDismiss = { dlg = "" }
        )
        "quiet" -> {
            var mask by remember { mutableIntStateOf(MoreOpt.quietDayMask(context)) }
            var always by remember { mutableStateOf(MoreOpt.quietAlways(context).joinToString(", ")) }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.Bedtime, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Quiet hours", "কোয়ায়েট আওয়ার")) },
                text = {
                    Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                        Text(lx("Pick which days quiet hours run (turn Quiet hours on in Audio settings first).", "কোন দিনগুলোতে কোয়ায়েট আওয়ার চলবে বাছুন (আগে Audio সেটিংসে Quiet hours চালু করুন)।"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        DayChipRow(mask = mask) { bit -> mask = mask xor bit }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = always,
                            onValueChange = { always = it },
                            label = { Text(lx("Always ring during quiet hours", "কোয়ায়েট আওয়ারেও যাদের রিং হবে")) },
                            placeholder = { Text("01711*, +88017…, 999") },
                            minLines = 2, maxLines = 3,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Text(lx("Numbers separated by commas; * matches a prefix.", "কমা দিয়ে আলাদা করুন; * দিয়ে প্রিফিক্স বোঝায়।"), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putInt("more:quietDays", mask)
                            .putString("more:quietAlways", always.split(',', '\n', ';').map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(","))
                            .apply()
                        bump(); dlg = ""
                    }) { Text(lx("Save", "সেভ")) }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "announce" -> {
            var rate by remember { mutableFloatStateOf(MoreOpt.announceRate(context)) }
            var pitch by remember { mutableFloatStateOf(MoreOpt.announcePitch(context)) }
            var contactsOnly by remember { mutableStateOf(MoreOpt.announceContactsOnly(context)) }
            var headsetOnly by remember { mutableStateOf(MoreOpt.announceHeadsetOnly(context)) }
            fun applyAnnounce() {
                prefs.edit().putFloat("more:announceRate", rate).putFloat("more:announcePitch", pitch)
                    .putBoolean("more:announceContactsOnly", contactsOnly).putBoolean("more:announceHeadsetOnly", headsetOnly).apply()
            }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.RecordVoiceOver, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Caller announce voice", "কলার অ্যানাউন্স ভয়েস")) },
                text = {
                    Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                        Text(lx("Turn announce on in Calling & SIM → Smart features.", "Calling & SIM → Smart features থেকে অ্যানাউন্স চালু করুন।"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Speed · %.1fx".format(Locale.US, rate), fontSize = 12.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
                        Slider(value = rate, onValueChange = { rate = it }, valueRange = 0.6f..1.6f)
                        Text("Pitch · %.1f".format(Locale.US, pitch), fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                        Slider(value = pitch, onValueChange = { pitch = it }, valueRange = 0.6f..1.6f)
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(lx("Announce contacts only", "শুধু কন্ট্যাক্টের নাম বলবে"), fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(checked = contactsOnly, onCheckedChange = { contactsOnly = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(lx("Only on headset / Bluetooth", "শুধু হেডসেট / ব্লুটুথে"), fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(checked = headsetOnly, onCheckedChange = { headsetOnly = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                    }
                },
                confirmButton = {
                    Row {
                        TextButton(onClick = { applyAnnounce(); bump(); VoiceAnnounce.sample(context) }) { Text(lx("Test", "পরীক্ষা")) }
                        TextButton(onClick = { applyAnnounce(); bump(); dlg = "" }) { Text(lx("Save", "সেভ")) }
                    }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "autoAnswer" -> {
            var sec by remember { mutableFloatStateOf((MoreOpt.autoAnswerDelayMs(context) / 1000).toFloat()) }
            var headsetOnly by remember { mutableStateOf(MoreOpt.autoAnswerHeadsetOnly(context)) }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.Timer, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Auto-answer delay", "অটো-আনসারের দেরি")) },
                text = {
                    Column {
                        Text(lx("Turn auto answer on and add numbers in Smart features.", "Smart features থেকে অটো-আনসার চালু করে নম্বর যোগ করুন।"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${sec.roundToInt()}s", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                        Slider(value = sec, onValueChange = { sec = it }, valueRange = 0f..10f, steps = 9)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(lx("Only when headset / Bluetooth is connected", "শুধু হেডসেট / ব্লুটুথ থাকলে"), fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(checked = headsetOnly, onCheckedChange = { headsetOnly = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putInt("more:autoAnswerDelay", (sec.roundToInt() * 1000).coerceIn(0, 10000))
                            .putBoolean("more:autoAnswerHeadset", headsetOnly).apply()
                        bump(); dlg = ""
                    }) { Text(lx("Save", "সেভ")) }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "schedule" -> {
            var on by remember { mutableStateOf(MoreOpt.scheduleEnabled(context)) }
            var mask by remember { mutableIntStateOf(MoreOpt.scheduleDays(context)) }
            var startMin by remember { mutableIntStateOf(MoreOpt.scheduleStartMin(context)) }
            var endMin by remember { mutableIntStateOf(MoreOpt.scheduleEndMin(context)) }
            val routes = remember(activity.accountsTick, activity.resumeTick) {
                listOf("SIP", "SIM 1", "SIM 2").filter { activity.routeAvailable(it) }.ifEmpty { listOf("SIP") }
            }
            var route by remember { mutableStateOf(MoreOpt.scheduleRoute(context).ifBlank { routes.first() }) }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.AltRoute, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Time-based call route", "সময়ভিত্তিক কল রুট")) },
                text = {
                    Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState())) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(lx("Use this route inside the window", "এই সময়ের মধ্যে এই রুট ব্যবহার হবে"), fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(checked = on, onCheckedChange = { on = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                        Spacer(Modifier.height(6.dp))
                        DayChipRow(mask = mask) { bit -> mask = mask xor bit }
                        Text("From ${MoreOpt.hhmm(startMin)}", fontSize = 12.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 10.dp))
                        Slider(value = (startMin / 15).toFloat(), onValueChange = { startMin = (it.roundToInt() * 15).coerceIn(0, 1425) }, valueRange = 0f..95f, steps = 94)
                        Text("Until ${MoreOpt.hhmm(endMin)}", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                        Slider(value = (endMin / 15).toFloat(), onValueChange = { endMin = (it.roundToInt() * 15).coerceIn(0, 1425) }, valueRange = 0f..95f, steps = 94)
                        Text(lx("Route", "রুট"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            routes.forEach { r ->
                                val chosen = route == r
                                Surface(
                                    onClick = { route = r },
                                    shape = RoundedCornerShape(50),
                                    color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(r, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (chosen) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                                }
                            }
                        }
                        Text(lx("Calls from a number with its own saved route still follow that route.", "নিজস্ব সেভ করা রুট আছে এমন নম্বরের কল আগের মতো সেই রুটেই যাবে।"), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putBoolean("more:schedOn", on).putInt("more:schedDays", mask)
                            .putInt("more:schedStart", startMin).putInt("more:schedEnd", endMin)
                            .putString("more:schedRoute", route).apply()
                        bump(); dlg = ""
                    }) { Text(lx("Save", "সেভ")) }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "dialRules" -> {
            var prefix by remember { mutableStateOf(MoreOpt.dialPrefix(context)) }
            var suffix by remember { mutableStateOf(MoreOpt.dialSuffix(context)) }
            var assist by remember { mutableStateOf(MoreOpt.countryAssist(context)) }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.Dialpad, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Dial rules", "ডায়াল নিয়ম")) },
                text = {
                    Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                        OutlinedTextField(
                            value = prefix, onValueChange = { prefix = it.filter { c -> c.isDigit() || c == '+' || c == '*' || c == '#' } },
                            singleLine = true, label = { Text(lx("Prefix (e.g. 9 for an outside line)", "প্রিফিক্স (যেমন বাইরের লাইনে 9)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = suffix, onValueChange = { suffix = it.filter { c -> c.isDigit() || c == '+' || c == '*' || c == '#' } },
                            singleLine = true, label = { Text(lx("Suffix (e.g. #)", "সাফিক্স (যেমন #)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(lx("Turn 01… into +8801…", "01… কে +8801… বানাও"), fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text(lx("Applies to numbers starting with a single 0", "একটি 0 দিয়ে শুরু হওয়া নম্বরে প্রযোজ্য"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = assist, onCheckedChange = { assist = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                        Text(lx("Applied when you press Call. SIP number-format retries still work on top of this.", "কল চাপলে প্রয়োগ হবে। SIP-এর নিজস্ব ফরম্যাট রিট্রাই আগের মতোই কাজ করবে।"), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putString("more:dialPrefix", prefix.trim()).putString("more:dialSuffix", suffix.trim())
                            .putBoolean("more:countryAssist", assist).apply()
                        bump(); dlg = ""
                    }) { Text(lx("Save", "সেভ")) }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "outBlock" -> {
            var blocked by remember { mutableStateOf(MoreOpt.blockedPrefixes(context).joinToString(", ")) }
            var warn by remember { mutableFloatStateOf(MoreOpt.durationWarnMin(context).toFloat()) }
            var daily by remember { mutableFloatStateOf(MoreOpt.dailyLimitMin(context).toFloat()) }
            var endVib by remember { mutableStateOf(MoreOpt.vibrateOnEnd(context)) }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.Block, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Outgoing block & warning", "আউটগোয়িং ব্লক ও সতর্কতা")) },
                text = {
                    Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                        OutlinedTextField(
                            value = blocked, onValueChange = { blocked = it },
                            label = { Text(lx("Blocked outgoing prefixes", "ব্লকড আউটগোয়িং প্রিফিক্স")) },
                            placeholder = { Text("900, 00, +92*") },
                            minLines = 2, maxLines = 3, shape = RoundedCornerShape(14.dp)
                        )
                        Text(lx("Comma separated; * matches a prefix. Matching calls are never placed.", "কমা দিয়ে আলাদা; * দিয়ে প্রিফিক্স। মিললে কল যাবে না।"), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                        Text(if (warn.roundToInt() <= 0) lx("Call duration warning: off", "কল সময়ের সতর্কতা: বন্ধ") else lx("Warn after ${warn.roundToInt()} min", "${warn.roundToInt()} মিনিট পর সতর্ক করবে"), fontSize = 12.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 12.dp))
                        Slider(value = warn, onValueChange = { warn = it }, valueRange = 0f..60f, steps = 11)
                        Text(if (daily.roundToInt() <= 0) lx("Daily call limit: off", "দৈনিক কল সীমা: বন্ধ") else lx("Block outgoing after ${daily.roundToInt()} min today", "আজ ${daily.roundToInt()} মিনিটের পর আউটগোয়িং কল বন্ধ"), fontSize = 12.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 6.dp))
                        Slider(value = daily, onValueChange = { daily = it }, valueRange = 0f..120f, steps = 23)
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(lx("Vibrate when a call ends", "কল শেষ হলে ভাইব্রেট করবে"), fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(checked = endVib, onCheckedChange = { endVib = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val w = ((warn.roundToInt() + 2) / 5) * 5
                        val d = ((daily.roundToInt() + 2) / 5) * 5
                        prefs.edit().putString("more:blockOut", blocked.split(',', '\n', ';').map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(","))
                            .putInt("more:warnMin", w.coerceIn(0, 60))
                            .putInt("more:dailyLimit", d.coerceIn(0, 120))
                            .putBoolean("more:vibrateEnd", endVib).apply()
                        bump(); dlg = ""
                    }) { Text(lx("Save", "সেভ")) }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "whitelist" -> {
            var on by remember { mutableStateOf(MoreOpt.whitelistOn(context)) }
            var nums by remember { mutableStateOf(MoreOpt.whitelistNumbers(context).joinToString(", ")) }
            AlertDialog(
                onDismissRequest = { dlg = "" },
                icon = { Icon(Icons.Filled.Shield, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Whitelist mode", "হোয়াইটলিস্ট মোড")) },
                text = {
                    Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                        Text(lx("When on, only numbers saved in Contacts and the list below can ring. Everyone else is declined (SIP and SIM calls).", "চালু থাকলে শুধু কন্টাক্টে থাকা ও নিচের তালিকার নম্বর রিং করবে। বাকিরা কাটবে (SIP ও SIM কল)।"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(lx("Whitelist mode on", "হোয়াইটলিস্ট মোড চালু"), fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                            Switch(checked = on, onCheckedChange = { on = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                        OutlinedTextField(
                            value = nums, onValueChange = { nums = it },
                            label = { Text(lx("Allowed numbers (wildcards allowed)", "অনুমোদিত নম্বর (ওয়াইল্ডকার্ড চলবে)")) },
                            placeholder = { Text("+88017*, 999") },
                            minLines = 2, maxLines = 4, shape = RoundedCornerShape(14.dp)
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putBoolean("more:whitelist", on)
                            .putString("more:whiteList", nums.split(',', '\n', ';').map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(","))
                            .apply()
                        bump(); dlg = ""
                    }) { Text(lx("Save", "সেভ")) }
                },
                dismissButton = { TextButton(onClick = { dlg = "" }) { Text(lx("Cancel", "বাতিল")) } }
            )
        }
        "lockTimeout" -> MoreChoiceDialog(
            title = lx("App lock timeout", "অ্যাপ লক টাইমআউট"),
            note = lx("How long after leaving the app the PIN is needed again.", "অ্যাপ থেকে বের হওয়ার কতক্ষণ পর আবার পিন লাগবে।"),
            options = listOf("0", "1", "2", "3", "4").map { v ->
                v to when (v) {
                    "0" -> lx("Immediately", "সাথে সাথে")
                    "1" -> lx("After 5 seconds", "৫ সেকেন্ড পর")
                    "3" -> lx("After 1 minute", "১ মিনিট পর")
                    "4" -> lx("After 5 minutes", "৫ মিনিট পর")
                    else -> lx("After 30 seconds", "৩০ সেকেন্ড পর")
                }
            },
            selected = prefs.getInt("more:lockTimeout", 2).toString(),
            onPick = { prefs.edit().putInt("more:lockTimeout", it.toIntOrNull() ?: 2).apply(); bump(); dlg = "" },
            onDismiss = { dlg = "" }
        )
        "autoDelete" -> MoreChoiceDialog(
            title = lx("Auto-delete old data", "পুরনো ডেটা অটো-ডিলিট"),
            note = lx("Deletes saved call recordings and SIP history older than this. Runs when the app starts.", "এই সময়ের চেয়ে পুরনো কল রেকর্ডিং ও SIP হিস্টোরি মুছে যাবে। অ্যাপ চালু হলে কাজ করে।"),
            options = listOf("0", "7", "30", "60", "90").map { v ->
                v to if (v == "0") lx("Off · keep everything", "বন্ধ · সব রাখা হবে") else lx("After $v days", "$v দিন পর")
            },
            selected = prefs.getInt("more:autoDeleteDays", 0).toString(),
            onPick = {
                prefs.edit().putInt("more:autoDeleteDays", it.toIntOrNull() ?: 0).apply()
                Thread { try { MoreOpt.cleanupOldData(context) } catch (_: Throwable) { } }.start()
                bump(); dlg = ""
            },
            onDismiss = { dlg = "" }
        )
    }
}
