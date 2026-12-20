package com.callerx.app

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.app.PendingIntent
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.ConnectivityManager
import android.net.Network
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.PowerManager
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.CallLog
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import android.provider.Telephony
import android.telecom.PhoneAccount
import android.telecom.TelecomManager
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import android.view.TextureView
import android.view.View
import android.view.WindowManager
import java.io.File
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontFamily
import androidx.core.app.ActivityCompat
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import org.linphone.core.*

private val Palette = listOf(
    Color(0xFF0087FF), Color(0xFF16845B), Color(0xFF7053B5), Color(0xFFD47622),
    Color(0xFFC34F86), Color(0xFF455FC2), Color(0xFF168C8C), Color(0xFFCA4545), Color(0xFF68717D)
)
private val PaletteNames = listOf("Blue", "Green", "Purple", "Orange", "Pink", "Indigo", "Teal", "Red", "Gray")
private fun avatarTint(key: String, fallback: Color): Color {
    val clean = key.trim()
    if (clean.isBlank()) return fallback
    val idx = (clean.hashCode().and(0x7fffffff)) % Palette.size
    return Palette[idx]
}
private fun openAddContact(context: Context, number: String = "", name: String = "") {
    try {
        val i = Intent(ContactsContract.Intents.Insert.ACTION).apply {
            type = ContactsContract.Contacts.CONTENT_TYPE
            if (number.isNotBlank()) putExtra(ContactsContract.Intents.Insert.PHONE, number)
            if (name.isNotBlank() && name != number) putExtra(ContactsContract.Intents.Insert.NAME, name)
        }
        context.startActivity(i)
    } catch (_: Exception) {
        Toast.makeText(context, "No contacts app is available on this device.", Toast.LENGTH_SHORT).show()
    }
}
/* One entry of the live call list shown on the call screen. */
data class CallSummary(val number: String, val state: String, val active: Boolean)

data class Person(val name: String, val number: String, val initials: String, val verified: Boolean = false, val spam: Boolean = false, val time: String = "", val callType: Int = 0, val source: String = "", val dur: Long = 0, val ts: Long = 0L, val photoUri: String = "")
/* One measured SIP call, kept for the "Call quality" screen (max 30 entries). */
data class QualityEntry(
    val name: String, val number: String, val ts: Long,
    val jitterMs: Float, val rttMs: Float, val loss: Float,
    val downKbps: Float, val upKbps: Float, val srtp: String
) {
    /** MOS estimate (1.0–4.5) from the measured RTT, loss and jitter — an estimate, not a probe. */
    val mos: Float
        get() {
            var m = 4.5f
            m -= when { rttMs > 400f -> 1.2f; rttMs > 250f -> 0.7f; rttMs > 150f -> 0.3f; else -> 0f }
            m -= when { loss > 8f -> 1.6f; loss > 3f -> 0.9f; loss > 1f -> 0.4f; else -> 0f }
            m -= when { jitterMs > 150f -> 0.9f; jitterMs > 80f -> 0.4f; else -> 0f }
            if (downKbps > 0.01f && downKbps < 12f) m -= 0.4f
            return m.coerceIn(1f, 4.5f)
        }
}

data class SipAccount(val name: String, val user: String, val pass: String, val domain: String, val port: String, val transport: String, val proxy: String, val displayName: String, val autoBoot: Boolean, val enabled: Boolean, val isDefault: Boolean)

private fun loadContacts(context: Context): List<Person> {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return emptyList()
    val result = mutableListOf<Person>()
    context.contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER, ContactsContract.CommonDataKinds.Phone.PHOTO_URI),
        null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " COLLATE NOCASE"
    )?.use { c ->
        while (c.moveToNext()) {
            val name = c.getString(0).orEmpty()
            val number = c.getString(1).orEmpty()
            result.add(Person(name.ifBlank { number }, number, name.firstOrNull()?.toString() ?: "?", photoUri = c.getString(2).orEmpty()))
        }
    }
    return result.distinctBy { it.number }
}
private fun loadCallLog(context: Context): List<Person> {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) return emptyList()
    val result = mutableListOf<Person>()
    val subSlots = try { context.getSystemService(SubscriptionManager::class.java).activeSubscriptionInfoList.orEmpty().associate { it.subscriptionId.toString() to (it.simSlotIndex + 1) } } catch (_: Exception) { emptyMap() }
    context.contentResolver.query(CallLog.Calls.CONTENT_URI, arrayOf(CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.DATE, CallLog.Calls.TYPE, CallLog.Calls.PHONE_ACCOUNT_ID, CallLog.Calls.DURATION), null, null, CallLog.Calls.DATE + " DESC")?.use { c ->
        while (c.moveToNext()) {
            val name = c.getString(0).orEmpty(); val number = c.getString(1).orEmpty(); val date = c.getLong(2); val accountId = c.getString(4).orEmpty(); val dur = c.getLong(5)
            val source = subSlots[accountId]?.let { "SIM $it" } ?: if (accountId.isNotBlank() && !accountId.all { it.isDigit() }) "SIP" else "SIM 1"
            result.add(Person(name.ifBlank { number }, number, name.firstOrNull()?.toString() ?: "?", time = callLogTime(context, date), callType = c.getInt(3), source = source, dur = dur, ts = date))
        }
    }
    return result
}
/** Call-history time label; Settings → Calling can force 24-hour times. */
private fun callLogTime(context: Context, ts: Long): String = try {
    if (context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:time24", false)) {
        java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(Date(ts))
    } else DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(ts))
} catch (_: Exception) { "" }

private fun loadSms(context: Context): List<Pair<String,String>> {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) return emptyList()
    val rows = mutableListOf<Pair<String,String>>()
    try {
        context.contentResolver.query(Telephony.Sms.Inbox.CONTENT_URI, arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY), null, null, Telephony.Sms.DATE + " DESC")?.use { c -> while (c.moveToNext() && rows.size < 1500) rows.add((c.getString(0).orEmpty()) to c.getString(1).orEmpty()) }
    } catch (_: SecurityException) { }
    return rows
}
private fun fmtDur(sec: Long): String {
    if (sec <= 0) return ""
    val m = sec / 60; val s = sec % 60
    return if (m > 0) "${m}m ${s}s" else "${s}s"
}

/* ---------- SIP calls are kept in our own history so they survive a cleared keypad ---------- */
internal fun buildSipLogSourceLabel(liveLabel: String, savedLabel: String, accountKey: String): String {
    val label = liveLabel.trim()
        .ifBlank { savedLabel.trim() }
        .ifBlank { accountKey.substringBefore("@").trim() }
    return if (label.isNotBlank()) "SIP · $label" else "SIP"
}

internal fun formatSipLogSource(context: Context, accountKey: String, accountLabel: String): String =
    buildSipLogSourceLabel(sipAccountLabel(context, accountKey), accountLabel, accountKey)

internal fun loadSipLog(context: Context): List<Person> {
    return try {
        val arr = JSONArray(context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("sip_log", "[]") ?: "[]")
        val rows = mutableListOf<Person>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val number = o.optString("number"); if (number.isBlank()) continue
            val name = o.optString("name").ifBlank { number }
            val ts = o.optLong("ts", 0L)
            val source = formatSipLogSource(
                context,
                o.optString("accountKey"),
                o.optString("account")
            )
            rows.add(Person(name, number, name.firstOrNull()?.toString() ?: "?",
                time = if (ts > 0) callLogTime(context, ts) else "",
                callType = o.optInt("type", CallLog.Calls.OUTGOING_TYPE), source = source, dur = o.optLong("dur", 0L), ts = ts))
        }
        rows
    } catch (_: Exception) { emptyList() }
}

/* Writes one SIP call into our own history. Kept top-level (not an Activity method) so the
   engine can still log a call when Android destroyed the Activity in the background — that
   was the reason the last number sometimes never appeared in the call log. */
internal fun appendSipLog(
    context: Context,
    number: String,
    name: String,
    incoming: Boolean,
    answered: Boolean,
    durationSec: Long,
    accountKey: String = "",
    accountLabel: String = ""
) {
    val clean = number.filter { it.isDigit() || it == '+' }
    if (clean.isBlank()) return
    try {
        val prefs = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString("sip_log", "[]") ?: "[]")
        val resolvedLabel = accountLabel.trim()
            .ifBlank { sipAccountLabel(context, accountKey) }
            .ifBlank { accountKey.substringBefore("@").trim() }
        val o = JSONObject()
        o.put("number", clean)
        o.put("name", name.ifBlank { clean })
        o.put("ts", System.currentTimeMillis())
        o.put("type", if (!incoming) CallLog.Calls.OUTGOING_TYPE else if (answered) CallLog.Calls.INCOMING_TYPE else CallLog.Calls.MISSED_TYPE)
        o.put("dur", durationSec.coerceAtLeast(0L))
        if (accountKey.isNotBlank()) o.put("accountKey", accountKey.trim())
        if (resolvedLabel.isNotBlank()) o.put("account", resolvedLabel)
        arr.put(o)
        val trimmed = JSONArray()
        for (i in maxOf(0, arr.length() - 300) until arr.length()) trimmed.put(arr.get(i))
        prefs.edit().putString("sip_log", trimmed.toString()).apply()
    } catch (_: Exception) { }
}

/* The row is written when the call STARTS and only updated when it ends. If Android kills the
   app during the call (or the call is still ringing), the number is already in the history
   instead of disappearing — the "last call number is missing" bug. */
internal fun beginSipLog(
    context: Context,
    number: String,
    name: String,
    incoming: Boolean,
    accountKey: String = "",
    accountLabel: String = ""
): Long {
    val clean = number.filter { it.isDigit() || it == '+' }
    if (clean.isBlank()) return 0L
    return try {
        val prefs = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString("sip_log", "[]") ?: "[]")
        val ts = System.currentTimeMillis()
        val resolvedLabel = accountLabel.trim()
            .ifBlank { sipAccountLabel(context, accountKey) }
            .ifBlank { accountKey.substringBefore("@").trim() }
        val o = JSONObject()
        o.put("number", clean)
        o.put("name", name.ifBlank { clean })
        o.put("ts", ts)
        /* 0 = still in progress, so a ringing call is not counted as a missed call. */
        o.put("type", if (incoming) 0 else CallLog.Calls.OUTGOING_TYPE)
        o.put("dur", 0L)
        if (accountKey.isNotBlank()) o.put("accountKey", accountKey.trim())
        if (resolvedLabel.isNotBlank()) o.put("account", resolvedLabel)
        arr.put(o)
        val trimmed = JSONArray()
        for (i in maxOf(0, arr.length() - 300) until arr.length()) trimmed.put(arr.get(i))
        prefs.edit().putString("sip_log", trimmed.toString()).apply()
        ts
    } catch (_: Exception) { 0L }
}

internal fun finishSipLog(
    context: Context,
    ts: Long,
    incoming: Boolean,
    answered: Boolean,
    durationSec: Long,
    name: String,
    number: String,
    accountKey: String = "",
    accountLabel: String = ""
) {
    if (ts <= 0L) return
    try {
        val prefs = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString("sip_log", "[]") ?: "[]")
        val resolvedLabel = accountLabel.trim()
            .ifBlank { sipAccountLabel(context, accountKey) }
            .ifBlank { accountKey.substringBefore("@").trim() }
        var changed = false
        for (i in arr.length() - 1 downTo 0) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optLong("ts", 0L) != ts) continue
            o.put("type", if (!incoming) CallLog.Calls.OUTGOING_TYPE else if (answered) CallLog.Calls.INCOMING_TYPE else CallLog.Calls.MISSED_TYPE)
            o.put("dur", durationSec.coerceAtLeast(0L))
            if (number.isNotBlank()) o.put("number", number.filter { it.isDigit() || it == '+' })
            if (name.isNotBlank()) o.put("name", name)
            if (accountKey.isNotBlank()) o.put("accountKey", accountKey.trim())
            if (resolvedLabel.isNotBlank()) o.put("account", resolvedLabel)
            changed = true
            break
        }
        if (changed) prefs.edit().putString("sip_log", arr.toString()).apply()
    } catch (_: Exception) { }
}

/* Drops the "in progress" row of an attempt that never connected (dial-plan retry), so a
   rejected INVITE never shows up as a call in the history. */
internal fun removeSipLogRow(context: Context, ts: Long) {
    if (ts <= 0L) return
    try {
        val prefs = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
        val arr = JSONArray(prefs.getString("sip_log", "[]") ?: "[]")
        val kept = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optLong("ts", 0L) == ts) continue
            kept.put(o)
        }
        prefs.edit().putString("sip_log", kept.toString()).apply()
    } catch (_: Exception) { }
}

/** Human label of a SIP account from its `user@domain` key (used by call notices). */
internal fun sipAccountLabel(context: Context, accountKey: String): String {
    if (accountKey.isBlank()) return ""
    return try {
        loadSipAccounts(context).firstOrNull {
            "${it.user.trim()}@${it.domain.trim()}".equals(accountKey.trim(), ignoreCase = true)
        }?.let { acc -> listOf(acc.displayName, acc.name, acc.user).firstOrNull { it.isNotBlank() } }.orEmpty()
    } catch (_: Exception) { "" }
}

/* Merge the system call log with our SIP history, newest first, without duplicate rows. */
private fun mergeCallLogs(system: List<Person>, sip: List<Person>): List<Person> {
    val combined = mutableListOf<Person>()
    combined.addAll(system)
    sip.forEach { s ->
        val dup = system.any { digitsOnly(it.number) == digitsOnly(s.number) && it.ts > 0 && s.ts > 0 && kotlin.math.abs(it.ts - s.ts) < 8000L }
        if (!dup) combined.add(s)
    }
    return combined.sortedByDescending { it.ts }
}

/* ---------- Smooth, forgiving search matching ---------- */
private val T9_MAP = mapOf(
    'a' to '2', 'b' to '2', 'c' to '2', 'd' to '3', 'e' to '3', 'f' to '3',
    'g' to '4', 'h' to '4', 'i' to '4', 'j' to '5', 'k' to '5', 'l' to '5',
    'm' to '6', 'n' to '6', 'o' to '6', 'p' to '7', 'q' to '7', 'r' to '7', 's' to '7',
    't' to '8', 'u' to '8', 'v' to '8', 'w' to '9', 'x' to '9', 'y' to '9', 'z' to '9'
)
internal fun digitsOnly(s: String) = s.filter { it.isDigit() }
private fun toT9(s: String) = buildString { for (ch in s.lowercase()) { val d = T9_MAP[ch]; if (d != null) append(d) else if (ch.isDigit()) append(ch) } }

private fun relDay(ts: Long): String {
    if (ts <= 0L) return ""
    val now = java.util.Calendar.getInstance()
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = ts }
    val sameYear = cal.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR)
    return when {
        sameYear && cal.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR) -> "Today"
        sameYear && cal.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR) - 1 -> "Yesterday"
        else -> DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(ts))
    }
}

/* Canonical digits for forgiving number search: +8801712345678, 8801712345678,
   01712345678 and 1712345678 all become the same key, so any of them finds the others. */
private fun loadRecentSearches(prefs: android.content.SharedPreferences): List<String> =
    try {
        val arr = JSONArray(prefs.getString("search:recent", "[]") ?: "[]")
        (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
    } catch (_: Exception) { emptyList() }

private fun saveRecentSearch(prefs: android.content.SharedPreferences, query: String) {
    val clean = query.trim()
    if (clean.isBlank()) return
    try {
        val list = (listOf(clean) + loadRecentSearches(prefs).filter { !it.equals(clean, true) }).take(5)
        prefs.edit().putString("search:recent", JSONArray(list).toString()).apply()
    } catch (_: Exception) { }
}

internal fun canonicalDigits(s: String): String {
    var d = digitsOnly(s)
    if (d.startsWith("00")) d = d.drop(2)
    if (d.startsWith("880")) d = d.drop(3)
    else if (d.startsWith("88") && d.length > 10) d = d.drop(2)
    if (d.startsWith("0")) d = d.drop(1)
    return d
}

private fun nameInitials(name: String): String =
    name.split(" ", ",", ";").filter { it.isNotBlank() }.mapNotNull { it.firstOrNull()?.lowercaseChar() }.joinToString("")

private fun matchesQuery(name: String, number: String, rawQuery: String): Boolean {
    val q = rawQuery.trim()
    if (q.isEmpty()) return true
    val lq = q.lowercase()
    if (name.contains(q, true)) return true
    // multi-word name search: every typed word must appear ("rakib has" -> Rakib Hasan)
    val words = lq.split(" ", ",", ";").filter { it.isNotBlank() }
    if (words.size > 1 && words.all { name.lowercase().contains(it) }) return true
    val digits = digitsOnly(number)
    val qDigits = digitsOnly(q)
    if (qDigits.isNotEmpty()) {
        if (digits.contains(qDigits)) return true
        val canon = canonicalDigits(number)
        val qCanon = canonicalDigits(q)
        if (qCanon.isNotEmpty() && canon.contains(qCanon)) return true
        if (qCanon.length >= 4 && canon.endsWith(qCanon)) return true
        // true T9: typed digits find a contact by name (72446 -> "rahi…")
        if (q.all { it.isDigit() } && q.length >= 2) {
            val nameT9 = toT9(name)
            if (nameT9.isNotEmpty() && nameT9.contains(qDigits)) return true
        }
    }
    if (q.any { it.isLetter() }) {
        val t9 = toT9(q)
        if (t9.isNotEmpty() && digits.contains(t9)) return true           // typed letters -> number digits
        val initials = nameInitials(name)
        val lettersOnly = lq.filter { it.isLetter() }
        if (lettersOnly.length > 1 && initials.contains(lettersOnly)) return true   // "rh" -> Rakib Hasan
    }
    return false
}

/* ---------- SIP accounts + blocked numbers: shared by Activity, engine and boot receiver ---------- */
/* Parsed once per change: this is called for every visible call row (account labels), and each password
   is a Keystore decryption, which must not repeat on every recomposition. SharedPreferences hands back the
   same String instance until the value changes. */
@Volatile private var sipAccountsRawCache: String? = null
@Volatile private var sipAccountsCache: List<SipAccount> = emptyList()

internal fun loadSipAccounts(context: Context): List<SipAccount> {
    return try {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("sip_accounts", "[]") ?: "[]"
        if (raw === sipAccountsRawCache) return sipAccountsCache
        val arr = JSONArray(raw)
        val parsed = (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SipAccount(o.optString("name"), o.optString("user"), SecretBox.decryptOrKeep(o.optString("pass")), o.optString("domain"),
                o.optString("port", "5060"), o.optString("transport", "UDP"), o.optString("proxy"), o.optString("displayName"),
                o.optBoolean("autoBoot", true), o.optBoolean("enabled", true), o.optBoolean("default", false))
        }
        sipAccountsCache = parsed
        sipAccountsRawCache = raw
        parsed
    } catch (_: Exception) { emptyList() }
}

/**
 * v1.5.102 — makes the account details survive whatever the user pastes into the form, so a
 * SIP account works first time like it does in Zoiper: "sip:0171…@server.com:5061;transport=tls"
 * in one box, a portal URL as the server, an auth name with the domain attached, etc.
 * Nothing here changes how a number is dialled — only how the account itself is stored.
 */
internal fun normalizeSipAccount(input: SipAccount): SipAccount {
    var user = input.user.trim()
    var domain = input.domain.trim()
    var port = input.port.trim()
    var proxy = input.proxy.trim()

    /* A full URI pasted into the server box. */
    for (prefix in listOf("sips:", "sip:", "https://", "http://")) {
        if (domain.startsWith(prefix, ignoreCase = true)) domain = domain.substring(prefix.length)
    }
    if (domain.contains(";")) domain = domain.substringBefore(";")
    domain = domain.substringBefore("/")

    /* user@domain typed into the username box. */
    if (user.contains("@")) {
        val host = user.substringAfter("@").trim()
        user = user.substringBefore("@").trim()
        if (domain.isBlank()) domain = host
    }
    user = user.removePrefix("sip:").removePrefix("sips:").trim()

    /* host:port typed into the server box. */
    if (domain.contains(":") && !domain.startsWith("[")) {
        val tail = domain.substringAfterLast(":")
        if (tail.toIntOrNull() != null) {
            port = tail
            domain = domain.substringBeforeLast(":")
        }
    }
    domain = domain.trim()

    val transport = input.transport.trim().uppercase().let { if (it.isBlank()) "AUTO" else it }
    if (port.isBlank()) port = if (transport == "TLS") "5061" else "5060"

    /* An outbound proxy pasted as a bare host gets a scheme, so liblinphone can parse it. */
    if (proxy.isNotBlank()) {
        proxy = proxy.trim()
        if (!proxy.startsWith("sip:", true) && !proxy.startsWith("sips:", true)) proxy = "sip:$proxy"
    }

    return input.copy(
        name = input.name.trim().ifBlank { user.ifBlank { domain } },
        user = user,
        pass = input.pass.trim(),
        domain = domain.lowercase(java.util.Locale.US),
        port = port,
        transport = transport,
        proxy = proxy,
        displayName = input.displayName.trim()
    )
}

private fun saveSipAccounts(context: Context, list: List<SipAccount>) {
    val arr = JSONArray()
    list.forEach { a ->
        arr.put(JSONObject().put("name", a.name).put("user", a.user).put("pass", SecretBox.encrypt(a.pass)).put("domain", a.domain)
            .put("port", a.port).put("transport", a.transport).put("proxy", a.proxy).put("displayName", a.displayName)
            .put("autoBoot", a.autoBoot).put("enabled", a.enabled).put("default", a.isDefault))
    }
    context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString("sip_accounts", arr.toString()).apply()
}

@Volatile private var blockedRawCache: String? = null
@Volatile private var blockedParsedCache: List<String> = emptyList()

/* Called once per visible call-row on every recomposition: parsing the JSON again each time
   showed up as stutter while scrolling, so the parsed list is kept until the value changes. */
private fun loadBlockedNumbers(context: Context): List<String> {
    return try {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("blocked", "[]") ?: "[]"
        if (raw === blockedRawCache) return blockedParsedCache
        val arr = JSONArray(raw)
        val parsed = (0 until arr.length()).map { arr.getString(it) }
        blockedParsedCache = parsed
        blockedRawCache = raw
        parsed
    } catch (_: Exception) { mutableListOf() }
}

/** Pure matcher for one blocked entry: exact number, suffix or a `+88017*` wildcard. */
/** Does [number] begin with [headRaw]? "+88017" / "88017" are compared as international numbers,
 *  "017" as a local one - so "+1*" no longer matches every 01… mobile number. */
internal fun numberStartsWith(headRaw: String, number: String): Boolean {
    val h = headRaw.trim()
    val hd = digitsOnly(h)
    if (hd.isEmpty()) return false
    fun intl(n: String): String {
        var d = digitsOnly(n)
        if (d.startsWith("00")) d = d.drop(2) else if (d.startsWith("0")) d = "880" + d.drop(1)
        return d
    }
    return if (h.startsWith("+") || h.startsWith("00") || hd.startsWith("880")) {
        val ih = if (h.startsWith("00")) hd.drop(2) else hd
        ih.isNotEmpty() && intl(number).startsWith(ih)
    } else {
        val ch = canonicalDigits(h)
        ch.isNotEmpty() && canonicalDigits(number).startsWith(ch)
    }
}

internal fun blockedEntryMatches(rule: String, number: String): Boolean {
    val norm = number.filter { it.isDigit() || it == '+' }
    val canon = canonicalDigits(norm)
    val entry = rule.trim()
    if (entry.isEmpty()) return false
    return try {
        if (entry.contains('*')) {
            /* "+88017*", "88017*" and "017*" all mean the same prefix: compare on the canonical form
               (the old regex copied a leading '+' into the pattern, where it is a quantifier). */
            val parts = entry.split('*')
            val headRaw = parts.first()
            val tail = digitsOnly(parts.last())
            val headOk = headRaw.isBlank() || numberStartsWith(headRaw, norm)
            val tailOk = tail.isEmpty() || digitsOnly(norm).endsWith(tail)
            (headRaw.isNotBlank() || tail.isNotEmpty()) && headOk && tailOk
        } else {
            val digits = entry.filter { it.isDigit() }
            digits.isNotEmpty() && (norm.endsWith(digits) || norm == entry || (canon.isNotEmpty() && canon == canonicalDigits(entry)))
        }
    } catch (_: Exception) { false }
}

internal fun isBlockedNumber(context: Context, number: String): Boolean {
    return loadBlockedNumbers(context).any { entry ->
        val rule = entry.trim()
        if (rule.isEmpty()) return@any false
        try {
            blockedEntryMatches(rule, number)
        } catch (_: Exception) { false }
    }
}

object CallBridge { var activity: MainActivity? = null }

class CallNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val a = CallBridge.activity
        val cell = TelecomCallBridge.currentCall != null
        when (intent.action) {
            "callerx.call.end" -> { if (cell) TelecomCallBridge.currentCall?.disconnect() else SipEngine.endCall() }
            "callerx.call.speaker" -> {
                val on = !SipEngine.speakerPreferred
                if (cell) TelecomCallBridge.service?.setSpeakerRoute(on) else SipEngine.setSpeakerOn(on)
            }
            "callerx.call.mute" -> {
                val on = !SipEngine.muteWanted
                if (cell) TelecomCallBridge.service?.setMuted(on) else SipEngine.toggleMute(on)
            }
        }
    }
}

/* Restarts the SIP engine after a reboot / app update so the line is online
   without the user having to open CallerX first. */
class SipBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        /* alarms do not survive a reboot or an app update: set the callback reminders again */
        try { ReminderStore.rearmAll(context) } catch (_: Throwable) { }
        try {
            if (loadSipAccounts(context).none { it.enabled }) return
            val i = Intent(context, SipKeepAliveService::class.java)
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(i) else context.startService(i)
        } catch (_: Exception) { }
    }
}

/* =============================== Backup encryption ===============================
   PBKDF2-SHA256 (120k rounds) + AES-256-GCM. An encrypted backup is plain text with a
   CALLERX-ENC1: prefix, so it can still live in Drive / Dropbox as a normal document. */
private const val ENC_PREFIX = "CALLERX-ENC1:"

/* PBKDF2WithHmacSHA256 exists from Android 8; Android 6-7 only have the SHA-1 variant. */
private fun deriveKey(password: String, salt: ByteArray, algorithm: String = "PBKDF2WithHmacSHA256"): ByteArray {
    val spec = javax.crypto.spec.PBEKeySpec(password.toCharArray(), salt, 120000, 256)
    return javax.crypto.SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
}

private fun deriveKeyAny(password: String, salt: ByteArray): ByteArray =
    try { deriveKey(password, salt) } catch (_: java.security.NoSuchAlgorithmException) { deriveKey(password, salt, "PBKDF2WithHmacSHA1") }

private fun encryptPayload(plain: String, password: String): String {
    val salt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
    val iv = ByteArray(12).also { java.security.SecureRandom().nextBytes(it) }
    val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, javax.crypto.spec.SecretKeySpec(deriveKeyAny(password, salt), "AES"), javax.crypto.spec.GCMParameterSpec(128, iv))
    val body = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
    val out = ByteArray(salt.size + iv.size + body.size)
    System.arraycopy(salt, 0, out, 0, salt.size)
    System.arraycopy(iv, 0, out, salt.size, iv.size)
    System.arraycopy(body, 0, out, salt.size + iv.size, body.size)
    return ENC_PREFIX + android.util.Base64.encodeToString(out, android.util.Base64.NO_WRAP)
}

private fun isEncryptedBackup(text: String): Boolean = text.trimStart().startsWith(ENC_PREFIX)

private fun decryptPayload(text: String, password: String): String {
    val raw = android.util.Base64.decode(text.trim().removePrefix(ENC_PREFIX).trim(), android.util.Base64.NO_WRAP)
    if (raw.size < 30) throw IllegalArgumentException("backup file is truncated")
    val salt = raw.copyOfRange(0, 16)
    val iv = raw.copyOfRange(16, 28)
    val body = raw.copyOfRange(28, raw.size)
    fun open(algorithm: String): String {
        val c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        c.init(javax.crypto.Cipher.DECRYPT_MODE, javax.crypto.spec.SecretKeySpec(deriveKey(password, salt, algorithm), "AES"), javax.crypto.spec.GCMParameterSpec(128, iv))
        return String(c.doFinal(body), Charsets.UTF_8)
    }
    return try { open("PBKDF2WithHmacSHA256") } catch (_: java.security.GeneralSecurityException) { open("PBKDF2WithHmacSHA1") }
}

/* One place that creates every notification channel, so missed calls, ongoing calls
   and backups each get their own importance and sound in Android settings. */
private fun ensureNotificationChannels(ctx: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    try {
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
        fun make(id: String, name: String, importance: Int) {
            if (nm.getNotificationChannel(id) == null) nm.createNotificationChannel(NotificationChannel(id, name, importance))
        }
        make("callerx_call_v2", "Ongoing calls", NotificationManager.IMPORTANCE_HIGH)
        make("callerx_sip", "SIP service", NotificationManager.IMPORTANCE_LOW)
        make("callerx_missed", "Missed calls", NotificationManager.IMPORTANCE_DEFAULT)
        make("callerx_backup", "Backups", NotificationManager.IMPORTANCE_LOW)
    } catch (_: Exception) { }
}

/* The SIP engine lives here, NOT in the Activity. The Activity can be paused,
   minimised or destroyed when the phone is locked — the engine (and therefore
   the microphone, the registration and any ongoing call) keeps running inside
   the foreground service. The Activity only observes state through CallBridge. */
object SipEngine {
    private var core: Core? = null
    private var appContext: Context? = null
    private var loggingAttached = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activeCall: Call? = null
    private var sipCallIncoming = false
    private var sipCallLogged = true
    /* Missed-call auto-reply bookkeeping (item: voicemail / auto-SMS). */
    private var incomingCallerNumber = ""
    private var incomingAccountKey = ""
    /* "user@domain" of the account the current call belongs to, plus its display label. */
    private var activeAccountKey = ""
    private var activeAccountLabel = ""
    private var incomingAccountLabel = ""
    /* The number of the live SIP call, kept in the engine so the call log still gets it when
       the Activity was destroyed while the call was running. */
    private var activeSipNumber = ""
    /* Timestamp of the call-log row created when the call started (0 = none yet). */
    private var activeSipLogTs = 0L
    /* ---------- Outgoing dial plan ----------
       An IP-PBX / SIP trunk can accept registrations and incoming calls while rejecting every
       outgoing INVITE, because the panel only routes the number in ITS format (+880…, 880…,
       0…). The engine now tries the formats below in order, sticks with the first one that
       rings, and remembers it per account so later calls go out on the first try. */
    private var dialCandidates: List<String> = emptyList()
    private var dialIndex = 0
    private var dialOriginalNumber = ""
    private var dialName = ""
    private var dialAccountIndex = -1
    private var dialVideo = false
    private var dialUsedUri = ""
    /* v1.5.93 — after every number format is refused with a media-style answer (488/606/415)
       one last attempt goes out with a "trunk compatible" offer: G.711 only, no video. Cheap
       SBCs reject the full Opus/G.722/ICE offer of a modern phone with exactly that code. */
    private var dialMediaCompat = false
    private var dialCompatTried = false
    /* The attempt that is being replaced by the next dial-plan format (its late teardown
       events must not kill the call that replaced it). */
    private var dialRetryFrom: Call? = null
    /* How many times the current dial already waited for leftover call objects to be released. */
    private var dialCleanRetries = 0
    /* True once the engine was rebuilt automatically for the current dial (max. once). */
    private var dialCoreRebuilt = false

    /* ---------- v1.5.96 · carrier rescue ----------
       Some mobile-data packs let the account REGISTER but silently drop the INVITE: the call
       screen sits on "Calling…" for the whole 90 s timeout and nothing ever happens. It is a
       transport problem, not a provider/dial-plan problem — the same SIM works over Wi-Fi and
       another SIM works in the same phone. When no SIP reply at all arrives, CallerX now
       redials the same number over TCP, then TLS, then TCP with a minimal G.711 offer, and
       remembers the transport that worked for that operator so the next call starts there. */
    private var dialRescueStages: List<String> = listOf("tcp", "tls", "tcp+g711")
    private var dialTransportStage = 0
    private var dialRescuedTransport = ""
    private var dialWatchdog: Runnable? = null
    /* v1.6.0 — one "this call went to your own number" notice per dial. */
    private var selfBounceNoticed = false
    /* v1.6.0 — the exact Request-URI of the last attempt, shown in the failure text. */
    private var lastInviteTarget = ""
    /* v1.5.97: a SIP trace is captured around every outgoing call, so a failed call can be
       diagnosed (and sent to the provider) without the user opening the log screen first. */
    private var verbosePinned = false
    private var traceOffRunnable: Runnable? = null
    /* Mute is applied to the native audio stream only once it exists; remember the wish. */
    internal var muteWanted = false
    /* Record file prepared before the call was created (the only reliable way in liblinphone). */
    private var preRecordPath = ""
    /* True when Settings → Recording says this call should start recording by itself. */
    private var recordAutoStart = false
    private var incomingCallAnswered = false
    private var missedReplyDone = true
    private var regFailCount = 0
    /* One "SIP registration failed" popup per outage — never one per retry. */
    private var offlineNoticeShown = false
    private var regRetryPending = false
    /* Automatic transport negotiation. A SIP server that only listens on UDP (most
       Bangladeshi providers) fails over TCP, and a Wi-Fi network that silently drops UDP
       fails over TCP as well. CallerX tries the other transport by itself instead of
       leaving the account offline until the user edits the settings. */
    private val transportOverride = mutableMapOf<String, String>()
    private val transportTries = mutableMapOf<String, Int>()
    private val transportLastSwitch = mutableMapOf<String, Long>()

    fun accountKeyOf(user: String, domain: String): String =
        "${user.trim()}@${domain.trim().lowercase(java.util.Locale.US)}"

    /* Rebuilding the accounts restarts the core, so it must never happen while a call is up. */
    private val transportRetry: Runnable = object : Runnable {
        override fun run() {
            if (callActive) { mainHandler.postDelayed(this, 4000L); return }
            try { appContext?.let { applyAccounts(it) } } catch (_: Exception) { }
        }
    }

    private fun tlsForced(ctx: Context): Boolean = try {
        ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:tls", false)
    } catch (_: Exception) { false }

    /**
     * Called when an account goes to `Failed`: retries the same account on the other
     * transport (UDP ⇄ TCP). Two alternations per network are allowed, then the account is
     * left alone so a wrong password does not restart the whole core forever.
     */
    private fun autoSwitchTransport(key: String) {
        if (key.isBlank()) return
        val ctx = appContext ?: return
        if (tlsForced(ctx)) return
        val acc = try { loadSipAccounts(ctx).firstOrNull { accountKeyOf(it.user, it.domain) == key } } catch (_: Exception) { null } ?: return
        if (acc.transport.equals("tls", ignoreCase = true)) return
        val tries = transportTries[key] ?: 0
        if (tries >= 2) return
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - (transportLastSwitch[key] ?: 0L) < 12_000L) return
        transportLastSwitch[key] = now
        val base = acc.transport.lowercase().ifBlank { "udp" }
        val current = transportOverride[key] ?: if (forceTcpEnabled(ctx)) "tcp" else base
        val next = if (current == "tcp") "udp" else "tcp"
        if (next == base && tries > 0) return
        transportOverride[key] = next
        transportTries[key] = tries + 1
        try {
            val a = CallBridge.activity
            if (a != null && !callActive) a.registrationMessage = "SIP: retrying over ${next.uppercase()}…"
        } catch (_: Exception) { }
        mainHandler.removeCallbacks(transportRetry)
        mainHandler.postDelayed(transportRetry, 2500L)
    }
    private var incomingVibrationOn = false
    private var audioFocusHeld = false
    private var callWakeLock: PowerManager.WakeLock? = null
    private var callWifiLock: android.net.wifi.WifiManager.WifiLock? = null
    /* Mirrors of the Activity UI state, so a recreated Activity (e.g. after the
       system killed it while locked) immediately shows the right call screen. */
    var isRegistered by mutableStateOf(false)
    val accountRegStates = mutableStateMapOf<String, String>()
    /* v1.5.103 — live result of the automatic transport detection, read by the setup wizard:
       "testing" / "found" / "notfound" per transport, plus the winner. */
    val tuneStates = mutableStateMapOf<String, String>()
    var tuneWinner by mutableStateOf("")
    var tuneRunning by mutableStateOf(false)
    var tuneTarget by mutableStateOf("")

    fun accountStatus(user: String, domain: String): String =
        accountRegStates["${user.trim()}@${domain.trim().lowercase(java.util.Locale.US)}"] ?: "offline"
    fun hasAnySipCall(): Boolean = try {
        val c = core
        c != null && c.calls.any {
            it.state != Call.State.End && it.state != Call.State.Error && it.state != Call.State.Released
        }
    } catch (_: Exception) { false }
    fun keepAliveTick() {
        if (callActive) return
        val ctx = appContext ?: return
        val c = core ?: return
        val hasEnabled = loadSipAccounts(ctx).any { it.enabled }
        if (!hasEnabled) return
        var tickWl: PowerManager.WakeLock? = null
        try {
            val pm = ctx.getSystemService(PowerManager::class.java)
            tickWl = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "callerx:keepalive")
            tickWl?.setReferenceCounted(false)
            tickWl?.acquire(2000L)
        } catch (_: Exception) { }
        try {
            c.refreshRegisters()
        } catch (_: Exception) {
        } finally {
            mainHandler.postDelayed({ try { tickWl?.takeIf { it.isHeld }?.release() } catch (_: Exception) { } }, 1500L)
        }
    }
    /* v1.5.107 — best MOS seen during the live call, written to the quality history on hang-up. */
    private var callQualityBest = 0f
    /* true while a headset (wired or Bluetooth) is the active route */
    var headsetActive by mutableStateOf(false)
    internal var speakerPreferred = false
    /* True only when the user pressed the Speaker button during the current call; a headset
       that shows up later must be allowed to steal the audio back from the speaker. */
    private var speakerChosenByUser = false
    /* True while the loudspeaker was the last route, so turning it off restores the earpiece. */
    private var speakerWasOn = false
    /* v1.5.105 — the route the live call is actually on. Audio repairs and network/media
       refreshes re-apply THIS, not the saved setting, which is what made the speaker switch
       itself on and off in the middle of a call. */
    private var activeRouteKey = ""
    var lastRegistrationMessage by mutableStateOf("SIP Offline")
    var lastCallState by mutableStateOf("")
    var callActive by mutableStateOf(false)
    var callConnected by mutableStateOf(false)
    var callStartedAt by mutableLongStateOf(0L)
    private var connectedVibrationFired = false
    var voicemailCount = 0
    /* When the current call actually connected; mirrored so a recreated Activity keeps the
       running clock instead of restarting at 00:00. */
    var callStartedAtMirror = 0L
    /* A re-register that was requested while a call was up: runs once the call has ended. */
    private var refreshPending = false

    private val refreshRunnable = Runnable {
        /* Never send a REGISTER while a call is established: on several SIP providers that
           resets the dialog (the call drops) and liblinphone is re-entered from the UI thread
           while its own signalling thread is busy — one of the ways a call used to die. */
        if (callActive) { refreshPending = true }
        else try {
            /* Re-declare the network as reachable so liblinphone re-binds its SIP sockets to
               the new Wi-Fi/mobile interface before registering again. */
            try { core?.setNetworkReachable(true) } catch (_: Exception) { }
            core?.refreshRegisters()
        } catch (_: Exception) { }
    }
    private fun scheduleRefresh(delayMs: Long) {
        mainHandler.removeCallbacks(refreshRunnable)
        mainHandler.postDelayed(refreshRunnable, delayMs)
    }

    private val netCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            /* New Wi-Fi / mobile data / hotspot: re-register once the interface settles.
               A handover in the middle of a call must not re-register, so it is deferred.
               The transport that worked on the old network is forgotten here, so a hotel or
               office Wi-Fi that blocks UDP is discovered again by itself. */
            transportOverride.clear()
            transportTries.clear()
            transportLastSwitch.clear()
            if (callActive) {
                refreshPending = true
                /* v1.5.95: a handover used to leave one audio direction dead. Re-bind the media
                   to the new network instead of waiting for the next redial. */
                refreshCallMedia("the network changed")
            } else scheduleRefresh(800)
        }
        override fun onCapabilitiesChanged(network: Network, caps: android.net.NetworkCapabilities) {
            /* Handover between Wi-Fi and mobile data (same network object, new capabilities).
               Never touch SIP while a call is running; otherwise re-register quietly. */
            if (!callActive) scheduleRefresh(1500) else refreshCallMedia("the network capabilities changed")
            if (!caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                lastRegistrationMessage = "Waiting for internet…"
            }
        }
        /* onLost intentionally does nothing: refreshing on lost only causes
           register flapping when switching between Wi-Fi and mobile data. */
    }

    /** True when the phone currently has a usable internet connection. */
    private fun hasInternet(): Boolean {
        return try {
            val cm = appContext?.getSystemService(ConnectivityManager::class.java) ?: return true
            val caps = cm.getNetworkCapabilities(cm.activeNetwork ?: return false) ?: return false
            caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Throwable) { true }
    }

    /* Another app grabbing the audio focus (a video, a game, a notification sound) used to leave
       the call silent for good. While a call is live the focus is asked for again. */
    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            if (callActive) mainHandler.postDelayed({ if (callActive) try { acquireAudioFocus() } catch (_: Exception) { } }, 1500L)
        }
    }

    @Synchronized
    fun ensureStarted(context: Context) {
        appContext = context.applicationContext
        if (core != null) return
        try {
            val ctx = context.applicationContext
            val soundsDir = prepareSounds(ctx)
            if (!loggingAttached) {
                loggingAttached = true
                try {
                    val ls = Factory.instance().loggingService
                    ls.setLogLevel(LogLevel.Warning)
                    ls.addListener(SafeLinphoneLogListener())
                } catch (_: Throwable) { }
            }
            val c = Factory.instance().createCore(buildCoreConfig(soundsDir), null, ctx)
            core = c
            /* v1.5.109 — the SDK's own "prefer the loudspeaker" default is switched off once at
               start-up; a call only uses the speaker when it was asked for. */
            try { sdkSpeakerFlag(false) } catch (_: Throwable) { }
            c.addListener(object : CoreListenerStub() {
                override fun onMessagesReceived(core: Core, chatRoom: ChatRoom, messages: Array<out ChatMessage?>) {
                    try {
                        val appCtx = appContext ?: return
                        for (m in messages) {
                            if (m == null || m.isOutgoing) continue
                            val fromAddr = m.fromAddress?.asStringUriOnly()
                                ?: chatRoom.peerAddress?.asStringUriOnly()
                                ?: m.fromAddress?.username
                                ?: continue
                            val body = m.contents.firstOrNull { it.isText }?.utf8Text?.trim().orEmpty()
                            if (body.isBlank()) continue
                            val senderName = m.fromAddress?.displayName?.takeIf { it.isNotBlank() } ?: contactNameFor(fromAddr)
                            mainHandler.post {
                                SipMessageStore.add(appCtx, fromAddr, senderName, body, outgoing = false, status = "Received")
                                CallBridge.activity?.resumeTick?.let { CallBridge.activity?.resumeTick = it + 1 }
                                try {
                                    Toast.makeText(appCtx, "SIP: ${senderName.ifBlank { SipMessageStore.normalizePeer(fromAddr) }}: ${body.take(40)}", Toast.LENGTH_SHORT).show()
                                } catch (_: Exception) { }
                            }
                        }
                    } catch (_: Throwable) { }
                }
                override fun onAccountRegistrationStateChanged(core: Core, account: Account, state: RegistrationState, message: String) {
                    mainHandler.post {
                        val a = CallBridge.activity
                        val idAddr = account.params.identityAddress
                        val accKey = if (idAddr != null && !idAddr.username.isNullOrBlank() && !idAddr.domain.isNullOrBlank()) {
                            "${idAddr.username!!.trim()}@${idAddr.domain!!.trim().lowercase(java.util.Locale.US)}"
                        } else ""
                        val stCode = when (state) {
                            RegistrationState.Ok -> "ok"
                            RegistrationState.Progress -> "progress"
                            RegistrationState.Failed -> "failed"
                            else -> "offline"
                        }
                        if (accKey.isNotBlank()) accountRegStates[accKey] = stCode
                        val isDefault = core.defaultAccount == account
                        isRegistered = accountRegStates.values.any { it == "ok" }
                        if (isDefault || !isRegistered || state == RegistrationState.Ok) {
                            lastRegistrationMessage = when {
                                state == RegistrationState.Ok -> "SIP Online"
                                isRegistered -> "SIP Online"
                                state == RegistrationState.Progress -> "Registering…"
                                state == RegistrationState.Failed -> "SIP Registration Failed"
                                else -> "SIP Offline"
                            }
                        }
                        a?.registered = isRegistered
                        a?.registrationMessage = lastRegistrationMessage
                        /* Mirror the state for the widget and the Quick Settings tile. */
                        try {
                            val ctx = appContext
                            if (ctx != null) {
                                val acc = core?.defaultAccount
                                val label = acc?.params?.identityAddress?.let { addr -> addr.username ?: addr.domain }.orEmpty()
                                ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
                                    .putBoolean("status:online", isRegistered)
                                    .putString("status:account", label)
                                    .apply()
                                CallerXWidgetProvider.refresh(ctx)
                            }
                        } catch (_: Exception) { }
                        if (state == RegistrationState.Ok) {
                            offlineNoticeShown = false
                            if (accountRegStates.values.none { it == "failed" }) regFailCount = 0
                            /* Remember the transport that actually registered, so the next
                               applyAccounts() keeps using it on this network. */
                            transportTries[accKey] = 0
                        } else if (state == RegistrationState.Failed || (state == RegistrationState.Cleared && account.params.isRegisterEnabled)) {
                            if (isDefault) regFailCount++
                            if (state == RegistrationState.Failed) autoSwitchTransport(accKey)
                            scheduleRegRetry()
                            /* No internet = normal, not an error: stay silent and let the
                               network callback re-register. One short notice per outage at most,
                               instead of a popup on every retry. */
                            if (isDefault && regFailCount >= 3 && a != null && !offlineNoticeShown && hasInternet()) {
                                offlineNoticeShown = true
                                a.errorMessage = "SIP registration failed: $message — CallerX keeps retrying automatically. If it stays offline, check username, password, server domain, port and transport (UDP/TCP/TLS) with your SIP provider."
                            }
                        }
                    }
                }
                override fun onCallStateChanged(core: Core, call: Call, state: Call.State, message: String) {
                    mainHandler.post {
                      /* Anything thrown in here used to kill the whole app ("CallerX force closed
                         due to an internal error") because a posted Runnable runs on the main
                         looper. One bad state change must never close the call UI. */
                      try {
                        val a = CallBridge.activity
                        activeCall = if (state == Call.State.End || state == Call.State.Error || state == Call.State.Released) null else call
                        val callKey = try { call.callLog?.callId.orEmpty() } catch (_: Throwable) { "" }
                        when (state) {
                            Call.State.IncomingReceived -> {
                                val remoteName = call.remoteAddress?.displayName?.takeIf { it.isNotBlank() } ?: "Incoming caller"
                                val remoteNumber = call.remoteAddress?.username ?: call.remoteAddressAsString.orEmpty()
                                /* Call waiting: a second call arriving during an established call must not
                                   overwrite the details of the call already on the screen. */
                                val others = try { core.calls.count { it != call && it.state != Call.State.End && it.state != Call.State.Released } } catch (_: Exception) { 0 }
                                val waiting = others > 0
                                if (waiting && callKey.isNotEmpty()) waitingLegs.add(callKey)
                                if (!waiting) {
                                    lastCallState = "Incoming SIP call"
                                    a?.callState = lastCallState
                                }
                                if (a != null && !waiting) {
                                    speakerPreferred = false
                                    speakerChosenByUser = false
                                    a.activeCallName = remoteName
                                    a.activeNumber = remoteNumber
                                    a.callConnected = false
                                    a.muted = false; a.speaker = false
                                    a.callStartedAt = 0L; a.recording = false
                                }
                                callStartedAtMirror = 0L
                                /* v1.5.107 — smart features: both are off unless the user
                                   switched them on in Settings → Calling → Smart features, and
                                   every failure is swallowed so a call is never affected. */
                                try {
                                    val smartCtx = appContext
                                    /* A blocked caller and a silenced phone stay silent here too. */
                                    val silent = smartCtx?.getSystemService(android.media.AudioManager::class.java)
                                        ?.ringerMode == android.media.AudioManager.RINGER_MODE_SILENT
                                    if (smartCtx != null && !isBlockedNumber(smartCtx, remoteNumber)) {
                                        if (!silent) VoiceAnnounce.announce(smartCtx, remoteName, remoteNumber)
                                        if (!waiting && AutoAnswer.matches(smartCtx, remoteNumber)) {
                                            mainHandler.postDelayed({
                                                try {
                                                    if (call.state == Call.State.IncomingReceived) {
                                                        SipLogBuffer.append("INFO", "call", "auto answer — " + remoteNumber + " is on the auto-answer list")
                                                        answerCall()
                                                    }
                                                } catch (_: Throwable) { }
                                            }, 1500L)
                                        }
                                    }
                                } catch (_: Throwable) { }
                                val resolvedInKey = resolveCallAccountKey(call, core)
                                val ctxNow = appContext
                                val resolvedInLabel = (if (ctxNow != null) sipAccountLabel(ctxNow, resolvedInKey) else "")
                                    .ifBlank { resolvedInKey.substringBefore("@") }
                                if (a != null && waiting) {
                                    a.waitingName = remoteName
                                    a.waitingNumber = remoteNumber
                                    a.callWaiting = true
                                }
                                if (!waiting) {
                                    sipCallIncoming = true; sipCallLogged = false
                                    incomingCallerNumber = remoteNumber
                                    activeSipNumber = remoteNumber
                                    incomingAccountKey = resolvedInKey
                                    incomingAccountLabel = resolvedInLabel
                                    activeAccountKey = incomingAccountKey
                                    activeAccountLabel = incomingAccountLabel
                                    /* The account that received the call is shown on the call screen
                                       and in the notification, so several SIP lines stay distinguishable. */
                                    a?.activeCallSource = if (incomingAccountLabel.isNotBlank()) "SIP · $incomingAccountLabel" else "SIP VOIP · HD AUDIO"
                                    preRecordPath = ""
                                    recordAutoStart = false
                                    incomingCallAnswered = false
                                    missedReplyDone = false
                                    callConnected = false
                                    callStartedAt = 0L
                                    connectedVibrationFired = false
                                    /* v1.5.108 — a fresh call, a fresh route decision. */
                                    activeRouteKey = ""
                                    resetRouteKeeper()
                                    if (a != null) { a.callConnected = false; a.callStartedAt = 0L }
                                } else {
                                    incomingAccountKey = resolvedInKey
                                    incomingAccountLabel = resolvedInLabel
                                }
                                acquireCallLocks()
                                acquireAudioFocus()
                                val ctx = appContext
                                /* Settings → Security: silence unknown callers. Numbers that are not
                                   in the phone's contacts are declined and get the auto-reply SMS. */
                                val unknownCaller = sipPrefBool("setting:blockUnknown", false) && contactNameFor(remoteNumber).isBlank()
                                /* Settings → Calling: call waiting off means a second call is refused. */
                                val waitingRefused = waiting && !sipPrefBool("setting:callWaiting", true)
                                when {
                                    ctx != null && isBlockedNumber(ctx, remoteNumber) -> {
                                        incomingCallerNumber = ""
                                        missedReplyDone = true
                                        try { call.decline(Reason.Busy) } catch (_: Exception) { }
                                    }
                                    waitingRefused -> {
                                        try { call.decline(Reason.Busy) } catch (_: Exception) { }
                                        if (ctx != null && remoteNumber.isNotBlank()) {
                                            appendSipLog(ctx, remoteNumber, remoteName, incoming = true, answered = false, durationSec = 0L, accountKey = resolvedInKey, accountLabel = resolvedInLabel)
                                            showMissedCallNotification(remoteNumber, remoteName, resolvedInLabel)
                                        }
                                        CallBridge.activity?.errorMessage = "Call waiting is off · $remoteNumber was told you are busy."
                                    }
                                    unknownCaller -> {
                                        missedReplyDone = true
                                        try { call.decline(Reason.Busy) } catch (_: Exception) { }
                                        if (waiting && ctx != null && remoteNumber.isNotBlank()) {
                                            appendSipLog(ctx, remoteNumber, "Unknown caller", incoming = true, answered = false, durationSec = 0L, accountKey = resolvedInKey, accountLabel = resolvedInLabel)
                                        }
                                        showMissedCallNotification(remoteNumber, "Unknown caller", resolvedInLabel)
                                        autoReplyToMissedCall(remoteNumber)
                                    }
                                    !applyForwarding(call, waiting) -> {
                                        /* Quiet hours: forwarding above still applies, only the sound is muted
                                           unless the caller is starred and "Allow Favorites during Quiet Hours" is on. */
                                        val normIn = remoteNumber.filter { it.isDigit() || it == '+' }
                                        val isFavCaller = ctx != null && normIn.isNotBlank() &&
                                            ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("fav:$normIn", false)
                                        val allowFavQuiet = sipPrefBool("setting:quietFavs", true) && isFavCaller
                                        if (quietHoursActive() && !allowFavQuiet) {
                                            stopIncomingVibration()
                                            CallBridge.activity?.errorMessage = "Quiet hours · ringing muted for $remoteNumber."
                                        } else {
                                            startIncomingVibration()
                                            startIncomingRingtone()
                                            if (ctx != null) FlipToSilenceDetector.start(ctx) { stopIncomingVibration() }
                                        }
                                        if (ctx != null && !waiting && (a == null || !a.hasWindowFocus())) {
                                            try {
                                                val openIntent = Intent(ctx, MainActivity::class.java)
                                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                                    .putExtra("callerx_open_call", true)
                                                ctx.startActivity(openIntent)
                                            } catch (_: Throwable) { }
                                        }
                                    }
                                }
                                /* The row exists from the moment the phone rings; it becomes
                                   "missed" or "received" when the call ends. */
                                if (!waiting && incomingCallerNumber.isNotBlank() && activeSipLogTs == 0L) {
                                    val logCtx = appContext
                                    if (logCtx != null) {
                                        activeSipLogTs = beginSipLog(
                                            logCtx,
                                            incomingCallerNumber,
                                            a?.activeCallName.orEmpty(),
                                            true,
                                            incomingAccountKey,
                                            incomingAccountLabel
                                        )
                                    }
                                }
                            }
                            Call.State.OutgoingInit, Call.State.OutgoingProgress -> {
                                if (activeSipLogTs == 0L) {
                                    val logCtx = appContext
                                    val num = activeSipNumber.ifBlank { a?.activeNumber.orEmpty() }
                                    if (logCtx != null && num.isNotBlank()) {
                                        val outKey = activeAccountKey.ifBlank { resolveCallAccountKey(call, core) }
                                        val outLabel = activeAccountLabel.ifBlank {
                                            sipAccountLabel(logCtx, outKey).ifBlank { outKey.substringBefore("@") }
                                        }
                                        activeSipLogTs = beginSipLog(logCtx, num, a?.activeCallName.orEmpty(), false, outKey, outLabel)
                                    }
                                }
                                speakerPreferred = false
                                speakerChosenByUser = false
                                speakerWasOn = false
                                /* A brand-new call starts on "Automatic" (headset or earpiece),
                                   never on the route of the call that just ended. */
                                activeRouteKey = ""
                                resetRouteKeeper()
                                callConnected = false
                                callStartedAt = 0L
                                connectedVibrationFired = false
                                callStartedAtMirror = 0L
                                if (a != null) { a.callConnected = false; a.muted = false; a.speaker = false; a.callStartedAt = 0L; a.recording = false; a.videoActive = false }
                                sipCallIncoming = false; sipCallLogged = false
                                acquireCallLocks()
                                acquireAudioFocus()
                                /* Routing is done once the streams are up (Connected / StreamsRunning):
                                   touching the communication device while liblinphone is still
                                   negotiating used to race the audio HAL and could kill the app. */
                            }
                            Call.State.OutgoingRinging, Call.State.OutgoingEarlyMedia -> {
                                /* v1.5.99 — nothing is remembered and nothing is rewritten:
                                   the first attempt is always exactly the number the user typed,
                                   like every other SIP client. A bounced call is caught by
                                   handleSelfCallBounce() above. */
                                handleSelfCallBounce(call)
                            }
                            Call.State.Connected -> {
                                /* v1.6.0 — the call is never dropped here: it is reported once
                                   and left running (see handleSelfCallBounce). */
                                handleSelfCallBounce(call)
                                val now = System.currentTimeMillis()
                                callConnected = true
                                if (callStartedAt == 0L) callStartedAt = now
                                if (callStartedAtMirror == 0L) callStartedAtMirror = callStartedAt
                                if (a != null) { a.callConnected = true; if (a.callStartedAt == 0L) a.callStartedAt = callStartedAt }
                                if (!sipCallIncoming && !connectedVibrationFired) {
                                    connectedVibrationFired = true
                                    triggerCallAnswerVibration(appContext)
                                }
                                stopIncomingVibration()
                                /* Android routes the call; only a saved preference (e.g. Speaker)
                                   is applied once. */
                                mainHandler.postDelayed({ try { reapplyAudioRoute() } catch (_: Throwable) { } }, 300L)
                                applyMuteToCalls()
                                startCodecWatch()
                                /* v1.5.96: the INVITE got through — stop the silent-drop
                                   watchdog and remember the transport that worked. */
                                disarmDialWatchdog()
                                if (!sipCallIncoming && dialRescuedTransport.isNotBlank()) {
                                    rememberTransportForOperator(dialRescuedTransport)
                                    dialRescuedTransport = ""
                                }
                            }
                            Call.State.StreamsRunning -> {
                                val now = System.currentTimeMillis()
                                callConnected = true
                                if (callStartedAt == 0L) callStartedAt = now
                                if (callStartedAtMirror == 0L) callStartedAtMirror = callStartedAt
                                if (a != null) { a.callConnected = true; if (a.callStartedAt == 0L) a.callStartedAt = callStartedAt }
                                if (!sipCallIncoming && !connectedVibrationFired) {
                                    connectedVibrationFired = true
                                    triggerCallAnswerVibration(appContext)
                                }
                                if (sipCallIncoming) incomingCallAnswered = true
                                cancelForwardTimer()
                                if (a != null && a.callWaiting && call.remoteAddress?.username.orEmpty() == a.waitingNumber) {
                                    /* the waiting call was answered: it becomes the live call */
                                    a.callWaiting = false
                                    a.activeCallName = a.waitingName
                                    a.activeNumber = a.waitingNumber
                                }
                                stopIncomingVibration()
                                acquireCallLocks()
                                acquireAudioFocus()
                                /* The audio stream is created here: apply the route once now, so a
                                   connected USB-C / wired headset is used from the first RTP packet. */
                                mainHandler.postDelayed({ try { reapplyAudioRoute() } catch (_: Throwable) { } }, 250L)
                                applyMuteToCalls()
                                autoStartPreparedRecording()
                                maybeAutoRecord()
                            }
                            Call.State.End, Call.State.Released, Call.State.Error -> {
                                /* This call was already replaced by the next dial-plan attempt:
                                   its late End/Released must not clear the new call's mirror. */
                                if (call === dialRetryFrom) return@post
                                /* A second (waiting) caller hung up or was never answered while another call is
                                   still live: only that leg goes away. The live call keeps its timer, audio,
                                   notification and wake locks (before, this tore the whole call state down). */
                                /* liblinphone sends End (or Error) and THEN Released for the same call: the key stays
                                   in the set until Released so both events take the light path. */
                                val wasWaitingLeg = callKey.isNotEmpty() && waitingLegs.contains(callKey)
                                val liveOther = if (wasWaitingLeg) try {
                                    core.calls.firstOrNull { o -> o !== call && (o.state == Call.State.Connected || o.state == Call.State.StreamsRunning ||
                                        o.state == Call.State.Paused || o.state == Call.State.Pausing || o.state == Call.State.Resuming ||
                                        o.state == Call.State.OutgoingInit || o.state == Call.State.OutgoingProgress ||
                                        o.state == Call.State.OutgoingRinging || o.state == Call.State.OutgoingEarlyMedia) }
                                } catch (_: Throwable) { null } else null
                                if (wasWaitingLeg && liveOther != null) {
                                    stopIncomingVibration()
                                    if (a != null) a.callWaiting = false
                                    val wNum = call.remoteAddress?.username.orEmpty()
                                    val wName = call.remoteAddress?.displayName?.takeIf { it.isNotBlank() } ?: wNum
                                    val wCtx = appContext
                                    /* only a caller that gave up (missed / aborted) is a missed call: a call this phone declined,
                                       blocked or auto-refused is already logged by that code path */
                                    val wStatus = try { call.callLog?.status } catch (_: Throwable) { null }
                                    val wMissed = wStatus == Call.Status.Missed || wStatus == Call.Status.Aborted || wStatus == Call.Status.EarlyAborted
                                    if (state == Call.State.Released) waitingLegs.remove(callKey)
                                    else if (wCtx != null && wNum.isNotBlank() && wMissed) {
                                        try {
                                            val wKey = resolveCallAccountKey(call, core)
                                            val wLabel = sipAccountLabel(wCtx, wKey).ifBlank { wKey.substringBefore("@") }
                                            appendSipLog(wCtx, wNum, wName, incoming = true, answered = false, durationSec = 0L, accountKey = wKey, accountLabel = wLabel)
                                            showMissedCallNotification(wNum, wName, wLabel)
                                        } catch (_: Throwable) { }
                                    }
                                    activeCall = liveOther
                                    callActive = true
                                    refreshCallMirror()
                                    return@post
                                }
                                if (callKey.isNotEmpty() && state == Call.State.Released) waitingLegs.remove(callKey)
                                stopIncomingVibration()
                                if (a != null && a.callWaiting && call.remoteAddress?.username.orEmpty() == a.waitingNumber) a.callWaiting = false
                                cancelForwardTimer()
                                val startedTs = callStartedAt.takeIf { it > 0L } ?: callStartedAtMirror.takeIf { it > 0L } ?: a?.callStartedAt ?: 0L
                                val wasConnected = callConnected || (a?.callConnected == true)
                                /* ---------- outgoing dial plan retry ----------
                                   The provider rejected this number format (typical when a trunk
                                   only routes 880…/0…/00…). Nothing was logged for this attempt:
                                   drop its row and immediately try the next format instead of
                                   ending with a dead "call failed" screen. */
                                var retryDialUri: String? = null
                                var pendingRetryStage: String? = null
                                if (state == Call.State.Error && !sipCallIncoming && !wasConnected) {
                                    val why = message.ifBlank { "rejected by the provider" }
                                    /* No reply at all: no number format would change that, so
                                       skip straight to the transport rescue (v1.5.96). */
                                    /* v1.6.0 — an account on TCP/TLS that gets a rejection (not
                                       only a timeout) also gets one UDP attempt: UDP is what
                                       Linphone and the panels use by default, and a panel can
                                       accept REGISTER over TCP while refusing to route calls on
                                       it. That was one way "no account can place a call" happened. */
                                    val wrongTransport = dialTransportStage == 0 &&
                                        configuredTransport().let { it == "tcp" || it == "tls" }
                                    val noReply = (looksLikeNoResponse(why) || wrongTransport) &&
                                        dialTransportStage < dialRescueStages.size
                                    var retryStage: String? = null
                                    if (noReply) {
                                        retryStage = nextTransportStage()
                                        if (retryStage != null) {
                                            dialRetryFrom = call
                                            sipCallLogged = true
                                            val stale = activeSipLogTs
                                            activeSipLogTs = 0L
                                            appContext?.let { removeSipLogRow(it, stale) }
                                            try {
                                                SipLogBuffer.append("WARN", "dial", "INVITE to “$dialUsedUri” got no reply ($why) → retrying over $retryStage")
                                            } catch (_: Throwable) { }
                                        }
                                    }
                                    if (retryStage != null) {
                                        /* The redial is issued after this call is torn down
                                           (same place as the number-format retries). */
                                        pendingRetryStage = retryStage
                                    } else if (dialIndex < dialCandidates.lastIndex) {
                                        dialIndex += 1
                                        retryDialUri = dialCandidates.getOrNull(dialIndex)
                                        dialRetryFrom = call
                                        sipCallLogged = true
                                        val stale = activeSipLogTs
                                        activeSipLogTs = 0L
                                        appContext?.let { removeSipLogRow(it, stale) }
                                        try {
                                            SipLogBuffer.append("WARN", "dial", "INVITE “$dialUsedUri” failed ($why) → retrying as “$retryDialUri”")
                                        } catch (_: Throwable) { }
                                        /* Tell the user the redial is on purpose, not a stuck screen. */
                                        appContext?.let { ctx ->
                                            val msg = "Retrying as $retryDialUri — the provider rejected $dialUsedUri ($why)"
                                            mainHandler.post { try { android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show() } catch (_: Throwable) { } }
                                        }
                                    } else if (!dialCompatTried && looksLikeMediaRefusal(why)) {
                                        /* Every number format got 488/606/415: that is the trunk
                                           refusing the MEDIA offer, not the digits. One last try
                                           with G.711 only (what the SDP of the provider's own app
                                           looks like). */
                                        dialCompatTried = true
                                        dialMediaCompat = true
                                        applyDialCodecProfile(true)
                                        retryDialUri = dialUsedUri
                                        dialRetryFrom = call
                                        sipCallLogged = true
                                        val stale = activeSipLogTs
                                        activeSipLogTs = 0L
                                        appContext?.let { removeSipLogRow(it, stale) }
                                        try {
                                            SipLogBuffer.append("WARN", "dial", "all number formats refused ($why) → retrying “$dialUsedUri” with a G.711-only audio offer")
                                        } catch (_: Throwable) { }
                                        appContext?.let { ctx ->
                                            val msg = "All number formats refused ($why) — retrying with G.711-only audio, which most trunks accept"
                                            mainHandler.post { try { android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_LONG).show() } catch (_: Throwable) { } }
                                        }
                                    } else {
                                        try {
                                            SipLogBuffer.append("ERROR", "dial", "outgoing call to $dialOriginalNumber failed: $why (formats tried: ${dialCandidates.joinToString(", ")}${if (dialMediaCompat) ", G.711-only" else ""})")
                                        } catch (_: Throwable) { }
                                        applyDialCodecProfile(false)
                                        dialMediaCompat = false
                                        if (a != null) a.errorMessage = outgoingDialHelp(dialOriginalNumber, why)
                                    }
                                }
                                /* Logged from the engine, not from the Activity: on MIUI/HyperOS the
                                   Activity is often destroyed while a SIP call runs in the
                                   foreground service, and then the last number never reached the
                                   call log. The call object and the engine mirror always know it. */
                                if (!sipCallLogged) {
                                    val callNowNumber = try { call.remoteAddress?.username.orEmpty() } catch (_: Exception) { "" }
                                    val logNumber = (a?.activeNumber ?: "").ifBlank { activeSipNumber }.ifBlank { callNowNumber }
                                    val logName = (a?.activeCallName ?: "").ifBlank { contactNameFor(logNumber) }
                                    val dur = if (startedTs > 0L) ((System.currentTimeMillis() - startedTs) / 1000L).coerceAtLeast(0L) else 0L
                                    if (wasConnected) {
                                        captureCallQuality(logNumber, logName)
                                        if (a != null) mainHandler.postDelayed({ a.refreshSipBalance(force = true) }, 1500L)
                                    }
                                    val logCtx = appContext
                                    if (logCtx != null && logNumber.isNotBlank()) {
                                        val endAccKey = (if (sipCallIncoming) incomingAccountKey else activeAccountKey)
                                            .ifBlank { activeAccountKey }
                                            .ifBlank { resolveCallAccountKey(call, core) }
                                        val endAccLabel = (if (sipCallIncoming) incomingAccountLabel else activeAccountLabel)
                                            .ifBlank { activeAccountLabel }
                                            .ifBlank { sipAccountLabel(logCtx, endAccKey) }
                                            .ifBlank { endAccKey.substringBefore("@") }
                                        if (activeSipLogTs > 0L) {
                                            finishSipLog(logCtx, activeSipLogTs, sipCallIncoming, wasConnected, dur, logName, logNumber, endAccKey, endAccLabel)
                                        } else {
                                            appendSipLog(logCtx, logNumber, logName, sipCallIncoming, wasConnected, dur, endAccKey, endAccLabel)
                                        }
                                    }
                                    activeSipLogTs = 0L
                                    sipCallLogged = true
                                    releaseMicMute()
                                    /* Make the open Activity re-read and re-render the log right
                                       away — bumping resumeTick alone repainted the old list. */
                                    CallBridge.activity?.let { act ->
                                        act.resumeTick = act.resumeTick + 1
                                        act.scheduleDataRefresh(250)
                                    }
                                }
                                if (sipCallIncoming && !incomingCallAnswered && !missedReplyDone) {
                                    missedReplyDone = true
                                    if (incomingCallerNumber.isNotBlank()) showMissedCallNotification(incomingCallerNumber, a?.activeCallName.orEmpty(), incomingAccountLabel)
                                    autoReplyToMissedCall(incomingCallerNumber)
                                }
                                callStartedAt = 0L
                                callStartedAtMirror = 0L
                                callConnected = false
                                connectedVibrationFired = false
                                if (a != null) { a.callStartedAt = 0L; a.recording = false; a.callConnected = false; a.videoActive = false }
                                /* Do not leave the microphone globally muted for the next call. */
                                if (!hasAnySipCall()) {
                                    muteWanted = false
                                    try { core?.isMicEnabled = true } catch (_: Exception) { }
                                    if (a != null) a.muted = false
                                }
                                preRecordPath = ""
                                recordAutoStart = false
                                speakerWasOn = false
                                activeRouteKey = ""
                                resetRouteKeeper()
                                /* v1.5.107 — quality history + recording auto-backup. Wrapped:
                                   neither may ever delay or break the teardown of a call. */
                                try {
                                    val qCtx = appContext
                                    if (qCtx != null && wasConnected) {
                                        val qKey = activeAccountKey.ifBlank { resolveCallAccountKey(call, core) }
                                        val qNum = activeSipNumber.ifBlank { a?.activeNumber.orEmpty() }
                                        val qSecs = if (startedTs > 0L) ((System.currentTimeMillis() - startedTs) / 1000L).coerceAtLeast(0L) else 0L
                                        CallQualityStore.record(
                                            qCtx, qKey, qNum,
                                            callQualityBest,
                                            try { SipEngine.lastRttMs() } catch (_: Throwable) { -1 },
                                            lastJitterMsMirror,
                                            lastLossPctMirror,
                                            qSecs
                                        )
                                        if (CloudSyncHelper.autoSyncEnabled(qCtx)) {
                                            /* A couple of seconds of slack: the recorder closes the
                                               .mkv file after the call is released, and copying it
                                               earlier could archive a half-written file. */
                                            mainHandler.postDelayed({
                                                Thread { try { CloudSyncHelper.syncNow(qCtx) } catch (_: Throwable) { } }.start()
                                            }, 2500L)
                                        }
                                        /* The widget shows the last call, so repaint it now. */
                                        CallerXWidgetProvider.refresh(qCtx)
                                    }
                                } catch (_: Throwable) { }
                                callQualityBest = 0f
                                /* A G.711-only retry must not leave the phone on a narrow codec
                                   for every later call. */
                                /* Only restore when no compat retry is being started below. */
                                if (dialMediaCompat && retryDialUri == null) { applyDialCodecProfile(false); dialMediaCompat = false }
                                FlipToSilenceDetector.stop()
                                disarmDialWatchdog()
                                stopCodecWatch()
                                scheduleReleaseCallLocks()
                                releaseAudioFocus()
                                /* Start the next attempt once this one is fully torn down. */
                                if (pendingRetryStage != null) {
                                    val stage = pendingRetryStage
                                    pendingRetryStage = null
                                    mainHandler.postDelayed({
                                        try { call.terminate() } catch (_: Throwable) { }
                                        applyTransportRescue(stage)
                                    }, 300L)
                                } else if (retryDialUri != null) {
                                    val nextUri = retryDialUri
                                    val retryNumber = dialOriginalNumber
                                    val retryName = dialName
                                    val retryAccount = dialAccountIndex
                                    val retryVideo = dialVideo
                                    mainHandler.postDelayed({
                                        try { call.terminate() } catch (_: Throwable) { }
                                        startSipCall(retryNumber, retryName, retryAccount, retryVideo, nextUri.orEmpty())
                                    }, 500L)
                                }
                            }
                            else -> { }
                        }
                        if (callKey.isEmpty() || !waitingLegs.contains(callKey)) {
                        lastCallState = when (state) {
                            Call.State.IncomingReceived -> "Incoming SIP call"
                            Call.State.OutgoingInit, Call.State.OutgoingProgress -> "Calling…"
                            Call.State.OutgoingRinging -> "Ringing…"
                            Call.State.OutgoingEarlyMedia -> "Connecting audio…"
                            Call.State.Connected -> "Connected"
                            Call.State.StreamsRunning -> "In call"
                            Call.State.Paused -> "On hold"
                            Call.State.Resuming -> "Resuming…"
                            Call.State.End, Call.State.Released -> "Call ended"
                            Call.State.Error -> "Call failed: $message"
                            else -> lastCallState
                        }
                        a?.callState = lastCallState
                        }
                        val active = state == Call.State.IncomingReceived || state == Call.State.OutgoingInit ||
                            state == Call.State.OutgoingProgress || state == Call.State.OutgoingRinging ||
                            state == Call.State.OutgoingEarlyMedia || state == Call.State.Connected ||
                            state == Call.State.StreamsRunning || state == Call.State.Paused || state == Call.State.Resuming
                        val streamsUp = state == Call.State.Connected || state == Call.State.StreamsRunning ||
                            state == Call.State.Paused || state == Call.State.Resuming
                        /* another call (held, or still ringing) keeps the engine "in a call" */
                        val anotherLive = !active && try {
                            core.calls.any { o -> o !== call && o.state != Call.State.End && o.state != Call.State.Released && o.state != Call.State.Error }
                        } catch (_: Throwable) { false }
                        callActive = active || anotherLive
                        updateProximityWakeLock()
                        if (active) {
                            showCallNotification()
                            startInCallSampler()
                            refreshCallMirror()
                        } else {
                            if (anotherLive) {
                                showCallNotification()      // a held / ringing call is still there: keep its notification
                            } else {
                                cancelCallNotification()
                                stopInCallSampler()
                            }
                            refreshCallMirror()
                            /* A register that was skipped while the call was up runs now. */
                            if (refreshPending) { refreshPending = false; scheduleRefresh(1500) }
                            if (applyPending && !anotherLive) { applyPending = false; appContext?.let { c0 -> mainHandler.postDelayed({ try { applyAccounts(c0) } catch (_: Throwable) { } }, 800L) } }
                            /* Several people calling at once: the callers that were queued behind the first
                               call were only ever shown as "waiting". When that first call ends and another
                               is still ringing, it must ring on this phone now - otherwise the caller hears
                               ringing forever while nothing happens here. */
                            if (state == Call.State.End || state == Call.State.Released || state == Call.State.Error) {
                                val queued = try {
                                    core.calls.firstOrNull { o -> o !== call && o.state == Call.State.IncomingReceived }
                                } catch (_: Throwable) { null }
                                val queuedKey = try { queued?.callLog?.callId.orEmpty() } catch (_: Throwable) { "" }
                                if (queued != null && queuedKey != lastPromotedKey) {
                                    lastPromotedKey = queuedKey
                                    if (a != null) a.callWaiting = false
                                    mainHandler.postDelayed({
                                        try {
                                            if (queued.state == Call.State.IncomingReceived) {
                                                waitingLegs.remove(try { queued.callLog?.callId.orEmpty() } catch (_: Throwable) { "" })
                                                onCallStateChanged(core, queued, Call.State.IncomingReceived, "")
                                            }
                                        } catch (_: Throwable) { }
                                    }, 350L)
                                }
                            }
                        }
                      } catch (t: Throwable) {
                        recordNonFatal("call state ${state.name}", t)
                      }
                    }
                }
            })
            c.start()
            applyCodecSettings()
            applyVoiceProfile()
            try {
                val cm = ctx.getSystemService(ConnectivityManager::class.java)
                if (Build.VERSION.SDK_INT >= 24) cm?.registerDefaultNetworkCallback(netCallback)
                else cm?.registerNetworkCallback(
                    android.net.NetworkRequest.Builder().addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET).build(), netCallback)
            } catch (_: Throwable) { }
            registerHeadsetWatch()
            applyAccounts(ctx)
        } catch (e: Exception) {
            CallBridge.activity?.errorMessage = "VoIP engine couldn't start: ${e.message ?: "unknown error"}"
        }
    }

    /* ---------------------------------------------------------------------------------------
       Headset plugged in / removed during a call. Android 12+ moved the route for a running
       call to the system (AudioDeviceCallback is deprecated for this); on several ROMs the
       already open liblinphone stream keeps playing on the old device, so the headset stays
       silent until the call is restarted. Watching the device list and rebuilding the stream
       fixes that, and can be switched off in Settings (Audio & codec).
       ------------------------------------------------------------------------------------- */
    private var headsetCallback: AudioDeviceCallback? = null
    private var lastHeadsetLabel: String = ""

    private fun registerHeadsetWatch() {
        val ctx = appContext ?: return
        if (headsetCallback != null) return
        try {
            val am = ctx.getSystemService(AudioManager::class.java) ?: return
            lastHeadsetLabel = externalRouteLabel()
            val cb = object : AudioDeviceCallback() {
                override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                    onHeadsetDeviceChange(added = true)
                }
                override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                    onHeadsetDeviceChange(added = false)
                }
            }
            am.registerAudioDeviceCallback(cb, mainHandler)
            headsetCallback = cb
        } catch (t: Throwable) { recordNonFatal("registerHeadsetWatch", t) }
    }

    private fun onHeadsetDeviceChange(added: Boolean) {
        val label = externalRouteLabel()
        val before = lastHeadsetLabel
        if (label == before) return
        lastHeadsetLabel = label
        /* Only a real headset change matters, and only while a SIP call is up. */
        if (!callActive) return
        if (label.isBlank()) {
            mainHandler.post {
                try {
                    android.widget.Toast.makeText(appContext, "Headset disconnected · call audio back on the phone", android.widget.Toast.LENGTH_SHORT).show()
                } catch (_: Exception) { }
            }
            if (autoSwitchToHeadset()) mainHandler.postDelayed({ restartCallAudio() }, 300L)
        } else if (added) {
            mainHandler.post {
                try {
                    android.widget.Toast.makeText(appContext, "$label connected · moving call audio", android.widget.Toast.LENGTH_SHORT).show()
                } catch (_: Exception) { }
            }
            if (autoSwitchToHeadset()) mainHandler.postDelayed({ restartCallAudio() }, 400L)
        }
    }

    fun updateProximityWakeLock() {
        val ctx = appContext ?: return
        val call = activeCall ?: core?.currentCall
        val state = try { call?.state } catch (_: Exception) { null }
        val inConversation = state == Call.State.OutgoingInit ||
            state == Call.State.OutgoingProgress ||
            state == Call.State.OutgoingRinging ||
            state == Call.State.OutgoingEarlyMedia ||
            state == Call.State.Connected ||
            state == Call.State.StreamsRunning ||
            state == Call.State.Paused ||
            state == Call.State.Resuming
        val speakerOn = CallBridge.activity?.speaker ?: speakerPreferred
        val videoOn = CallBridge.activity?.videoActive ?: false
        ProximityScreenController.update(ctx, inActiveCall = inConversation, speakerOn = speakerOn, videoOn = videoOn)
    }

    fun shutdown() {
        /* Stopping the Core with a call up terminates the call and re-enters liblinphone from
           the service's onDestroy — never do that while a call is in progress. */
        if (callActive) return
        try { appContext?.getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(netCallback) } catch (_: Exception) { }
        try { appContext?.let { ProximityScreenController.update(it, inActiveCall = false, speakerOn = false) } } catch (_: Exception) { }
        stopInCallSampler()
        releaseCallLocks()
        releaseAudioFocus()
        try { core?.stop() } catch (_: Exception) { }
        core = null
        blfFriendList = null
        activeCall = null
        callActive = false
        try { appContext?.getSystemService(AudioManager::class.java)?.let { am -> if (am.mode == AudioManager.MODE_IN_COMMUNICATION) am.mode = AudioManager.MODE_NORMAL } } catch (_: Exception) { }
    }

    /** Writes a non-fatal problem next to the crash log so it can be shared from Settings. */
    private fun recordNonFatal(where: String, t: Throwable) {
        try {
            val ctx = appContext ?: return
            val sw = java.io.StringWriter()
            t.printStackTrace(java.io.PrintWriter(sw))
            val stamp = android.text.format.DateFormat.format("yyyy-MM-dd HH:mm:ss", java.util.Date()).toString()
            File(ctx.filesDir, "crash-log.txt").appendText("CallerX non-fatal · $stamp · $where\n$sw\n")
        } catch (_: Exception) { }
    }

    fun refreshRegisters() {
        /* onResume() and Settings both call this. During a call it is deferred instead of
           being sent immediately (see refreshRunnable). */
        if (callActive) { refreshPending = true; return }
        scheduleRefresh(800)
    }

    fun startService(context: Context) {
        ensureNotificationChannels(context)
        try {
            val i = Intent(context, SipKeepAliveService::class.java)
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(i) else context.startService(i)
        } catch (_: Exception) { }
    }

    /* Retries back off instead of hammering the server every 20 s:
       10 s → 20 s → 40 s → 80 s, capped at 120 s, and reset once registered. */
    private var regRetryDelay = 10_000L
    private fun scheduleRegRetry() {
        if (regRetryPending) return
        regRetryPending = true
        mainHandler.postDelayed({
            regRetryPending = false
            if (!isRegistered && !callActive) {
                try { core?.refreshRegisters() } catch (_: Exception) { }
                regRetryDelay = (regRetryDelay * 2).coerceAtMost(120_000L)
                scheduleRegRetry()
            } else if (callActive) {
                refreshPending = true
            } else regRetryDelay = 10_000L
        }, regRetryDelay)
    }

    private val releaseLocksRunnable = Runnable { releaseCallLocks() }

    private fun scheduleReleaseCallLocks() {
        mainHandler.removeCallbacks(releaseLocksRunnable)
        /* Keep Wi-Fi/CPU awake for 2 s after teardown so final SIP BYE/CANCEL
           and 200 OK retransmissions complete reliably on mobile 4G+/CGNAT. */
        mainHandler.postDelayed(releaseLocksRunnable, 2000L)
    }

    private fun acquireCallLocks() {
        mainHandler.removeCallbacks(releaseLocksRunnable)
        val ctx = appContext ?: return
        try {
            if (callWakeLock == null) {
                val pm = ctx.getSystemService(PowerManager::class.java)
                callWakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "callerx:call")
                callWakeLock?.setReferenceCounted(false)
            }
            /* acquire() with a timeout is re-armed on every call event, so a call longer than an hour keeps the CPU awake. */
            callWakeLock?.acquire(3600000L)
        } catch (_: Exception) { }
        try {
            if (callWifiLock == null) {
                val wm = ctx.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
                @Suppress("DEPRECATION")
                val wl = wm?.createWifiLock(android.net.wifi.WifiManager.WIFI_MODE_FULL_HIGH_PERF, "callerx:wifi")
                callWifiLock = wl
                wl?.setReferenceCounted(false)
                wl?.acquire()
            }
        } catch (_: Exception) { }
    }

    private fun releaseCallLocks() {
        try { callWakeLock?.takeIf { it.isHeld }?.release() } catch (_: Exception) { }
        callWakeLock = null
        try { callWifiLock?.takeIf { it.isHeld }?.release() } catch (_: Exception) { }
        callWifiLock = null
    }

    private fun acquireAudioFocus() {
        val ctx = appContext ?: return
        try {
            val am = ctx.getSystemService(AudioManager::class.java) ?: return
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            if (Build.VERSION.SDK_INT >= 26) {
                val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                    .setOnAudioFocusChangeListener(audioFocusListener).build()
                audioFocusHeld = am.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            } else {
                @Suppress("DEPRECATION")
                audioFocusHeld = am.requestAudioFocus(audioFocusListener, AudioManager.STREAM_VOICE_CALL, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            }
        } catch (_: Exception) { }
    }

    private fun releaseAudioFocus() {
        val ctx = appContext ?: return
        try {
            val am = ctx.getSystemService(AudioManager::class.java) ?: return
            am.mode = AudioManager.MODE_NORMAL
            if (audioFocusHeld) {
                if (Build.VERSION.SDK_INT >= 26) {
                    val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                        .setOnAudioFocusChangeListener(audioFocusListener).build()
                    am.abandonAudioFocusRequest(request)
                } else {
                    @Suppress("DEPRECATION")
                    am.abandonAudioFocus(audioFocusListener)
                }
                audioFocusHeld = false
            }
        } catch (_: Exception) { }
    }

    /* Audio routing.
       Three layers decide where call audio goes and they used to fight each other:
         1. AudioManager (the only one that can pick a Bluetooth SCO / wired headset),
         2. liblinphone's own device chooser,
         3. this app's speaker switch.
       Rules now:
         - a user-chosen route (⋮ → Audio output) always wins,
         - otherwise Bluetooth > wired > earpiece, speaker switch beats everything,
         - liblinphone's device is only overridden when it actually lists a matching device;
           when it does not (common for Bluetooth), AudioManager stays in charge,
         - Bluetooth SCO is (re)started on API < 31 and retried when the SCO device is not
           ready yet, which is why headset audio used to stay on the phone speaker. */
    private fun forcedRoute(): String {
        val ctx = appContext ?: return ""
        return try { ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("setting:callRoute", "auto") ?: "auto" } catch (_: Exception) { "auto" }
    }

    fun setCallRoute(route: String) {
        try {
            appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)?.edit()?.putString("setting:callRoute", route)?.apply()
        } catch (_: Exception) { }
        applyAudioRoute(route)
    }

    /** Bluetooth is connected but exposes no call (HFP/SCO) profile — headset audio is impossible. */
    fun bluetoothCallAudioReady(): Boolean = try {
        val am = appContext?.getSystemService(AudioManager::class.java) ?: return true
        if (Build.VERSION.SDK_INT >= 31) {
            am.availableCommunicationDevices.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO }
        } else {
            am.isBluetoothScoAvailableOffCall
        }
    } catch (_: Exception) { true }

    /** True when something is paired/connected over Bluetooth audio at all (A2DP or SCO). */
    fun bluetoothConnected(): Boolean = try {
        val am = appContext?.getSystemService(AudioManager::class.java) ?: return false
        am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
        }
    } catch (_: Exception) { false }

    /* Every device type that can carry a headset/speakerphone call. USB-C earphones show up
       as USB_HEADSET (digital), USB_DEVICE (DAC/AUX) or even WIRED_HEADPHONES on some ROMs. */
    private val EXTERNAL_ROUTE_TYPES = setOf(
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE,
        AudioDeviceInfo.TYPE_USB_ACCESSORY,
        AudioDeviceInfo.TYPE_LINE_ANALOG,
        AudioDeviceInfo.TYPE_AUX_LINE,
        AudioDeviceInfo.TYPE_HEARING_AID
    )

    /** availableCommunicationDevices is API 31+: older phones get an empty list instead of a NoSuchMethodError crash. */
    private fun commDevices(am: AudioManager): List<AudioDeviceInfo> =
        if (Build.VERSION.SDK_INT >= 31) try { am.availableCommunicationDevices } catch (_: Throwable) { emptyList() } else emptyList()

    private fun communicationTarget(am: AudioManager, choice: String): AudioDeviceInfo? {
        val devices = commDevices(am)
        if (devices.isEmpty()) return null
        fun pick(type: Int) = devices.firstOrNull { it.type == type }
        val sco = pick(AudioDeviceInfo.TYPE_BLUETOOTH_SCO) ?: pick(AudioDeviceInfo.TYPE_HEARING_AID)
        val usb = pick(AudioDeviceInfo.TYPE_USB_HEADSET)
            ?: pick(AudioDeviceInfo.TYPE_USB_DEVICE)
            ?: pick(AudioDeviceInfo.TYPE_USB_ACCESSORY)
        val wired = pick(AudioDeviceInfo.TYPE_WIRED_HEADSET)
            ?: pick(AudioDeviceInfo.TYPE_WIRED_HEADPHONES)
            ?: pick(AudioDeviceInfo.TYPE_LINE_ANALOG)
            ?: pick(AudioDeviceInfo.TYPE_AUX_LINE)
        return when (choice) {
            "speaker" -> pick(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) ?: devices.firstOrNull()
            "earpiece" -> pick(AudioDeviceInfo.TYPE_BUILTIN_EARPIECE) ?: pick(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
            "bluetooth" -> sco
            "usb" -> usb
            "wired" -> wired ?: usb
            else -> sco ?: (wired ?: usb) ?: pick(AudioDeviceInfo.TYPE_BUILTIN_EARPIECE) ?: pick(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
        }
    }

    /** Readable name for an AudioDeviceInfo type (used by the diagnostics dialog). */
    fun audioTypeName(type: Int): String = when (type) {
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "Earpiece"
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Speaker"
        AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired headset (mic)"
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired headphones"
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth SCO (call)"
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth A2DP (music)"
        AudioDeviceInfo.TYPE_USB_DEVICE -> "USB device (DAC / AUX)"
        AudioDeviceInfo.TYPE_USB_ACCESSORY -> "USB accessory"
        AudioDeviceInfo.TYPE_USB_HEADSET -> "USB-C headset"
        AudioDeviceInfo.TYPE_LINE_ANALOG -> "Line analog"
        AudioDeviceInfo.TYPE_LINE_DIGITAL -> "Line digital"
        AudioDeviceInfo.TYPE_AUX_LINE -> "AUX line"
        AudioDeviceInfo.TYPE_HEARING_AID -> "Hearing aid"
        AudioDeviceInfo.TYPE_BLE_HEADSET -> "BLE headset"
        AudioDeviceInfo.TYPE_BLE_SPEAKER -> "BLE speaker"
        else -> "type $type"
    }

    /** Everything the phone reports about call audio — shown in Settings → Audio diagnostics. */
    private var testTone: ToneGenerator? = null

    /** Plays 1.5 s of DTMF through whatever route is selected, so a silent headset is obvious. */
    fun playTestTone() {
        try {
            testTone?.let { runCatching { it.release() } }
            val am = appContext?.getSystemService(AudioManager::class.java)
            val inCall = callActive
            if (!inCall) { try { am?.mode = AudioManager.MODE_IN_COMMUNICATION } catch (_: Exception) { } }
            val gen = ToneGenerator(if (inCall) AudioManager.STREAM_VOICE_CALL else AudioManager.STREAM_MUSIC, 85)
            testTone = gen
            gen.startTone(ToneGenerator.TONE_DTMF_5, 1500)
            mainHandler.postDelayed({
                try { gen.release() } catch (_: Exception) { }
                testTone = null
                if (!inCall) try { am?.mode = AudioManager.MODE_NORMAL } catch (_: Exception) { }
            }, 1900L)
        } catch (t: Throwable) { recordNonFatal("playTestTone", t) }
    }

    fun audioDiagnostics(): String {
        val ctx = appContext ?: return "Audio engine not running"
        return try {
            val am = ctx.getSystemService(AudioManager::class.java) ?: return "AudioManager missing"
            val sb = StringBuilder()
            sb.appendLine("CallerX audio diagnostics")
            sb.appendLine("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · ${Build.MANUFACTURER} ${Build.MODEL}")
            sb.appendLine("preferred route: ${forcedRoute()} · speaker toggle: $speakerPreferred")
            sb.appendLine("app route: ${routeKeyForUi()} · call active: $callActive · fixes: $routeFixes")
            sb.appendLine("sdk speaker flag: " + (sdkSpeakerFlagValue()?.toString() ?: "n/a"))
            sb.appendLine("mode: ${am.mode} · speakerphone: ${am.isSpeakerphoneOn}")
            sb.appendLine("mic: wanted=$muteWanted call=" + (try { liveCall()?.microphoneMuted?.toString() } catch (_: Exception) { null } ?: "-") +
                " coreEnabled=" + (try { core?.isMicEnabled?.toString() } catch (_: Exception) { null } ?: "-") +
                " halMute=" + (try { am.isMicrophoneMute.toString() } catch (_: Exception) { "-" }) + " retries=$muteRetries")
            sb.appendLine("call volume: ${am.getStreamVolume(AudioManager.STREAM_VOICE_CALL)}/${am.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)}")
            sb.appendLine("bluetooth: connected=${bluetoothConnected()} hfpReady=${bluetoothCallAudioReady()}")
            if (Build.VERSION.SDK_INT >= 31) {
                sb.appendLine("current communication device: " + (am.communicationDevice?.let { audioTypeName(it.type) } ?: "none (Android decides)"))
                sb.appendLine("available for calls:")
                am.availableCommunicationDevices.forEach { sb.appendLine("  • ${audioTypeName(it.type)} — ${it.productName}") }
            }
            sb.appendLine("outputs:")
            am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).forEach { sb.appendLine("  • ${audioTypeName(it.type)} — ${it.productName}") }
            sb.appendLine("liblinphone devices:")
            try {
                core?.audioDevices?.forEach { d -> sb.appendLine("  • ${d.type} — id=${d.id}") }
                sb.appendLine("  output now: " + (core?.outputAudioDevice?.let { "${it.type} id=${it.id}" } ?: "unset"))
            } catch (_: Exception) { }
            sb.appendLine("inputs:")
            am.getDevices(AudioManager.GET_DEVICES_INPUTS).forEach { sb.appendLine("  • ${audioTypeName(it.type)} — ${it.productName}") }
            sb.appendLine("liblinphone extended devices:")
            try {
                core?.extendedAudioDevices?.forEach { d ->
                    sb.appendLine("  • ${d.type} driver=${d.driverName} — id=${d.id}")
                }
                sb.appendLine("  core output=" + (core?.outputAudioDevice?.let { "${it.type} driver=${it.driverName}" } ?: "unset"))
                sb.appendLine("  core default out=" + (core?.defaultOutputAudioDevice?.let { "${it.type} driver=${it.driverName}" } ?: "unset"))
            } catch (_: Exception) { }
            sb.appendLine("live call:")
            try {
                val lc = liveCall()
                if (lc == null) sb.appendLine("  no SIP call right now")
                else {
                    sb.appendLine("  state=${lc.state} connected=$callConnected mic=${lc.microphoneMuted} recording=${lc.isRecording()}")
                    sb.appendLine("  output=" + (lc.outputAudioDevice?.let { "${it.type} id=${it.id}" } ?: "SDK default"))
                    sb.appendLine("  input=" + (lc.inputAudioDevice?.let { "${it.type} id=${it.id}" } ?: "SDK default"))
                    val st = lc.audioStats
                    if (st != null) sb.appendLine("  rtp down=${st.downloadBandwidth} kbit/s up=${st.uploadBandwidth} kbit/s loss=${st.receiverLossRate} jitter=${st.jitterBufferSizeMs}ms")
                }
            } catch (_: Exception) { }
            sb.toString()
        } catch (t: Throwable) { "Diagnostics failed: ${t.message}" }
    }

    /* ---------- ② headset-only mode ---------- */
    fun headsetOnly(): Boolean = try {
        appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)?.getBoolean("setting:headsetOnly", false) ?: false
    } catch (_: Exception) { false }

    /** Which external devices are attached right now, e.g. "usb|wired|bt". */
    fun currentRouteSignature(): String = try {
        val am = appContext?.getSystemService(AudioManager::class.java) ?: return ""
        val types = if (Build.VERSION.SDK_INT >= 31) {
            commDevices(am).map { it.type }
        } else {
            buildList {
                if (try { am.isWiredHeadsetOn } catch (_: Exception) { false }) add(AudioDeviceInfo.TYPE_WIRED_HEADSET)
                if (try { am.isBluetoothScoOn || am.isBluetoothA2dpOn } catch (_: Exception) { false }) add(AudioDeviceInfo.TYPE_BLUETOOTH_SCO)
            }
        }
        types.filter { it in EXTERNAL_ROUTE_TYPES }.sorted().joinToString("|")
    } catch (_: Exception) { "" }

    /** Friendly name for the plugged-in device, used by the toast and by auto-routing. */
    fun externalRouteLabel(): String = try {
        val am = appContext?.getSystemService(AudioManager::class.java) ?: return ""
        /* getDevices() works on every API level; availableCommunicationDevices() is API 31+
           and sometimes lags a second behind a headset that was just plugged in. */
        val types = buildSet {
            try { am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).forEach { add(it.type) } } catch (_: Exception) { }
            if (Build.VERSION.SDK_INT >= 31) {
                try { am.availableCommunicationDevices.forEach { add(it.type) } } catch (_: Exception) { }
            }
        }
        when {
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO in types || AudioDeviceInfo.TYPE_HEARING_AID in types ||
                AudioDeviceInfo.TYPE_BLE_HEADSET in types -> "Bluetooth headset"
            AudioDeviceInfo.TYPE_USB_HEADSET in types || AudioDeviceInfo.TYPE_USB_DEVICE in types || AudioDeviceInfo.TYPE_USB_ACCESSORY in types -> "USB-C headset"
            AudioDeviceInfo.TYPE_WIRED_HEADSET in types || AudioDeviceInfo.TYPE_WIRED_HEADPHONES in types ||
                AudioDeviceInfo.TYPE_LINE_ANALOG in types || AudioDeviceInfo.TYPE_AUX_LINE in types -> "Wired headset"
            else -> ""
        }
    } catch (_: Exception) { "" }

    private var announcedRoute = ""

    /** The speaker state shown in the UI (not a leftover flag from the previous call). */
    private fun currentSpeakerWanted(): Boolean = CallBridge.activity?.speaker ?: speakerPreferred

    /* ---------- Call audio output ------------------------------------------------------------
       All the previous device guessing is gone: no AudioDeviceCallback, no polling, no
       liblinphone device juggling, no forcing the earpiece. Call audio now works the way Google
       Phone and Truecaller do:
         • Android (and liblinphone) route a call to a plugged-in headset by themselves;
         • the app changes the route only when the user asks for one — the Speaker button opens
           the list of devices the phone actually reports, and picking one applies it.
       ------------------------------------------------------------------------------------- */

    /** Route currently in use, for the tick mark in the picker. */
    fun currentAudioRoute(): String {
        val ctx = appContext ?: return if (speakerPreferred) "speaker" else "auto"
        val am = try { ctx.getSystemService(AudioManager::class.java) } catch (_: Exception) { null } ?: return "auto"
        return try {
            if (Build.VERSION.SDK_INT >= 31) {
                when (am.communicationDevice?.type) {
                    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "speaker"
                    AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "earpiece"
                    AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLE_HEADSET,
                    AudioDeviceInfo.TYPE_HEARING_AID -> "bluetooth"
                    AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "wired"
                    AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_DEVICE -> "usb"
                    else -> "auto"
                }
            } else if (am.isSpeakerphoneOn) "speaker" else "auto"
        } catch (_: Exception) { "auto" }
    }

    /**
     * Applies a route ("auto", "speaker", "earpiece", "bluetooth", "wired", "usb") to the live
     * call.
     *
     * v1.5.108 — exactly ONE router is allowed to touch the call audio now: AudioManager.
     * Bluetooth ("bluetooth" and "auto"-with-a-headset) is no longer mirrored into liblinphone.
     * Telling the SDK to select its Bluetooth card while Android had not brought the HFP link up
     * yet made mediastreamer2 fall back to the LOUDSPEAKER: that was the "speaker turns itself on
     * during the call" bug, and the reason a connected TWS earbud stayed silent (only the end-of-
     * call beep, which goes over A2DP, could be heard). Android's communication device is what an
     * AAudio voice stream follows, so it is authoritative.
     */
    @Suppress("DEPRECATION")
    fun applyAudioRoute(requested: String) {
        if (appContext == null) return
        /* v1.5.109 — "Bluetooth" saved from a call with the earbuds on must not be a dead end on
           the next call when they are off: an unavailable explicit device falls back to
           "Automatic" instead of doing nothing (which used to leave the call on the loudspeaker). */
        val key = effectiveRouteKey(requested)
        activeRouteKey = key
        speakerPreferred = key == "speaker"
        speakerChosenByUser = key == "speaker"
        CallBridge.activity?.speaker = key == "speaker"
        /* liblinphone has its own "prefer the loudspeaker" flag. Leaving it at the SDK default is
           what made the phone jump to the speaker; it is switched off unless the speaker was
           explicitly chosen (reached by reflection so a build without that API still compiles). */
        try { sdkSpeakerFlag(key == "speaker") } catch (_: Throwable) { }
        applyAndroidOutput(key)
        /* Only devices the SDK really has are mirrored now. The earpiece is NOT named any more:
           v1.5.108 did that and the SDK's "Earpiece" card turned out to be silent on this phone —
           that is why only the loudspeaker had sound. "Automatic"/"earpiece" leave the SDK on its
           own default, which is the earpiece, and that always worked. */
        try {
            val mirror = when (key) {
                "speaker", "wired", "usb" -> key
                /* The SDK's Bluetooth card is only named once Android is really routing to the
                   earbuds. Naming it earlier is what used to bounce the call to the loudspeaker. */
                "bluetooth" -> if (androidOnBluetooth()) key else null
                /* "auto" with something plugged in: name that device for the SDK as well — it is
                   the only reliable way to move the SDK's own audio track to a headset. With no
                   headset the SDK keeps its default (earpiece), which always worked. */
                "auto" -> autoHeadsetKey()?.let { if (it == "bluetooth" && !androidOnBluetooth()) null else it }
                else -> null
            }
            if (mirror != null) {
                val dev = linphoneDeviceFor(mirror)
                if (dev != null) {
                    val call = liveCall()
                    if (call != null) call.outputAudioDevice = dev else core?.outputAudioDevice = dev
                } else {
                    SipLogBuffer.append("WARN", "audio", "the SIP engine has no $mirror output device — letting Android route it")
                }
            }
            /* No reloadSoundDevices() and no explicit earpiece while a call is up: both were
               tried and both broke the audio on this ROM. */
        } catch (t: Throwable) { recordNonFatal("applyAudioRoute.linphone", t) }
        headsetActive = when (key) {
            "bluetooth", "wired", "usb" -> true
            "speaker", "earpiece" -> false
            else -> autoHeadsetKey() != null
        }
        /* Android sometimes refuses the first request while the route is still being set up
           (a just-connected earbud, or a call whose stream just started). Verify and retry once. */
        if (callActive) {
            mainHandler.postDelayed({
                try {
                    if (!callActive) return@postDelayed
                    val c = appContext?.getSystemService(AudioManager::class.java) ?: return@postDelayed
                    val wantType = desiredCommunicationType(c, activeRouteKey.ifBlank { key })
                    val nowType = if (Build.VERSION.SDK_INT >= 31) c.communicationDevice?.type else null
                    if (wantType != null && nowType != wantType) applyAndroidOutput(activeRouteKey.ifBlank { key })
                } catch (_: Throwable) { }
            }, 500L)
        }
    }

    /**
     * An explicit route whose device is gone becomes "Automatic". The saved preference is left
     * untouched, so the earbuds are picked up again the moment they are back.
     */
    private fun effectiveRouteKey(requested: String): String {
        if (requested != "bluetooth" && requested != "wired" && requested != "usb") return requested
        val ctx = appContext ?: return requested
        val am = try { ctx.getSystemService(AudioManager::class.java) } catch (_: Exception) { null } ?: return requested
        val types = commDevices(am).map { it.type }
        val outs = try { am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).map { it.type } } catch (_: Exception) { emptyList() }
        fun any(type: Int) = types.contains(type) || outs.contains(type)
        return when (requested) {
            "bluetooth" -> if (any(AudioDeviceInfo.TYPE_BLUETOOTH_SCO) || any(AudioDeviceInfo.TYPE_BLE_HEADSET) ||
                any(AudioDeviceInfo.TYPE_HEARING_AID) || any(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) requested else "auto"
            "wired" -> if (any(AudioDeviceInfo.TYPE_WIRED_HEADSET) || any(AudioDeviceInfo.TYPE_WIRED_HEADPHONES)) requested else "auto"
            else -> if (any(AudioDeviceInfo.TYPE_USB_HEADSET) || any(AudioDeviceInfo.TYPE_USB_DEVICE) || any(AudioDeviceInfo.TYPE_USB_ACCESSORY)) requested else "auto"
        }
    }

    /**
     * liblinphone's `setSpeakerEnabled` (Android/AAudio builds differ between SDK releases, so it is
     * called reflectively). Returns the value that was set, or null when the SDK has no such API.
     */
    private fun sdkSpeakerFlag(on: Boolean?): Boolean? {
        val c = core ?: return null
        return try {
            val m = c.javaClass.methods.firstOrNull {
                (it.name == "setSpeakerEnabled" || it.name == "setIsSpeakerEnabled") &&
                    it.parameterTypes.size == 1 && it.parameterTypes[0] == java.lang.Boolean.TYPE &&
                    it.returnType == Void.TYPE
            } ?: return null
            if (on != null) m.invoke(c, on)
            true
        } catch (_: Throwable) { null }
    }

    /* ---------- v1.5.108 route bookkeeping (see enforceCallRoute) ---------- */
    private var routeKeeperAt = 0L
    private var routeFixes = 0
    private var btRouteMisses = 0
    private var btRouteMissReported = false
    private var btScoRequestedAt = 0L
    private var btPermAsked = false
    private var btMirroredToSdk = false

    private fun resetRouteKeeper() {
        routeKeeperAt = 0L
        routeFixes = 0
        btRouteMisses = 0
        btRouteMissReported = false
        btScoRequestedAt = 0L
        btPermAsked = false
        btMirroredToSdk = false
    }

    /** True when Android is already routing the call to the earbuds. */
    @Suppress("DEPRECATION")
    private fun androidOnBluetooth(): Boolean = try {
        val am = appContext?.getSystemService(AudioManager::class.java) ?: return false
        if (Build.VERSION.SDK_INT >= 31) {
            val t = am.communicationDevice?.type
            t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || t == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                t == AudioDeviceInfo.TYPE_HEARING_AID
        } else am.isBluetoothScoOn
    } catch (_: Throwable) { false }

    private fun isHeadsetType(type: Int): Boolean = type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
        type == AudioDeviceInfo.TYPE_BLE_HEADSET || type == AudioDeviceInfo.TYPE_HEARING_AID ||
        type == AudioDeviceInfo.TYPE_WIRED_HEADSET || type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
        type == AudioDeviceInfo.TYPE_USB_HEADSET || type == AudioDeviceInfo.TYPE_USB_DEVICE

    /** True when a Bluetooth headset (even a media-only A2DP one) looks connected. */
    private fun bluetoothHeadsetPresent(): Boolean = try {
        val am = appContext?.getSystemService(AudioManager::class.java) ?: return false
        am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_HEARING_AID || it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
        }
    } catch (_: Throwable) { false }

    /** The device type a route key wants, or null when Android does not offer it (yet). */
    private fun desiredCommunicationType(am: AudioManager, key: String): Int? {
        val devices = commDevices(am)
        fun has(t: Int) = devices.any { it.type == t }
        val bt = listOf(AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_HEARING_AID)
            .firstOrNull { has(it) }
        val wired = listOf(AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES).firstOrNull { has(it) }
        val usb = listOf(AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_ACCESSORY)
            .firstOrNull { has(it) }
        return when (key) {
            "speaker" -> AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
            "earpiece" -> AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
            "bluetooth" -> bt
            "wired" -> wired ?: usb
            "usb" -> usb
            /* "auto": headset first, then the earpiece — never the loudspeaker by itself. */
            else -> bt ?: (wired ?: usb) ?: AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
        }
    }

    /**
     * Asks Android to bring the headset profile (HFP) up, so the SCO device Android needs for call
     * audio actually appears. Deprecated, but it is still the only handle an app has for that on
     * many ROMs; harmless when the stack ignores it.
     */
    @Suppress("DEPRECATION")
    private fun kickBluetoothSco(am: AudioManager) {
        val now = System.currentTimeMillis()
        if (now - btScoRequestedAt < 4000L) return
        btScoRequestedAt = now
        try {
            if (!am.isBluetoothScoOn) {
                am.startBluetoothSco()
                SipLogBuffer.append("INFO", "audio", "asked Android to bring up the Bluetooth call (HFP) route")
            }
        } catch (t: Throwable) { recordNonFatal("startBluetoothSco", t) }
    }

    /** Applies a route to Android only; returns true when the device was accepted. */
    @Suppress("DEPRECATION")
    private fun applyAndroidOutput(key: String): Boolean {
        val ctx = appContext ?: return false
        val am = try { ctx.getSystemService(AudioManager::class.java) } catch (_: Exception) { null } ?: return false
        return try {
            if (Build.VERSION.SDK_INT < 31) {
                when (key) {
                    "speaker" -> am.isSpeakerphoneOn = true
                    "bluetooth" -> { am.startBluetoothSco(); am.isBluetoothScoOn = true }
                    else -> {
                        am.isSpeakerphoneOn = false
                        try { am.stopBluetoothSco(); am.isBluetoothScoOn = false } catch (_: Exception) { }
                    }
                }
                true
            } else {
                /* An Android route request only means something in a communication mode. */
                if (callActive && am.mode != AudioManager.MODE_IN_COMMUNICATION) {
                    try { am.mode = AudioManager.MODE_IN_COMMUNICATION } catch (_: Exception) { }
                }
                val wantsBt = key == "bluetooth" || (key == "auto" && bluetoothHeadsetPresent())
                val type = desiredCommunicationType(am, key)
                if (type == null) { kickBluetoothSco(am); false } else {
                    val devices = commDevices(am)
                    val dev = devices.firstOrNull { it.type == type }
                    if (dev == null) {
                        false
                    } else if (wantsBt && !isHeadsetType(type)) {
                        /* Bluetooth is wanted but Android still only offers the phone audio:
                           the HFP link is not up. Kick it, and hold the call on the earpiece
                           meanwhile — never leave it on the loudspeaker. */
                        kickBluetoothSco(am)
                        val ear = devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                        if (ear != null) {
                            try { am.setCommunicationDevice(ear) } catch (_: Exception) { }
                        }
                        false
                    } else {
                        /* Bring the headset profile up before asking for the device: several
                           ROMs (HyperOS included) only hand out the SCO route once the HFP link
                           is live, and only then does the request stick. */
                        val btType = type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                            type == AudioDeviceInfo.TYPE_BLE_HEADSET || type == AudioDeviceInfo.TYPE_HEARING_AID
                        if (btType) {
                            try { if (!am.isBluetoothScoOn) am.startBluetoothSco() } catch (_: Exception) { }
                        } else if (!wantsBt) {
                            try { if (am.isBluetoothScoOn) { am.stopBluetoothSco(); am.isBluetoothScoOn = false } } catch (_: Exception) { }
                        }
                        val ok = try { am.setCommunicationDevice(dev) } catch (_: Exception) { false }
                        if (ok) btScoRequestedAt = 0L
                        /* v1.5.109 — the deprecated isSpeakerphoneOn setter is NOT touched here
                           any more: on API 31+ it can clear the communication device that was just
                           set (that is why a chosen earbud sometimes fell straight back). */
                        ok
                    }
                }
            }
        } catch (t: Throwable) { recordNonFatal("applyAndroidOutput", t); false }
    }

    /**
     * v1.5.108 — keeps the live call on the device it is supposed to be on.
     *
     * Runs from the in-call sampler (every 2 s). Android may move the stream by itself after the
     * codec re-negotiates, after a pause/resume, or when the HFP link comes up late — and the old
     * code never looked again. Two bugs are fixed by looking:
     *   • the call silently sitting on the LOUDSPEAKER while the screen said "Bluetooth";
     *   • a TWS earbud that was connected but never used, because its SCO device only appears a
     *     couple of seconds after the call starts.
     * It only ever sets the device the current route key asks for, at most 10 corrections per
     * call, and it never touches a cellular (Telecom) call.
     */
    fun enforceCallRoute() {
        if (!callActive) return
        if (TelecomCallBridge.currentCall != null) return
        if (Build.VERSION.SDK_INT < 31) return
        val ctx = appContext ?: return
        val am = try { ctx.getSystemService(AudioManager::class.java) } catch (_: Exception) { null } ?: return
        try {
            /* setCommunicationDevice() is only honoured while Android is in a communication
               mode. liblinphone usually sets it, but on this ROM it was back at 0 (MODE_NORMAL)
               in the middle of a call — and then no route request had any effect at all. */
            if (am.mode != AudioManager.MODE_IN_COMMUNICATION) {
                try { am.mode = AudioManager.MODE_IN_COMMUNICATION } catch (_: Exception) { }
            }
            val key = effectiveRouteKey(activeRouteKey.ifBlank { forcedRoute() }.ifBlank { "auto" })
            var desired = desiredCommunicationType(am, key)
            val wantsBt = key == "bluetooth" || (key == "auto" && bluetoothHeadsetPresent())
            val headsetRouteReady = desired?.let { isHeadsetType(it) } == true
            if (wantsBt && !headsetRouteReady) {
                if (btRouteMisses < 3) {
                    btRouteMisses++
                    kickBluetoothSco(am)
                    /* Android 12+ hides the headset's call route from an app that was never
                       granted BLUETOOTH_CONNECT — ask once instead of failing silently. */
                    if (!btPermAsked) {
                        btPermAsked = true
                        try {
                            val act = CallBridge.activity
                            if (act != null && act.needsBluetoothPermission()) {
                                SipLogBuffer.append("WARN", "audio", "BLUETOOTH_CONNECT is not granted — the earbud cannot carry call audio")
                                act.requestBluetoothPermission()
                            }
                        } catch (_: Throwable) { }
                    }
                    return
                }
                if (!btRouteMissReported) {
                    btRouteMissReported = true
                    SipLogBuffer.append("WARN", "audio", "Bluetooth is connected but offers no call (HFP) audio — using the phone route for this call")
                    mainHandler.post {
                        try {
                            android.widget.Toast.makeText(
                                ctx,
                                "Bluetooth has no call audio (HFP). Enable \u201cPhone calls\u201d for the earbuds in Bluetooth settings, or the call stays on the phone.",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        } catch (_: Exception) { }
                    }
                }
                if (key == "bluetooth") return
                desired = desiredCommunicationType(am, "wired") ?: AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
            }
            val want: Int = desired ?: return
            val actual = try { am.communicationDevice } catch (_: Exception) { null }
            if (actual != null && actual.type == want) {
                headsetActive = isHeadsetType(want)
                return
            }
            val now = System.currentTimeMillis()
            if (now - routeKeeperAt < 1500L) return
            routeKeeperAt = now
            if (routeFixes >= 10) return
            val devices = commDevices(am)
            val dev = devices.firstOrNull { it.type == want } ?: return
            routeFixes++
            if (try { am.setCommunicationDevice(dev) } catch (_: Exception) { false }) {
                headsetActive = isHeadsetType(want)
                /* The speaker button mirror follows the device that is really in use. */
                try { CallBridge.activity?.speaker = want == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER } catch (_: Throwable) { }
                SipLogBuffer.append("INFO", "audio", "call audio kept on " + audioTypeName(want))
                /* Android accepted the earbud: now (and only now) tell the SIP engine about it. */
                if (!btMirroredToSdk && (want == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                        want == AudioDeviceInfo.TYPE_BLE_HEADSET || want == AudioDeviceInfo.TYPE_HEARING_AID)) {
                    btMirroredToSdk = true
                    try {
                        val sdkDev = linphoneDeviceFor("bluetooth")
                        if (sdkDev != null) {
                            liveCall()?.outputAudioDevice = sdkDev
                            SipLogBuffer.append("INFO", "audio", "SIP engine audio device moved to " + sdkDev.type)
                        } else {
                            SipLogBuffer.append("WARN", "audio", "the SIP engine has no Bluetooth output device — Android routing only")
                        }
                    } catch (_: Throwable) { }
                }
            }
        } catch (t: Throwable) { recordNonFatal("enforceCallRoute", t) }
    }

    /** The route the app is on, for the tick in the in-call Audio Output list. */
    fun routeKeyForUi(): String = try {
        if (callActive && activeRouteKey.isNotBlank()) activeRouteKey
        else forcedRoute().ifBlank { "auto" }
    } catch (_: Exception) { "auto" }

    /** Read back liblinphone's own speaker flag (diagnostics only). */
    internal fun sdkSpeakerFlagValue(): Boolean? = try {
        val c = core ?: return null
        val m = c.javaClass.methods.firstOrNull {
            (it.name == "isSpeakerEnabled" || it.name == "getSpeakerEnabled") && it.parameterTypes.isEmpty()
        } ?: return null
        m.invoke(c) as? Boolean
    } catch (_: Throwable) { null }

    /** What the call audio is really on right now ("Bluetooth", "Speaker", "Phone earpiece" …). */
    fun liveAudioRouteLabel(): String {
        val ctx = appContext ?: return ""
        val am = try { ctx.getSystemService(AudioManager::class.java) } catch (_: Exception) { null } ?: return ""
        val type = try {
            if (Build.VERSION.SDK_INT >= 31) am.communicationDevice?.type
            else if (am.isSpeakerphoneOn) AudioDeviceInfo.TYPE_BUILTIN_SPEAKER else AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
        } catch (_: Exception) { null } ?: return ""
        return when (type) {
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_HEARING_AID -> "Bluetooth"
            AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired headset"
            AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_DEVICE -> "USB-C headset"
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Speaker"
            AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "Phone earpiece"
            else -> ""
        }
    }

    /** Which headset is plugged in right now, as an [applyAudioRoute] key ("auto" when none). */
    fun autoHeadsetKey(): String? {
        val ctx = appContext ?: return null
        val am = try { ctx.getSystemService(AudioManager::class.java) } catch (_: Exception) { null } ?: return null
        val types = try {
            if (Build.VERSION.SDK_INT >= 31) am.availableCommunicationDevices.map { it.type }
            else am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).map { it.type }
        } catch (_: Exception) { emptyList() }
        return when {
            types.any { it == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || it == AudioDeviceInfo.TYPE_BLE_HEADSET || it == AudioDeviceInfo.TYPE_HEARING_AID } -> "bluetooth"
            types.any { it == AudioDeviceInfo.TYPE_USB_HEADSET || it == AudioDeviceInfo.TYPE_USB_DEVICE } -> "usb"
            types.any { it == AudioDeviceInfo.TYPE_WIRED_HEADSET || it == AudioDeviceInfo.TYPE_WIRED_HEADPHONES } -> "wired"
            else -> null
        }
    }

    /**
     * Fixes the audio device in the call parameters *before* the call is created. This is the
     * only moment that is guaranteed to be applied by mediastreamer2: once a connected call is
     * running the sound card is already open, and asking for a device afterwards is a re-route
     * that several ROMs simply ignore. Used together with applyAudioRoute().
     */
    private fun prepareCallAudioRoute(params: CallParams?) {
        if (params == null) return
        try {
            val pref = forcedRoute()
            val key = if (pref.isNotBlank() && pref != "auto") pref else autoHeadsetKey() ?: return
            /* v1.5.108 — Bluetooth is left to Android: the SCO device only exists once the HFP
               link is up, and naming the SDK's Bluetooth card before that makes mediastreamer2
               open the loudspeaker instead. */
            if (key == "bluetooth") return
            val dev = linphoneDeviceFor(key) ?: return
            params.outputAudioDevice = dev
        } catch (_: Throwable) { }
    }

    /** The liblinphone device that matches a route key, from the *extended* device list. */
    private fun linphoneDeviceFor(key: String): AudioDevice? {
        val c = core ?: return null
        val all: List<AudioDevice> = try { c.extendedAudioDevices.toList() } catch (_: Exception) { emptyList() }
        if (all.isEmpty()) return null
        fun wantedType(name: String): Boolean = when (key) {
            "bluetooth" -> name.contains("Bluetooth", true) || name.contains("Hearing", true)
            "wired" -> name.contains("Headset", true) || name.contains("Headphone", true)
            "usb" -> name.contains("Headset", true) || name.contains("Headphone", true) || name.contains("Usb", true)
            "speaker" -> name.contains("Speaker", true)
            "earpiece" -> name.contains("Earpiece", true)
            else -> false
        }
        val candidates = all.filter { wantedType(it.type.name) }
        if (candidates.isEmpty()) return null
        /* AAudio can select an exact device; OpenSLES cannot. Prefer AAudio. */
        return candidates.firstOrNull { it.driverName?.contains("AAudio", true) == true } ?: candidates.first()
    }

    /**
     * Every output this phone offers right now: Automatic, the earpiece, the loudspeaker and
     * whichever Bluetooth / wired / USB-C headset is connected. This is the list the Speaker
     * button opens during a call.
     */
    fun audioRouteChoices(): List<Pair<String, String>> {
        val ctx = appContext
        val base = mutableListOf("auto" to "Automatic (headset if connected)", "earpiece" to "Phone earpiece", "speaker" to "Speaker")
        val am = try { ctx?.getSystemService(AudioManager::class.java) } catch (_: Exception) { null } ?: return base
        val devices: List<AudioDeviceInfo> = try {
            if (Build.VERSION.SDK_INT >= 31) am.availableCommunicationDevices.toList()
            else am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList()
        } catch (_: Exception) { emptyList() }
        for (d in devices) {
            val name = try { d.productName?.toString().orEmpty() } catch (_: Exception) { "" }
            val label = when (d.type) {
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_HEARING_AID ->
                    "Bluetooth" + if (name.isBlank()) "" else " · $name"
                AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES ->
                    "Wired headset" + if (name.isBlank()) "" else " · $name"
                AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_DEVICE ->
                    "USB-C headset" + if (name.isBlank()) "" else " · $name"
                else -> null
            } ?: continue
            val key = when (d.type) {
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_HEARING_AID -> "bluetooth"
                AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "wired"
                else -> "usb"
            }
            base.add(key to label)
        }
        /* An earbud that is connected but has not exposed its call (SCO) profile yet still has to
           be selectable — the route keeper brings the profile up when it is chosen. */
        if (base.none { it.first == "bluetooth" } && bluetoothHeadsetPresent()) {
            base.add("bluetooth" to "Bluetooth")
        }
        return base.distinctBy { it.first }
    }

    /** Speaker button: on ⇄ off. */
    fun routeAudio(preferSpeaker: Boolean) {
        applyAudioRoute(if (preferSpeaker) "speaker" else "auto")
    }

    /**
     * Re-applies the route the call is already on.
     *
     * v1.5.105 — it used to re-apply the value saved in Settings, so every audio repair and every
     * network refresh silently moved a call the user had put on the speaker back to the earpiece
     * (and the other way round when the saved value was "speaker"). A running call now keeps its
     * route; the saved setting is only used when no route has been chosen yet.
     */
    fun reapplyAudioRoute() {
        val key = if (callActive && activeRouteKey.isNotBlank()) {
            activeRouteKey
        } else {
            try { forcedRoute() } catch (_: Exception) { "auto" }.ifBlank { "auto" }
        }
        applyAudioRoute(key)
    }

    /**
     * liblinphone builds its audio track once per stream; on several ROMs (HyperOS included) a
     * later `setCommunicationDevice()` does not move the already running track. Pausing and
     * resuming the call rebuilds the stream against the new device — a fraction of a second of
     * silence instead of a whole call stuck on the loudspeaker.
     */
    fun restartCallAudio(): Boolean {
        val call = liveCall() ?: return false
        return try {
            val keep = activeRouteKey
            reapplyAudioRoute()
            if (call.state == Call.State.StreamsRunning) {
                call.pause()
                mainHandler.postDelayed({
                    try { call.resume() } catch (_: Exception) { }
                    /* resume() rebuilds the audio track: put the route the user is on back,
                       instead of letting the new stream start on the loudspeaker. */
                    mainHandler.postDelayed({
                        try { applyAudioRoute(keep.ifBlank { "auto" }) } catch (_: Throwable) { }
                    }, 260L)
                }, 800L)
                true
            } else false
        } catch (t: Throwable) { recordNonFatal("restartCallAudio", t); false }
    }

    /** Auto-move the audio to a headset that is plugged in during a call (Settings toggle). */
    fun autoSwitchToHeadset(): Boolean = try {
        appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            ?.getBoolean("setting:autoSwitchAudio", true) ?: true
    } catch (_: Exception) { true }

    /**
     * v1.5.101 — rebuild the whole SIP engine (core + accounts). This clears a wedged core or a
     * call object that never got released, which is the one failure mode where no account can
     * place a call until the app is force-stopped. Reachable from Settings → SIP network.
     */
    fun hardResetCore() {
        val ctx = appContext ?: return
        try { SipLogBuffer.append("WARN", "sip", "rebuilding the SIP engine on request") } catch (_: Throwable) { }
        try { core?.calls?.forEach { cc -> try { cc.terminate() } catch (_: Throwable) { } } } catch (_: Throwable) { }
        try { core?.stop() } catch (_: Throwable) { }
        mainHandler.postDelayed({
            try {
                core = null
                blfFriendList = null
                activeCall = null
                callActive = false
                callConnected = false
                isRegistered = false
                accountRegStates.clear()
                transportOverride.clear()
                transportTries.clear()
                transportLastSwitch.clear()
                resetAudioWatchdog()
                disarmDialWatchdog()
                ensureStarted(ctx)
                applyAccounts(ctx)
                CallBridge.activity?.let { act -> act.resumeTick = act.resumeTick + 1; act.accountsTick = act.accountsTick + 1 }
            } catch (t: Throwable) {
                recordNonFatal("hardResetCore", t)
            }
        }, 350L)
    }

    /**
     * v1.5.102 — automatic account setup, the way Zoiper does it: the user types
     * user / password / server and CallerX finds the transport that actually registers
     * (UDP → TCP → TLS), stores it on the account and never asks again. No setting, no
     * "try TCP" advice.
     */
    fun startAccountAutoTune(key: String) {
        val ctx = appContext ?: return
        if (key.isBlank()) return
        if (callActive) { mainHandler.postDelayed({ startAccountAutoTune(key) }, 4000L); return }
        tuneStates.clear(); tuneWinner = ""; tuneTarget = key; tuneRunning = true
        try { SipLogBuffer.append("INFO", "account", "auto-detecting the working transport for $key") } catch (_: Throwable) { }
        tuneTransport(key, listOf("udp", "tcp", "tls"), 0)
    }

    private fun tuneTransport(key: String, order: List<String>, index: Int) {
        val ctx = appContext ?: return
        if (callActive) { mainHandler.postDelayed({ tuneTransport(key, order, index) }, 4000L); return }
        if (index >= order.size) {
            tuneRunning = false
            transportOverride.remove(key)
            try { applyAccounts(ctx) } catch (_: Throwable) { }
            try { SipLogBuffer.append("WARN", "account", "no transport of UDP/TCP/TLS registered $key — check the username, password and server") } catch (_: Throwable) { }
            return
        }
        val transport = order[index]
        if (tuneTarget != key) return
        tuneStates[transport] = "testing"
        transportOverride[key] = transport
        try { applyAccounts(ctx) } catch (_: Exception) { }
        fun poll(elapsed: Long) {
            val state = accountRegStates[key]
            if (state == "ok") {
                tuneStates[transport] = "found"
                tuneWinner = transport
                tuneRunning = false
                persistAccountTransport(key, transport)
                try { SipLogBuffer.append("INFO", "account", "$key registered over ${transport.uppercase()} — the account is now set to it automatically") } catch (_: Throwable) { }
                return
            }
            if (elapsed >= 7_000L) {
                tuneStates[transport] = "notfound"
                tuneTransport(key, order, index + 1)
                return
            }
            mainHandler.postDelayed({ poll(elapsed + 700L) }, 700L)
        }
        mainHandler.postDelayed({ poll(0L) }, 1_200L)
    }

    /** Stores the transport that worked on the account itself (shown in Settings afterwards). */
    private fun persistAccountTransport(key: String, transport: String) {
        val ctx = appContext ?: return
        try {
            val list = loadSipAccounts(ctx).toMutableList()
            var changed = false
            for (i in list.indices) {
                if (accountKeyOf(list[i].user, list[i].domain) == key && !list[i].transport.equals(transport, ignoreCase = true)) {
                    list[i] = list[i].copy(transport = transport.uppercase())
                    changed = true
                }
            }
            if (changed) {
                saveSipAccounts(ctx, list)
                CallBridge.activity?.accountsTick?.let { CallBridge.activity?.accountsTick = it + 1 }
            }
        } catch (_: Exception) { }
    }

    /** Applies the STUN/ICE settings immediately and re-registers every account. */
    fun applyNetworkSettings() {
        val ctx = appContext ?: return
        val c = core ?: return
        try {
            (c.natPolicy ?: c.createNatPolicy())?.apply {
                stunServer = stunServer(ctx)
                isStunEnabled = true
                isIceEnabled = iceEnabled(ctx)
            }
        } catch (_: Exception) { }
        try { applyAccounts(ctx) } catch (_: Exception) { }
        refreshNow()
    }

    /** Manual "re-register now" (SIP network screen / Settings). */
    fun refreshNow() {
        if (callActive) { refreshPending = true; return }
        mainHandler.post {
            try {
                core?.setNetworkReachable(true)
                core?.refreshRegisters()
            } catch (_: Exception) { }
        }
    }

    fun applyAccounts(context: Context) {
        ensureStarted(context)
        val c = core ?: return
        if (callActive) {
            /* clearAccounts() would drop the call: remember it and apply the change when the call is over */
            applyPending = true
            return
        }
        try {
            c.clearAccounts()
            c.clearAllAuthInfo()
            accountRegStates.clear()
            val list = loadSipAccounts(context).filter { it.enabled }
            var default: Account? = null
            val useIce = iceEnabled(context)
            val stun = stunServer(context)
            val nat = try {
                (c.natPolicy ?: c.createNatPolicy())?.apply {
                    isStunEnabled = true
                    isIceEnabled = useIce
                    stunServer = stun
                }
            } catch (_: Exception) { null }
            for (a in list) {
                if (a.user.isBlank() || a.domain.isBlank()) continue
                val auth = Factory.instance().createAuthInfo(a.user, null, a.pass, null, null, a.domain)
                val params = c.createAccountParams()
                val identity = Factory.instance().createAddress("sip:${a.user}@${a.domain}") ?: continue
                val secPrefs = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
                val forceTls = secPrefs.getBoolean("setting:tls", false)
                /* Settings → SIP network can force TCP for every account: several Wi-Fi
                   networks silently drop SIP over UDP, which is why calls failed there. */
                val negotiated = transportOverride[accountKeyOf(a.user, a.domain)]
                val transport = when {
                    forceTls -> "tls"
                    a.transport.equals("tls", ignoreCase = true) -> "tls"
                    negotiated != null -> negotiated
                    forceTcpEnabled(context) -> "tcp"
                    /* v1.5.102 — "Auto" accounts start on UDP (what every Bangladeshi panel
                       speaks) and the automatic tuner (startAccountAutoTune) moves the account to
                       TCP/TLS by itself when UDP cannot register. No setting for the user. */
                    else -> a.transport.lowercase().ifBlank { "udp" }.let { if (it == "auto") "udp" else it }
                }
                val port = a.port.trim().ifBlank { if (transport == "tls") "5061" else "5060" }
                val serverStr = when {
                    a.proxy.isNotBlank() -> {
                        val px = a.proxy.trim()
                        if (px.startsWith("sip:")) px else "sip:$px" + if (px.contains(";transport=")) "" else ";transport=$transport"
                    }
                    else -> "sip:${a.domain}:$port;transport=$transport"
                }
                val server = Factory.instance().createAddress(serverStr) ?: continue
                params.setIdentityAddress(identity)
                params.setServerAddress(server)
                /* v1.5.102 — THE fix for "REGISTER works but the call never leaves the phone".
                   `setServerAddress()` only stores the proxy used for REGISTER; a liblinphone
                   INVITE is routed by AccountParams::routes and, when those are EMPTY, belle-sip
                   sends it straight to the domain written in the Request-URI (verified in
                   liblinphone 5.4 `make_routes_for_account()`). Linphone and Zoiper always send
                   the INVITE through the account's own proxy/server, so this is what CallerX does
                   now: the proxy address becomes the route for INVITE / ACK / BYE / OPTIONS.
                   Nothing about the dialled number changes — only where the packet is sent. */
                try {
                    params.setOutboundProxyEnabled(true)
                    /* The call must leave on the same transport that just registered. */
                    try {
                        when (transport) {
                            "tcp" -> params.setTransport(org.linphone.core.TransportType.Tcp)
                            "tls" -> params.setTransport(org.linphone.core.TransportType.Tls)
                            else -> params.setTransport(org.linphone.core.TransportType.Udp)
                        }
                    } catch (_: Throwable) { }
                } catch (t: Throwable) {
                    recordNonFatal("outbound proxy route", t)
                }
                /* Every ENABLED account must stay registered, otherwise it can never receive
                   an incoming call (multi-account: all lines online at the same time). */
                params.setRegisterEnabled(a.enabled)
                /* 120 s keeps mobile 4G+ CGNAT bindings warm so incoming INVITEs reach the phone. */
                try { params.setExpires(120) } catch (_: Exception) { }
                if (nat != null) try { params.natPolicy = nat } catch (_: Exception) { }
                /* Media encryption is negotiated per call (see startSipCall / answerCall). */
                val account = c.createAccount(params) ?: continue
                accountRegStates["${a.user.trim()}@${a.domain.trim().lowercase(java.util.Locale.US)}"] =
                    if (a.enabled) "progress" else "offline"
                account.addListener(object : AccountListenerStub() {
                    override fun onMessageWaitingIndicationChanged(account: Account, mwi: MessageWaitingIndication) {
                        try {
                            val cnt = if (mwi.hasMessageWaiting()) mwi.summaries.sumOf { it.nbNew }.coerceAtLeast(1) else 0
                            mainHandler.post {
                                voicemailCount = cnt
                                CallBridge.activity?.sipVoicemailCount = cnt
                            }
                        } catch (_: Throwable) { }
                    }
                })
                c.addAuthInfo(auth)
                c.addAccount(account)
                if (a.isDefault && default == null) default = account
            }
            c.defaultAccount = default ?: c.accountList.firstOrNull()
            isRegistered = false
            regFailCount = 0
            lastRegistrationMessage = if (c.accountList.isNotEmpty()) "Registering…" else "SIP Offline"
            CallBridge.activity?.registered = false
            CallBridge.activity?.registrationMessage = lastRegistrationMessage
            if (c.accountList.isNotEmpty()) startService(context)
            refreshBlf(context)
        } catch (e: Exception) {
            isRegistered = false
            lastRegistrationMessage = "SIP Offline"
            CallBridge.activity?.registered = false
            CallBridge.activity?.registrationMessage = "SIP Offline"
            CallBridge.activity?.errorMessage = "SIP setup failed: ${e.message ?: "check the account details"}"
        }
    }

    private fun prepareSounds(ctx: Context): File {
        val dir = File(ctx.filesDir, "sounds")
        try {
            if (!dir.exists()) dir.mkdirs()
            for (name in listOf("ring.wav", "ringback.wav")) {
                val out = File(dir, name)
                if (!out.exists() || out.length() < 1024) {
                    ctx.assets.open("sounds/$name").use { input -> out.outputStream().use { input.copyTo(it) } }
                }
            }
        } catch (_: Exception) { }
        return dir
    }

    /* Settings → SIP network: NAT traversal that works behind CGNAT and abroad.
       A STUN server is required for the public address in the SDP; ICE is what makes the
       media path work when the provider or the local router changes ports. */
    private fun stunServer(ctx: Context): String {
        val stored = try {
            ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("setting:stunServer", "")?.trim().orEmpty()
        } catch (_: Exception) { "" }
        return stored.ifBlank { "stun.l.google.com:19302" }
    }

    /* STUN is on by default (it fixes the public address in the SDP, which is the usual cause
       of "SIP works at home but not abroad / on hotel Wi-Fi"). ICE is opt-in: it makes call
       setup slower when a provider does not support it, so it is turned on from Settings →
       SIP network only when audio still fails. */
    private fun iceEnabled(ctx: Context): Boolean = try {
        ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:ice", false)
    } catch (_: Exception) { false }

    private fun forceTcpEnabled(ctx: Context): Boolean = try {
        ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:sipForceTcp", false)
    } catch (_: Exception) { false }

    private fun buildCoreConfig(soundsDir: File): String? {
        return try {
            val ctx = appContext ?: return null
            val cfg = File(ctx.filesDir, "linphonerc")
            val ring = File(soundsDir, "ring.wav").absolutePath
            val ringback = File(soundsDir, "ringback.wav").absolutePath
            val stun = stunServer(ctx)
            val protocols = if (iceEnabled(ctx)) "stun,ice" else "stun"
            val lines = listOf(
                "[net]",
                "download_bw=0",
                "upload_bw=0",
                /* 1300-byte packets do not fit through PPPoE/VPN Wi-Fi links; 1200 is safe. */
                "mtu=1200",
                "stun_server=$stun",
                "protocols=$protocols",
                "nat_policy_ref=default_nat_policy",
                "",
                "[default_nat_policy]",
                "protocols=$protocols",
                "stun_server=$stun",
                "stun_enabled=1",
                "ice_enabled=${if (iceEnabled(ctx)) 1 else 0}",
                "",
                "[sound]",
                /* The SDK normally moves AudioManager's communication device behind our back
                   (that is what kept a USB-C earphone on the earpiece while the SIP stream
                   "thought" it was on the headset). CallerX applies the route itself in
                   applyAudioRoute(), so the SDK is told not to interfere. */
                "android_disable_audio_route_changes=1",
                "ring=",              // CallerX plays the user's chosen ringtone (see startIncomingRingtone)
                "ringback=$ringback",
                "remote_ring=$ring",
                "echocancellation=1",
                "echocancellation_tail_len=250",
                "",
                "[rtp]",
                "audio_rtp_port=7078",
                "video_rtp_port=9078",
                "",
                "[video]",
                "enabled=1",
                "display=1",
                "capture=1",
                ""
            ).toMutableList()
            codecOrderInEngine = SipCodecConfig.order(ctx).joinToString(",")
            SipCodecConfig.order(ctx).forEachIndexed { idx, mime ->
                val rate = if (mime == "opus") "16000" else "8000"
                lines += listOf("[audio_codec_$idx]", "mime=$mime", "rate=$rate", "channels=1", "enabled=1", "")
            }
            lines += listOf(
                "[audio_codec_4]",
                "mime=telephone-event",
                "rate=8000",
                "channels=1",
                "enabled=1",
                "",
                "[sip]",
                "guess_hostname=0",
                "use_ipv6=0",
                "use_rport=1",
                "inc_timeout=90",
                "register_only_when_network_is_up=1",
                "ping_with_options=1",
                "keepalive_period=15000"
            )
            cfg.writeText(lines.joinToString("\n"))
            cfg.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    @Volatile private var codecOrderInEngine = ""

    fun applyCodecSettings() {
        val c = core ?: return
        val ctx = appContext ?: return
        try {
            val lowBw = SipCodecConfig.isLowBandwidth(ctx) || VoiceProfileConfig.current(ctx) == VoiceProfileConfig.LOW_DATA
            val wanted = SipCodecConfig.order(ctx)
            c.audioPayloadTypes.forEach { pt ->
                val mime = pt.mimeType
                val enable = if (lowBw && mime.equals("G722", true)) false else true
                pt.enable(enable)
                if (mime.equals("opus", true)) {
                    try { pt.normalBitrate = if (lowBw) 16 else 32 } catch (_: Exception) { }
                }
            }
            /* Settings → Codec priority: liblinphone only reads the order when the engine is created,
               so a changed order rebuilds the engine (never during a call) instead of waiting for a restart. */
            val orderKey = wanted.joinToString(",")
            if (codecOrderInEngine.isNotEmpty() && codecOrderInEngine != orderKey && !callActive) {
                codecOrderInEngine = orderKey
                mainHandler.postDelayed({ if (!callActive) hardResetCore() }, 400L)
            }
            c.isVideoCaptureEnabled = true
            c.isVideoDisplayEnabled = true
            applyVoiceProfile()
        } catch (_: Exception) { }
    }

    fun applyVoiceProfile() {
        val c = core ?: return
        val ctx = appContext ?: return
        try {
            val profile = VoiceProfileConfig.current(ctx)
            val echo = VoiceProfileConfig.echoCancelEnabled(ctx)
            c.isEchoCancellationEnabled = echo
            c.isAdaptiveRateControlEnabled = profile != VoiceProfileConfig.STANDARD
        } catch (_: Exception) { }
    }

    /* ---------- SIP SIMPLE instant messaging (RFC 3428) ---------- */
    fun sendSipMessage(peer: String, text: String): Boolean {
        val ctx = appContext ?: return false
        val c = core ?: run {
            CallBridge.activity?.errorMessage = lx("VoIP engine is not ready.", "VoIP ইঞ্জিন প্রস্তুত নয়।")
            return false
        }
        val clean = peer.trim()
        val body = text.trim()
        if (clean.isBlank() || body.isBlank()) return false
        return try {
            val remote = sipUriFor(c, clean) ?: run {
                CallBridge.activity?.errorMessage = lx("Invalid SIP address: $clean", "সঠিক SIP ঠিকানা দিন: $clean")
                return false
            }
            val account = c.defaultAccount
            val local = account?.params?.identityAddress
            val params = c.createConferenceParams(null).apply {
                isChatEnabled = true
                isGroupEnabled = false
                account?.let { this.account = it }
                securityLevel = Conference.SecurityLevel.None
                chatParams?.backend = ChatRoom.Backend.Basic
            }
            val participants = arrayOf(remote)
            val room = c.searchChatRoom(params, local, null, participants)
                ?: c.createChatRoom(params, participants)
                ?: return false
            val msg = room.createEmptyMessage()
            msg.addUtf8TextContent(body)
            val saved = SipMessageStore.add(ctx, remote.asStringUriOnly(), contactNameFor(clean), body, outgoing = true, status = "Sending")
            msg.addListener(object : ChatMessageListenerStub() {
                override fun onMsgStateChanged(message: ChatMessage, state: ChatMessage.State) {
                    try {
                        val label = when (state) {
                            ChatMessage.State.Delivered, ChatMessage.State.Displayed -> "Delivered"
                            ChatMessage.State.DeliveredToUser -> "Sent"
                            ChatMessage.State.NotDelivered -> "Failed"
                            else -> null
                        }
                        if (label != null) {
                            mainHandler.post { SipMessageStore.updateStatus(ctx, saved.id, label) }
                        }
                    } catch (_: Throwable) { }
                }
            })
            msg.send()
            true
        } catch (e: Exception) {
            CallBridge.activity?.errorMessage = e.message ?: "SIP message failed"
            false
        }
    }

    fun setVerboseLogging(enabled: Boolean) {
        verbosePinned = enabled
        try {
            Factory.instance().loggingService.setLogLevel(if (enabled) LogLevel.Message else LogLevel.Warning)
        } catch (_: Throwable) { }
    }

    /**
     * Captures a real SIP trace (REGISTER/INVITE and every answer) for the next 60 s. The log
     * screen pins verbose mode itself, so this never switches it off under the user.
     */
    private fun startDialTrace() {
        try { Factory.instance().loggingService.setLogLevel(LogLevel.Message) } catch (_: Throwable) { }
        try { traceOffRunnable?.let { mainHandler.removeCallbacks(it) } } catch (_: Exception) { }
        val off = Runnable {
            if (!verbosePinned) {
                try { Factory.instance().loggingService.setLogLevel(LogLevel.Warning) } catch (_: Throwable) { }
            }
        }
        traceOffRunnable = off
        mainHandler.postDelayed(off, 60_000L)
    }

    /** The transport the account is configured to use right now. */
    private fun configuredTransport(): String {
        return try {
            val ctx = appContext ?: return "udp"
            if (tlsForced(ctx)) return "tls"
            if (forceTcpEnabled(ctx)) return "tcp"
            val key = activeAccountKey
            val acc = loadSipAccounts(ctx).firstOrNull { accountKeyOf(it.user, it.domain) == key }
            val base = acc?.transport.orEmpty().lowercase().ifBlank { "udp" }
            transportOverride[key].orEmpty().ifBlank { base }
        } catch (_: Exception) {
            "udp"
        }
    }

    /**
     * Rescue order for a call that gets no answer: the two transports the account is NOT using
     * (that is what the user has not tried yet), then the first of them with a G.711-only offer.
     */
    private fun buildRescueStages(): List<String> {
        val current = configuredTransport()
        val others = listOf("udp", "tcp", "tls").filter { it != current }
        return listOf(others[0], others[1], others[0] + "+g711")
    }

    /* ---------- BLF (Busy Lamp Field / SIP Presence) ---------- */
    private var blfFriendList: FriendList? = null
    fun refreshBlf(context: Context? = appContext) {
        val ctx = context ?: return
        val c = core ?: return
        try {
            val exts = BlfStore.all(ctx)
            if (exts.isEmpty() && blfFriendList == null) return
            val list = blfFriendList ?: c.createFriendList()?.also { fl ->
                fl.displayName = "CallerX-BLF"
                fl.addListener(object : FriendListListenerStub() {
                    override fun onPresenceReceived(friendList: FriendList, friends: Array<out Friend?>) {
                        try {
                            mainHandler.post {
                                for (f in friends) {
                                    if (f == null) continue
                                    val ext = f.address?.username ?: continue
                                    BlfStore.statuses[ext] = when (f.consolidatedPresence) {
                                        ConsolidatedPresence.Online -> BlfStatus.FREE
                                        ConsolidatedPresence.Busy -> BlfStatus.BUSY
                                        ConsolidatedPresence.DoNotDisturb -> BlfStatus.DND
                                        ConsolidatedPresence.Offline -> BlfStatus.OFFLINE
                                        else -> BlfStatus.UNKNOWN
                                    }
                                }
                            }
                        } catch (_: Throwable) { }
                    }
                })
                c.addFriendList(fl)
                blfFriendList = fl
            } ?: return
            list.friends.forEach { old -> try { list.removeFriend(old) } catch (_: Exception) { } }
            val defDomain = c.defaultAccount?.params?.identityAddress?.domain.orEmpty()
            exts.forEach { item ->
                val dom = item.domain.ifBlank { defDomain }
                val addrStr = if (item.ext.contains("@")) "sip:${item.ext.removePrefix("sip:")}" else if (dom.isNotBlank()) "sip:${item.ext}@$dom" else ""
                if (addrStr.isNotBlank()) {
                    val f = c.createFriendWithAddress(addrStr)
                    if (f != null) {
                        f.name = item.label
                        f.isSubscribesEnabled = true
                        list.addFriend(f)
                        BlfStore.statuses[item.ext] = BlfStatus.UNKNOWN
                    }
                }
            }
            list.updateSubscriptions()
        } catch (_: Exception) { }
    }

    /** Which SIP account a call belongs to: explicit call params account, call log local address, Request-URI, then default. */
    private fun resolveCallAccountKey(call: Call, c: Core?): String {
        fun keyOf(addr: org.linphone.core.Address?): String {
            val u = addr?.username?.trim().orEmpty()
            val d = addr?.domain?.trim().orEmpty()
            return if (u.isNotBlank() && d.isNotBlank()) "$u@$d" else ""
        }
        fun matchConfiguredAccount(addr: org.linphone.core.Address?): String {
            val u = addr?.username?.trim().orEmpty()
            val d = addr?.domain?.trim().orEmpty()
            if (u.isBlank()) return ""
            val accounts = c?.accountList.orEmpty()
            val exact = accounts.firstOrNull {
                val id = it.params?.identityAddress
                id?.username.equals(u, ignoreCase = true) && (d.isBlank() || id?.domain.equals(d, ignoreCase = true))
            }
            val byUser = exact ?: accounts.firstOrNull {
                it.params?.identityAddress?.username.equals(u, ignoreCase = true)
            }
            return keyOf(byUser?.params?.identityAddress).ifBlank { keyOf(addr) }
        }
        try {
            val fromParams = keyOf(try { call.params?.account?.params?.identityAddress } catch (_: Throwable) { null })
            if (fromParams.isNotBlank()) return fromParams
            val fromLog = matchConfiguredAccount(call.callLog?.localAddress)
            if (fromLog.isNotBlank()) return fromLog
            val fromTo = matchConfiguredAccount(call.toAddress)
            if (fromTo.isNotBlank()) return fromTo
            val def = keyOf(c?.defaultAccount?.params?.identityAddress)
            if (def.isNotBlank()) return def
        } catch (_: Exception) { }
        return activeAccountKey
    }

    private fun startIncomingVibration() {
        if (incomingVibrationOn) return
        val ctx = appContext ?: return
        try {
            val vibrator = ctx.getSystemService(Vibrator::class.java) ?: return
            if (!vibrator.hasVibrator()) return
            /* Settings → Audio: stop vibrating while an existing call is up. */
            if (ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:silentDuringCall", false) && callActive) return
            val style = ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getInt("setting:vibration", 1)
            val pattern = when (style) {
                0 -> longArrayOf(0, 400)            // short buzz
                2 -> longArrayOf(0, 1400)           // long buzz
                else -> longArrayOf(0, 800, 600)    // double buzz (default)
            }
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0), attrs)
            } else {
                @Suppress("DEPRECATION") vibrator.vibrate(pattern, 0)
            }
            incomingVibrationOn = true
        } catch (_: Exception) { }
    }

    private fun stopIncomingVibration() {
        /* v1.5.107 — a voice announcement must not keep talking over an answered call. */
        try { VoiceAnnounce.stop() } catch (_: Throwable) { }
        FlipToSilenceDetector.stop()
        stopIncomingRingtone()
        if (!incomingVibrationOn) return
        try { appContext?.getSystemService(Vibrator::class.java)?.cancel() } catch (_: Exception) { }
        incomingVibrationOn = false
    }

    /* ---------- Incoming ringtone (Settings → Ringtone, or the system default) ---------- */
    private var incomingRingtone: Ringtone? = null
    private fun startIncomingRingtone() {
        val ctx = appContext ?: return
        stopIncomingRingtone()
        try {
            /* v1.5.91: the ringtone itself (and its volume) comes from one place so a SIP call
               rings exactly like a SIM call - see CallerXRingtone. */
            val prefsNow = CallerXRingtone.prefs(ctx)
            val silentDuringCall = prefsNow.getBoolean("setting:silentDuringCall", false) && callActive
            if (silentDuringCall) return
            val uri = CallerXRingtone.uri(ctx, incomingCallerNumber, incomingAccountKey)
            incomingRingtone = CallerXRingtone.start(ctx, uri)
        } catch (_: Exception) { }
    }

    private fun stopIncomingRingtone() {
        try { CallerXRingtone.stop(incomingRingtone) } catch (_: Exception) { }
        incomingRingtone = null
    }

    /* ---------- SIP calls ---------- */

    /* ---- outgoing dial plan -------------------------------------------------------------
       Registration and incoming calls can work while outgoing INVITEs are rejected, because a
       panel/trunk only routes the number in the format it expects (880…, 0…, 00…, no +).
       These helpers build that list, remember the format that actually rang, and let the call
       state handler retry automatically instead of leaving the user with "call failed". */
    private fun sipPrefs(): android.content.SharedPreferences? =
        try { appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE) } catch (_: Exception) { null }

    private fun dialFormatKey(accountKey: String) = "sip:dialfmt:" + accountKey.trim().lowercase(java.util.Locale.US)

    private fun rememberedDialFormat(accountKey: String): String = try {
        if (accountKey.isBlank()) "" else sipPrefs()?.getString(dialFormatKey(accountKey), "").orEmpty()
    } catch (_: Exception) { "" }

    /** Formats the provider may route, most likely first. A full SIP address is left alone. */
    /** Key of the per-account "provider dial plan" template (see [outgoingFormatTemplate]). */
    fun outgoingFormatKey(accountKey: String) = "sip:outfmt:" + accountKey.trim().lowercase(java.util.Locale.US)

    /**
     * The number template the user picked for this account (SIP account form → "Provider dial
     * plan"). `{nn}` = the number without its leading 0, `{n}` = exactly as typed. Empty string
     * means "automatic", i.e. try the formats below in order.
     */
    fun outgoingFormatTemplate(accountKey: String): String = try {
        if (accountKey.isBlank()) "" else sipPrefs()?.getString(outgoingFormatKey(accountKey), "").orEmpty()
    } catch (_: Exception) { "" }

    /**
     * v1.5.99 — dial EXACTLY what the user typed, the way Linphone / Zoiper / any other SIP
     * client does.
     *
     * Every previous version rewrote the number before dialling (v1.5.94 made +880… first), and
     * that rewrite is what produced "wrong number" from the provider on a number every other SIP
     * app could reach — and, on some panels, a call that landed on the account's own extension.
     * A SIP client only has to put the digits into the Request-URI:
     *
     *     sip:<what the user typed>@<the account's domain>
     *
     * and let the provider route it. The alternative formats are kept ONLY as an automatic retry
     * for a provider that explicitly answers "not found / invalid number" (404, 484, 485, 604),
     * never as the first attempt.
     */
    /** ০১২৩৪৫৬৭৮৯ / ٠١٢٣٤٥٦٧٨٩ → 0123456789 (a Bengali contact is a real dialler input). */
    private fun asciiDigits(input: String): String = buildString {
        for (ch in input) {
            when (ch) {
                in '\u09E6'..'\u09EF' -> append('0' + (ch - '\u09E6'))   /* Bengali */
                in '\u0660'..'\u0669' -> append('0' + (ch - '\u0660'))   /* Arabic-Indic */
                in '\u06F0'..'\u06F9' -> append('0' + (ch - '\u06F0'))   /* Persian */
                else -> append(ch)
            }
        }
    }

    fun dialFormats(number: String, accountKey: String): List<String> {
        val raw = asciiDigits(number.trim())
        if (raw.startsWith("sip:", ignoreCase = true) || raw.contains("@")) return listOf(raw)
        /* USSD-style service codes (*123#) and extension names with letters are sent exactly as typed. */
        if (raw.any { it == '*' || it == '#' || it.isLetter() }) return listOf(raw.filter { !it.isWhitespace() && it != '-' && it != '(' && it != ')' && it != '.' })
        /* Only spaces, dashes, brackets and dots are removed; everything else stays as typed.
           A leading '+' the user typed is kept exactly like Linphone keeps it. */
        val typed = buildString {
            for (ch in raw) {
                if (ch == '+' && isEmpty()) append('+')
                else if (ch.isDigit()) append(ch)
            }
        }
        if (typed.isBlank()) return listOf(raw)
        val digits = typed.filter { it.isDigit() }
        val out = mutableListOf<String>()
        fun push(v: String) { val x = v.trim(); if (x.isNotBlank() && !out.contains(x)) out.add(x) }

        /* 1 — exactly what was dialled. Nothing else is ever tried before this. */
        push(typed)

        /* 2 — fallbacks, used only when the provider rejected the number above. */
        val hasCountryCode = digits.startsWith("880") && digits.length >= 12
        val national = when {
            hasCountryCode -> digits.removePrefix("880")
            digits.startsWith("0") -> digits.substring(1)
            else -> digits
        }
        if (typed.startsWith("+")) {
            push(digits)                              /* 880171… : the same number without '+' */
            push("00" + digits)                       /* 00880171… */
        }
        if (hasCountryCode) {
            push("0" + national)                      /* 0171… : national trunk format */
            push(national)                            /* 171… : no trunk prefix */
        } else if (digits.length >= 10) {
            push("880" + national)                    /* 880171… : with the country code */
            push(national)                            /* 171… : without the trunk 0 */
        } else if (digits.startsWith("0")) {
            push(digits.substring(1))                 /* extension without the trunk 0 */
        }
        return out.take(5)
    }

    /**
     * v1.5.93 — "trunk compatible" audio profile: only G.711 (PCMU/PCMA) and DTMF stay enabled,
     * everything a cheap SBC may refuse (Opus, G.722, speex, …) is switched off for the retry.
     * [g711Only] = false restores the user's own codec settings.
     */
    private fun applyDialCodecProfile(g711Only: Boolean) {
        val c = core ?: return
        try {
            if (!g711Only) { applyCodecSettings(); return }
            c.audioPayloadTypes.forEach { pt ->
                val mime = pt.mimeType.lowercase(java.util.Locale.US)
                val keep = mime == "pcmu" || mime == "pcma" || mime == "telephone-event"
                try { pt.enable(keep) } catch (_: Throwable) { }
            }
            try { c.isVideoCaptureEnabled = false; c.isVideoDisplayEnabled = false } catch (_: Throwable) { }
            SipLogBuffer.append("INFO", "dial", "retrying with a G.711-only audio offer (trunk compatibility)")
        } catch (_: Throwable) { }
    }

    /** Forgets the remembered winning format (used when the dial plan is changed). */
    fun clearRememberedDialFormat(accountKey: String) {
        try {
            if (accountKey.isNotBlank()) {
                sipPrefs()?.edit()
                    ?.remove(dialFormatKey(accountKey))
                    ?.remove(outgoingFormatKey(accountKey))
                    ?.apply()
            }
        } catch (_: Exception) { }
    }

    /** Stores the format that actually reached the provider, so the next call uses it first. */
    private fun rememberDialFormat(uri: String) {
        try {
            if (uri.isBlank() || activeAccountKey.isBlank()) return
            if (uri.startsWith("sip:", ignoreCase = true) || uri.contains("@")) return
            sipPrefs()?.edit()?.putString(dialFormatKey(activeAccountKey), uri)?.apply()
        } catch (_: Exception) { }
    }

    /**
     * v1.5.98 — "the call rings my own extension" guard.
     * A provider that cannot route the Request-URI falls back to the account it was sent from,
     * so the phone ends up calling itself. When the remote party of an OUTGOING call turns out
     * to be our own SIP username while we dialled a different number, the attempt is useless:
     * it is dropped and the next number format is tried automatically.
     */
    private fun isBouncedToSelf(call: Call): Boolean {
        if (sipCallIncoming) return false
        val remote = try { call.remoteAddress?.username.orEmpty() } catch (_: Exception) { "" }
        val remoteDigits = remote.filter { it.isDigit() }
        if (remoteDigits.isBlank()) return false
        val ownDigits = activeAccountKey.substringBefore("@").filter { it.isDigit() }
        if (ownDigits.isBlank() || remoteDigits != ownDigits) return false
        val wanted = dialOriginalNumber.filter { it.isDigit() }
        if (wanted.isBlank()) return true
        /* Calling our own number on purpose (testing, second device) is allowed. */
        val wantedNational = wanted.removePrefix("880").removePrefix("0")
        return wantedNational != remoteDigits && wanted != remoteDigits
    }

    /**
     * v1.6.0 — REPORT ONLY. v1.5.98/99 terminated such a call and, when the provider did this for
     * every destination, the app suddenly could not place any call at all ("no account can call")
     * while other SIP apps still worked. A call is never dropped by this guard any more: it is
     * logged, shown once per call and left alone, so the user can still talk.
     */
    private fun handleSelfCallBounce(call: Call): Boolean {
        if (!isBouncedToSelf(call)) return false
        if (selfBounceNoticed) return true
        selfBounceNoticed = true
        try {
            SipLogBuffer.append("WARN", "dial", "the provider answered the call to ${dialOriginalNumber} with our own extension (${activeAccountKey.substringBefore("@")}) — the destination was not routed. The call is left running; see Settings → Live SIP logs → SIP")
        } catch (_: Throwable) { }
        appContext?.let { ctx ->
            mainHandler.post {
                try {
                    android.widget.Toast.makeText(ctx, lx("The provider connected this call to your own number, not to ${dialOriginalNumber}", "প্রোভাইডার কলটি ${dialOriginalNumber}-এ না পাঠিয়ে আপনার নিজের নম্বরে যুক্ত করেছে"), android.widget.Toast.LENGTH_LONG).show()
                } catch (_: Throwable) { }
            }
        }
        return true
    }

    /** Host part of a SIP address ("sip:user@host:port;transport=udp" -> "host"). */
    private fun sipHostOf(addr: org.linphone.core.Address?): String {
        val raw = try { addr?.asStringUriOnly().orEmpty() } catch (_: Throwable) { "" }
        if (raw.isBlank()) return ""
        var rest = raw.removePrefix("sip:").removePrefix("sips:")
        rest = rest.substringBefore(';').substringBefore('?')
        rest = rest.substringAfterLast('@')
        return if (rest.contains(':')) rest.substringBeforeLast(':') else rest
    }

    /** 488 / 606 / 415 mean "the media offer is not acceptable" on a trunk, not "wrong digits". */
    private fun looksLikeMediaRefusal(reason: String): Boolean {
        val r = reason.lowercase(java.util.Locale.US)
        return r.contains("not acceptable") || r.contains("unsupported media") ||
            r.contains("incompatible") || r.contains("sdp") || r.contains("codec") ||
            r.contains("488") || r.contains("606") || r.contains("415")
    }

    /** No SIP reply at all (timeout / 408 / silent drop) — a transport problem, not the digits. */
    private fun looksLikeNoResponse(reason: String): Boolean {
        val r = reason.lowercase(java.util.Locale.US)
        return r.contains("timeout") || r.contains("time out") || r.contains("timed out") ||
            r.contains("no response") || r.contains("408") || r.contains("connection closed") ||
            r.contains("connection reset") || r.contains("unreachable") || r.contains("transport error")
    }

    /* ---------- v1.5.96 · transport rescue for carriers that eat the INVITE ---------- */

    private fun nextTransportStage(): String? {
        if (dialTransportStage >= dialRescueStages.size) return null
        val stage = dialRescueStages[dialTransportStage]
        dialTransportStage += 1
        return stage
    }

    /** 18 s without a single SIP reply ⇒ stop waiting for the 90 s timeout and switch transport. */
    private fun armDialWatchdog() {
        disarmDialWatchdog()
        val runnable = object : Runnable {
            override fun run() {
                try {
                    if (!callActive || sipCallIncoming) return
                    val call = liveCall() ?: return
                    val st = try { call.state } catch (_: Exception) { return }
                    if (st != Call.State.OutgoingInit && st != Call.State.OutgoingProgress) return
                    /* v1.5.102 — a silent drop on the first number form is usually an SBC that
                       ignores a leading '+' (or wants the national form). Try the next form of
                       the SAME number before blaming the transport — that is what makes the
                       dialler behave like Zoiper, which simply sends what it is given and lets
                       the provider match it. */
                    if (dialIndex < dialCandidates.lastIndex) {
                        dialIndex += 1
                        val nextForm = dialCandidates.getOrNull(dialIndex) ?: return
                        try {
                            SipLogBuffer.append("WARN", "dial", "no SIP reply to the INVITE to ${dialUsedUri} for 18 s → trying the same number as “$nextForm”")
                        } catch (_: Throwable) { }
                        dialRetryFrom = call
                        sipCallLogged = true
                        val stale = activeSipLogTs
                        activeSipLogTs = 0L
                        appContext?.let { removeSipLogRow(it, stale) }
                        try { call.terminate() } catch (_: Throwable) { }
                        mainHandler.postDelayed({
                            try { startSipCall(dialOriginalNumber, dialName, dialAccountIndex, dialVideo, nextForm) } catch (_: Throwable) { }
                        }, 400L)
                        return
                    }
                    val stage = nextTransportStage() ?: return
                    try {
                        SipLogBuffer.append("WARN", "dial", "no SIP reply to the INVITE to ${dialUsedUri} for 18 s → trying $stage")
                    } catch (_: Throwable) { }
                    dialRetryFrom = call
                    sipCallLogged = true
                    val stale = activeSipLogTs
                    activeSipLogTs = 0L
                    appContext?.let { removeSipLogRow(it, stale) }
                    try { call.terminate() } catch (_: Throwable) { }
                    mainHandler.postDelayed({ applyTransportRescue(stage) }, 400L)
                } catch (t: Throwable) { recordNonFatal("dial watchdog", t) }
            }
        }
        dialWatchdog = runnable
        mainHandler.postDelayed(runnable, 18_000L)
    }

    private fun disarmDialWatchdog() {
        try { dialWatchdog?.let { mainHandler.removeCallbacks(it) } } catch (_: Exception) { }
        dialWatchdog = null
    }

    /**
     * Switches this account's transport (in memory), re-registers it and redials the very same
     * URI. `stage` is "tcp", "tls" or "tcp+g711".
     */
    private fun applyTransportRescue(stage: String) {
        val ctx = appContext ?: return
        val transport = stage.substringBefore('+')
        val shrinkCodecs = stage.contains("g711")
        val key = activeAccountKey.ifBlank {
            try {
                core?.defaultAccount?.params?.identityAddress
                    ?.let { "${it.username.orEmpty()}@${it.domain.orEmpty()}" }.orEmpty()
            } catch (_: Exception) { "" }
        }
        if (key.isNotBlank()) {
            transportOverride[key] = transport
            transportTries[key] = 0
            transportLastSwitch[key] = android.os.SystemClock.elapsedRealtime()
        }
        dialRescuedTransport = transport
        if (shrinkCodecs && !dialMediaCompat) {
            dialMediaCompat = true
            applyDialCodecProfile(true)
        }
        try {
            SipLogBuffer.append("WARN", "dial", "switching ${key.ifBlank { "the account" }} to ${transport.uppercase()}${if (shrinkCodecs) " with G.711-only audio" else ""} and redialling ${dialUsedUri}")
        } catch (_: Throwable) { }
        mainHandler.post {
            try {
                val msg = if (shrinkCodecs) {
                    lx("Still no reply — one last try over ${transport.uppercase()} with G.711 audio…",
                       "এখনও সাড়া নেই — ${transport.uppercase()} দিয়ে G.711 অডিওসহ শেষ চেষ্টা…")
                } else {
                    lx("This network is not letting the call through — retrying over ${transport.uppercase()}…",
                       "এই নেটওয়ার্ক কলটি যেতে দিচ্ছে না — ${transport.uppercase()} দিয়ে আবার চেষ্টা করা হচ্ছে…")
                }
                android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_LONG).show()
            } catch (_: Throwable) { }
        }
        mainHandler.postDelayed({ rebuildAccountsThenRedial(0) }, 400L)
    }

    /* Waits for the freshly rebuilt engine to register, then dials the same URI again. */
    private fun dialAfterEngineRebuild(attempt: Int) {
        val registered = try { isRegistered || accountRegStates.values.any { it == "ok" } } catch (_: Exception) { isRegistered }
        if (!registered && attempt < 10) {
            mainHandler.postDelayed({ dialAfterEngineRebuild(attempt + 1) }, 900L)
            return
        }
        val uri = dialUsedUri
        startSipCall(dialOriginalNumber, dialName, dialAccountIndex, dialVideo, uri, rescue = true)
    }

    /** Rebuilding the accounts restarts the core, so it waits until the dead call is gone. */
    private fun rebuildAccountsThenRedial(attempt: Int) {
        val ctx = appContext ?: return
        if (callActive && attempt < 15) {
            mainHandler.postDelayed({ rebuildAccountsThenRedial(attempt + 1) }, 400L)
            return
        }
        try { applyAccounts(ctx) } catch (_: Exception) { }
        dialAfterTransportSwitch(0)
    }

    /** Waits (up to ~7 s) for the account to register on the new transport, then redials. */
    private fun dialAfterTransportSwitch(attempt: Int) {
        val registered = try {
            isRegistered || accountRegStates.values.any { it == "ok" }
        } catch (_: Exception) { isRegistered }
        if (!registered && attempt < 8) {
            mainHandler.postDelayed({ dialAfterTransportSwitch(attempt + 1) }, 900L)
            return
        }
        /* startSipCall() refuses to dial an offline account; the rescue knows better. */
        startSipCall(dialOriginalNumber, dialName, dialAccountIndex, dialVideo, dialUsedUri, rescue = true)
    }

    /** Which transport worked for the operator we are on, remembered across calls. */
    private fun operatorKey(ctx: Context): String = try {
        val tm = ctx.getSystemService(android.telephony.TelephonyManager::class.java)
        val op = tm?.networkOperator.orEmpty().ifBlank { tm?.simOperator.orEmpty() }
        op.trim()
    } catch (_: Exception) { "" }

    /** True when the phone's active internet path is Wi-Fi (the operator memory is mobile-only). */
    private fun onWifiNow(ctx: Context): Boolean {
        return try {
            val cm = ctx.getSystemService(ConnectivityManager::class.java) ?: return false
            val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
            caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)
        } catch (_: Exception) {
            false
        }
    }

    private fun rememberedTransportForOperator(ctx: Context): String = try {
        val key = operatorKey(ctx)
        /* Only for the SIM's own data path: on Wi-Fi the operator is still the one the SIM is
           registered to, but its data network is not carrying the call. */
        if (key.isBlank() || onWifiNow(ctx)) "" else ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            .getString("setting:transportByOp:$key", "").orEmpty()
    } catch (_: Exception) { "" }

    private fun rememberTransportForOperator(transport: String) {
        if (transport.isBlank()) return
        val ctx = appContext ?: return
        val key = operatorKey(ctx)
        if (key.isBlank()) return
        try {
            ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
                .putString("setting:transportByOp:$key", transport).apply()
            SipLogBuffer.append("INFO", "dial", "the call went through over ${transport.uppercase()} — remembered for operator $key")
        } catch (_: Throwable) { }
    }

    /** "TCP · 47003" style label of the transport remembered for the current operator. */
    fun transportMemoryLabel(): String {
        return try {
            val ctx = appContext ?: return ""
            val key = operatorKey(ctx)
            val tr = rememberedTransportForOperator(ctx)
            if (tr.isBlank()) "" else "${tr.uppercase()} · ${key.ifBlank { "this network" }}"
        } catch (_: Exception) {
            ""
        }
    }

    fun forgetTransportMemory() {
        val ctx = appContext ?: return
        try {
            val key = operatorKey(ctx)
            ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
                .remove("setting:transportByOp:$key").apply()
            transportOverride.clear()
            SipLogBuffer.append("INFO", "dial", "forgot the remembered SIP transport for operator ${key.ifBlank { "?" }}")
        } catch (_: Throwable) { }
    }

    /**
     * v1.5.102 — the last few SIP lines of THIS call, so the user (and the screenshot) shows what
     * the provider actually answered: "INVITE sent, 403 Forbidden", "no reply at all", etc.
     * Read from the same buffer the Live SIP logs screen shows.
     */
    fun sipTraceHint(): String {
        return try {
            val rows = SipLogBuffer.entries.take(120).filter { e ->
                val m = e.message
                m.contains("INVITE", true) || m.contains("SIP/2.0", true) ||
                    m.contains("CSeq", true) || m.contains("calling [", true) ||
                    m.contains("Maximum amount of simultaneous calls", true) ||
                    m.contains("sound", true) && m.contains("locked", true)
            }.map { it.message.replace(Regex("\\s+"), " ").trim() }
            if (rows.isEmpty()) "the SIP stack wrote no INVITE line at all"
            else rows.take(3).joinToString(" | ").take(300)
        } catch (_: Throwable) { "unavailable" }
    }

    /** Readable message when every attempt was rejected: it names the reason and what to change. */
    private fun outgoingDialHelp(number: String, reason: String): String {
        val tried = dialCandidates.joinToString(", ").ifBlank { number }
        val media = looksLikeMediaRefusal(reason)
        if (looksLikeNoResponse(reason)) {
            return "No reply at all from the SIP provider for $number ($reason). SIP says: ${sipTraceHint()}. The account is online " +
                "(incoming calls work), so the network is eating the outgoing INVITE — some mobile-data " +
                "packs do exactly that while Wi-Fi and other SIMs work. CallerX already retried this " +
                "call over TCP, TLS and TCP with G.711 audio. What to do: (1) go back to Wi-Fi or " +
                "another SIM for this call, (2) or open Settings → SIP network and turn on “Start with " +
                "TCP” for this SIM, (3) if TCP does not help either, ask the provider whether the SIM's " +
                "data APN blocks VoIP. Details: Settings → Live SIP logs (domain dial)."
        }
        val sent = if (lastInviteTarget.isBlank()) "" else " Sent: $lastInviteTarget."
        return "The provider rejected the call to $number ($reason). SIP says: ${sipTraceHint()}.$sent CallerX dialled exactly the " +
            "number you typed and then tried: $tried — the same digits the other SIP apps send. " +
            (if (media) "It also retried once with G.711-only audio, so this is the media offer, not " +
                "the number: ask the provider which codec/CLI it expects. "
             else "If every one of those was refused, the provider wants a different number than the " +
                "one in your phone book — ask it (1) the exact digits it routes to this destination, " +
                "(2) whether the caller ID line must be enabled, and dial the number in that form. ") +
            "Full SIP trace: Settings → Live SIP logs → SIP."
    }

    fun startSipCall(number: String, name: String, accountIndex: Int = -1, video: Boolean = false, uriNumber: String = "", rescue: Boolean = false): Boolean {
        val a = CallBridge.activity
        callStartedAtMirror = 0L
        a?.activeCallSource = "SIP VOIP · HD AUDIO"
        val clean = asciiDigits(number.trim()).replace(" ", "").replace("-", "")
        if (clean.isEmpty()) { a?.errorMessage = "Enter a phone number or SIP address first."; return false }
        if (core == null) {
            (appContext ?: a?.applicationContext)?.let { ensureStarted(it) }
        }
        if (a != null && !a.registered && !isRegistered && !rescue) {
            a.errorMessage = "SIP account is not registered yet. Open Settings → SIP Account, add your account and wait until the status shows “SIP Online”, then call again."
            return false
        }
        val c = core ?: run { a?.errorMessage = "VoIP engine is not ready yet. Restart CallerX and try again."; return false }
        return try {
            /* Optional: force a specific SIP account when several are registered. */
            val chosen = if (accountIndex >= 0) try { c.accountList.getOrNull(accountIndex) } catch (_: Exception) { null } else null
            /* Remember which SIP line this call goes out on, so the call screen and the call
               log can show it even when several accounts are registered. */
            val accountForCall = (chosen ?: c.defaultAccount)?.params?.identityAddress
            activeAccountKey = accountForCall?.let { "${it.username.orEmpty()}@${it.domain.orEmpty()}" }.orEmpty()
            val labelCtx = a ?: appContext
            activeAccountLabel = (if (labelCtx != null) sipAccountLabel(labelCtx, activeAccountKey) else "")
                .ifBlank { accountForCall?.username.orEmpty() }
            a?.activeCallSource = if (activeAccountLabel.isNotBlank()) "SIP · $activeAccountLabel" else "SIP VOIP · HD AUDIO"
            activeSipNumber = clean
            preRecordPath = ""
            recordAutoStart = false
            val account = chosen ?: c.defaultAccount
            /* A fresh call builds the dial plan; a retry passes the next format in uriNumber. */
            if (uriNumber.isBlank()) {
                dialRetryFrom = null
                dialCompatTried = false
                dialTransportStage = 0
                dialRescuedTransport = ""
                selfBounceNoticed = false
                dialRescueStages = buildRescueStages()
                startDialTrace()
                if (dialMediaCompat) { applyDialCodecProfile(false); dialMediaCompat = false }
                dialOriginalNumber = clean
                dialName = name
                dialAccountIndex = accountIndex
                dialVideo = video
                /* v1.5.99 — the plan is "as typed" first (see dialFormats). The INVITE goes to
                   <digits>@<account domain> and liblinphone routes it through the account/proxy,
                   exactly like Linphone does; the old number@serverHost variants sent the request
                   to a host the panel treated differently and are gone. */
                val plan = dialFormats(clean, activeAccountKey)
                dialCandidates = plan.take(6)
                dialIndex = 0
            }
            val attemptRaw = uriNumber.ifBlank { dialCandidates.getOrNull(dialIndex) ?: clean }
            /* v1.5.99 — the number goes out exactly as it was typed (a '+' included), the same
               request every other SIP client makes; the retry ladder and the "bounced back to my
               own number" guard handle a provider that does not accept it. */
            val attempt = attemptRaw.trim()
            dialUsedUri = attempt
            val domain = account?.params?.identityAddress?.domain.orEmpty()
            val target = if (attempt.startsWith("sip:", ignoreCase = true) || attempt.contains("@")) attempt else "sip:$attempt@$domain"
            lastInviteTarget = target
            try {
                SipLogBuffer.append("INFO", "dial", "outgoing INVITE → $target (format ${dialIndex + 1}/${dialCandidates.size.coerceAtLeast(1)})")
            } catch (_: Throwable) { }
            val address = c.interpretUrl(target)
            if (address == null) { a?.errorMessage = "“$number” is not a valid SIP address. Dial the number your SIP provider expects (with or without +/00 prefix)."; return false }
            if (TelecomCallBridge.currentCall == null) TelecomCallBridge.state = ""
            callConnected = false
            callStartedAt = 0L
            connectedVibrationFired = false
            sipCallIncoming = false
            speakerPreferred = video
            speakerChosenByUser = video
            if (a != null) {
                a.activeCallName = name
                a.activeNumber = clean
                a.callConnected = false
                a.callStartedAt = 0L
                a.muted = false
                a.speaker = video
                a.recording = false
                a.videoActive = video
            }
            val encryptMedia = appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)?.getBoolean("setting:srtp", false) ?: false
            val lowBw = appContext?.let { SipCodecConfig.isLowBandwidth(it) } ?: false
            val params = try { c.createCallParams(null) } catch (_: Throwable) { null }
            if (params != null) {
                prepareCallAudioRoute(params)
                try {
                    if (video) {
                        c.isVideoCaptureEnabled = true
                        c.isVideoDisplayEnabled = true
                        params.isVideoEnabled = true
                        params.videoDirection = MediaDirection.SendRecv
                    } else {
                        params.isVideoEnabled = false
                    }
                } catch (_: Throwable) { }
                /* The INVITE must leave on this account even when no index was passed —
                   otherwise a second account (or a proxy-only account) can swallow the call. */
                try { account?.let { params.account = it } } catch (_: Throwable) { }
                if (encryptMedia) try { params.setMediaEncryption(MediaEncryption.SRTP) } catch (_: Throwable) { }
                prepareRecordingForNewCall(clean, name, params)
                if (lowBw) try { params.setLowBandwidthEnabled(true) } catch (_: Throwable) { }
            }
            /* v1.5.102 — the failure mode that made NO account able to place a call: a call
               object liblinphone still keeps (a failed attempt, a transport rescue, a cancelled
               dial). liblinphone then answers inviteAddress() with NULL — no INVITE on the wire,
               no error from the provider — while the phone keeps showing “Calling…”, and after a
               few of those every account is blocked until the app is force-stopped. Before every
               fresh dial the core is emptied and the dial is repeated once the release has
               actually been processed. */
            if (uriNumber.isBlank() && !hasAnySipCall()) {
                val held = try { c.calls.toList() } catch (_: Exception) { emptyList() }
                if (held.isNotEmpty()) {
                    try {
                        SipLogBuffer.append("WARN", "dial", "releasing ${held.size} leftover call object(s) before dialling")
                        held.forEach { cc -> try { cc.terminate() } catch (_: Throwable) { } }
                        try { c.terminateAllCalls() } catch (_: Throwable) { }
                    } catch (_: Throwable) { }
                    if (dialCleanRetries < 2) {
                        dialCleanRetries += 1
                        mainHandler.postDelayed({
                            try { startSipCall(number, name, accountIndex, video, "", rescue) } catch (_: Throwable) { }
                        }, 500L)
                        return true
                    }
                }
            }
            var call = if (params != null) {
                try { c.inviteAddressWithParams(address, params) } catch (_: Throwable) { null }
            } else null
            /* v1.5.101 — if the parameterised invite is refused, try the plain one (that is
               exactly what Linphone's basic dial does) before giving up. */
            if (call == null) {
                try { call = c.inviteAddress(address) } catch (_: Throwable) { call = null }
            }
            try {
                SipLogBuffer.append(
                    if (call != null) "INFO" else "ERROR", "dial",
                    if (call != null) "INVITE created → $target (transport ${configuredTransport().uppercase()})"
                    else "the SIP stack refused to create the INVITE for $target (registered=$isRegistered)"
                )
            } catch (_: Throwable) { }
            if (call == null) {
                /* v1.5.102 — do not leave the user with an instruction: rebuild the engine once,
                   re-register and redial the same number automatically. */
                if (!dialCoreRebuilt) {
                    dialCoreRebuilt = true
                    try {
                        SipLogBuffer.append("WARN", "dial", "the SIP stack refused the INVITE for $target → rebuilding the engine and redialling once")
                    } catch (_: Throwable) { }
                    mainHandler.post { try { android.widget.Toast.makeText(appContext ?: return@post, lx("The SIP engine got stuck — rebuilding it and dialling again…", "SIP ইঞ্জিন আটকে গেছে — নতুন করে চালু করে আবার কল করা হচ্ছে…"), android.widget.Toast.LENGTH_LONG).show() } catch (_: Throwable) { } }
                    mainHandler.postDelayed({
                        try {
                            hardResetCore()
                            mainHandler.postDelayed({ dialAfterEngineRebuild(0) }, 1800L)
                        } catch (_: Throwable) { }
                    }, 200L)
                    return true
                }
                val why = "The SIP stack refused to start the call to $target after rebuilding the engine. " +
                    "SIP trace: ${sipTraceHint()}. Full log: Settings → Live SIP logs → SIP."
                a?.errorMessage = why
                mainHandler.post { try { android.widget.Toast.makeText(appContext ?: return@post, why, android.widget.Toast.LENGTH_LONG).show() } catch (_: Throwable) { } }
                return false
            }
            activeCall = call
            dialCleanRetries = 0
            dialCoreRebuilt = false
            lastCallState = "Calling…"
            a?.callState = lastCallState
            /* v1.5.96: silent INVITE drop detection (a data SIM that lets the account
               register but eats the call). */
            disarmDialWatchdog()
            armDialWatchdog()
            true
        } catch (t: Throwable) {
            recordNonFatal("startSipCall", t)
            a?.errorMessage = "Call could not start: ${t.message ?: "network unavailable"}"
            false
        }
    }

    /* ---------- Several calls at once: add call, swap, merge into a conference ---------- */
    /** Cached list for the call screen: reading c.calls during composition was a native call
        on the UI thread once per second. */
    fun callSummaries(): List<CallSummary> = summaryMirror.value

    private fun readCallSummaries(): List<CallSummary> {
        val c = core ?: return emptyList()
        return try {
            c.calls.filter { call ->
                try { call.state != Call.State.Released } catch (_: Exception) { false }
            }.map { call ->
                val addr = call.remoteAddress
                CallSummary(
                    number = addr?.username ?: "",
                    state = when (call.state) {
                        Call.State.StreamsRunning -> "Active"
                        Call.State.Paused, Call.State.Pausing -> "On hold"
                        Call.State.OutgoingRinging, Call.State.OutgoingProgress, Call.State.OutgoingInit -> "Calling"
                        Call.State.IncomingReceived -> "Incoming"
                        Call.State.End, Call.State.Released -> "Ended"
                        else -> "Connecting"
                    },
                    active = call.state == Call.State.StreamsRunning
                )
            }
        } catch (_: Exception) { emptyList() }
    }

    /* Adds a second call: the running call is put on hold first, exactly like
       the system dialer does when you press "Add call". */
    fun startSecondCall(number: String, accountIndex: Int = -1): Boolean {
        val a = CallBridge.activity
        val c = core ?: return false
        val clean = asciiDigits(number.trim()).replace(" ", "").replace("-", "")
        if (clean.isEmpty()) { a?.errorMessage = "Enter a number for the second call."; return false }
        return try {
            /* The running call is parked while the second one dials; every failure path below
               resumes it, otherwise "Add call" would leave the first call stuck on hold. */
            val parked = c.calls.firstOrNull { it.state == Call.State.StreamsRunning }
            parked?.let { running -> try { running.pause() } catch (_: Exception) { } }
            fun fail(msg: String): Boolean {
                parked?.let { pk -> mainHandler.postDelayed({ try { pk.resume() } catch (_: Throwable) { } }, 700L) }
                a?.errorMessage = msg
                return false
            }
            /* `accountIndex` is the line the user picked in the Add-call panel. Without a choice
               (-1) the second leg goes out on the SAME account as the call that is already up:
               with several SIP accounts registered, using `defaultAccount` here meant the second
               call could leave on a different number than the first one. */
            val chosenSecond: Account? = if (accountIndex >= 0) {
                try { c.accountList.getOrNull(accountIndex) } catch (_: Exception) { null }
            } else null
            val accountForSecond = chosenSecond ?: try {
                c.accountList.firstOrNull { acc ->
                    val id = acc.params?.identityAddress
                    activeAccountKey.isNotBlank() &&
                        "${id?.username.orEmpty()}@${id?.domain.orEmpty()}".equals(activeAccountKey, ignoreCase = true)
                }
            } catch (_: Exception) { null } ?: c.defaultAccount
            val domain = accountForSecond?.params?.identityAddress?.domain.orEmpty()
            val target = if (clean.startsWith("sip:") || clean.contains("@")) clean else "sip:$clean@$domain"
            val address = c.interpretUrl(target) ?: return fail("“$number” is not a valid SIP address.")
            val call = try {
                val params = c.createCallParams(null)
                if (params != null && accountForSecond != null) {
                    try { params.account = accountForSecond } catch (_: Throwable) { }
                    c.inviteAddressWithParams(address, params)
                } else c.inviteAddress(address)
            } catch (_: Throwable) { c.inviteAddress(address) }
                ?: return fail("The second call could not be started.")
            activeCall = call
            lastCallState = "Calling…"
            a?.callState = lastCallState
            refreshCallMirror()
            true
        } catch (e: Exception) {
            try { c.calls.firstOrNull { it.state == Call.State.Paused }?.resume() } catch (_: Exception) { }
            a?.errorMessage = "Second call failed: ${e.message}"
            false
        }
    }

    /** liblinphone refuses resume() while the other call is still "Pausing", so wait for Paused. */
    private fun resumeAfterPause(paused: Call, toResume: Call, tries: Int) {
        mainHandler.postDelayed({
            try {
                if (paused.state == Call.State.Paused || tries >= 12) toResume.resume()
                else resumeAfterPause(paused, toResume, tries + 1)
            } catch (_: Throwable) { }
            refreshCallMirror()
        }, 250L)
    }

    fun swapCalls(): Boolean {
        val c = core ?: return false
        return try {
            val running = c.calls.firstOrNull { it.state == Call.State.StreamsRunning }
            val held = c.calls.firstOrNull { it.state == Call.State.Paused || it.state == Call.State.Pausing }
            if (running == null || held == null) return false
            try { running.pause() } catch (_: Exception) { }
            resumeAfterPause(running, held, 0)
            mainHandler.postDelayed({ refreshCallMirror() }, 300)
            true
        } catch (e: Exception) {
            CallBridge.activity?.errorMessage = "Swap failed: ${e.message}"
            false
        }
    }

    /* Merge every established call into a local conference (both parties hear
       each other) — this is the SIP equivalent of "Merge calls". */
    fun mergeCalls(): Boolean {
        val c = core ?: return false
        return try {
            val calls = c.calls.filter { it.state == Call.State.StreamsRunning || it.state == Call.State.Paused }
            if (calls.size < 2) return false
            c.calls.filter { it.state == Call.State.Paused }.forEach { try { it.resume() } catch (_: Exception) { } }
            c.addAllToConference()
            try { c.enterConference() } catch (_: Exception) { }
            lastCallState = "Conference"
            CallBridge.activity?.callState = "Conference"
            showCallNotification()
            mainHandler.postDelayed({ refreshCallMirror() }, 300)
            true
        } catch (e: Exception) {
            CallBridge.activity?.errorMessage = "Merge failed: ${e.message}"
            false
        }
    }

    fun answerCall() {
        stopIncomingVibration()
        try {
            val c = core ?: return
            val call = c.currentCall ?: return
            val encryptMedia = appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)?.getBoolean("setting:srtp", false) ?: false
            /* A record file is attached before answering; it does not start a recording, but it
               makes the REC button (and auto-record) work instantly on this call. */
            val answerNumber = activeSipNumber.ifBlank { call.remoteAddress?.username.orEmpty() }
            var answered = false
            val params = try { c.createCallParams(call) } catch (_: Exception) { null }
            if (params != null) {
                if (encryptMedia) try { params.setMediaEncryption(MediaEncryption.SRTP) } catch (_: Exception) { }
                prepareCallAudioRoute(params)
                prepareRecordingForNewCall(answerNumber, CallBridge.activity?.activeCallName.orEmpty(), params)
                try { answered = call.acceptWithParams(params) == 0 } catch (_: Exception) { answered = false }
            }
            if (!answered) call.accept()
        } catch (e: Exception) { CallBridge.activity?.errorMessage = "Could not answer call: ${e.message}" }
    }
    private fun terminateLiveCallsPass() {
        val c = core ?: return
        try {
            val calls = c.calls.toList()
            for (call in calls) {
                try {
                    val st = call.state
                    if (st == Call.State.IncomingReceived) {
                        call.decline(Reason.Declined)
                    } else if (st != Call.State.End && st != Call.State.Error && st != Call.State.Released) {
                        call.terminate()
                    }
                } catch (_: Exception) { }
            }
            activeCall?.let { act ->
                try {
                    val st = act.state
                    if (st == Call.State.IncomingReceived) act.decline(Reason.Declined)
                    else if (st != Call.State.End && st != Call.State.Error && st != Call.State.Released) act.terminate()
                } catch (_: Exception) { }
            }
            try { c.terminateAllCalls() } catch (_: Exception) { }
        } catch (_: Exception) {
            try { c.terminateAllCalls() } catch (_: Exception) { }
        }
    }

    fun endCall() {
        stopIncomingVibration()
        acquireCallLocks()
        terminateLiveCallsPass()
        /* Re-sweep briefly in case an OutgoingInit/OutgoingProgress transaction receives
           100 Trying / 180 Ringing / 200 OK right after End was pressed, so CANCEL/BYE
           always reaches the remote peer. */
        mainHandler.postDelayed({ if (hasAnySipCall()) terminateLiveCallsPass() }, 350L)
        mainHandler.postDelayed({ if (hasAnySipCall()) terminateLiveCallsPass() }, 950L)
        scheduleReleaseCallLocks()
    }
    fun toggleMute(muted: Boolean) {
        muteWanted = muted
        CallBridge.activity?.muted = muted
        if (TelecomCallBridge.currentCall != null) { TelecomCallBridge.service?.setMuted(muted); showCallNotification(); return }
        applyMuteToCalls()
        showCallNotification()
    }

    /* liblinphone can only mute the microphone of an audio stream that already exists. On a
       call that is still connecting (or right after a reINVITE/route change rebuilt the
       stream) `call.microphoneMuted` was silently dropped, which is why pressing Mute did
       nothing. The wish is remembered here and re-applied every time the streams come up. */
    private fun applyMuteToCalls() {
        val c = core ?: return
        try {
            /* Every call, in every state: a stream that is still being built keeps the flag and
               applies it the moment the microphone opens. The old code skipped calls that were
               not yet StreamsRunning, so muting during "Connecting…" did nothing. */
            c.calls.forEach { call ->
                try {
                    call.microphoneMuted = muteWanted
                    try { call.conference?.let { conf -> conf.microphoneMuted = muteWanted } } catch (_: Exception) { }
                } catch (_: Throwable) { }
            }
            try { c.isMicEnabled = !muteWanted } catch (_: Throwable) { }
        } catch (t: Throwable) { recordNonFatal("applyMuteToCalls", t) }
        /* Hard stop for ROMs where the SDK flag is not enough: a muted microphone at the HAL.
           Restored the moment the call is unmuted or ends. */
        try {
            val am = appContext?.getSystemService(AudioManager::class.java)
            if (am != null) am.isMicrophoneMute = muteWanted
        } catch (_: Throwable) { }
        /* Verify after the stream has had time to react; retry once if the SDK refused. */
        if (muteWanted) {
            mainHandler.postDelayed({
                try {
                    val call = liveCall() ?: return@postDelayed
                    if (!call.microphoneMuted) {
                        call.microphoneMuted = true
                        muteRetries++
                        try {
                            appContext?.getSystemService(AudioManager::class.java)?.isMicrophoneMute = true
                        } catch (_: Throwable) { }
                    }
                } catch (_: Throwable) { }
            }, 700L)
        }
    }

    /* How many times the SDK had to be reminded about a mute request (shown in diagnostics). */
    private var muteRetries = 0

    /** Leaves the microphone in a clean state when a call ends. */
    private fun releaseMicMute() {
        try { appContext?.getSystemService(AudioManager::class.java)?.isMicrophoneMute = false } catch (_: Throwable) { }
        try { core?.isMicEnabled = true } catch (_: Throwable) { }
    }
    fun toggleHold(held: Boolean) {
        try {
            if (TelecomCallBridge.currentCall != null) {
                /* With two cellular calls, hold/resume the one that is not ringing. */
                val target = if (held) TelecomCallBridge.activeCall() else TelecomCallBridge.heldCall()
                val call = target ?: TelecomCallBridge.currentCall
                if (held) call?.hold() else call?.unhold()
            } else liveCall()?.let { if (held) it.pause() else it.resume() }
        } catch (e: Exception) { CallBridge.activity?.errorMessage = "Could not ${if (held) "hold" else "resume"} call: ${e.message}" }
    }
    fun setSpeakerOn(enabled: Boolean) {
        speakerChosenByUser = true
        if (enabled && headsetOnly()) {
            val ctx = appContext
            if (ctx != null) mainHandler.post { try { android.widget.Toast.makeText(ctx, "Headset-only mode is on — turn it off in Settings to use the speaker", android.widget.Toast.LENGTH_SHORT).show() } catch (_: Exception) { } }
            CallBridge.activity?.speaker = false
            routeAudio(false)
            return
        }
        CallBridge.activity?.speaker = enabled
        if (TelecomCallBridge.currentCall != null) { TelecomCallBridge.service?.setSpeakerRoute(enabled); showCallNotification(); return }
        routeAudio(enabled)
        showCallNotification()
    }
    /* ---------- In-call sampling: the only place that reads live liblinphone data ----------
       currentQuality / audioStats / calls used to be read straight from Compose and from the
       UI thread on every recomposition (once a second) while media was flowing. liblinphone
       is not safe to poke that way during teardown, and a native fault cannot be caught by
       try/catch — it kills the process. One ticker samples everything now; the UI only reads
       the cached mirror. */
    private var qualityMirror = -1f
    private val summaryMirror = mutableStateOf<List<CallSummary>>(emptyList())
    private var samplerRunning = false
    private var lastQualitySnapshot: List<Double>? = null
    private var lastSrtpName = ""
    /* Live RTCP mirrors for the in-call quality meter (never read from Compose directly). */
    private var lastJitterMsMirror = -1
    private var lastLossPctMirror = -1f

    /* ---------- Call-audio self-repair (v1.5.95) ----------
       A SIP call over mobile data can lose ONE direction: the phone still sends while nothing
       arrives (NAT binding lost after a Wi-Fi/mobile handover, an audio track wedged by the
       ROM, the provider answering from an address we can no longer reach). liblinphone reports
       the live RTP bandwidth per direction, so a dead direction is visible within seconds.
       The watchdog then does what a technician would: re-apply the route, rebuild the audio
       stream (pause/resume) and finally ask for a fresh media session (reINVITE). */
    private var audioDeadUpload = 0
    private var audioDeadDownload = 0
    private var audioRepairStage = 0
    private var audioRepairAt = 0L
    private var lastMediaRefreshAt = 0L

    fun autoAudioRepairEnabled(): Boolean = try {
        appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            ?.getBoolean("setting:autoAudioRepair", true) ?: true
    } catch (_: Exception) { true }

    private fun resetAudioWatchdog() {
        audioDeadUpload = 0
        audioDeadDownload = 0
        audioRepairStage = 0
        audioRepairAt = 0L
    }

    private fun noteAudioRepair(message: String, toast: Boolean) {
        try { SipLogBuffer.append("WARN", "audio", message) } catch (_: Throwable) { }
        if (!toast) return
        val ctx = appContext ?: return
        mainHandler.post {
            try {
                android.widget.Toast.makeText(ctx, lx("Restoring call audio…", "কল অডিও ঠিক করা হচ্ছে…"), android.widget.Toast.LENGTH_SHORT).show()
            } catch (_: Throwable) { }
        }
    }

    private fun checkCallAudioHealth(call: Call) {
        if (!autoAudioRepairEnabled()) return
        val started = callStartedAt.takeIf { it > 0L } ?: return
        /* Give the stream a few seconds before judging it. */
        if (System.currentTimeMillis() - started < 8000L) return
        val stats = try { call.audioStats } catch (_: Exception) { null } ?: return
        val up = try { stats.uploadBandwidth } catch (_: Exception) { -1f }
        val down = try { stats.downloadBandwidth } catch (_: Exception) { -1f }
        if (up < 0f && down < 0f) return
        audioDeadUpload = if (up <= 0.01f) audioDeadUpload + 1 else 0
        audioDeadDownload = if (down <= 0.01f) audioDeadDownload + 1 else 0
        if (audioDeadUpload == 0 && audioDeadDownload == 0) { audioRepairStage = 0; return }
        /* "One-way" means one direction flows while the other is dead. Both silent is just
           silence (nobody talking), so it is only treated as a fault after a long time. */
        val micMuted = try { core?.isMicEnabled == false } catch (_: Exception) { false } || muteWanted
        val upDead = audioDeadUpload >= 5 && down > 0.01f && !micMuted
        val downDead = audioDeadDownload >= 5 && up > 0.01f
        val bothDead = audioDeadUpload >= 8 && audioDeadDownload >= 8 && !micMuted
        if (!upDead && !downDead && !bothDead) return
        val now = System.currentTimeMillis()
        if (now - audioRepairAt < 20_000L) return
        audioRepairAt = now
        val direction = when {
            bothDead -> "both directions are silent"
            upDead -> "they cannot hear you"
            else -> "you cannot hear them"
        }
        when (audioRepairStage) {
            0 -> {
                audioRepairStage = 1
                resetCounters()
                try { reapplyAudioRoute() } catch (_: Throwable) { }
                try { if (!muteWanted) core?.isMicEnabled = true } catch (_: Throwable) { }
                noteAudioRepair("audio stalled ($direction, up=$up down=$down) → re-applied the audio route and microphone", toast = true)
            }
            1 -> {
                audioRepairStage = 2
                resetCounters()
                restartCallAudio()
                noteAudioRepair("audio still stalled ($direction) → rebuilt the call audio stream", toast = false)
            }
            else -> {
                audioRepairStage = 3
                resetCounters()
                val ok = updateCallParams(call) { true }
                if (!ok) restartCallAudio()
                noteAudioRepair("audio still stalled ($direction) → re-negotiated the media session (reINVITE)", toast = false)
            }
        }
    }

    /** Resets only the dead counters, so the next stage waits another ~6 s. */
    private fun resetCounters() {
        audioDeadUpload = 0
        audioDeadDownload = 0
    }

    /**
     * Wi-Fi ↔ mobile-data handover in the middle of a call: the media has to be re-bound to the
     * new local address, otherwise one direction stays dead until the call is redialled.
     */
    private fun refreshCallMedia(reason: String) {
        if (!callActive) return
        val now = System.currentTimeMillis()
        if (now - lastMediaRefreshAt < 15_000L) return
        lastMediaRefreshAt = now
        resetAudioWatchdog()
        mainHandler.postDelayed({
            try { reapplyAudioRoute() } catch (_: Throwable) { }
            val call = liveCall() ?: return@postDelayed
            try {
                if (updateCallParams(call) { true }) {
                    SipLogBuffer.append("INFO", "audio", "media re-negotiated after $reason")
                }
            } catch (_: Throwable) { }
        }, 1200L)
    }

    private val inCallSampler = object : Runnable {
        override fun run() {
            if (!callActive) {
                samplerRunning = false; qualityMirror = -1f; lastQualitySnapshot = null
                return
            }
            try {
                val call = liveCall()
                if (call != null) {
                    qualityMirror = try { call.currentQuality } catch (_: Exception) { -1f }
                    if (qualityMirror > callQualityBest) callQualityBest = qualityMirror
                    if (call.state == Call.State.StreamsRunning) {
                        sampleStats(call)
                        /* v1.5.95: a direction that stops flowing is repaired while the call
                           is still up, instead of the user having to redial. */
                        try { checkCallAudioHealth(call) } catch (_: Exception) { }
                        /* v1.5.108 — the device the call is really on (speaker / earbud /
                           earpiece) is re-checked here; see enforceCallRoute(). */
                        try { enforceCallRoute() } catch (_: Throwable) { }
                    }
                } else {
                    qualityMirror = -1f
                }
                summaryMirror.value = readCallSummaries()
            } catch (t: Throwable) {
                recordNonFatal("in-call sampler", t)
            }
            mainHandler.postDelayed(this, 2000L)
        }
    }

    private fun startInCallSampler() {
        if (samplerRunning) return
        samplerRunning = true
        qualityMirror = -1f
        mainHandler.postDelayed(inCallSampler, 1200L)
    }

    private fun stopInCallSampler() {
        samplerRunning = false
        try { mainHandler.removeCallbacks(inCallSampler) } catch (_: Exception) { }
        qualityMirror = -1f
        lastQualitySnapshot = null
        lastSrtpName = ""
        lastJitterMsMirror = -1
        lastLossPctMirror = -1f
        summaryMirror.value = emptyList()
    }

    private fun refreshCallMirror() {
        try { summaryMirror.value = readCallSummaries() } catch (_: Exception) { }
    }

    /** Keeps the RTCP numbers of the live call so the report can be written after teardown. */
    private fun sampleStats(call: Call) {
        try {
            val s = call.audioStats ?: return
            lastQualitySnapshot = listOf(
                s.getJitterBufferSizeMs().toDouble(),
                s.getRoundTripDelay().toDouble() * 1000.0,
                s.getReceiverLossRate().toDouble(),
                s.getSenderLossRate().toDouble(),
                s.getReceiverInterarrivalJitter().toDouble() * 1000.0,
                s.getDownloadBandwidth().toDouble(),
                s.getUploadBandwidth().toDouble()
            )
            lastJitterMsMirror = s.getReceiverInterarrivalJitter().toInt()
            lastLossPctMirror = s.getReceiverLossRate().toFloat()
            lastSrtpName = try { s.getSrtpSuite()?.name ?: "" } catch (_: Exception) { "" }
        } catch (_: Exception) { }
    }

    /** The live call, or null when there is none / it is already being torn down. */
    private fun liveCall(): Call? {
        val call = try { core?.currentCall } catch (_: Exception) { null } ?: return null
        return try {
            when (call.state) {
                Call.State.IncomingReceived, Call.State.OutgoingInit, Call.State.OutgoingProgress,
                Call.State.OutgoingRinging, Call.State.OutgoingEarlyMedia, Call.State.Connected,
                Call.State.StreamsRunning, Call.State.Paused, Call.State.Pausing, Call.State.Resuming -> call
                else -> null
            }
        } catch (_: Exception) { null }
    }

    /** Cached: never touches liblinphone from the UI thread. */
    fun callQuality(): Float = qualityMirror
    fun lastRttMs(): Int = (lastQualitySnapshot?.getOrNull(1)?.toInt() ?: -1)
    fun lastJitterMs(): Int = lastJitterMsMirror
    fun lastLossPct(): Float = lastLossPctMirror
    fun lastSrtpLabel(): String = lastSrtpName
    /** Display label of the SIP account that carries the live call (blank for SIM calls). */
    fun activeAccountName(): String = activeAccountLabel
    fun activeAccountKeyOrEmpty(): String = activeAccountKey

    /* Mid-call parameter changes (record file, low-bandwidth fallback) each cost a reINVITE.
       Sending two of them at the same time — recording + codec watch — used to confuse the
       session and could take the call (and the app) down, so they are serialised here. */
    private var paramsUpdateBusy = false

    private fun updateCallParams(call: Call, block: (CallParams) -> Boolean): Boolean {
        if (paramsUpdateBusy) return false
        val state = try { call.state } catch (_: Exception) { return false }
        if (state != Call.State.StreamsRunning && state != Call.State.Connected) return false
        paramsUpdateBusy = true
        return try {
            val c = core ?: return false
            val params = try { c.createCallParams(call) } catch (_: Exception) { null } ?: call.currentParams
            if (!block(params)) return false
            call.update(params) == 0
        } catch (_: Exception) {
            false
        } finally {
            paramsUpdateBusy = false
        }
    }

    /** Path of a new recording file. Created before the call so the file is actually used. */
    private fun recordFilePath(name: String): String {
        val ctx = appContext ?: return ""
        return try {
            val dir = File(ctx.filesDir, "recordings")
            if (!dir.exists()) dir.mkdirs()
            val safe = name.filter { it.isLetterOrDigit() }.ifBlank { "call" }.take(24)
            File(dir, "${safe}_${System.currentTimeMillis()}.mkv").absolutePath
        } catch (_: Exception) { "" }
    }

    /** Settings → Recording: which calls are recorded automatically. */
    private fun shouldAutoRecord(number: String): Boolean {
        val ctx = appContext ?: return false
        return try {
            val p = ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            val mode = p.getInt("setting:autoRecordMode", if (p.getBoolean("setting:autoRecord", false)) 1 else 0)
            when (mode) {
                1 -> true // All calls
                2 -> contactNameFor(number).isBlank() // Unknown callers only
                3 -> {
                    val norm = number.filter { it.isDigit() || it == '+' }
                    norm.isNotBlank() && p.getBoolean("fav:$norm", false) // Favorites only
                }
                else -> false
            }
        } catch (_: Exception) { false }
    }

    /**
     * Attaches a record file to the call parameters before the call is created. This is the
     * only reliable way in liblinphone: `Call.startRecording()` needs a record file that was
     * already present when the media stream started (a mid-call reINVITE is refused by many SIP
     * providers, which is why the Record button used to flip on but produced no file).
     *
     * A record file alone does NOT start a recording, so every SIP call gets one and the REC
     * button — or auto-record — can start instantly without touching the session.
     */
    private fun prepareRecordingForNewCall(number: String, name: String, params: CallParams?) {
        preRecordPath = ""
        recordAutoStart = shouldAutoRecord(number)
        if (params == null) return
        val path = recordFilePath(name.ifBlank { number })
        if (path.isBlank()) return
        try { params.recordFile = path; preRecordPath = path } catch (_: Exception) { preRecordPath = "" }
    }

    /** Auto-record only: starts the prepared recording when Settings asks for it. */
    private fun autoStartPreparedRecording() {
        if (!recordAutoStart) return
        startPreparedRecording()
    }

    /** Starts a recording whose file was prepared before the call was created. */
    private fun startPreparedRecording() {
        val a = CallBridge.activity ?: return
        if (a.recording) return
        val path = preRecordPath
        if (path.isBlank()) return
        val call = liveCall() ?: return
        try {
            if (call.state != Call.State.StreamsRunning) return
            call.startRecording()
            a.recording = true
            /* startRecording() is void in liblinphone: verify that a file really appears. */
            mainHandler.postDelayed({
                if (a.recording) {
                    val f = File(path)
                    if (!f.exists() || f.length() < 512) {
                        a.recording = false
                        a.errorMessage = "Call recording could not be started on this call. Check the microphone permission and try again."
                    }
                }
            }, 2500L)
        } catch (e: Exception) {
            a.recording = false
            a.errorMessage = "Recording failed: ${e.message ?: "unknown error"}"
        }
    }

    fun toggleCallRecording() {
        val a = CallBridge.activity
        val call = liveCall()
        if (call == null) { a?.recording = false; return }
        try {
            if (a?.recording == true) {
                try { call.stopRecording() } catch (_: Exception) { }
                a.recording = false
                /* Next press records into a fresh file (a reINVITE carries the new path). */
                preRecordPath = ""
                appContext?.let { ctx ->
                    if (CloudSyncHelper.autoSyncEnabled(ctx)) {
                        Thread { try { CloudSyncHelper.syncNow(ctx) } catch (_: Exception) { } }.start()
                    }
                }
                return
            }
            /* Recording needs a negotiated media session; starting it while the call is still
               ringing (or already held) is a native error. */
            val state = try { call.state } catch (_: Exception) { null }
            if (state != Call.State.StreamsRunning) {
                a?.errorMessage = "Recording can start once the call is fully connected — try again in a second."
                return
            }
            val ctx = appContext ?: return
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                a?.errorMessage = "Microphone permission is required to record calls. Allow it in Android Settings → Apps → CallerX → Permissions."
                return
            }
            if (preRecordPath.isBlank()) {
                /* Manual recording on a call that was created without a record file: the only
                   way is a reINVITE that carries it. Not every provider accepts one. */
                val path = recordFilePath(a?.activeCallName ?: a?.activeNumber ?: "call")
                if (path.isBlank()) { a?.errorMessage = "Could not create the recordings folder."; return }
                val applied = updateCallParams(call) { p -> p.recordFile = path; true }
                if (!applied) {
                    a?.errorMessage = "This SIP provider refused the mid-call update needed for recording. Enable auto-record in Settings → Recording, which prepares the file before the call."
                    return
                }
                preRecordPath = path
            }
            call.startRecording()
            if (a != null) a.recording = true
            val path = preRecordPath
            mainHandler.postDelayed({
                if (a?.recording == true) {
                    val f = File(path)
                    if (!f.exists() || f.length() < 512) {
                        a.recording = false
                        a.errorMessage = "Recording did not start (no audio file was written). Check the microphone permission."
                    }
                }
            }, 2500L)
        } catch (e: Exception) {
            a?.errorMessage = "Recording failed: ${e.message ?: "unknown error"}"
        }
    }

    private fun maybeAutoRecord() {
        val a = CallBridge.activity ?: return
        if (a.recording) return
        val call = liveCall() ?: return
        val number = a.activeNumber.ifBlank { activeSipNumber }
        if (!shouldAutoRecord(number)) return
        recordAutoStart = true
        if (preRecordPath.isBlank()) preRecordPath = recordFilePath(a.activeCallName.ifBlank { number })
        if (preRecordPath.isBlank()) return
        /* Prefer the prepared file (no reINVITE). Fall back to preparing one now. */
        mainHandler.postDelayed({
            if (!callActive) return@postDelayed
            startPreparedRecording()
            if (CallBridge.activity?.recording != true) toggleCallRecording()
        }, 700L)
    }

    /* ---------- SIP video calling ---------- */
    fun toggleVideoCall(): Boolean {
        val a = CallBridge.activity ?: return false
        val c = core ?: return false
        val call = c.currentCall ?: activeCall ?: return false
        return try {
            val next = !a.videoActive
            c.isVideoCaptureEnabled = true
            c.isVideoDisplayEnabled = true
            val params = c.createCallParams(call) ?: return false
            params.isVideoEnabled = next
            params.videoDirection = if (next) MediaDirection.SendRecv else MediaDirection.Inactive
            call.update(params)
            a.videoActive = next
            updateProximityWakeLock()
            true
        } catch (e: Exception) {
            a.errorMessage = "Video toggle failed: ${e.message ?: "not supported"}"
            false
        }
    }

    fun switchCamera() {
        val c = core ?: return
        try {
            val current = c.videoDevice
            val next = c.videoDevicesList.firstOrNull { it != current && !it.contains("StaticImage", ignoreCase = true) }
            if (next != null) c.videoDevice = next
        } catch (_: Exception) { }
    }

    fun attachVideoViews(remoteView: Any?, previewView: Any?) {
        val c = core ?: return
        try {
            c.nativeVideoWindowId = remoteView
            c.nativePreviewWindowId = previewView
        } catch (_: Exception) { }
    }

    /* ---------- Call waiting: answer / decline a second incoming call ---------- */
    /** call-ids of callers that arrived while another call was up / ringing (see onCallStateChanged) */
    private val waitingLegs: MutableSet<String> = java.util.Collections.synchronizedSet(HashSet<String>())
    @Volatile private var lastPromotedKey = ""
    /** an account change (add / remove / password) that had to wait because a call was up */
    @Volatile private var applyPending = false

    private fun incomingWaitingCall(): Call? = try {
        core?.calls?.firstOrNull { it.state == Call.State.IncomingReceived }
    } catch (_: Exception) { null }

    fun answerWaitingCall(): Boolean {
        val c = core ?: return false
        val incoming = incomingWaitingCall() ?: return false
        val wKey = resolveCallAccountKey(incoming, c)
        val ctx = appContext
        val wLabel = (if (ctx != null) sipAccountLabel(ctx, wKey) else "").ifBlank { wKey.substringBefore("@") }
        /* hold whatever is running, exactly like a normal call-waiting answer */
        try { c.calls.filter { it != incoming && (it.state == Call.State.StreamsRunning || it.state == Call.State.Connected) }.forEach { it.pause() } } catch (_: Exception) { }
        val ok = try {
            val wp = try { c.createCallParams(incoming) } catch (_: Throwable) { null }
            if (wp != null) {
                try { if (sipPrefBool("setting:srtp", false)) wp.mediaEncryption = MediaEncryption.SRTP } catch (_: Throwable) { }
                incoming.acceptWithParams(wp) == 0
            } else incoming.accept() == 0
        } catch (_: Exception) { false }
        if (ok) {
            try { waitingLegs.remove(incoming.callLog?.callId.orEmpty()) } catch (_: Throwable) { }
            incomingAccountKey = wKey
            incomingAccountLabel = wLabel
            activeAccountKey = wKey
            activeAccountLabel = wLabel
        }
        val a = CallBridge.activity
        if (a != null && ok) {
            a.callWaiting = false
            a.activeCallName = a.waitingName
            a.activeNumber = a.waitingNumber
            a.activeCallSource = if (wLabel.isNotBlank()) "SIP · $wLabel" else "SIP VOIP · HD AUDIO"
            a.callConnected = true
            a.callStartedAt = System.currentTimeMillis()
        }
        stopIncomingVibration()
        return ok
    }

    fun declineWaitingCall() {
        val incoming = incomingWaitingCall() ?: return
        val c = core
        val wNum = try { incoming.remoteAddress?.username ?: incoming.remoteAddressAsString.orEmpty() } catch (_: Exception) { "" }
        val wName = try { incoming.remoteAddress?.displayName?.takeIf { it.isNotBlank() } ?: contactNameFor(wNum) } catch (_: Exception) { "" }
        val wKey = resolveCallAccountKey(incoming, c)
        val ctx = appContext
        val wLabel = (if (ctx != null) sipAccountLabel(ctx, wKey) else "").ifBlank { wKey.substringBefore("@") }
        try { incoming.decline(Reason.Declined) } catch (_: Exception) { }
        if (ctx != null && wNum.isNotBlank()) {
            appendSipLog(ctx, wNum, wName, incoming = true, answered = false, durationSec = 0L, accountKey = wKey, accountLabel = wLabel)
            showMissedCallNotification(wNum, wName, wLabel)
            CallBridge.activity?.let { act -> act.resumeTick = act.resumeTick + 1 }
        }
        CallBridge.activity?.callWaiting = false
        stopIncomingVibration()
    }

    /* ---------- Adaptive audio: drop to low-bandwidth codecs on a weak network ----------
       G.729 is patent-encumbered and not shipped in the open-source linphone build, so the
       automatic fallback switches the live call to liblinphone's low-bandwidth mode
       (narrowband, no Opus) with a reINVITE when the measured quality stays poor. */
    private var codecWatch: Runnable? = null
    private var codecFallbackApplied = false
    private var poorQualitySamples = 0

    private fun startCodecWatch() {
        stopCodecWatch()
        val ctx = appContext ?: return
        if (!ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:autoCodec", true)) return
        val r = object : Runnable {
            override fun run() {
                val call = liveCall()
                if (call == null) { codecWatch = null; return }
                /* A reINVITE is only valid on a negotiated session, and never while a recording
                   change is in flight (both go through the same params update). */
                val state = try { call.state } catch (_: Exception) { null }
                if (state != Call.State.StreamsRunning && state != Call.State.Connected) {
                    mainHandler.postDelayed(this, 4000)
                    return
                }
                if (CallBridge.activity?.recording == true) { mainHandler.postDelayed(this, 4000); return }
                val quality = try { call.currentQuality } catch (_: Exception) { -1f }
                if (quality in 0.05f..1.6f) poorQualitySamples++ else poorQualitySamples = 0
                if (!codecFallbackApplied && poorQualitySamples >= 2) {
                    if (updateCallParams(call) { p -> p.setLowBandwidthEnabled(true); true }) {
                        codecFallbackApplied = true
                        CallBridge.activity?.errorMessage = "Weak network detected · switched to low-bandwidth audio to keep the call stable."
                    }
                }
                mainHandler.postDelayed(this, 4000)
            }
        }
        codecWatch = r
        mainHandler.postDelayed(r, 6000)
    }

    private fun stopCodecWatch() {
        codecWatch?.let { mainHandler.removeCallbacks(it) }
        codecWatch = null
        codecFallbackApplied = false
        poorQualitySamples = 0
    }

    /* ---------- DTMF keypad during a call (IVR menus, PIN codes) ---------- */
    fun sendDtmf(digit: Char) {
        /* DTMF needs an established session; a stale `activeCall` from a call that just ended
           must never be used. */
        val call = liveCall() ?: return
        val state = try { call.state } catch (_: Exception) { null }
        if (state != Call.State.StreamsRunning && state != Call.State.Connected && state != Call.State.OutgoingEarlyMedia) return
        try { call.sendDtmf(digit) } catch (_: Exception) { }
    }

    /* ---------- Call transfer: blind (REFER) and attended (between two calls) ---------- */
    private fun sipUriFor(c: Core, target: String): Address? {
        val clean = target.trim()
        if (clean.isEmpty()) return null
        if (clean.startsWith("sip:") || clean.startsWith("sips:") || clean.contains("@")) return try { c.interpretUrl(clean) } catch (_: Exception) { null }
        /* Prefer the domain of the account this call actually runs on (a number typed without
           a domain must not be sent to a different provider's domain). */
        val domain = activeAccountKey.substringAfter('@', "").ifBlank {
            c.defaultAccount?.params?.identityAddress?.domain.orEmpty()
        }
        if (domain.isBlank()) return null
        return try { c.interpretUrl("sip:$clean@$domain") } catch (_: Exception) { null }
    }

    /** Blind transfer: the far end is asked (REFER) to call [target]; our leg drops. */
    fun blindTransfer(target: String): Boolean {
        val c = core ?: run { CallBridge.activity?.errorMessage = "VoIP engine is not ready."; return false }
        val call = liveCall() ?: run { CallBridge.activity?.errorMessage = "There is no active call to transfer."; return false }
        val state = try { call.state } catch (_: Exception) { null }
        if (state != Call.State.StreamsRunning && state != Call.State.Connected) {
            CallBridge.activity?.errorMessage = "Wait until the call is connected before transferring it."
            return false
        }
        val address = sipUriFor(c, target) ?: run {
            CallBridge.activity?.errorMessage = "Enter the number or SIP address to transfer the call to."
            return false
        }
        return try {
            val ok = call.transferTo(address) == 0
            if (ok) CallBridge.activity?.errorMessage = "Transferring the call to ${target.trim()}…"
            else CallBridge.activity?.errorMessage = "The SIP server refused the transfer. Some providers disable REFER."
            ok
        } catch (e: Exception) {
            CallBridge.activity?.errorMessage = "Transfer failed: ${e.message ?: "unknown error"}"
            false
        }
    }

    /**
     * Attended transfer: the second (held) call is transferred to the active call's
     * far end, so both remote parties talk to each other and CallerX drops out.
     * Add a call first (Add call), then press Transfer → "Attended".
     */
    fun attendedTransfer(): Boolean {
        val c = core ?: return false
        val calls = try { c.calls.toList() } catch (_: Exception) { emptyList() }
        if (calls.size < 2) {
            CallBridge.activity?.errorMessage = "Attended transfer needs two calls. Use “Add call”, then press Transfer → Attended."
            return false
        }
        val active = calls.firstOrNull { it.state == Call.State.StreamsRunning } ?: liveCall()
        val other = calls.firstOrNull { it != active && it.state != Call.State.End && it.state != Call.State.Released }
        if (active == null || other == null) {
            CallBridge.activity?.errorMessage = "Attended transfer needs one active and one held call."
            return false
        }
        return try {
            val ok = other.transferToAnother(active) == 0
            if (ok) CallBridge.activity?.errorMessage = "Attended transfer started — the two other parties are being connected."
            else CallBridge.activity?.errorMessage = "The SIP server refused the attended transfer."
            ok
        } catch (e: Exception) {
            CallBridge.activity?.errorMessage = "Attended transfer failed: ${e.message ?: "unknown error"}"
            false
        }
    }

    /* ---------- Incoming-call behaviour switches (Settings) ----------
       These used to be on/off rows with nothing behind them. Each one is read here,
       at the moment the call arrives, so a change in Settings applies immediately. */
    private fun sipPrefBool(key: String, def: Boolean): Boolean =
        appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)?.getBoolean(key, def) ?: def

    private fun sipPrefInt(key: String, def: Int): Int =
        appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)?.getInt(key, def) ?: def

    /** True when "Silence ringing during quiet hours" is on and the clock is inside the window. */
    fun quietHoursActive(): Boolean {
        if (!sipPrefBool("setting:quietOn", false)) return false
        val start = sipPrefInt("setting:quietStart", 22).coerceIn(0, 23)
        val end = sipPrefInt("setting:quietEnd", 7).coerceIn(0, 23)
        if (start == end) return false
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return if (start < end) hour in start until end else (hour >= start || hour < end)
    }

    /** The contact name saved on this phone for a number, or "" when the number is unknown. */
    fun contactNameFor(number: String): String {
        val ctx = appContext ?: return ""
        return try {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
            ctx.contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0).orEmpty() else ""
            } ?: ""
        } catch (_: Exception) { "" }
    }

    /* ---------- Missed-call auto-SMS (Voicemail / away reply) ---------- */
    private fun autoReplyToMissedCall(number: String) {
        val ctx = appContext ?: return
        val clean = number.trim()
        if (clean.isEmpty() || clean.none { it.isDigit() }) return
        val p = ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE)
        if (!p.getBoolean("setting:missedSms", false)) return
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            CallBridge.activity?.errorMessage = "Auto-SMS is on but Android has not allowed SMS sending. Enable it in Settings → Permissions."
            return
        }
        val text = p.getString("setting:missedSmsText", "")?.takeIf { it.isNotBlank() }
            ?: "Sorry, I can't take your call right now. I'll call you back soon."
        try {
            val sms = if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(SmsManager::class.java) else SmsManager.getDefault()
            if (sms != null) {
                val parts = sms.divideMessage(text)
                if (parts.size > 1) sms.sendMultipartTextMessage(clean, null, parts, null, null) else sms.sendTextMessage(clean, null, text, null, null)
            }
            CallBridge.activity?.errorMessage = "Missed call from $clean · auto-reply SMS sent"
        } catch (e: Exception) {
            CallBridge.activity?.errorMessage = "Auto-reply SMS failed: ${e.message ?: "unknown error"}"
        }
    }

    /* ---------- Call forwarding (SIP 302 Moved Temporarily) ----------
       The rule is applied on every incoming call: "always" first, then "when busy"
       (another call is already up), and "when unanswered" after a delay.
       A SIP server that honours 302 forwards the caller itself; providers that
       ignore REFER/302 need their own forwarding code instead. */
    private var forwardTimer: Runnable? = null

    private fun fwdPref(key: String): String {
        val ctx = appContext ?: return ""
        return ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString(key, "").orEmpty().trim()
    }

    private fun cancelForwardTimer() {
        forwardTimer?.let { mainHandler.removeCallbacks(it) }
        forwardTimer = null
    }

    private fun redirectTo(call: Call, target: String): Boolean {
        val c = core ?: return false
        val address = sipUriFor(c, target) ?: return false
        return try { call.redirectTo(address) == 0 } catch (_: Exception) { false }
    }

    private fun applyForwarding(call: Call, waiting: Boolean): Boolean {
        val target = fwdPref("fwd:always").ifBlank { if (waiting) fwdPref("fwd:busy") else "" }
        if (target.isNotBlank() && redirectTo(call, target)) {
            stopIncomingVibration()
            missedReplyDone = true
            incomingCallerNumber = ""
            CallBridge.activity?.errorMessage = "Call forwarded to $target"
            return true
        }
        val noAnswer = fwdPref("fwd:noanswer")
        if (noAnswer.isNotBlank()) {
            val delaySec = ((appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)?.getInt("fwd:delay", 20)) ?: 20).coerceIn(10, 60)
            cancelForwardTimer()
            val r = Runnable {
                try {
                    if (call.state == Call.State.IncomingReceived && redirectTo(call, noAnswer)) {
                        stopIncomingVibration()
                        missedReplyDone = true
                        incomingCallerNumber = ""
                        CallBridge.activity?.errorMessage = "No answer after ${delaySec}s · forwarded to $noAnswer"
                    }
                } catch (_: Exception) { }
            }
            forwardTimer = r
            mainHandler.postDelayed(r, delaySec * 1000L)
        }
        return false
    }

    /* ---------- Call quality report (kept for the last 30 SIP calls) ----------
       Values come straight from liblinphone's RTCP statistics: jitter, packet
       loss, round-trip delay, bandwidth and the SRTP suite in use. */
    /* The numbers come from the snapshot the in-call sampler took while the media was still
       flowing; asking a call for audioStats at the moment it is being destroyed is exactly the
       kind of native use-after-free that cannot be caught and kills the process. */
    private fun captureCallQuality(number: String, name: String) {
        val ctx = appContext ?: return
        val s = lastQualitySnapshot ?: return
        if (s.size < 7) return
        try {
            val o = JSONObject()
            o.put("number", number)
            o.put("name", name.ifBlank { number })
            o.put("ts", System.currentTimeMillis())
            o.put("jitterMs", s[0])
            o.put("rttMs", s[1])
            o.put("loss", s[2])
            o.put("localLoss", s[3])
            o.put("remoteJitterMs", s[4])
            o.put("downKbps", s[5])
            o.put("upKbps", s[6])
            o.put("srtp", lastSrtpName)
            val prefs = ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            val arr = JSONArray(prefs.getString("quality:log", "[]") ?: "[]")
            arr.put(o)
            val trimmed = JSONArray()
            for (i in maxOf(0, arr.length() - 30) until arr.length()) trimmed.put(arr.get(i))
            prefs.edit().putString("quality:log", trimmed.toString()).apply()
        } catch (_: Exception) { }
    }

    /* ---------- Ongoing-call notification (full-screen over the lock screen) ---------- */
    private fun callPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, CallNotificationReceiver::class.java).setAction(action)
        return PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    /* Missed SIP call → its own notification channel, so it can be muted separately. */
    /* Missed calls are collected in one list ("missed:pending") so the notification can say
       "3 missed calls" instead of overwriting itself, and so the badge knows what is unseen. */
    private fun pendingMissed(ctx: Context): org.json.JSONArray = try {
        org.json.JSONArray(ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("missed:pending", "[]") ?: "[]")
    } catch (_: Exception) { org.json.JSONArray() }

    fun missedSeenAt(): Long = try {
        appContext?.getSharedPreferences("callerx", Context.MODE_PRIVATE)?.getLong("missed:seenAt", 0L) ?: 0L
    } catch (_: Exception) { 0L }

    fun unseenMissedCount(): Int = try {
        val ctx = appContext ?: return 0
        val seen = missedSeenAt()
        val arr = pendingMissed(ctx)
        var n = 0
        for (i in 0 until arr.length()) if (arr.optJSONObject(i)?.optLong("ts", 0L) ?: 0L > seen) n++
        n
    } catch (_: Exception) { 0 }

    /** The user looked at the missed calls: forget the badge and the notification. */
    fun clearMissed(context: Context) {
        try {
            context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
                .putString("missed:pending", "[]")
                .putLong("missed:seenAt", System.currentTimeMillis())
                .apply()
            context.getSystemService(NotificationManager::class.java)?.cancel(9101)
            CallBridge.activity?.resumeTick?.let { CallBridge.activity?.resumeTick = it + 1 }
        } catch (_: Exception) { }
    }

    private fun showMissedCallNotification(number: String, name: String, accountLabel: String = "") {
        val ctx = appContext ?: return
        try {
            ensureNotificationChannels(ctx)
            val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
            val prefs = ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            val arr = pendingMissed(ctx)
            runCatching {
                arr.put(org.json.JSONObject().apply {
                    put("number", number); put("name", name); put("ts", System.currentTimeMillis())
                    if (accountLabel.isNotBlank()) put("account", accountLabel)
                })
            }
            val recent = org.json.JSONArray()
            for (i in maxOf(0, arr.length() - 20) until arr.length()) recent.put(arr.optJSONObject(i))
            prefs.edit().putString("missed:pending", recent.toString()).apply()
            val count = unseenMissedCount().coerceAtLeast(1)
            val open = Intent(ctx, MainActivity::class.java).apply {
                putExtra("callerx_widget", "missed")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pi = PendingIntent.getActivity(ctx, 9101, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val builder = androidx.core.app.NotificationCompat.Builder(ctx, "callerx_missed")
                .setSmallIcon(android.R.drawable.sym_call_missed)
                .setContentTitle(if (count > 1) "$count missed calls" else "Missed call · ${name.ifBlank { number }}")
                .setContentText(
                    buildString {
                        if (count > 1) append("Last: ${name.ifBlank { number }} · ")
                        append(number)
                        if (accountLabel.isNotBlank()) append(" · ").append(accountLabel)
                    }
                )
                .setSubText(if (accountLabel.isNotBlank()) accountLabel else null)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setNumber(count)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            nm.notify(9101, builder.build())
            CallBridge.activity?.resumeTick?.let { CallBridge.activity?.resumeTick = it + 1 }
        } catch (_: Exception) { }
    }

    /**
     * v1.5.92 — the ongoing-call notification for BOTH kinds of call. It used to be posted only
     * for SIP calls, so a cellular call left the shade empty and a tap could not bring the call
     * screen back. [fallbackContext] is the InCallService, used when this Activity is gone.
     */
    fun showCallNotification(fallbackContext: Context? = null) {
        val a = CallBridge.activity
        val ctx = appContext ?: fallbackContext ?: a?.applicationContext ?: return
        // A cellular call is mirrored by TelecomCallBridge, not by the SIP engine.
        val cell = TelecomCallBridge.currentCall != null
        try {
            val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm.getNotificationChannel("callerx_call_v2") == null) {
                val ch = NotificationChannel("callerx_call_v2", "Ongoing calls", NotificationManager.IMPORTANCE_HIGH)
                ch.setShowBadge(false)
                ch.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                nm.createNotificationChannel(ch)
            }
            @Suppress("DEPRECATION")
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(ctx, "callerx_call_v2") else Notification.Builder(ctx)
            val number = if (cell) TelecomCallBridge.remoteNumber else (a?.activeNumber ?: "")
            val name = if (cell) {
                try { a?.contactNameForNumber(number).orEmpty() } catch (_: Throwable) { "" }
            } else (a?.activeCallName ?: "")
            val stateText = if (cell) TelecomCallBridge.state.ifBlank { "Connected" } else (a?.callState ?: lastCallState)
            val source = if (cell) TelecomCallBridge.source else (a?.activeCallSource ?: "")
            val baseTitle = name.ifBlank { number }.ifBlank { "CallerX call" }
            val ringing = stateText.startsWith("Incoming") && !(if (cell) TelecomCallBridge.callConnected else (callConnected || a?.callConnected == true))
            val title = if (ringing) "Incoming · $baseTitle" else baseTitle
            val accountLabel = if (cell) "" else activeAccountLabel
            /* A chronometer makes the notification show a live mm:ss timer
               without re-posting it every second. */
            val startedAt = if (cell) TelecomCallBridge.callStartedAt
                            else (callStartedAt.takeIf { it > 0L } ?: a?.callStartedAt ?: 0L)
            val inCall = if (cell) TelecomCallBridge.callConnected
                         else (callConnected || (a?.callConnected == true) || lastCallState == "In call" || lastCallState == "Connected")
            val contentText = buildString {
                append(stateText)
                /* The number is always shown - that is what "which number is the call
                   on" means for a quick look at the shade. */
                if (number.isNotBlank() && number != title) append(" · ").append(number)
                if (source.isNotBlank()) append(" · ").append(source)
            }
            builder.setSmallIcon(android.R.drawable.stat_sys_phone_call)
                .setContentTitle(title)
                .setContentText(contentText)
                /* Expanded, the shade shows the whole line ("Connected · 01712345678 · SIM 1")
                   instead of truncating it. */
                .setStyle(Notification.BigTextStyle().bigText(contentText))
                .setSubText(if (accountLabel.isNotBlank()) accountLabel else null)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(true)
                .setCategory(Notification.CATEGORY_CALL)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
            if (inCall && startedAt > 0L) { builder.setWhen(startedAt); builder.setUsesChronometer(true) }
            val openIntent = Intent(ctx, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("callerx_open_call", true)
            val openPending = PendingIntent.getActivity(ctx, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            builder.setContentIntent(openPending)
            if (ringing) {
                /* Incoming SIP and cellular calls alike: show the call screen on top when the
                   phone is locked or the app is in the background. */
                try { builder.setFullScreenIntent(openPending, true) } catch (_: Exception) { }
            }
            builder.addAction(Notification.Action.Builder(android.R.drawable.stat_sys_phone_call, if (a?.muted == true) "Unmute" else "Mute", callPendingIntent(ctx, "callerx.call.mute", 11)).build())
            builder.addAction(Notification.Action.Builder(android.R.drawable.stat_sys_phone_call, if (a?.speaker == true) "Earpiece" else "Speaker", callPendingIntent(ctx, "callerx.call.speaker", 12)).build())
            builder.addAction(Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "End call", callPendingIntent(ctx, "callerx.call.end", 13)).build())
            nm.notify(4711, builder.build())
        } catch (_: Throwable) { }
    }

    fun cancelCallNotification(fallbackContext: Context? = null) {
        val ctx = appContext ?: fallbackContext ?: CallBridge.activity?.applicationContext ?: return
        try { ctx.getSystemService(NotificationManager::class.java)?.cancel(4711) } catch (_: Exception) { }
    }
}

class SipKeepAliveService : android.app.Service() {
    private val keepAliveHandler = Handler(Looper.getMainLooper())
    private val keepAliveRunnable = object : Runnable {
        override fun run() {
            try { SipEngine.keepAliveTick() } catch (_: Exception) { }
            keepAliveHandler.postDelayed(this, 60_000L)
        }
    }

    override fun onBind(intent: Intent?) = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            val nm = getSystemService(NotificationManager::class.java)
            val nb: Notification.Builder = if (Build.VERSION.SDK_INT >= 26) {
                if (nm?.getNotificationChannel("callerx_sip") == null) {
                    nm?.createNotificationChannel(NotificationChannel("callerx_sip", "SIP service", NotificationManager.IMPORTANCE_LOW))
                }
                Notification.Builder(this, "callerx_sip")
            } else {
                @Suppress("DEPRECATION") Notification.Builder(this)
            }
            val notif = nb
                .setSmallIcon(android.R.drawable.stat_sys_phone_call)
                .setContentTitle("CallerX SIP")
                .setContentText("Keeping your SIP line online for calls")
                .setOngoing(true)
                .build()
            val hasMic = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            try {
                if (Build.VERSION.SDK_INT >= 34) {
                    val fgsType = if (hasMic) {
                        android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE or android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    } else {
                        android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    }
                    startForeground(4712, notif, fgsType)
                } else if (Build.VERSION.SDK_INT >= 29) {
                    if (hasMic) startForeground(4712, notif, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
                    else startForeground(4712, notif)
                } else {
                    startForeground(4712, notif)
                }
            } catch (_: Exception) {
                /* Android 14/15 refuse the microphone type when the service is started from the boot
                   receiver (ForegroundServiceStartNotAllowedException is not a SecurityException):
                   fall back to the "special use" type so the line still comes online after a reboot. */
                try {
                    if (Build.VERSION.SDK_INT >= 34) startForeground(4712, notif, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
                    else startForeground(4712, notif)
                } catch (_: Exception) { }
            }
        } catch (_: Throwable) { }
        try { SipEngine.ensureStarted(this) } catch (_: Exception) { }
        keepAliveHandler.removeCallbacks(keepAliveRunnable)
        keepAliveHandler.postDelayed(keepAliveRunnable, 60_000L)
        return START_STICKY
    }
    override fun onDestroy() {
        keepAliveHandler.removeCallbacks(keepAliveRunnable)
        try { SipEngine.shutdown() } catch (_: Exception) { }
        super.onDestroy()
    }
}
class MainActivity : FragmentActivity() {
    /* SIP engine state lives in SipEngine (foreground service). These fields are
       the UI mirror that the engine updates through CallBridge. */
    var registered by mutableStateOf(false)
    var registrationMessage by mutableStateOf("SIP Offline")
    var callState by mutableStateOf("")
    var activeNumber by mutableStateOf("")
    var videoActive by mutableStateOf(false)
    var sipVoicemailCount by mutableIntStateOf(SipEngine.voicemailCount)

    fun canUseBiometric(): Boolean {
        return try {
            val bm = BiometricManager.from(this)
            bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS
        } catch (_: Exception) { false }
    }

    fun authenticateBiometric(onSuccess: () -> Unit) {
        try {
            val executor = ContextCompat.getMainExecutor(this)
            val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            })
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle(lx("Unlock CallerX", "CallerX আনলক করুন"))
                .setSubtitle(lx("Use your fingerprint or face to unlock", "আনলক করতে ফিঙ্গারপ্রিন্ট বা ফেস ব্যবহার করুন"))
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                .build()
            prompt.authenticate(info)
        } catch (_: Exception) { }
    }

    fun toggleVideoCall(): Boolean = SipEngine.toggleVideoCall()
    fun switchCamera() = SipEngine.switchCamera()
    fun attachVideoViews(remoteView: Any?, previewView: Any?) = SipEngine.attachVideoViews(remoteView, previewView)
    fun applyCodecSettings() = SipEngine.applyCodecSettings()
    fun applyVoiceProfile() = SipEngine.applyVoiceProfile()
    fun sendSipMessage(peer: String, text: String): Boolean = SipEngine.sendSipMessage(peer, text)
    fun refreshBlf() = SipEngine.refreshBlf(this)
    private var ringtoneTargetContact = ""
    private var ringtoneTargetAccount = ""
    fun pickRingtoneForContact(number: String) {
        ringtoneTargetContact = number
        ringtoneTargetAccount = ""
        val cur = ContactStyleStore.contactRingtoneUri(this, number)
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, lx("Contact ringtone", "কন্টাক্টের রিংটোন"))
            if (cur.isNotBlank()) putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(cur))
        }
        try { ringtonePicker.launch(intent) } catch (_: Exception) { errorMessage = lx("This phone has no ringtone picker.", "রিংটোন পিকার পাওয়া যায়নি।") }
    }
    fun pickRingtoneForAccount(accountKey: String) {
        ringtoneTargetContact = ""
        ringtoneTargetAccount = accountKey
        val cur = ContactStyleStore.accountRingtoneUri(this, accountKey)
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, lx("Account ringtone", "অ্যাকাউন্ট রিংটোন"))
            if (cur.isNotBlank()) putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(cur))
        }
        try { ringtonePicker.launch(intent) } catch (_: Exception) { errorMessage = lx("This phone has no ringtone picker.", "রিংটোন পিকার পাওয়া যায়নি।") }
    }
    fun syncNotesAndRecordingsNow() {
        lifecycleScope.launch(Dispatchers.IO) {
            val res = CloudSyncHelper.syncNow(this@MainActivity)
            withContext(Dispatchers.Main) {
                errorMessage = if (res.second) res.first else res.first
                resumeTick++
            }
        }
    }
    var balanceFetchRequest by mutableStateOf<BalanceFetchRequest?>(null)
    /* True while a fetch the user asked for (chip / "refresh balance") is running, so the chip can
       show "Checking…" instead of silently doing nothing. Background refreshes never set it. */
    var balanceManual by mutableStateOf(false)
    private val pendingBalanceQueue = ArrayDeque<BalanceFetchRequest>()
    fun finishBalanceFetch() {
        balanceManual = false
        /* v1.5.107 — low-balance alert: uses the balance that was just read, nothing extra
           goes online. Off unless the user set a warning level in Smart features. */
        try {
            val acc = activeSipAccount()
            if (acc != null) {
                val key = SipPortalStore.accountKey(acc.user, acc.domain)
                LowBalanceAlert.checkAndNotify(this, key, SipPortalStore.getBalance(this, key).balanceText)
                CallerXWidgetProvider.refresh(this)
            }
        } catch (_: Throwable) { }
        balanceFetchRequest = if (pendingBalanceQueue.isNotEmpty()) pendingBalanceQueue.removeFirst() else null
    }
    fun activeSipAccount(): SipAccount? {
        val list = accountsList()
        return list.firstOrNull { it.isDefault && it.enabled }
            ?: list.firstOrNull { it.enabled }
            ?: list.firstOrNull()
    }
    fun refreshSipBalance(account: SipAccount? = null, force: Boolean = true, manual: Boolean = false) {
        val target = account ?: activeSipAccount() ?: return
        val key = SipPortalStore.accountKey(target.user, target.domain)
        val cfg = SipPortalStore.getConfig(this, key)
        if (cfg.portalUrl.isBlank() && cfg.balanceApiUrl.isBlank()) {
            if (force && account != null) {
                errorMessage = lx("Add a balance portal website in this SIP account's settings first.", "প্রথমে এই SIP অ্যাকাউন্টে ব্যালেন্স পোর্টাল ওয়েবসাইট যোগ করুন।")
            }
            return
        }
        val existing = SipPortalStore.getBalance(this, key)
        /* Background refreshes stay cheap: anything younger than a minute is good enough. */
        if (!force && existing.updatedAt > 0L && (System.currentTimeMillis() - existing.updatedAt) < 60_000L) {
            return
        }
        val req = BalanceFetchRequest(
            accountKey = key,
            config = cfg,
            sipUser = target.user,
            sipPass = target.pass,
            requestId = System.currentTimeMillis() + pendingBalanceQueue.size + 1L
        )
        val cur = balanceFetchRequest
        var started = false
        if (cur == null) {
            balanceFetchRequest = req
            started = true
        } else if (cur.accountKey != key) {
            pendingBalanceQueue.removeAll { it.accountKey == key }
            if (force) pendingBalanceQueue.addFirst(req) else pendingBalanceQueue.addLast(req)
            started = force
        } else if (force) {
            balanceFetchRequest = req
            started = true
        }
        if (started && manual) {
            balanceManual = true
            /* Safety net: never leave the chip stuck on "Checking…" if a fetch dies silently. */
            mainHandler.postDelayed({ balanceManual = false }, 25_000L)
        }
    }
    var activeCallName by mutableStateOf("")
    var activeCallSource by mutableStateOf("SIP VOIP · HD AUDIO")
    var errorMessage by mutableStateOf("")
    var callConnected by mutableStateOf(false)
    var muted by mutableStateOf(false)
    var speaker by mutableStateOf(false)
    var callStartedAt by mutableStateOf(0L)
    var recording by mutableStateOf(false)

    /* ---------- Cached lists: always loaded on a background thread, never on the UI thread ---------- */
    var contactsCache by mutableStateOf(emptyList<Person>())
    var callsCache by mutableStateOf(emptyList<Person>())
    var smsCache by mutableStateOf(emptyList<Pair<String, String>>())
    var dataLoading by mutableStateOf(false)
    private var refreshJob: Job? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val refreshRunnable = Runnable { refreshData() }
    private val dataObserver = object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean) { scheduleDataRefresh(350) }
    }
    var dialIntentNumber by mutableStateOf("")
    var callUiRequested by mutableStateOf(false)
    /* Call waiting (second incoming SIP call). */
    var callWaiting by mutableStateOf(false)
    var waitingName by mutableStateOf("")
    var waitingNumber by mutableStateOf("")
    /* Home-screen widget / Quick Settings tile requests. */
    var widgetRequest by mutableStateOf("")
    /* ---------- in-app updater ---------- */
    var updateInfo by mutableStateOf<UpdateInfo?>(null)
    var updateStatus by mutableStateOf("")
    var updateBusy by mutableStateOf(false)          // checking or downloading
    var updateDownloading by mutableStateOf(false)
    var updateProgress by mutableStateOf(0f)
    var showUpdateDialog by mutableStateOf(false)
    var updateNeedsPermission by mutableStateOf(false)
    /* Path of an APK that is already downloaded + signature-verified on the device. */
    var updateReadyApk by mutableStateOf("")
    /* Reason string of the last update check ("api 403", "offline", ...) so failures are visible. */
    var updateDiag by mutableStateOf("")
    /* Global text scale (Settings → Text size), applied to the whole Compose tree. */
    var uiFontScale by mutableFloatStateOf(1f)
    var dialerRoleTick by mutableIntStateOf(0)
    var profileTick by mutableIntStateOf(0)
    /* System ringtone picker (Settings → Ringtone, per-contact, per-SIP-account). */
    private val ringtonePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            val uriStr = uri?.toString() ?: ""
            val title = if (uri == null) "" else try { RingtoneManager.getRingtone(this, uri)?.getTitle(this) ?: lx("Custom", "কাস্টম") } catch (_: Exception) { lx("Custom", "কাস্টম") }
            when {
                ringtoneTargetContact.isNotBlank() -> {
                    ContactStyleStore.setContactRingtone(this, ringtoneTargetContact, uriStr, title)
                    ringtoneTargetContact = ""
                }
                ringtoneTargetAccount.isNotBlank() -> {
                    ContactStyleStore.setAccountRingtone(this, ringtoneTargetAccount, uriStr, title)
                    ringtoneTargetAccount = ""
                }
                else -> callerxPrefs().edit().putString("setting:ringtone", uriStr).apply()
            }
            resumeTick++
        } else {
            ringtoneTargetContact = ""
            ringtoneTargetAccount = ""
        }
    }

    /* Save a backup through the system file picker: Google Drive, Dropbox and any
       other document provider on the phone appear in it, no OAuth needed. */
    private val backupDocLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                contentResolver.openOutputStream(uri, "wt")?.use { out -> out.write(encodeBackupForWrite().toByteArray()) }
                callerxPrefs().edit().putLong("backup:lastCloud", System.currentTimeMillis()).apply()
                resumeTick++
                errorMessage = "Backup saved to the folder you picked (Google Drive, Dropbox, phone storage…)."
            } catch (e: Exception) { errorMessage = "Could not write the backup: ${e.message}" }
        }
    }

    /* Folder for automatic backups + automatic restore on a new install.
       Google Drive, Dropbox or any folder on the phone can be chosen; the access
       is persisted so the app can refresh the snapshot without asking again. */
    private val blockImportLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) importBlockedList(uri)
    }

    private val backupFolderLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        } catch (_: Exception) { }
        val folderUri = uri.toString()
        callerxPrefs().edit().putString("backup:folder", folderUri).apply()
        val restored = restoreFromChosenFolder(silent = false)
        /* the restored snapshot carries the old device's folder URI: keep the one just picked */
        callerxPrefs().edit().putString("backup:folder", folderUri).apply()
        if (!restored) autoBackupToChosenFolder()
        resumeTick++
    }

    private val pickPhotoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                val out = File(filesDir, "profile_photo.jpg")
                contentResolver.openInputStream(uri)?.use { input -> out.outputStream().use { input.copyTo(it) } }
                profileTick++
            } catch (e: Exception) { errorMessage = "Could not load the selected photo: ${e.message ?: "unknown error"}" }
        }
    }
    /* Google account picker for the cloud backup: the system picker lists the
       Google accounts already signed in on the phone, no account permission
       needed and no credentials are ever stored by CallerX. */
    private val googleAccountPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val name = result.data?.getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_NAME)
            if (!name.isNullOrBlank()) finishGoogleBackup(name)
        }
    }

    var resumeTick by mutableIntStateOf(0)
    /** bumped only when the Activity returns to the foreground (not by ordinary data refreshes) */
    var foregroundTick by mutableIntStateOf(0)
    var accountsTick by mutableIntStateOf(0)
    private var pendingCellNumber = ""
    private var pendingCellSlot = 0
    private var pendingSipNumber = ""
    private var pendingSipName = ""
    private var pendingSipAccountIndex = -1
    private var pendingSipVideo = false
    private var pendingDeleteEntry: Pair<String, Long>? = null
    private var pendingDeleteNumber: String? = null
    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            startKeepAliveService()
            SipEngine.ensureStarted(this)
            val num = pendingSipNumber.ifBlank { activeNumber }
            val nm = pendingSipName.ifBlank { activeCallName }
            val idx = pendingSipAccountIndex
            val vid = pendingSipVideo
            pendingSipNumber = ""; pendingSipName = ""; pendingSipAccountIndex = -1; pendingSipVideo = false
            if (num.isNotBlank() && SipEngine.startSipCall(num, nm, idx, vid)) {
                callUiRequested = true
            }
        } else {
            pendingSipNumber = ""; pendingSipName = ""; pendingSipAccountIndex = -1; pendingSipVideo = false
            errorMessage = "Microphone permission is needed for SIP audio calls."
        }
    }
    private val cellPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val numberToPlace = pendingCellNumber
        val slotToPlace = pendingCellSlot
        pendingCellNumber = ""
        pendingCellSlot = 0
        if (granted) {
            placeCellCall(numberToPlace, slotToPlace)
        } else {
            activeCallSource = ""
            errorMessage = lx(
                "Phone permission is needed to start a cellular call from CallerX. The phone dialer is opening with the number instead.",
                "CallerX থেকে সিম কল করতে Phone অনুমতি দরকার। ফোনের ডায়ালার খুলছে — সেখানে কল করুন।"
            )
            openSystemDialer(numberToPlace)
        }
    }
    private var permissionRequestedAt = 0L
    private val runtimePermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        val denied = results.filterValues { !it }.keys
        if (denied.isNotEmpty()) {
            errorMessage = lx("Some permissions were declined. You can enable them later in Android Settings.", "কিছু অনুমতি দেওয়া হয়নি। পরে ফোনের সেটিংস থেকে চালু করতে পারবেন।")
        }
        if (results[Manifest.permission.RECORD_AUDIO] == true) {
            startKeepAliveService()
        }
        if (results[Manifest.permission.WRITE_CALL_LOG] == true) {
            pendingDeleteEntry?.let { (n, t) ->
                pendingDeleteEntry = null
                deleteCallLogEntry(n, t)
            }
            pendingDeleteNumber?.let { n ->
                pendingDeleteNumber = null
                deleteCallLogNumber(n)
            }
        } else if (results.containsKey(Manifest.permission.WRITE_CALL_LOG)) {
            pendingDeleteEntry = null
            pendingDeleteNumber = null
        }
        /* A SIM call that was waiting for CALL_PHONE / READ_PHONE_STATE: place it now that the
           answer is known (before this the number was dropped and the call never happened). */
        if (pendingCellNumber.isNotBlank() && results.keys.any { it == Manifest.permission.CALL_PHONE || it == Manifest.permission.READ_PHONE_STATE }) {
            val numberToPlace = pendingCellNumber
            val slotToPlace = pendingCellSlot
            pendingCellNumber = ""
            pendingCellSlot = 0
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                mainHandler.postDelayed({ placeCellCall(numberToPlace, slotToPlace) }, 250L)
            } else {
                /* Declined: never leave the user with a dead call button - open the phone dialer. */
                activeCallSource = ""
                errorMessage = lx(
                    "Phone permission is needed to start a cellular call from CallerX. The phone dialer is opening with the number instead.",
                    "CallerX থেকে সিম কল করতে Phone অনুমতি দরকার। ফোনের ডায়ালার খুলছে — সেখানে কল করুন।"
                )
                openSystemDialer(numberToPlace)
            }
        }
        resumeTick++
        refreshData()
    }
    private val defaultDialerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        dialerRoleTick++
        if (!isDefaultDialer()) errorMessage = "Android did not set CallerX as the default dialer. Check Settings → Apps → Default apps → Phone app, then select CallerX. If CallerX is not listed, your Android device may not accept it as a dialer due to its role requirements."
    }

    private fun prefs() = getSharedPreferences("callerx", MODE_PRIVATE)

    /* ---------- Background data loading + live refresh ---------- */
    fun scheduleDataRefresh(delayMs: Long = 0) {
        mainHandler.removeCallbacks(refreshRunnable)
        mainHandler.postDelayed(refreshRunnable, delayMs)
    }

    fun refreshData() {
        if (refreshJob?.isActive == true) { scheduleDataRefresh(500); return }
        refreshJob = lifecycleScope.launch {
            dataLoading = true
            try {
                /* a provider that fails (permission revoked mid-query, OEM bug) keeps the previous list instead of crashing */
                val data = withContext(Dispatchers.IO) {
                    val ctx = this@MainActivity
                    Triple(
                        try { loadContacts(ctx) } catch (_: Throwable) { contactsCache },
                        try { mergeCallLogs(loadCallLog(ctx), loadSipLog(ctx)) } catch (_: Throwable) { callsCache },
                        try { loadSms(ctx) } catch (_: Throwable) { smsCache }
                    )
                }
                contactsCache = data.first
                callsCache = data.second
                smsCache = data.third
            } finally {
                dataLoading = false
            }
        }
    }

    private fun registerDataObservers() {
        try {
            contentResolver.registerContentObserver(ContactsContract.Contacts.CONTENT_URI, true, dataObserver)
            contentResolver.registerContentObserver(CallLog.Calls.CONTENT_URI, true, dataObserver)
            contentResolver.registerContentObserver(Telephony.Sms.CONTENT_URI, true, dataObserver)
        } catch (_: Exception) { }
    }

    /* SIP calls are stored in our own history, so a cleared keypad never loses the call. */
    fun logSipCall(number: String, name: String, incoming: Boolean, answered: Boolean, durationSec: Long) {
        appendSipLog(this, number, name, incoming, answered, durationSec)
        scheduleDataRefresh(80)
    }

    /* ---------- SIP reliability: engine runs in the foreground service ---------- */
    fun startKeepAliveService() {
        SipEngine.startService(this)
    }

    fun stopKeepAliveService() {
        try { stopService(Intent(this, SipKeepAliveService::class.java)) } catch (_: Exception) { }
    }

    fun pickProfilePhoto() {
        try { pickPhotoLauncher.launch("image/*") } catch (_: Exception) { errorMessage = "No photo picker is available on this device." }
    }

    fun clearProfilePhoto() {
        try { File(filesDir, "profile_photo.jpg").delete() } catch (_: Exception) { }
        profileTick++
    }

    /* ---------- Backup & restore (Google account or phone storage) ---------- */
    private fun callerxPrefs() = getSharedPreferences("callerx", Context.MODE_PRIVATE)

    fun googleBackupAccount(): String = callerxPrefs().getString("backup:googleAccount", "") ?: ""

    fun lastBackupLabel(): String {
        val dir = File(filesDir, "backups")
        val newest = try { dir.listFiles()?.filter { it.isFile }?.maxByOrNull { it.lastModified() } } catch (_: Exception) { null }
        if (newest == null) return "No backup yet"
        val when_ = android.text.format.DateFormat.getMediumDateFormat(this).format(Date(newest.lastModified())) +
            " " + android.text.format.DateFormat.getTimeFormat(this).format(Date(newest.lastModified()))
        return "Last backup: $when_ · ${newest.length() / 1024} KB"
    }

    /* Everything CallerX stores itself lives in one SharedPreferences file plus
       the profile photo, so the backup is a readable JSON snapshot of it. */
    /** Secrets are stored encrypted for this phone only, so a backup carries them in the clear
     *  (and is then encrypted with the backup password, if one is set) - or without them. */
    private fun backupSecretFree(key: String, raw: String, strip: Boolean): String {
        return try {
            when {
                key == "sip_accounts" -> {
                    val arr = JSONArray(raw)
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        o.put("pass", if (strip) "" else SecretBox.decrypt(o.optString("pass")))
                    }
                    arr.toString()
                }
                key.startsWith("portal:cfg:") -> {
                    val o = JSONObject(raw)
                    o.put("portalPass", if (strip) "" else SecretBox.decrypt(o.optString("portalPass")))
                    o.toString()
                }
                else -> raw
            }
        } catch (_: Exception) { raw }
    }

    private fun createBackupJson(stripSecrets: Boolean = false): String {
        val prefs = callerxPrefs()
        val root = JSONObject()
        root.put("app", "CallerX")
        root.put("created", System.currentTimeMillis())
        root.put("version", try { packageManager.getPackageInfo(packageName, 0).versionName } catch (_: Exception) { "" })
        val values = JSONObject()
        for (key in prefs.all.keys) {
            val raw = prefs.all[key] ?: continue
            if (stripSecrets && (key == "backup:password" || key == "applock:pin")) continue
            val entry = JSONObject()
            when (raw) {
                is Boolean -> { entry.put("t", "b"); entry.put("v", raw) }
                is Int -> { entry.put("t", "i"); entry.put("v", raw) }
                is Long -> { entry.put("t", "l"); entry.put("v", raw) }
                is Float -> { entry.put("t", "f"); entry.put("v", raw.toDouble()) }
                is String -> { entry.put("t", "s"); entry.put("v", backupSecretFree(key, raw, stripSecrets)) }
                is Set<*> -> { entry.put("t", "ss"); entry.put("v", JSONArray(raw.map { it.toString() })) }
                else -> continue
            }
            values.put(key, entry)
        }
        root.put("prefs", values)
        return root.toString(2)
    }

    /** Backup body for every write path: plain JSON, or AES-GCM when a password is set. */
    /** [publicCopy] is the file dropped into Downloads / shared storage: when no backup password is
     *  set it carries no SIP, portal or PIN secrets, so other apps cannot read them. */
    private fun encodeBackupForWrite(publicCopy: Boolean = false): String {
        val pw = callerxPrefs().getString("backup:password", "").orEmpty()
        if (pw.isBlank()) return createBackupJson(stripSecrets = publicCopy)
        return encryptPayload(createBackupJson(), pw)
    }

    /* Always keeps a local copy (used by Restore and by Android's own backup),
       and on Android 10+ also drops a readable file in Downloads/CallerX. */
    fun backupToPhoneStorage(silent: Boolean = false): Boolean {
        return try {
            val json = encodeBackupForWrite()
            val publicJson = encodeBackupForWrite(publicCopy = true)
            val stamp = android.text.format.DateFormat.format("yyyyMMdd-HHmm", Date()).toString()
            val name = "callerx-backup-$stamp.json"
            val dir = File(filesDir, "backups").apply { mkdirs() }
            File(dir, name).writeText(json)
            var publicPath = ""
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    val values = android.content.ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                        put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/CallerX")
                    }
                    val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        contentResolver.openOutputStream(uri, "wt")?.use { out -> out.write(publicJson.toByteArray()) }
                        publicPath = "Downloads/CallerX/$name"
                    }
                } catch (_: Exception) { }
            }
            if (publicPath.isBlank()) {
                try {
                    val ext = File(getExternalFilesDir(null) ?: filesDir, "CallerX").apply { mkdirs() }
                    File(ext, name).writeText(publicJson)
                    publicPath = ext.absolutePath
                } catch (_: Exception) { }
            }
            callerxPrefs().edit().putLong("backup:lastPhone", System.currentTimeMillis()).apply()
            if (!silent) {
                resumeTick++
                errorMessage = if (publicPath.isBlank()) "Backup saved inside the app: $name" else "Backup saved to $publicPath"
            }
            true
        } catch (e: Exception) {
            if (!silent) errorMessage = "Backup failed: ${e.message ?: "unknown error"}"
            false
        }
    }

    /* Silent weekly snapshot: keeps a fresh copy in phone storage even if the
       user never opens the backup screen. */
    private fun maybeAutoBackup() {
        try {
            val prefs = callerxPrefs()
            val last = prefs.getLong("backup:lastAuto", 0L)
            if (System.currentTimeMillis() - last < 7L * 24 * 3600 * 1000) return
            prefs.edit().putLong("backup:lastAuto", System.currentTimeMillis()).apply()
            lifecycleScope.launch(Dispatchers.IO) { try { backupToPhoneStorage(silent = true) } catch (_: Exception) { } }
        } catch (_: Exception) { }
    }

    fun pickRingtone() {
        val current = callerxPrefs().getString("setting:ringtone", "") ?: ""
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "CallerX ringtone")
            if (current.isNotBlank()) putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(current))
        }
        try { ringtonePicker.launch(intent) } catch (_: Exception) { errorMessage = "This phone has no ringtone picker." }
    }

    fun ringtoneLabel(): String {
        val stored = callerxPrefs().getString("setting:ringtone", "") ?: ""
        /* v1.5.91: the same ringtone rings for SIP and SIM, so say so instead of "Phone default". */
        if (stored.isBlank()) return lx("Phone default · SIP & SIM", "ফোনের ডিফল্ট · SIP ও SIM")
        return try {
            RingtoneManager.getRingtone(this, Uri.parse(stored))?.getTitle(this) ?: "Custom ringtone"
        } catch (_: Exception) { "Custom ringtone" }
    }

    fun exportBackupToCloud() {
        val stamp = android.text.format.DateFormat.format("yyyyMMdd-HHmm", Date()).toString()
        try {
            backupDocLauncher.launch("callerx-backup-$stamp.json")
        } catch (_: Exception) { errorMessage = "No cloud or file app is available to save the backup." }
    }

    fun chooseGoogleBackupAccount() {
        try {
            val intent = android.accounts.AccountManager.newChooseAccountIntent(
                null, null, arrayOf("com.google"), true,
                "Choose the Google account to back up your CallerX data", null, null, null
            )
            googleAccountPicker.launch(intent)
        } catch (e: Exception) {
            errorMessage = "This phone has no Google account picker. Use \"Backup to phone storage\" instead."
        }
    }

    /* Saves the same snapshot locally, remembers the chosen Google account and
       asks Android to include CallerX in the Google Drive backup of this phone. */
    private fun finishGoogleBackup(accountName: String) {
        try {
            val json = encodeBackupForWrite()
            val dir = File(filesDir, "backups").apply { mkdirs() }
            val stamp = android.text.format.DateFormat.format("yyyyMMdd-HHmm", Date()).toString()
            File(dir, "callerx-google-$stamp.json").writeText(json)
            callerxPrefs().edit()
                .putString("backup:googleAccount", accountName)
                .putLong("backup:lastGoogle", System.currentTimeMillis())
                .apply()
            try { android.app.backup.BackupManager(this).dataChanged() } catch (_: Exception) { }
            resumeTick++
            errorMessage = "Backup ready for $accountName.\n\nA copy is kept inside CallerX and Android will sync it with that Google account when Google backup is on (Settings → System → Backup)."
        } catch (e: Exception) {
            errorMessage = "Google backup failed: ${e.message ?: "unknown error"}"
        }
    }

    /** Applies a CallerX backup JSON document and returns how many keys were restored. */
    /** Which part of a backup a preference key belongs to (selective restore). */
    private fun backupGroupOf(key: String): String = when {
        key == "sip_accounts" || key == "sip_log" || key == "quality:log" -> "sip"
        key.startsWith("speed:") || key.startsWith("fav:") || key == "speeddial" -> "speed"
        key == "blocked" || key.startsWith("block:") -> "blocked"
        else -> "settings"
    }

    /** A backup copied to Downloads without a backup password has blank passwords: keep the ones already stored. */
    private fun mergeRestoredSecrets(key: String, value: String): String {
        return try {
            when {
                key == "sip_accounts" -> {
                    val existing = loadSipAccounts(this)
                    val arr = JSONArray(value)
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        if (o.optString("pass").isBlank()) {
                            existing.firstOrNull { it.user.equals(o.optString("user"), true) && it.domain.equals(o.optString("domain"), true) }
                                ?.let { o.put("pass", it.pass) }
                        }
                    }
                    arr.toString()
                }
                key.startsWith("portal:cfg:") -> {
                    val o = JSONObject(value)
                    if (o.optString("portalPass").isBlank()) {
                        val old = callerxPrefs().getString(key, null)
                        if (old != null) o.put("portalPass", JSONObject(old).optString("portalPass"))
                    }
                    o.toString()
                }
                else -> value
            }
        } catch (_: Exception) { value }
    }

    private fun applyBackupJson(json: String, only: Set<String>? = null): Int {
        val root = JSONObject(json)
        val values = root.optJSONObject("prefs") ?: JSONObject()
        val editor = callerxPrefs().edit()
        for (key in values.keys()) {
            if (only != null && backupGroupOf(key) !in only) continue
            val entry = values.optJSONObject(key) ?: continue
            when (entry.optString("t")) {
                "b" -> editor.putBoolean(key, entry.optBoolean("v"))
                "i" -> editor.putInt(key, entry.optInt("v"))
                "l" -> editor.putLong(key, entry.optLong("v"))
                "f" -> editor.putFloat(key, entry.optDouble("v").toFloat())
                "s" -> editor.putString(key, mergeRestoredSecrets(key, entry.optString("v")))
                "ss" -> {
                    val arr = entry.optJSONArray("v")
                    editor.putStringSet(key, if (arr != null) (0 until arr.length()).map { arr.optString(it) }.toSet() else emptySet())
                }
            }
        }
        editor.apply()
        /* a restored backup carries the SIP passwords in the clear: store them encrypted again */
        try { saveSipAccounts(this, loadSipAccounts(this)) } catch (_: Exception) { }
        return values.length()
    }

    fun restoreFromBackup(): Boolean {
        return try {
            val dir = File(filesDir, "backups")
            val newest = dir.listFiles()?.filter { it.extension == "json" }?.maxByOrNull { it.lastModified() }
                ?: run { errorMessage = "No backup file found on this phone yet."; return false }
            restoreBackupText(newest.readText())
        } catch (e: Exception) {
            errorMessage = "Restore failed: ${e.message ?: "the file is damaged"}"
            false
        }
    }

    /* ---------- Folder-based automatic backup & restore ---------- */
    private fun folderDocument(): androidx.documentfile.provider.DocumentFile? {
        val stored = callerxPrefs().getString("backup:folder", "") ?: ""
        if (stored.isBlank()) return null
        return try {
            androidx.documentfile.provider.DocumentFile.fromTreeUri(this, Uri.parse(stored))
        } catch (_: Exception) { null }
    }

    fun autoBackupFolderLabel(): String {
        val stored = callerxPrefs().getString("backup:folder", "") ?: ""
        if (stored.isBlank()) return "Not set · tap to pick Google Drive or phone storage"
        val last = callerxPrefs().getLong("backup:lastFolder", 0L)
        val when_ = if (last <= 0L) "no backup yet" else android.text.format.DateFormat.getMediumDateFormat(this).format(Date(last))
        val snapshots = backupSnapshotCount()
        return "Last auto backup: $when_ · $snapshots snapshot${if (snapshots == 1) "" else "s"} kept"
    }

    /** Dated snapshots kept in the chosen folder (latest 7 are retained). */
    fun backupSnapshotCount(): Int = try {
        folderDocument()?.listFiles()?.count { (it.name ?: "").startsWith("callerx-autobackup-") && it.name != "callerx-autobackup.json" } ?: 0
    } catch (_: Exception) { 0 }

    fun chooseBackupFolder() {
        try { backupFolderLauncher.launch(null) } catch (_: Exception) { errorMessage = "This phone has no folder picker." }
    }

    /** Writes callerx-autobackup.json into the chosen folder (seen by Drive, Dropbox, storage). */
    fun autoBackupToChosenFolder(): Boolean {
        val doc = folderDocument() ?: return false
        return try {
            val json = encodeBackupForWrite()
            /* 1) the "latest" file used by automatic restore, 2) a dated snapshot */
            val latest = doc.findFile("callerx-autobackup.json") ?: doc.createFile("application/json", "callerx-autobackup.json")
            latest?.let { contentResolver.openOutputStream(it.uri, "wt")?.use { out -> out.write(json.toByteArray()) } }
            val stamp = android.text.format.DateFormat.format("yyyyMMdd-HHmmss", Date()).toString()
            val datedName = "callerx-autobackup-$stamp.json"
            val dated = doc.createFile("application/json", datedName)
            dated?.let { contentResolver.openOutputStream(it.uri, "wt")?.use { out -> out.write(json.toByteArray()) } }
            /* keep only the newest 7 dated snapshots so Drive never fills up */
            try {
                doc.listFiles()
                    .filter { (it.name ?: "").startsWith("callerx-autobackup-") && it.name != latest?.name }
                    .sortedByDescending { it.lastModified() }
                    .drop(7)
                    .forEach { old -> try { old.delete() } catch (_: Exception) { } }
            } catch (_: Exception) { }
            callerxPrefs().edit().putLong("backup:lastFolder", System.currentTimeMillis()).apply()
            if (CloudSyncHelper.autoSyncEnabled(this)) {
                try { CloudSyncHelper.syncNow(this) } catch (_: Exception) { }
            }
            resumeTick++
            true
        } catch (e: Exception) {
            errorMessage = "Auto backup failed: ${e.message ?: "the folder is not writable"}"
            false
        }
    }

    /** Restores callerx-autobackup.json from the chosen folder if it exists. */
    fun restoreFromChosenFolder(silent: Boolean): Boolean {
        val doc = folderDocument() ?: return false
        return try {
            val file = doc.findFile("callerx-autobackup.json") ?: return false
            val text = contentResolver.openInputStream(file.uri)?.use { it.readBytes().decodeToString() } ?: return false
            if (silent && isEncryptedBackup(text) && (callerxPrefs().getString("backup:password", "") ?: "").isBlank()) return false
            val ok = restoreBackupText(text)
            if (!silent && ok) errorMessage = "Restored your settings from callerx-autobackup.json — SIP accounts, speed dials and blocked numbers are back."
            ok
        } catch (e: Exception) {
            if (!silent) errorMessage = "Restore failed: ${e.message ?: "the backup file is damaged"}"
            false
        }
    }

    /* Runs on every start: refresh the snapshot at most once every 6 hours. */
    private fun maybeFolderAutoBackup() {
        try {
            val last = callerxPrefs().getLong("backup:lastFolder", 0L)
            if (System.currentTimeMillis() - last < 10L * 60 * 1000) return
            if (folderDocument() == null) return
            lifecycleScope.launch(Dispatchers.IO) { try { autoBackupToChosenFolder() } catch (_: Exception) { } }
        } catch (_: Exception) { }
    }

    /* ---------- Recordings (item: call recording player) ---------- */
    fun recordingFiles(): List<File> {
        val dir = File(filesDir, "recordings")
        return try { dir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() } ?: emptyList() } catch (_: Exception) { emptyList() }
    }

    fun shareRecording(file: File) {
        try {
            val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.files", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/x-matroska"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Share recording"))
        } catch (e: Exception) { errorMessage = "Could not share the recording: ${e.message}" }
    }

    fun deleteRecording(file: File): Boolean = try {
        val ok = file.delete()
        if (ok) { resumeTick++; errorMessage = "Recording deleted." }
        ok
    } catch (_: Exception) { false }

    /* ---------- Crash log (no third-party service needed) ---------- */
    fun hasCrashLog(): Boolean = try { File(filesDir, "crash-log.txt").let { it.exists() && it.length() > 0 } } catch (_: Exception) { false }

    fun shareCrashLog() {
        try {
            val file = File(filesDir, "crash-log.txt")
            if (!file.exists()) { errorMessage = "No crash log yet — CallerX has not crashed on this install."; return }
            val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.files", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "CallerX crash log")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Share crash log"))
        } catch (e: Exception) { errorMessage = "Could not share the crash log: ${e.message}" }
    }

    fun clearCrashLog() { try { File(filesDir, "crash-log.txt").delete() } catch (_: Exception) { }; resumeTick++ }

    /* ---------- Backup password (AES-GCM) ---------- */
    fun backupPasswordSet(): Boolean = (callerxPrefs().getString("backup:password", "") ?: "").isNotBlank()

    fun setBackupPassword(password: String) {
        callerxPrefs().edit().putString("backup:password", password).apply()
        resumeTick++
        errorMessage = if (password.isBlank()) "Backup password removed — new backups are plain JSON."
        else "Backup password set — new backups are encrypted with AES-256-GCM."
    }

    /** Restores a backup document, decrypting it first when it was encrypted. */
    fun restoreBackupText(text: String, password: String = "", only: Set<String>? = null): Boolean {
        return try {
            val json = if (isEncryptedBackup(text)) {
                val pw = password.ifBlank { callerxPrefs().getString("backup:password", "").orEmpty() }
                if (pw.isBlank()) { errorMessage = "This backup is password-protected. Type its password to restore it."; return false }
                decryptPayload(text, pw)
            } else text
            val count = applyBackupJson(json, only)
            SipEngine.applyAccounts(this)
            resumeTick++
            val scope = if (only == null) "settings" else "settings (${only.joinToString(", ")})"
            errorMessage = "Restored $count $scope" + if (isEncryptedBackup(text)) " from the encrypted backup." else "."
            count > 0
        } catch (e: Exception) {
            errorMessage = "Restore failed: ${e.message ?: "wrong password or damaged file"}"
            false
        }
    }

    /** Selective restore: newest backup, only the chosen groups ("sip", "speed", "blocked", "settings"). */
    fun restoreSelected(groups: Set<String>): Boolean {
        val text = latestBackupText()
        if (text == null) { errorMessage = "No backup file found on this phone yet."; return false }
        return restoreBackupText(text, only = groups)
    }

    /** Newest local backup text (plain or encrypted), used by the "Restore" button. */
    fun latestBackupText(): String? = try {
        val dir = File(filesDir, "backups")
        dir.listFiles()?.filter { it.isFile && (it.extension == "json" || it.name.endsWith(".txt")) }?.maxByOrNull { it.lastModified() }?.readText()
    } catch (_: Exception) { null }

    /** PBX park / pickup codes as (label, code) pairs for the in-call sheet. */
    fun pbxCodes(): List<Pair<String, String>> {
        val park = callerxPrefs().getString("pbx:park", "*0").orEmpty().trim()
        val pickup = callerxPrefs().getString("pbx:pickup", "*8").orEmpty().trim()
        return buildList {
            if (park.isNotBlank()) add("Park" to park)
            if (pickup.isNotBlank()) add("Pickup" to pickup)
        }
    }

    /* ---------- Call screening ---------- */
    fun screeningEnabled(): Boolean = callerxPrefs().getBoolean("setting:screening", true)

    fun setScreening(enabled: Boolean) {
        callerxPrefs().edit().putBoolean("setting:screening", enabled).apply()
        resumeTick++
        if (enabled) errorMessage = "Blocked numbers are now rejected before the phone rings (needs the call-screening role)."
    }

    /* ---------- Widget / Quick Settings tile entry points ---------- */
    fun dialSpeedSlot(slot: Int) {
        val num = callerxPrefs().getString("speed:$slot", "").orEmpty()
        if (num.isBlank()) {
            widgetRequest = "dialer"
            errorMessage = "No speed dial on $slot yet. Long-press a recent call's ⋮ menu to set one."
            return
        }
        /* goes through the same route logic as a normal tap (SIP, SIM 1 or SIM 2, per-contact default),
           instead of always forcing SIM 1 */
        widgetRequest = "call:$num|$num"
    }

    /** Deletes every call-log row of one number (grouped rows in the Calls tab). */
    fun deleteCallLogNumber(number: String) {
        val targetCanon = canonicalDigits(number)
        lifecycleScope.launch {
            val sipRemoved = withContext(Dispatchers.IO) {
                var count = 0
                try {
                    val arr = JSONArray(prefs().getString("sip_log", "[]") ?: "[]")
                    val kept = JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val rowNum = o.optString("number")
                        val sameNumber = if (targetCanon.isNotBlank()) canonicalDigits(rowNum) == targetCanon else rowNum == number
                        if (sameNumber) count++ else kept.put(o)
                    }
                    if (count > 0) prefs().edit().putString("sip_log", kept.toString()).apply()
                } catch (_: Throwable) { }
                count
            }
            val hasPerm = ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.WRITE_CALL_LOG) == PackageManager.PERMISSION_GRANTED
            if (!hasPerm) {
                if (sipRemoved > 0) {
                    callsCache = callsCache.filterNot {
                        if (targetCanon.isNotBlank()) canonicalDigits(it.number) == targetCanon else it.number == number
                    }
                    Toast.makeText(this@MainActivity, "Deleted $sipRemoved SIP calls", Toast.LENGTH_SHORT).show()
                    scheduleDataRefresh(120)
                } else {
                    pendingDeleteNumber = number
                    try { runtimePermissionLauncher.launch(arrayOf(Manifest.permission.WRITE_CALL_LOG)) }
                    catch (_: Throwable) { openAppPermissionSettings() }
                }
                return@launch
            }
            val sysResult = withContext(Dispatchers.IO) {
                try {
                    if (number.isBlank()) {
                        contentResolver.delete(CallLog.Calls.CONTENT_URI, "${CallLog.Calls.NUMBER} IS NULL OR ${CallLog.Calls.NUMBER}=?", arrayOf("")) to null
                    } else {
                        contentResolver.delete(CallLog.Calls.CONTENT_URI, "${CallLog.Calls.NUMBER}=?", arrayOf(number)) to null
                    }
                } catch (t: Throwable) {
                    0 to (t.message ?: "permission or system restriction")
                }
            }
            val totalRemoved = sipRemoved + sysResult.first
            if (sysResult.second != null && totalRemoved == 0) {
                errorMessage = "Could not delete the calls: ${sysResult.second}"
            } else {
                callsCache = callsCache.filterNot {
                    if (targetCanon.isNotBlank()) canonicalDigits(it.number) == targetCanon else it.number == number
                }
                Toast.makeText(
                    this@MainActivity,
                    if (totalRemoved > 0) "Deleted $totalRemoved calls with this number" else "Nothing to delete",
                    Toast.LENGTH_SHORT
                ).show()
            }
            scheduleDataRefresh(150)
        }
    }

    fun requestSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            runtimePermissionLauncher.launch(arrayOf(Manifest.permission.READ_SMS))
        }
    }

    fun markAllSmsRead() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) { errorMessage = "Grant SMS access first."; return }
        lifecycleScope.launch {
            /* a content-provider update: off the UI thread, and any provider failure is reported instead of crashing */
            val msg = withContext(Dispatchers.IO) {
                try {
                    val values = android.content.ContentValues().apply { put(Telephony.Sms.READ, 1) }
                    val changed = contentResolver.update(Telephony.Sms.Inbox.CONTENT_URI, values, "${Telephony.Sms.READ}=0", null)
                    if (changed > 0) "Marked $changed messages as read." else "There are no unread SMS messages."
                } catch (_: SecurityException) {
                    "Android allows marking SMS as read only for the default SMS app. Set CallerX as your default SMS app to use this."
                } catch (_: Exception) { "Could not update the SMS messages." }
            }
            errorMessage = msg
            resumeTick++
        }
    }

    fun openAppPermissionSettings() {
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (_: Exception) { }
        }
    }

    fun missingStartupPermissions(): List<String> {
        /* Keep READ_SMS out of the startup batch: on Android 13+ sideloaded APKs,
           bundling restricted SMS permission with core permissions can prevent the
           system permission popups from appearing. SMS is requested separately in Messages. */
        val permissions = mutableListOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.RECORD_AUDIO
        )
        if (Build.VERSION.SDK_INT >= 33) permissions += Manifest.permission.POST_NOTIFICATIONS
        if (Build.VERSION.SDK_INT >= 31) permissions += Manifest.permission.BLUETOOTH_CONNECT
        return permissions.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
    }

    fun requestStartupPermissions() {
        val missing = missingStartupPermissions()
        if (missing.isEmpty()) {
            refreshData()
            return
        }
        permissionRequestedAt = System.currentTimeMillis()
        try {
            runtimePermissionLauncher.launch(missing.toTypedArray())
        } catch (_: Exception) {
            try {
                ActivityCompat.requestPermissions(this, missing.toTypedArray(), 4712)
            } catch (_: Exception) { }
        }
    }

    fun requestStartupPermissionsDeferred() {
        mainHandler.postDelayed({ requestStartupPermissions() }, 180L)
    }

    /* Clear the system call history (Google-Dialer style "Clear history"). */
    fun clearCallHistory() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                try { prefs().edit().putString("sip_log", "[]").apply() } catch (_: Throwable) { }
            }
            if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.WRITE_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
                try { runtimePermissionLauncher.launch(arrayOf(Manifest.permission.WRITE_CALL_LOG)) }
                catch (_: Throwable) { openAppPermissionSettings() }
                scheduleDataRefresh(120)
                return@launch
            }
            val err = withContext(Dispatchers.IO) {
                try { contentResolver.delete(CallLog.Calls.CONTENT_URI, null, null); null }
                catch (t: Throwable) { t.message ?: "permission or system restriction" }
            }
            if (err != null) {
                errorMessage = "Could not clear call history: $err"
            } else {
                callsCache = emptyList()
                errorMessage = "Call history cleared."
            }
            scheduleDataRefresh(120)
        }
    }

    fun isDefaultDialer(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_DIALER)
        else (getSystemService(TELECOM_SERVICE) as TelecomManager).defaultDialerPackage == packageName
    }

    fun requestDefaultDialer() {
        /* Nothing in here may crash the app: some OEM builds hand back an intent that cannot
           be resolved (ActivityNotFoundException), or the role intent throws outright. Every
           failure falls back to the system "Default apps" screen. */
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roles = getSystemService(RoleManager::class.java)
                if (roles == null) { openDefaultAppsSettings(); return }
                if (!roles.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                    errorMessage = "This Android device does not offer the dialer role to CallerX. Open the system default-app settings and pick CallerX as the Phone app."
                    openDefaultAppsSettings()
                    return
                }
                if (roles.isRoleHeld(RoleManager.ROLE_DIALER)) {
                    errorMessage = "CallerX is already your default dialer."
                    return
                }
                val request = roles.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                try {
                    defaultDialerLauncher.launch(request)
                } catch (_: Throwable) {
                    openDefaultAppsSettings()
                }
            } else {
                @Suppress("DEPRECATION")
                val change = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER)
                    .putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
                try {
                    defaultDialerLauncher.launch(change)
                } catch (_: Throwable) {
                    openDefaultAppsSettings()
                }
            }
        } catch (t: Throwable) {
            errorMessage = "Could not open the default-app screen: ${t.message ?: "unknown error"}"
            openDefaultAppsSettings()
        }
    }

    /** System screens that let the user pick the default phone app. */
    fun openDefaultAppsSettings() {
        val targets = listOf(
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (i in targets) {
            try { startActivity(i); return } catch (_: Throwable) { }
        }
        errorMessage = "This phone does not let an app open its default-app settings. Open Android Settings → Apps → Default apps → Phone app and choose CallerX."
    }

    /**
     * Issue #66 helper: one plain-language report of everything Android needs before a SIM call
     * can be dialled from CallerX (dialer role, phone permissions, active SIMs, phone accounts).
     * Settings → Dialer & permissions → "SIM call check".
     */
    fun simCallDiagnostics(): String {
        val ok = "✔ "
        val bad = "✘ "
        val sb = StringBuilder()
        sb.appendLine(if (isDefaultDialer()) "${ok}Default Phone app: CallerX"
        else "${bad}Default Phone app: not CallerX — Android only lets the default phone app place SIM calls. Tap “Make CallerX the default dialer” below.")
        sb.appendLine(if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED)
            "${ok}Phone permission: granted" else "${bad}Phone permission: missing (Android Settings → CallerX → Permissions → Phone)")
        sb.appendLine(if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED)
            "${ok}Phone state permission: granted" else "${bad}Phone state permission: missing")
        val sims = try { simSlots() } catch (_: Throwable) { emptyList() }
        sb.appendLine(if (sims.isEmpty()) "${bad}No active SIM is visible to Android"
        else "${ok}SIM cards: " + sims.joinToString(", ") { "slot ${it.first + 1} (${it.second})" })
        val accounts = try {
            getSystemService(TelecomManager::class.java)?.callCapablePhoneAccounts.orEmpty().filter {
                getSystemService(TelecomManager::class.java)?.getPhoneAccount(it)?.hasCapabilities(PhoneAccount.CAPABILITY_SIM_SUBSCRIPTION) == true
            }.size
        } catch (_: Throwable) { 0 }
        sb.appendLine(if (accounts == 0) "${bad}Phone accounts: Android reported none — the SIM must be inserted and enabled"
        else "${ok}Phone accounts: $accounts SIM line(s) ready")
        sb.append(if (sims.isNotEmpty() && accounts > 0)
            "SIM calling should work. If a call still does not start, restart the phone once (some ROMs cache the dialer role)."
        else "Fix the ✘ lines above, then try the SIM call again.")
        return sb.toString().trim()
    }

    fun openPowerSettings() {
        try { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
        catch (_: Exception) { try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (_: Exception) { errorMessage = "Could not open battery settings." } }
    }

    /** OEM autostart screens: Xiaomi, Oppo/Realme, Vivo, Huawei, Letv, then the app details page. */
    fun openAutostartSettings() {
        val candidates = listOf(
            "com.miui.securitycenter/com.miui.permcenter.autostart.AutoStartManagementActivity",
            "com.coloros.safecenter/com.coloros.safecenter.permission.startup.StartupAppListActivity",
            "com.coloros.safecenter/com.coloros.safecenter.startupapp.StartupAppListActivity",
            "com.oppo.safe/com.oppo.safe.permission.startup.StartupAppListActivity",
            "com.vivo.permissionmanager/com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
            "com.iqoo.secure/com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity",
            "com.huawei.systemmanager/com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
            "com.letv.android.letvsafe/com.letv.android.letvsafe.AutobootManageActivity"
        )
        for (name in candidates) {
            try {
                val component = android.content.ComponentName.unflattenFromString(name) ?: continue
                startActivity(Intent().setComponent(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                errorMessage = "Turn on autostart / background start for CallerX on this screen."
                return
            } catch (_: Exception) { }
        }
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            errorMessage = "This phone keeps autostart in its own settings app. Look for Autostart / Startup manager for CallerX."
        } catch (_: Exception) { errorMessage = "Open the phone's settings and allow CallerX to start automatically." }
    }

    /**
     * "People call, the caller hears ringing, but nothing arrives": while the phone dozes, battery
     * optimisation freezes the SIP connection, the provider keeps ringing a registration that is no
     * longer reachable and the call never shows up here. Once there is an active SIP account the user
     * is asked, one time, to exempt CallerX (the same system dialog as Settings -> Power).
     */
    private fun maybePromptBatteryExemption() {
        val p = callerxPrefs()
        if (p.getBoolean("power:prompted", false)) return
        if (Build.VERSION.SDK_INT < 23 || batteryOptimizationIgnored()) return
        if (!loadSipAccounts(this).any { it.enabled }) return
        if (SipEngine.callActive) return
        p.edit().putBoolean("power:prompted", true).apply()
        mainHandler.postDelayed({
            try {
                errorMessage = lx("Allow CallerX to run in the background so incoming SIP calls always ring.", "ইনকামিং SIP কল সবসময় বাজার জন্য CallerX-কে ব্যাকগ্রাউন্ডে চলতে দিন।")
                requestIgnoreBatteryOptimization()
            } catch (_: Exception) { }
        }, 2500L)
    }

    fun batteryOptimizationIgnored(): Boolean = try {
        val pm = getSystemService(PowerManager::class.java)
        pm?.isIgnoringBatteryOptimizations(packageName) ?: false
    } catch (_: Exception) { false }

    /** The system dialog that exempts CallerX from battery optimisation (no Play policy issue: user initiated). */
    fun requestIgnoreBatteryOptimization() {
        if (batteryOptimizationIgnored()) { openPowerSettings(); return }
        try {
            @Suppress("BatteryLife")
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
        } catch (_: Exception) { openPowerSettings() }
    }

    /** Tears the SIP core down and registers again — fixes a stuck "Registering…" state. */
    fun forceReregister() {
        try {
            SipEngine.applyAccounts(this)
            errorMessage = "Re-registering your SIP accounts…"
        } catch (e: Exception) { errorMessage = "Could not re-register: ${e.message}" }
    }

    fun openNotificationSettings() {
        try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
            startActivity(intent)
        } catch (_: Exception) { errorMessage = "Could not open notification settings." }
    }

    fun openSystemContactEdit(number: String) {
        try {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
            contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup.LOOKUP_KEY), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val lookup = c.getString(0)
                    startActivity(Intent(Intent.ACTION_EDIT, Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_LOOKUP_URI, lookup)))
                    return
                }
            }
            errorMessage = "This number is not saved in device contacts, so it can't be edited."
        } catch (e: Exception) { errorMessage = "Could not open the contact editor: ${e.message}" }
    }

    fun openSmsWithText(number: String, text: String) {
        try {
            val i = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number")).putExtra("sms_body", text)
            startActivity(i)
        } catch (_: Exception) { errorMessage = "No SMS app is available on this device." }
    }

    fun shareContact(name: String, number: String) {
        try {
            val vcf = "BEGIN:VCARD\nVERSION:3.0\nFN:" + name + "\nTEL;TYPE=CELL:" + number + "\nEND:VCARD"
            val send = Intent(Intent.ACTION_SEND).setType("text/x-vcard").putExtra(Intent.EXTRA_TEXT, vcf)
            startActivity(Intent.createChooser(send, "Share contact"))
        } catch (_: Exception) { errorMessage = "Nothing on this phone can share contacts." }
    }

    /* Removes one row from the system call log (swipe left on a recent call). */
    /** Contact photo for the full-screen caller ID (empty when the number is unknown). */
    fun photoForNumber(number: String): String {
        val key = canonicalDigits(number)
        if (key.isBlank()) return ""
        return try { contactsCache.firstOrNull { canonicalDigits(it.number) == key }?.photoUri.orEmpty() } catch (_: Exception) { "" }
    }

    /** Last few distinct numbers, used as quick-pick chips in the transfer sheet. */
    fun recentNumbers(limit: Int = 6): List<Pair<String, String>> {
        val out = LinkedHashMap<String, Pair<String, String>>()
        try {
            callsCache.forEach { p ->
                val key = canonicalDigits(p.number)
                if (key.isNotBlank() && !out.containsKey(key) && out.size < limit) out[key] = p.name.ifBlank { p.number } to p.number
            }
        } catch (_: Exception) { }
        return out.values.map { it }
    }

    fun deleteCallLogEntry(number: String, ts: Long) {
        val targetCanon = canonicalDigits(number)
        lifecycleScope.launch {
            val sipRemoved = withContext(Dispatchers.IO) {
                var count = 0
                try {
                    val arr = JSONArray(prefs().getString("sip_log", "[]") ?: "[]")
                    val kept = JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val rowTs = o.optLong("ts", 0L)
                        val rowNum = o.optString("number")
                        val sameNum = if (targetCanon.isNotBlank()) canonicalDigits(rowNum) == targetCanon else rowNum == number
                        if (sameNum && rowTs == ts) count++ else kept.put(o)
                    }
                    if (count > 0) prefs().edit().putString("sip_log", kept.toString()).apply()
                } catch (_: Throwable) { }
                count
            }
            if (sipRemoved > 0) {
                callsCache = callsCache.filterNot { it.ts == ts && (if (targetCanon.isNotBlank()) canonicalDigits(it.number) == targetCanon else it.number == number) }
                Toast.makeText(this@MainActivity, lx("Call removed from history", "কল ইতিহাস থেকে মুছে ফেলা হয়েছে"), Toast.LENGTH_SHORT).show()
                scheduleDataRefresh(150)
                return@launch
            }
            if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.WRITE_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
                pendingDeleteEntry = number to ts
                try { runtimePermissionLauncher.launch(arrayOf(Manifest.permission.WRITE_CALL_LOG)) }
                catch (_: Throwable) { openAppPermissionSettings() }
                return@launch
            }
            val sysResult = withContext(Dispatchers.IO) {
                try {
                    var removed = if (number.isNotBlank()) {
                        contentResolver.delete(CallLog.Calls.CONTENT_URI, "${CallLog.Calls.NUMBER}=? AND ${CallLog.Calls.DATE}=?", arrayOf(number, ts.toString()))
                    } else 0
                    if (removed == 0 && ts > 0L) {
                        removed = contentResolver.delete(CallLog.Calls.CONTENT_URI, "${CallLog.Calls.DATE}=?", arrayOf(ts.toString()))
                    }
                    removed to null
                } catch (t: Throwable) {
                    0 to (t.message ?: "permission or system restriction")
                }
            }
            if (sysResult.second != null && sysResult.first == 0) {
                errorMessage = "Could not delete the call: ${sysResult.second}"
            } else if (sysResult.first > 0) {
                callsCache = callsCache.filterNot { it.ts == ts && (if (targetCanon.isNotBlank()) canonicalDigits(it.number) == targetCanon else it.number == number) }
                Toast.makeText(this@MainActivity, lx("Call removed from history", "কল ইতিহাস থেকে মুছে ফেলা হয়েছে"), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@MainActivity, lx("Could not find that call entry", "কল এন্ট্রিটি পাওয়া যায়নি"), Toast.LENGTH_SHORT).show()
            }
            scheduleDataRefresh(150)
        }
    }

    fun openSms(number: String) {
        try { startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number"))) } catch (_: Exception) { errorMessage = "No SMS app is available on this device." }
    }

    /* ---------- SIM info ---------- */
    fun simSlots(): List<Triple<Int, String, String>> {
        return try {
            val subs = getSystemService(SubscriptionManager::class.java)?.activeSubscriptionInfoList.orEmpty()
            subs.sortedBy { it.simSlotIndex }.map {
                val carrier = try { it.carrierName?.toString().orEmpty() } catch (_: Exception) { "" }
                val line = try { it.number.orEmpty() } catch (_: Exception) { "" }
                Triple(it.simSlotIndex, carrier.ifBlank { "SIM ${it.simSlotIndex + 1}" }, line)
            }
        } catch (_: Exception) { emptyList() }
    }
    fun simShown(slot: Int) = prefs().getBoolean("setting:SIM ${slot + 1}", true)

    /* ---------- Blocked numbers ---------- */
    fun blockedNumbers(): List<String> = loadBlockedNumbers(this)
    fun setBlocked(number: String, blocked: Boolean) {
        val list = blockedNumbers().toMutableList()
        val norm = number.filter { it.isDigit() || it == '+' }
        if (blocked && !list.contains(norm)) list.add(norm)
        if (!blocked) list.removeAll { it == number || it == norm || (!it.contains('*') && canonicalDigits(it) == canonicalDigits(norm)) }
        prefs().edit().putString("blocked", JSONArray(list.toList()).toString()).apply()
        resumeTick++
    }
    fun isBlockedNumber(number: String): Boolean = isBlockedNumber(this, number)

    /** Writes every blocked entry to callerx-blocked.txt and opens the share sheet. */
    fun exportBlockedList() {
        val list = blockedNumbers()
        if (list.isEmpty()) { errorMessage = "The blocked list is empty — nothing to export."; return }
        try {
            val file = File(filesDir, "callerx-blocked.txt")
            file.writeText(list.joinToString("\n") + "\n")
            val uri = androidx.core.content.FileProvider.getUriForFile(this, "com.callerx.app.files", file)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "CallerX blocked numbers (${list.size})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(share, "Export blocked numbers"))
            errorMessage = "Exported ${list.size} blocked numbers."
        } catch (e: Exception) {
            errorMessage = "Could not export the blocked list: ${e.message}"
        }
    }

    fun pickBlockListFile() {
        blockImportLauncher.launch(arrayOf("text/*", "application/csv", "application/octet-stream"))
    }

    /** Imports one number or wildcard per line (CSV commas and spaces also work). */
    fun importBlockedList(uri: Uri) {
        try {
            val text = contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() } ?: return
            val merged = blockedNumbers().toMutableSet()
            val parts = text.split('\n', ',', ';')
            var added = 0
            parts.forEach { raw ->
                val entry = raw.trim().removePrefix("+")
                if (entry.isBlank()) return@forEach
                val clean = if (entry.contains('*')) entry.filterIndexed { i, ch -> ch.isDigit() || (ch == '*' && i == entry.length - 1) } else entry.filter { it.isDigit() }
                if (clean.isBlank()) return@forEach
                if (merged.add(clean)) added++
            }
            prefs().edit().putString("blocked", JSONArray(merged.toList()).toString()).apply()
            resumeTick++
            errorMessage = "Imported $added numbers (${merged.size} blocked in total)."
        } catch (e: Exception) {
            errorMessage = "Import failed: ${e.message ?: "unknown file"}"
        }
    }

    /* ---------- Call routing defaults ---------- */
    fun routeAvailable(route: String): Boolean = when {
        route == "SIP" -> accountsList().any { it.enabled && it.user.isNotBlank() && it.domain.isNotBlank() }
        route.startsWith("SIP#") -> {
            val idx = route.removePrefix("SIP#").toIntOrNull()
            val list = accountsList()
            val acc = if (idx != null && idx in list.indices) list[idx] else null
            acc != null && acc.enabled && acc.user.isNotBlank() && acc.domain.isNotBlank()
        }
        route == "SIM 1" -> simShown(0) && simSlots().any { it.first == 0 }
        route == "SIM 2" -> simShown(1) && simSlots().any { it.first == 1 }
        else -> false
    }
    fun routeFor(number: String): String? {
        val p = prefs()
        defaultRouteFor(number)?.let { return it }
        resolveSmartRoute(number, RoutingRuleStore.all(this))?.takeIf { routeAvailable(it) }?.let { return it }
        if (!p.getBoolean("setting:Ask before each call", false)) {
            p.getString("route:default", null)?.takeIf { routeAvailable(it) }?.let { return it }
        }
        return null
    }
    fun defaultRoute(): String = prefs().getString("route:default", "") ?: ""

    /** Only the per-number default (no smart rules) - matches both raw and canonical digits. */
    fun defaultRouteFor(number: String): String? {
        val p = prefs()
        val canon = canonicalDigits(number)
        if (canon.isNotBlank()) {
            p.getString("route:$canon", null)?.takeIf { routeAvailable(it) }?.let { return it }
        }
        return p.getString("route:$number", null)?.takeIf { routeAvailable(it) }
    }

    /** Carrier names for SIM 1 / SIM 2, in slot order. */
    fun simOperators(): List<String> {
        val out = ArrayList<String>()
        try {
            simSlots().forEach { t -> out.add(t.second) }
        } catch (_: Exception) { }
        return out
    }
    fun setDefaultRoute(number: String?, route: String) {
        val e = prefs().edit()
        if (number == null) {
            e.putString("route:default", route)
        } else {
            val canon = canonicalDigits(number)
            if (canon.isNotBlank()) e.putString("route:$canon", route)
            e.putString("route:$number", route)
        }
        e.apply()
        resumeTick++
    }
    fun clearContactRoute(number: String) {
        val e = prefs().edit().remove("route:$number")
        val canon = canonicalDigits(number)
        if (canon.isNotBlank()) e.remove("route:$canon")
        e.apply()
        resumeTick++
    }
    fun clearDefaultRoute() { prefs().edit().remove("route:default").apply(); resumeTick++ }

    /* ---------- SIP accounts store ---------- */
    fun accountsList(): List<SipAccount> = loadSipAccounts(this)
    private fun saveAccounts(list: List<SipAccount>) {
        saveSipAccounts(this, list)
        accountsTick++
    }
    fun upsertAccount(entry: SipAccount, editIndex: Int) {
        val list = accountsList().toMutableList()
        /* v1.5.102 — clean up whatever was pasted into the form (sip: prefix, host:port,
           user@host, portal URL) so the account registers first time. */
        val normalized = normalizeSipAccount(entry)
        if (editIndex in list.indices) list[editIndex] = normalized else { list.add(normalized); }
        if (normalized.isDefault || list.size == 1) {
            val idx = if (editIndex in list.indices) editIndex else list.size - 1
            for (i in list.indices) list[i] = list[i].copy(isDefault = i == idx)
        } else if (list.none { it.isDefault }) {
            list[0] = list[0].copy(isDefault = true)   // un-ticking "default" must never leave no default line
        }
        saveAccounts(list)
        SipEngine.clearRememberedDialFormat(SipPortalStore.accountKey(normalized.user, normalized.domain))
        applyAccounts()
        /* "Auto" (or a brand-new account): let the engine find UDP/TCP/TLS for the user. */
        if (normalized.transport.isBlank() || normalized.transport.equals("AUTO", true)) {
            SipEngine.startAccountAutoTune(SipPortalStore.accountKey(normalized.user, normalized.domain))
        }
    }
    fun removeAccount(index: Int) {
        val list = accountsList().toMutableList()
        if (index !in list.indices) return
        val removed = list.removeAt(index)
        SipPortalStore.clear(this, SipPortalStore.accountKey(removed.user, removed.domain))
        if (list.isNotEmpty() && list.none { it.isDefault }) list[0] = list[0].copy(isDefault = true)
        saveAccounts(list)
        applyAccounts()
    }
    fun setAccountEnabled(index: Int, enabled: Boolean) {
        val list = accountsList().toMutableList()
        if (index !in list.indices) return
        list[index] = list[index].copy(enabled = enabled)
        saveAccounts(list)
        applyAccounts()
    }
    fun setDefaultAccount(index: Int) {
        val list = accountsList().toMutableList()
        if (index !in list.indices) return
        for (i in list.indices) {
            list[i] = list[i].copy(
                isDefault = i == index,
                enabled = if (i == index) true else list[i].enabled
            )
        }
        saveAccounts(list)
        applyAccounts()
        refreshSipBalance(list[index], force = false)
    }
    fun applyAccounts() {
        SipEngine.applyAccounts(this)
    }
    /** Settings → SIP network: save + apply STUN/ICE/TCP and re-register every account. */
    fun applyNetworkSettings() {
        SipEngine.applyNetworkSettings()
        accountsTick++
    }
    fun refreshSipRegistrations() {
        SipEngine.refreshNow()
    }

    /* ---------- Cellular calls ---------- */
    /* Issue #66 ("SIP calls work but SIM calls do not"). A cellular call placed through
       TelecomManager only works while CallerX is the phone app: without the dialer role
       `placeCall()` either throws a SecurityException or the system silently ignores the
       EXTRA_PHONE_ACCOUNT_HANDLE, so the user saw nothing happen at all. There are now three
       layers, and the user is told what to do instead of being left with a dead button:
         1. plain placeCall()  -> works when CallerX holds the dialer role
         2. ACTION_CALL with a SIM-choosing bundle -> works as the only/best dialer
         3. hand the dialled number to the system dialer (or the SIM chooser) -> always works  */
    /** SIM slots that can place a call (Add-call panel). Falls back to the first SIM. */
    fun activeSimSlots(): List<Int> {
        val slots = try {
            getSystemService(SubscriptionManager::class.java)?.activeSubscriptionInfoList.orEmpty()
                .filter { it.simSlotIndex >= 0 }
                .map { it.simSlotIndex }
                .distinct()
                .sorted()
        } catch (_: Throwable) { emptyList() }
        return slots.ifEmpty { listOf(0) }
    }

    /** The SIM the live cellular call is running on ("SIM 2" -> slot 1). */
    fun currentSimSlot(): Int = try {
        (TelecomCallBridge.source.substringAfter("SIM ", "").trim().toIntOrNull() ?: 1) - 1
    } catch (_: Throwable) { 0 }

    /**
     * v1.5.91 — "Add call" on a cellular call. Telecom keeps the connected call and parks it
     * on hold by itself while this second number dials, which is what makes Swap / Merge work
     * afterwards. Nothing of the running call (timer, mute, speaker) is reset here.
     */
    fun startSecondCellCall(number: String, simSlot: Int): Boolean {
        val cleaned = number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (cleaned.isBlank()) { errorMessage = "Enter a number for the second call."; return false }
        val ok = try { placeCellCall(cleaned, if (simSlot < 0) currentSimSlot() else simSlot) } catch (_: Throwable) { false }
        if (!ok) errorMessage = "The second call could not be started."
        return ok
    }

    fun startCellCall(number: String, simSlot: Int) {
        activeCallSource = "SIM ${simSlot + 1}"
        val cleaned = number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (cleaned.isBlank()) { errorMessage = "Enter a phone number first."; return }
        callConnected = false
        callStartedAt = 0L
        muted = false
        speaker = false
        recording = false
        videoActive = false
        activeNumber = cleaned
        val needed = arrayOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE)
        val missing = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            pendingCellNumber = cleaned; pendingCellSlot = simSlot
            try { runtimePermissionLauncher.launch(missing.toTypedArray()) }
            catch (_: Throwable) { cellPermission.launch(Manifest.permission.CALL_PHONE) }
            return
        }
        placeCellCall(cleaned, simSlot)
    }

    /**
     * Dispatches a SIM call and reports exactly why it could not start.
     * [avoidSlot] is used by the retry path so a second attempt never picks the same SIM twice.
     */
    fun placeCellCall(number: String, simSlot: Int, allowFallback: Boolean = true, avoidSlot: Int = -1): Boolean {
        val uri = Uri.fromParts("tel", number, null)
        val wantSlot = if (simSlot == avoidSlot) -1 else simSlot
        var lastProblem = ""
        try {
            val telecom = getSystemService(TelecomManager::class.java)
            if (telecom == null) {
                lastProblem = "this device has no calling service"
            } else {
                val simAccounts = telecom.callCapablePhoneAccounts.filter { handle ->
                    try {
                        telecom.getPhoneAccount(handle)?.hasCapabilities(PhoneAccount.CAPABILITY_SIM_SUBSCRIPTION) == true
                    } catch (_: Throwable) { false }
                }
                if (simAccounts.isEmpty()) {
                    lastProblem = "no active SIM calling account was found"
                } else {
                    val subscriptions = try {
                        getSystemService(SubscriptionManager::class.java)?.activeSubscriptionInfoList.orEmpty()
                    } catch (_: SecurityException) { emptyList() }
                    val ordered = simAccounts.sortedBy { handle ->
                        subscriptions.firstOrNull { it.subscriptionId == handle.id.toIntOrNull() }?.simSlotIndex ?: Int.MAX_VALUE
                    }
                    var account = if (wantSlot >= 0) {
                        val subId = subscriptions.firstOrNull { it.simSlotIndex == wantSlot }?.subscriptionId
                        if (subId != null) simAccounts.firstOrNull { it.id.toIntOrNull() == subId } else null
                    } else null
                    /* No handle for the requested slot: fall back to the SIM that is actually there,
                       so a phone whose SIM tray numbering differs still places the call. */
                    if (account == null) {
                        account = ordered.getOrNull(simSlot)
                            ?: ordered.getOrNull(avoidSlot)
                            ?: ordered.firstOrNull()
                    }
                    if (account != null) {
                        try {
                            val extras = Bundle().apply {
                                putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, account)
                            }
                            telecom.placeCall(uri, extras)
                            return true
                        } catch (t: Throwable) {
                            lastProblem = t.message ?: t.javaClass.simpleName
                        }
                    }
                    /* 2. ACTION_CALL: Android's own call intent understands the SIM bundle even
                          when the app is not the default dialer. */
                    try {
                        val intent = Intent(Intent.ACTION_CALL, uri)
                        if (account != null) {
                            @Suppress("DEPRECATION")
                            intent.putExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, account)
                        }
                        startActivity(intent)
                        return true
                    } catch (t: Throwable) {
                        if (lastProblem.isBlank()) lastProblem = t.message ?: t.javaClass.simpleName
                    }
                }
            }
        } catch (t: Throwable) {
            lastProblem = t.message ?: t.javaClass.simpleName
        }
        /* 3. Nothing could be placed from here. Hand the number over instead of failing silently:
              the system dialer (or CallerX itself when it IS the dialer) opens with it filled in. */
        if (allowFallback) {
            pendingCellNumber = ""
            val reason = if (lastProblem.isBlank()) "" else " ($lastProblem)"
            errorMessage = lx(
                "SIM ${simSlot + 1} call could not be placed from CallerX$reason. The phone dialer is opening with the number — press the call button there. To dial SIM calls straight from CallerX, set it as your default Phone app (Settings → Dialer & permissions).",
                "CallerX থেকে SIM ${simSlot + 1} কল করা যায়নি$reason। ফোনের ডায়ালার খুলছে — সেখানে কল বাটনে চাপ দিন। CallerX থেকেই সিম কল করতে Settings → Dialer & permissions থেকে এটি ডিফল্ট ফোন অ্যাপ করুন।"
            )
            openSystemDialer(number)
        } else {
            errorMessage = lx(
                "SIM ${simSlot + 1} call could not be placed${
                    if (lastProblem.isBlank()) "" else ": $lastProblem"
                }.",
                "SIM ${simSlot + 1} কল করা যায়নি${if (lastProblem.isBlank()) "" else ": $lastProblem"}।"
            )
        }
        return false
    }

    /** Opens the phone's own dialer (or SIM chooser) on [number] — the guaranteed last resort. */
    fun openSystemDialer(number: String) {
        val uri = Uri.fromParts("tel", number, null)
        val candidates = listOf(
            Intent(Intent.ACTION_DIAL, uri),
            Intent(Intent.ACTION_VIEW, uri),
            Intent(Intent.ACTION_VIEW, Uri.parse("tel://$number")),
            /* Last resort: Android's "open the dialer" action (no number, but a real dialer). */
            Intent(Intent.ACTION_CALL_BUTTON)
        )
        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                return
            } catch (_: Throwable) { }
        }
        errorMessage = lx(
            "No dialer app is available on this device — add CallerX as default dialer or set a default Phone app.",
            "এই ডিভাইসে কোনো ডায়ালার অ্যাপ নেই — CallerX কে ডিফল্ট ফোন অ্যাপ করুন বা একটি ডিফল্ট ফোন অ্যাপ সেট করুন।"
        )
    }

    /* ---------- Lifecycle ---------- */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /* The status bar must match the app theme colour, not a white strip:
           a white bar with white icons made the clock/battery unreadable.
           CallerXApp repaints this on every screen change. */
        /* Only the modern insets controller is used: the legacy
           systemUiVisibility flags used to fight it and left white icons on a
           white status bar. CallerXApp sets the colours/appearance per screen. */
        val startDark = getSharedPreferences("callerx", MODE_PRIVATE).getBoolean("dark", false)
        window.statusBarColor = if (startDark) android.graphics.Color.rgb(25, 29, 36)
        else android.graphics.Color.WHITE                       // repainted per screen by CallerXApp
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).run {
            isAppearanceLightStatusBars = !startDark
            isAppearanceLightNavigationBars = !startDark
        }
        window.navigationBarColor = if (startDark) android.graphics.Color.rgb(25, 29, 36)
        else android.graphics.Color.WHITE
        intent?.data?.schemeSpecificPart?.let { dialIntentNumber = it }
        callUiRequested = intent?.getBooleanExtra("callerx_open_call", false) == true
        CallBridge.activity = this
        /* Restore the engine mirror so a recreated Activity (after the system
           killed it while the phone was locked) shows the live call at once. */
        registered = SipEngine.isRegistered
        registrationMessage = SipEngine.lastRegistrationMessage
        if (SipEngine.callActive) {
            callState = SipEngine.lastCallState
            val restoredAt = SipEngine.callStartedAt.takeIf { it > 0L } ?: SipEngine.callStartedAtMirror
            callConnected = SipEngine.callConnected || restoredAt > 0L
            callStartedAt = restoredAt
            callUiRequested = true
        } else if (TelecomCallBridge.currentCall != null) {
            callConnected = TelecomCallBridge.callConnected
            callStartedAt = TelecomCallBridge.callStartedAt
            callUiRequested = true
        }
        /* Recreated while ringing/in a call (lock screen, task swipe): come back on top of
           the keyguard instead of hiding behind it. */
        if (callUiRequested || SipEngine.callActive || TelecomCallBridge.currentCall != null) {
            applyCallWindow(true)
        }
        /* The engine runs in the foreground service, not here: locking the
           phone or destroying this Activity must never stop the mic/call. */
        CallerXLang.load(this)
        startKeepAliveService()
        maybeAutoBackup()
        maybeFolderAutoBackup()
        handleWidgetIntent(intent)
        maybeCheckForUpdates()
        offerPendingUpdateInstall(intent)
        uiFontScale = prefs().getFloat("font:scale", 1f)
        registerDataObservers()
        refreshData()
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, density.fontScale * uiFontScale)
            ) { CallerXApp(this) }
        }
    }

    /* Widget / Quick Settings tile / Callback reminder taps arrive as extras on the launcher intent. */
    private fun handleWidgetIntent(intent: Intent?) {
        if (intent == null) return
        intent.getStringExtra("callerx_widget")?.let { widgetRequest = it }
        intent.getStringExtra("callerx_reminder_call")?.takeIf { it.isNotBlank() }?.let { num ->
            val nm = intent.getStringExtra("callerx_reminder_name").orEmpty().ifBlank { num }
            widgetRequest = "call:$num|$nm"
        }
        if (intent.hasExtra("callerx_speed")) {
            val slot = intent.getIntExtra("callerx_speed", 0)
            if (slot in 1..9) widgetRequest = "speed:$slot"
        }
    }

    override fun onResume() {
        super.onResume(); resumeTick++; foregroundTick++; CallBridge.activity = this; scheduleDataRefresh(150); SipEngine.refreshRegisters()
        try { maybeCheckForUpdates() } catch (_: Exception) { }
        try { maybePromptBatteryExemption() } catch (_: Exception) { }
        /* Coming back to the app while a call runs (notification tap, recents, unlock) must
           land on the call screen instead of the last tab. */
        if (SipEngine.callActive) {
            callState = SipEngine.lastCallState
            val restoredAt = SipEngine.callStartedAt.takeIf { it > 0L } ?: SipEngine.callStartedAtMirror
            callConnected = SipEngine.callConnected || restoredAt > 0L
            callStartedAt = restoredAt
            callUiRequested = true
        } else if (TelecomCallBridge.currentCall != null) {
            callConnected = TelecomCallBridge.callConnected
            callStartedAt = TelecomCallBridge.callStartedAt
            callUiRequested = true
        }
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.schemeSpecificPart?.let { dialIntentNumber = it }
        callUiRequested = intent.getBooleanExtra("callerx_open_call", false)
        handleWidgetIntent(intent)
        offerPendingUpdateInstall(intent)
    }

    /** Notification tap ("Update ready") carries the verified APK path. */
    private fun offerPendingUpdateInstall(intent: Intent?) {
        val path = intent?.getStringExtra("installApk").orEmpty()
        if (path.isBlank()) return
        val f = File(path)
        /* this activity is exported: only ever offer an APK that CallerX itself downloaded and verified */
        val inUpdateDir = try { f.canonicalPath.startsWith(UpdateChecker.updateDir(this).canonicalPath + File.separator) } catch (_: Exception) { false }
        if (!inUpdateDir || !f.exists() || f.length() < 1_000_000L) return
        updateReadyApk = path
        updateStatus = "Downloaded · tap Install"
        mainHandler.postDelayed({
            if (!UpdateChecker.canInstall(this)) updateNeedsPermission = true else launchInstaller(f)
        }, 900L)
    }

    override fun onDestroy() {
        /* Deliberately do NOT stop the SIP engine, the call notification or the
           call locks here: an ongoing SIP call must survive this Activity being
           destroyed (lock screen, task swipe, system reclaim). The foreground
           service owns all of that and cleans up when the call ends. */
        try { contentResolver.unregisterContentObserver(dataObserver) } catch (_: Exception) { }
        mainHandler.removeCallbacks(refreshRunnable)
        refreshJob?.cancel()
        if (CallBridge.activity == this) CallBridge.activity = null
        super.onDestroy()
    }

    /* ---------- SIP calls (delegated to SipEngine in the foreground service) ---------- */
    fun startSipCall(number: String, name: String, accountIndex: Int = -1, video: Boolean = false): Boolean {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            activeNumber = number; activeCallName = name
            pendingSipNumber = number; pendingSipName = name; pendingSipAccountIndex = accountIndex; pendingSipVideo = video
            micPermission.launch(Manifest.permission.RECORD_AUDIO)
            return false
        }
        SipEngine.ensureStarted(this)
        return SipEngine.startSipCall(number, name, accountIndex, video)
    }

    fun answerCall() { SipEngine.answerCall() }
    fun answerWaitingCall(): Boolean = SipEngine.answerWaitingCall()
    fun declineWaitingCall() { SipEngine.declineWaitingCall() }
    fun answerCellCall() { try { TelecomCallBridge.currentCall?.answer(0) } catch (e: Exception) { errorMessage = "Could not answer call: ${e.message}" } }
    fun endCellCall() { try { TelecomCallBridge.currentCall?.disconnect() } catch (e: Exception) { errorMessage = "Could not end call: ${e.message}" } }
    fun endCall() { SipEngine.endCall() }
    fun toggleMute(muted: Boolean) { SipEngine.toggleMute(muted) }
    fun toggleHold(held: Boolean) { SipEngine.toggleHold(held) }
    fun setSpeakerOn(enabled: Boolean) { SipEngine.setSpeakerOn(enabled) }
    /**
     * True when call audio is on a headset right now — recomputed from the phone's live device
     * list, so plugging a headset during a call colours the button immediately.
     */
    /**
     * v1.5.109 — the in-call speaker button used to look "on" whenever the SAVED route was
     * Bluetooth, even with the earbuds switched off. It now follows the device the phone really
     * has, so the button only lights up for a headset that is connected (or the speaker).
     */
    fun headsetConnected(): Boolean = SipEngine.autoHeadsetKey() != null

    /** Route the app is actually on (tick in the Audio Output list). */
    fun activeAudioRouteKey(): String = SipEngine.routeKeyForUi()

    /** "usb" / "wired" / "bluetooth" / "" for the headset in use in Automatic mode. */
    fun autoHeadsetName(): String = SipEngine.autoHeadsetKey() ?: ""
    fun sipCallSummaries(): List<CallSummary> = SipEngine.callSummaries()
    fun addSipCall(number: String, accountIndex: Int = -1): Boolean = SipEngine.startSecondCall(number, accountIndex)
    /** Key of the SIP account the live call runs on ("user@domain"), empty when unknown. */
    fun activeAccountKeyOrEmpty(): String = SipEngine.activeAccountKeyOrEmpty()

    /* ---------- Per-account provider dial plan (v1.5.93) ---------- */
    fun outFormatFor(user: String, domain: String): String =
        SipEngine.outgoingFormatTemplate("${user.trim()}@${domain.trim()}")

    /** v1.5.99 — there is no per-account number format any more; saving an account clears any
        plan stored by an older version so nothing can rewrite the dialled number again. */
    fun forgetDialPlan(user: String, domain: String) {
        val u = user.trim(); val d = domain.trim()
        if (u.isBlank() || d.isBlank()) return
        try { SipEngine.clearRememberedDialFormat("$u@$d") } catch (_: Exception) { }
    }

    /** Stores the chosen outgoing number template; "" = automatic (try every format). */
    fun setOutFormatFor(user: String, domain: String, template: String) {
        val u = user.trim(); val d = domain.trim()
        if (u.isBlank() || d.isBlank()) return
        try {
            val key = SipEngine.outgoingFormatKey("$u@$d")
            val ed = prefs().edit()
            if (template.isBlank()) ed.remove(key) else ed.putString(key, template.trim())
            ed.apply()
            /* A format that worked under the old plan must not override the new choice. */
            SipEngine.clearRememberedDialFormat("$u@$d")
        } catch (_: Exception) { }
    }

    fun outFormatLabel(template: String): String = when (template) {
        "" -> lx("Automatic — +880 first, then the rest", "স্বয়ংক্রিয় — আগে +৮৮০, পরে বাকিগুলো")
        "{n}" -> lx("Exactly as typed", "যেভাবে লিখেছেন")
        "{nn}" -> lx("Number without the leading 0", "শুরুতে ০ ছাড়া নম্বর")
        "0{nn}" -> lx("0 + number", "০ + নম্বর")
        "880{nn}" -> lx("880 + number", "৮৮০ + নম্বর")
        "+880{nn}" -> lx("880 + number (E.164, + is dropped)", "৮৮০ + নম্বর (E.164, + বাদ যায়)")
        "00880{nn}" -> lx("00 880 + number", "০০ ৮৮০ + নম্বর")
        else -> template
    }
    fun swapSipCalls(): Boolean = SipEngine.swapCalls()
    fun mergeSipCalls(): Boolean = SipEngine.mergeCalls()

    /* ---------- Call metrics: duration, quality, network, recording ---------- */
    /* ---------- Lock screen behaviour during calls ---------- */

    /** Settings → "Show calls over the lock screen" (default on). */
    fun callOverLockEnabled(): Boolean = try {
        prefs().getBoolean("setting:callOverLock", true)
    } catch (_: Exception) { true }

    /** Settings → "Skip app PIN during calls" (default on). */
    fun pinSkipDuringCall(): Boolean = try {
        prefs().getBoolean("setting:pinSkipCall", true)
    } catch (_: Exception) { true }

    /**
     * Shows this Activity above the keyguard and wakes the screen while a call is live.
     * A secure lock (PIN/pattern/fingerprint) is never bypassed: on those the system still
     * asks the owner to unlock, we only make sure the call UI is what appears on top.
     */
    fun applyCallWindow(on: Boolean) {
        try {
            if (Build.VERSION.SDK_INT >= 27) {
                setShowWhenLocked(on)
                setTurnScreenOn(on)
            } else {
                @Suppress("DEPRECATION")
                if (on) window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
            }
            if (on && Build.VERSION.SDK_INT >= 26) {
                val km = getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager
                if (km?.isKeyguardLocked == true && !km.isDeviceSecure) {
                    /* requestDismissKeyguard only removes a non-secure keyguard; on a secure
                       one Android shows the normal unlock prompt. Nothing is bypassed. */
                    km.requestDismissKeyguard(this, null)
                }
            }
        } catch (_: Exception) { }
    }

    /** True when Android 14+ lets CallerX use full-screen call alerts. */
    fun fullScreenCallAlertsAllowed(): Boolean = try {
        if (Build.VERSION.SDK_INT >= 34) {
            (getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager).canUseFullScreenIntent()
        } else true
    } catch (_: Exception) { true }

    /** Opens the system screen where the user can allow full-screen call alerts. */
    fun openFullScreenAlertSettings() {
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startActivity(Intent(android.provider.Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, android.net.Uri.parse("package:$packageName")))
            } else {
                errorMessage = "Android ${Build.VERSION.RELEASE} allows full-screen call alerts automatically."
            }
        } catch (_: Exception) {
            errorMessage = "Open Settings → Apps → CallerX → Notifications to allow full-screen alerts."
        }
    }

    /** Marks the missed calls as seen (badge + notification disappear). */
    /* ---------- In-app updates ---------- */

    fun autoUpdateEnabled(): Boolean = prefs().getBoolean("setting:autoUpdate", true)

    fun setAutoUpdate(on: Boolean) {
        prefs().edit().putBoolean("setting:autoUpdate", on).apply()
        resumeTick++
    }

    fun installedVersion(): String = UpdateChecker.currentVersion(this)

    /** Every app start / resume, at most once per 30 minutes; the manual row always checks. */
    fun maybeCheckForUpdates() {
        if (!autoUpdateEnabled()) return
        val last = prefs().getLong("update:lastCheck", 0L)
        if (System.currentTimeMillis() - last < 30L * 60 * 1000) return
        checkForUpdates(manual = false)
    }

    /**
     * Background auto-update: as soon as a newer build is detected the APK is downloaded and
     * signature-checked without any tap, then a notification ("Update ready - tap to install")
     * is posted and the dialog offers Install. Only the final Android install confirmation is
     * left for the owner - that one tap cannot be automated for a sideloaded app.
     */
    fun autoDownloadUpdate(info: UpdateInfo) {
        if (updateBusy || updateDownloading) return
        /* Download even before "install unknown apps" is granted: the APK is then ready and
           only the permission tap is left when the owner presses Install. */
        if (updateReadyApk.isNotBlank() && File(updateReadyApk).exists()) {
            if (File(updateReadyApk).name == "callerx-${info.version}.apk") return
            updateReadyApk = ""   // an older download: a newer release is out
        }
        updateDownloading = true
        updateProgress = 0f
        lifecycleScope.launch {
            val path = withContext(Dispatchers.IO) {
                try {
                    UpdateChecker.prune(this@MainActivity)
                    val file = UpdateChecker.download(this@MainActivity, info) { p -> updateProgress = p }
                    val problem = UpdateChecker.verify(this@MainActivity, file, info)
                    if (problem == null) file.absolutePath else ""
                } catch (_: Exception) { "" }
            }
            updateDownloading = false
            if (path.isNotBlank()) {
                updateReadyApk = path
                updateProgress = 1f
                updateStatus = "Downloaded · tap Install"
                notifyUpdateReady(info.version)
                if (!showUpdateDialog) showUpdateDialog = true
            }
        }
    }

    /** Notification with one action: open CallerX and hand the APK to the system installer. */
    fun notifyUpdateReady(version: String) {
        try {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            ensureNotificationChannels(this)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm.getNotificationChannel("callerx_update") == null) {
                nm.createNotificationChannel(NotificationChannel("callerx_update", "App updates", NotificationManager.IMPORTANCE_HIGH))
            }
            val open = Intent(this, MainActivity::class.java)
                .putExtra("installApk", updateReadyApk)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            val pi = PendingIntent.getActivity(
                this, 7301, open,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            val notif = androidx.core.app.NotificationCompat.Builder(this, "callerx_update")
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("CallerX v$version is ready")
                .setContentText("Tap to install - accounts and call history stay untouched.")
                .setStyle(androidx.core.app.NotificationCompat.BigTextStyle()
                    .bigText("CallerX v$version has been downloaded and verified. Tap to open the Android installer; accounts, recordings and settings stay as they are."))
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            androidx.core.app.NotificationManagerCompat.from(this).notify(7401, notif)
        } catch (_: Exception) { }
    }

    /** Hands an already verified APK to the system installer (session first, intent fallback). */
    fun launchInstaller(apk: File) {
        UpdateInstallState.lastStatus = ""
        updateStatus = "Opening the Android installer…"
        lifecycleScope.launch {
            /* copying a 40 MB APK into the installer session must not run on the UI thread */
            val sessionStarted = withContext(Dispatchers.IO) { try { UpdateChecker.installViaSession(this@MainActivity, apk) } catch (_: Exception) { false } }
            if (sessionStarted) return@launch
            try {
                startActivity(UpdateChecker.installIntent(this@MainActivity, apk))
            } catch (e: Exception) {
                updateStatus = ""
                errorMessage = "Could not open the installer: ${e.message}. Use “Release page” to install manually."
            }
        }
    }

    fun checkForUpdates(manual: Boolean) {
        if (updateBusy) return
        updateBusy = true
        lifecycleScope.launch {
            val found = withContext(Dispatchers.IO) { try { UpdateChecker.check(this@MainActivity) } catch (_: Exception) { null } }
            /* a failed (offline) check must not postpone the next automatic check */
            if (found != null || UpdateChecker.lastError.isBlank()) prefs().edit().putLong("update:lastCheck", System.currentTimeMillis()).apply()
            updateBusy = false
            updateDiag = UpdateChecker.lastError
            if (found == null) {
                val reason = UpdateChecker.lastError
                if (reason.isBlank()) updateInfo = null       /* really nothing newer */
                if (manual) {
                    errorMessage = if (reason.isBlank())
                        "You are on the newest version (v${installedVersion()})."
                    else
                        "Could not reach the update server ($reason). The APK links in the release page still work."
                }
            } else {
                updateInfo = found
                val snoozedAt = prefs().getLong("update:snooze:" + found.version, 0L)
                val snoozedRecently = System.currentTimeMillis() - snoozedAt < 12L * 3600 * 1000
                showUpdateDialog = manual || !snoozedRecently
                if (manual) showUpdateDialog = true
                if (autoUpdateEnabled()) autoDownloadUpdate(found)
            }
        }
    }

    fun snoozeUpdate() {
        val v = updateInfo?.version.orEmpty()
        if (v.isNotEmpty()) prefs().edit().putLong("update:snooze:$v", System.currentTimeMillis()).apply()
        showUpdateDialog = false
    }

    /** Permission screen for "install unknown apps" (Android 8+ always asks once). */
    fun openInstallPermission() {
        try { startActivity(UpdateChecker.installPermissionIntent(this)) } catch (_: Exception) {
            errorMessage = "Open Settings → Apps → CallerX → Install unknown apps to allow updates."
        }
    }

    fun startUpdateDownload() {
        val info = updateInfo ?: return
        if (updateBusy || updateDownloading) return
        if (!UpdateChecker.canInstall(this)) { updateNeedsPermission = true; return }
        /* already fetched + verified by autoDownloadUpdate(): install without downloading again */
        val ready = updateReadyApk
        if (ready.isNotBlank()) {
            val f = File(ready)
            if (f.exists() && f.length() > 1_000_000L && f.name == "callerx-${info.version}.apk") { launchInstaller(f); return }
            updateReadyApk = ""
        }
        updateDownloading = true
        updateProgress = 0f
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    UpdateChecker.prune(this@MainActivity)
                    val file = UpdateChecker.download(this@MainActivity, info) { p -> updateProgress = p }
                    val problem = UpdateChecker.verify(this@MainActivity, file, info)
                    if (problem != null) problem else file.absolutePath
                } catch (e: Exception) {
                    "Update download failed: ${e.message ?: "network error"}"
                }
            }
            updateDownloading = false
            if (result.endsWith(".apk")) {
                updateProgress = 1f
                updateReadyApk = result
                /* PackageInstaller session first: it is the supported path on Android 12+ and
                   the one that actually shows the install screen on 14/15/16. */
                launchInstaller(java.io.File(result))
            } else {
                updateStatus = ""
                errorMessage = result.removePrefix("KEY_MIGRATION:")
            }
        }
    }

    fun markMissedCallsSeen() {
        SipEngine.clearMissed(this)
        resumeTick++
    }

    fun unseenMissed(): Int = SipEngine.unseenMissedCount()

    fun missedSeenAt(): Long = SipEngine.missedSeenAt()

    fun setCallRoute(route: String) { SipEngine.setCallRoute(route); resumeTick++ }

    fun callRouteLabel(): String = run {
        /* v1.5.108 — during a call this is the device the audio is actually on, so the screen can
           no longer claim "Bluetooth" while the sound comes out of the loudspeaker. */
        if (SipEngine.callActive) {
            val live = SipEngine.liveAudioRouteLabel()
            if (live.isNotBlank()) return@run live
        }
        when (prefs().getString("setting:callRoute", "auto") ?: "auto") {
        "speaker" -> "Speaker"
        "earpiece" -> "Phone earpiece"
        "bluetooth" -> "Bluetooth headset"
        "usb" -> "USB-C headset"
        "wired" -> "Wired headset (3.5 mm / adapter)"
        else -> if (SipEngine.bluetoothConnected() && SipEngine.bluetoothCallAudioReady()) "Automatic · Bluetooth" else "Automatic"
        }
    }

    fun audioRouteOptions(): List<Pair<String, String>> = SipEngine.audioRouteChoices()

    fun prefsRouteChoice(): String = prefs().getString("setting:callRoute", "auto") ?: "auto"

    fun audioDiagnosticsText(): String = SipEngine.audioDiagnostics()

    fun playTestTone() { SipEngine.playTestTone() }

    /** Rebuilds the running call's audio stream so a just-chosen route takes effect. */
    fun restartCallAudio(): Boolean = SipEngine.restartCallAudio()

    /** Auto-move call audio to a headset that was plugged in during a call (Settings toggle). */
    fun autoSwitchAudioEnabled(): Boolean = SipEngine.autoSwitchToHeadset()

    fun setAutoSwitchAudio(on: Boolean) {
        prefs().edit().putBoolean("setting:autoSwitchAudio", on).apply()
        resumeTick++
    }
    fun currentCallRoute(): String = SipEngine.currentAudioRoute()

    fun contactNameForNumber(number: String): String {
        val key = canonicalDigits(number)
        if (key.isBlank()) return ""
        return try {
            contactsCache.firstOrNull { canonicalDigits(it.number) == key }?.name.orEmpty()
        } catch (_: Exception) { "" }
    }

    fun headsetOnlyEnabled(): Boolean = SipEngine.headsetOnly()

    fun setHeadsetOnly(on: Boolean) {
        prefs().edit().putBoolean("setting:headsetOnly", on).apply()
        if (on) { speaker = false; SipEngine.setSpeakerOn(false) }
        resumeTick++
    }


    /** Android 12+ needs the runtime Bluetooth permission before a headset can carry call audio. */
    fun needsBluetoothPermission(): Boolean = Build.VERSION.SDK_INT >= 31 &&
        checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) != android.content.pm.PackageManager.PERMISSION_GRANTED

    fun requestBluetoothPermission() {
        if (needsBluetoothPermission()) {
            try { requestPermissions(arrayOf(android.Manifest.permission.BLUETOOTH_CONNECT), 4713) } catch (_: Exception) { }
        }
    }

    fun callQuality(): Float = SipEngine.callQuality()

    fun qualityLabel(q: Float): String = when {
        q < 0f -> ""
        q >= 4f -> "Excellent"
        q >= 3f -> "Good"
        q >= 2f -> "Fair"
        else -> "Poor"
    }

    fun networkTypeLabel(): String {
        return try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager ?: return "Network"
            val net = cm.activeNetwork ?: return "No network"
            val caps = cm.getNetworkCapabilities(net) ?: return "Network"
            when {
                caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) -> cellularGeneration()
                else -> "Network"
            }
        } catch (_: Exception) { "Network" }
    }

    private fun cellularGeneration(): String {
        return try {
            val tm = getSystemService(android.telephony.TelephonyManager::class.java) ?: return "Mobile"
            val type = if (Build.VERSION.SDK_INT >= 30) tm.dataNetworkType else @Suppress("DEPRECATION") tm.networkType
            when (type) {
                android.telephony.TelephonyManager.NETWORK_TYPE_NR -> "5G"
                android.telephony.TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                android.telephony.TelephonyManager.NETWORK_TYPE_HSPAP, android.telephony.TelephonyManager.NETWORK_TYPE_HSPA,
                android.telephony.TelephonyManager.NETWORK_TYPE_UMTS, android.telephony.TelephonyManager.NETWORK_TYPE_EVDO_0,
                android.telephony.TelephonyManager.NETWORK_TYPE_EVDO_A -> "3G"
                android.telephony.TelephonyManager.NETWORK_TYPE_EDGE, android.telephony.TelephonyManager.NETWORK_TYPE_GPRS,
                android.telephony.TelephonyManager.NETWORK_TYPE_CDMA -> "2G"
                else -> "Mobile"
            }
        } catch (_: Exception) { "Mobile" }
    }

    fun toggleCallRecording() { SipEngine.toggleCallRecording() }

    /* ---------- In-call extras: DTMF keypad, transfer, voicemail ---------- */
    fun sendDtmf(digit: Char) { SipEngine.sendDtmf(digit) }
    fun blindTransfer(target: String): Boolean = SipEngine.blindTransfer(target)
    fun attendedTransfer(): Boolean = SipEngine.attendedTransfer()
    fun requestSendSmsPermission() { runtimePermissionLauncher.launch(arrayOf(Manifest.permission.SEND_SMS)) }

    fun dialVoicemail() {
        val num = prefs().getString("setting:voicemail", "").orEmpty().trim()
        if (num.isBlank()) {
            errorMessage = "No voicemail number saved. Add it in Settings → Calling & SIM → Voicemail number."
            return
        }
        /* Settings → Calling: voicemail can also be a SIP extension, not only a SIM call. */
        if (prefs().getBoolean("setting:vmSip", false) && registered) startSipCall(num, "Voicemail")
        else startCellCall(num, 0)
    }

    fun recordingCount(): Int = try { File(filesDir, "recordings").listFiles()?.size ?: 0 } catch (_: Exception) { 0 }

    /* ---------- Call quality log (fed by SipEngine on every ended call) ---------- */
    fun qualityLog(): List<QualityEntry> {
        val out = mutableListOf<QualityEntry>()
        try {
            val arr = JSONArray(callerxPrefs().getString("quality:log", "[]") ?: "[]")
            for (i in arr.length() - 1 downTo 0) {
                val o = arr.optJSONObject(i) ?: continue
                out.add(
                    QualityEntry(
                        name = o.optString("name"), number = o.optString("number"), ts = o.optLong("ts"),
                        jitterMs = o.optDouble("jitterMs", 0.0).toFloat(), rttMs = o.optDouble("rttMs", 0.0).toFloat(),
                        loss = o.optDouble("loss", 0.0).toFloat(), downKbps = o.optDouble("downKbps", 0.0).toFloat(),
                        upKbps = o.optDouble("upKbps", 0.0).toFloat(), srtp = o.optString("srtp", "")
                    )
                )
            }
        } catch (_: Exception) { }
        return out
    }

    fun clearQualityLog() {
        callerxPrefs().edit().putString("quality:log", "[]").apply()
        resumeTick++
    }

    fun forwardingSummary(): String {
        val p = callerxPrefs()
        val always = p.getString("fwd:always", "").orEmpty()
        val busy = p.getString("fwd:busy", "").orEmpty()
        val noAnswer = p.getString("fwd:noanswer", "").orEmpty()
        val parts = buildList {
            if (always.isNotBlank()) add("Always → $always")
            if (busy.isNotBlank()) add("Busy → $busy")
            if (noAnswer.isNotBlank()) add("No answer → $noAnswer")
        }
        return if (parts.isEmpty()) "Off · no forwarding rule set" else parts.joinToString(" · ")
    }

    /* ---------- Settings helpers: SIP log summary + server latency ---------- */

    /** Readable summary of the newest SIP activity (Settings → SIP account & PBX). */
    fun sipHistorySummary(): String {
        val sb = StringBuilder()
        val acc = accountsList().firstOrNull { it.isDefault } ?: accountsList().firstOrNull()
        sb.appendLine("Registration: ${registrationMessage}")
        if (acc != null) sb.appendLine("Account: ${acc.user}@${acc.domain}:${acc.port} · ${acc.transport.uppercase()}")
        sb.appendLine("Registration refresh: 300 s · keepalive: 15 s")
        sb.appendLine()
        val rows = try { loadSipLog(this).sortedByDescending { it.ts }.take(8) } catch (_: Exception) { emptyList() }
        if (rows.isEmpty()) {
            sb.append("No SIP calls in your history yet.")
        } else {
            sb.appendLine("Recent SIP calls (newest first):")
            rows.forEach { p ->
                val kind = when (p.callType) {
                    CallLog.Calls.MISSED_TYPE -> "missed"
                    CallLog.Calls.INCOMING_TYPE -> "incoming"
                    CallLog.Calls.OUTGOING_TYPE -> "outgoing"
                    else -> "call"
                }
                val dur = if (p.dur > 0) " · ${fmtDur(p.dur)}" else ""
                val src = if (p.source.isNotBlank() && p.source != "SIP") " · ${p.source}" else ""
                val whenText = try { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(p.ts)) } catch (_: Exception) { "" }
                sb.appendLine("• $whenText · ${p.name} ($kind)$src$dur")
            }
        }
        return sb.toString().trim()
    }

    /** TCP connect time to the default SIP server — the same probe the SIP status pill uses. */
    fun measureSipLatency() {
        val acc = accountsList().firstOrNull { it.isDefault } ?: accountsList().firstOrNull { it.enabled }
        if (acc == null) { errorMessage = "Add a SIP account first (SIP account & PBX → SIP account)."; return }
        val host = acc.domain
        val port = acc.port.toIntOrNull() ?: if (acc.transport.equals("tls", true)) 5061 else 5060
        errorMessage = "Measuring latency to $host:$port…"
        lifecycleScope.launch {
            val ms = withContext(Dispatchers.IO) {
                try {
                    val started = System.currentTimeMillis()
                    java.net.Socket().use { sock -> sock.connect(java.net.InetSocketAddress(host, port), 3000) }
                    System.currentTimeMillis() - started
                } catch (_: Exception) { -1L }
            }
            errorMessage = if (ms >= 0) "SIP server $host:$port answered in $ms ms."
            else "SIP server $host:$port did not answer within 3 s — check the domain, port and transport (UDP/TCP/TLS)."
        }
    }

    /* ---------- Ongoing-call notification (owned by SipEngine) ---------- */
    fun showCallNotification() { SipEngine.showCallNotification() }

    fun cancelCallNotification() { SipEngine.cancelCallNotification() }
}


/* =============================== Compose UI =============================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CallerXApp(activity: MainActivity) {
    var tab by rememberSaveable { mutableStateOf("Calls") }
    var screen by rememberSaveable { mutableStateOf("home") }
    /* v1.5.102 — first run: one Zoiper-style screen that adds the SIP account, instead of an
       empty dialler with no account and a call that silently fails. */
    LaunchedEffect(Unit) {
        try {
            val firstRun = !activity.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("onboard:done", false)
            val noAccount = activity.accountsList().none { it.user.isNotBlank() && it.domain.isNotBlank() }
            if (firstRun && noAccount) screen = "onboard"
        } catch (_: Throwable) { }
    }
    var filter by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    val searchFocus = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var selected by remember { mutableStateOf<Person?>(null) }
    // lists come from the activity cache: loaded on a background thread, kept fresh by ContentObservers
    val contacts = activity.contactsCache
    val recentCalls = activity.callsCache
    val messages = activity.smsCache
    val photoByNumber = remember(contacts) {
        contacts.filter { it.photoUri.isNotBlank() }.associate { canonicalDigits(it.number) to it.photoUri }
    }
    var recentSearches by remember { mutableStateOf(loadRecentSearches(activity.getSharedPreferences("callerx", Context.MODE_PRIVATE))) }
    var dark by remember { mutableStateOf(false) }
    var accent by remember { mutableIntStateOf(0) }
    var number by remember { mutableStateOf("") }
    var showCallSheet by remember { mutableStateOf(false) }
    var showSipInfo by remember { mutableStateOf(false) }
    var latencyText by remember { mutableStateOf("") }
    val netScope = rememberCoroutineScope()
    var speedDialPerson by remember { mutableStateOf<Person?>(null) }
    var quickReplyPerson by remember { mutableStateOf<Person?>(null) }
    var notePerson by remember { mutableStateOf<Person?>(null) }
    var reminderPerson by remember { mutableStateOf<Person?>(null) }
    var sipChatTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var stylePerson by remember { mutableStateOf<Person?>(null) }
    var qrShowInfo by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var showQrScanner by remember { mutableStateOf(false) }
    var portalWebAccount by remember { mutableStateOf<SipAccount?>(null) }
    var analyticsReturnTo by remember { mutableStateOf("home") }
    var searchTick by remember { mutableIntStateOf(0) }
    var sheetNumber by remember { mutableStateOf("") }
    var sheetName by remember { mutableStateOf("") }
    var sheetDefault by remember { mutableStateOf(false) }
    var sheetHadDefault by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var showWelcome by remember { mutableStateOf(false) }
    var startupPermRequested by rememberSaveable { mutableStateOf(false) }
    var sipFormIndex by remember { mutableIntStateOf(-2) }
    var showRouteDialog by remember { mutableStateOf(false) }
    var showDialerDialog by remember { mutableStateOf(false) }
    var accountToDelete by remember { mutableIntStateOf(-1) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    /* Optional PIN lock: when a PIN is saved the whole UI stays behind a lock screen. */
    val appPin = prefs.getString("applock:pin", "") ?: ""
    /* not keyed on the PIN: saving or changing the PIN in Settings must not lock you out of that very screen */
    var unlocked by remember { mutableStateOf(appPin.isBlank()) }
    /* lock again when the app has been in the background for a while (not for a file picker or a permission prompt) */
    DisposableEffect(activity) {
        var stoppedAt = 0L
        val obs = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> stoppedAt = System.currentTimeMillis()
                androidx.lifecycle.Lifecycle.Event.ON_START -> {
                    val pin = prefs.getString("applock:pin", "") ?: ""
                    val callLive = TelecomCallBridge.currentCall != null || SipEngine.callActive
                    if (pin.isNotBlank() && stoppedAt > 0L && !callLive && System.currentTimeMillis() - stoppedAt > 30_000L) unlocked = false
                    stoppedAt = 0L
                }
                else -> {}
            }
        }
        activity.lifecycle.addObserver(obs)
        onDispose { activity.lifecycle.removeObserver(obs) }
    }
    var pinInput by remember(appPin) { mutableStateOf("") }

    /* ---------- Back button: never leave the app, always step back one level ---------- */
    var lastBackPress by remember { mutableStateOf(0L) }
    fun goHome(to: String = "Calls") { screen = "home"; tab = to; query = "" }
    BackHandler(enabled = true) {
        when {
            // close any open sheet first
            portalWebAccount != null -> portalWebAccount = null
            showQrScanner -> showQrScanner = false
            qrShowInfo != null -> qrShowInfo = null
            sipChatTarget != null -> sipChatTarget = null
            stylePerson != null -> stylePerson = null
            notePerson != null -> notePerson = null
            reminderPerson != null -> reminderPerson = null
            showCallSheet -> showCallSheet = false
            showSipInfo -> showSipInfo = false
            showRouteDialog -> showRouteDialog = false
            showDialerDialog -> showDialerDialog = false
            showError -> { showError = false; activity.errorMessage = "" }
            showWelcome -> { showWelcome = false; prefs.edit().putBoolean("permission-intro-seen", true).apply() }

            // ongoing / ringing call: back keeps the call alive and shows the call log
            screen == "call" -> goHome("Calls")

            // one step back inside each section
            screen == "sipform" -> screen = "sip"
            screen == "analytics" -> screen = analyticsReturnTo
            screen == "routing" || screen == "blf" || screen == "sip_logs" -> screen = "settings"
            screen == "smart" -> screen = "settings"
            screen == "sip" || screen == "blocked" || screen == "theme" || screen == "profile" || screen == "speeddial" || screen == "recordings" || screen == "forwarding" || screen == "quality" -> screen = "settings"
            screen == "network" -> screen = "sip"
            screen == "settings" -> goHome("Calls")
            screen == "contact" -> { selected = null; goHome(tab) }
            screen == "dialer" -> goHome("Calls")

            // home: close search, then jump to Calls tab, then minimise (do not exit)
            screen == "home" && query.isNotBlank() -> { query = ""; keyboardController?.hide() }
            screen == "home" && tab != "Calls" -> { tab = "Calls"; query = "" }
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPress < 2000) {
                    activity.moveTaskToBack(true)   // minimise; app stays alive in recents
                } else {
                    lastBackPress = now
                    Toast.makeText(context, "Press back again to minimise CallerX", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // search is debounced so typing never drops frames
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(query) { if (query.isBlank()) debouncedQuery = "" else { delay(60); debouncedQuery = query } }

    LaunchedEffect(activity.resumeTick) {
        dark = prefs.getBoolean("dark", false)
        accent = prefs.getInt("accent", 0)
        val missingPerms = activity.missingStartupPermissions()
        if (missingPerms.isNotEmpty() && !startupPermRequested) {
            startupPermRequested = true
            if (!prefs.getBoolean("permission-intro-seen", false)) {
                showWelcome = true
            } else {
                activity.requestStartupPermissions()
            }
        }
    }
    LaunchedEffect(activity.dialIntentNumber) { if (activity.dialIntentNumber.isNotBlank()) { number = activity.dialIntentNumber; screen = "dialer"; activity.dialIntentNumber = "" } }
    /* Home-screen widget / Quick Settings tile / Callback reminder taps. */
    LaunchedEffect(activity.widgetRequest) {
        val request = activity.widgetRequest
        if (request.isBlank()) return@LaunchedEffect
        activity.widgetRequest = ""
        when {
            request == "dialer" -> { screen = "dialer"; tab = "Calls" }
            request == "voicemail" -> activity.dialVoicemail()
            request.startsWith("speed:") -> request.removePrefix("speed:").toIntOrNull()?.let { activity.dialSpeedSlot(it) }
            request.startsWith("call:") -> {
                val payload = request.removePrefix("call:")
                val num = payload.substringBefore("|")
                val nm = payload.substringAfter("|", num).ifBlank { num }
                if (num.isNotBlank()) {
                    val route = activity.routeFor(num)
                    if (route != null) {
                        when {
                            route == "SIP" || route.startsWith("SIP#") -> {
                                activity.activeNumber = num; activity.activeCallName = nm
                                if (activity.startSipCall(num, nm, route.removePrefix("SIP#").toIntOrNull() ?: -1)) screen = "call"
                            }
                            route == "SIM 1" -> activity.startCellCall(num, 0)
                            route == "SIM 2" -> activity.startCellCall(num, 1)
                        }
                    } else {
                        number = num; screen = "dialer"
                    }
                }
            }
            request == "recordings" -> screen = "recordings"
            request == "favorites" -> { tab = "Favorites"; screen = "home" }
            request == "missed" -> { tab = "Calls"; filter = "Missed"; screen = "home" }
        }
    }
    /* Auto-refresh active SIP account's portal balance silently on launch/account change if stale (>5 min). */
    LaunchedEffect(activity.accountsTick) {
        if (prefs.getInt("portal:parser_ver", 1) < 2) {
            val ed = prefs.edit().putInt("portal:parser_ver", 2)
            prefs.all.keys.filter { it.startsWith("portal:bal:") }.forEach { ed.remove(it) }
            ed.apply()
            SipPortalStore.version++
        }
        delay(1200)
        if (activity.balanceFetchRequest == null) {
            activity.refreshSipBalance(force = false)
        }
    }
    /* Keep the SIP balance current for the whole session: the header chip and every "Choose
       calling line" sheet read this one value, so it is refreshed quietly once a minute (the
       freshness gate inside refreshSipBalance keeps the traffic light). */
    var lastAutoBalanceAt by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            /* A request that never reports back must not block every future refresh. */
            val req = activity.balanceFetchRequest
            if (req != null && System.currentTimeMillis() - req.requestId > 45_000L) {
                activity.finishBalanceFetch()
            }
            if (System.currentTimeMillis() - lastAutoBalanceAt > 120_000L && activity.balanceFetchRequest == null) {
                lastAutoBalanceAt = System.currentTimeMillis()
                activity.refreshSipBalance(force = false)
            }
        }
    }
    /* Opening the app, coming back to it or returning to the Calls tab refreshes the balance
       automatically (the one-minute freshness gate keeps it from hammering the portal). */
    LaunchedEffect(screen, tab, activity.resumeTick) {
        if (screen == "home") {
            delay(400)
            activity.refreshSipBalance(force = false)
        }
    }
    /* "I have seen them": half a second on the Calls tab (or the Missed filter) is enough. */
    LaunchedEffect(tab, filter, screen, activity.resumeTick, recentCalls.size) {
        if (screen == "home" && (tab == "Calls" || filter == "Missed") && activity.unseenMissed() > 0) {
            delay(700)
            activity.markMissedCallsSeen()
        }
    }
    LaunchedEffect(activity.errorMessage) { if (activity.errorMessage.isNotBlank()) showError = true }
    LaunchedEffect(activity.callState, activity.callUiRequested, TelecomCallBridge.state) {
        if (activity.callState == "Incoming SIP call" || activity.callUiRequested || TelecomCallBridge.state == "Incoming cellular call") {
            screen = "call"
            if (TelecomCallBridge.currentCall != null) {
                activity.activeNumber = TelecomCallBridge.remoteNumber
                activity.activeCallName = activity.contactNameForNumber(TelecomCallBridge.remoteNumber).ifBlank { "Phone call" }
                activity.activeCallSource = TelecomCallBridge.source
            }
            activity.callUiRequested = false
        }
    }
    /* A call is live while the engine reports a non-terminal state or Telecom holds a call.
       Whenever one is live the call screen is forced back — after the system recreated the
       Activity, after the app came to the foreground, or after a notification tap — so the
       screen can no longer "slip back" to the home tab while a call is still running. */
    val liveCall = TelecomCallBridge.currentCall != null || activity.callState.let {
        it.isNotBlank() && it != "Call ended" && !it.startsWith("Call failed")
    }
    /* keyed on the foreground tick, not resumeTick: deleting a call row or changing a setting during a call
       bumps resumeTick and used to throw the user back onto the call screen. */
    LaunchedEffect(liveCall, activity.foregroundTick) {
        if (liveCall && screen != "call") screen = "call"
    }
    /* A SIM call that failed before it ever connected (wrong SIM slot, no dialer role, radio
       refused the call) left the app on a dead "Calling…" screen forever. If Telecom accepted the
       number but gave us no call within 9 s, retry once on the other SIM and then say what went
       wrong instead of pretending a call is up. */
    LaunchedEffect(activity.activeCallSource, screen, activity.resumeTick) {
        if (screen != "call" || !activity.activeCallSource.startsWith("SIM")) return@LaunchedEffect
        if (TelecomCallBridge.currentCall != null) return@LaunchedEffect
        delay(9000)
        if (screen != "call" || TelecomCallBridge.currentCall != null) return@LaunchedEffect
        val triedSlot = activity.activeCallSource.removePrefix("SIM ").trim().toIntOrNull()?.minus(1) ?: 0
        val number = activity.activeNumber
        val sims = activity.simSlots()
        val other = sims.map { it.first }.firstOrNull { it != triedSlot }
        activity.activeCallSource = ""
        screen = "home"; tab = "Calls"
        if (other != null && number.isNotBlank()) {
            activity.errorMessage = lx(
                "SIM ${triedSlot + 1} did not start the call — trying SIM ${other + 1}.",
                "SIM ${triedSlot + 1} দিয়ে কল শুরু হয়নি — SIM ${other + 1} দিয়ে চেষ্টা করছি।"
            )
            activity.startCellCall(number, other)
        } else {
            activity.errorMessage = lx(
                "The SIM call did not start. Check that the SIM is enabled and that CallerX is allowed to make calls (Settings → Dialer & permissions), then try again.",
                "সিম কল শুরু হয়নি। সিম চালু আছে কি না এবং CallerX-কে কল করার অনুমতি দেওয়া আছে কি না দেখুন (Settings → Dialer & permissions), তারপর আবার চেষ্টা করুন।"
            )
        }
    }
    LaunchedEffect(liveCall, activity.callState, TelecomCallBridge.state, activity.callStartedAt) {
        val ended = !liveCall && (activity.callState == "Call ended" || activity.callState.startsWith("Call failed") || TelecomCallBridge.state == "Call ended")
        if (screen == "call" && ended) {
            /* v1.5.106 — this used to be 1.2 s, which is why the "last call" screen stayed on
               screen for a few seconds after hanging up. 250 ms is just enough for the release
               animation of the call itself, no dead screen. */
            delay(250)
            /* Re-check: a new call started inside the delay must not be closed. */
            val stillEnded = TelecomCallBridge.currentCall == null &&
                (activity.callState.isBlank() || activity.callState == "Call ended" || activity.callState.startsWith("Call failed"))
            if (stillEnded && screen == "call") { screen = "home"; tab = "Calls" }
        }
    }

    val color = Palette[accent.coerceIn(Palette.indices)]
    /* AMOLED: pure black background so OLED pixels switch off (Settings → AMOLED black). */
    var amoled by remember { mutableStateOf(prefs.getBoolean("theme:amoled", false)) }
    /* "White" theme: pure white surfaces everywhere (the light counterpart of AMOLED black). */
    var pureWhite by remember { mutableStateOf(prefs.getBoolean("theme:white", false)) }
    var fontScale by remember { mutableFloatStateOf(activity.uiFontScale) }
    /* v1.5.106 — the colour scheme is built ONCE per theme, not on every recomposition.
       A new ColorScheme object is a new value for MaterialTheme, so the old code invalidated
       every Text/Icon on screen whenever any root state changed (typing in the search box, the
       clock, an error message) — that was the main reason the UI felt slow. */
    val scheme = remember(dark, amoled, pureWhite, color) {
        if (dark && amoled) darkColorScheme(primary = color, onPrimary = Color.White, secondary = color, background = Color.Black, surface = Color(0xFF0B0B0D), surfaceVariant = Color(0xFF16171A), onSurface = Color(0xFFF2F5F8), onSurfaceVariant = Color(0xFF9AA6B2), outlineVariant = Color(0xFF2A2D33))
        else if (dark) darkColorScheme(primary = color, onPrimary = Color.White, secondary = color, background = Color(0xFF0F1115), surface = Color(0xFF191D24), surfaceVariant = Color(0xFF232A33), onSurface = Color(0xFFF2F5F8), onSurfaceVariant = Color(0xFF9AA6B2), outlineVariant = Color(0xFF333A45))
        else if (pureWhite) lightColorScheme(primary = color, onPrimary = Color.White, secondary = color, background = Color.White, surface = Color.White, surfaceVariant = Color(0xFFF7F9FC), onSurface = Color(0xFF101828), onSurfaceVariant = Color(0xFF64748B), outlineVariant = Color(0xFFE6EBF1))
        else lightColorScheme(primary = color, onPrimary = Color.White, secondary = color, background = Color(0xFFF1F5F9), surface = Color.White, surfaceVariant = Color(0xFFF1F5F9), onSurface = Color(0xFF141A21), onSurfaceVariant = Color(0xFF64748B), outlineVariant = Color(0xFFE2E8F0))
    }

    /* Paint the status bar (clock / wifi / battery strip) with the app theme
       colour so it looks like part of the header instead of a white band.
       Icons switch to white over the coloured header and to dark over the
       light call screen, so they are always readable. */
    val view = LocalView.current
    val overLockScreen = remember(activity.resumeTick, screen) { activity.callOverLockEnabled() }
    SideEffect {
        val win = (view.context as? android.app.Activity)?.window
        if (win != null) {
            val statusColor = when (screen) {
                "call" -> if (dark && amoled) Color.Black else if (dark) Color(0xFF070C15) else Color(0xFFF6F9FC)
                else -> scheme.surface
            }
            /* Android 15+ (API 35) forces edge-to-edge: statusBarColor is ignored, the strip
               is simply whatever the app draws there. White icons over the light header made
               the clock / network / battery look washed out, so the icons now follow the theme
               (dark icons on a light app, light icons on a dark one) and the bar colour is set
               for the older versions that still honour it. */
            val controller = androidx.core.view.WindowCompat.getInsetsController(win, view)
            if (Build.VERSION.SDK_INT < 35) {
                win.statusBarColor = statusColor.toArgb()
                win.navigationBarColor = scheme.surface.toArgb()
            }
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
            /* Call screen must show over the lock screen and keep the screen on,
               otherwise locking the phone kills the visible call UI / mic. */
            if (screen == "call") {
                win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                activity.applyCallWindow(overLockScreen)
            } else {
                win.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                activity.applyCallWindow(false)
            }
        }
    }

    fun placeCall(route: String, num: String, name: String) {
        val bCfg = BudgetStore.load(context)
        val bSum = computeBudgetSummary(recentCalls, bCfg)
        if ((route == "SIP" || route.startsWith("SIP#")) && bCfg.sipLimitMin > 0 && bSum.sipUsedMin >= bCfg.sipLimitMin) {
            Toast.makeText(context, lx("Monthly SIP minute limit reached (${bSum.sipUsedMin}/${bCfg.sipLimitMin} min)", "মাসিক SIP মিনিট সীমা পূর্ণ (${bSum.sipUsedMin}/${bCfg.sipLimitMin} মি.)"), Toast.LENGTH_LONG).show()
        } else if (route.startsWith("SIM") && bCfg.simLimitMin > 0 && bSum.simUsedMin >= bCfg.simLimitMin) {
            Toast.makeText(context, lx("Monthly SIM minute limit reached (${bSum.simUsedMin}/${bCfg.simLimitMin} min)", "মাসিক SIM মিনিট সীমা পূর্ণ (${bSum.simUsedMin}/${bCfg.simLimitMin} মি.)"), Toast.LENGTH_LONG).show()
        }
        when {
            route == "SIP" || route.startsWith("SIP#") -> {
                activity.activeNumber = num; activity.activeCallName = name
                val idx = route.removePrefix("SIP#").toIntOrNull() ?: -1
                if (activity.startSipCall(num, name, idx)) { screen = "call"; number = "" }   // keypad is cleared once the call starts
            }
            route == "SIM 1" -> { activity.startCellCall(num, 0); number = "" }
            route == "SIM 2" -> { activity.startCellCall(num, 1); number = "" }
        }
    }
    fun requestCall(num: String, name: String, forceSheet: Boolean = false) {
        val clean = num.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (clean.isBlank()) { activity.errorMessage = lx("Enter a phone number first.", "আগে একটি নম্বর লিখুন।"); return }
        if (!forceSheet) {
            val route = activity.routeFor(clean)
            if (route != null) { placeCall(route, clean, name); return }
        }
        val hasSaved = activity.defaultRouteFor(clean) != null
        sheetNumber = clean
        sheetName = name
        sheetDefault = hasSaved
        sheetHadDefault = hasSaved
        showCallSheet = true
    }

    MaterialTheme(colorScheme = scheme) {
      /* Phones get the full width; tablets and landscape get a centred 520dp column
         so the dialer and lists never stretch across a 10" screen. */
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.fillMaxHeight().widthIn(max = 520.dp).fillMaxWidth()) {
        if (screen == "onboard") {
            SipOnboardingScreen(activity,
                onDone = { screen = "home"; tab = "Calls"; activity.applyAccounts(); activity.accountsTick++ },
                onSkip = { screen = "home"; tab = "Calls" },
                onQr = { showQrScanner = true })
        } else if (screen == "call") {
            NativeCallScreen(activity, dark, amoled,
                onTheme = { dark = it; prefs.edit().putBoolean("dark", it).apply() },
                onMinimize = { goHome("Calls") },
                onAnswer = { if (TelecomCallBridge.currentCall != null) activity.answerCellCall() else activity.answerCall() },
                onDecline = {
                    if (TelecomCallBridge.currentCall != null) activity.endCellCall()
                    if (SipEngine.callActive || SipEngine.hasAnySipCall()) activity.endCall()
                    screen = "home"; tab = "Calls"
                },
                onEnd = {
                    if (TelecomCallBridge.currentCall != null) activity.endCellCall()
                    if (SipEngine.callActive || SipEngine.hasAnySipCall()) activity.endCall()
                    screen = "home"; tab = "Calls"
                })
        } else if (screen == "sip") {
            SipAccountsScreen(activity, onBack = { screen = "settings" }, onAdd = { sipFormIndex = -1; screen = "sipform" },
                onWizard = { screen = "onboard" },
                onEdit = { i -> sipFormIndex = i; screen = "sipform" },
                onDelete = { i -> accountToDelete = i },
                onToggle = { i, en -> activity.setAccountEnabled(i, en) },
                onMakeDefault = { i -> activity.setDefaultAccount(i) },
                onScanQr = { showQrScanner = true },
                onShowQr = { acc ->
                    qrShowInfo = Triple(
                        lx("SIP Account QR", "SIP অ্যাকাউন্ট QR"),
                        "${acc.user}@${acc.domain}",
                        QrTools.sipProvisionJson(acc)
                    )
                },
                onRefreshBalance = { acc -> activity.refreshSipBalance(acc, force = true, manual = true) },
                onOpenPortal = { acc -> portalWebAccount = acc },
                onNetwork = { screen = "network" })
        } else if (screen == "network") {
            SipNetworkScreen(activity, onBack = { screen = "sip" })
        } else if (screen == "sipform") {
            SipFormScreen(activity, sipFormIndex, onBack = { screen = "sip" },
                onSave = { entry, idx, portalCfg ->
                    activity.upsertAccount(entry, idx)
                    val k = SipPortalStore.accountKey(entry.user, entry.domain)
                    SipPortalStore.saveConfig(context, k, portalCfg)
                    if (portalCfg.portalUrl.isNotBlank() || portalCfg.balanceApiUrl.isNotBlank()) {
                        activity.refreshSipBalance(entry, force = true, manual = true)
                    }
                    screen = "sip"
                })
        } else if (screen == "smart") {
            SmartFeaturesScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "analytics") {
            CallAnalyticsScreen(recentCalls, onBack = { screen = analyticsReturnTo })
        } else if (screen == "routing") {
            RoutingRulesScreen(onBack = { screen = "settings" })
        } else if (screen == "blf") {
            val defDom = remember(activity.accountsTick, activity.resumeTick) {
                activity.accountsList().firstOrNull { it.isDefault }?.domain
                    ?: activity.accountsList().firstOrNull()?.domain.orEmpty()
            }
            val pickup = remember(activity.resumeTick) { prefs.getString("pbx:pickup", "*8") ?: "*8" }
            BlfBoardScreen(
                defaultDomain = defDom,
                pickupPrefix = pickup,
                onCallExt = { ext, lbl -> requestCall(ext, lbl) },
                onPickupExt = { code -> placeCall("SIP", code, lx("Pickup", "পিকআপ")) },
                onRefreshBlf = { activity.refreshBlf() },
                onBack = { screen = "settings" }
            )
        } else if (screen == "sip_logs") {
            SipLogViewerScreen(onBack = { screen = "settings" })
        } else if (screen == "dialer") {
            val availRoutes = remember(activity.accountsTick, activity.resumeTick) {
                listOf("SIP", "SIM 1", "SIM 2").filter { activity.routeAvailable(it) }
            }
            val balVer = SipPortalStore.version
            val activeAcc = remember(activity.accountsTick, activity.resumeTick) { activity.activeSipAccount() }
            val sipAccLabel = remember(activeAcc) {
                activeAcc?.let { a -> listOf(a.displayName, a.name, a.user).firstOrNull { it.isNotBlank() } } ?: ""
            }
            val dialBalKey = activeAcc?.let { SipPortalStore.accountKey(it.user, it.domain) }.orEmpty()
            val dialBalCfg = remember(dialBalKey, balVer) { SipPortalStore.getConfig(context, dialBalKey) }
            val dialBalInfo = remember(dialBalKey, balVer) { SipPortalStore.getBalance(context, dialBalKey) }
            val dialBalLoading = activity.balanceFetchRequest?.accountKey == dialBalKey && dialBalKey.isNotBlank()
            val dialBalLabel = when {
                dialBalKey.isBlank() || (dialBalCfg.portalUrl.isBlank() && dialBalCfg.balanceApiUrl.isBlank() && dialBalInfo.balanceText.isBlank()) -> ""
                /* A cached balance always wins: refreshing must never blank the chip or the strip. */
                dialBalInfo.balanceText.isNotBlank() && !(dialBalLoading && activity.balanceManual) -> dialBalInfo.balanceText
                dialBalLoading -> lx("Checking…", "দেখছে…")
                else -> lx("Balance", "ব্যালেন্স")
            }
            val favSet = remember(contacts, activity.resumeTick) {
                contacts.filter { c ->
                    val norm = c.number.filter { it.isDigit() || it == '+' }
                    norm.isNotBlank() && prefs.getBoolean("fav:$norm", false)
                }.map { it.number }.toSet()
            }
            DialerScreen(
                number = number,
                onNumber = { number = it },
                contacts = contacts,
                recentCalls = recentCalls,
                favoriteNumbers = favSet,
                availableRoutes = availRoutes,
                sipAccountLabel = sipAccLabel,
                dark = dark,
                amoled = amoled,
                onBack = { screen = "home" },
                onCall = { requestCall(number, "Dialed number") },
                onCallWithRoute = { r ->
                    val clean = number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
                    if (clean.isBlank()) activity.errorMessage = lx("Enter a phone number first.", "আগে একটি নম্বর লিখুন।")
                    else placeCall(r, clean, "Dialed number")
                },
                onVideoCall = {
                    val clean = number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
                    if (clean.isBlank()) {
                        activity.errorMessage = lx("Enter a phone number first.", "আগে একটি নম্বর লিখুন।")
                    } else {
                        val match = contacts.firstOrNull { canonicalDigits(it.number) == canonicalDigits(clean) }?.name ?: "Dialed number"
                        activity.activeNumber = clean; activity.activeCallName = match
                        if (activity.startSipCall(clean, match, video = true)) { screen = "call"; number = "" }
                    }
                },
                onSipChat = { peer, peerName -> sipChatTarget = peer to peerName },
                onOpenContacts = { screen = "home"; tab = "Contacts" },
                onVoicemail = { activity.dialVoicemail() },
                voicemailCount = activity.sipVoicemailCount,
                onScanQr = { showQrScanner = true },
                balanceLabel = dialBalLabel,
                onRefreshBalance = { activity.refreshSipBalance(activeAcc, force = true, manual = true) }
            )
        } else if (screen == "contact" && selected != null) {
            val sel = selected
            if (sel != null) {
                ContactDetailScreen(activity, sel, recentCalls,
                    onBack = { selected = null; screen = "home" },
                    onCall = { requestCall(sel.number, sel.name) },
                    onMessage = { activity.openSms(sel.number) },
                    onSipMessage = { sipChatTarget = sel.number to sel.name },
                    onCallStyle = { stylePerson = sel },
                    onEdit = { activity.openSystemContactEdit(sel.number) },
                    onSpeedDial = { speedDialPerson = sel },
                    onShare = { activity.shareContact(sel.name, sel.number) },
                    onQr = {
                        qrShowInfo = Triple(sel.name, sel.number, QrTools.contactVCard(sel.name, sel.number))
                    },
                    onRemind = { reminderPerson = sel },
                    onOpenNote = { notePerson = sel })
            }
        } else if (screen == "profile") {
            ProfileScreen(activity, onBack = { screen = "settings" }, onTheme = { screen = "theme" }, onSettings = { screen = "settings" }, onNotifications = { activity.openNotificationSettings() })
        } else if (screen == "theme") {
            ThemeScreen(
                selected = accent,
                onSelect = { accent = it; prefs.edit().putInt("accent", it).apply() },
                dark = dark,
                onDark = { dark = it; prefs.edit().putBoolean("dark", it).apply() },
                white = pureWhite,
                onWhite = { pureWhite = it; prefs.edit().putBoolean("theme:white", it).apply() },
                onBack = { screen = "settings" }
            )
        } else if (screen == "blocked") {
            BlockedScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "speeddial") {
            SpeedDialScreen(onBack = { screen = "settings" })
        } else if (screen == "recordings") {
            RecordingsScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "forwarding") {
            ForwardingScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "quality") {
            CallQualityScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "settings") {
            SettingsScreen(activity, dark, { dark = it; prefs.edit().putBoolean("dark", it).apply() },
                onSip = { screen = "sip" }, onTheme = { screen = "theme" }, onProfile = { screen = "profile" },
                onBlocked = { screen = "blocked" }, onRoute = { showRouteDialog = true }, onDialer = { showDialerDialog = true },
                onPower = { activity.openPowerSettings() }, onSpeedDial = { screen = "speeddial" }, onRecordings = { screen = "recordings" }, onForwarding = { screen = "forwarding" }, onQuality = { screen = "quality" },
                onAnalytics = { analyticsReturnTo = "settings"; screen = "analytics" },
                onRoutingRules = { screen = "routing" },
                onSmart = { screen = "smart" },
                onBlf = { screen = "blf" },
                onSipLogs = { screen = "sip_logs" },
                amoled = amoled, onAmoled = { amoled = it; prefs.edit().putBoolean("theme:amoled", it).apply() },
                fontScale = fontScale, onFontScale = { fontScale = it; activity.uiFontScale = it; prefs.edit().putFloat("font:scale", it).apply() },
                onBack = null)
        } else {
            /* Keeps the designer's HTML home alive across tab switches. */
            val webHomeHolder = remember { WebHomeHolder() }
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                /* The bar lives at the end of the content Column (not as a Scaffold overlay):
                   an AndroidView (the HTML home) is drawn above Compose overlays, so a bar
                   stacked *over* the WebView used to be covered by the call log. */
                bottomBar = { }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    /* v1.5.92 — a call that is still running must stay visible after the user
                       presses back. This strip sits in the layout (not as an overlay: an
                       AndroidView is drawn above Compose overlays) right above the HTML home. */
                    if (liveCall) LiveCallBar(activity, dark) { screen = "call" }
                    /* The designer's HTML home stays MOUNTED the whole time: leaving the Calls tab
                       only covers it, so coming back is instant - no WebView re-attach and no
                       white repaint. The tab body is a plain `when` now: the old Crossfade
                       animated two full screens over each other, which is exactly what flashed
                       white for a few milliseconds and made the top of the page look shaky. */
                    val headerBarColor = if (dark) Color(0xFF0B1120) else Color.White
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                    /* ---- Calls layer: always alive, painted behind every other tab ---- */
                    Box(Modifier.fillMaxSize().background(headerBarColor)) {
                        /* The home screen *is* the designer's own file
                           (assets/web/callerx_home.html) rendered in a WebView - same markup,
                           same Tailwind styling, same animations - fed with the real call log,
                           contacts, SIP status and balance. Every tap comes back to native. */
                        val activeAccW = remember(activity.accountsTick, activity.resumeTick) { activity.activeSipAccount() }
                        val balVerW = SipPortalStore.version
                        val balKeyW = activeAccW?.let { SipPortalStore.accountKey(it.user, it.domain) }.orEmpty()
                        val balCfgW = remember(balKeyW, balVerW) { SipPortalStore.getConfig(context, balKeyW) }
                        val balInfoW = remember(balKeyW, balVerW) { SipPortalStore.getBalance(context, balKeyW) }
                        val balLoadingW = activity.balanceFetchRequest?.accountKey == balKeyW && balKeyW.isNotBlank()
                        val balTextW = when {
                            balKeyW.isBlank() || (balCfgW.portalUrl.isBlank() && balCfgW.balanceApiUrl.isBlank() && balInfoW.balanceText.isBlank()) -> ""
                            balLoadingW && (activity.balanceManual || balInfoW.balanceText.isBlank()) -> lx("Checking…", "দেখছে…")
                            balInfoW.balanceText.isNotBlank() -> balInfoW.balanceText
                            else -> lx("Check balance", "ব্যালেন্স দেখুন")
                        }
                        val statusW = when {
                            activeAccW == null -> "none"
                            activity.registered -> "online"
                            else -> "offline"
                        }
                        val accentHex = webColorHex(MaterialTheme.colorScheme.primary)
                        val simOps = remember(activity.resumeTick) {
                            val list = activity.simOperators()
                            (list.getOrNull(0) ?: "") to (list.getOrNull(1) ?: "")
                        }
                        val blockedSnapshot = remember(activity.resumeTick, activity.blockedNumbers().size) {
                            activity.blockedNumbers().toSet()
                        }
                        /* Every enabled SIP line with its own status and portal balance: the
                           call-route sheet offers one card per account (SIP 1, SIP 2, …). */
                        val regStatesNow = SipEngine.accountRegStates.toMap()
                        val sipLinesJson = remember(activity.accountsTick, activity.resumeTick, SipPortalStore.version, regStatesNow) {
                            val arr = org.json.JSONArray()
                            /* "index" is the position in the full account list - the value the
                               app passes back as "SIP#n" when that card is tapped - so it must not
                               be renumbered by the enabled/disabled filter here. */
                            activity.accountsList()
                                .withIndex()
                                .filter { it.value.enabled && it.value.user.isNotBlank() && it.value.domain.isNotBlank() }
                                .forEach { (rawIndex, acc) ->
                                    val k = SipPortalStore.accountKey(acc.user, acc.domain)
                                    val cfg = SipPortalStore.getConfig(context, k)
                                    val info = SipPortalStore.getBalance(context, k)
                                    val hasPortal = cfg.portalUrl.isNotBlank() || cfg.balanceApiUrl.isNotBlank()
                                    arr.put(org.json.JSONObject().apply {
                                        put("index", rawIndex)
                                        put("label", acc.displayName.ifBlank { acc.name }.ifBlank { acc.user })
                                        put("number", acc.user)
                                        put("online", regStatesNow[k] == "ok")
                                        put("balance", if (hasPortal) info.balanceText else "")
                                    })
                                }
                            arr.toString()
                        }
                        /* v1.5.98 — `resumeTick` used to be a key here, so every unrelated tick
                           (blocking a number, deleting one row, coming back to the app) rebuilt the
                           whole page state and re-serialised every call/contact into JSON. That is
                           what made the Calls page and a row tap feel like a 3-second freeze. The
                           data objects below are Compose state themselves, so they still refresh
                           the page when they really change. */
                        val webState = remember(
                            recentCalls, contacts, photoByNumber, dark, pureWhite, statusW, balTextW, accentHex, simOps, blockedSnapshot, sipLinesJson
                        ) {
                            buildWebHomeState(
                                white = pureWhite && !dark,
                                recents = recentCalls,
                                contacts = contacts,
                                photos = photoByNumber,
                                blockedOf = { n -> blockedSnapshot.isNotEmpty() && (blockedSnapshot.contains(canonicalDigits(n)) || blockedSnapshot.contains(n) || activity.isBlockedNumber(n)) },
                                routeFor = { n -> activity.defaultRouteFor(n).orEmpty() },
                                status = statusW,
                                balance = balTextW,
                                dark = dark,
                                accent = accentHex,
                                sim1 = simOps.first,
                                sim2 = simOps.second,
                                sipAccounts = sipLinesJson,
                                time24 = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:time24", false)
                            )
                        }
                        CallerXHomeWeb(
                            holder = webHomeHolder,
                            state = webState,
                            actions = WebHomeActions(
                                callRoute = { number, name, route, setDefault ->
                                    if (setDefault && route.isNotBlank()) activity.setDefaultRoute(number, route)
                                    val clean = number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
                                    if (clean.isBlank()) activity.errorMessage = lx("Enter a phone number first.", "আগে একটি নম্বর লিখুন।")
                                    else placeCall(route, clean, name.ifBlank { clean })
                                },
                                /* The Calls page sheet paints into a WebView layer; when that layer
                                   cannot be shown (some ROM WebViews skip the panel reveal) the page
                                   calls back here and the native sheet - the same one Contacts,
                                   Favorites and the dialer use - opens instead. */
                                chooseLine = { number, name, force ->
                                    val clean = number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
                                    if (clean.isBlank()) activity.errorMessage = lx("Enter a phone number first.", "আগে একটি নম্বর লিখুন।")
                                    else requestCall(clean, name.ifBlank { clean }, forceSheet = force)
                                },
                                dialer = { prefill -> number = prefill; screen = "dialer" },
                                sip = { screen = "sip" },
                                favorites = { tab = "Favorites"; query = "" },
                                /* Called by the chip and by the call-route sheet. `account = null` keeps
                                   it quiet when no balance portal is configured (no error toast on
                                   every call), while still forcing a fresh fetch when it is. */
                                balance = { activity.refreshSipBalance(force = true, manual = true) },
                                analytics = { analyticsReturnTo = "home"; screen = "analytics" },
                                theme = { isDark -> dark = isDark; prefs.edit().putBoolean("dark", isDark).apply() },
                                copy = { text ->
                                    try {
                                        val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        cm.setPrimaryClip(android.content.ClipData.newPlainText("CallerX", text))
                                    } catch (_: Exception) { }
                                },
                                sms = { n -> activity.openSms(n) },
                                block = { n, _, blocked -> activity.setBlocked(n, blocked); activity.resumeTick++ },
                                deleteCall = { n, ts -> activity.deleteCallLogEntry(n, ts); activity.resumeTick++ },
                                deleteHistory = { n -> activity.deleteCallLogNumber(n); activity.resumeTick++ },
                                openApp = { app, n, email ->
                                    try {
                                        if (app == "contact") {
                                            val i = android.content.Intent(android.provider.ContactsContract.Intents.Insert.ACTION)
                                                .setType(android.provider.ContactsContract.RawContacts.CONTENT_TYPE)
                                                .putExtra(android.provider.ContactsContract.Intents.Insert.PHONE, n)
                                            if (email.isNotBlank() && email != n) i.putExtra(android.provider.ContactsContract.Intents.Insert.NAME, email)
                                            context.startActivity(i)
                                        } else {
                                            val raw = n.filter { it.isDigit() }
                                            /* wa.me / t.me need the international form: 017… -> 880 17… */
                                            val digits = when {
                                                raw.startsWith("00") -> raw.drop(2)
                                                raw.startsWith("880") -> raw
                                                raw.startsWith("0") -> "880" + raw.drop(1)
                                                else -> raw
                                            }
                                            val uri = when (app) {
                                                "whatsapp" -> "https://wa.me/$digits"
                                                "telegram" -> "https://t.me/+$digits"
                                                else -> "mailto:$email"
                                            }
                                            context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(uri)))
                                        }
                                    } catch (_: Exception) {
                                        Toast.makeText(context, lx("That app is not installed.", "অ্যাপটি ইনস্টল নেই।"), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ),
                            interactive = tab == "Calls",
                            visible = tab == "Calls",
                            modifier = Modifier.fillMaxSize().statusBarsPadding()
                        )
                    }
                    /* ---- any other tab is drawn on top of the (still running) home page ---- */
                    if (tab != "Calls") {
                        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    /* Starred contacts — used by the search counter, the Favorites tab, Contacts and the Favorites Widget. */
                    val favoriteNumbers = remember(contacts, activity.resumeTick) {
                        val favContacts = contacts.filter { c -> val norm = c.number.filter { it.isDigit() || it == '+' }; prefs.getBoolean("fav:$norm", false) }
                        val arr = JSONArray()
                        favContacts.take(4).forEach { c ->
                            arr.put(JSONObject().apply { put("name", c.name); put("number", c.number) })
                        }
                        prefs.edit().putString("favs:widget", arr.toString()).apply()
                        CallerXFavoritesWidgetProvider.refresh(context)
                        favContacts.map { it.number }.toSet()
                    }
                    if (tab != "Settings") {
                        /* Header = CallerX / SIM 1 · SIM 2 · SIP / full-width search bar,
                           with only "Online" on the right (see HomeHeader). */
                        /* Label under the accent header: the SIP account's own name,
                           "Offline" when no account has been added. */
                        val balVer = SipPortalStore.version
                        val activeAcc = remember(activity.accountsTick, activity.resumeTick) { activity.activeSipAccount() }
                        val sipAccountLabel = remember(activeAcc) {
                            activeAcc?.let { a -> listOf(a.displayName, a.name, a.user).firstOrNull { it.isNotBlank() } } ?: ""
                        }
                        val balKey = activeAcc?.let { SipPortalStore.accountKey(it.user, it.domain) }.orEmpty()
                        val balCfg = remember(balKey, balVer) { SipPortalStore.getConfig(context, balKey) }
                        val balInfo = remember(balKey, balVer) { SipPortalStore.getBalance(context, balKey) }
                        val balLoading = activity.balanceFetchRequest?.accountKey == balKey && balKey.isNotBlank()
                        val headerBalanceLabel = when {
                            balKey.isBlank() || (balCfg.portalUrl.isBlank() && balCfg.balanceApiUrl.isBlank() && balInfo.balanceText.isBlank()) -> ""
                            balInfo.balanceText.isNotBlank() -> balInfo.balanceText
                            balLoading -> lx("Checking…", "দেখছে…")
                            else -> lx("Check balance", "ব্যালেন্স দেখুন")
                        }
                        val hits = when (tab) {
                            "Contacts" -> contacts.count { matchesQuery(it.name, it.number, debouncedQuery) }
                            "Favorites" -> contacts.count { p -> p.number in favoriteNumbers && matchesQuery(p.name, p.number, debouncedQuery) }
                            "Messages" -> messages.count { matchesQuery(it.first, it.first, debouncedQuery) || it.second.contains(debouncedQuery, true) }
                            else -> recentCalls.count { matchesQuery(it.name, it.number, debouncedQuery) }
                        }
                        /* Unseen missed calls (last 24 h) -> red bubble on the header avatar. */
                        val hdrMissedSeen = remember(activity.resumeTick, recentCalls) { activity.missedSeenAt() }
                        val hdrMissed = remember(recentCalls, hdrMissedSeen) {
                            val dayAgo = System.currentTimeMillis() - 24L * 3600 * 1000
                            recentCalls.count { it.callType == CallLog.Calls.MISSED_TYPE && it.ts >= dayAgo && it.ts > hdrMissedSeen }
                        }
                        HomeHeader(
                            badgeCount = hdrMissed,
                            onSettings = { tab = "Settings"; query = "" },
                            tab = tab,
                            online = activity.registered,
                            accountLabel = sipAccountLabel,
                            balanceLabel = headerBalanceLabel,
                            balanceLoading = balLoading,
                            onRefreshBalance = { activity.refreshSipBalance(activeAcc, force = true, manual = true) },
                            dark = dark,
                            query = query,
                            onQuery = { query = it },
                            focus = searchFocus,
                            recentSearches = recentSearches,
                            onPickRecent = { q -> query = q },
                            onClearRecent = { prefs.edit().remove("search:recent").apply(); recentSearches = emptyList() },
                            onDialer = { screen = "dialer" },
                            onSearchDone = { if (query.isNotBlank()) { saveRecentSearch(prefs, query); recentSearches = loadRecentSearches(prefs); searchTick++ }; keyboardController?.hide() },
                            resultText = if (debouncedQuery.isBlank()) "" else "$hits result${if (hits == 1) "" else "s"}",
                            onSip = { showSipInfo = true }
                        )
                    }
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        when (tab) {
                            "Calls" -> CallsTab(recentCalls, contacts, photoByNumber, filter, { filter = it }, debouncedQuery,
                                onAvatar = { p -> selected = p; screen = "contact" },
                                onCall = { p -> requestCall(p.number, p.name) },
                                onMessage = { p -> activity.openSms(p.number) },
                                onSpeedDial = { p -> speedDialPerson = p },
                                onQuickReply = { p -> quickReplyPerson = p },
                                onShare = { p -> activity.shareContact(p.name, p.number) },
                                onDeleteRow = { p -> activity.deleteCallLogEntry(p.number, p.ts) },
                                onClearHistory = { activity.clearCallHistory() }, onKeypad = { screen = "dialer" },
                                onDeleteNumber = { p -> activity.deleteCallLogNumber(p.number) },
                                onBlock = { p -> activity.setBlocked(p.number, !activity.isBlockedNumber(p.number)) },
                                isBlocked = { p -> activity.isBlockedNumber(p.number) },
                                onAddContact = { p -> openAddContact(context, p.number, p.name) },
                                onNote = { p -> notePerson = p },
                                onRemind = { p -> reminderPerson = p },
                                onAnalytics = { analyticsReturnTo = "home"; screen = "analytics" })
                            "Favorites" -> FavoritesTab(
                                contacts.filter { it.number in favoriteNumbers },
                                favoriteNumbers,
                                photoByNumber,
                                onOpen = { p -> selected = p; screen = "contact" },
                                onCall = { p -> requestCall(p.number, p.name) },
                                onMessage = { p -> activity.openSms(p.number) },
                                onUnstar = { p -> val norm = p.number.filter { it.isDigit() || it == '+' }; prefs.edit().putBoolean("fav:$norm", false).apply(); activity.resumeTick++ },
                                onBrowseContacts = { tab = "Contacts"; query = "" })
                            "Contacts" -> {
                                ContactsTab(contacts, debouncedQuery, favoriteNumbers,
                                    onOpen = { p -> selected = p; screen = "contact" },
                                    onCall = { p -> requestCall(p.number, p.name) },
                                    onMessage = { p -> activity.openSms(p.number) },
                                    onSpeedDial = { p -> speedDialPerson = p },
                                    onNewContact = { openAddContact(context) })
                            }
                            "Messages" -> MessagesTab(activity, messages, debouncedQuery, onCall = { num -> requestCall(num, num) }, onOpenSipChat = { peer, nm -> sipChatTarget = peer to nm })
                            else -> SettingsScreen(activity, dark, { dark = it; prefs.edit().putBoolean("dark", it).apply() },
                                onSip = { screen = "sip" }, onTheme = { screen = "theme" }, onProfile = { screen = "profile" },
                                onBlocked = { screen = "blocked" }, onRoute = { showRouteDialog = true }, onDialer = { showDialerDialog = true },
                                onPower = { activity.openPowerSettings() }, onSpeedDial = { screen = "speeddial" }, onRecordings = { screen = "recordings" }, onForwarding = { screen = "forwarding" }, onQuality = { screen = "quality" },
                                onAnalytics = { analyticsReturnTo = "settings"; screen = "analytics" },
                                onRoutingRules = { screen = "routing" },
                                onSmart = { screen = "smart" },
                                onBlf = { screen = "blf" },
                                onSipLogs = { screen = "sip_logs" },
                                amoled = amoled, onAmoled = { amoled = it; prefs.edit().putBoolean("theme:amoled", it).apply() },
                                fontScale = fontScale, onFontScale = { fontScale = it; activity.uiFontScale = it; prefs.edit().putFloat("font:scale", it).apply() },
                                onBack = null)
                        }
                    }
                        }
                    }
                    }

                    AppNavBar(tab = tab, updateBadge = activity.updateInfo != null) { key -> tab = key; query = "" }
                }
            }
        }

        if (showCallSheet) {
            CallSheetDialog(activity, sheetNumber, sheetName, sheetDefault, dark, { sheetDefault = it },
                onDismiss = { showCallSheet = false },
                onChoose = { route ->
                    val setDef = sheetDefault
                    val hadDef = sheetHadDefault
                    showCallSheet = false
                    if (setDef) activity.setDefaultRoute(sheetNumber, route)
                    else if (hadDef) activity.clearContactRoute(sheetNumber)
                    placeCall(route, sheetNumber, sheetName)
                })
        }
        /* Quick replies: prefilled SMS to the caller, no extra permission needed. */
        val qrPerson = quickReplyPerson
        if (qrPerson != null) {
            val templates = listOf(
                "I'm in a call, will call you back in a few minutes.",
                "Can't talk right now. Please message me.",
                "On my way, see you soon."
            )
            AlertDialog(
                onDismissRequest = { quickReplyPerson = null },
                title = { Text("Quick reply to ${qrPerson.name}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        templates.forEach { t ->
                            Surface(
                                onClick = { activity.openSmsWithText(qrPerson.number, t); quickReplyPerson = null },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(t, Modifier.padding(horizontal = 12.dp, vertical = 10.dp), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { quickReplyPerson = null }) { Text("Cancel") } }
            )
        }

        /* Speed-dial picker: choose 1-9 for the number from the overflow menu. */
        val spPerson = speedDialPerson
        if (spPerson != null) {
            AlertDialog(
                onDismissRequest = { speedDialPerson = null },
                title = { Text("Speed dial for ${spPerson.name}") },
                text = {
                    Column {
                        Text(spPerson.number, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Hold a key in the dial pad to call it.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..9).forEach { d ->
                                Surface(
                                    onClick = {
                                        prefs.edit().putString("speed:$d", spPerson.number).apply()
                                        speedDialPerson = null
                                        Toast.makeText(context, "Speed dial $d → ${spPerson.number}", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("$d", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { speedDialPerson = null }) { Text("Cancel") } }
            )
        }
        if (showSipInfo) {
            val accounts = remember(activity.accountsTick, activity.resumeTick) { activity.accountsList() }
            val acc = accounts.firstOrNull { it.isDefault } ?: accounts.firstOrNull { it.enabled } ?: accounts.firstOrNull()
            val balVer = SipPortalStore.version
            val accKey = acc?.let { SipPortalStore.accountKey(it.user, it.domain) }.orEmpty()
            val portalCfg = remember(accKey, balVer) { SipPortalStore.getConfig(context, accKey) }
            val balInfo = remember(accKey, balVer) { SipPortalStore.getBalance(context, accKey) }
            val balLoading = activity.balanceFetchRequest?.accountKey == accKey && accKey.isNotBlank()
            AlertDialog(
                onDismissRequest = { showSipInfo = false },
                title = { Text(if (acc == null) lx("SIP status", "SIP অবস্থা") else (acc.displayName.ifBlank { acc.name }).ifBlank { acc.user }) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            if (acc == null) lx("No SIP account added", "কোনো SIP অ্যাকাউন্ট যোগ করা নেই")
                            else if (activity.registered) lx("Online · registered", "অনলাইন · রেজিস্টার্ড")
                            else lx("Offline · connecting", "অফলাইন · সংযোগ হচ্ছে"),
                            fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                            color = if (acc == null) Color(0xFFD64545) else if (activity.registered) Color(0xFF1E7E52) else Color(0xFFD47622)
                        )
                        if (acc != null) {
                            Text("${acc.user}@${acc.domain}:${acc.port} · ${acc.transport.uppercase()}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Registration refresh 300 s · keepalive 15 s · Opus 16 kHz mono", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (portalCfg.portalUrl.isNotBlank() || portalCfg.balanceApiUrl.isNotBlank() || balInfo.balanceText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                ) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.AccountBalanceWallet, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                when {
                                                    balInfo.balanceText.isNotBlank() -> "${lx("Balance", "ব্যালেন্স")}: ${balInfo.balanceText}"
                                                    balLoading -> lx("Checking balance…", "ব্যালেন্স দেখা হচ্ছে…")
                                                    else -> lx("Portal connected", "পোর্টাল সংযুক্ত")
                                                },
                                                fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f)
                                            )
                                            TextButton(onClick = { activity.refreshSipBalance(acc, force = true, manual = true) }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                                Text(lx("Refresh", "রিফ্রেশ"), fontSize = 11.5.sp)
                                            }
                                        }
                                        if (balInfo.updatedAt > 0L) {
                                            Text("${lx("Updated", "আপডেট")}: ${formatBalanceAge(balInfo.updatedAt)}", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        } else if (balInfo.status == "error" && balInfo.errorNote.isNotBlank()) {
                                            Text(balInfo.errorNote, fontSize = 10.5.sp, color = Color(0xFFD64545))
                                        }
                                        if (portalCfg.portalUrl.isNotBlank()) {
                                            TextButton(
                                                onClick = { showSipInfo = false; portalWebAccount = acc },
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Icon(Icons.Filled.Language, null, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(lx("Open full portal (CDR / history)", "সম্পূর্ণ পোর্টাল খুলুন (কল হিস্টরি)"), fontSize = 11.5.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Text(activity.registrationMessage, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                latencyText.ifBlank { lx("Server latency: not measured", "সার্ভার ল্যাটেন্সি: মাপা হয়নি") },
                                fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                if (acc == null) return@TextButton
                                latencyText = lx("Measuring…", "মাপা হচ্ছে…")
                                val host = acc.domain
                                val port = acc.port.toIntOrNull() ?: if (acc.transport.equals("tls", true)) 5061 else 5060
                                netScope.launch {
                                    val ms = withContext(Dispatchers.IO) {
                                        try {
                                            val started = System.currentTimeMillis()
                                            java.net.Socket().use { sock ->
                                                sock.connect(java.net.InetSocketAddress(host, port), 3000)
                                                System.currentTimeMillis() - started
                                            }
                                        } catch (_: Exception) { -1L }
                                    }
                                    latencyText = if (ms >= 0) "Server latency: $ms ms · $host:$port" else "Server unreachable ($host:$port)"
                                }
                            }) { Text(lx("Measure", "মাপুন"), fontSize = 11.5.sp, maxLines = 1, softWrap = false) }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showSipInfo = false; screen = "sip" }) { Text(lx("Manage accounts", "অ্যাকাউন্ট পরিচালনা")) } },
                dismissButton = { TextButton(onClick = { showSipInfo = false }) { Text(lx("Close", "বন্ধ")) } }
            )
        }
        if (showRouteDialog) {
            val current = activity.defaultRoute()
            AlertDialog(onDismissRequest = { showRouteDialog = false },
                title = { Text("Default call route") },
                text = { Column { Text("Calls always start from this route without asking again.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp); Spacer(Modifier.height(10.dp))
                    listOf("SIP", "SIM 1", "SIM 2").forEach { r ->
                        val enabled = activity.routeAvailable(r)
                        TextButton(onClick = { activity.setDefaultRoute(null, r); showRouteDialog = false }, enabled = enabled) {
                            Text(if (current == r) "$r  ✓" else r, color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    TextButton(onClick = { activity.clearDefaultRoute(); showRouteDialog = false }) { Text("Clear default (ask every time)", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } },
                confirmButton = { TextButton(onClick = { showRouteDialog = false }) { Text("Close") } })
        }
        if (showDialerDialog) {
            AlertDialog(onDismissRequest = { showDialerDialog = false },
                title = { Text("Dialer & permissions") },
                text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (activity.isDefaultDialer()) "CallerX is your default dialer." else "CallerX is not the default dialer yet.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { activity.requestDefaultDialer(); showDialerDialog = false }) { Text("Set CallerX as default dialer") }
                    TextButton(onClick = { activity.requestStartupPermissions(); showDialerDialog = false }) { Text("Grant all permissions") }
                    TextButton(onClick = { activity.requestSmsPermission(); showDialerDialog = false }) { Text("Grant SMS access") }
                } },
                confirmButton = { TextButton(onClick = { showDialerDialog = false }) { Text("Close") } })
        }
        if (accountToDelete >= 0) {
            val acc = activity.accountsList().getOrNull(accountToDelete)
            AlertDialog(onDismissRequest = { accountToDelete = -1 },
                title = { Text("Delete SIP account") },
                text = { Text("Remove “${acc?.name?.ifBlank { acc?.user ?: "account" }}” from CallerX?") },
                confirmButton = { TextButton(onClick = { activity.removeAccount(accountToDelete); accountToDelete = -1 }) { Text("Delete", color = Color(0xFFD64545)) } },
                dismissButton = { TextButton(onClick = { accountToDelete = -1 }) { Text("Cancel") } })
        }
        if (showError && activity.errorMessage.isNotBlank()) AlertDialog(onDismissRequest = { showError = false; activity.errorMessage = "" }, title = { Text("CallerX") }, text = { Text(activity.errorMessage) }, confirmButton = { TextButton(onClick = { showError = false; activity.errorMessage = "" }) { Text("OK") } })
        if (showWelcome) AlertDialog(
            onDismissRequest = { showWelcome = false; prefs.edit().putBoolean("permission-intro-seen", true).apply() },
            title = { Text(lx("Allow CallerX permissions", "CallerX অনুমতি দিন")) },
            text = { Text(lx("Phone, call log, contacts, microphone, and notification permissions let CallerX show your call history and make SIP/SIM calls. Android will ask you to allow each permission.", "কল, কল লগ, কন্টাক্ট, মাইক্রোফোন ও নোটিফিকেশন অনুমতি দিলে CallerX সঠিকভাবে কল লগ দেখাতে এবং SIP/SIM কল করতে পারবে।")) },
            confirmButton = { TextButton(onClick = { showWelcome = false; prefs.edit().putBoolean("permission-intro-seen", true).apply(); activity.requestStartupPermissionsDeferred() }) { Text(lx("Continue", "চালিয়ে যান")) } },
            dismissButton = { TextButton(onClick = { showWelcome = false; prefs.edit().putBoolean("permission-intro-seen", true).apply() }) { Text(lx("Not now", "এখন নয়")) } }
        )

        /* Update available: shown once per version, dismissible, with progress while downloading. */
        if (activity.showUpdateDialog) {
            val info = activity.updateInfo
            AlertDialog(
                onDismissRequest = { activity.snoozeUpdate() },
                title = { Text(if (info != null) "Update available · v${info.version}" else "Update") },
                text = {
                    Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                        Text(
                            "Installed: v${activity.installedVersion()}. The APK is downloaded inside CallerX and handed to the Android installer — your SIP accounts, recordings and backups stay untouched.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (info != null && info.notes.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(info.notes.take(1200), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                        if (activity.updateDownloading) {
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(progress = { activity.updateProgress }, modifier = Modifier.fillMaxWidth())
                            Text("Downloading… ${(activity.updateProgress * 100).toInt()}%", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                        }
                        if (activity.updateStatus.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(activity.updateStatus, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        if (activity.updateReadyApk.isNotBlank() && !activity.updateDownloading) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Downloaded and verified on this phone - only the Android install confirmation is left.",
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (UpdateInstallState.lastStatus.startsWith("failed")) {
                            Spacer(Modifier.height(6.dp))
                            Text(UpdateInstallState.lastStatus, fontSize = 11.sp, color = Color(0xFFD64545))
                        }
                    }
                },
                confirmButton = {
                    TextButton(enabled = !activity.updateDownloading, onClick = { activity.startUpdateDownload() }) {
                        Text(
                            when {
                                activity.updateDownloading -> "Downloading…"
                                activity.updateReadyApk.isNotBlank() -> "Install now"
                                else -> "Update now"
                            }
                        )
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = { activity.snoozeUpdate() }) { Text("Later") }
                        if (info != null) TextButton(onClick = {
                            try {
                                activity.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(info.pageUrl)))
                            } catch (_: Exception) { }
                        }) { Text("Release page") }
                    }
                }
            )
        }
        /* Android asks once for "install unknown apps" before any in-app update can run. */
        if (activity.updateNeedsPermission) {
            AlertDialog(
                onDismissRequest = { activity.updateNeedsPermission = false },
                title = { Text("Allow CallerX to install updates") },
                text = { Text("Android requires one extra permission for in-app updates. Tap Open settings → allow \"Install unknown apps\" for CallerX → come back and press Update now. After this, updating takes two taps.", fontSize = 12.5.sp) },
                confirmButton = {
                    TextButton(onClick = { activity.updateNeedsPermission = false; activity.openInstallPermission() }) { Text("Open settings") }
                },
                dismissButton = { TextButton(onClick = { activity.updateNeedsPermission = false }) { Text("Cancel") } }
            )
        }
        val np = notePerson
        if (np != null) {
            CallNoteDialog(
                number = np.number,
                name = np.name,
                onDismiss = { notePerson = null },
                onChanged = {
                    activity.resumeTick++
                    if (CloudSyncHelper.autoSyncEnabled(context)) {
                        Thread { try { CloudSyncHelper.syncNow(context) } catch (_: Exception) { } }.start()
                    }
                }
            )
        }
        val chatPeer = sipChatTarget
        if (chatPeer != null) {
            SipChatDialog(
                initialPeer = chatPeer.first,
                initialName = chatPeer.second,
                onSendSip = { peer, txt -> activity.sendSipMessage(peer, txt) },
                onCallPeer = { peer -> requestCall(peer, chatPeer.second.ifBlank { peer }) },
                onDismiss = { sipChatTarget = null }
            )
        }
        val spStyle = stylePerson
        if (spStyle != null) {
            ContactStyleDialog(
                number = spStyle.number,
                name = spStyle.name,
                onPickRingtone = { activity.pickRingtoneForContact(spStyle.number) },
                onDismiss = { stylePerson = null; activity.resumeTick++ }
            )
        }
        val rp = reminderPerson
        if (rp != null) {
            ReminderPickerDialog(
                number = rp.number,
                name = rp.name,
                onDismiss = { reminderPerson = null }
            )
        }
        val qr = qrShowInfo
        if (qr != null) {
            QrShowDialog(
                title = qr.first,
                subtitle = qr.second,
                payload = qr.third,
                onDismiss = { qrShowInfo = null }
            )
        }
        if (showQrScanner) {
            QrScannerDialog(
                onResult = { res ->
                    showQrScanner = false
                    when (res) {
                        is QrParseResult.SipProvision -> {
                            /* scanning the same QR twice updates the account instead of adding a second copy */
                            val dup = activity.accountsList().indexOfFirst {
                                it.user.trim().equals(res.account.user.trim(), true) && it.domain.trim().equals(res.account.domain.trim(), true)
                            }
                            activity.upsertAccount(res.account, dup)
                            activity.errorMessage = lx("SIP account ${res.account.user}@${res.account.domain} imported!", "SIP অ্যাকাউন্ট ${res.account.user}@${res.account.domain} যোগ করা হয়েছে!")
                        }
                        is QrParseResult.ContactOrNumber -> {
                            number = res.number
                            screen = "dialer"
                            Toast.makeText(context, "${res.name}: ${res.number}", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onDismiss = { showQrScanner = false }
            )
        }
        val pAcc = portalWebAccount
        if (pAcc != null) {
            val pKey = SipPortalStore.accountKey(pAcc.user, pAcc.domain)
            val pCfg = remember(pKey, SipPortalStore.version) { SipPortalStore.getConfig(context, pKey) }
            SipPortalWebDialog(
                accountKey = pKey,
                config = pCfg,
                sipUser = pAcc.user,
                sipPass = pAcc.pass,
                onDismiss = { portalWebAccount = null }
            )
        }
        SipBalanceBackgroundWorker(
            request = activity.balanceFetchRequest,
            onFinished = { activity.finishBalanceFetch() }
        )
        /* PIN / Biometric lock sits on top of everything except a live call: an incoming or ongoing call
           must never be hidden behind the app-lock keypad. */
        val bioEnabled = remember(activity.resumeTick) { prefs.getBoolean("setting:biometricLock", false) && activity.canUseBiometric() }
        if (appPin.isNotBlank() && !unlocked && !(screen == "call" && activity.pinSkipDuringCall())) {
            LaunchedEffect(unlocked, bioEnabled) {
                if (bioEnabled && !unlocked) {
                    activity.authenticateBiometric { unlocked = true; pinInput = "" }
                }
            }
            LockScreen(
                pinLength = appPin.length,
                input = pinInput,
                showBiometric = bioEnabled,
                onBiometric = { activity.authenticateBiometric { unlocked = true; pinInput = "" } },
                onDigit = { d ->
                    if (pinInput.length < appPin.length) {
                        val next = pinInput + d
                        if (next.length == appPin.length) {
                            if (next == appPin) { unlocked = true; pinInput = "" }
                            else { pinInput = ""; Toast.makeText(context, "Wrong PIN", Toast.LENGTH_SHORT).show() }
                        } else pinInput = next
                    }
                },
                onBackspace = { pinInput = pinInput.dropLast(1) }
            )
        }

            /* v1.5.92 — same "call is running" strip on every screen that is not the call
               screen and not the WebView home (which has its own copy inside its column). */
            if (liveCall && screen != "call" && screen != "home") {
                Box(Modifier.fillMaxWidth().align(Alignment.TopCenter)) {
                    LiveCallBar(activity, dark) { screen = "call" }
                }
            }
            }
      }
}
}

/* ---------------------------------------------------------------------------
   v1.5.92 — "a call is running" strip. Shown on every screen except the call
   screen, for SIP and cellular calls alike, so pressing back never hides the
   fact that the line is still busy. One tap goes straight back to the call.
   --------------------------------------------------------------------------- */
@Composable
private fun LiveCallBar(activity: MainActivity, dark: Boolean, onOpen: () -> Unit) {
    val cell = TelecomCallBridge.currentCall != null
    val number = if (cell) TelecomCallBridge.remoteNumber else activity.activeNumber
    val name = if (cell) {
        try { activity.contactNameForNumber(number) } catch (_: Throwable) { "" }
    } else activity.activeCallName
    val stateText = if (cell) TelecomCallBridge.state else activity.callState
    val started = if (cell) TelecomCallBridge.callStartedAt else activity.callStartedAt
    val connected = if (cell) TelecomCallBridge.callConnected else activity.callConnected
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(500); now = System.currentTimeMillis() } }
    val secs = if (connected && started > 0L) ((now - started) / 1000).coerceAtLeast(0) else -1L
    val timer = if (secs >= 0) String.format(" %02d:%02d", secs / 60, secs % 60) else ""
    val incoming = stateText.startsWith("Incoming")
    val green = Color(0xFF10B981)
    Surface(
        color = green.copy(alpha = if (dark) 0.22f else 0.14f),
        modifier = Modifier.fillMaxWidth().clickable { onOpen() }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(green))
            Column(Modifier.weight(1f)) {
                Text(
                    if (incoming) lx("Incoming call · tap to open", "ইনকামিং কল · খুলতে ট্যাপ করুন")
                    else lx("Call in progress$timer", "কল চলছে$timer"),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    when {
                        name.isNotBlank() && number.isNotBlank() && name != number -> "$name · $number"
                        name.isNotBlank() -> name
                        number.isNotBlank() -> number
                        else -> if (cell) lx("Phone call", "ফোন কল") else lx("SIP call", "SIP কল")
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                lx("Return", "ফিরুন"),
                color = Color(0xFF047857),
                fontSize = 11.5.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

/* ---------------------------------------------------------------------------
   Bottom navigation, styled after the HTML design: white bar, the selected item
   gets a soft blue pill behind its icon, blue label (Truecaller/design look).
   --------------------------------------------------------------------------- */
@Composable
private fun AppNavBar(tab: String, updateBadge: Boolean = false, onSelect: (String) -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val inactive = MaterialTheme.colorScheme.onSurfaceVariant
    val items = listOf(
        Triple("Calls", lx("Calls", "কল"), Icons.Filled.Call),
        Triple("Favorites", lx("Favorites", "প্রিয়"), Icons.Filled.Star),
        Triple("Contacts", lx("Contacts", "কন্টাক্ট"), Icons.Filled.Contacts),
        Triple("Messages", lx("Messages", "মেসেজ"), Icons.AutoMirrored.Filled.Message),
        Triple("Settings", lx("Settings", "সেটিংস"), Icons.Filled.Settings)
    )
    Surface(color = surface, shadowElevation = 14.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (key, label, icon) ->
                val selected = tab == key
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { onSelect(key) }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.width(56.dp).height(27.dp).clip(RoundedCornerShape(50))
                            .background(if (selected) accent.copy(alpha = 0.13f) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(icon, label, tint = if (selected) accent else inactive, modifier = Modifier.size(21.dp))
                            if (key == "Settings" && updateBadge) {
                                Box(
                                    Modifier.offset(x = 6.dp, y = (-6).dp).size(9.dp)
                                        .clip(CircleShape).background(Color(0xFFE0453D))
                                )
                            }
                        }
                    }
                    Text(
                        label, fontSize = 10.5.sp, maxLines = 1,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) accent else inactive,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

/* ---------------------------------------------------------------------------------------
   ONE header geometry for the whole app.
   The HTML home screen (callerx_home.html) draws its sticky header with pt-3.5 (14px),
   a 52px pill and pb-2.5 (10px) = 76px below the status bar. Every Compose header uses the
   same numbers, so going from Calls to Contacts / Favorites / Messages / Settings or into a
   sub-page never moves or resizes the heading.
   --------------------------------------------------------------------------------------- */
private val HeaderBarHeight = 76.dp     /* 14 + 52 + 10, status bar excluded */
private val HeaderPillHeight = 52.dp
private val HeaderInnerPad = 14.dp

/* Back-arrow bar used by every sub-page: identical height, padding and title size. */
@Composable
private fun AppTopBar(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .height(HeaderBarHeight)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, lx("Back", "ফিরুন"), tint = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            title,
            modifier = Modifier.padding(horizontal = 56.dp),
            textAlign = TextAlign.Center,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.4).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
            trailing?.invoke()
        }
    }
}

@Composable
private fun HomeHeader(
    tab: String,
    online: Boolean,
    accountLabel: String,
    balanceLabel: String = "",
    balanceLoading: Boolean = false,
    onRefreshBalance: () -> Unit = {},
    dark: Boolean,
    query: String,
    onQuery: (String) -> Unit,
    focus: FocusRequester,
    onSearchDone: () -> Unit,
    resultText: String,
    recentSearches: List<String>,
    onPickRecent: (String) -> Unit,
    onClearRecent: () -> Unit = {},
    onDialer: () -> Unit = {},
    onSip: () -> Unit,
    badgeCount: Int = 0,
    onSettings: () -> Unit = {}
) {
    /* The same "unified search bar" as the HTML home screen: one rounded pill that holds
       the account avatar, the app wordmark (or the search field once you tap it), the
       balance chip and the overflow menu. Identical on Contacts / Favorites / Messages. */
    val context = LocalContext.current
    val appName = try { context.getString(R.string.app_name) } catch (_: Exception) { "CallerX" }
    val surface = MaterialTheme.colorScheme.surface
    val textMain = MaterialTheme.colorScheme.onSurface
    val textSoft = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant
    var menuOpen by remember { mutableStateOf(false) }
    var typing by remember { mutableStateOf(false) }
    LaunchedEffect(query) { if (query.isNotEmpty()) typing = true }
    Column(
        Modifier.fillMaxWidth().background(surface).statusBarsPadding()
            /* 14 + 52 + 10 = the same 76dp the HTML header uses (no drift between tabs). */
            .padding(start = HeaderInnerPad, end = HeaderInnerPad, top = HeaderInnerPad, bottom = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = surface,
            border = BorderStroke(1.dp, outline.copy(alpha = 0.9f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.fillMaxWidth().height(HeaderPillHeight).padding(start = 5.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AccountBadge(online = online, label = accountLabel, onClick = onSip)
                Box(
                    Modifier.weight(1f).padding(horizontal = 6.dp).clickable {
                        /* The field is always composed - focus only works once it exists,
                           which is why search felt dead on the other tabs. */
                        typing = true
                        try { focus.requestFocus() } catch (_: Exception) { }
                    },
                    contentAlignment = Alignment.Center
                ) {
                    BasicTextField(
                        value = query,
                        onValueChange = onQuery,
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 14.5.sp, color = textMain, textAlign = TextAlign.Center),
                        cursorBrush = SolidColor(accent),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchDone() }),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus)
                            .onFocusChanged { st -> if (st.isFocused) typing = true else if (query.isBlank()) typing = false }
                    )
                    if (query.isEmpty()) {
                        if (!typing) {
                            /* Same wordmark as the HTML header: dark word, accent-coloured X. */
                            val brandBase = if (appName.length > 1 && appName.endsWith("X")) appName.dropLast(1) else appName
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Text(
                                    brandBase, textAlign = TextAlign.Center,
                                    fontSize = 18.sp, fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.5).sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    color = textMain
                                )
                                if (brandBase != appName) {
                                    Text(
                                        appName.takeLast(1), textAlign = TextAlign.Center,
                                        fontSize = 18.sp, fontWeight = FontWeight.Black,
                                        letterSpacing = (-0.5).sp, maxLines = 1, color = accent
                                    )
                                }
                            }
                        } else {
                            Text(
                                lx("Search name, number or T9", "নাম, নম্বর বা T9 খুঁজুন"),
                                fontSize = 13.5.sp, color = textSoft, maxLines = 1,
                                overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                if (query.isNotEmpty()) {
                    Surface(onClick = { onQuery("") }, shape = CircleShape, color = Color.Transparent, modifier = Modifier.size(28.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Close, lx("Clear search", "সার্চ মুছুন"), tint = textSoft, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (balanceLabel.isNotBlank()) {
                    HeaderBalanceChip(label = balanceLabel, loading = balanceLoading, onClick = onRefreshBalance)
                }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.MoreVert, lx("More options", "আরও অপশন"), tint = textSoft, modifier = Modifier.size(19.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.AccountCircle, null, modifier = Modifier.size(18.dp)) },
                            text = { Text(lx("SIP account", "SIP একাউন্ট")) },
                            onClick = { menuOpen = false; onSip() }
                        )
                        if (balanceLabel.isNotBlank()) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Filled.AccountBalanceWallet, null, modifier = Modifier.size(18.dp)) },
                                text = { Text(lx("Refresh balance", "ব্যালেন্স রিফ্রেশ")) },
                                onClick = { menuOpen = false; onRefreshBalance() }
                            )
                        }
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Dialpad, null, modifier = Modifier.size(18.dp)) },
                            text = { Text(lx("Keypad", "কীপ্যাড")) },
                            onClick = { menuOpen = false; onDialer() }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Settings, null, modifier = Modifier.size(18.dp)) },
                            text = { Text(lx("Settings", "সেটিংস")) },
                            onClick = { menuOpen = false; onSettings() }
                        )
                    }
                }
            }
        }
        if (query.isBlank() && recentSearches.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                recentSearches.take(4).forEach { q ->
                    Surface(onClick = { onPickRecent(q) }, shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.08f)) {
                        Row(Modifier.padding(horizontal = 9.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.History, null, tint = textSoft, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(q, fontSize = 10.5.sp, color = textSoft, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 110.dp))
                        }
                    }
                }
                Surface(onClick = onClearRecent, shape = RoundedCornerShape(50), color = surface) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Close, lx("Clear history", "হিস্টরি মুছুন"), tint = textSoft.copy(alpha = 0.8f), modifier = Modifier.size(11.dp))
                    }
                }
            }
        }
        if (resultText.isNotBlank()) {
            Text(resultText, fontSize = 10.5.sp, color = textSoft,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp), maxLines = 1)
        }
    }
}

/* ONE balance pill for every header (Calls / Favorites / Contacts / Messages / Settings /
   sub-pages): accent tint, hairline border, 11dp wallet glyph, 9.5sp tabular text - the same
   shape the HTML header draws, only a little smaller than the old per-page variants. */
@Composable
private fun HeaderBalanceChip(
    label: String,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    /* Pixel copy of the Calls page pill (`#balance-btn`): 18dp tall, 6dp side padding, 3dp gap,
       10dp wallet glyph, 10sp semibold text, accent tint at 14 % with a matching hairline edge.
       Same numbers on every tab and sub-page. */
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.14f)),
        modifier = Modifier.padding(end = 2.dp)
    ) {
        Row(
            Modifier.height(18.dp).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(color = accent, strokeWidth = 1.3.dp, modifier = Modifier.size(10.dp))
            } else {
                Icon(
                    Icons.Filled.AccountBalanceWallet, lx("SIP Balance", "SIP ব্যালেন্স"),
                    tint = accent, modifier = Modifier.size(10.dp)
                )
            }
            Text(
                label, fontSize = 10.sp, lineHeight = 10.sp, fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp, color = accent,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 66.dp)
            )
        }
    }
}

/* Round account avatar for the header: the initial with a soft breathing ring, a status
   light at the bottom-right (green online / amber offline / red no account) and the unseen
   missed-call count in a red bubble on the top-right. */
@Composable
private fun AccountBadge(online: Boolean, label: String, onClick: () -> Unit) {
    val surface = MaterialTheme.colorScheme.surface
    val trimmed = label.trim()
    val dot = when {
        trimmed.isBlank() -> Color(0xFFE05B5B)
        online -> Color(0xFF27AE60)
        else -> Color(0xFFF0A33A)
    }
    /* Exactly the home screen's animated avatar (callerx_home.html `#default-animated-avatar`):
       emerald breathing ring, blue aura, floating head, blinking eyes. The status light sits
       OUTSIDE the disc - the old version clipped the whole 40dp box, which cut the light and
       made the face look cropped on every Compose page. */
    val anim = rememberInfiniteTransition(label = "acctBadge")
    val ringAlpha by anim.animateFloat(
        initialValue = 0.28f, targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "acctRing"
    )
    val auraAlpha by anim.animateFloat(
        initialValue = 0.30f, targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "acctAura"
    )
    val floatY by anim.animateFloat(
        initialValue = -0.45f, targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "acctFloat"
    )
    val blink by anim.animateFloat(
        initialValue = 1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4200
                1f at 0
                1f at 3820
                0.12f at 3960
                1f at 4080
                1f at 4200
            }
        ),
        label = "acctBlink"
    )
    Box(Modifier.size(40.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(40.dp)) {
            val s = size.width / 40f
            fun x(v: Float) = v * s
            fun y(v: Float) = (v + floatY) * s
            /* soft aura */
            drawCircle(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8).copy(alpha = auraAlpha * 0.55f), Color(0xFF6366F1).copy(alpha = auraAlpha * 0.35f)),
                    center = Offset(x(20f), y(20f)), radius = x(19f)
                ),
                radius = x(17f), center = Offset(x(20f), y(20f))
            )
            /* shoulders (blue -> indigo) */
            val body = Path().apply {
                moveTo(x(9f), y(36f))
                cubicTo(x(9f), y(29.8f), x(13.8f), y(26f), x(20f), y(26f))
                cubicTo(x(26.2f), y(26f), x(31f), y(29.8f), x(31f), y(36f))
                close()
            }
            drawPath(
                body,
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2563EB), Color(0xFF4F46E5)),
                    startY = y(26f), endY = y(36f)
                )
            )
            /* face */
            drawCircle(Color(0xFFFDE6D2), radius = x(7.2f), center = Offset(x(20f), y(17.5f)))
            /* hair */
            val hair = Path().apply {
                moveTo(x(12.8f), y(16.5f))
                cubicTo(x(13f), y(12f), x(16.2f), y(9.8f), x(20.2f), y(9.8f))
                cubicTo(x(24.2f), y(9.8f), x(27.1f), y(12.2f), x(27.2f), y(16.5f))
                cubicTo(x(25.5f), y(14.7f), x(23f), y(13.8f), x(20f), y(13.8f))
                cubicTo(x(17f), y(13.8f), x(14.5f), y(14.7f), x(12.8f), y(16.5f))
                close()
            }
            drawPath(hair, Color(0xFF0F172A))
            /* eyes (blink) */
            drawCircle(Color(0xFF0F172A), radius = x(1.05f), center = Offset(x(17.5f), y(17.5f)), alpha = blink)
            drawCircle(Color(0xFF0F172A), radius = x(1.05f), center = Offset(x(22.5f), y(17.5f)), alpha = blink)
            /* smile */
            val smile = Path().apply {
                moveTo(x(18.2f), y(20.3f))
                cubicTo(x(19.2f), y(21.3f), x(20.8f), y(21.3f), x(21.8f), y(20.3f))
            }
            drawPath(
                smile, Color(0xFFB45309),
                style = Stroke(width = x(1.1f), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }
        /* emerald breathing ring, drawn over the disc edge (design: ring-emerald-500/35) */
        Box(
            Modifier.size(40.dp).clip(CircleShape)
                .border(2.dp, Color(0xFF27AE60).copy(alpha = ringAlpha), CircleShape)
        )
        /* status light - outside the clipped disc so it is never cut */
        Box(
            Modifier.align(Alignment.BottomEnd).offset(x = (-1).dp, y = (-1).dp).size(11.dp)
                .clip(CircleShape).background(dot).border(2.dp, surface, CircleShape)
        )
    }
}

/* Compact full-width pill search box inside the coloured header:
   adapts to light and dark mode cleanly, with quick keypad shortcut. */
@Composable
private fun SearchField(
    query: String,
    onQuery: (String) -> Unit,
    focus: FocusRequester,
    onDone: () -> Unit,
    accent: Color,
    dark: Boolean = false,
    onDialer: () -> Unit = {}
) {
    /* The same box on every tab (Truecaller keeps one search field for the whole app):
       soft grey pill, no heavy shadow, search glyph on the left, keypad on the right. */
    val fieldBg = if (dark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else Color(0xFFF1F3F6)
    val fieldText = if (dark) MaterialTheme.colorScheme.onSurface else Color(0xFF141A21)
    val hintColor = if (dark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF8B95A1)
    val iconColor = if (dark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF6B7681)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = fieldBg,
        modifier = Modifier.fillMaxWidth().height(42.dp)
    ) {
        Row(
            Modifier.fillMaxSize().padding(start = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Search, "Search", tint = iconColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(lx("Search name, number or T9", "নাম, নম্বর বা T9 খুঁজুন"), fontSize = 13.5.sp, color = hintColor, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                }
                /* Text keyboard on every tab: a numeric keyboard made name
                   search impossible, which is why search felt broken. */
                BasicTextField(
                    value = query,
                    onValueChange = onQuery,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 15.sp, color = fieldText),
                    cursorBrush = SolidColor(accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onDone() }),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus)
                )
            }
            if (query.isNotEmpty()) {
                Surface(onClick = { onQuery("") }, shape = CircleShape, color = Color.Transparent, modifier = Modifier.size(30.dp)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Close, "Clear search", tint = iconColor, modifier = Modifier.size(16.dp))
                    }
                }
            } else {
                Surface(onClick = onDialer, shape = CircleShape, color = Color.Transparent, modifier = Modifier.size(34.dp)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Dialpad, "Open keypad", tint = iconColor, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/* Small helper so the header can be a darker shade of the accent in dark mode. */
private fun shade(c: Color, f: Float) = Color(
    (c.red * f).coerceIn(0f, 1f), (c.green * f).coerceIn(0f, 1f), (c.blue * f).coerceIn(0f, 1f), c.alpha
)

@Composable
private fun LockScreen(
    pinLength: Int,
    input: String,
    showBiometric: Boolean = false,
    onBiometric: () -> Unit = {},
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        Modifier.fillMaxSize().pointerInput(Unit) { /* swallow touches: nothing underneath may be tapped while locked */ }
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding().navigationBarsPadding().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(54.dp))
        Box(Modifier.size(76.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Lock, "Locked", tint = accent, modifier = Modifier.size(32.dp))
        }
        Text(lx("CallerX is locked", "CallerX লক করা আছে"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 16.dp))
        Text(lx("Enter your $pinLength-digit PIN", "আপনার $pinLength-ডিজিটের PIN দিন"), fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        Row(Modifier.padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(pinLength) { i ->
                Box(
                    Modifier.size(13.dp).clip(CircleShape)
                        .background(if (i < input.length) accent else MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        Spacer(Modifier.weight(1f))
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("bio", "0", "back")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                row.forEach { key ->
                    when (key) {
                        "bio" -> if (showBiometric) {
                            Surface(onClick = onBiometric, shape = CircleShape, color = accent.copy(alpha = 0.12f), modifier = Modifier.size(70.dp)) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Fingerprint, lx("Biometric unlock", "ফিঙ্গারপ্রিন্ট"), tint = accent, modifier = Modifier.size(26.dp))
                                }
                            }
                        } else Box(Modifier.size(70.dp))
                        "back" -> Surface(onClick = onBackspace, shape = CircleShape, color = Color.Transparent, modifier = Modifier.size(70.dp)) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Backspace, "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            }
                        }
                        else -> Surface(onClick = { onDigit(key) }, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(70.dp)) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(key, fontSize = 24.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

/* Contact photo when the contact has one, initials otherwise. */
/* Small decoded-avatar cache: scrolling back up no longer re-decodes every photo. */
private object AvatarCache {
    private val lru = object : android.util.LruCache<String, androidx.compose.ui.graphics.ImageBitmap>(6 * 1024) {
        override fun sizeOf(key: String, value: androidx.compose.ui.graphics.ImageBitmap): Int =
            value.width * value.height * 4 / 1024
    }
    fun get(uri: String): androidx.compose.ui.graphics.ImageBitmap? =
        if (uri.isBlank()) null else try { lru.get(uri) } catch (_: Exception) { null }
    fun put(uri: String, bmp: androidx.compose.ui.graphics.ImageBitmap) {
        try { if (uri.isNotBlank()) lru.put(uri, bmp) } catch (_: Exception) { }
    }
}

@Composable
private fun PersonAvatar(person: Person, photoUri: String, tint: Color, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember(photoUri) { mutableStateOf(AvatarCache.get(photoUri)) }
    LaunchedEffect(photoUri) {
        if (bitmap != null) return@LaunchedEffect
        bitmap = withContext(Dispatchers.IO) {
            try {
                if (photoUri.isBlank()) null
                else {
                    val uri = Uri.parse(photoUri)
                    /* Decode at ~128 px instead of full resolution: a 44dp avatar used to
                       allocate the whole camera photo, which is what made the call list and
                       the contacts list stutter while scrolling. */
                    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) }
                    var sample = 1
                    while (bounds.outWidth / (sample * 2) >= 128 && bounds.outHeight / (sample * 2) >= 128) sample *= 2
                    val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                    val bmp = context.contentResolver.openInputStream(uri)?.use {
                        android.graphics.BitmapFactory.decodeStream(it, null, opts)
                    }?.asImageBitmap()
                    bmp?.let { AvatarCache.put(photoUri, it) }
                    bmp
                }
            } catch (_: Exception) { null }
        }
    }
    Box(Modifier.size(size).clip(CircleShape).background(tint.copy(alpha = 0.14f)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        val bmp = bitmap
        if (bmp != null) Image(bmp, person.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Text(person.initials.take(1).uppercase(), color = tint, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.37f).coerceIn(13f, 36f).sp)
    }
}

@Composable
private fun OnlinePill(online: Boolean, accountLabel: String, onClick: () -> Unit) {
    /* Shows the SIP account's own name (green dot while it is registered) and
       falls back to "Offline" when no SIP account has been added yet. */
    val label = accountLabel.trim()
    val text = if (label.isBlank()) "Offline" else label
    val dot = when {
        label.isBlank() -> Color(0xFFFF9B9B)          // no account at all
        online -> Color(0xFF6EE7A8)                   // registered
        else -> Color(0xFFFFC46B)                     // added but not registered yet
    }
    Surface(onClick = onClick, shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.18f)) {
        Row(
            Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
            Text(text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 116.dp))
        }
    }
}

/* ---------------------------------------------------------------------------
   Bridge data for the HTML home screen (assets/web/callerx_home.html).
   The HTML expects exactly this shape, so the design file itself is untouched:
     { id, group, name, number, direction, label, time, duration, initial, bg, text, photo }
   --------------------------------------------------------------------------- */
private val webAvatarStyles = listOf(
    "bg-sky-100 dark:bg-sky-900/40" to "text-sky-700 dark:text-sky-300",
    "bg-rose-100/90 dark:bg-rose-900/40" to "text-rose-700 dark:text-rose-300",
    "bg-emerald-100 dark:bg-emerald-900/40" to "text-emerald-700 dark:text-emerald-300",
    "bg-amber-100 dark:bg-amber-900/40" to "text-amber-700 dark:text-amber-300",
    "bg-indigo-100 dark:bg-indigo-900/50" to "text-indigo-700 dark:text-indigo-300",
    "bg-slate-200 dark:bg-slate-700" to "text-slate-600 dark:text-slate-200",
    "bg-violet-100 dark:bg-violet-900/40" to "text-violet-700 dark:text-violet-300"
)

private fun webColorHex(c: Color): String = String.format(
    "#%02X%02X%02X",
    (c.red * 255f).toInt().coerceIn(0, 255),
    (c.green * 255f).toInt().coerceIn(0, 255),
    (c.blue * 255f).toInt().coerceIn(0, 255)
)

private fun webStyleFor(key: String): Pair<String, String> =
    webAvatarStyles[((key.hashCode() % webAvatarStyles.size) + webAvatarStyles.size) % webAvatarStyles.size]

/* The design puts names inside inline onclick="triggerCall('name','number')" handlers,
   so an apostrophe in a saved contact name would break that row. Neutralise the few
   characters that can end a JS string or an HTML attribute. */
private fun webSafe(text: String): String = text
    .replace("\\", "/")
    .replace("'", "\u2019")
    .replace("\"", "\u201D")
    .replace("<", "\u2039")
    .replace(">", "\u203A")

private fun webPhotoOrEmpty(uri: String): String {
    val u = uri.trim()
    return if (u.startsWith("content://") || u.startsWith("file://") || u.startsWith("http")) u else ""
}

private fun webDayGroup(ts: Long): String {
    if (ts <= 0L) return "EARLIER"
    val now = java.util.Calendar.getInstance()
    val then = java.util.Calendar.getInstance().apply { timeInMillis = ts }
    val sameYear = now.get(java.util.Calendar.YEAR) == then.get(java.util.Calendar.YEAR)
    if (sameYear && now.get(java.util.Calendar.DAY_OF_YEAR) == then.get(java.util.Calendar.DAY_OF_YEAR)) return "TODAY"
    val y = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }
    if (y.get(java.util.Calendar.YEAR) == then.get(java.util.Calendar.YEAR) && y.get(java.util.Calendar.DAY_OF_YEAR) == then.get(java.util.Calendar.DAY_OF_YEAR)) return "YESTERDAY"
    return java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US).format(java.util.Date(ts)).uppercase()
}

private fun webDuration(sec: Long): String = when {
    sec <= 0L -> ""
    sec < 60L -> "${sec}s"
    else -> "${sec / 60}m ${sec % 60}s"
}

private fun buildWebHomeState(
    recents: List<Person>,
    contacts: List<Person>,
    photos: Map<String, String>,
    blockedOf: (String) -> Boolean,
    routeFor: (String) -> String,
    status: String,
    balance: String,
    dark: Boolean,
    white: Boolean = false,
    accent: String,
    sim1: String,
    sim2: String,
    sipAccounts: String = "[]",
    time24: Boolean = false
): WebHomeState {
    /* One contact record per number (saved contacts first, then numbers that only exist in the
       call log), exactly in the shape the design's JS expects. */
    val byKey = LinkedHashMap<String, Person>()
    contacts.forEach { c ->
        val k = canonicalDigits(c.number).ifBlank { c.number }
        if (k.isNotBlank()) byKey[k] = c
    }
    recents.forEach { p ->
        val k = canonicalDigits(p.number).ifBlank { p.number }
        if (k.isNotBlank() && !byKey.containsKey(k)) byKey[k] = p
    }

    /* Frequently called: at least two calls, most called first. */
    val countByKey = HashMap<String, Int>()
    val newestByKey = HashMap<String, Person>()
    recents.forEach { p ->
        val k = canonicalDigits(p.number).ifBlank { p.number }
        if (k.isBlank()) return@forEach
        countByKey[k] = (countByKey[k] ?: 0) + 1
        val cur = newestByKey[k]
        if (cur == null || p.ts > cur.ts) newestByKey[k] = p
    }
    val frequentKeys = countByKey.entries.filter { it.value >= 2 }
        .sortedByDescending { it.value }.take(10).map { it.key }.toSet()

    val contactJson = JSONArray()
    byKey.forEach { (key, person) ->
        val display = when {
            person.name.isNotBlank() && person.name != person.number -> person.name
            else -> person.number
        }
        val photo = webPhotoOrEmpty(photos[key] ?: person.photoUri)
        val (bg, fg) = webStyleFor(key)
        val route = routeFor(person.number)
        contactJson.put(JSONObject().apply {
            put("id", key)
            put("name", webSafe(display))
            put("number", person.number)
            put("email", "")
            put("carrier", if (route.isNotBlank()) route else (person.source.ifBlank { "SIP" }))
            put("initial", (display.find { it.isLetterOrDigit() }?.uppercase() ?: "#").toString())
            put("bg", bg)
            put("text", fg)
            if (photo.isNotBlank()) put("photo", photo)
            put("blocked", blockedOf(person.number))
            if (route.isNotBlank()) put("defaultRoute", route)
            put("frequent", key in frequentKeys)
        })
    }

    val groups = LinkedHashSet<String>()
    val callsJson = JSONArray()
    var shown = 0
    recents.forEach { p ->
        if (shown >= 300) return@forEach
        val key = canonicalDigits(p.number).ifBlank { p.number }
        val group = webDayGroup(p.ts)
        groups.add(group)
        val direction = when (p.callType) {
            CallLog.Calls.MISSED_TYPE, 5 /* rejected */, 6 /* blocked */ -> "missed"
            CallLog.Calls.OUTGOING_TYPE -> "outgoing"
            else -> "received"
        }
        val route = p.source.ifBlank { "SIP" }
        callsJson.put(JSONObject().apply {
            /* numeric - the page interpolates it unquoted (openItemMenu(3), Number(dataset.logId)) */
            /* stable per call (not the row position), so a data refresh can never make Delete hit another row */
            put("id", if (p.ts > 0L) p.ts * 10L + (shown % 10) else (shown + 1).toLong())
            put("contactId", key)
            put("group", webDayGroup(p.ts))
            put("direction", direction)
            put("route", route)
            put("time", if (p.ts > 0) java.text.SimpleDateFormat(if (time24) "HH:mm" else "h:mm a", java.util.Locale.US).format(java.util.Date(p.ts)) else "")
            put("duration", webDuration(p.dur))
            put("number", p.number)
            put("ts", p.ts)
        })
        shown++
    }

    return WebHomeState(
        status = status,
        balance = balance,
        contactsJson = contactJson.toString(),
        callsJson = callsJson.toString(),
        groupsJson = JSONArray(groups.toList()).toString(),
        dark = dark,
        white = white,
        accent = accent,
        sim1Operator = sim1,
        sim2Operator = sim2,
        /* v1.5.83: this was dropped here, so the Calls-page route sheet kept rendering the
           single placeholder "SIP" card instead of one card per SIP account. Without the
           account list the page also could not tell which lines exist at all. */
        sipAccountsJson = sipAccounts
    )
}

@Composable
private fun CallsTab(
    recents: List<Person>,
    contacts: List<Person>,
    photos: Map<String, String>,
    filter: String,
    onFilter: (String) -> Unit,
    query: String,
    onAvatar: (Person) -> Unit,
    onCall: (Person) -> Unit,
    onMessage: (Person) -> Unit,
    onSpeedDial: (Person) -> Unit,
    onQuickReply: (Person) -> Unit,
    onShare: (Person) -> Unit,
    onDeleteRow: (Person) -> Unit,
    onClearHistory: () -> Unit,
    onKeypad: () -> Unit,
    onDeleteNumber: (Person) -> Unit = {},
    onBlock: (Person) -> Unit = {},
    isBlocked: (Person) -> Boolean = { false },
    onAddContact: (Person) -> Unit = {},
    onNote: (Person) -> Unit = {},
    onRemind: (Person) -> Unit = {},
    onAnalytics: () -> Unit = {}
) {
    val context = LocalContext.current
    val filterCounts = remember(recents) {
        mapOf(
            "All" to recents.size,
            "Missed" to recents.count { it.callType == CallLog.Calls.MISSED_TYPE },
            "Received" to recents.count { it.callType == CallLog.Calls.INCOMING_TYPE || it.callType == CallLog.Calls.ANSWERED_EXTERNALLY_TYPE },
            "Outgoing" to recents.count { it.callType == CallLog.Calls.OUTGOING_TYPE },
            "SIP" to recents.count { it.source.contains("SIP", ignoreCase = true) },
            "SIM 1" to recents.count { it.source.contains("SIM 1", ignoreCase = true) },
            "SIM 2" to recents.count { it.source.contains("SIM 2", ignoreCase = true) }
        )
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            /* chips scroll sideways so the "Clear" button never wraps ("Cle ar") */
            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)).padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("All", "Missed", "Received", "Outgoing", "SIP", "SIM 1", "SIM 2").forEach { label ->
                        val c = filterCounts[label] ?: 0
                        val display = when (label) {
                            "All" -> lx("All", "সব")
                            "Missed" -> lx("Missed", "মিসড")
                            "Received" -> lx("Received", "আগত")
                            "Outgoing" -> lx("Outgoing", "প্রেরিত")
                            else -> label
                        }
                        val chipText = if (label == "All" || c == 0) display else "$display · $c"
                        val chipIcon = when (label) {
                            "Missed" -> Icons.Filled.CallMissed
                            "Received" -> Icons.Filled.CallReceived
                            "Outgoing" -> Icons.Filled.CallMade
                            "SIP" -> Icons.Filled.Cloud
                            "SIM 1", "SIM 2" -> Icons.Filled.SimCard
                            else -> Icons.Filled.History
                        }
                        FilterChip(
                            selected = filter == label,
                            onClick = { onFilter(label) },
                            leadingIcon = { Icon(chipIcon, null, modifier = Modifier.size(15.dp)) },
                            label = { Text(chipText, maxLines = 1, softWrap = false, fontSize = 12.sp) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
                IconButton(onClick = onAnalytics, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Filled.BarChart, lx("Call analytics", "কল অ্যানালিটিক্স"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                }
                TextButton(onClick = onClearHistory, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text(lx("Clear", "মুছুন"), fontSize = 12.sp, maxLines = 1, softWrap = false)
                }
            }
            val filtered = remember(recents, filter, query) {
                recents.filter { p ->
                    val ok = when (filter) {
                        "Outgoing" -> p.callType == CallLog.Calls.OUTGOING_TYPE
                        "Received" -> p.callType == CallLog.Calls.INCOMING_TYPE || p.callType == CallLog.Calls.ANSWERED_EXTERNALLY_TYPE
                        "Missed" -> p.callType == CallLog.Calls.MISSED_TYPE
                        "SIP" -> p.source.contains("SIP", ignoreCase = true)
                        "SIM 1" -> p.source.contains("SIM 1", ignoreCase = true)
                        "SIM 2" -> p.source.contains("SIM 2", ignoreCase = true)
                        else -> true
                    }
                    ok && matchesQuery(p.name, p.number, query)
                }
            }
            /* Google-Dialer style grouping: one row per number, with "3 calls" when the
               same number rang several times. The newest entry represents the group. */
            val grouped = remember(filtered) {
                val map = LinkedHashMap<String, Pair<Person, Int>>()
                filtered.forEach { p ->
                    val key = canonicalDigits(p.number).ifBlank { p.number }
                    val current = map[key]
                    map[key] = if (current == null) p to 1 else current.first to current.second + 1
                }
                map.values.toList()
            }
            /* Contact-list matches for the same query, so searching the call log also finds
               people you have never called (or whose call log entry was cleared). */
            val contactHits = remember(contacts, grouped, filter, query) {
                if (query.isBlank() || filter != "All") emptyList()
                else {
                    val seen = grouped.map { canonicalDigits(it.first.number) }.toSet()
                    contacts.filter { c ->
                        canonicalDigits(c.number).let { it.isBlank() || it !in seen } &&
                            matchesQuery(c.name, c.number, query)
                    }.take(40)
                }
            }
            val savedDigits = remember(contacts) { contacts.map { canonicalDigits(it.number) }.toSet() }
            /* Truecaller's "Frequently called" strip: the numbers you call most, newest
               entry first per number, only numbers that were called at least twice. */
            val frequent = remember(recents, contacts) {
                val countByKey = LinkedHashMap<String, Int>()
                val newestByKey = HashMap<String, Person>()
                recents.forEach { p ->
                    val k = canonicalDigits(p.number).ifBlank { p.number }
                    if (k.isBlank()) return@forEach
                    countByKey[k] = (countByKey[k] ?: 0) + 1
                    val cur = newestByKey[k]
                    if (cur == null || p.ts > cur.ts) newestByKey[k] = p
                }
                val contactByKey = contacts.associateBy { canonicalDigits(it.number) }
                countByKey.entries
                    .filter { it.value >= 2 }
                    .sortedByDescending { it.value }
                    .take(8)
                    .mapNotNull { e ->
                        val base = contactByKey[e.key] ?: newestByKey[e.key] ?: return@mapNotNull null
                        base.copy(photoUri = photos[canonicalDigits(base.number)] ?: base.photoUri) to e.value
                    }
            }
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 90.dp)) {
                if (query.isBlank() && filter == "All" && frequent.isNotEmpty()) {
                    item(key = "frequently-called") {
                        FrequentCalledRow(frequent, photoMap = photos, onAvatar = onAvatar, onCall = onCall)
                    }
                }
                if (grouped.isEmpty() && contactHits.isEmpty()) item {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Call, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        }
                        Text(
                            if (query.isBlank()) "No recent calls yet" else "No matching calls",
                            fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 14.dp)
                        )
                        Text(
                            if (query.isBlank()) "Your SIP and SIM call history will appear here." else "No calls or contacts match “$query”.",
                            fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        if (query.isBlank()) {
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = onKeypad, shape = RoundedCornerShape(50)) {
                                Icon(Icons.Filled.Dialpad, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open Keypad", fontSize = 13.sp)
                            }
                        }
                    }
                }
                grouped.forEachIndexed { i, g ->
                    val p = g.first
                    val day = relDay(p.ts)
                    val prevDay = if (i > 0) relDay(grouped[i - 1].first.ts) else ""
                    if (day.isNotBlank() && day != prevDay) {
                        item(key = "day-$i-$day") { SectionTitle(day.uppercase()) }
                    }
                    item(key = "call-$i-${g.first.number}-${g.first.ts}") {
                        val isSaved = canonicalDigits(p.number) in savedDigits || (p.name.isNotBlank() && p.name != p.number)
                        val notePrev = remember(p.number, recents.size) { CallNotesStore.latestText(context, p.number) }
                        CallRow(
                            person = p,
                            photoUri = photos[canonicalDigits(p.number)] ?: "",
                            count = g.second,
                            blocked = isBlocked(p),
                            notePreview = notePrev,
                            onAvatar = { onAvatar(p) },
                            onCall = { onCall(p) },
                            onMessage = { onMessage(p) },
                            onSpeedDial = { onSpeedDial(p) },
                            onQuickReply = { onQuickReply(p) },
                            onShare = { onShare(p) },
                            onDelete = { onDeleteRow(p) },
                            onDeleteNumber = { onDeleteNumber(p) },
                            onBlock = { onBlock(p) },
                            onAddContact = if (!isSaved) ({ onAddContact(p) }) else null,
                            onNote = { onNote(p) },
                            onRemind = { onRemind(p) }
                        )
                    }
                }
                if (contactHits.isNotEmpty()) {
                    item(key = "contact-header") {
                        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Contacts", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(6.dp))
                            Text("${contactHits.size} matching “$query”", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                        }
                    }
                    items(contactHits, key = { "contact-${canonicalDigits(it.number)}-${it.number}" }) { c ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onCall(c) }.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PersonAvatar(c, photos[canonicalDigits(c.number)] ?: c.photoUri, avatarTint(c.name.ifBlank { c.number }, MaterialTheme.colorScheme.primary), 44.dp) { onAvatar(c) }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(c.name.ifBlank { c.number }, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                                Text(c.number, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onCall(c) }) { Icon(Icons.Filled.Call, "Call ${c.name}", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)) }
                        }
                    }
                }
            }
        }
        FloatingActionButton(onClick = onKeypad, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 14.dp), shape = RoundedCornerShape(16.dp), containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White) { Icon(Icons.Filled.Dialpad, "Open keypad", modifier = Modifier.size(23.dp)) }
    }
}

/* Horizontal "Frequently called" strip (Truecaller home): one circle per number with
   the contact photo or initial, a small count bubble and the call count under the name. */
@Composable
private fun FrequentCalledRow(
    people: List<Pair<Person, Int>>,
    photoMap: Map<String, String>,
    onAvatar: (Person) -> Unit,
    onCall: (Person) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val textMain = MaterialTheme.colorScheme.onSurface
    val textSoft = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                lx("Frequently called", "বেশি কল করা"),
                fontSize = 12.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp, color = textSoft
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(people, key = { "freq-${canonicalDigits(it.first.number)}-${it.first.number}" }) { entry ->
                val person = entry.first
                val count = entry.second
                Column(
                    Modifier.width(74.dp).clip(RoundedCornerShape(14.dp)).clickable { onCall(person) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        PersonAvatar(
                            person,
                            photoMap[canonicalDigits(person.number)] ?: person.photoUri,
                            avatarTint(person.name.ifBlank { person.number }, accent),
                            54.dp
                        ) { onAvatar(person) }
                        Box(
                            Modifier.size(17.dp).clip(CircleShape).background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$count", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        person.name.ifBlank { person.number },
                        fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
                        color = textMain, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        if (count == 1) lx("1 call", "১ কল") else lx("$count calls", "$count কল"),
                        fontSize = 9.5.sp, color = textSoft, maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CallRow(
    person: Person,
    photoUri: String,
    count: Int = 1,
    blocked: Boolean = false,
    notePreview: String = "",
    onAvatar: () -> Unit,
    onCall: () -> Unit,
    onMessage: () -> Unit,
    onSpeedDial: () -> Unit,
    onQuickReply: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onDeleteNumber: (() -> Unit)? = null,
    onBlock: (() -> Unit)? = null,
    onAddContact: (() -> Unit)? = null,
    onNote: (() -> Unit)? = null,
    onRemind: (() -> Unit)? = null
) {
    val missed = person.callType == CallLog.Calls.MISSED_TYPE
    val outgoing = person.callType == CallLog.Calls.OUTGOING_TYPE
    val tint = if (missed) Color(0xFFD64545) else if (outgoing) MaterialTheme.colorScheme.primary else Color(0xFF22A06B)
    val avatarColor = if (missed) Color(0xFFD64545) else avatarTint(person.name.ifBlank { person.number }, tint)
    val icon = if (missed) Icons.Filled.CallReceived else if (outgoing) Icons.Filled.CallMade else Icons.Filled.CallReceived
    var showMenu by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val latestOnCall by rememberUpdatedState(onCall)
    val latestOnDelete by rememberUpdatedState(onDelete)
    /* Swipe right = call (green reveal), swipe left = remove from history (red reveal). */
    var dragX by remember { mutableStateOf(0f) }
    Box(Modifier.fillMaxWidth()) {
        /* Keep slot 0 permanently occupied so ForegroundRow never shifts slots during drag. */
        Box(Modifier.matchParentSize()) {
            if (dragX > 8f || dragX < -8f) {
                val isCallSwipe = dragX > 0f
                Row(
                    Modifier
                        .fillMaxSize()
                        .background(if (isCallSwipe) Color(0xFF1EAA62) else Color(0xFFDC3F45))
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (isCallSwipe) Arrangement.Start else Arrangement.End
                ) {
                    if (isCallSwipe) {
                        Icon(Icons.Filled.Call, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Call", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    } else {
                        Text("Delete", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Filled.Delete, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth()
                .graphicsLayer { translationX = dragX }
                .background(MaterialTheme.colorScheme.background)
                .pointerInput(person.number, person.ts) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, amount -> dragX = (dragX + amount).coerceIn(-280f, 280f) },
                        onDragEnd = {
                            val finalDrag = dragX
                            dragX = 0f
                            when {
                                finalDrag > 130f -> latestOnCall()
                                finalDrag < -130f -> latestOnDelete()
                            }
                        },
                        onDragCancel = { dragX = 0f }
                    )
                }
                .clickable(onClick = onCall).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PersonAvatar(person, photoUri, avatarColor, 46.dp, onAvatar)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(person.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (missed) Color(0xFFD64545) else MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, modifier = Modifier.weight(1f, fill = false))
                    if (person.spam) Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFC64646).copy(alpha = 0.14f)) {
                        Text("Spam", color = Color(0xFFC64646), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                    }
                    if (blocked) Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFD64545).copy(alpha = 0.14f)) {
                        Text("Blocked", color = Color(0xFFD64545), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Icon(if (missed) Icons.Filled.CallMissed else icon, null, tint = tint, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${if (missed) "Missed" else if (outgoing) "Outgoing" else "Received"} · ${person.source}" + if (count > 1) " ($count)" else "",
                        color = if (missed) Color(0xFFD64545) else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                if (person.name != person.number) {
                    Text(person.number, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f), fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (notePreview.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Filled.EditNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(notePreview, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(person.time, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                if (person.dur > 0) Text(fmtDur(person.dur), color = MaterialTheme.colorScheme.onSurface, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onCall, modifier = Modifier.size(38.dp)) { Icon(Icons.Filled.Call, "Call", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp)) }
            Box {
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(38.dp)) { Icon(Icons.Filled.MoreVert, "More options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp)) }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.Call, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Call", "কল")) }, onClick = { showMenu = false; onCall() })
                    DropdownMenuItem(leadingIcon = { Icon(Icons.AutoMirrored.Filled.Message, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Message", "মেসেজ")) }, onClick = { showMenu = false; onMessage() })
                    if (missed) DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.PhoneCallback, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Call back", "কল ব্যাক")) }, onClick = { showMenu = false; onCall() })
                    if (onRemind != null) DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.NotificationsActive, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Callback reminder", "কল ব্যাক রিমাইন্ডার")) }, onClick = { showMenu = false; onRemind() })
                    if (onNote != null) DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.EditNote, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Call notes", "কল নোট")) }, onClick = { showMenu = false; onNote() })
                    DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.Quickreply, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Quick reply", "দ্রুত উত্তর")) }, onClick = { showMenu = false; onQuickReply() })
                    DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.Dialpad, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Speed dial", "স্পিড ডায়াল")) }, onClick = { showMenu = false; onSpeedDial() })
                    if (onAddContact != null) DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.PersonAdd, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Add to contacts", "কন্টাক্টে যোগ")) }, onClick = { showMenu = false; onAddContact() })
                    DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.Share, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Share contact", "শেয়ার")) }, onClick = { showMenu = false; onShare() })
                    if (onBlock != null) DropdownMenuItem(
                        leadingIcon = { Icon(if (blocked) Icons.Filled.CheckCircle else Icons.Filled.Block, null, tint = if (blocked) MaterialTheme.colorScheme.onSurface else Color(0xFFD64545), modifier = Modifier.size(18.dp)) },
                        text = { Text(if (blocked) "Unblock number" else "Block number", color = if (blocked) MaterialTheme.colorScheme.onSurface else Color(0xFFD64545)) },
                        onClick = { showMenu = false; onBlock() }
                    )
                    if (onDeleteNumber != null && count > 1) DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.DeleteSweep, null, tint = Color(0xFFD64545), modifier = Modifier.size(18.dp)) },
                        text = { Text("Delete all $count calls from this number") },
                        onClick = { showMenu = false; onDeleteNumber() }
                    )
                    if (onDeleteNumber != null && count == 1) DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Delete, null, tint = Color(0xFFD64545), modifier = Modifier.size(18.dp)) },
                        text = { Text("Delete all calls from this number") },
                        onClick = { showMenu = false; onDeleteNumber() }
                    )
                    DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(18.dp)) }, text = { Text("Copy number") }, onClick = {
                        showMenu = false
                        try { clipboard.setText(AnnotatedString(person.number)); Toast.makeText(context, "Copied ${person.number}", Toast.LENGTH_SHORT).show() } catch (_: Exception) { }
                    })
                }
            }
        }
    }
    HorizontalDivider(Modifier.padding(start = 74.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
}

@Composable
private fun ContactsTab(
    contacts: List<Person>,
    query: String,
    favorites: Set<String>,
    onOpen: (Person) -> Unit,
    onCall: (Person) -> Unit,
    onMessage: (Person) -> Unit,
    onSpeedDial: (Person) -> Unit,
    onNewContact: () -> Unit = {}
) {
    val visible = remember(contacts, query) { contacts.filter { matchesQuery(it.name, it.number, query) } }
    /* Real favorites (starred in contact details), not just the first five. */
    val favs = remember(visible, favorites) { visible.filter { it.number in favorites } }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 90.dp)) {
            if (query.isBlank() && favs.isNotEmpty()) {
                item(key = "fav-title") { SectionTitle("FAVORITES · ${favs.size}") }
                itemsIndexed(favs, key = { i, p -> "fav-$i-${p.number}" }) { _, p -> ContactRow(p, { onOpen(p) }, { onCall(p) }, { onMessage(p) }, { onSpeedDial(p) }) }
            }
            item(key = "contacts-title") { SectionTitle(if (query.isBlank()) "ALL CONTACTS · ${contacts.size}" else "SEARCH RESULTS · ${visible.size}") }
            if (visible.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Contacts, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                    }
                    Text(if (query.isBlank()) "No contacts yet" else "No matching contacts", fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                    Text(
                        if (query.isBlank()) "Grant Contacts permission or add a new contact." else "No contact matches “$query”.",
                        fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp)
                    )
                    if (query.isBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onNewContact, shape = RoundedCornerShape(50)) {
                            Icon(Icons.Filled.PersonAdd, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("New contact", fontSize = 13.sp)
                        }
                    }
                }
            }
            visible.forEachIndexed { i, p ->
                if (query.isBlank()) {
                    val letter = p.name.firstOrNull()?.uppercaseChar()?.let { if (it.isLetter()) it.toString() else "#" } ?: "#"
                    val prevLetter = if (i > 0) visible[i - 1].name.firstOrNull()?.uppercaseChar()?.let { if (it.isLetter()) it.toString() else "#" } ?: "#" else ""
                    if (letter != prevLetter) {
                        item(key = "alpha-$i-$letter") {
                            Text(letter, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth().padding(start = 18.dp, top = 12.dp, bottom = 2.dp))
                        }
                    }
                }
                item(key = "con-$i-${p.number}") { ContactRow(p, { onOpen(p) }, { onCall(p) }, { onMessage(p) }, { onSpeedDial(p) }) }
            }
        }
        FloatingActionButton(
            onClick = onNewContact,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 14.dp),
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) {
            Icon(Icons.Filled.PersonAdd, "New contact", modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun ContactRow(person: Person, onOpen: () -> Unit, onCall: () -> Unit, onMessage: () -> Unit, onSpeedDial: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val rowTint = avatarTint(person.name.ifBlank { person.number }, MaterialTheme.colorScheme.primary)
    Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        PersonAvatar(person, person.photoUri, rowTint, 46.dp, onOpen)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(person.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
            Text(person.number, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1)
        }
        IconButton(onClick = onCall, modifier = Modifier.size(38.dp)) { Icon(Icons.Filled.Call, "Call", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp)) }
        Box {
            IconButton(onClick = { showMenu = true }, modifier = Modifier.size(38.dp)) { Icon(Icons.Filled.MoreVert, "More options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp)) }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.Call, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Call", "কল")) }, onClick = { showMenu = false; onCall() })
                DropdownMenuItem(leadingIcon = { Icon(Icons.AutoMirrored.Filled.Message, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Message", "মেসেজ")) }, onClick = { showMenu = false; onMessage() })
                DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.Dialpad, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Speed dial", "স্পিড ডায়াল")) }, onClick = { showMenu = false; onSpeedDial() })
                DropdownMenuItem(leadingIcon = { Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(18.dp)) }, text = { Text(lx("Copy number", "নম্বর কপি")) }, onClick = {
                    showMenu = false
                    try { clipboard.setText(AnnotatedString(person.number)); Toast.makeText(context, "Copied ${person.number}", Toast.LENGTH_SHORT).show() } catch (_: Exception) { }
                })
            }
        }
    }
    HorizontalDivider(Modifier.padding(start = 74.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
}

@Composable
private fun MessagesTab(
    activity: MainActivity,
    messages: List<Pair<String,String>>,
    query: String = "",
    onCall: (String) -> Unit = {},
    onOpenSipChat: (String, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf("All") }
    val sipVer = SipMessageStore.version
    val sipThreads = remember(sipVer, activity.resumeTick, query) {
        val all = SipMessageStore.threads(context)
        if (query.isBlank()) all else all.filter { matchesQuery(it.displayName.ifBlank { it.peer }, it.peer, query) || it.text.contains(query.trim(), true) }
    }
    val visibleSms = remember(messages, query) {
        if (query.isBlank()) messages
        else messages.filter { matchesQuery(it.first, it.first, query) || it.second.contains(query.trim(), true) }
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(
                        Triple("All", lx("All", "সব"), Icons.Filled.FormatListBulleted),
                        Triple("SIP", "SIP (${sipThreads.size})", Icons.Filled.Cloud),
                        Triple("SMS", "SMS (${visibleSms.size})", Icons.AutoMirrored.Filled.Message)
                    ).forEach { (id, label, mIcon) ->
                        FilterChip(
                            selected = mode == id,
                            onClick = { mode = id },
                            leadingIcon = { Icon(mIcon, null, modifier = Modifier.size(14.dp)) },
                            label = { Text(label, fontSize = 11.5.sp) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { activity.markAllSmsRead() }) { Text(lx("Read all", "সব পঠিত"), fontSize = 11.5.sp) }
                }
            }
            if ((mode == "All" || mode == "SIP") && sipThreads.isNotEmpty()) {
                item { SectionTitle(lx("SIP CHAT (RFC 3428)", "SIP চ্যাট")) }
                items(sipThreads, key = { "sipmsg-${it.peer}" }) { thread ->
                    val peerLabel = thread.displayName.ifBlank { SipMessageStore.normalizePeer(thread.peer) }
                    val msgTint = avatarTint(peerLabel, MaterialTheme.colorScheme.primary)
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenSipChat(thread.peer, peerLabel) }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(46.dp).clip(CircleShape).background(msgTint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Cloud, null, tint = msgTint, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(peerLabel, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                Surface(shape = RoundedCornerShape(50), color = Color(0xFF1EAA62).copy(alpha = 0.14f)) {
                                    Text("SIP", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E7E52), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text(
                                (if (thread.outgoing) "${lx("You", "আপনি")}: " else "") + thread.text,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        IconButton(onClick = { onCall(SipMessageStore.normalizePeer(thread.peer)) }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Filled.Call, lx("Call", "কল"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                        }
                    }
                    HorizontalDivider(Modifier.padding(start = 74.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                }
            }
            if (mode == "SIP" && sipThreads.isEmpty()) {
                item {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 38.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Cloud, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                        }
                        Text(lx("No SIP messages yet", "এখনো কোনো SIP মেসেজ নেই"), fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                        Text(lx("Tap + New SIP message to chat over your VoIP account.", "আপনার VoIP অ্যাকাউন্ট দিয়ে চ্যাট করতে + নতুন SIP মেসেজ চাপুন।"), fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
            if (mode == "All" || mode == "SMS") {
                if (mode == "All" && sipThreads.isNotEmpty() && visibleSms.isNotEmpty()) {
                    item { SectionTitle(lx("DEVICE SMS INBOX", "ফোনের SMS ইনবক্স")) }
                }
                if (messages.isEmpty() && mode == "SMS") item {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Message, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                        }
                        Text(lx("No SMS found", "কোনো SMS পাওয়া যায়নি"), fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                        Text(lx("No SMS messages found in the device inbox.", "ডিভাইস ইনবক্সে কোনো SMS নেই।"), fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                        Spacer(Modifier.height(10.dp))
                        TextButton(onClick = { activity.requestSmsPermission() }) { Text(lx("Grant SMS access", "SMS অনুমতি দিন")) }
                    }
                }
                if (messages.isNotEmpty() && visibleSms.isEmpty() && sipThreads.isEmpty()) item { Text(lx("No message matches “$query”.", "“$query” এর সাথে কোনো মেসেজ মেলেনি।"), Modifier.fillMaxWidth().padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                itemsIndexed(visibleSms, key = { i, row -> "sms-$i-${row.first}" }) { _, row ->
                    val msgTint = avatarTint(row.first, MaterialTheme.colorScheme.secondary)
                    Row(
                        Modifier.fillMaxWidth().clickable { activity.openSms(row.first) }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(46.dp).clip(CircleShape).background(msgTint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Text(row.first.take(1).uppercase(), color = msgTint, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(row.first, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(row.second, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        IconButton(onClick = { onCall(row.first) }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Filled.Call, lx("Call ${row.first}", "${row.first} কে কল"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                        }
                    }
                    HorizontalDivider(Modifier.padding(start = 74.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { onOpenSipChat("", "") },
            icon = { Icon(Icons.Filled.Forum, null) },
            text = { Text(lx("SIP Chat", "SIP চ্যাট")) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 14.dp)
        )
    }
}

/* ---------- Call method sheet ---------- */
/* Pixel copy of the designer's HTML route sheet (assets/web/callerx_home.html -
   #call-selector-overlay), so a call started from Contacts / Favorites / Messages / the
   dialer looks exactly like a call started from the Calls tab: same handle, same avatar
   header, same three route cards, same footer. */
@Composable
private fun CallSheetDialog(
    activity: MainActivity,
    number: String,
    name: String,
    setDefault: Boolean,
    dark: Boolean,
    onSetDefault: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onChoose: (String) -> Unit
) {
    val sims = remember { activity.simSlots() }   // a TelephonyManager call: once, not on every frame of the sheet drag
    /* Same live balance as the header chip, so this sheet never shows a stale number. */
    val balAcc = activity.activeSipAccount()
    val balKey = balAcc?.let { SipPortalStore.accountKey(it.user, it.domain) }.orEmpty()
    val balVer = SipPortalStore.version
    val balCfg = remember(balKey, balVer) { SipPortalStore.getConfig(activity, balKey) }
    val balInfo = remember(balKey, balVer) { SipPortalStore.getBalance(activity, balKey) }
    val balBusy = activity.balanceFetchRequest?.accountKey == balKey && balKey.isNotBlank()
    val sipLine = when {
        balKey.isBlank() || (balCfg.portalUrl.isBlank() && balCfg.balanceApiUrl.isBlank() && balInfo.balanceText.isBlank()) -> "HD Voice"
        balBusy && (activity.balanceManual || balInfo.balanceText.isBlank()) -> lx("Checking…", "দেখছে…") + " · HD Voice"
        balInfo.balanceText.isNotBlank() -> lx("Balance", "ব্যালেন্স") + ": ${balInfo.balanceText} · HD Voice"
        else -> "HD Voice"
    }
    LaunchedEffect(Unit) { activity.refreshSipBalance(force = false) }

    val panelBg = if (dark) Color(0xFF151E32) else MaterialTheme.colorScheme.surface
    val cardBg = if (dark) Color(0xFF0B1120) else Color(0xFFF8FAFC)
    val cardEdge = if (dark) Color(0xFF334155) else Color(0xFFE2E8F0)
    val handleColor = if (dark) Color(0xFF475569) else Color(0xFFCBD5E1)
    val subColor = if (dark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val strongColor = if (dark) Color.White else Color(0xFF0F172A)
    val faintColor = if (dark) Color(0xFF64748B) else Color(0xFF94A3B8)
    val cancelBg = if (dark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
    val cancelFg = if (dark) Color(0xFFE2E8F0) else Color(0xFF334155)

    val density = LocalDensity.current
    val screenHeightDp = LocalConfiguration.current.screenHeightDp.dp
    val maxListHeight = (screenHeightDp * 0.48f).coerceAtLeast(200.dp)
    val dismissDistancePx = with(density) { 96.dp.toPx() }
    val dismissVelocityPx = with(density) { 520.dp.toPx() }
    val slideOutDistancePx = with(density) { (screenHeightDp + 80.dp).toPx() }

    val sheetScope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }

    fun dismissSmoothly() {
        if (closing) return
        closing = true
        sheetScope.launch {
            dragOffset.animateTo(slideOutDistancePx, tween(durationMillis = 120))
            onDismiss()
        }
    }

    fun settleSheet(velocityPxPerSec: Float = 0f) {
        if (closing) return
        if (dragOffset.value > dismissDistancePx || (dragOffset.value > dismissDistancePx * 0.35f && velocityPxPerSec > dismissVelocityPx)) {
            dismissSmoothly()
        } else {
            sheetScope.launch {
                dragOffset.animateTo(0f, spring(dampingRatio = 0.82f, stiffness = 520f))
            }
        }
    }

    val listScrollState = rememberScrollState()
    val sheetNestedScroll = remember(listScrollState) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                /* While the sheet is already pulled down, dragging back up moves the sheet first. */
                if (available.y < 0f && dragOffset.value > 0f && source == NestedScrollSource.UserInput) {
                    val consumed = available.y.coerceAtLeast(-dragOffset.value)
                    sheetScope.launch { dragOffset.snapTo((dragOffset.value + consumed).coerceAtLeast(0f)) }
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                /* Once the route list is at the top, pulling further down drags the sheet to dismiss. */
                if (available.y > 0f && listScrollState.value == 0 && source == NestedScrollSource.UserInput) {
                    sheetScope.launch { dragOffset.snapTo((dragOffset.value + available.y).coerceAtLeast(0f)) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dragOffset.value > 0f) {
                    settleSheet(available.y)
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (dragOffset.value > 0f) {
                    settleSheet(available.y)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    Dialog(
        onDismissRequest = { dismissSmoothly() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val scrimFade = (1f - (dragOffset.value / (dismissDistancePx * 3.2f)).coerceIn(0f, 0.85f))
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            /* Full-screen backdrop: tapping anywhere above/outside the sheet closes it cleanly. */
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A).copy(alpha = 0.48f * scrimFade))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { dismissSmoothly() }
                    )
            )
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = panelBg,
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .statusBarsPadding()
                    .graphicsLayer { translationY = dragOffset.value }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { /* consume taps inside the sheet so they never trigger backdrop dismiss */ }
                    )
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp)
                ) {
                    /* Drag handle + header: swipe down anywhere on the top area to close the sheet. */
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                var lastDelta = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { lastDelta = 0f },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        lastDelta = dragAmount
                                        sheetScope.launch {
                                            dragOffset.snapTo((dragOffset.value + dragAmount).coerceAtLeast(0f))
                                        }
                                    },
                                    onDragEnd = { settleSheet(lastDelta * 45f) },
                                    onDragCancel = { settleSheet(0f) }
                                )
                            }
                    ) {
                        Box(
                            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.width(42.dp).height(5.dp).clip(RoundedCornerShape(50)).background(handleColor))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val label = name.ifBlank { "Dialed number" }
                            val tint = avatarTint(label, MaterialTheme.colorScheme.primary)
                            Box(
                                Modifier.size(46.dp).clip(CircleShape).background(tint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label.trim().take(1).uppercase(), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = tint)
                            }
                            Spacer(Modifier.width(13.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "CHOOSE CALLING LINE", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp, color = faintColor
                                )
                                Text(
                                    label, fontSize = 17.5.sp, fontWeight = FontWeight.Bold, color = strongColor,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp)
                                )
                                Text(
                                    number, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = subColor,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp)
                                )
                            }
                            IconButton(
                                onClick = { dismissSmoothly() },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = subColor, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    /* Scrollable route cards list: constrained so the footer ("Set default" + "Cancel")
                       always stays completely visible above the navigation bar on every screen size,
                       and pulling down from the top of the list drags the sheet down to close. */
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxListHeight)
                            .nestedScroll(sheetNestedScroll)
                            .verticalScroll(listScrollState)
                    ) {
                        val sipLinesSheet = remember(activity.accountsTick) { activity.accountsList().withIndex()
                            .filter { it.value.enabled && it.value.user.isNotBlank() && it.value.domain.isNotBlank() } }
                        if (sipLinesSheet.isEmpty()) {
                            CallRouteTile(
                                title = "SIP", pill = "No Account", pillStrong = false, pillWarn = false, pillDot = true,
                                subtitle = "HD Voice",
                                gradient = listOf(Color(0xFF10B981), Color(0xFF0D9488)), simDigit = null,
                                dark = dark, cardBg = cardBg, cardEdge = cardEdge,
                                strongColor = strongColor, subColor = subColor,
                                onClick = { onChoose("SIP") }
                            )
                        } else {
                            sipLinesSheet.forEachIndexed { i, entry ->
                                val acc = entry.value
                                val rawIndex = entry.index
                                if (i > 0) Spacer(Modifier.height(9.dp))
                                val accKey = SipPortalStore.accountKey(acc.user, acc.domain)
                                val accCfg = remember(accKey, balVer) { SipPortalStore.getConfig(activity, accKey) }
                                val accInfo = remember(accKey, balVer) { SipPortalStore.getBalance(activity, accKey) }
                                val hasPortal = accCfg.portalUrl.isNotBlank() || accCfg.balanceApiUrl.isNotBlank()
                                val online = SipEngine.accountStatus(acc.user, acc.domain) == "ok"
                                val accName = acc.displayName.ifBlank { acc.name }
                                CallRouteTile(
                                    title = "SIP ${i + 1}",
                                    pill = if (online) "Online" else "Offline",
                                    pillStrong = online,
                                    pillWarn = !online,
                                    pillDot = true,
                                    subtitle = listOfNotNull(
                                        accName.takeIf { it.isNotBlank() && it != acc.user },
                                        acc.user,
                                        if (hasPortal && accInfo.balanceText.isNotBlank())
                                            lx("Balance", "ব্যালেন্স") + ": " + accInfo.balanceText
                                        else "HD Voice"
                                    ).joinToString(" · "),
                                    gradient = listOf(Color(0xFF10B981), Color(0xFF0D9488)),
                                    simDigit = null,
                                    dark = dark, cardBg = cardBg, cardEdge = cardEdge,
                                    strongColor = strongColor, subColor = subColor,
                                    onClick = { onChoose("SIP#$rawIndex") }
                                )
                            }
                        }
                        sims.forEach { (slot, carrier, _) ->
                            if (activity.simShown(slot)) {
                                Spacer(Modifier.height(9.dp))
                                CallRouteTile(
                                    title = "SIM ${slot + 1}",
                                    pill = carrier.ifBlank { "SIM ${slot + 1}" },
                                    pillStrong = true,
                                    pillWarn = false,
                                    pillDot = false,
                                    subtitle = "Mobile Network",
                                    gradient = if (slot == 0) listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
                                    else listOf(Color(0xFFF43F5E), Color(0xFFDC2626)),
                                    simDigit = "${slot + 1}",
                                    dark = dark, cardBg = cardBg, cardEdge = cardEdge,
                                    strongColor = strongColor, subColor = subColor,
                                    onClick = { onChoose("SIM ${slot + 1}") }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                var lastDelta = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { lastDelta = 0f },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        lastDelta = dragAmount
                                        sheetScope.launch {
                                            dragOffset.snapTo((dragOffset.value + dragAmount).coerceAtLeast(0f))
                                        }
                                    },
                                    onDragEnd = { settleSheet(lastDelta * 45f) },
                                    onDragCancel = { settleSheet(0f) }
                                )
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSetDefault(!setDefault) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val checkEdge = if (dark) Color(0xFF475569) else Color(0xFFCBD5E1)
                            Box(
                                Modifier.size(18.dp).clip(RoundedCornerShape(5.dp))
                                    .background(if (setDefault) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .border(1.5.dp, if (setDefault) MaterialTheme.colorScheme.primary else checkEdge, RoundedCornerShape(5.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (setDefault) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                            Spacer(Modifier.width(9.dp))
                            Text(
                                "Set default for this contact", fontSize = 13.sp, fontWeight = FontWeight.Medium,
                                color = subColor, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(onClick = { dismissSmoothly() }, shape = RoundedCornerShape(50), color = cancelBg) {
                            Text(
                                "Cancel", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = cancelFg,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

/* One "route" row of the call sheet: gradient tile, title + status pill, subtitle, chevron. */
@Composable
private fun CallRouteTile(
    title: String,
    pill: String,
    pillStrong: Boolean,
    pillWarn: Boolean,
    pillDot: Boolean,
    subtitle: String,
    gradient: List<Color>,
    simDigit: String?,
    dark: Boolean,
    cardBg: Color,
    cardEdge: Color,
    strongColor: Color,
    subColor: Color,
    onClick: () -> Unit
) {
    val pillBg = when {
        pillWarn -> if (dark) Color(0xFFF59E0B).copy(alpha = 0.20f) else Color(0xFFFEF3C7)
        pillStrong -> if (dark) Color(0xFF10B981).copy(alpha = 0.20f) else Color(0xFFD1FAE5)
        else -> if (dark) Color(0xFFF43F5E).copy(alpha = 0.20f) else Color(0xFFFFE4E6)
    }
    val pillFg = when {
        pillWarn -> if (dark) Color(0xFFFCD34D) else Color(0xFFB45309)
        pillStrong -> if (dark) Color(0xFF6EE7B7) else Color(0xFF047857)
        else -> if (dark) Color(0xFFFB7185) else Color(0xFFBE123C)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardEdge),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(if (gradient.size > 1) gradient else listOf(gradient.first(), gradient.first()))),
                contentAlignment = Alignment.Center
            ) {
                if (simDigit == null) {
                    Icon(Icons.Filled.Language, null, tint = Color.White, modifier = Modifier.size(22.dp))
                } else {
                    Box(
                        Modifier.width(14.dp).height(18.dp).border(1.6.dp, Color.White, RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(simDigit, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = strongColor)
                    Spacer(Modifier.width(8.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(pillBg).padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pillDot) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(pillFg))
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(pill, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = pillFg, maxLines = 1)
                    }
                }
                Text(
                    subtitle, fontSize = 12.sp, color = subColor, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.ChevronRight, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
        }
    }
}

/* ---------- Call screen (Sonic Glass In-Call UI) ---------- */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun NativeCallScreen(
    activity: MainActivity,
    dark: Boolean,
    amoled: Boolean,
    onTheme: (Boolean) -> Unit,
    onMinimize: () -> Unit,
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onEnd: () -> Unit
) {
    var hold by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var telemetryOpen by remember { mutableStateOf(false) }
    var subPanel by remember { mutableStateOf<String?>(null) } // null | "keypad" | "transfer" | "note" | "addCall" | "audio"
    var dtmfSent by remember { mutableStateOf("") }
    var transferMode by remember { mutableStateOf("blind") } // "blind" | "attended"
    var transferNumber by remember { mutableStateOf("") }
    var addNumber by remember { mutableStateOf("") }
    /* Which SIP account the "Add call" leg goes out on (-1 = the account of the live call). */
    var addLineIndex by remember { mutableStateOf(-1) }
    /* v1.5.91: SIM slot for a second cellular call (defaults to the SIM of the live call). */
    var addSimSlot by remember { mutableStateOf(-1) }
    var noteText by remember { mutableStateOf("") }
    var toastMsg by remember { mutableStateOf("") }
    var recSec by remember { mutableStateOf(0L) }
    var showQuickReject by remember { mutableStateOf(false) }
    var showInCallNote by remember { mutableStateOf(false) }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            activity.toggleVideoCall()
            toastMsg = if (activity.videoActive) lx("HD Video enabled", "HD ভিডিও চালু হয়েছে") else lx("Video turned off", "ভিডিও বন্ধ করা হয়েছে")
        } else {
            activity.errorMessage = lx("Camera permission is needed for SIP video calls.", "ভিডিও কলের জন্য ক্যামেরা অনুমতি প্রয়োজন।")
        }
    }

    val isCell = TelecomCallBridge.currentCall != null
    val number = if (isCell) TelecomCallBridge.remoteNumber else activity.activeNumber
    val callerPhoto = remember(number) { activity.photoForNumber(number) }
    val sipCalls = if (isCell) emptyList() else activity.sipCallSummaries()
    val rawState = if (isCell) TelecomCallBridge.state else activity.callState
    /* the contact lookup scans every contact: do it when the number changes, not on every animation frame */
    val lookedUpName = remember(number, activity.resumeTick) { try { activity.contactNameForNumber(number) } catch (_: Throwable) { "" } }
    val name = if (isCell) {
        lookedUpName.ifBlank { "Phone call" }
    } else {
        activity.activeCallName.ifBlank { lookedUpName }.ifBlank { lx("Unknown caller", "অজানা কলার") }
    }
    val source = if (isCell) TelecomCallBridge.source else activity.activeCallSource
    val incoming = rawState.startsWith("Incoming", ignoreCase = true)
    val startedAt = if (isCell) {
        TelecomCallBridge.callStartedAt.takeIf { it > 0L } ?: activity.callStartedAt
    } else {
        SipEngine.callStartedAt.takeIf { it > 0L } ?: SipEngine.callStartedAtMirror.takeIf { it > 0L } ?: activity.callStartedAt
    }
    val isConnected = if (isCell) {
        TelecomCallBridge.callConnected || activity.callConnected || rawState == "Connected"
    } else {
        SipEngine.callConnected || activity.callConnected || rawState == "Connected" || rawState == "In call"
    }
    val isConnecting = !incoming && !hold && !isConnected && startedAt == 0L
    val callPhase = when {
        incoming -> "incoming"
        hold -> "hold"
        isConnecting -> "connecting"
        else -> "active"
    }

    BackHandler(enabled = !incoming && (subPanel != null || expanded || telemetryOpen)) {
        when {
            telemetryOpen -> telemetryOpen = false
            subPanel != null -> subPanel = null
            expanded -> expanded = false
        }
    }

    val context = LocalContext.current
    val tone = LocalHapticFeedback.current
    LaunchedEffect(number, incoming) {
        if (incoming) {
            hold = false
            expanded = false
            subPanel = null
        }
        if (number.isNotBlank()) {
            val fromStore = CallNotesStore.latestText(context, number)
            val fromPref = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("callnote:$number", "") ?: ""
            noteText = fromStore.ifBlank { fromPref }
        }
    }
    LaunchedEffect(toastMsg) {
        if (toastMsg.isNotBlank()) {
            delay(2200)
            toastMsg = ""
        }
    }

    var tick by remember(startedAt) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startedAt) {
        if (startedAt > 0L) {
            while (true) { tick = System.currentTimeMillis(); delay(1000) }
        }
    }
    LaunchedEffect(activity.recording) {
        if (!activity.recording) {
            recSec = 0L
        } else {
            while (activity.recording) {
                delay(1000)
                recSec++
            }
        }
    }

    val durationSec = if (startedAt > 0L) ((tick - startedAt).coerceAtLeast(0L) / 1000L) else 0L
    val durationText = String.format(java.util.Locale.US, "%02d:%02d", durationSec / 60, durationSec % 60)
    val recTimerText = String.format(java.util.Locale.US, "REC %02d:%02d", recSec / 60, recSec % 60)

    val quality = activity.callQuality()
    val qLabel = activity.qualityLabel(quality)
    val netLabel = remember(tick) { activity.networkTypeLabel() }   // a system call: once a second is plenty
    val rttMs = if (isCell) -1 else SipEngine.lastRttMs()
    val srtpLabel = if (isCell) "VoLTE" else SipEngine.lastSrtpLabel().ifBlank { "TLS · SRTP" }
    val sourceBadge = when {
        source.isNotBlank() -> source
        isCell -> "SIM 1 · HD VoLTE"
        else -> "SIP VOIP · HD AUDIO"
    }

    /* Sonic Glass Theme Tokens (100% matching HTML design) */
    val bg = when {
        dark && amoled -> Color(0xFF000000)
        dark -> Color(0xFF070C15)
        else -> Color(0xFFF6F9FC)
    }
    val surface = when {
        dark && amoled -> Color(0xFF0E1014).copy(alpha = 0.88f)
        dark -> Color(0xFF131C2C).copy(alpha = 0.78f)
        else -> Color.White.copy(alpha = 0.82f)
    }
    val surfaceSolid = when {
        dark && amoled -> Color(0xFF0A0C0F)
        dark -> Color(0xFF111927)
        else -> Color.White
    }
    val surfaceVar = when {
        dark && amoled -> Color(0xFF181B22).copy(alpha = 0.85f)
        dark -> Color(0xFF1E293B).copy(alpha = 0.75f)
        else -> Color(0xFFE2ECF5).copy(alpha = 0.72f)
    }
    val surfaceBtn = when {
        dark && amoled -> Color(0xFF1A1E26).copy(alpha = 0.92f)
        dark -> Color(0xFF1E293B).copy(alpha = 0.85f)
        else -> Color(0xFFEBF1F7).copy(alpha = 0.92f)
    }
    val textPrimary = if (dark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textVar = if (dark) Color(0xFF94A3B8) else Color(0xFF526277)
    val outline = if (dark) Color.White.copy(alpha = 0.09f) else Color(0xFF0F172A).copy(alpha = 0.08f)
    val outlineStrong = if (dark) Color.White.copy(alpha = 0.16f) else Color(0xFF0F172A).copy(alpha = 0.14f)
    val accent = if (dark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val accentSoft = if (dark) Color(0xFF38BDF8).copy(alpha = 0.15f) else Color(0xFF0284C7).copy(alpha = 0.11f)
    val accentBorder = if (dark) Color(0xFF38BDF8).copy(alpha = 0.34f) else Color(0xFF0284C7).copy(alpha = 0.28f)
    val green = Color(0xFF10B981)
    val greenDark = Color(0xFF059669)
    val greenSoft = Color(0xFF10B981).copy(alpha = 0.14f)
    val red = Color(0xFFEF4444)
    val redDark = Color(0xFFDC2626)
    val amber = Color(0xFFF59E0B)
    val amberSoft = Color(0xFFF59E0B).copy(alpha = 0.15f)
    val mesh1 = when {
        dark && amoled -> Color(0xFF0EA5E9).copy(alpha = 0.14f)
        dark -> Color(0xFF0EA5E9).copy(alpha = 0.24f)
        else -> Color(0xFF0EA5E9).copy(alpha = 0.18f)
    }
    val mesh2Target = when (callPhase) {
        "hold" -> Color(0xFFF59E0B).copy(alpha = 0.18f)
        "incoming" -> Color(0xFF10B981).copy(alpha = 0.20f)
        else -> when {
            dark && amoled -> Color(0xFF06B6D4).copy(alpha = 0.08f)
            dark -> Color(0xFF06B6D4).copy(alpha = 0.14f)
            else -> Color(0xFF38BDF8).copy(alpha = 0.14f)
        }
    }
    val mesh2 by animateColorAsState(mesh2Target, tween(320), label = "mesh2")
    val orbRingBase = when {
        callPhase == "incoming" -> Color(0xFF10B981).copy(alpha = 0.30f)
        callPhase == "hold" -> Color(0xFFF59E0B).copy(alpha = 0.35f)
        dark -> Color(0xFF38BDF8).copy(alpha = 0.20f)
        else -> Color(0xFF0284C7).copy(alpha = 0.16f)
    }
    val dockBg = when {
        dark && amoled -> Color(0xFF0C0E12).copy(alpha = 0.94f)
        dark -> Color(0xFF0F1726).copy(alpha = 0.88f)
        else -> Color.White.copy(alpha = 0.88f)
    }

    val orbGradient = when (callPhase) {
        "incoming" -> listOf(Color(0xFF10B981), Color(0xFF059669))
        "hold" -> listOf(Color(0xFFF59E0B), Color(0xFFD97706))
        "connecting" -> listOf(Color(0xFF06B6D4), Color(0xFF0284C7))
        else -> listOf(Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF06B6D4))
    }
    val orbShadowColor = when (callPhase) {
        "incoming" -> Color(0xFF10B981).copy(alpha = 0.42f)
        "hold" -> Color(0xFFF59E0B).copy(alpha = 0.34f)
        else -> Color(0xFF0284C7).copy(alpha = 0.36f)
    }

    /* Continuous Animations matching Sonic Glass CSS keyframes */
    val infinite = rememberInfiniteTransition(label = "sonic")
    val eqPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "eq"
    )
    val rippleProg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "ripple"
    )
    val coreBreathScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val coreRingCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "ringCycle"
    )
    val waveCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "wave"
    )
    val dotPulseScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dotScale"
    )
    val dotPulseAlpha by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dotAlpha"
    )
    val recBlinkAlpha by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "recBlink"
    )
    val acceptGlowAlpha by infinite.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "acceptGlow"
    )

    val orbScale by animateFloatAsState(
        targetValue = if (expanded && !incoming) 0.76f else 1f,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "orbStageScale"
    )
    val chevronRot by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "chevronRot"
    )

    Box(Modifier.fillMaxSize().background(bg)) {
        /* Ambient Sonic Mesh Background */
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(mesh1, Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.05f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.5f, h * 0.05f),
                radius = w * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(mesh2, Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.43f),
                    radius = w * 0.66f
                ),
                center = Offset(w * 0.5f, h * 0.43f),
                radius = w * 0.66f
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            /* Top Telemetry Header */
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                /* Left Minimize Button */
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(surface)
                        .border(1.dp, outline, CircleShape)
                        .clickable { onMinimize() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.CloseFullscreen,
                        contentDescription = lx("Minimize", "মিনিমাইজ"),
                        tint = textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                /* Center Telemetry Pill with 4-Bar Live Equalizer */
                Surface(
                    onClick = { telemetryOpen = !telemetryOpen },
                    shape = RoundedCornerShape(999.dp),
                    color = accentSoft,
                    border = BorderStroke(1.dp, accentBorder)
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            Modifier.height(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val eqActive = !activity.muted && !hold
                            val baseHeights = listOf(5f, 11f, 8f, 6f)
                            val delays = listOf(0f, 0.85f, 1.7f, 2.55f)
                            baseHeights.forEachIndexed { idx, baseH ->
                                val scale = if (eqActive) {
                                    val wave = (sin(eqPhase + delays[idx]) + 1f) * 0.5f
                                    0.45f + 0.55f * wave
                                } else 0.35f
                                Box(
                                    Modifier
                                        .width(2.2.dp)
                                        .height(baseH.dp)
                                        .graphicsLayer { scaleY = scale }
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(accent.copy(alpha = if (eqActive) 1f else 0.5f))
                                )
                            }
                        }
                        Text(
                            text = sourceBadge.uppercase(),
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(Icons.Filled.Lock, null, tint = accent, modifier = Modifier.size(12.dp))
                    }
                }

                /* Right Theme Toggle Button */
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(surface)
                        .border(1.dp, outline, CircleShape)
                        .clickable { onTheme(!dark) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (dark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = lx("Toggle theme", "থিম পরিবর্তন"),
                        tint = textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            /* Caller Identity Block */
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = name,
                    color = textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.6).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = number,
                    color = textVar,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                    modifier = Modifier.padding(top = 3.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                /* Status Row */
                FlowRow(
                    Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    /* Live Status Pill */
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = surface,
                        border = BorderStroke(1.dp, outline)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            val pulsing = callPhase == "connecting" || callPhase == "incoming"
                            val dotColor = if (callPhase == "hold") amber else green
                            Box(
                                Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (callPhase == "hold") amberSoft else greenSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .graphicsLayer {
                                            if (pulsing) {
                                                scaleX = dotPulseScale
                                                scaleY = dotPulseScale
                                                alpha = dotPulseAlpha
                                            }
                                        }
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                            }
                            Text(
                                text = when (callPhase) {
                                    "incoming" -> if (isCell) lx("Incoming SIM Call…", "ইনকামিং SIM কল…") else lx("Incoming SIP Call…", "ইনকামিং SIP কল…")
                                    "connecting" -> rawState.ifBlank { lx("Connecting…", "সংযোগ হচ্ছে…") }
                                    else -> "${lx("Connected", "কল রিসিভ")} · $durationText"
                                },
                                color = if (callPhase == "active") green else textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = if (callPhase == "active" || callPhase == "hold") FontFamily.Monospace else FontFamily.Default
                            )
                        }
                    }

                    /* Network Badge */
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = surfaceVar
                    ) {
                        Row(
                            Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                if (netLabel.contains("Wi-Fi", true)) Icons.Filled.Wifi else Icons.Filled.SignalCellularAlt,
                                null,
                                tint = textVar,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(netLabel, color = textVar, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    /* Live SIP quality — measured locally from the provider's RTP/RTCP */
                    if (!isCell && isConnected) {
                        CallQualityChip(
                            quality = quality,
                            rttMs = rttMs,
                            jitterMs = SipEngine.lastJitterMs(),
                            lossPct = SipEngine.lastLossPct(),
                            idleColor = textVar,
                            bg = surfaceVar
                        )
                    }

                    /* Recording Pill */
                    if (activity.recording) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = red.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, red.copy(alpha = 0.35f))
                        ) {
                            Row(
                                Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    Modifier
                                        .size(7.dp)
                                        .graphicsLayer { alpha = recBlinkAlpha }
                                        .clip(CircleShape)
                                        .background(red)
                                )
                                Text(recTimerText, color = red, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }

                    /* Hold Pill */
                    if (hold && !incoming) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = amberSoft,
                            border = BorderStroke(1.dp, amber.copy(alpha = 0.38f))
                        ) {
                            Text(
                                text = lx("ON HOLD", "হোল্ড করা"),
                                color = amber,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                /* Second Line Pill + Swap / Merge (SIP lines and cellular call waiting) */
                val cellSecondLine = isCell && TelecomCallBridge.callCount > 1
                if (sipCalls.size > 1 || cellSecondLine) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentSoft,
                        border = BorderStroke(1.dp, accentBorder),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                if (isCell) {
                                    "${TelecomCallBridge.remoteNumber.ifBlank { lx("Line 2", "লাইন ২") }} · ${lx("Call waiting", "কল ওয়েটিং")}"
                                } else {
                                    "${sipCalls.last().number.ifBlank { "Line ${sipCalls.size}" }} · ${lx("Line ${sipCalls.size} Active", "লাইন ${sipCalls.size} সক্রিয়")}"
                                },
                                color = accent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                lx("Swap", "বদল"),
                                color = textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(surfaceBtn)
                                    .clickable {
                                        if (isCell) {
                                            val ok = TelecomCallBridge.swapCalls()
                                            toastMsg = if (ok) lx("Switched to the other call", "অন্য লাইনে গেলাম") else lx("No held call to swap", "বদলানোর জন্য হোল্ড করা কল নেই")
                                        } else activity.swapSipCalls()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                            Text(
                                lx("Merge", "মার্জ"),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(green)
                                    .clickable {
                                        if (isCell) {
                                            val ok = TelecomCallBridge.mergeCalls()
                                            toastMsg = if (ok) lx("Calls merged", "কল মার্জ হয়েছে") else lx("Merge is not available on this call", "এই কলে মার্জ সম্ভব নয়")
                                        } else {
                                            val ok = activity.mergeSipCalls()
                                            toastMsg = if (ok) lx("Calls merged", "কল মার্জ হয়েছে") else lx("Merge needs two connected calls", "মার্জের জন্য দুটি সংযুক্ত কল দরকার")
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                /* Call Waiting Banner (SIP waiting call, or a second cellular call) */
                val cellWaiting = isCell && TelecomCallBridge.waitingIncoming
                if (cellWaiting) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = surface,
                        border = BorderStroke(1.dp, green.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "${lx("CALL WAITING", "কল ওয়েটিং")} · ${TelecomCallBridge.remoteNumber.ifBlank { lx("Second call", "দ্বিতীয় কল") }}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = green
                            )
                            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val ok = TelecomCallBridge.answerWaiting()
                                        if (ok) { toastMsg = lx("Answered · first call on hold", "রিসিভ হলো · আগের কল হোল্ডে") }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = green)
                                ) { Text(lx("Answer & hold", "রিসিভ ও হোল্ড"), fontSize = 12.sp, color = Color.White) }
                                OutlinedButton(onClick = { TelecomCallBridge.declineWaiting() }, modifier = Modifier.weight(1f)) {
                                    Text(lx("Decline", "প্রত্যাখ্যান"), fontSize = 12.sp, color = textPrimary)
                                }
                            }
                        }
                    }
                }
                if (!isCell && activity.callWaiting) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = surface,
                        border = BorderStroke(1.dp, green.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "${lx("CALL WAITING", "কল ওয়েটিং")} · ${activity.waitingName.ifBlank { activity.waitingNumber }}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = green
                            )
                            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        /* the NEW call is the live one: only mark "on hold" when the answer failed would be wrong too */
                                        if (activity.answerWaitingCall()) toastMsg = lx("Answered · first call on hold", "রিসিভ হলো · আগের কল হোল্ডে")
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = green)
                                ) { Text(lx("Answer & hold", "রিসিভ ও হোল্ড"), fontSize = 12.sp, color = Color.White) }
                                OutlinedButton(onClick = { activity.declineWaitingCall() }, modifier = Modifier.weight(1f)) {
                                    Text(lx("Decline", "প্রত্যাখ্যান"), fontSize = 12.sp, color = textPrimary)
                                }
                            }
                        }
                    }
                }
            }

            /* Signature Centerpiece: Sonic Audio Orb */
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (telemetryOpen) telemetryOpen = false
                        if (expanded) {
                            expanded = false
                            subPanel = null
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    Modifier
                        .size(196.dp)
                        .graphicsLayer {
                            scaleX = orbScale
                            scaleY = orbScale
                        },
                    contentAlignment = Alignment.Center
                ) {
                    /* 3 Concentric Ripple Rings */
                    val ringSizes = listOf(116.dp, 152.dp, 188.dp)
                    val ringOffsets = listOf(0f, 0.28f, 0.56f)
                    ringSizes.forEachIndexed { idx, sz ->
                        val phase = (rippleProg + ringOffsets[idx]) % 1f
                        val ease = FastOutSlowInEasing.transform(phase)
                        val rScale = if (callPhase == "hold") 1f else (0.84f + 0.38f * ease)
                        val rAlpha = if (callPhase == "hold") 0.25f else ((1f - ease) * 0.90f)
                        Box(
                            Modifier
                                .size(sz)
                                .graphicsLayer {
                                    scaleX = rScale
                                    scaleY = rScale
                                    alpha = rAlpha
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color.Transparent, orbRingBase.copy(alpha = orbRingBase.alpha * 0.45f))
                                    )
                                )
                                .border(1.5.dp, orbRingBase, CircleShape)
                        )
                    }

                    /* 104dp Orb Core */
                    val coreScale = when (callPhase) {
                        "connecting" -> coreBreathScale
                        "incoming" -> 1f + 0.05f * ((sin(coreRingCycle) + 1f) * 0.5f)
                        else -> 1f
                    }
                    val coreRot = if (callPhase == "incoming") sin(coreRingCycle) * 5f else 0f
                    Box(
                        Modifier
                            .size(104.dp)
                            .graphicsLayer {
                                scaleX = coreScale
                                scaleY = coreScale
                                rotationZ = coreRot
                            }
                            .shadow(18.dp, CircleShape, ambientColor = orbShadowColor, spotColor = orbShadowColor)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(orbGradient))
                            .border(1.5.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (callerPhoto.isNotBlank()) {
                            PersonAvatar(Person(name, number, name.firstOrNull()?.toString() ?: "?", photoUri = callerPhoto), callerPhoto, accent, 98.dp, {})
                        } else {
                            Icon(
                                Icons.Filled.Call,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                /* 7-bar Live Mini Waveform underneath Orb (fixed height slot + GPU scaleY so zero layout jitter) */
                val waveAlpha by animateFloatAsState(if (!expanded && !incoming) 1f else 0f, tween(120), label = "waveAlpha")
                Row(
                    Modifier
                        .padding(top = 8.dp)
                        .height(22.dp)
                        .graphicsLayer { alpha = waveAlpha },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val barHeights = listOf(8f, 15f, 20f, 12f, 18f, 10f, 14f)
                    val barOffsets = listOf(0f, 0.78f, 1.57f, 2.35f, 1.05f, 1.83f, 0.52f)
                    val waveLive = !activity.muted && !hold && callPhase == "active"
                    barHeights.forEachIndexed { idx, maxH ->
                        val frac = if (waveLive) {
                            0.32f + 0.68f * ((sin(waveCycle + barOffsets[idx]) + 1f) * 0.5f)
                        } else 0.22f
                        Box(
                            Modifier
                                .width(3.dp)
                                .height(maxH.dp)
                                .graphicsLayer { scaleY = frac }
                                .clip(RoundedCornerShape(999.dp))
                                .background(accent.copy(alpha = if (waveLive) 0.72f else 0.30f))
                        )
                    }
                }
            }

            /* Collapsible Floating Glass Control Dock (single clean expansion animation, no fighting animateContentSize) */
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = dockBg,
                border = BorderStroke(1.dp, outline),
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (incoming) {
                        /* Incoming Call Action Bar */
                        Surface(
                            onClick = { showQuickReject = true },
                            shape = RoundedCornerShape(999.dp),
                            color = surfaceBtn,
                            border = BorderStroke(1.dp, outlineStrong)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Message, null, tint = textPrimary, modifier = Modifier.size(14.dp))
                                Text(lx("Reply with SMS", "SMS দিয়ে উত্তর দিন"), color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .shadow(12.dp, RoundedCornerShape(22.dp), ambientColor = red.copy(alpha = 0.34f), spotColor = red.copy(alpha = 0.34f))
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Brush.linearGradient(listOf(red, redDark)))
                                    .clickable { onDecline() },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.CallEnd, lx("Decline", "প্রত্যাখ্যান"), tint = Color.White, modifier = Modifier.size(20.dp))
                                    Text(lx("Decline", "প্রত্যাখ্যান"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = green.copy(alpha = acceptGlowAlpha), spotColor = green.copy(alpha = acceptGlowAlpha))
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Brush.linearGradient(listOf(green, greenDark)))
                                    .clickable { onAnswer() },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Call, lx("Accept", "গ্রহণ করুন"), tint = Color.White, modifier = Modifier.size(19.dp))
                                    Text(lx("Accept", "গ্রহণ করুন"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        /* Handle / Chevron Pill (clean tap or vertical swipe up/down without double-triggering) */
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    var totalDrag = 0f
                                    detectVerticalDragGestures(
                                        onDragStart = { totalDrag = 0f },
                                        onVerticalDrag = { _, dragAmount -> totalDrag += dragAmount },
                                        onDragEnd = {
                                            if (totalDrag < -36f) expanded = true
                                            else if (totalDrag > 36f) { expanded = false; subPanel = null }
                                        }
                                    )
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    expanded = !expanded
                                    if (!expanded) subPanel = null
                                }
                                .padding(top = 6.dp, bottom = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                Modifier
                                    .width(38.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(outlineStrong)
                            )
                            Icon(
                                Icons.Filled.KeyboardArrowUp,
                                contentDescription = if (expanded) lx("Collapse", "বন্ধ করুন") else lx("Expand", "খুলুন"),
                                tint = textVar,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = chevronRot }
                            )
                        }

                        /* Expandable Drawer Area */
                        AnimatedVisibility(
                            visible = expanded,
                            enter = expandVertically(tween(130, easing = FastOutSlowInEasing)) + fadeIn(tween(110)),
                            exit = shrinkVertically(tween(110, easing = FastOutSlowInEasing)) + fadeOut(tween(90))
                        ) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 330.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(bottom = 16.dp)
                            ) {
                                if (subPanel == null) {
                                    /* 4x2 Action Grid (exact Sonic Glass layout) */
                                    val routeShort = when (activity.prefsRouteChoice()) {
                                        "speaker" -> lx("Speaker", "স্পিকার")
                                        "bluetooth" -> lx("Bluetooth", "ব্লুটুথ")
                                        "usb" -> "USB-C"
                                        "wired" -> lx("Wired", "হেডসেট")
                                        "earpiece" -> lx("Earpiece", "ইয়ারপিস")
                                        else -> when (activity.autoHeadsetName()) {
                                            "usb" -> "USB-C"
                                            "wired" -> lx("Wired", "হেডসেট")
                                            "bluetooth" -> "Bluetooth"
                                            else -> lx("Audio", "অডিও")
                                        }
                                    }
                                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                            SonicControlBtn(
                                                icon = Icons.Filled.SwapHoriz,
                                                label = lx("Transfer", "ট্রান্সফার"),
                                                boxBg = surfaceBtn,
                                                border = outline,
                                                iconTint = textPrimary,
                                                labelColor = textVar,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                /* v1.5.91: the tile is no longer a dead end on a SIM call -
                                                   the panel explains what Android does allow. */
                                                subPanel = if (isCell) "transferSim" else "transfer"
                                            }
                                            SonicControlBtn(
                                                icon = Icons.Filled.PersonAdd,
                                                label = lx("Add call", "কল যোগ"),
                                                boxBg = if (sipCalls.size > 1) accent else surfaceBtn,
                                                border = if (sipCalls.size > 1) accent else outline,
                                                iconTint = if (sipCalls.size > 1) Color.White else textPrimary,
                                                labelColor = if (sipCalls.size > 1) accent else textVar,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                /* v1.5.91: "Add call" now works on a SIM call too - Android
                                                   holds the running call and dials the second number. */
                                                subPanel = if (isCell) "addCallSim" else "addCall"
                                            }
                                            SonicControlBtn(
                                                icon = Icons.Filled.Dialpad,
                                                label = lx("Keypad", "কীপ্যাড"),
                                                boxBg = surfaceBtn,
                                                border = outline,
                                                iconTint = textPrimary,
                                                labelColor = textVar,
                                                modifier = Modifier.weight(1f)
                                            ) { subPanel = "keypad" }
                                            SonicControlBtn(
                                                icon = Icons.Filled.Pause,
                                                label = lx("Hold", "হোল্ড"),
                                                boxBg = if (hold) amber else surfaceBtn,
                                                border = if (hold) amber else outline,
                                                iconTint = if (hold) Color.White else textPrimary,
                                                labelColor = if (hold) amber else textVar,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                hold = !hold
                                                activity.toggleHold(hold)
                                                toastMsg = if (hold) lx("Call placed on hold", "কল হোল্ড করা হয়েছে") else lx("Call resumed", "কল পুনরায় চালু হয়েছে")
                                            }
                                        }
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                            SonicControlBtn(
                                                icon = Icons.Filled.FiberManualRecord,
                                                label = lx("Record", "রেকর্ড"),
                                                boxBg = if (activity.recording) red else surfaceBtn,
                                                border = if (activity.recording) red else outline,
                                                iconTint = if (activity.recording) Color.White else textPrimary,
                                                labelColor = if (activity.recording) red else textVar,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (!isCell) {
                                                    val wasRec = activity.recording
                                                    activity.toggleCallRecording()
                                                    if (!wasRec && activity.recording) toastMsg = lx("Recording started", "কল রেকর্ডিং শুরু হয়েছে")
                                                    else if (wasRec && !activity.recording) toastMsg = lx("Recording saved", "রেকর্ডিং সেভ করা হয়েছে")
                                                } else {
                                                    toastMsg = lx("Recording is available for SIP calls", "রেকর্ডিং শুধু SIP কলে কাজ করে")
                                                }
                                            }
                                            SonicControlBtn(
                                                icon = if (activity.videoActive) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                                                label = lx("Video", "ভিডিও"),
                                                boxBg = if (activity.videoActive) accent else surfaceBtn,
                                                border = if (activity.videoActive) accent else outline,
                                                iconTint = if (activity.videoActive) Color.White else textPrimary,
                                                labelColor = if (activity.videoActive) accent else textVar,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (isCell) {
                                                    toastMsg = lx("Video toggle is for SIP calls", "ভিডিও শুধু SIP কলে কাজ করে")
                                                } else if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                                    activity.toggleVideoCall()
                                                    toastMsg = if (activity.videoActive) lx("HD Video enabled", "HD ভিডিও চালু হয়েছে") else lx("Video turned off", "ভিডিও বন্ধ করা হয়েছে")
                                                } else {
                                                    camPermLauncher.launch(Manifest.permission.CAMERA)
                                                }
                                            }
                                            SonicControlBtn(
                                                icon = Icons.Filled.EditNote,
                                                label = lx("Note", "নোট"),
                                                boxBg = if (noteText.isNotBlank()) accent else surfaceBtn,
                                                border = if (noteText.isNotBlank()) accent else outline,
                                                iconTint = if (noteText.isNotBlank()) Color.White else textPrimary,
                                                labelColor = if (noteText.isNotBlank()) accent else textVar,
                                                modifier = Modifier.weight(1f)
                                            ) { subPanel = "note" }
                                            /* Coloured as soon as the call audio is NOT on the plain
                                               earpiece: speaker, Bluetooth, wired or USB-C. */
                                            val audioActive = activity.speaker || activity.headsetConnected() ||
                                                activity.prefsRouteChoice() != "auto"
                                            SonicControlBtn(
                                                icon = Icons.Filled.Headset,
                                                label = routeShort,
                                                boxBg = if (audioActive) accent else surfaceBtn,
                                                border = if (audioActive) accent else outline,
                                                iconTint = if (audioActive) Color.White else textPrimary,
                                                labelColor = if (audioActive) accent else textVar,
                                                modifier = Modifier.weight(1f)
                                            ) { subPanel = "audio" }
                                        }
                                    }
                                } else {
                                    /* In-Place Sub-Panels inside Glass Dock */
                                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = when (subPanel) {
                                                    "keypad" -> lx("In-Call Keypad", "ইন-কল কীপ্যাড")
                                                    "transfer" -> lx("Transfer Call", "কল ট্রান্সফার")
                                                    "transferSim" -> lx("Transfer Call", "কল ট্রান্সফার")
                                                    "addCall" -> lx("Add Call", "কল যোগ করুন")
                                                    "addCallSim" -> lx("Add Call", "কল যোগ করুন")
                                                    "audio" -> lx("Audio Output", "অডিও আউটপুট")
                                                    else -> lx("Quick Call Note", "দ্রুত কল নোট")
                                                },
                                                color = textPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                onClick = { subPanel = null; addLineIndex = -1 },
                                                shape = RoundedCornerShape(999.dp),
                                                color = surfaceBtn
                                            ) {
                                                Text(
                                                    text = if (subPanel == "keypad") lx("Done", "সম্পন্ন") else lx("Back", "ফিরুন"),
                                                    color = textVar,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        when (subPanel) {
                                            "keypad" -> {
                                                Row(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 32.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = dtmfSent.ifBlank { lx("Tap digits to send DTMF", "DTMF পাঠাতে চাপুন") },
                                                        color = if (dtmfSent.isBlank()) textVar else textPrimary,
                                                        fontSize = if (dtmfSent.isBlank()) 12.sp else 21.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = if (dtmfSent.isBlank()) 0.sp else 2.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f),
                                                        textAlign = TextAlign.Center
                                                    )
                                                    if (dtmfSent.isNotEmpty()) {
                                                        Icon(
                                                            Icons.Filled.Backspace,
                                                            lx("Clear", "মুছুন"),
                                                            tint = textVar,
                                                            modifier = Modifier.size(18.dp).clickable { dtmfSent = dtmfSent.dropLast(1) }
                                                        )
                                                    }
                                                }
                                                val keys = listOf("1","2","3","4","5","6","7","8","9","*","0","#")
                                                keys.chunked(3).forEach { row ->
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        row.forEach { k ->
                                                            Box(
                                                                Modifier
                                                                    .weight(1f)
                                                                    .height(44.dp)
                                                                    .clip(RoundedCornerShape(14.dp))
                                                                    .background(surfaceBtn)
                                                                    .border(1.dp, outline, RoundedCornerShape(14.dp))
                                                                    .clickable {
                                                                        tone.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                        activity.sendDtmf(k[0])
                                                                        dtmfSent = (dtmfSent + k).takeLast(24)
                                                                    },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(k, color = textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            "transfer" -> {
                                                Row(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(surfaceVar)
                                                        .padding(3.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    listOf("blind" to lx("Blind", "ব্লাইন্ড"), "attended" to lx("Attended", "অ্যাটেন্ডেড")).forEach { (id, lbl) ->
                                                        val sel = transferMode == id
                                                        Box(
                                                            Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(9.dp))
                                                                .background(if (sel) surfaceSolid else Color.Transparent)
                                                                .clickable { transferMode = id }
                                                                .padding(vertical = 6.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(lbl, color = if (sel) textPrimary else textVar, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                                        }
                                                    }
                                                }
                                                val quick = remember { activity.recentNumbers(4) }
                                                if (quick.isNotEmpty()) {
                                                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        quick.forEach { (lbl, num) ->
                                                            Surface(onClick = { transferNumber = num }, shape = RoundedCornerShape(999.dp), color = surfaceBtn) {
                                                                Text(lbl, color = textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                                OutlinedTextField(
                                                    value = transferNumber,
                                                    onValueChange = { transferNumber = it },
                                                    singleLine = true,
                                                    placeholder = { Text(lx("Extension or number (e.g. 1002)", "এক্সটেনশন বা নম্বর লিখুন"), fontSize = 12.5.sp) },
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Button(
                                                    onClick = {
                                                        val ok = if (transferMode == "attended") activity.attendedTransfer() else activity.blindTransfer(transferNumber)
                                                        if (ok) {
                                                            toastMsg = lx("Transferring call…", "কল ট্রান্সফার হচ্ছে…")
                                                            transferNumber = ""
                                                            subPanel = null
                                                        } else {
                                                            toastMsg = lx("Transfer did not start — check Live SIP logs", "ট্রান্সফার শুরু হয়নি — লাইভ SIP লগ দেখুন")
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth().height(42.dp)
                                                ) { Text(lx("Transfer Now", "ট্রান্সফার করুন"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                            }
                                            "transferSim" -> {
                                                /* A mobile (SIM) call cannot be handed to another number from
                                                   an app: Android's telephony API has no transfer call for an
                                                   InCallService. Say that plainly and offer the two things
                                                   that DO work - a second call plus merge. */
                                                Text(
                                                    lx("Android does not allow an app to transfer a mobile call. Add a second call and merge them instead — everyone ends up in one conversation.",
                                                       "অ্যান্ড্রয়েডে অ্যাপ থেকে মোবাইল (SIM) কল সরাসরি অন্য নম্বরে ট্রান্সফার করা যায় না। এর বদলে দ্বিতীয় কল যোগ করে মার্জ করুন — সবাই একসাথে কথা বলতে পারবেন।"),
                                                    color = textVar, fontSize = 11.5.sp, lineHeight = 16.sp
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                Button(
                                                    onClick = { subPanel = "addCallSim" },
                                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth().height(42.dp)
                                                ) { Text(lx("Add a second call", "দ্বিতীয় কল যোগ করুন"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                            }
                                            "addCallSim" -> {
                                                /* Second cellular call. Android puts the call that is already
                                                   connected on hold by itself, then Swap / Merge become
                                                   available on the call screen. */
                                                val simSlots = remember(activity.accountsTick, subPanel) { activity.activeSimSlots() }
                                                val currentSlot = remember(subPanel) { activity.currentSimSlot() }
                                                if (simSlots.size > 1) {
                                                    Text(
                                                        lx("Call out on", "যে সিম দিয়ে কল"),
                                                        color = textVar, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(bottom = 6.dp)
                                                    )
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        simSlots.forEach { slot ->
                                                            val sel = (if (addSimSlot >= 0) addSimSlot else currentSlot) == slot
                                                            Surface(
                                                                onClick = { addSimSlot = slot },
                                                                shape = RoundedCornerShape(50),
                                                                color = if (sel) accent else surfaceBtn,
                                                                border = BorderStroke(1.dp, if (sel) accent else outline)
                                                            ) {
                                                                Text(
                                                                    lx("SIM ${slot + 1}", "সিম ${slot + 1}"),
                                                                    color = if (sel) Color.White else textPrimary,
                                                                    fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
                                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Spacer(Modifier.height(8.dp))
                                                }
                                                OutlinedTextField(
                                                    value = addNumber,
                                                    onValueChange = { addNumber = it.filter { c -> c.isDigit() || c == '+' || c == '*' || c == '#' } },
                                                    singleLine = true,
                                                    placeholder = { Text(lx("Number for the second call…", "দ্বিতীয় কলে যাকে কল করবেন…"), fontSize = 12.5.sp) },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                Button(
                                                    onClick = {
                                                        val slot = if (addSimSlot >= 0) addSimSlot else currentSlot
                                                        if (activity.startSecondCellCall(addNumber, slot)) {
                                                            addNumber = ""
                                                            addSimSlot = -1
                                                            subPanel = null
                                                            toastMsg = lx("Second call dialing — first call is on hold", "দ্বিতীয় কল যাচ্ছে — প্রথম কল হোল্ডে আছে")
                                                        } else {
                                                            toastMsg = lx("Could not start the second call", "দ্বিতীয় কল শুরু করা যায়নি")
                                                        }
                                                    },
                                                    enabled = addNumber.isNotBlank(),
                                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth().height(42.dp)
                                                ) { Text(lx("Call 2nd Line", "২য় লাইন কল করুন"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                            }
                                            "addCall" -> {
                                                /* The line the second call goes out on: it defaults to the
                                                   account this call is already using and can be switched
                                                   when several SIP accounts are enabled. The pairs keep
                                                   the REAL account index - addSipCall resolves it against
                                                   liblinphone's account list, so a filtered position would
                                                   dial the wrong line once an account is switched off. */
                                                val lineAccounts = remember(activity.accountsTick) {
                                                    activity.accountsList().withIndex()
                                                        .filter { it.value.enabled && it.value.user.isNotBlank() && it.value.domain.isNotBlank() }
                                                        .map { it.index to it.value }
                                                }
                                                if (lineAccounts.size > 1) {
                                                    Text(
                                                        lx("Call out on", "যে লাইন দিয়ে কল"),
                                                        color = textVar, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(bottom = 6.dp)
                                                    )
                                                    Row(
                                                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        lineAccounts.forEachIndexed { i, pair ->
                                                            val realIndex = pair.first
                                                            val acc = pair.second
                                                            val activeKey = activity.activeAccountKeyOrEmpty()
                                                            val key = "${acc.user}@${acc.domain}"
                                                            val sel = if (addLineIndex >= 0) addLineIndex == realIndex
                                                                      else if (activeKey.isBlank()) i == 0
                                                                      else key.equals(activeKey, ignoreCase = true)
                                                            Surface(
                                                                onClick = { addLineIndex = realIndex },
                                                                shape = RoundedCornerShape(50),
                                                                color = if (sel) accent else surfaceBtn,
                                                                border = BorderStroke(1.dp, if (sel) accent else outline)
                                                            ) {
                                                                Text(
                                                                    acc.displayName.ifBlank { acc.name }.ifBlank { acc.user },
                                                                    color = if (sel) Color.White else textPrimary,
                                                                    fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
                                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Spacer(Modifier.height(8.dp))
                                                }
                                                OutlinedTextField(
                                                    value = addNumber,
                                                    onValueChange = { addNumber = it.filter { c -> !c.isWhitespace() } },   // SIP addresses have letters and @
                                                    singleLine = true,
                                                    placeholder = { Text(lx("Number or SIP address…", "নম্বর বা SIP ঠিকানা…"), fontSize = 12.5.sp) },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                Button(
                                                    onClick = {
                                                        if (activity.addSipCall(addNumber, addLineIndex)) {
                                                            addNumber = ""
                                                            subPanel = null
                                                            toastMsg = lx("2nd line dialing…", "২য় লাইন ডায়াল হচ্ছে…")
                                                        } else {
                                                            toastMsg = lx("Could not start the second SIP call", "দ্বিতীয় SIP কল শুরু করা যায়নি")
                                                        }
                                                    },
                                                    enabled = addNumber.isNotBlank(),
                                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth().height(42.dp)
                                                ) { Text(lx("Call 2nd Line", "২য় লাইন কল করুন"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                            }
                                            "audio" -> {
                                                val selected = remember(subPanel, activity.resumeTick) { activity.activeAudioRouteKey() }
                                                activity.audioRouteOptions().forEach { (id, lbl) ->
                                                    val sel = selected == id
                                                    Surface(
                                                        onClick = {
                                                            activity.setCallRoute(id)
                                                            if (!isCell) activity.restartCallAudio()
                                                            toastMsg = "${lx("Audio output", "অডিও আউটপুট")}: $lbl"
                                                            subPanel = null
                                                        },
                                                        shape = RoundedCornerShape(14.dp),
                                                        color = if (sel) accentSoft else surfaceBtn,
                                                        border = BorderStroke(1.dp, if (sel) accentBorder else outline),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                                            Text(lbl, color = if (sel) accent else textPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                                            if (sel) Icon(Icons.Filled.Check, null, tint = accent, modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                }
                                                if (!isCell) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            activity.restartCallAudio()
                                                            toastMsg = lx("Restarting call audio…", "কল অডিও রিস্টার্ট হচ্ছে…")
                                                            subPanel = null
                                                        },
                                                        shape = RoundedCornerShape(14.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(lx("Restart call audio", "কল অডিও রিস্টার্ট করুন"), fontSize = 12.sp, color = textPrimary)
                                                    }
                                                }
                                                if (SipEngine.bluetoothConnected() && !SipEngine.bluetoothCallAudioReady()) {
                                                    Text(
                                                        lx("This headset is paired for music only (A2DP). For call audio it must support Hands-Free (HFP).", "এই হেডসেটটি শুধু মিউজিক (A2DP)-এর জন্য পেয়ার করা। কলের অডিওর জন্য Hands-Free (HFP) চালু করুন।"),
                                                        fontSize = 11.sp, color = textVar
                                                    )
                                                }
                                            }
                                            "note" -> {
                                                OutlinedTextField(
                                                    value = noteText,
                                                    onValueChange = { noteText = it },
                                                    minLines = 3,
                                                    maxLines = 4,
                                                    placeholder = { Text(lx("Type important details from this call...", "এই কলের গুরুত্বপূর্ণ তথ্য লিখুন..."), fontSize = 12.5.sp) },
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedButton(
                                                        onClick = { showInCallNote = true },
                                                        shape = RoundedCornerShape(14.dp),
                                                        modifier = Modifier.height(42.dp)
                                                    ) {
                                                        Text(lx("All notes", "সব নোট"), fontSize = 12.sp, color = textPrimary)
                                                    }
                                                    Button(
                                                        onClick = {
                                                            val clean = noteText.trim()
                                                            if (number.isNotBlank()) {
                                                                context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString("callnote:$number", clean).apply()
                                                                if (clean.isNotBlank()) CallNotesStore.add(context, number, name, clean)
                                                            }
                                                            toastMsg = if (clean.isNotBlank()) lx("Call note saved to contact", "কল নোট সেভ হয়েছে") else lx("Type a note first", "আগে কিছু লিখুন")
                                                            if (clean.isNotBlank()) subPanel = null
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                                                        shape = RoundedCornerShape(14.dp),
                                                        modifier = Modifier.weight(1f).height(42.dp)
                                                    ) { Text(lx("Save Note", "নোট সেভ করুন"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        /* Primary Always-Visible Bottom Bar */
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            /* End pill: it shrinks with the row so three round buttons (Mute,
                               Speaker, Add call) still fit on a narrow phone instead of being
                               pushed off the screen edge. */
                            Box(
                                Modifier
                                    .weight(1f)
                                    .widthIn(max = 168.dp)
                                    .heightIn(min = 56.dp)
                                    .height(56.dp)
                                    .shadow(12.dp, RoundedCornerShape(22.dp), ambientColor = red.copy(alpha = 0.36f), spotColor = red.copy(alpha = 0.36f))
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Brush.linearGradient(listOf(red, redDark)))
                                    .clickable { onEnd() },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.CallEnd, lx("End", "কাটুন"), tint = Color.White, modifier = Modifier.size(22.dp))
                                    Text(lx("End", "কাটুন"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(Modifier.width(10.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                /* Mute 60dp round button */
                                Box(
                                    Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(if (activity.muted) textPrimary else surfaceBtn)
                                        .border(1.dp, if (activity.muted) textPrimary else outline, CircleShape)
                                        .clickable {
                                            val next = !activity.muted
                                            activity.toggleMute(next)
                                            toastMsg = if (next) lx("Microphone muted", "মাইক্রোফোন মিউট করা হয়েছে") else lx("Microphone unmuted", "মাইক্রোফোন আনমিউট করা হয়েছে")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (activity.muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                        contentDescription = lx("Mute", "মিউট"),
                                        tint = if (activity.muted) bg else textPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                /* Speaker 60dp round button — ONE tap switches the loudspeaker
                                   on/off immediately. The list of outputs (earpiece, Bluetooth,
                                   wired, USB-C) is still there: it opens on a long press and from
                                   the "Output" tile inside the swipe-up drawer. */
                                Box(
                                    Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(if (activity.speaker || activity.headsetConnected()) accent else surfaceBtn)
                                        .border(1.dp, if (activity.speaker || activity.headsetConnected()) accent else outline, CircleShape)
                                        .combinedClickable(
                                            onLongClickLabel = lx("Audio output", "অডিও আউটপুট"),
                                            onLongClick = {
                                                /* Hold = pick another output (Bluetooth, wired, USB-C). */
                                                expanded = true
                                                subPanel = "audio"
                                            },
                                            onClick = {
                                                val next = !activity.speaker
                                                activity.setSpeakerOn(next)
                                                /* Read it back: headset-only mode can refuse the speaker. */
                                                toastMsg = if (activity.speaker) lx("Speaker on", "স্পিকার চালু")
                                                else lx("Speaker off", "স্পিকার বন্ধ")
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (activity.speaker) Icons.Filled.VolumeUp
                                        else if (activity.headsetConnected()) Icons.Filled.Headset
                                        else Icons.Filled.VolumeUp,
                                        contentDescription = if (activity.speaker) lx("Speaker on", "স্পিকার চালু")
                                        else if (activity.headsetConnected()) lx("Headset", "হেডসেট")
                                        else lx("Speaker off", "স্পিকার বন্ধ"),
                                        tint = if (activity.speaker || activity.headsetConnected()) Color.White else textPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                /* Add call (second line). It used to live only inside the swipe-up
                                   drawer, so during a call there was no visible way to dial another
                                   number - which is exactly why "no option to make a call" showed up.
                                   It is now one of the three buttons that are always on screen. */
                                if (!incoming) {
                                    /* v1.5.91: shown for cellular calls as well, so a second SIM call can
                                       be dialled without digging through the drawer. */
                                    val secondLineUp = sipCalls.size > 1 || (isCell && TelecomCallBridge.callCount > 1)
                                    Box(
                                        Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(if (secondLineUp) accent else surfaceBtn)
                                            .border(1.dp, if (secondLineUp) accent else outline, CircleShape)
                                            .clickable {
                                                expanded = true
                                                subPanel = if (isCell) "addCallSim" else "addCall"
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.PersonAdd,
                                            contentDescription = lx("Add call", "কল যোগ করুন"),
                                            tint = if (secondLineUp) Color.White else textPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        /* Floating Live Telemetry Popover */
        AnimatedVisibility(
            visible = telemetryOpen,
            enter = fadeIn(tween(110)) + expandVertically(tween(120)),
            exit = fadeOut(tween(90)) + shrinkVertically(tween(100)),
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 60.dp, start = 18.dp, end = 18.dp)
                .widthIn(max = 340.dp)
                .align(Alignment.TopCenter)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = surfaceSolid.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, outlineStrong),
                shadowElevation = 14.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(lx("Live Call Telemetry", "লাইভ কল টেলিমেট্রি"), color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(srtpLabel.uppercase(), color = green, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val latText = if (rttMs >= 0) "$rttMs ms" else "--"
                        val codecText = if (isCell) "EVS HD" else activity.callRouteLabel().substringBefore(" ")
                        val qualText = if (quality >= 0f) String.format(java.util.Locale.US, "MOS %.1f", quality) else qLabel.ifBlank { lx("Active", "সক্রিয়") }
                        SonicTelemetryCell(lx("Latency", "ল্যাটেন্সি"), latText, surfaceVar, textVar, textPrimary, Modifier.weight(1f))
                        SonicTelemetryCell(lx("Audio", "অডিও"), codecText, surfaceVar, textVar, textPrimary, Modifier.weight(1f))
                        SonicTelemetryCell(lx("Quality", "মান"), qualText, surfaceVar, textVar, textPrimary, Modifier.weight(1f))
                    }
                    if (!isCell) {
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val jitter = SipEngine.lastJitterMs()
                            val loss = SipEngine.lastLossPct()
                            val account = SipEngine.activeAccountName().ifBlank { "SIP" }
                            SonicTelemetryCell(lx("Jitter", "জিটার"), if (jitter >= 0) "$jitter ms" else "--", surfaceVar, textVar, textPrimary, Modifier.weight(1f))
                            SonicTelemetryCell(lx("Packet loss", "প্যাকেট লস"), if (loss >= 0f) String.format(java.util.Locale.US, "%.1f%%", loss) else "--", surfaceVar, textVar, if (loss > 3f) red else textPrimary, Modifier.weight(1f))
                            SonicTelemetryCell(lx("Account", "অ্যাকাউন্ট"), account, surfaceVar, textVar, textPrimary, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        /* Subtle Floating Toast */
        AnimatedVisibility(
            visible = toastMsg.isNotBlank(),
            enter = fadeIn(tween(110)),
            exit = fadeOut(tween(110)),
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 92.dp, start = 20.dp, end = 20.dp)
                .align(Alignment.TopCenter)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (dark) Color(0xFFF8FAFC) else Color(0xFF0F172A),
                shadowElevation = 10.dp
            ) {
                Text(
                    text = toastMsg,
                    color = if (dark) Color(0xFF0F172A) else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        if (showQuickReject) {
            QuickSmsReplyDialog(
                number = number,
                name = name,
                onSendAndDecline = { msg ->
                    showQuickReject = false
                    try {
                        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED && number.any { it.isDigit() }) {
                            val sms = if (Build.VERSION.SDK_INT >= 31) activity.getSystemService(SmsManager::class.java) else SmsManager.getDefault()
                            if (sms != null) {
                                val parts = sms.divideMessage(msg)
                                if (parts.size > 1) sms.sendMultipartTextMessage(number.trim(), null, parts, null, null) else sms.sendTextMessage(number.trim(), null, msg, null, null)
                            }
                            Toast.makeText(activity, lx("Message sent", "মেসেজ পাঠানো হয়েছে"), Toast.LENGTH_SHORT).show()
                        } else {
                            activity.openSmsWithText(number, msg)
                        }
                    } catch (_: Exception) {
                        activity.openSmsWithText(number, msg)
                    }
                    onDecline()
                },
                onDismiss = { showQuickReject = false }
            )
        }
        if (showInCallNote) {
            CallNoteDialog(
                number = number,
                name = name,
                onDismiss = {
                    showInCallNote = false
                    if (number.isNotBlank()) {
                        val latest = CallNotesStore.latestText(context, number)
                        if (latest.isNotBlank()) noteText = latest
                    }
                }
            )
        }
        if (!incoming && !isCell && activity.videoActive) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                var remoteTex by remember { mutableStateOf<TextureView?>(null) }
                var previewTex by remember { mutableStateOf<TextureView?>(null) }
                DisposableEffect(remoteTex, previewTex) {
                    if (remoteTex != null || previewTex != null) {
                        activity.attachVideoViews(remoteTex, previewTex)
                    }
                    onDispose { activity.attachVideoViews(null, null) }
                }
                AndroidView(
                    factory = { ctx -> TextureView(ctx).also { remoteTex = it } },
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF111827),
                    border = BorderStroke(2.dp, accent),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(width = 104.dp, height = 148.dp)
                ) {
                    AndroidView(
                        factory = { ctx -> TextureView(ctx).also { previewTex = it } },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
                ) {
                    Text(
                        "$name · $durationText",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 26.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledIconButton(
                        onClick = { activity.switchCamera() },
                        modifier = Modifier.size(54.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White)
                    ) { Icon(Icons.Filled.Cameraswitch, lx("Switch camera", "ক্যামেরা পরিবর্তন"), modifier = Modifier.size(24.dp)) }
                    FilledIconButton(
                        onClick = { activity.toggleVideoCall() },
                        modifier = Modifier.size(54.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White)
                    ) { Icon(Icons.Filled.VideocamOff, lx("Turn off video", "ভিডিও বন্ধ"), modifier = Modifier.size(24.dp)) }
                    FilledIconButton(
                        onClick = onEnd,
                        modifier = Modifier.size(62.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFDE373B), contentColor = Color.White)
                    ) { Icon(Icons.Filled.CallEnd, lx("End call", "কল কাটুন"), modifier = Modifier.size(26.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SonicControlBtn(
    icon: ImageVector,
    label: String,
    boxBg: Color,
    border: Color,
    iconTint: Color,
    labelColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(boxBg)
                .border(1.dp, border, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(21.dp))
        }
        Text(
            text = label,
            color = labelColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Compact network-quality meter shown during a SIP call. Bars + label come from liblinphone's
 * real-time quality rating (RTP/RTCP), the ms / % values from the measured audio statistics.
 */
@Composable
private fun CallQualityChip(
    quality: Float,
    rttMs: Int,
    jitterMs: Int,
    lossPct: Float,
    idleColor: Color,
    bg: Color
) {
    val bars = when {
        quality < 0f -> 0
        quality >= 4f -> 5
        quality >= 3f -> 4
        quality >= 2f -> 3
        quality >= 1f -> 2
        else -> 1
    }
    val good = Color(0xFF1E9E62)
    val fair = Color(0xFFD97706)
    val poor = Color(0xFFD64545)
    val tint = when {
        bars >= 4 -> good
        bars == 3 -> fair
        bars in 1..2 -> poor
        else -> idleColor
    }
    val label = when {
        quality < 0f -> lx("Measuring…", "মাপা হচ্ছে…")
        bars >= 4 -> lx("Excellent", "দুর্দান্ত")
        bars == 3 -> lx("Good", "ভালো")
        bars == 2 -> lx("Fair", "মাঝারি")
        else -> lx("Poor", "দুর্বল")
    }
    Surface(shape = RoundedCornerShape(999.dp), color = bg) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                Modifier.height(13.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (i in 1..5) {
                    Box(
                        Modifier
                            .width(2.6.dp)
                            .height((3 + i * 2).dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(if (i <= bars) tint else tint.copy(alpha = 0.22f))
                    )
                }
            }
            Text(label, color = tint, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            if (rttMs >= 0) Text("· $rttMs ms", color = idleColor, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
            if (lossPct > 0.05f) {
                Text("· ${String.format(java.util.Locale.US, "%.1f", lossPct)}%", color = if (lossPct > 3f) poor else idleColor, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
            } else if (jitterMs > 0) {
                Text("· ${jitterMs} ms jitter", color = idleColor, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun SonicTelemetryCell(
    label: String,
    value: String,
    bg: Color,
    lblColor: Color,
    valColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label.uppercase(), color = lblColor, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp)
        Text(value, color = valColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun CallInfoChip(icon: ImageVector, text: String, tint: Color) {
    Surface(shape = RoundedCornerShape(50), color = tint.copy(alpha = 0.14f)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(13.dp))
            Text(text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = tint)
        }
    }
}

@Composable
private fun CallControl(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    dark: Boolean,
    secondaryText: Color,
    enabled: Boolean = true,
    selectedColor: Color = Color(0xFF2864DC),
    circleSize: Dp = 54.dp,
    iconSize: Dp = 22.dp,
    circleBg: Color = if (dark) Color(0xFF1E2B3D) else Color(0xFFE9EDF3),
    iconTint: Color = if (dark) Color.White else Color(0xFF334155),
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer { alpha = if (enabled) 1f else 0.38f }
    ) {
        FilledIconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(circleSize),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = if (selected) selectedColor else circleBg,
                contentColor = if (selected) Color.White else iconTint,
                disabledContainerColor = circleBg,
                disabledContentColor = iconTint
            )
        ) {
            Icon(icon, label, modifier = Modifier.size(iconSize))
        }
        Text(
            label,
            color = secondaryText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/* ---------- Contact details ---------- */
@Composable
private fun ContactDetailScreen(
    activity: MainActivity,
    person: Person,
    recents: List<Person>,
    onBack: () -> Unit,
    onCall: () -> Unit,
    onMessage: () -> Unit,
    onSipMessage: () -> Unit = {},
    onCallStyle: () -> Unit = {},
    onEdit: () -> Unit,
    onSpeedDial: () -> Unit = {},
    onShare: () -> Unit = {},
    onQr: () -> Unit = {},
    onRemind: () -> Unit = {},
    onOpenNote: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    val norm = person.number.filter { it.isDigit() || it == '+' }
    var fav by remember(person.number) { mutableStateOf(prefs.getBoolean("fav:$norm", false)) }
    var tags by remember(person.number) { mutableStateOf(try { val a = JSONArray(prefs.getString("tags:$norm", "[]") ?: "[]"); (0 until a.length()).map { a.getString(it) }.toMutableList() } catch (_: Exception) { mutableListOf<String>() }) }
    var note by remember(person.number) { mutableStateOf(prefs.getString("note:$norm", "") ?: "") }
    var showAddTag by remember { mutableStateOf(false) }
    var newTag by remember { mutableStateOf("") }
    var showAllCalls by remember { mutableStateOf(false) }
    var contactEmail by remember { mutableStateOf("") }
    val photoUri = remember(person.number, person.photoUri) { person.photoUri.ifBlank { activity.photoForNumber(person.number) } }
    val blocked = activity.isBlockedNumber(person.number)
    val history = remember(recents, norm) { recents.filter { canonicalDigits(it.number).ifBlank { digitsOnly(it.number) } == canonicalDigits(norm).ifBlank { digitsOnly(norm) } } }
    val totalSec = remember(history) { history.sumOf { it.dur } }
    val primary = MaterialTheme.colorScheme.primary
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant
    val divider = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val heroTint = avatarTint(person.name.ifBlank { person.number }, primary)

    LaunchedEffect(person.number) {
        contactEmail = withContext(Dispatchers.IO) {
            try {
                var email = ""
                context.contentResolver.query(Uri.parse("content://com.android.contacts/phone_lookup/" + Uri.encode(norm)), arrayOf(ContactsContract.PhoneLookup._ID), null, null, null)?.use { c ->
                    if (c.moveToNext()) {
                        val id = c.getString(0)
                        context.contentResolver.query(ContactsContract.CommonDataKinds.Email.CONTENT_URI, arrayOf(ContactsContract.CommonDataKinds.Email.ADDRESS), ContactsContract.CommonDataKinds.Email.CONTACT_ID + "=?", arrayOf(id), null)?.use { e -> if (e.moveToNext()) email = e.getString(0).orEmpty() }
                    }
                }
                email
            } catch (_: Exception) { "" }
        }
    }

    fun openApp(url: String, missing: String) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { activity.errorMessage = missing }
    }
    fun openGmail() {
        val direct = Intent(Intent.ACTION_SENDTO, Uri.parse(if (contactEmail.isNotBlank()) "mailto:$contactEmail" else "mailto:"))
        direct.setPackage("com.google.android.gm")
        try { context.startActivity(direct) } catch (_: Exception) {
            try { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))) } catch (_: Exception) { activity.errorMessage = "No email app is installed on this device." }
        }
    }
    fun addContact() {
        openAddContact(context, norm, person.name)
    }
    val digits = norm.filter { it.isDigit() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(HeaderBarHeight).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onShare) { Icon(Icons.Filled.Share, "Share contact", tint = MaterialTheme.colorScheme.onSurface) }
            IconButton(onClick = { addContact() }) { Icon(Icons.Filled.PersonAdd, "Add to contacts", tint = MaterialTheme.colorScheme.onSurface) }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PersonAvatar(person, photoUri, heroTint, 96.dp) { }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(person.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                if (blocked) Surface(shape = RoundedCornerShape(50), color = Color(0xFFD64545).copy(alpha = 0.12f)) { Text("BLOCKED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB33A3A), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)) }
            }
            Text(person.number, fontSize = 13.5.sp, color = secondaryText, modifier = Modifier.padding(top = 3.dp))
            Spacer(Modifier.height(16.dp))
            /* 4-column quick action bar (Call, Message, Favorite, Share). */
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                @Composable
                fun quickAction(icon: ImageVector, label: String, tint: Color, active: Boolean = false, onClick: () -> Unit) {
                    Surface(
                        onClick = onClick,
                        shape = RoundedCornerShape(18.dp),
                        color = if (active) tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, label, tint = tint, modifier = Modifier.size(21.dp))
                            Spacer(Modifier.height(5.dp))
                            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        }
                    }
                }
                quickAction(Icons.Filled.Call, "Call", Color(0xFF1EAA62), onClick = onCall)
                quickAction(Icons.AutoMirrored.Filled.Message, "Message", primary, onClick = onMessage)
                quickAction(Icons.Filled.Star, if (fav) "Starred" else "Favorite", if (fav) Color(0xFFE0A106) else secondaryText, active = fav) {
                    fav = !fav; prefs.edit().putBoolean("fav:$norm", fav).apply(); activity.resumeTick++
                }
                quickAction(Icons.Filled.Share, "Share", primary, onClick = onShare)
            }
            Spacer(Modifier.height(16.dp))
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(person.number, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        Box(Modifier.size(46.dp).clip(CircleShape).background(primary.copy(alpha = 0.12f)).clickable(onClick = onCall), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Call, "Call", tint = primary, modifier = Modifier.size(19.dp)) }
                        Spacer(Modifier.width(10.dp))
                        Box(Modifier.size(46.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant).clickable(onClick = onMessage), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.Message, "Message", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp)) }
                    }
                    HorizontalDivider(Modifier.padding(start = 16.dp, end = 16.dp), color = divider)
                    AppLinkRow(Color(0xFF25D366), Icons.AutoMirrored.Filled.Message, "Message on WhatsApp") { openApp("https://wa.me/$digits", "WhatsApp is not installed on this device.") }
                    HorizontalDivider(Modifier.padding(start = 16.dp, end = 16.dp), color = divider)
                    AppLinkRow(Color(0xFF229ED9), Icons.Filled.Send, "Message on Telegram") { openApp("https://t.me/+$digits", "Telegram is not installed on this device.") }
                    HorizontalDivider(Modifier.padding(start = 16.dp, end = 16.dp), color = divider)
                    AppLinkRow(Color(0xFFEA4335), Icons.Filled.Mail, "Message on Gmail") { openGmail() }
                }
            }
            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Call logs", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Text("Total ${fmtDur(totalSec).ifBlank { "0s" }}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primary)
            }
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    val visibleHistory = if (showAllCalls) history else history.take(4)
                    if (visibleHistory.isEmpty()) Text("No calls with this number yet.", Modifier.padding(16.dp), fontSize = 12.sp, color = secondaryText)
                    visibleHistory.forEachIndexed { i, h ->
                        val missed = h.callType == CallLog.Calls.MISSED_TYPE
                        val outgoing = h.callType == CallLog.Calls.OUTGOING_TYPE
                        val typeWord = if (missed) "Missed" else if (outgoing) "Outgoing" else "Received"
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${relDay(h.ts)} ${h.time}".trim(), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                Text(h.source, fontSize = 12.sp, color = secondaryText)
                            }
                            Text("$typeWord ${fmtDur(h.dur)}".trim(), fontSize = 13.sp, color = if (missed) Color(0xFFD64545) else secondaryText)
                        }
                        if (i != visibleHistory.lastIndex) HorizontalDivider(Modifier.padding(start = 16.dp, end = 16.dp), color = divider)
                    }
                    if (history.size > 4) TextButton(onClick = { showAllCalls = !showAllCalls }, modifier = Modifier.fillMaxWidth()) { Text(if (showAllCalls) "Show less" else "Show all calls", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
            Spacer(Modifier.height(14.dp))
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    val noteCount = remember(person.number, activity.resumeTick) { CallNotesStore.forNumber(context, person.number).size }
                    val remCount = remember(person.number, activity.resumeTick) { ReminderStore.forNumber(context, person.number).size }
                    val customRing = remember(person.number, activity.resumeTick) { ContactStyleStore.contactRingtoneLabel(context, person.number) }
                    val customCol = remember(person.number, activity.resumeTick) { ContactStyleStore.contactCallColor(context, person.number) }
                    SettingRow(Icons.Filled.Star, primary, lx("Favorite", "প্রিয়"), if (fav) lx("Saved in your favorites", "প্রিয় তালিকায় সেভ করা") else lx("Add this contact to favorites", "প্রিয় তালিকায় যোগ করুন"), toggle = true, checked = fav, onClick = { fav = !fav; prefs.edit().putBoolean("fav:$norm", fav).apply(); activity.resumeTick++ })
                    SettingRow(Icons.Filled.Forum, primary, lx("SIP Message", "SIP মেসেজ"), lx("Send instant SIP message (RFC 3428)", "সরাসরি SIP চ্যাট মেসেজ পাঠান"), onClick = onSipMessage)
                    SettingRow(Icons.Filled.Palette, if (customCol != 0L) Color(customCol) else primary, lx("Custom ringtone & call color", "আলাদা রিংটোন ও কল স্ক্রিন রঙ"), customRing.ifBlank { lx("Default ringtone · customize color", "ডিফল্ট রিংটোন · কল স্ক্রিন রঙ বদলান") }, onClick = onCallStyle)
                    SettingRow(Icons.Filled.QrCode2, primary, lx("Contact QR code", "কন্টাক্ট QR কোড"), lx("Show & share scannable vCard QR", "স্ক্যানযোগ্য QR কোড দেখান ও শেয়ার করুন"), onClick = onQr)
                    SettingRow(Icons.Filled.NotificationsActive, primary, lx("Callback reminder", "কল ব্যাক রিমাইন্ডার"), if (remCount > 0) "$remCount ${lx("active reminder(s)", "সক্রিয় রিমাইন্ডার")}" else lx("Schedule a reminder to call back", "পরে কল করার রিমাইন্ডার সেট করুন"), onClick = onRemind)
                    SettingRow(Icons.Filled.EditNote, primary, lx("Call notes", "কল নোট"), if (noteCount > 0) "$noteCount ${lx("note(s) saved", "টি নোট সেভ করা")}" else lx("Add timestamped call notes", "কল সংক্রান্ত নোট লিখে রাখুন"), onClick = onOpenNote)
                    SettingRow(Icons.Filled.Dialpad, primary, lx("Speed dial", "স্পিড ডায়াল"), lx("Assign to key 1-9 on the keypad", "ডায়ালপ্যাডের ১-৯ এ সেট করুন"), onClick = onSpeedDial)
                    SettingRow(Icons.Filled.Edit, primary, lx("Edit contact", "এডিট কন্টাক্ট"), lx("Open the device contact editor", "ফোনের কন্টাক্ট এডিটর খুলুন"), onClick = onEdit)
                    SettingRow(if (blocked) Icons.Filled.Check else Icons.Filled.Block, Color(0xFFD64545), if (blocked) lx("Unblock number", "আনব্লক করুন") else lx("Block number", "ব্লক করুন"), if (blocked) lx("Calls from this number are rejected", "এই নম্বরের কল ব্লক করা আছে") else lx("Reject calls from this number", "এই নম্বরের কল প্রত্যাখ্যান করুন"), onClick = { activity.setBlocked(person.number, !blocked) })
                }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("TAGS", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = secondaryText)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    tags.forEachIndexed { i, t ->
                        AssistChip(onClick = { tags = tags.toMutableList().also { it.removeAt(i) }; prefs.edit().putString("tags:$norm", JSONArray(tags.toList()).toString()).apply() }, label = { Text(t, fontSize = 12.sp) }, leadingIcon = { Icon(Icons.Filled.Close, null, modifier = Modifier.size(13.dp)) })
                    }
                    AssistChip(onClick = { showAddTag = !showAddTag }, label = { Text("+ Add tag", fontSize = 12.sp) })
                }
                if (showAddTag) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                        OutlinedTextField(newTag, { newTag = it }, Modifier.weight(1f), singleLine = true, placeholder = { Text("e.g. Office, VIP", fontSize = 12.sp) }, shape = RoundedCornerShape(14.dp))
                        TextButton(onClick = { if (newTag.isNotBlank()) { tags = tags.toMutableList().also { it.add(newTag.trim()) }; prefs.edit().putString("tags:$norm", JSONArray(tags.toList()).toString()).apply(); newTag = ""; showAddTag = false } }) { Text("Add") }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("NOTES", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = secondaryText)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(note, { note = it; prefs.edit().putString("note:$norm", it).apply() }, Modifier.fillMaxWidth(), placeholder = { Text("Add a note about this contact...", fontSize = 13.sp) }, minLines = 3, shape = RoundedCornerShape(18.dp))
            }
        }
    }
}

@Composable
private fun AppLinkRow(tint: Color, icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint), contentAlignment = Alignment.Center) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(17.dp)) }
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
    }
}



/* ---------- SIP accounts ---------- */
/* ---------- SIP network & NAT (fixes calls on Wi-Fi and from abroad) ---------- */
private fun localIpSummary(): String {
    val sb = StringBuilder()
    try {
        java.net.NetworkInterface.getNetworkInterfaces()?.toList()
            ?.filter { it.isUp && !it.isLoopback }
            ?.forEach { nif ->
                val addrs = try { nif.inetAddresses.toList() } catch (_: Exception) { emptyList() }
                    .filter { !it.isLoopbackAddress && it is java.net.Inet4Address }
                if (addrs.isNotEmpty()) {
                    sb.append(nif.name).append(": ")
                        .append(addrs.joinToString(", ") { it.hostAddress ?: "" })
                        .append('\n')
                }
            }
    } catch (_: Exception) { }
    return sb.toString().trim().ifBlank { "No IPv4 interface found" }
}

@Composable
private fun SipNetworkScreen(activity: MainActivity, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var stun by remember { mutableStateOf(prefs.getString("setting:stunServer", "") ?: "") }
    var ice by remember { mutableStateOf(prefs.getBoolean("setting:ice", false)) }
    var tcp by remember { mutableStateOf(prefs.getBoolean("setting:sipForceTcp", false)) }
    var reload by remember { mutableStateOf(0) }
    var localIps by remember { mutableStateOf("Checking…") }
    var dns by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val accounts = remember(activity.accountsTick, reload) { activity.accountsList().filter { it.enabled } }
    val surface = MaterialTheme.colorScheme.surface
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outlineVariant

    LaunchedEffect(reload, accounts) {
        localIps = withContext(Dispatchers.IO) { localIpSummary() }
        dns = withContext(Dispatchers.IO) {
            accounts.associate { acc ->
                val host = acc.domain.trim().substringBefore(":").substringBefore(";").substringAfter("//")
                val ip = try {
                    java.net.InetAddress.getAllByName(host).take(3)
                        .joinToString("\n") { it.hostAddress ?: "" }
                } catch (e: Exception) {
                    "DNS failed: ${e.message ?: "unknown error"}"
                }
                "${acc.user.trim()}@${acc.domain.trim()}" to ip
            }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(lx("SIP network & NAT", "SIP নেটওয়ার্ক ও NAT"), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(lx("NAT traversal", "NAT ট্রাভার্সাল"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Text(
                        lx(
                            "CallerX applies the useful parts automatically: a STUN server is already filled in, every Wi-Fi/mobile-data change re-registers the accounts, and each account retries on the other transport when a network blocks UDP or TCP. You only need this screen if your provider gave you its own STUN server or asks for ICE.",
                            "CallerX দরকারি জিনিসগুলো নিজেই করে: STUN সার্ভার আগে থেকেই দেওয়া, Wi-Fi/মোবাইল ডেটা বদলালেই অ্যাকাউন্ট আবার রেজিস্টার হয়, আর নেটওয়ার্ক UDP বা TCP আটকালে অ্যাকাউন্ট নিজেই অন্যটা চেষ্টা করে। প্রোভাইডার নিজের STUN দিলে বা ICE চাইলে তবেই এই স্ক্রিন দরকার।"
                        ),
                        fontSize = 12.sp, color = textVar, lineHeight = 17.sp
                    )
                    OutlinedTextField(
                        value = stun,
                        onValueChange = { stun = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("STUN server", fontSize = 12.sp) },
                        placeholder = { Text("stun.l.google.com:19302", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(lx("ICE (NAT traversal)", "ICE (NAT ট্রাভার্সাল)"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            Text(lx("Recommended · finds a path through routers and CGNAT", "প্রস্তাবিত · রাউটার ও CGNAT পেরিয়ে অডিও পথ খোঁজে"), fontSize = 11.sp, color = textVar)
                        }
                        Switch(checked = ice, onCheckedChange = { ice = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(lx("Start with TCP", "TCP দিয়ে শুরু"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            Text(lx("Optional · CallerX also rescues a call that gets no reply by retrying over TCP/TLS automatically", "ঐচ্ছিক · সাড়া না পেলে CallerX নিজেই TCP/TLS দিয়ে কল আবার চেষ্টা করে"), fontSize = 11.sp, color = textVar)
                        }
                        Switch(checked = tcp, onCheckedChange = { tcp = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                prefs.edit()
                                    .putString("setting:stunServer", stun.trim())
                                    .putBoolean("setting:ice", ice)
                                    .putBoolean("setting:sipForceTcp", tcp)
                                    .apply()
                                activity.applyNetworkSettings()
                                reload++
                                Toast.makeText(ctx, lx("Saved · re-registering all SIP accounts", "সেভ হয়েছে · সব SIP অ্যাকাউন্ট রি-রেজিস্টার হচ্ছে"), Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(50)
                        ) { Text(lx("Save & re-register", "সেভ ও রি-রেজিস্টার"), fontSize = 13.sp) }
                        OutlinedButton(
                            onClick = { activity.refreshSipRegistrations(); reload++ },
                            shape = RoundedCornerShape(50)
                        ) { Text(lx("Re-register now", "এখনই রি-রেজিস্টার"), fontSize = 13.sp) }
                    }
                    /* v1.5.101 — the escape hatch when the SIP engine itself is wedged: it is
                       rebuilt from scratch and every account registers again. */
                    OutlinedButton(
                        onClick = {
                            SipEngine.hardResetCore()
                            Toast.makeText(ctx, lx("Rebuilding the SIP engine…", "SIP ইঞ্জিন আবার তৈরি হচ্ছে…"), Toast.LENGTH_SHORT).show()
                            reload++
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(lx("Rebuild the SIP engine (use this if no call can be placed)", "SIP ইঞ্জিন আবার তৈরি করুন (কোনো কল না গেলে)"), fontSize = 12.sp) }
                    TextButton(
                        onClick = {
                            stun = ""
                            ice = false
                            tcp = false
                            val ed = prefs.edit().remove("setting:stunServer").putBoolean("setting:ice", false).putBoolean("setting:sipForceTcp", false)
                            prefs.all.keys.filter { it.startsWith("setting:transportByOp:") }.forEach { ed.remove(it) }
                            ed.apply()
                            activity.applyNetworkSettings()
                            reload++
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(lx("Reset to defaults", "ডিফল্টে ফিরুন"), fontSize = 12.sp) }
                }
            }

            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(lx("This phone's network", "এই ফোনের নেটওয়ার্ক"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Text("${activity.networkTypeLabel()} · ${localIps}", fontSize = 11.5.sp, color = textVar, fontFamily = FontFamily.Monospace)
                    val mem = SipEngine.transportMemoryLabel()
                    if (mem.isNotBlank()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(lx("Calls on this network use: $mem", "এই নেটওয়ার্কে কল যায়: $mem"), fontSize = 11.5.sp, color = textVar, modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = {
                                    SipEngine.forgetTransportMemory()
                                    activity.applyNetworkSettings()
                                    reload++
                                    Toast.makeText(ctx, lx("Transport memory cleared", "ট্রান্সপোর্ট মেমোরি মুছে ফেলা হয়েছে"), Toast.LENGTH_SHORT).show()
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) { Text(lx("Forget", "মুছুন"), fontSize = 12.sp) }
                        }
                    }
                }
            }

            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(lx("Accounts & DNS", "অ্যাকাউন্ট ও DNS"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    if (accounts.isEmpty()) {
                        Text(lx("No enabled SIP account.", "কোনো চালু SIP অ্যাকাউন্ট নেই।"), fontSize = 12.sp, color = textVar)
                    }
                    accounts.forEach { acc ->
                        val key = "${acc.user.trim()}@${acc.domain.trim()}"
                        val st = SipEngine.accountStatus(acc.user, acc.domain)
                        val stLabel = when (st) {
                            "ok" -> lx("Online", "অনলাইন")
                            "progress" -> lx("Registering…", "রেজিস্টার হচ্ছে…")
                            "failed" -> lx("Failed", "ব্যর্থ")
                            else -> lx("Offline", "অফলাইন")
                        }
                        val stColor = when (st) {
                            "ok" -> Color(0xFF1E7E52)
                            "progress" -> Color(0xFFD97706)
                            "failed" -> Color(0xFFD64545)
                            else -> textVar
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(key, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(stLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = stColor)
                            }
                            Text(
                                "${if (tcp) "TCP" else acc.transport.uppercase()} · ${acc.domain}:${acc.port.ifBlank { if (acc.transport.equals("tls", true)) "5061" else "5060" }}",
                                fontSize = 11.sp, color = textVar
                            )
                            Text(dns[key] ?: lx("Resolving…", "রিজলভ হচ্ছে…"), fontSize = 11.sp, color = textVar, fontFamily = FontFamily.Monospace)
                        }
                        if (acc != accounts.last()) HorizontalDivider(color = outline.copy(alpha = 0.5f))
                    }
                }
            }

            Text(
                lx(
                    "Still failing? Ask your SIP provider which transport and port they support (UDP 5060, TCP 5060 or TLS 5061), then set the same in the account. Outside Bangladesh, keep ICE on and leave the STUN server at the default unless your provider gives you one.",
                    "তবুও না হলে আপনার SIP প্রোভাইডারকে জিজ্ঞেস করুন কোন ট্রান্সপোর্ট ও পোর্ট সাপোর্ট করে (UDP 5060, TCP 5060 বা TLS 5061), তারপর অ্যাকাউন্টে সেটি দিন। বিদেশে থাকলে ICE চালু রাখুন এবং প্রোভাইডার আলাদা STUN না দিলে ডিফল্টটাই রাখুন।"
                ),
                fontSize = 11.5.sp, color = textVar, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun SipAccountsScreen(
    activity: MainActivity,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onToggle: (Int, Boolean) -> Unit,
    onMakeDefault: (Int) -> Unit,
    onScanQr: () -> Unit = {},
    onShowQr: (SipAccount) -> Unit = {},
    onRefreshBalance: (SipAccount) -> Unit = {},
    onOpenPortal: (SipAccount) -> Unit = {},
    onNetwork: () -> Unit = {},
    onWizard: (() -> Unit)? = null
) {
    val accounts = activity.accountsList()
    val ctx = LocalContext.current
    val balVer = SipPortalStore.version
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(lx("SIP Account", "SIP অ্যাকাউন্ট"), onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(lx("My SIP Accounts", "আমার SIP অ্যাকাউন্ট"), fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                        TextButton(onClick = onNetwork) { Icon(Icons.Filled.SettingsEthernet, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text(lx("Network", "নেটওয়ার্ক"), fontWeight = FontWeight.SemiBold) }
                        TextButton(onClick = onScanQr) { Icon(Icons.Filled.QrCodeScanner, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text(lx("Scan QR", "QR স্ক্যান"), fontWeight = FontWeight.SemiBold) }
                        TextButton(onClick = onAdd) { Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp)); Text(lx("Add", "যোগ"), fontWeight = FontWeight.SemiBold) }
                    }
                    Spacer(Modifier.height(6.dp))
                    /* The switch on each account is the single place that decides which lines ring
                       and which ones appear in “Choose calling line”. */
                    Text(
                        lx(
                            "Turn an account OFF and it stops ringing and disappears from “Choose calling line”. Every account you leave ON receives calls and can place them.",
                            "যে অ্যাকাউন্ট OFF করবেন সেটিতে আর কল আসবে না এবং “কল লাইন বাছুন” তালিকায়ও থাকবে না। যতগুলো ON থাকবে, সবগুলোতেই কল আসবে এবং সেগুলো দিয়েই কল করা যাবে।"
                        ),
                        fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                    )
                    if (onWizard != null) {
                        /* v1.5.103 — the provider-list setup wizard, reachable any time. */
                        Button(
                            onClick = onWizard,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.AutoFixHigh, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(lx("Set up from a provider list", "প্রোভাইডার তালিকা দিয়ে সেটআপ"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (accounts.isEmpty()) Text(lx("No SIP account yet. Tap + Add to connect your VoIP provider.", "এখনো কোনো SIP অ্যাকাউন্ট নেই। যোগ করতে + চাপুন।"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 10.dp))
                    accounts.forEachIndexed { i, a ->
                        val accKey = "${a.user}@${a.domain}"
                        val st = if (!a.enabled) "disabled" else SipEngine.accountStatus(a.user, a.domain)
                        val online = st == "ok"
                        val balKey = SipPortalStore.accountKey(a.user, a.domain)
                        val portalCfg = remember(balKey, balVer) { SipPortalStore.getConfig(ctx, balKey) }
                        val balInfo = remember(balKey, balVer) { SipPortalStore.getBalance(ctx, balKey) }
                        val balLoading = activity.balanceFetchRequest?.accountKey == balKey
                        val hasPortal = portalCfg.portalUrl.isNotBlank() || portalCfg.balanceApiUrl.isNotBlank()
                        val accRing = remember(accKey, activity.resumeTick) { ContactStyleStore.accountRingtoneLabel(ctx, accKey) }
                        val statusColor = when (st) {
                            "ok" -> Color(0xFF1E7E52)
                            "progress" -> Color(0xFFD97706)
                            "failed" -> Color(0xFFD64545)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val statusIcon = when (st) {
                            "ok" -> Icons.Filled.CheckCircle
                            "progress" -> Icons.Filled.Sync
                            "failed" -> Icons.Filled.ErrorOutline
                            else -> Icons.Filled.CloudOff
                        }
                        val statusLabel = when (st) {
                            "ok" -> lx("SIP Online", "SIP অনলাইন")
                            "progress" -> lx("Registering…", "রেজিস্টার হচ্ছে…")
                            "failed" -> lx("Registration failed", "রেজিস্ট্রেশন ব্যর্থ")
                            "disabled" -> lx("Disabled", "নিষ্ক্রিয়")
                            else -> lx("SIP Offline", "SIP অফলাইন")
                        }
                        Surface(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = if (a.isDefault) 0.10f else 0.04f),
                            border = if (a.isDefault) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)) else null
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(statusIcon, null, tint = statusColor, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(a.name.ifBlank { a.user }, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(accKey, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Switch(checked = a.enabled, onCheckedChange = { en -> onToggle(i, en) }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary), modifier = Modifier.height(28.dp))
                                }
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(statusLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = statusColor)
                                        if (accRing.isNotBlank()) Text("♪ $accRing", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { activity.pickRingtoneForAccount(accKey) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.MusicNote, lx("Account ringtone", "অ্যাকাউন্ট রিংটোন"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp)) }
                                        IconButton(onClick = { onShowQr(a) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.QrCode2, lx("Show QR", "QR দেখান"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp)) }
                                        IconButton(onClick = { onEdit(i) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.Edit, lx("Edit", "এডিট"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp)) }
                                        IconButton(onClick = { onDelete(i) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.Delete, lx("Delete", "মুছুন"), tint = Color(0xFFD64545), modifier = Modifier.size(17.dp)) }
                                    }
                                }
                                if (a.isDefault) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF1E7E52).copy(alpha = 0.14f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Filled.CallMade, null, tint = Color(0xFF1E7E52), modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(lx("Default for outgoing calls", "আউটগোয়িং কলের জন্য ডিফল্ট"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E7E52))
                                        }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onMakeDefault(i) },
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.fillMaxWidth().height(34.dp)
                                    ) {
                                        Icon(Icons.Filled.CallMade, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(lx("Use for outgoing calls", "আউটগোয়িং কলের জন্য ব্যবহার করুন"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                if (hasPortal || balInfo.balanceText.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                            if (balLoading) {
                                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(15.dp))
                                            } else {
                                                Icon(Icons.Filled.AccountBalanceWallet, null, tint = Color(0xFF1EAA62), modifier = Modifier.size(16.dp))
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    when {
                                                        balInfo.balanceText.isNotBlank() -> "${lx("Balance", "ব্যালেন্স")}: ${balInfo.balanceText}"
                                                        balLoading -> lx("Checking portal balance…", "পোর্টাল থেকে ব্যালেন্স দেখা হচ্ছে…")
                                                        else -> lx("Portal connected · tap refresh", "পোর্টাল সংযুক্ত · রিফ্রেশ চাপুন")
                                                    },
                                                    fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface
                                                )
                                                val meta = when {
                                                    balInfo.status == "error" && balInfo.errorNote.isNotBlank() -> balInfo.errorNote
                                                    balInfo.updatedAt > 0L -> "${lx("Updated", "আপডেট")}: ${formatBalanceAge(balInfo.updatedAt)} · ${portalCfg.portalUrl.removePrefix("https://").removePrefix("http://").trimEnd('/')}"
                                                    else -> portalCfg.portalUrl.ifBlank { portalCfg.balanceApiUrl }
                                                }
                                                Text(meta, fontSize = 10.5.sp, color = if (balInfo.status == "error") Color(0xFFD64545) else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            IconButton(onClick = { onRefreshBalance(a) }, modifier = Modifier.size(30.dp)) {
                                                Icon(Icons.Filled.Refresh, lx("Refresh balance", "ব্যালেন্স রিফ্রেশ"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            }
                                            if (portalCfg.portalUrl.isNotBlank()) {
                                                IconButton(onClick = { onOpenPortal(a) }, modifier = Modifier.size(30.dp)) {
                                                    Icon(Icons.Filled.Language, lx("Open portal", "পোর্টাল খুলুন"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("${lx("Registration status", "রেজিস্ট্রেশন অবস্থা")}: ${activity.registrationMessage}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SipFormScreen(activity: MainActivity, editIndex: Int, onBack: () -> Unit, onSave: (SipAccount, Int, SipPortalConfig) -> Unit) {
    val context = LocalContext.current
    val existing = if (editIndex >= 0) activity.accountsList().getOrNull(editIndex) else null
    val existingPortal = remember(existing) {
        if (existing != null) SipPortalStore.getConfig(context, SipPortalStore.accountKey(existing.user, existing.domain))
        else SipPortalConfig()
    }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var user by remember { mutableStateOf(existing?.user ?: "") }
    var pass by remember { mutableStateOf(existing?.pass ?: "") }
    var domain by remember { mutableStateOf(existing?.domain ?: "") }
    var port by remember { mutableStateOf(existing?.port ?: "5060") }
    /* v1.5.102 — new accounts default to "Auto": the engine finds UDP/TCP/TLS itself. */
    var transport by remember { mutableStateOf(existing?.transport ?: "AUTO") }
    var proxy by remember { mutableStateOf(existing?.proxy ?: "") }
    var displayName by remember { mutableStateOf(existing?.displayName ?: "") }
    var autoBoot by remember { mutableStateOf(existing?.autoBoot ?: true) }
    var isDefault by remember { mutableStateOf(existing?.isDefault ?: activity.accountsList().isEmpty()) }
    var showPass by remember { mutableStateOf(false) }
    var showProxy by remember { mutableStateOf(false) }
    /* v1.5.99 — there is no "provider dial plan" setting any more: every outgoing number is
       dialled exactly as typed (what Linphone/Zoiper do). Old saved plans are ignored and
       cleared when the account is saved. */

    var portalUrl by remember { mutableStateOf(existingPortal.portalUrl) }
    var portalUser by remember { mutableStateOf(existingPortal.portalUser) }
    var portalPass by remember { mutableStateOf(existingPortal.portalPass) }
    var balanceApiUrl by remember { mutableStateOf(existingPortal.balanceApiUrl) }
    var currencyHint by remember { mutableStateOf(existingPortal.currencyHint) }
    var showPortalAdvanced by remember { mutableStateOf(existingPortal.portalUser.isNotBlank() || existingPortal.balanceApiUrl.isNotBlank()) }
    var showPortalPass by remember { mutableStateOf(false) }

    val ready = user.isNotBlank() && pass.isNotBlank() && domain.isNotBlank()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(if (editIndex >= 0) lx("Edit SIP Account", "SIP অ্যাকাউন্ট এডিট") else lx("Add SIP Account", "SIP অ্যাকাউন্ট যোগ করুন"), onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Cloud, null, tint = Color.White, modifier = Modifier.size(19.dp)) }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (editIndex >= 0) lx("Edit SIP Account", "SIP অ্যাকাউন্ট এডিট") else lx("New SIP Account", "নতুন SIP অ্যাকাউন্ট"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(lx("Extension, Domain & Protocol", "ইউজার, ডোমেইন ও প্রোটোকল"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Auto-Boot", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Switch(checked = autoBoot, onCheckedChange = { autoBoot = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary), modifier = Modifier.height(24.dp))
                        }
                    }
                    OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text(lx("Account Name *", "অ্যাকাউন্টের নাম *"), fontSize = 12.sp) }, placeholder = { Text("e.g. AmarIP, Office", fontSize = 13.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(user, { user = it }, Modifier.weight(1f), label = { Text(lx("Username *", "ইউজারনেম *"), fontSize = 12.sp) }, placeholder = { Text("1001", fontSize = 13.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                        OutlinedTextField(pass, { pass = it }, Modifier.weight(1f), label = { Text(lx("Password *", "পাসওয়ার্ড *"), fontSize = 12.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp),
                            visualTransformation = if (showPass) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            trailingIcon = { IconButton(onClick = { showPass = !showPass }) { Icon(if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Show password", modifier = Modifier.size(18.dp)) } })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(domain, {
                            domain = it
                            if (portalUrl.isBlank() && it.contains("amarip", ignoreCase = true)) {
                                portalUrl = SipPortalStore.AMARIP_URL
                                if (currencyHint.isBlank()) currencyHint = "৳"
                            }
                        }, Modifier.weight(1.6f), label = { Text(lx("SIP Domain / IP *", "SIP ডোমেইন / IP *"), fontSize = 12.sp) }, placeholder = { Text("sip.server.com", fontSize = 13.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                        OutlinedTextField(port, { port = it }, Modifier.weight(0.8f), label = { Text("Port", fontSize = 12.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        listOf("AUTO", "UDP", "TCP", "TLS").forEach { t ->
                            FilterChip(
                                selected = transport.equals(t, ignoreCase = true),
                                onClick = {
                                    transport = t
                                    /* TLS lives on 5061: a form that keeps 5060 never registered over TLS */
                                    if (t == "TLS" && (port.isBlank() || port == "5060")) port = "5061"
                                    else if (t != "TLS" && port == "5061") port = "5060"
                                },
                                label = { Text(if (t == "AUTO") lx("Auto", "অটো") else t, fontSize = 12.sp) },
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { showProxy = !showProxy }) { Text("Proxy / Name", fontSize = 12.sp); Icon(if (showProxy) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, modifier = Modifier.size(15.dp)) }
                    }
                    if (showProxy) {
                        OutlinedTextField(proxy, { proxy = it }, Modifier.fillMaxWidth(), label = { Text("Proxy / Outbound (optional)", fontSize = 12.sp) }, placeholder = { Text("sip.proxy.com:5060;transport=udp", fontSize = 12.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                        OutlinedTextField(displayName, { displayName = it }, Modifier.fillMaxWidth(), label = { Text("Display name (optional)", fontSize = 12.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    }

                    /* v1.5.99 — no number format to choose. The dialler sends exactly what the
                       user typed, like every other SIP client. */
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Call, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Column(Modifier.weight(1f)) {
                            Text(lx("Outgoing numbers", "আউটগোয়িং নম্বর"), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                lx("Dialled exactly as you type it — no automatic +880/00 prefix, just like Linphone or any other SIP app. If your provider rejects a number, CallerX retries the usual variants by itself.",
                                   "যেভাবে লিখবেন ঠিক সেভাবেই যাবে — নিজে থেকে +৮৮০/০০ বসাবে না, Linphone বা অন্য SIP অ্যাপের মতো। প্রোভাইডার নম্বরটা না নিলে CallerX নিজেই সাধারণ বিকল্পগুলো চেষ্টা করে।"),
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AccountBalanceWallet, null, tint = Color(0xFF1EAA62), modifier = Modifier.size(18.dp))
                        Column(Modifier.weight(1f)) {
                            Text(lx("Live Balance Website (AmarIP or Any Company)", "লাইভ ব্যালেন্স ওয়েবসাইট (AmarIP বা যেকোনো কোম্পানি)"), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(lx("Shows your balance directly in CallerX without opening a browser", "ওয়েবসাইটে না ঢুকেই অ্যাপের ভেতরে সরাসরি ব্যালেন্স দেখাবে"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = portalUrl.contains("amarip.net", ignoreCase = true),
                            onClick = {
                                portalUrl = SipPortalStore.AMARIP_URL
                                if (currencyHint.isBlank()) currencyHint = "৳"
                            },
                            leadingIcon = { Icon(Icons.Filled.Language, null, modifier = Modifier.size(14.dp)) },
                            label = { Text("AmarIP (amarip.net)", fontSize = 11.5.sp) }
                        )
                        if (portalUrl.isNotBlank()) {
                            AssistChip(
                                onClick = { portalUrl = ""; balanceApiUrl = "" },
                                label = { Text(lx("Clear", "মুছুন"), fontSize = 11.5.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = portalUrl,
                        onValueChange = { portalUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(lx("Balance Portal Website URL (optional)", "ব্যালেন্স পোর্টাল ওয়েবসাইট URL (ঐচ্ছিক)"), fontSize = 12.sp) },
                        placeholder = { Text("https://amarip.net/ or https://panel.provider.com", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    TextButton(onClick = { showPortalAdvanced = !showPortalAdvanced }, contentPadding = PaddingValues(0.dp)) {
                        Text(lx("Different portal login / Direct API URL (optional)", "ভিন্ন পোর্টাল লগইন / ডিরেক্ট API (ঐচ্ছিক)"), fontSize = 12.sp)
                        Icon(if (showPortalAdvanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, modifier = Modifier.size(15.dp))
                    }
                    if (showPortalAdvanced) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(portalUser, { portalUser = it }, Modifier.weight(1f), label = { Text(lx("Portal Username", "পোর্টাল ইউজার"), fontSize = 11.5.sp) }, placeholder = { Text(lx("Same as SIP", "SIP ইউজারই চলবে"), fontSize = 11.5.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                            OutlinedTextField(portalPass, { portalPass = it }, Modifier.weight(1f), label = { Text(lx("Portal Password", "পোর্টাল পাসওয়ার্ড"), fontSize = 11.5.sp) }, placeholder = { Text(lx("Same as SIP", "SIP পাসই চলবে"), fontSize = 11.5.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp),
                                visualTransformation = if (showPortalPass) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                trailingIcon = { IconButton(onClick = { showPortalPass = !showPortalPass }) { Icon(if (showPortalPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null, modifier = Modifier.size(17.dp)) } })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(balanceApiUrl, { balanceApiUrl = it }, Modifier.weight(1.7f), label = { Text(lx("Direct Balance API URL (optional)", "ডিরেক্ট ব্যালেন্স API URL"), fontSize = 11.5.sp) }, placeholder = { Text("https://.../balance?user={user}", fontSize = 11.5.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                            OutlinedTextField(currencyHint, { currencyHint = it.take(6) }, Modifier.weight(0.7f), label = { Text(lx("Currency", "মুদ্রা"), fontSize = 11.5.sp) }, placeholder = { Text("৳ / $", fontSize = 11.5.sp) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isDefault, onCheckedChange = { isDefault = it }, colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary))
                        Text(lx("Use for outgoing calls (default)", "আউটগোয়িং কলের ডিফল্ট অ্যাকাউন্ট"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = {
                        val cleanDom = domain.trim().removePrefix("sip:").substringBefore(';')
                        val acc = SipAccount(name.trim(), user.trim(), pass, cleanDom, port.trim().ifBlank { "5060" }, transport, proxy.trim(), displayName.trim(), autoBoot, true, isDefault)
                        val pCfg = SipPortalConfig(
                            portalUrl = normalizePortalUrl(portalUrl),
                            portalUser = portalUser.trim(),
                            portalPass = portalPass,
                            balanceApiUrl = balanceApiUrl.trim(),
                            currencyHint = currencyHint.trim()
                        )
                        /* Remember the dial plan for this account (keyed by user@domain). */
                        activity.forgetDialPlan(user, cleanDom)
                        onSave(acc, editIndex, pCfg)
                    }, enabled = ready, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(8.dp)); Text(lx("Save & Connect SIP", "সেভ ও কানেক্ট করুন"), fontWeight = FontWeight.SemiBold)
                    }
                    if (!ready) Text(lx("Fill username, password and SIP domain to enable saving.", "সেভ করতে ইউজারনেম, পাসওয়ার্ড ও SIP ডোমেইন দিন।"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/* ---------- Settings ---------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    activity: MainActivity,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    onSip: () -> Unit,
    onTheme: () -> Unit,
    onProfile: () -> Unit,
    onBlocked: () -> Unit,
    onRoute: () -> Unit,
    onDialer: () -> Unit,
    onPower: () -> Unit,
    onSpeedDial: () -> Unit = {},
    onRecordings: (() -> Unit)? = null,
    onForwarding: (() -> Unit)? = null,
    onQuality: (() -> Unit)? = null,
    onAnalytics: () -> Unit = {},
    onRoutingRules: () -> Unit = {},
    onSmart: () -> Unit = {},
    onBlf: () -> Unit = {},
    onSipLogs: () -> Unit = {},
    amoled: Boolean = false,
    onAmoled: (Boolean) -> Unit = {},
    fontScale: Float = 1f,
    onFontScale: (Float) -> Unit = {},
    onBack: (() -> Unit)?
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var sim1 by remember { mutableStateOf(prefs.getBoolean("setting:SIM 1", true)) }
    var sim2 by remember { mutableStateOf(prefs.getBoolean("setting:SIM 2", true)) }
    var ask by remember { mutableStateOf(prefs.getBoolean("setting:Ask before each call", false)) }
    var autoRec by remember { mutableStateOf(prefs.getBoolean("setting:autoRecord", false)) }
    var autoRecMode by remember { mutableIntStateOf(prefs.getInt("setting:autoRecordMode", if (prefs.getBoolean("setting:autoRecord", false)) 1 else 0)) }
    var showAutoRecRule by remember { mutableStateOf(false) }
    var showCodecDialog by remember { mutableStateOf(false) }
    var showVoiceProfile by remember { mutableStateOf(false) }
    var cloudAutoSync by remember { mutableStateOf(CloudSyncHelper.autoSyncEnabled(context)) }
    var flipToSilence by remember { mutableStateOf(prefs.getBoolean("setting:flipToSilence", true)) }
    var quietFavs by remember { mutableStateOf(prefs.getBoolean("setting:quietFavs", true)) }
    var bioLock by remember { mutableStateOf(prefs.getBoolean("setting:biometricLock", false)) }
    var tls by remember { mutableStateOf(prefs.getBoolean("setting:tls", false)) }
    var srtp by remember { mutableStateOf(prefs.getBoolean("setting:srtp", false)) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinDraft by remember { mutableStateOf(prefs.getString("applock:pin", "") ?: "") }
    var showVibration by remember { mutableStateOf(false) }
    val vibrationStyle = prefs.getInt("setting:vibration", 1)
    var autoCodec by remember { mutableStateOf(prefs.getBoolean("setting:autoCodec", true)) }
    var missedSms by remember { mutableStateOf(prefs.getBoolean("setting:missedSms", false)) }
    var missedText by remember { mutableStateOf(prefs.getString("setting:missedSmsText", "") ?: "") }
    var voicemail by remember { mutableStateOf(prefs.getString("setting:voicemail", "") ?: "") }
    var showMissedText by remember { mutableStateOf(false) }
    var showVoicemail by remember { mutableStateOf(false) }
    var showBackupPassword by remember { mutableStateOf(false) }
    var passwordDraft by remember { mutableStateOf(prefs.getString("backup:password", "") ?: "") }
    var showFontSize by remember { mutableStateOf(false) }
    var showPbx by remember { mutableStateOf(false) }
    var showRestoreParts by remember { mutableStateOf(false) }
    var showAudioDiag by remember { mutableStateOf(false) }
    var showAudioRouteSettings by remember { mutableStateOf(false) }
    var restoreParts by remember { mutableStateOf(setOf("sip", "speed", "blocked", "settings")) }
    var parkCode by remember { mutableStateOf(prefs.getString("pbx:park", "*0") ?: "*0") }
    var pickupCode by remember { mutableStateOf(prefs.getString("pbx:pickup", "*8") ?: "*8") }
    /* New grouped-page options */
    var showQuietHours by remember { mutableStateOf(false) }
    var showTimeFormat by remember { mutableStateOf(false) }
    var speedEditSlot by rememberSaveable { mutableIntStateOf(0) }
    var speedEditNumber by rememberSaveable { mutableStateOf("") }
    var showSpeedEdit by remember { mutableStateOf(false) }
    var showSpeedSlots by remember { mutableStateOf(false) }
    val accounts = activity.accountsList()
    val defaultAcc = accounts.firstOrNull { it.isDefault }
    val route = activity.defaultRoute()

    val groups = listOf(
        SettingsGroup("sip", lx("SIP account & PBX", "SIP অ্যাকাউন্ট ও PBX"), lx("Account, BLF extensions, logs, forwarding", "অ্যাকাউন্ট, BLF এক্সটেনশন, লগ, ফরওয়ার্ডিং"), Icons.Filled.Cloud),
        SettingsGroup("calls", lx("Calling & SIM", "কলিং ও SIM"), lx("Default route, SIM 1/2, budget & analytics", "ডিফল্ট রুট, SIM ১/২, বাজেট ও অ্যানালিটিক্স"), Icons.Filled.SimCard),
        SettingsGroup("audio", lx("Audio & codec", "অডিও ও কোডেক"), lx("Output, voice clarity, codecs, ringtone", "আউটপুট, ভয়েস ক্লিয়ারিটি, কোডেক, রিংটোন"), Icons.Filled.Headset),
        SettingsGroup("security", lx("Security & privacy", "নিরাপত্তা ও গোপনীয়তা"), lx("TLS, SRTP, call screening, blocked list", "TLS, SRTP, কল স্ক্রিনিং, ব্লক তালিকা"), Icons.Filled.Security),
        SettingsGroup("missed", lx("Missed calls & voicemail", "মিসড কল ও ভয়েসমেইল"), lx("Auto-SMS, reply text, voicemail number", "অটো-SMS, উত্তর বার্তা, ভয়েসমেইল নম্বর"), Icons.Filled.Voicemail),
        SettingsGroup("recordings", lx("Recording & quality", "রেকর্ডিং ও কল মান"), lx("Auto record, saved recordings, quality", "অটো রেকর্ড, সংরক্ষিত রেকর্ডিং, মান"), Icons.Filled.Mic),
        SettingsGroup("backup", lx("Backup & restore", "ব্যাকআপ ও রিস্টোর"), lx("Profile, cloud folder sync, encryption, restore", "প্রোফাইল, ক্লাউড ফোল্ডার সিঙ্ক, রিস্টোর"), Icons.Filled.CloudUpload),
        SettingsGroup("appearance", lx("Appearance", "ডিজাইন ও ভাষা"), lx("Language, theme, dark mode, text size", "ভাষা, থিম, ডার্ক মোড, লেখার আকার"), Icons.Filled.Palette),
        SettingsGroup("lock", lx("App lock & call alerts", "অ্যাপ লক ও কল অ্যালার্ট"), lx("PIN, fingerprint, lock screen, alerts", "পিন, ফিঙ্গারপ্রিন্ট, লক স্ক্রিন, অ্যালার্ট"), Icons.Filled.Lock),
        SettingsGroup("dialer", lx("Dialer & permissions", "ডায়ালার ও অনুমতি"), lx("Default dialer, Android permissions, power", "ডিফল্ট ডায়ালার, অনুমতি, ব্যাটারি"), Icons.Filled.Phone),
        SettingsGroup("updates", lx("App updates & support", "অ্যাপ আপডেট ও সাপোর্ট"), lx("Version, updates, crash log, diagnostics", "ভার্সন, আপডেট, ক্র্যাশ লগ, ডায়াগনস্টিকস"), Icons.Filled.SystemUpdate)
    )
    var openGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    /* Settings search (roadmap 3ক #1): filters the first page and every group page. */
    var settingsQuery by rememberSaveable { mutableStateOf("") }
    val settingsSearchFocus = remember { FocusRequester() }
    val openGroup = groups.firstOrNull { it.id == openGroupId }
    /* Back always steps from a group page to the settings list first. */
    BackHandler(enabled = openGroup != null) { openGroupId = null }
    /* Settings search: while a query is typed a group page shows only the rows whose title
       (English or বাংলা) or keywords match. Every branch of the page is wrapped in this, so a
       search can never leave a page full of unrelated options on screen. */
    fun rowVisible(groupId: String): Boolean {
        if (settingsQuery.isBlank()) return true
        return matchSettingsEntries(SettingsIndex.filter { it.groupId == groupId }, settingsQuery).isNotEmpty()
    }
    fun groupSubtitle(id: String): String = when (id) {
        "sip" -> defaultAcc?.let { "${it.domain} · ${activity.registrationMessage}" } ?: lx("No account added · tap to add one", "কোনো অ্যাকাউন্ট নেই · যোগ করতে ট্যাপ করুন")
        "calls" -> when {
            route.isNotBlank() -> lx("Every call via $route · ${listOf("SIP", "SIM 1", "SIM 2").count { activity.routeAvailable(it) }} route(s) ready", "সব কল $route দিয়ে · ${listOf("SIP", "SIM 1", "SIM 2").count { activity.routeAvailable(it) }}টি রুট প্রস্তুত")
            ask -> lx("Ask before each call · choose SIP or SIM", "প্রতিবার কল করার আগে জিজ্ঞাসা করবে")
            else -> lx("Default route not set · SIM & routing rules", "ডিফল্ট রুট সেট নেই · SIM ও রাউটিং নিয়ম")
        }
        "audio" -> "${lx("Output", "আউটপুট")}: ${activity.callRouteLabel()}" + if (activity.headsetOnlyEnabled()) " · ${lx("headset only", "শুধু হেডসেট")}" else ""
        "security" -> "${activity.blockedNumbers().size} ${lx("blocked", "ব্লকড")} · TLS ${if (tls) lx("on", "চালু") else lx("off", "বন্ধ")} · SRTP ${if (srtp) lx("on", "চালু") else lx("off", "বন্ধ")}"
        "missed" -> "${lx("Auto-SMS", "অটো-SMS")} ${if (missedSms) lx("on", "চালু") else lx("off", "বন্ধ")} · ${lx("voicemail", "ভয়েসমেইল")} ${if (voicemail.isBlank()) lx("not set", "সেট নেই") else voicemail}"
        "recordings" -> "${activity.recordingCount()} ${lx("saved", "সংরক্ষিত")} · ${lx("auto record", "অটো রেকর্ড")} ${if (autoRec) lx("on", "চালু") else lx("off", "বন্ধ")}"
        "backup" -> if (activity.backupPasswordSet()) "${lx("Encrypted backups on", "এনক্রিপ্টেড ব্যাকআপ চালু")} · ${activity.lastBackupLabel()}" else activity.lastBackupLabel()
        "appearance" -> "${lx("Text", "লেখা")} ${when { fontScale < 0.95f -> lx("small", "ছোট"); fontScale > 1.25f -> lx("extra large", "খুব বড়"); fontScale > 1.05f -> lx("large", "বড়"); else -> lx("default", "স্বাভাবিক") }} · ${if (dark) lx("dark", "ডার্ক") else lx("light", "লাইট")}${if (dark && amoled) " · AMOLED" else ""}"
        "lock" -> if (pinDraft.isBlank()) "${lx("App lock off", "অ্যাপ লক বন্ধ")} · ${lx("lock-screen calls", "লক স্ক্রিনে কল")} ${if (activity.callOverLockEnabled()) lx("on", "চালু") else lx("off", "বন্ধ")}" else "${lx("App lock on", "অ্যাপ লক চালু")} · ${lx("lock-screen calls", "লক স্ক্রিনে কল")} ${if (activity.callOverLockEnabled()) lx("on", "চালু") else lx("off", "বন্ধ")}"
        "dialer" -> if (activity.isDefaultDialer()) lx("Default dialer · permissions", "ডিফল্ট ডায়ালার · অনুমতি") else lx("Not default dialer · permissions", "ডিফল্ট ডায়ালার নয় · অনুমতি")
        "updates" -> "v${activity.installedVersion()}" + (activity.updateInfo?.let { " · v${it.version} ${lx("available", "উপলব্ধ")}" } ?: "")
        else -> ""
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (openGroup != null) {
            TopBar(openGroup.title, { openGroupId = null })
        } else if (onBack != null) {
            TopBar(lx("Settings", "সেটিংস"), onBack)
        } else {
            /* Exactly the home-screen header pill: avatar + status light, centred title,
               balance chip and the online/offline chip. */
            val settingsAcc = remember(activity.accountsTick, activity.resumeTick) { activity.activeSipAccount() }
            val settingsAccLabel = remember(settingsAcc) {
                settingsAcc?.let { a -> listOf(a.displayName, a.name, a.user).firstOrNull { it.isNotBlank() } } ?: ""
            }
            val settingsBalVer = SipPortalStore.version
            val settingsBalKey = settingsAcc?.let { SipPortalStore.accountKey(it.user, it.domain) }.orEmpty()
            val settingsBalInfo = remember(settingsBalKey, settingsBalVer) { SipPortalStore.getBalance(context, settingsBalKey) }
            val settingsBalance = settingsBalInfo.balanceText
            Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).statusBarsPadding()
                    .padding(start = HeaderInnerPad, end = HeaderInnerPad, top = HeaderInnerPad, bottom = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(Modifier.fillMaxWidth().height(HeaderPillHeight)) {
                        Row(
                            Modifier.fillMaxSize().padding(start = 5.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AccountBadge(online = activity.registered, label = settingsAccLabel, onClick = onSip)
                            Spacer(Modifier.weight(1f))
                            if (settingsBalance.isNotBlank()) {
                                HeaderBalanceChip(
                                    label = settingsBalance,
                                    onClick = { activity.refreshSipBalance(settingsAcc, force = true, manual = true) }
                                )
                            }
                        }
                        /* Centred in the pill, no matter how wide the avatar or the balance chip is
                           (the title used to slide around as the balance changed). */
                        Text(
                            lx("Settings", "সেটিংস"),
                            modifier = Modifier.align(Alignment.Center),
                            textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp, maxLines = 1,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        if (showPinDialog) {
            AlertDialog(
                onDismissRequest = { pinDraft = prefs.getString("applock:pin", "") ?: ""; showPinDialog = false },
                icon = { Icon(Icons.Filled.Pin, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("App lock PIN") },
                text = {
                    Column {
                        Text("A 4-digit PIN hides the app contents when CallerX opens. Calls still ring in the background.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = pinDraft,
                            onValueChange = { pinDraft = it.filter { c -> c.isDigit() }.take(4) },
                            singleLine = true, label = { Text("PIN (4 digits)") },
                            leadingIcon = { Icon(Icons.Filled.Lock, null, modifier = Modifier.size(18.dp)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putString("applock:pin", pinDraft).apply()
                        showPinDialog = false
                    }) {
                        Icon(if (pinDraft.isBlank()) Icons.Filled.LockOpen else Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (pinDraft.isBlank()) "Remove PIN" else "Save PIN")
                    }
                },
                dismissButton = { TextButton(onClick = { pinDraft = prefs.getString("applock:pin", "") ?: ""; showPinDialog = false }) { Text("Cancel") } }
            )
        }
        if (showVibration) {
            AlertDialog(
                onDismissRequest = { showVibration = false },
                icon = { Icon(Icons.Filled.Vibration, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Incoming vibration") },
                text = {
                    Column {
                        listOf(
                            Triple(0, "Short buzz", Icons.Filled.Sensors),
                            Triple(1, "Double buzz", Icons.Filled.Vibration),
                            Triple(2, "Long buzz", Icons.Filled.NotificationsActive)
                        ).forEach { (value, label, optIcon) ->
                            val selected = vibrationStyle == value
                            Row(
                                Modifier.fillMaxWidth().clickable { prefs.edit().putInt("setting:vibration", value).apply(); showVibration = false }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(optIcon, null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(label, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                if (selected) Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showVibration = false }) { Text("Close") } }
            )
        }
        if (showMissedText) {
            AlertDialog(
                onDismissRequest = { showMissedText = false },
                icon = { Icon(Icons.AutoMirrored.Filled.Message, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Auto-reply message") },
                text = {
                    Column {
                        Text("Sent as a normal SMS (SIM rates apply) when a SIP call is missed. Leave empty to use the default text.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = missedText,
                            onValueChange = { missedText = it.take(300) },
                            minLines = 3, maxLines = 5,
                            label = { Text("Message") },
                            leadingIcon = { Icon(Icons.Filled.EditNote, null, modifier = Modifier.size(18.dp)) },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putString("setting:missedSmsText", missedText.trim()).apply()
                        showMissedText = false
                    }) {
                        Icon(Icons.Filled.Save, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save")
                    }
                },
                dismissButton = { TextButton(onClick = { showMissedText = false }) { Text("Cancel") } }
            )
        }
        if (showVoicemail) {
            AlertDialog(
                onDismissRequest = { showVoicemail = false },
                icon = { Icon(Icons.Filled.Voicemail, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Voicemail number") },
                text = {
                    Column {
                        Text("Hold 1 on the dial pad to call this number, exactly like the stock dialer.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = voicemail,
                            onValueChange = { voicemail = it.filter { c -> c.isDigit() || c == '+' || c == '*' || c == '#' } },
                            singleLine = true, label = { Text("Voicemail number") },
                            leadingIcon = { Icon(Icons.Filled.Dialpad, null, modifier = Modifier.size(18.dp)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                },
                confirmButton = {
                    Row {
                        TextButton(onClick = {
                            prefs.edit().putString("setting:voicemail", voicemail.trim()).apply()
                            showVoicemail = false
                            activity.dialVoicemail()
                        }) {
                            Icon(Icons.Filled.Call, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save & call")
                        }
                        TextButton(onClick = {
                            prefs.edit().putString("setting:voicemail", voicemail.trim()).apply()
                            showVoicemail = false
                        }) { Text("Save") }
                    }
                },
                dismissButton = { TextButton(onClick = { showVoicemail = false }) { Text("Cancel") } }
            )
        }
        if (showBackupPassword) {
            AlertDialog(
                onDismissRequest = { showBackupPassword = false },
                icon = { Icon(Icons.Filled.Key, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Backup password") },
                text = {
                    Column {
                        Text("With a password every new backup is encrypted with AES-256-GCM (PBKDF2, 120k rounds) before it reaches Drive, Dropbox or storage. Leave it empty for a plain JSON backup.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = passwordDraft,
                            onValueChange = { passwordDraft = it.take(64) },
                            singleLine = true, label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Filled.EnhancedEncryption, null, modifier = Modifier.size(18.dp)) },
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        if (activity.backupPasswordSet()) {
                            Text("A password is set. Older backups keep the password they were written with.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        activity.setBackupPassword(passwordDraft.trim())
                        showBackupPassword = false
                    }) { Text(if (passwordDraft.isBlank()) "Remove" else "Save") }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            activity.setBackupPassword(passwordDraft.trim())
                            showBackupPassword = false
                            activity.restoreFromBackup()
                        }) { Text("Save & restore") }
                        TextButton(onClick = { showBackupPassword = false }) { Text("Cancel") }
                    }
                }
            )
        }
        if (showFontSize) {
            AlertDialog(
                onDismissRequest = { showFontSize = false },
                icon = { Icon(Icons.Filled.FormatSize, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Text size") },
                text = {
                    Column {
                        listOf(0.85f to "Small", 1f to "Default", 1.15f to "Large", 1.3f to "Extra large").forEach { (value, label) ->
                            val selected = fontScale == value
                            Row(
                                Modifier.fillMaxWidth().clickable { onFontScale(value); showFontSize = false }.padding(vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.TextFields, null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size((15 + value * 3).dp))
                                Spacer(Modifier.width(12.dp))
                                Text(label, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                if (selected) Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showFontSize = false }) { Text("Close") } }
            )
        }
        if (showPbx) {
            AlertDialog(
                onDismissRequest = { showPbx = false },
                icon = { Icon(Icons.Filled.Dialpad, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("PBX feature codes") },
                text = {
                    Column {
                        Text("Codes your PBX uses for call park and pickup. During a call the Transfer sheet shows them as one-tap chips.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = parkCode, onValueChange = { parkCode = it.take(12) }, singleLine = true, label = { Text("Call park code") }, leadingIcon = { Icon(Icons.Filled.LocalParking, null, modifier = Modifier.size(18.dp)) }, shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = pickupCode, onValueChange = { pickupCode = it.take(12) }, singleLine = true, label = { Text("Group pickup code") }, leadingIcon = { Icon(Icons.Filled.PhoneInTalk, null, modifier = Modifier.size(18.dp)) }, shape = RoundedCornerShape(14.dp))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putString("pbx:park", parkCode.trim()).putString("pbx:pickup", pickupCode.trim()).apply()
                        showPbx = false
                        activity.errorMessage = "PBX codes saved."
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { showPbx = false }) { Text("Cancel") } }
            )
        }
        if (showAudioRouteSettings) {
            val selected = activity.prefsRouteChoice()
            AlertDialog(
                onDismissRequest = { showAudioRouteSettings = false },
                icon = { Icon(Icons.Filled.Headset, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Audio output") },
                text = {
                    Column {
                        Text("Applied to every call until you change it. During a call the same list is in ⋮ → Audio output.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        activity.audioRouteOptions().forEach { (id, label) ->
                            val rIcon = when {
                                id.contains("speaker", true) -> Icons.Filled.VolumeUp
                                id.contains("bt", true) || id.contains("bluetooth", true) -> Icons.Filled.BluetoothAudio
                                id.contains("usb", true) || id.contains("head", true) -> Icons.Filled.Headphones
                                id.contains("ear", true) -> Icons.Filled.Hearing
                                else -> Icons.Filled.AutoAwesome
                            }
                            Row(Modifier.fillMaxWidth().clickable { activity.setCallRoute(id); showAudioRouteSettings = false }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selected == id, onClick = { activity.setCallRoute(id); showAudioRouteSettings = false })
                                Icon(rIcon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showAudioRouteSettings = false }) { Text("Close") } }
            )
        }
        if (showAudioDiag) {
            val text = remember(showAudioDiag) { activity.audioDiagnosticsText() }
            AlertDialog(
                onDismissRequest = { showAudioDiag = false },
                icon = { Icon(Icons.Filled.Troubleshoot, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Audio diagnostics") },
                text = {
                    Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                        Text(text, fontSize = 10.5.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface)
                    }
                },
                confirmButton = {
                    Row {
                        TextButton(onClick = { activity.playTestTone() }) {
                            Icon(Icons.Filled.VolumeUp, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Test tone")
                        }
                        TextButton(onClick = {
                            try {
                                val share = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
                                activity.startActivity(Intent.createChooser(share, "Share audio diagnostics"))
                            } catch (_: Exception) { }
                        }) {
                            Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share")
                        }
                    }
                },
                dismissButton = { TextButton(onClick = { showAudioDiag = false }) { Text("Close") } }
            )
        }
        if (showRestoreParts) {
            AlertDialog(
                onDismissRequest = { showRestoreParts = false },
                icon = { Icon(Icons.Filled.RuleFolder, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Restore parts of a backup") },
                text = {
                    Column {
                        Text("Uses the newest backup on this phone and copies only what you tick. Everything else on the phone stays untouched.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        listOf(
                            Triple("sip", "SIP accounts, SIP history, quality log", Icons.Filled.Cloud),
                            Triple("speed", "Speed dials and favorites", Icons.Filled.Star),
                            Triple("blocked", "Blocked numbers", Icons.Filled.Block),
                            Triple("settings", "App settings (theme, dialer, forwarding, PIN…)", Icons.Filled.Tune)
                        ).forEach { (id, label, pIcon) ->
                            Row(Modifier.fillMaxWidth().clickable {
                                restoreParts = if (id in restoreParts) restoreParts - id else restoreParts + id
                            }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = id in restoreParts, onCheckedChange = {
                                    restoreParts = if (it) restoreParts + id else restoreParts - id
                                })
                                Icon(pIcon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(label, fontSize = 12.5.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(enabled = restoreParts.isNotEmpty(), onClick = {
                        activity.restoreSelected(restoreParts)
                        showRestoreParts = false
                    }) {
                        Icon(Icons.Filled.RestorePage, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Restore")
                    }
                },
                dismissButton = { TextButton(onClick = { showRestoreParts = false }) { Text("Cancel") } }
            )
        }
        if (showSpeedSlots) {
            val saved = (1..9).associateWith { prefs.getString("speed:$it", "") ?: "" }
            AlertDialog(
                onDismissRequest = { showSpeedSlots = false },
                title = { Text("Speed dial") },
                text = {
                    Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                        Text("Tap a key to set or change the number saved on it. Hold the key in the dial pad to call.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        (1..9).forEach { d ->
                            val number = saved[d] ?: ""
                            Row(Modifier.fillMaxWidth().clickable {
                                speedEditSlot = d; speedEditNumber = number; showSpeedEdit = true
                            }.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                                    Text("$d", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(
                                    if (number.isBlank()) "Not set" else number,
                                    fontSize = 13.sp, modifier = Modifier.weight(1f).padding(start = 12.dp),
                                    color = if (number.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text("Change", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                },
                confirmButton = {
                    Row {
                        TextButton(onClick = { showSpeedSlots = false; onSpeedDial() }) { Text("All speed dials") }
                        TextButton(onClick = { showSpeedSlots = false }) { Text("Close") }
                    }
                }
            )
        }
        if (showQuietHours) {
            var qOn by remember { mutableStateOf(prefs.getBoolean("setting:quietOn", false)) }
            var qStart by remember { mutableIntStateOf(prefs.getInt("setting:quietStart", 22)) }
            var qEnd by remember { mutableIntStateOf(prefs.getInt("setting:quietEnd", 7)) }
            AlertDialog(
                onDismissRequest = { showQuietHours = false },
                title = { Text("Quiet hours") },
                text = {
                    Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                        Text("Calls still arrive during quiet hours, but the ringtone and vibration stay silent. The call screen shows the call as usual.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Quiet hours on", fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(checked = qOn, onCheckedChange = { qOn = it }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                        }
                        Text("From ${qStart.toString().padStart(2, '0')}:00", fontSize = 12.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
                        Slider(value = qStart.toFloat(), onValueChange = { qStart = it.toInt() }, valueRange = 0f..23f, steps = 22)
                        Text("Until ${qEnd.toString().padStart(2, '0')}:00", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                        Slider(value = qEnd.toFloat(), onValueChange = { qEnd = it.toInt() }, valueRange = 0f..23f, steps = 22)
                        if (qStart == qEnd) Text("From and until are the same, so quiet hours will not run.", fontSize = 11.sp, color = Color(0xFFD64545))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putBoolean("setting:quietOn", qOn)
                            .putInt("setting:quietStart", qStart).putInt("setting:quietEnd", qEnd).apply()
                        showQuietHours = false
                        activity.resumeTick++
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { showQuietHours = false }) { Text("Cancel") } }
            )
        }
        if (showTimeFormat) {
            AlertDialog(
                onDismissRequest = { showTimeFormat = false },
                icon = { Icon(Icons.Filled.Schedule, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Time format") },
                text = {
                    Column {
                        listOf(
                            Triple(false, "Follow the phone's setting", Icons.Filled.PhoneAndroid),
                            Triple(true, "24-hour (14:30)", Icons.Filled.AccessTime)
                        ).forEach { (value, label, tIcon) ->
                            Row(Modifier.fillMaxWidth().clickable {
                                prefs.edit().putBoolean("setting:time24", value).apply()
                                showTimeFormat = false
                                activity.resumeTick++
                                activity.errorMessage = "Time format saved. Call history times refresh on the next load."
                            }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = prefs.getBoolean("setting:time24", false) == value, onClick = {
                                    prefs.edit().putBoolean("setting:time24", value).apply()
                                    showTimeFormat = false
                                    activity.resumeTick++
                                })
                                Icon(tIcon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(label, fontSize = 13.sp)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showTimeFormat = false }) { Text("Close") } }
            )
        }
        if (showSpeedEdit) {
            AlertDialog(
                onDismissRequest = { showSpeedEdit = false },
                icon = { Icon(Icons.Filled.Dialpad, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Speed dial ${speedEditSlot}") },
                text = {
                    Column {
                        Text("Hold ${speedEditSlot} on the dial pad to call this number.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = speedEditNumber,
                            onValueChange = { speedEditNumber = it.filter { c -> c.isDigit() || c == '+' || c == '*' || c == '#' } },
                            singleLine = true, label = { Text("Number (leave empty to clear)") },
                            leadingIcon = { Icon(Icons.Filled.Phone, null, modifier = Modifier.size(18.dp)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Saved numbers: " + (1..9).mapNotNull { d -> (prefs.getString("speed:$d", "") ?: "").takeIf { it.isNotBlank() }?.let { "$d → $it" } }.joinToString(" · ").ifBlank { "none yet" }, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (speedEditNumber.isBlank()) prefs.edit().remove("speed:$speedEditSlot").apply()
                        else prefs.edit().putString("speed:$speedEditSlot", speedEditNumber.trim()).apply()
                        showSpeedEdit = false
                        activity.errorMessage = if (speedEditNumber.isBlank()) "Speed dial $speedEditSlot cleared." else "Speed dial $speedEditSlot → $speedEditNumber saved."
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { showSpeedEdit = false }) { Text("Cancel") } }
            )
        }
        if (showCodecDialog) {
            CodecPriorityDialog(
                onApply = { activity.applyCodecSettings() },
                onDismiss = { showCodecDialog = false }
            )
        }
        if (showVoiceProfile) {
            VoiceProfileDialog(
                onApply = { activity.applyVoiceProfile(); activity.applyCodecSettings() },
                onDismiss = { showVoiceProfile = false }
            )
        }
        if (showAutoRecRule) {
            val labels = listOf(
                Triple(0, lx("Off (manual only)", "বন্ধ (শুধু ম্যানুয়াল)"), Icons.Filled.MicOff),
                Triple(1, lx("All calls", "সব কল"), Icons.Filled.Mic),
                Triple(2, lx("Unknown numbers only", "শুধু অজানা নম্বর"), Icons.Filled.PersonOff),
                Triple(3, lx("Favorites only", "শুধু প্রিয় কন্টাক্ট"), Icons.Filled.Star)
            )
            AlertDialog(
                onDismissRequest = { showAutoRecRule = false },
                icon = { Icon(Icons.Filled.Mic, null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text(lx("Auto call recording rule", "অটো রেকর্ডিং নিয়ম")) },
                text = {
                    Column {
                        labels.forEach { (mode, label, rIcon) ->
                            Row(
                                Modifier.fillMaxWidth().clickable {
                                    autoRecMode = mode
                                    autoRec = mode > 0
                                    prefs.edit().putInt("setting:autoRecordMode", mode).putBoolean("setting:autoRecord", mode > 0).apply()
                                    showAutoRecRule = false
                                }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = autoRecMode == mode, onClick = {
                                    autoRecMode = mode
                                    autoRec = mode > 0
                                    prefs.edit().putInt("setting:autoRecordMode", mode).putBoolean("setting:autoRecord", mode > 0).apply()
                                    showAutoRecRule = false
                                })
                                Icon(rIcon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(label, fontSize = 13.5.sp)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showAutoRecRule = false }) { Text(lx("Close", "বন্ধ")) } }
            )
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 90.dp)) {
            if (openGroup == null) {
                SettingsSearchField(
                    query = settingsQuery,
                    onQuery = { settingsQuery = it },
                    focus = settingsSearchFocus,
                    resultText = if (settingsQuery.isBlank()) "" else {
                        val n = countSettingsMatches(settingsQuery)
                        if (n == 0) lx("No option matches \"$settingsQuery\"", "\"$settingsQuery\" এর সাথে কোনো অপশন মেলেনি")
                        else "$n " + lx("option(s) in total — open a highlighted group", "টি অপশন পাওয়া গেছে — হাইলাইট করা গ্রুপ খুলুন")
                    }
                )
                /* ---------- First page: quick appearance & language card + categorized rounded cards ---------- */
                Spacer(Modifier.height(12.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(if (dark) Icons.Filled.DarkMode else Icons.Filled.LightMode, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(lx("Dark mode", "ডার্ক মোড"), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(if (dark && amoled) "AMOLED black" else if (dark) lx("Dark theme on", "ডার্ক থিম চালু") else lx("Light theme on", "লাইট থিম চালু"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            onClick = { CallerXLang.set(context, !CallerXLang.bangla); activity.resumeTick++ },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Row(Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Translate, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                                Text(
                                    if (CallerXLang.bangla) "বাংলা" else "EN",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Surface(
                            onClick = onTheme,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                Text(lx("Theme", "থিম"), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Switch(checked = dark, onCheckedChange = { onDark(it) }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
                    }
                }
                val sections = listOf(
                    lx("CALLING & SIP", "কলিং ও SIP") to listOf("sip", "calls", "missed", "recordings"),
                    lx("AUDIO & SECURITY", "অডিও ও নিরাপত্তা") to listOf("audio", "security", "lock"),
                    lx("PERSONALIZATION & BACKUP", "ডিজাইন ও ব্যাকআপ") to listOf("appearance", "backup"),
                    lx("SYSTEM & UPDATES", "সিস্টেম ও আপডেট") to listOf("dialer", "updates")
                )
                val groupMap = groups.associateBy { it.id }
                val groupTints = mapOf(
                    "sip" to Palette[0], "calls" to Palette[1], "missed" to Palette[3], "recordings" to Palette[7],
                    "audio" to Palette[6], "security" to Palette[2], "lock" to Palette[5],
                    "appearance" to Palette[4], "backup" to Palette[0], "dialer" to Palette[1], "updates" to Palette[8]
                )
                sections.forEach { (secTitle, ids) ->
                    SectionTitle(secTitle)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            ids.mapNotNull { groupMap[it] }.forEachIndexed { idx, g ->
                                /* With a query typed, each group shows how many of its rows match and
                                   opens with only those rows visible. */
                                val groupHits = if (settingsQuery.isBlank()) -1 else matchSettingsEntries(
                                    SettingsIndex.filter { it.groupId == g.id }, settingsQuery
                                ).size
                                NavigationRow(
                                    icon = g.icon,
                                    title = g.title,
                                    subtitle = if (groupHits >= 0) {
                                        if (groupHits == 0) lx("No matching option", "কোনো অপশন মেলেনি")
                                        else "$groupHits " + lx("matching option(s)", "টি অপশন মিলেছে")
                                    } else groupSubtitle(g.id),
                                    tint = groupTints[g.id] ?: MaterialTheme.colorScheme.primary,
                                    showDivider = idx != ids.lastIndex,
                                    highlight = groupHits > 0,
                                    onClick = { openGroupId = g.id }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "v${activity.installedVersion()} · CallerX VoIP dialer",
                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), textAlign = TextAlign.Center
                )
            } else if (!rowVisible(openGroup.id)) {
                /* Search is active and this group has no matching row: never show a page full of
                   unrelated options - say so and offer a way back to the list. */
                SettingsNoMatch(
                    query = settingsQuery,
                    onClear = { settingsQuery = "" },
                    onBackToGroups = { openGroupId = null }
                )
            } else when (openGroup.id) {

                /* ---------- SIP account & PBX ---------- */
                "sip" -> if (!rowVisible("sip")) { } else {
                    SettingRow(Icons.Filled.Cloud, Palette[0], lx("SIP account", "SIP অ্যাকাউন্ট"), if (defaultAcc != null) "${defaultAcc.domain} · ${activity.registrationMessage}" else lx("No account added · tap to add one", "কোনো অ্যাকাউন্ট নেই · যোগ করতে ট্যাপ করুন"), onClick = onSip)
                    SettingRow(Icons.Filled.Groups, Palette[1], lx("Office extensions (BLF)", "অফিস এক্সটেনশন স্ট্যাটাস (BLF)"), "${BlfStore.all(context).size} ${lx("monitored extensions · live presence", "টি এক্সটেনশন · লাইভ অবস্থা")}", onClick = onBlf)
                    SettingRow(Icons.Filled.Dialpad, Palette[4], lx("PBX feature codes", "PBX ফিচার কোড"), "Park ${parkCode.ifBlank { "—" }} · pickup ${pickupCode.ifBlank { "—" }}", onClick = { showPbx = true })
                    SettingRow(Icons.Filled.CallSplit, Palette[1], lx("Call forwarding", "কল ফরওয়ার্ডিং"), activity.forwardingSummary(), onClick = { onForwarding?.invoke() })
                    SettingRow(Icons.Filled.Terminal, Palette[5], lx("Live SIP logs", "লাইভ SIP লগ"), "${SipLogBuffer.entries.size} ${lx("entries · inspect REGISTER / INVITE / errors", "টি লগ · সমস্যা খুঁজুন ও শেয়ার করুন")}", onClick = onSipLogs)
                    SettingRow(Icons.Filled.History, Palette[5], lx("SIP registration log", "SIP রেজিস্ট্রেশন লগ"), lx("Last states of your SIP accounts", "সর্বশেষ রেজিস্ট্রেশন অবস্থা"), onClick = { activity.errorMessage = activity.sipHistorySummary() })
                    SettingRow(Icons.Filled.Speed, Palette[6], lx("Server latency (ping)", "সার্ভার লেটেন্সি (পিং)"), lx("Measure SIP server response time", "SIP সার্ভার কত দ্রুত সাড়া দেয় দেখুন"), onClick = { activity.measureSipLatency() })
                    SettingRow(Icons.Filled.Refresh, Palette[3], lx("Re-register all accounts", "সব অ্যাকাউন্ট রি-রেজিস্টার"), lx("Force a fresh SIP registration", "নতুন করে SIP রেজিস্টার করুন"), onClick = { activity.forceReregister() })
                }

                /* ---------- Calling & SIM ---------- */
                "calls" -> if (!rowVisible("calls")) { } else {
                    SettingRow(Icons.Filled.Call, Palette[1], lx("Default call route", "ডিফল্ট কল রুট"), if (route.isBlank()) lx("Not set — ask every time", "সেট করা নেই — প্রতিবার জিজ্ঞাসা করবে") else "${lx("All calls go via", "সব কল যাবে")} $route", onClick = onRoute)
                    SettingRow(Icons.Filled.AltRoute, Palette[0], lx("Smart call routing rules", "স্মার্ট কল রাউটিং নিয়ম"), "${RoutingRuleStore.all(context).size} ${lx("prefix / range rules active", "টি নিয়ম চালু")}", onClick = onRoutingRules)
                    SettingRow(Icons.Filled.BarChart, Palette[4], lx("Call analytics & usage", "কল অ্যানালিটিক্স"), lx("7-day SIP vs SIM activity & talk time", "৭ দিনের SIP বনাম SIM ব্যবহার দেখুন"), onClick = onAnalytics)
                    SettingRow(
                        Icons.Filled.AutoAwesome, Palette[6],
                        lx("Smart features", "স্মার্ট ফিচার"),
                        lx(
                            "Low balance alert · announce caller · auto answer · recording backup · quality history",
                            "ব্যালেন্স অ্যালার্ট · কলারের নাম শোনানো · অটো অ্যানসার · রেকর্ডিং ব্যাকআপ · কোয়ালিটি"
                        ),
                        onClick = onSmart
                    )
                    val bCfg = BudgetStore.load(context)
                    SettingRow(Icons.Filled.AccountBalanceWallet, Palette[3], lx("Monthly minute budget & cost", "মাসিক মিনিট বাজেট ও খরচ"), if (bCfg.sipLimitMin > 0 || bCfg.simLimitMin > 0) "SIP ${bCfg.sipLimitMin}m · SIM ${bCfg.simLimitMin}m" else lx("Set monthly minute limits & call rates", "মাসিক মিনিট সীমা ও রেট সেট করুন"), onClick = onAnalytics)
                    SettingRow(Icons.Filled.SwapCalls, Palette[6], lx("Ask before each call", "কলের আগে জিজ্ঞাসা"), if (ask) lx("Choose SIP or SIM every time", "প্রতিবার SIP বা SIM বেছে নিন") else lx("Use default route automatically", "স্বয়ংক্রিয়ভাবে ডিফল্ট রুট ব্যবহার"), onClick = {
                        ask = !ask; prefs.edit().putBoolean("setting:Ask before each call", ask).apply()
                    })
                    SettingRow(Icons.Filled.SimCard, Palette[0], "SIM 1", if (sim1) lx("Shown in the call sheet", "কল শিটে দেখানো হবে") else lx("Hidden from the call sheet", "কল শিট থেকে লুকানো"), onClick = {
                        sim1 = !sim1; prefs.edit().putBoolean("setting:SIM 1", sim1).apply()
                    })
                    SettingRow(Icons.Filled.SimCard, Palette[1], "SIM 2", if (sim2) lx("Shown in the call sheet", "কল শিটে দেখানো হবে") else lx("Hidden from the call sheet", "কল শিট থেকে লুকানো"), onClick = {
                        sim2 = !sim2; prefs.edit().putBoolean("setting:SIM 2", sim2).apply()
                    })
                    SettingRow(Icons.Filled.Dialpad, Palette[5], lx("Speed dial", "স্পিড ডায়াল"), lx("Hold 1-9 in dial pad to call", "ডায়ালপ্যাডে ১-৯ চেপে ধরে কল করুন"), onClick = { showSpeedSlots = true })
                    SettingRow(Icons.Filled.Voicemail, Palette[3], lx("Voicemail number", "ভয়েসমেইল নম্বর"), if (voicemail.isBlank()) lx("Not set · hold 1 to call", "সেট নেই · ১ চেপে ধরে কল") else "$voicemail · ${lx("hold 1 to call", "১ চেপে ধরে কল")}", onClick = { showVoicemail = true })
                    SettingRow(Icons.Filled.CloudQueue, Palette[0], lx("Call voicemail over SIP", "SIP দিয়ে ভয়েসমেইল কল"), if (prefs.getBoolean("setting:vmSip", false)) lx("On · dials via SIP line", "চালু · SIP লাইনে কল যাবে") else lx("Off · dials via SIM 1", "বন্ধ · SIM 1 দিয়ে কল যাবে"), onClick = {
                        prefs.edit().putBoolean("setting:vmSip", !prefs.getBoolean("setting:vmSip", false)).apply()
                        activity.resumeTick++
                    })
                    SettingRow(Icons.Filled.PhoneCallback, Palette[7], lx("Call waiting", "কল ওয়েটিং"), if (prefs.getBoolean("setting:callWaiting", true)) lx("On · second call offers Answer & hold", "চালু · দ্বিতীয় কল ধরার সুযোগ দেবে") else lx("Off · second caller hears busy", "বন্ধ · দ্বিতীয় কলার ব্যস্ত পাবে"), onClick = {
                        prefs.edit().putBoolean("setting:callWaiting", !prefs.getBoolean("setting:callWaiting", true)).apply()
                        activity.resumeTick++
                    })
                    SettingRow(Icons.Filled.Schedule, Palette[8], lx("Time format in call history", "কল ইতিহাসে সময়ের ফরম্যাট"), if (prefs.getBoolean("setting:time24", false)) lx("24-hour · 14:30", "২৪-ঘণ্টা · ১৪:৩০") else lx("Follow phone setting", "ফোনের সেটিং অনুযায়ী"), onClick = { showTimeFormat = true })
                }

                /* ---------- Audio & codec ---------- */
                "audio" -> if (!rowVisible("audio")) { } else {
                    SettingRow(Icons.Filled.RecordVoiceOver, Palette[1], lx("Voice clarity & noise control", "ভয়েস ক্লিয়ারিটি ও নয়েজ কন্ট্রোল"), "${VoiceProfileConfig.label(VoiceProfileConfig.current(context))} · ${lx("Echo cancel", "ইকো ক্যান্সেল")} ${if (VoiceProfileConfig.echoCancelEnabled(context)) lx("on", "চালু") else lx("off", "বন্ধ")}", onClick = { showVoiceProfile = true })
                    SettingRow(Icons.Filled.MusicNote, Palette[4], lx("Ringtone", "রিংটোন"), activity.ringtoneLabel(), onClick = { activity.pickRingtone() })
                    SettingRow(Icons.Filled.Vibration, Palette[5], lx("Incoming vibration", "কল আসার ভাইব্রেশন"), when (vibrationStyle) { 0 -> lx("Short buzz", "ছোট ভাইব্রেশন"); 2 -> lx("Long buzz", "দীর্ঘ ভাইব্রেশন"); else -> lx("Double buzz", "ডাবল ভাইব্রেশন") }, onClick = { showVibration = true })
                    SettingRow(Icons.Filled.Dialpad, Palette[1], lx("Keypad tones", "কীপ্যাড টোন"), if (prefs.getBoolean("setting:keypadTone", true)) lx("On · tone plays on key press", "চালু · বোতাম চাপলে শব্দ হবে") else lx("Off · silent dial pad", "বন্ধ · নীরব ডায়ালপ্যাড"), onClick = {
                        prefs.edit().putBoolean("setting:keypadTone", !prefs.getBoolean("setting:keypadTone", true)).apply()
                        activity.resumeTick++
                    })
                    SettingRow(Icons.Filled.Campaign, Palette[3], lx("Louder ringtone", "উচ্চ শব্দে রিংটোন"), if (prefs.getBoolean("setting:ringLouder", false)) lx("On · full volume", "চালু · পূর্ণ ভলিউমে") else lx("Off · 60% volume", "বন্ধ · ৬০% ভলিউমে"), onClick = {
                        prefs.edit().putBoolean("setting:ringLouder", !prefs.getBoolean("setting:ringLouder", false)).apply()
                        activity.resumeTick++
                    })
                    SettingRow(Icons.Filled.NotificationsOff, Palette[2], lx("Silent during active call", "কলের মাঝে নীরব"), if (prefs.getBoolean("setting:silentDuringCall", false)) lx("On · second call stays quiet", "চালু · কানের কাছে রিং বাজবে না") else lx("Off · second call rings", "বন্ধ · দ্বিতীয় কল রিং হবে"), onClick = {
                        prefs.edit().putBoolean("setting:silentDuringCall", !prefs.getBoolean("setting:silentDuringCall", false)).apply()
                        activity.resumeTick++
                    })
                    /* v1.5.95 — automatic one-way-audio repair. */
                    SettingRow(Icons.Filled.AutoFixHigh, Palette[1], lx("Auto-repair call audio", "কল অডিও স্বয়ংক্রিয় মেরামত"),
                        if (prefs.getBoolean("setting:autoAudioRepair", true)) lx("On · fixes one-way audio while the call is up", "চালু · কল চলাকালীন একমুখী অডিও নিজেই ঠিক করে")
                        else lx("Off · only the manual restart in the call screen", "বন্ধ · শুধু কল স্ক্রিনের ম্যানুয়াল রিস্টার্ট"),
                        onClick = {
                            prefs.edit().putBoolean("setting:autoAudioRepair", !prefs.getBoolean("setting:autoAudioRepair", true)).apply()
                            activity.resumeTick++
                        })
                    SettingRow(Icons.Filled.Bedtime, Palette[5], lx("Quiet hours", "কোয়ায়েট আওয়ার"), if (prefs.getBoolean("setting:quietOn", false)) {
                        "${lx("On", "চালু")} · ${prefs.getInt("setting:quietStart", 22)}:00 – ${prefs.getInt("setting:quietEnd", 7)}:00"
                    } else lx("Off · calls always ring", "বন্ধ · সবসময় রিং হবে"), onClick = { showQuietHours = true })
                    SettingRow(Icons.Filled.Star, Palette[3], lx("Allow Favorites during Quiet Hours", "কোয়ায়েট আওয়ারে প্রিয় কন্টাক্ট রিং"), if (quietFavs) lx("On · starred contacts still ring normally", "চালু · প্রিয় নম্বর থেকে কল এলে রিং হবে") else lx("Off · all calls stay silent during quiet hours", "বন্ধ · সব কল নীরব থাকবে"), onClick = {
                        quietFavs = !quietFavs; prefs.edit().putBoolean("setting:quietFavs", quietFavs).apply()
                    })
                    SettingRow(Icons.Filled.ScreenRotation, Palette[7], lx("Flip phone face-down to silence", "ফোন উল্টালে রিং বন্ধ"), if (flipToSilence) lx("On · flip phone during ringing to mute immediately", "চালু · কল আসার সময় ফোন উল্টালে রিং থামবে") else lx("Off", "বন্ধ"), onClick = {
                        flipToSilence = !flipToSilence; prefs.edit().putBoolean("setting:flipToSilence", flipToSilence).apply()
                    })
                    SettingRow(Icons.Filled.GraphicEq, Palette[1], lx("Adaptive audio (weak network)", "অ্যাডাপ্টিভ অডিও (দুর্বল নেটওয়ার্ক)"), if (autoCodec) lx("On · drop bitrate when quality falls", "চালু · নেটওয়ার্ক দুর্বল হলে বিটরেট কমাবে") else lx("Off · always HD audio", "বন্ধ · সবসময় HD অডিও"), onClick = {
                        autoCodec = !autoCodec; prefs.edit().putBoolean("setting:autoCodec", autoCodec).apply()
                    })
                    SettingRow(Icons.Filled.Tune, Palette[0], lx("Audio codecs & bandwidth", "অডিও কোডেক ও ব্যান্ডউইথ"), SipCodecConfig.order(context).joinToString(" → ") + if (SipCodecConfig.isLowBandwidth(context)) " · low BW" else "", onClick = {
                        showCodecDialog = true
                    })
                    SettingRow(Icons.Filled.Troubleshoot, Palette[8], lx("Audio diagnostics", "অডিও ডায়াগনস্টিকস"), lx("Inspect speaker / USB-C / Bluetooth devices", "স্পিকার / USB-C / ব্লুটুথ ডিভাইস দেখুন"), onClick = { showAudioDiag = true })
                    /* Ported from the abandoned v1.5.36 branch: the setting was never shipped. */
                    SettingRow(Icons.Filled.Hearing, Palette[6], lx("Move audio to a new headset automatically", "নতুন হেডসেটে অডিও নিজে থেকেই যাবে"), if (activity.autoSwitchAudioEnabled()) lx("On · plugging a headset during a call rebuilds the audio stream", "চালু · কলে হেডসেট লাগালে অডিও সেখানে চলে যাবে") else lx("Off · choose the route yourself in ⋮ → Audio output", "বন্ধ · ⋮ → Audio output থেকে নিজে বেছে নিন"), onClick = {
                        activity.setAutoSwitchAudio(!activity.autoSwitchAudioEnabled())
                    })
                }

                /* ---------- Security & privacy ---------- */
                "security" -> if (!rowVisible("security")) { } else {
                    SettingRow(Icons.Filled.Security, Palette[1], lx("Encrypted SIP transport (TLS)", "এনক্রিপ্টেড SIP ট্রান্সপোর্ট (TLS)"), if (tls) lx("On · uses TLS on port 5061", "চালু · ৫০৬১ পোর্টে TLS ব্যবহার হবে") else lx("Off · account default transport", "বন্ধ · অ্যাকাউন্টের নিজস্ব ট্রান্সপোর্ট"), onClick = {
                        tls = !tls; prefs.edit().putBoolean("setting:tls", tls).apply(); activity.applyAccounts()
                    })
                    SettingRow(Icons.Filled.EnhancedEncryption, Palette[0], lx("Encrypt call audio (SRTP)", "কল অডিও এনক্রিপশন (SRTP)"), if (srtp) lx("On · end-to-end media encryption", "চালু · কথা এনক্রিপ্টেড থাকবে") else lx("Off · unencrypted RTP", "বন্ধ · সাধারণ RTP"), onClick = {
                        srtp = !srtp; prefs.edit().putBoolean("setting:srtp", srtp).apply(); activity.applyAccounts()
                    })
                    SettingRow(Icons.Filled.Block, Palette[2], lx("Blocked numbers", "ব্লকড নম্বর"), "${activity.blockedNumbers().size} ${lx("numbers blocked", "টি নম্বর ব্লক করা")}", onClick = onBlocked)
                    SettingRow(Icons.Filled.Shield, Palette[3], lx("Block before ringing", "রিং হওয়ার আগেই ব্লক"), if (activity.screeningEnabled()) lx("On · blocked numbers never ring", "চালু · ব্লক নম্বর কখনো রিং হবে না") else lx("Off · rings once then declines", "বন্ধ · একবার রিং হয়ে কাটবে"), onClick = {
                        activity.setScreening(!activity.screeningEnabled())
                    })
                    SettingRow(Icons.Filled.PersonOff, Palette[2], lx("Block unknown callers", "অজানা কলার ব্লক"), if (prefs.getBoolean("setting:blockUnknown", false)) lx("On · non-contacts declined + auto-reply", "চালু · কন্টাক্টের বাইরের নম্বর কাটবে") else lx("Off · unknown numbers ring normally", "বন্ধ · অজানা নম্বর স্বাভাবিকভাবে রিং হবে"), onClick = {
                        prefs.edit().putBoolean("setting:blockUnknown", !prefs.getBoolean("setting:blockUnknown", false)).apply()
                        activity.resumeTick++
                    })
                    SettingRow(Icons.Filled.FileUpload, Palette[4], lx("Export blocked list", "ব্লক তালিকা এক্সপোর্ট"), "${activity.blockedNumbers().size} ${lx("numbers · text file", "টি নম্বর · টেক্সট ফাইল")}", onClick = { activity.exportBlockedList() })
                    SettingRow(Icons.Filled.FileDownload, Palette[6], lx("Import blocked list", "ব্লক তালিকা ইম্পোর্ট"), lx("Import numbers or +88017* wildcards", "নম্বর বা +88017* ওয়াইল্ডকার্ড যোগ করুন"), onClick = { activity.pickBlockListFile() })
                }

                /* ---------- Missed calls & voicemail ---------- */
                "missed" -> if (!rowVisible("missed")) { } else {
                    SettingRow(Icons.Filled.Message, Palette[1], lx("Auto-SMS on missed call", "মিসড কলে অটো-SMS"), if (missedSms) lx("On · sends SMS on missed SIP call", "চালু · SIP কল মিস হলে SMS যাবে") else lx("Off · logged only", "বন্ধ · শুধু লগ থাকবে"), onClick = {
                        missedSms = !missedSms
                        prefs.edit().putBoolean("setting:missedSms", missedSms).apply()
                        if (missedSms) activity.requestSendSmsPermission()
                    })
                    SettingRow(Icons.AutoMirrored.Filled.Message, Palette[0], lx("Auto-reply message", "অটো-রিপ্লাই বার্তা"), if (missedText.isBlank()) lx("Default: “Sorry, I can't take your call…”", "ডিফল্ট: “দুঃখিত, এখন কল ধরতে পারছি না…”") else missedText.take(60), onClick = { showMissedText = true })
                    SettingRow(Icons.Filled.Voicemail, Palette[3], lx("Voicemail number", "ভয়েসমেইল নম্বর"), if (voicemail.isBlank()) lx("Not set · hold 1 to call", "সেট নেই · ১ চেপে ধরে কল") else "$voicemail · ${lx("hold 1 to call", "১ চেপে ধরে কল")}", onClick = { showVoicemail = true })
                }

                /* ---------- Recording & quality ---------- */
                "recordings" -> if (!rowVisible("recordings")) { } else {
                    val recRuleLabel = when (autoRecMode) {
                        1 -> lx("All calls", "সব কল")
                        2 -> lx("Unknown numbers only", "শুধু অজানা নম্বর")
                        3 -> lx("Favorites only", "শুধু প্রিয় কন্টাক্ট")
                        else -> lx("Off (manual only)", "বন্ধ (শুধু ম্যানুয়াল)")
                    }
                    SettingRow(Icons.Filled.Mic, Palette[2], lx("Auto call recording", "অটো কল রেকর্ডিং"), "$recRuleLabel · ${activity.recordingCount()} ${lx("saved", "সংরক্ষিত")}", onClick = {
                        showAutoRecRule = true
                    })
                    SettingRow(Icons.Filled.PlayArrow, Palette[1], lx("Call recordings", "কল রেকর্ডিং"), "${activity.recordingCount()} ${lx("saved · play, share or delete", "টি সংরক্ষিত · শুনুন, শেয়ার বা মুছুন")}", onClick = { onRecordings?.invoke() })
                    SettingRow(Icons.Filled.Speed, Palette[0], lx("Call quality report", "কল কোয়ালিটি রিপোর্ট"), lx("MOS, jitter, packet loss and delay", "MOS, জিটার, প্যাকেট লস ও ডিলে দেখুন"), onClick = { onQuality?.invoke() })
                }

                /* ---------- Backup & restore ---------- */
                "backup" -> if (!rowVisible("backup")) { } else {
                    SettingRow(Icons.Filled.Person, Palette[0], lx("Profile & backup account", "প্রোফাইল ও ব্যাকআপ অ্যাকাউন্ট"), if (activity.googleBackupAccount().isNotBlank()) "Google · ${activity.googleBackupAccount()}" else lx("Profile, Google backup & phone storage", "প্রোফাইল, গুগল ব্যাকআপ ও ফোন স্টোরেজ"), onClick = onProfile)
                    SettingRow(Icons.Filled.Folder, Palette[3], lx("Automatic backup folder", "অটো ব্যাকআপ ও ক্লাউড ফোল্ডার"), activity.autoBackupFolderLabel(), onClick = { activity.chooseBackupFolder() })
                    SettingRow(Icons.Filled.Sync, Palette[1], lx("Auto-sync notes & recordings", "নোট ও রেকর্ডিং অটো-সিঙ্ক"), if (cloudAutoSync) lx("On · uploads notes & recordings to backup folder", "চালু · ব্যাকআপ ফোল্ডারে স্বয়ংক্রিয়ভাবে সেভ হয়") else lx("Off · tap to enable folder auto-sync", "বন্ধ · চালু করতে ট্যাপ করুন"), toggle = true, checked = cloudAutoSync, onClick = {
                        cloudAutoSync = !cloudAutoSync
                        CloudSyncHelper.setAutoSync(context, cloudAutoSync)
                    })
                    SettingRow(Icons.Filled.CloudSync, Palette[6], lx("Sync notes & recordings now", "নোট ও রেকর্ডিং এখনই সিঙ্ক করুন"), CloudSyncHelper.lastSyncLabel(context), onClick = { activity.syncNotesAndRecordingsNow() })
                    SettingRow(Icons.Filled.Key, Palette[5], lx("Backup password", "ব্যাকআপ পাসওয়ার্ড"), if (activity.backupPasswordSet()) lx("On · encrypted (AES-256-GCM)", "চালু · AES-256 এনক্রিপ্টেড") else lx("Off · plain JSON", "বন্ধ · সাধারণ JSON"), onClick = { showBackupPassword = true })
                    SettingRow(Icons.Filled.RuleFolder, Palette[4], lx("Restore parts of a backup", "আংশিক ব্যাকআপ রিস্টোর"), lx("Pick SIP, speed dials, blocked or settings", "SIP, স্পিড ডায়াল, ব্লকড বা সেটিংস বাছাই করুন"), onClick = { showRestoreParts = true })
                    SettingRow(Icons.Filled.CloudUpload, Palette[1], lx("Save a backup now", "এখনই ব্যাকআপ সেভ করুন"), lx("Drive, Dropbox or phone storage", "ড্রাইভ, ড্রপবক্স বা ফোন স্টোরেজ"), onClick = { activity.exportBackupToCloud() })
                    SettingRow(Icons.Filled.Save, Palette[6], lx("Backup to phone storage", "ফোন স্টোরেজে ব্যাকআপ"), lx("Downloads/CallerX · JSON file", "Downloads/CallerX · JSON ফাইল"), onClick = { activity.backupToPhoneStorage() })
                    SettingRow(Icons.Filled.CloudDownload, Palette[7], lx("Restore from newest backup", "নতুন ব্যাকআপ থেকে রিস্টোর"), activity.lastBackupLabel(), onClick = { activity.restoreFromBackup() })
                }

                /* ---------- Appearance ---------- */
                "appearance" -> if (!rowVisible("appearance")) { } else {
                    SettingRow(Icons.Filled.Translate, Palette[0], lx("Language / ভাষা", "ভাষা / Language"), if (CallerXLang.bangla) "বাংলা (Bangla)" else "English", onClick = {
                        CallerXLang.set(context, !CallerXLang.bangla); activity.resumeTick++
                    })
                    SettingRow(Icons.Filled.Palette, Palette[4], lx("Theme color", "থিম রঙ"), lx("Accent applies to the whole app", "পুরো অ্যাপের রঙ পরিবর্তন করুন"), onClick = onTheme)
                    SettingRow(Icons.Filled.DarkMode, Palette[5], lx("Dark mode", "ডার্ক মোড"), if (dark) lx("On · dark colours everywhere", "চালু · সর্বত্র ডার্ক থিম") else lx("Off · light colours everywhere", "বন্ধ · সর্বত্র লাইট থিম"), onClick = { onDark(!dark) })
                    SettingRow(Icons.Filled.Contrast, Palette[8], lx("AMOLED black", "AMOLED কালো"), if (amoled) lx("On · pure black background", "চালু · খাঁটি কালো ব্যাকগ্রাউন্ড") else lx("Off · dark grey background", "বন্ধ · গাঢ় ধূসর ব্যাকগ্রাউন্ড"), onClick = { onAmoled(!amoled) })
                    SettingRow(Icons.Filled.FormatSize, Palette[1], lx("Text size", "লেখার আকার"), when { fontScale < 0.95f -> lx("Small (85%)", "ছোট (৮৫%)"); fontScale > 1.25f -> lx("Extra large (130%)", "খুব বড় (১৩০%)"); fontScale > 1.05f -> lx("Large (115%)", "বড় (১১৫%)"); else -> lx("Default (100%)", "স্বাভাবিক (১০০%)") }, onClick = { showFontSize = true })
                }

                /* ---------- App lock & call alerts ---------- */
                "lock" -> if (!rowVisible("lock")) { } else {
                    SettingRow(Icons.Filled.Lock, Palette[5], lx("App lock (PIN)", "অ্যাপ লক (পিন)"), if (pinDraft.isBlank()) lx("Off · lock with 4-digit PIN", "বন্ধ · ৪-অঙ্কের পিন দিন") else lx("On · PIN required on open", "চালু · অ্যাপ খুলতে পিন লাগবে"), onClick = { showPinDialog = true })
                    SettingRow(Icons.Filled.Fingerprint, Palette[1], lx("Biometric / Fingerprint unlock", "ফিঙ্গারপ্রিন্ট আনলক"), if (!activity.canUseBiometric()) lx("No biometric hardware enrolled", "ডিভাইসে বায়োমেট্রিক সেট করা নেই") else if (bioLock) lx("On · unlock with fingerprint / face", "চালু · ফিঙ্গারপ্রিন্ট দিয়ে আনলক হবে") else lx("Off · use PIN only", "বন্ধ · শুধু পিন ব্যবহার হবে"), onClick = {
                        if (pinDraft.isBlank()) {
                            activity.errorMessage = lx("Set a 4-digit PIN first before enabling biometric lock.", "বায়োমেট্রিক চালুর আগে একটি ৪-অঙ্কের পিন সেট করুন।")
                        } else if (activity.canUseBiometric()) {
                            bioLock = !bioLock; prefs.edit().putBoolean("setting:biometricLock", bioLock).apply()
                        }
                    })
                    SettingRow(Icons.Filled.Pin, Palette[0], lx("Skip app PIN during calls", "কলের সময় পিন এড়ান"), if (activity.pinSkipDuringCall()) lx("On · incoming calls appear immediately", "চালু · কল আসলে পিন ছাড়াই দেখাবে") else lx("Off · PIN covers calls too", "বন্ধ · কলে পিন লাগবে"), onClick = {
                        prefs.edit().putBoolean("setting:pinSkipCall", !activity.pinSkipDuringCall()).apply(); activity.resumeTick++
                    })
                    SettingRow(Icons.Filled.LockOpen, Palette[3], lx("Show calls over lock screen", "লক স্ক্রিনে কল দেখান"), if (activity.callOverLockEnabled()) lx("On · ringing call appears on lock screen", "চালু · লক থাকা অবস্থায়ও কল স্ক্রিন দেখাবে") else lx("Off · notification only", "বন্ধ · শুধু নোটিফিকেশন দেখাবে"), onClick = {
                        prefs.edit().putBoolean("setting:callOverLock", !activity.callOverLockEnabled()).apply(); activity.resumeTick++
                    })
                    SettingRow(Icons.Filled.NotificationsActive, Palette[2], lx("Full-screen call alerts", "ফুল-স্ক্রিন কল অ্যালার্ট"), if (activity.fullScreenCallAlertsAllowed()) lx("Allowed · instant call screen", "অনুমতি আছে · সাথে সাথে কল স্ক্রিন আসবে") else lx("Blocked · tap to allow", "বন্ধ আছে · চালু করতে ট্যাপ করুন"), onClick = {
                        activity.openFullScreenAlertSettings()
                    })
                    SettingRow(Icons.Filled.Notifications, Palette[4], lx("Notification settings", "নোটিফিকেশন সেটিংস"), lx("Call, missed-call & backup alerts", "কল, মিসড কল ও ব্যাকআপ অ্যালার্ট"), onClick = { activity.openNotificationSettings() })
                }

                /* ---------- Dialer & permissions ---------- */
                "dialer" -> if (!rowVisible("dialer")) { } else {
                    SettingRow(Icons.Filled.Phone, Palette[1], lx("Default dialer", "ডিফল্ট ডায়ালার"), if (activity.isDefaultDialer()) lx("CallerX is the default dialer", "CallerX ডিফল্ট ডায়ালার হিসেবে সেট করা") else lx("Not set · tap to choose CallerX", "সেট নেই · CallerX বেছে নিতে ট্যাপ করুন"), onClick = {
                        activity.requestDefaultDialer()
                    })
                    SettingRow(Icons.Filled.CheckCircle, Palette[0], lx("Android permissions", "অ্যান্ড্রয়েড অনুমতি"), lx("Default dialer, phone, contacts & SMS", "ডিফল্ট ডায়ালার, ফোন, কন্টাক্ট ও SMS"), onClick = onDialer)
                    /* Issue #66: "SIP calls work, SIM calls do not" — one tap shows exactly which
                       Android requirement is missing instead of guessing. */
                    SettingRow(Icons.Filled.PhoneInTalk, Palette[6], lx("SIM call check", "সিম কল পরীক্ষা"), if (activity.isDefaultDialer()) lx("Diagnose SIM calling (dialer role, permissions, SIMs)", "সিম কলের সমস্যা দেখুন (ডায়ালার, অনুমতি, সিম)") else lx("SIM calls need the default-dialer role — tap to check", "সিম কলের জন্য ডিফল্ট ডায়ালার দরকার — দেখতে ট্যাপ করুন"), onClick = {
                        activity.errorMessage = activity.simCallDiagnostics()
                    })
                    SettingRow(Icons.Filled.FlashOn, Palette[3], lx("Power mode (battery)", "পাওয়ার মোড (ব্যাটারি)"), lx("Unrestricted · best for background SIP", "আনরেস্ট্রিক্টেড · ব্যাকগ্রাউন্ড SIP-এর জন্য সেরা"), onClick = onPower)
                    SettingRow(Icons.Filled.RocketLaunch, Palette[4], lx("Allow autostart", "অটোস্টার্ট চালু করুন"), lx("Xiaomi / Oppo / Vivo / Realme startup settings", "Xiaomi / Oppo / Vivo অটোস্টার্ট সেটিংস"), onClick = {
                        activity.openAutostartSettings()
                    })
                    SettingRow(Icons.Filled.BatteryFull, Palette[1], lx("Battery optimization", "ব্যাটারি অপ্টিমাইজেশন"), if (activity.batteryOptimizationIgnored()) lx("CallerX is exempt · SIP stays online", "ছাড় দেওয়া আছে · SIP সচল থাকবে") else lx("May sleep in background · tap to exempt", "ব্যাকগ্রাউন্ডে বন্ধ হতে পারে · ছাড় দিন"), onClick = {
                        activity.requestIgnoreBatteryOptimization()
                    })
                }

                /* ---------- App updates & support ---------- */
                "updates" -> if (!rowVisible("updates")) { } else {
                    val upd = activity.updateInfo
                    SettingRow(Icons.Filled.SystemUpdate, Palette[0], lx("App updates", "অ্যাপ আপডেট"), when {
                        activity.updateDownloading -> "${lx("Downloading…", "ডাউনলোড হচ্ছে…")} ${(activity.updateProgress * 100).toInt()}%"
                        activity.updateBusy -> lx("Checking for updates…", "আপডেট খোঁজা হচ্ছে…")
                        upd != null && activity.updateReadyApk.isNotBlank() ->
                            "v${upd.version} ${lx("downloaded · tap to install", "ডাউনলোড হয়েছে · ইনস্টল করতে ট্যাপ")}"
                        upd != null -> "v${upd.version} ${lx("available · tap to update", "পাওয়া গেছে · আপডেট করতে ট্যাপ করুন")}"
                        activity.updateDiag.isNotBlank() ->
                            "v${activity.installedVersion()} · ${lx("check blocked", "যাচাই ব্যর্থ")}: ${activity.updateDiag}"
                        else -> "v${activity.installedVersion()} · ${lx("tap to check for updates", "আপডেট খুঁজতে ট্যাপ করুন")}"
                    }, onClick = {
                        if (activity.updateInfo != null) activity.showUpdateDialog = true else activity.checkForUpdates(manual = true)
                    })
                    SettingRow(Icons.Filled.WifiTethering, Palette[1], lx("Check for updates automatically", "স্বয়ংক্রিয় আপডেট যাচাই"), if (activity.autoUpdateEnabled()) lx("On · checks and downloads in the background", "চালু · নিজে থেকেই যাচাই ও ডাউনলোড করে") else lx("Off · manual only", "বন্ধ · শুধু ম্যানুয়াল"), onClick = {
                        activity.setAutoUpdate(!activity.autoUpdateEnabled())
                    })
                    SettingRow(Icons.Filled.Troubleshoot, Palette[6], lx("Audio diagnostics", "অডিও ডায়াগনস্টিকস"), lx("Speaker / USB-C / Bluetooth devices report", "স্পিকার / USB-C / ব্লুটুথ ডিভাইস রিপোর্ট"), onClick = { showAudioDiag = true })
                    SettingRow(Icons.Filled.BugReport, Palette[2], lx("Crash log", "ক্র্যাশ লগ"), if (activity.hasCrashLog()) lx("Error recorded · tap to share log", "ত্রুটি রেকর্ড হয়েছে · শেয়ার করতে ট্যাপ করুন") else lx("No error recorded", "কোনো ত্রুটি পাওয়া যায়নি"), onClick = { activity.shareCrashLog() })
                }

                else -> { }
            }
        }
    }
}

/* ---------------------------------------------------------------------------------------
   Settings search (roadmap 3ক #1).
   Every row of the 11 group pages is listed here with the words people actually type
   (English + বাংলা, plus a few synonyms), so "ring", "bh", "sip" or "taka" finds the row
   even when the exact menu title is not remembered. The list is plain data and the matcher is
   a pure function, so `SettingsSearchTest` (JVM) checks it without a device.
   --------------------------------------------------------------------------------------- */
internal data class SettingsEntry(
    val groupId: String,
    val titleEn: String,
    val titleBn: String = "",
    val keys: String = ""
) {
    fun haystack(): String = (titleEn + " " + titleBn + " " + keys).lowercase()
}

internal val SettingsIndex: List<SettingsEntry> = listOf(
    /* ---- SIP account & PBX ---- */
    SettingsEntry("sip", "SIP account (register / login)", "SIP অ্যাকাউন্ট", "account sip register login username password server domain pbx"),
    SettingsEntry("sip", "Office extensions (BLF)", "অফিস এক্সটেনশন স্ট্যাটাস", "blf presence extension monitor colleague"),
    SettingsEntry("sip", "PBX feature codes", "PBX ফিচার কোড", "park pickup code star"),
    SettingsEntry("sip", "Call forwarding", "কল ফরওয়ার্ডিং", "forward divert busy no answer unconditional"),
    SettingsEntry("sip", "Live SIP logs", "লাইভ SIP লগ", "log debug invite register error trace"),
    SettingsEntry("sip", "SIP registration log", "SIP রেজিস্ট্রেশন লগ", "register history status"),
    SettingsEntry("sip", "Server latency (ping)", "সার্ভার লেটেন্সি", "ping latency delay speed network test"),
    SettingsEntry("sip", "Re-register all accounts", "সব অ্যাকাউন্ট রি-রেজিস্টার", "refresh reconnect registering stuck offline"),
    /* ---- Calling & SIM ---- */
    SettingsEntry("calls", "Default call route", "ডিফল্ট কল রুট", "route default sip sim line calling"),
    SettingsEntry("calls", "Smart call routing rules", "স্মার্ট কল রাউটিং নিয়ম", "rule prefix range routing regex office"),
    SettingsEntry("calls", "Smart features", "স্মার্ট ফিচার", "low balance alert announce caller voice auto answer recording backup drive quality mos history"),
    SettingsEntry("calls", "Call analytics & usage", "কল অ্যানালিটিক্স", "analytics stats usage report graph minutes"),
    SettingsEntry("calls", "Monthly minute budget & cost", "মাসিক মিনিট বাজেট", "budget limit cost taka টাকা rate money bill charge"),
    SettingsEntry("calls", "Ask before each call", "কলের আগে জিজ্ঞাসা", "ask choose sheet picker every call"),
    SettingsEntry("calls", "SIM 1", "", "sim card slot one show hide"),
    SettingsEntry("calls", "SIM 2", "", "sim card slot two show hide dual"),
    SettingsEntry("calls", "Speed dial", "স্পিড ডায়াল", "speed dial quick key hold 1-9 favourite"),
    SettingsEntry("calls", "Voicemail number", "ভয়েসমেইল নম্বর", "voicemail inbox missed message number"),
    SettingsEntry("calls", "Call voicemail over SIP", "SIP দিয়ে ভয়েসমেইল", "voicemail sip line sim"),
    SettingsEntry("calls", "Call waiting", "কল ওয়েটিং", "waiting second call busy hold"),
    SettingsEntry("calls", "Time format in call history", "কল ইতিহাসে সময়ের ফরম্যাট", "time clock 24 hour am pm format"),
    /* ---- Audio & codec ---- */
    SettingsEntry("audio", "Voice clarity & noise control", "ভয়েস ক্লিয়ারিটি", "noise echo cancel clarity voice quality"),
    SettingsEntry("audio", "Ringtone", "রিংটোন", "ring ringtone sound tone music"),
    SettingsEntry("audio", "Incoming vibration", "কল আসার ভাইব্রেশন", "vibrate vibration buzz haptic"),
    SettingsEntry("audio", "Keypad tones", "কীপ্যাড টোন", "dtmf tone beep keypad sound dial"),
    SettingsEntry("audio", "Louder ringtone", "উচ্চ শব্দে রিংটোন", "volume loud ring boost"),
    SettingsEntry("audio", "Auto-repair call audio", "কল অডিও স্বয়ংক্রিয় মেরামত", "audio one way hear mute network repair auto"),
    SettingsEntry("audio", "Silent during active call", "কলের মাঝে নীরব", "silent quiet during call"),
    SettingsEntry("audio", "Quiet hours", "কোয়ায়েট আওয়ার", "quiet hours dnd do not disturb night sleep silent"),
    SettingsEntry("audio", "Allow Favorites during Quiet Hours", "কোয়ায়েট আওয়ারে প্রিয় কন্টাক্ট", "favorite star exception quiet hours"),
    SettingsEntry("audio", "Flip phone face-down to silence", "ফোন উল্টালে রিং বন্ধ", "flip silence mute face down"),
    SettingsEntry("audio", "Adaptive audio (weak network)", "অ্যাডাপ্টিভ অডিও", "adaptive bitrate low bandwidth weak network"),
    SettingsEntry("audio", "Audio codecs & bandwidth", "অডিও কোডেক", "codec opus pcmu bandwidth audio"),
    SettingsEntry("audio", "Audio diagnostics", "অডিও ডায়াগনস্টিকস", "diagnostics speaker usb bluetooth device debug"),
    SettingsEntry("audio", "Move audio to a new headset automatically", "নতুন হেডসেটে অডিও", "headset plug usb bluetooth audio route switch auto"),
    /* ---- Security & privacy ---- */
    SettingsEntry("security", "Encrypted SIP transport (TLS)", "এনক্রিপ্টেড SIP (TLS)", "tls ssl 5061 secure encryption transport"),
    SettingsEntry("security", "Encrypt call audio (SRTP)", "কল অডিও এনক্রিপশন", "srtp encryption media secure rtp"),
    SettingsEntry("security", "Blocked numbers", "ব্লকড নম্বর", "block blacklist spam"),
    SettingsEntry("security", "Block before ringing", "রিং হওয়ার আগেই ব্লক", "screening role screen before ring spam"),
    SettingsEntry("security", "Block unknown callers", "অজানা কলার ব্লক", "unknown caller block strangers"),
    SettingsEntry("security", "Export blocked list", "ব্লক তালিকা এক্সপোর্ট", "export share text file block"),
    SettingsEntry("security", "Import blocked list", "ব্লক তালিকা ইম্পোর্ট", "import wildcard block file"),
    /* ---- Missed calls & voicemail ---- */
    SettingsEntry("missed", "Auto-SMS on missed call", "মিসড কলে অটো-SMS", "auto sms missed call reply message"),
    SettingsEntry("missed", "Auto-reply text", "অটো-রিপ্লাই বার্তা", "reply text template message"),
    SettingsEntry("missed", "Voicemail", "ভয়েসমেইল", "voicemail number message"),
    /* ---- Recording & quality ---- */
    SettingsEntry("recordings", "Auto call recording", "অটো কল রেকর্ডিং", "record recording auto voice"),
    SettingsEntry("recordings", "Saved recordings", "সংরক্ষিত রেকর্ডিং", "recording files listen delete storage"),
    SettingsEntry("recordings", "Call quality report", "কল মান রিপোর্ট", "quality mos report audio score"),
    /* ---- Backup & restore ---- */
    SettingsEntry("backup", "Profile", "প্রোফাইল", "profile name photo avatar about"),
    SettingsEntry("backup", "Auto backup folder", "অটো ব্যাকআপ ফোল্ডার", "backup folder cloud sync google drive"),
    SettingsEntry("backup", "Backup password", "ব্যাকআপ পাসওয়ার্ড", "password encrypt backup"),
    SettingsEntry("backup", "Restore parts", "রিস্টোর অংশ", "restore parts choose sip contacts settings"),
    SettingsEntry("backup", "Save backup now", "এখনই ব্যাকআপ", "save export json backup now"),
    SettingsEntry("backup", "Restore backup", "ব্যাকআপ রিস্টোর", "restore import json"),
    /* ---- Appearance ---- */
    SettingsEntry("appearance", "Theme colour", "থিম রঙ", "theme color colour accent palette white"),
    SettingsEntry("appearance", "Dark mode", "ডার্ক মোড", "dark light mode night theme"),
    SettingsEntry("appearance", "AMOLED black", "AMOLED কালো", "amoled black oled battery"),
    SettingsEntry("appearance", "Text size", "লেখার আকার", "font text size scale zoom"),
    SettingsEntry("appearance", "Language", "ভাষা", "language bangla english bengali"),
    /* ---- App lock & call alerts ---- */
    SettingsEntry("lock", "App lock PIN", "অ্যাপ লক পিন", "pin lock password privacy"),
    SettingsEntry("lock", "Fingerprint unlock", "ফিঙ্গারপ্রিন্ট", "biometric fingerprint face unlock"),
    SettingsEntry("lock", "Skip PIN during calls", "কলে পিন ছাড়া", "skip pin call lock"),
    SettingsEntry("lock", "Calls over lock screen", "লক স্ক্রিনে কল", "lock screen show call over"),
    SettingsEntry("lock", "Full-screen call alerts", "ফুল স্ক্রিন কল অ্যালার্ট", "full screen incoming alert notification"),
    /* ---- Dialer & permissions ---- */
    SettingsEntry("dialer", "Default dialer", "ডিফল্ট ডায়ালার", "default phone app dialer role sim call"),
    SettingsEntry("dialer", "Android permissions", "অনুমতি", "permission mic microphone contacts sms phone"),
    SettingsEntry("dialer", "SIM call check", "সিম কল পরীক্ষা", "sim call diagnose diagnostic not working fix issue phone role"),
    SettingsEntry("dialer", "Power mode", "পাওয়ার মোড", "power battery mode background"),
    SettingsEntry("dialer", "OEM autostart", "অটোস্টার্ট", "autostart xiaomi miui oppo vivo huawei boot"),
    SettingsEntry("dialer", "Battery optimisation", "ব্যাটারি অপ্টিমাইজেশন", "battery optimisation exemption doze idle"),
    /* ---- App updates & support ---- */
    SettingsEntry("updates", "App updates", "অ্যাপ আপডেট", "update version new release download"),
    SettingsEntry("updates", "Check for updates automatically", "স্বয়ংক্রিয় আপডেট", "auto update check github"),
    SettingsEntry("updates", "Crash log", "ক্র্যাশ লগ", "crash log error report share"),
    SettingsEntry("updates", "Audio diagnostics", "অডিও ডায়াগনস্টিকস", "diagnostics device debug")
)

/**
 * Rows matching [query] inside one group page. An empty query returns [entries] untouched.
 * All words of the query must appear somewhere in the row (title in English or বাংলা, keys),
 * so "sip log" finds "Live SIP logs".
 */
internal fun matchSettingsEntries(entries: List<SettingsEntry>, query: String): List<SettingsEntry> {
    val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (words.isEmpty()) return entries
    return entries.filter { e ->
        val hay = e.haystack()
        words.all { w -> hay.contains(w) }
    }
}

/** Total number of rows that a query finds across every Settings group (for the badge). */
internal fun countSettingsMatches(query: String): Int = matchSettingsEntries(SettingsIndex, query).size

/* One entry of the first Settings page (a group that opens its own short page). */
private data class SettingsGroup(val id: String, val title: String, val subtitle: String, val icon: ImageVector)

/* Search box on top of the Settings list (roadmap 3ক #1). A clear button appears as soon as
   something is typed, and [resultText] reports how many rows the whole Settings tree matched. */
@Composable
private fun SettingsSearchField(
    query: String,
    onQuery: (String) -> Unit,
    focus: FocusRequester,
    resultText: String
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                BasicTextField(
                    value = query,
                    onValueChange = onQuery,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 12.dp)
                        .focusRequester(focus),
                    decorationBox = { inner ->
                        if (query.isBlank()) {
                            Text(
                                lx("Search settings — ring, sip, block, light…", "সেটিংস খুঁজুন — ring, sip, block, light…"),
                                fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        inner()
                    }
                )
                if (query.isNotBlank()) {
                    Surface(
                        onClick = { onQuery(""); keyboard?.hide() },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Close, lx("Clear search", "সার্চ মুছুন"), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
        if (resultText.isNotBlank()) {
            Text(
                resultText,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
            )
        }
    }
}

/* Shown instead of a group page whose rows do not match the Settings search. */
@Composable
private fun SettingsNoMatch(query: String, onClear: () -> Unit, onBackToGroups: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.SearchOff, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "“$query” " + lx("is not in this group", "এই গ্রুপে নেই"),
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center
        )
        Text(
            lx("Clear the search to see every option again.", "সার্চ মুছলে সব অপশন আবার দেখা যাবে।"),
            fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp)
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(onClick = onClear, shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
                Text(
                    lx("Clear search", "সার্চ মুছুন"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                )
            }
            Surface(
                onClick = onBackToGroups, shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
            ) {
                Text(
                    lx("All groups", "সব গ্রুপ"), color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                )
            }
        }
    }
}

/* A row on the first page: icon, title, what is inside, and a chevron. */
@Composable
private fun NavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color = MaterialTheme.colorScheme.primary,
    showDivider: Boolean = true,
    /* Settings search: a group that contains matching rows gets a soft accent ring. */
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .background(if (highlight) tint.copy(alpha = 0.07f) else Color.Transparent)
            .clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(tint.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (showDivider) HorizontalDivider(Modifier.padding(start = 71.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
}

@Composable
private fun SettingRow(icon: ImageVector, tint: Color, title: String, subtitle: String, onClick: () -> Unit, onRoute: (() -> Unit)? = null, toggle: Boolean = false, checked: Boolean = false) {
    val action = onRoute ?: onClick
    Row(Modifier.fillMaxWidth().clickable { if (!toggle) action() }.padding(horizontal = 18.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(tint.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (toggle) Switch(checked = checked, onCheckedChange = { onClick() }, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
        else Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    HorizontalDivider(Modifier.padding(start = 75.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
}

@Composable
private fun BlockedScreen(activity: MainActivity, onBack: () -> Unit) {
    val blocked = activity.blockedNumbers()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(lx("Blocked numbers", "ব্লকড নম্বর"), onBack)
        if (blocked.isEmpty()) Text(lx("No blocked numbers. Block a number from its contact details page.", "কোনো ব্লকড নম্বর নেই। কন্টাক্ট পেজ থেকে নম্বর ব্লক করুন।"), Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        LazyColumn {
            items(blocked) { n ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFD64545).copy(alpha = 0.12f)), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Block, null, tint = Color(0xFFD64545), modifier = Modifier.size(17.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Text(n, Modifier.weight(1f), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                    TextButton(onClick = { activity.setBlocked(n, false) }) { Text(lx("Unblock", "আনব্লক"), fontSize = 12.sp) }
                }
                HorizontalDivider(Modifier.padding(start = 70.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            }
        }
    }
}

/* ---------- Misc screens ---------- */
@Composable
private fun TopBar(title: String, onBack: () -> Unit) { AppTopBar(title, onBack) }

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun DialerScreen(
    number: String,
    onNumber: (String) -> Unit,
    contacts: List<Person>,
    recentCalls: List<Person> = emptyList(),
    favoriteNumbers: Set<String> = emptySet(),
    availableRoutes: List<String> = emptyList(),
    sipAccountLabel: String = "",
    dark: Boolean = false,
    amoled: Boolean = false,
    onBack: () -> Unit,
    onCall: () -> Unit,
    onCallWithRoute: (String) -> Unit = { _ -> onCall() },
    onVideoCall: () -> Unit = onCall,
    onSipChat: (String, String) -> Unit = { _, _ -> },
    onOpenContacts: () -> Unit = onBack,
    onVoicemail: () -> Unit = {},
    voicemailCount: Int = 0,
    onScanQr: () -> Unit = {},
    balanceLabel: String = "",
    onRefreshBalance: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val accent = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surface
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textVar = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val keyBg = when {
        dark && amoled -> Color(0xFF12151B)
        dark -> Color(0xFF1B222D)
        else -> surfaceColor
    }
    val green = Color(0xFF1DB954)
    val greenDark = Color(0xFF159943)
    val greenSoft = Color(0xFF1DB954).copy(alpha = 0.14f)
    val greenText = if (dark) Color(0xFF4ADE80) else Color(0xFF0F8A3B)

    var selectedRoute by remember { mutableStateOf("Auto") }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onVideoCall()
        else Toast.makeText(context, lx("Camera permission is needed for SIP video calls.", "ভিডিও কলের জন্য ক্যামেরা অনুমতি প্রয়োজন।"), Toast.LENGTH_SHORT).show()
    }
    // gestures must always read the newest number, so keep it in a stable ref updated synchronously
    val latestOnNumber by rememberUpdatedState(onNumber)
    val numberRef = remember { mutableStateOf(number) }
    numberRef.value = number
    fun append(s2: String) {
        val cur = numberRef.value
        if (cur.length < 22) {
            val next = cur + s2
            numberRef.value = next
            latestOnNumber(next)
        }
    }
    fun deleteLast() {
        val t = numberRef.value
        if (t.isNotEmpty()) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val next = t.dropLast(1)
            numberRef.value = next
            latestOnNumber(next)
        }
    }
    fun clearAll() {
        if (numberRef.value.isNotEmpty()) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            numberRef.value = ""
            latestOnNumber("")
            Toast.makeText(context, lx("Cleared", "মুছে ফেলা হয়েছে"), Toast.LENGTH_SHORT).show()
        }
    }
    fun pasteNumber() {
        val raw = try { clipboard.getText()?.text.orEmpty() } catch (_: Exception) { "" }
        val token = Regex("""\+?[0-9*#][0-9*#\s\-().]{2,26}""").find(raw)?.value ?: raw
        val clean = token.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }.take(22)
        if (clean.isBlank()) Toast.makeText(context, lx("No phone number in the clipboard", "ক্লিপবোর্ডে কোনো নম্বর নেই"), Toast.LENGTH_SHORT).show()
        else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            numberRef.value = clean
            latestOnNumber(clean)
            Toast.makeText(context, "${lx("Pasted", "পেস্ট হয়েছে")}: $clean", Toast.LENGTH_SHORT).show()
        }
    }
    fun copyNumber() {
        if (numberRef.value.isBlank()) return
        try { clipboard.setText(AnnotatedString(numberRef.value)); Toast.makeText(context, "${lx("Copied", "কপি হয়েছে")}: ${numberRef.value}", Toast.LENGTH_SHORT).show() } catch (_: Exception) { }
    }
    val speedPrefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    fun speedDial(digit: String) {
        val num = speedPrefs.getString("speed:$digit", "") ?: ""
        if (num.isBlank()) {
            /* Like a normal dialer: holding 1 dials voicemail when no speed dial is stored there. */
            if (digit == "1") {
                val vm = speedPrefs.getString("setting:voicemail", "") ?: ""
                if (vm.isNotBlank()) { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onVoicemail(); return }
            }
            Toast.makeText(context, if (digit == "1") lx("No speed dial or voicemail number on 1 · set one in Settings", "১ নম্বরে স্পিড ডায়াল বা ভয়েসমেইল সেট নেই") else lx("No speed dial on $digit · set one from a recent call's ⋮ menu", "$digit নম্বরে স্পিড ডায়াল সেট করা নেই"), Toast.LENGTH_SHORT).show()
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            numberRef.value = num
            latestOnNumber(num)
            if (selectedRoute != "Auto" && selectedRoute in availableRoutes) onCallWithRoute(selectedRoute) else onCall()
        }
    }
    fun insertPlus() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val t = numberRef.value
        if (!t.startsWith("+")) {
            val next = ("+" + t).take(22)
            numberRef.value = next
            latestOnNumber(next)
        }
    }
    // DTMF tones like a real dialer (Google Dialer / Truecaller behaviour).
    // Settings → Audio can switch the keypad tones off for a silent dial pad.
    val keypadTonesOn = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:keypadTone", true) }
    val toneGenerator = remember {
        try { ToneGenerator(AudioManager.STREAM_DTMF, 70) } catch (_: Exception) { null }
    }
    DisposableEffect(toneGenerator) {
        onDispose { try { toneGenerator?.stopTone(); toneGenerator?.release() } catch (_: Exception) { } }
    }
    fun playTone(digit: String) {
        val tone = when (digit) {
            "0" -> ToneGenerator.TONE_DTMF_0
            "1" -> ToneGenerator.TONE_DTMF_1
            "2" -> ToneGenerator.TONE_DTMF_2
            "3" -> ToneGenerator.TONE_DTMF_3
            "4" -> ToneGenerator.TONE_DTMF_4
            "5" -> ToneGenerator.TONE_DTMF_5
            "6" -> ToneGenerator.TONE_DTMF_6
            "7" -> ToneGenerator.TONE_DTMF_7
            "8" -> ToneGenerator.TONE_DTMF_8
            "9" -> ToneGenerator.TONE_DTMF_9
            "*" -> ToneGenerator.TONE_DTMF_S
            "#" -> ToneGenerator.TONE_DTMF_P
            else -> -1
        }
        if (keypadTonesOn && tone >= 0) try { toneGenerator?.startTone(tone, 150) } catch (_: Exception) { }
    }

    // Real quick-access contacts (starred favorites first, then unique recent callers, then contacts; zero demo data)
    val quickContacts = remember(contacts, recentCalls, favoriteNumbers) {
        val out = mutableListOf<Person>()
        val seen = mutableSetOf<String>()
        fun addUnique(p: Person) {
            val key = canonicalDigits(p.number).ifBlank { p.number }
            if (key.isNotBlank() && seen.add(key)) out.add(p)
        }
        contacts.filter { it.number in favoriteNumbers }.forEach(::addUnique)
        recentCalls.forEach { rc -> if (out.size < 4) addUnique(rc) }
        contacts.forEach { c -> if (out.size < 4) addUnique(c) }
        out.take(4)
    }

    // Real source tag map from recent calls (e.g. "SIP", "SIM 1", "SIM 2")
    val recentSourceByNum = remember(recentCalls) {
        recentCalls.filter { it.source.isNotBlank() }
            .associate { (canonicalDigits(it.number).ifBlank { it.number }) to it.source }
    }

    // Pre-index contacts + recent calls once so per-keystroke T9 filtering never stalls the UI thread
    val searchPool = remember(contacts, recentCalls) {
        val out = mutableListOf<Triple<Person, String, List<String>>>()
        val seen = mutableSetOf<String>()
        fun add(p: Person) {
            val k = canonicalDigits(p.number).ifBlank { p.number }
            if (k.isNotBlank() && seen.add(k)) {
                out.add(Triple(p, p.name.lowercase(), listOf(digitsOnly(p.number), k, toT9(p.name), nameInitials(p.name))))
            }
        }
        contacts.forEach(::add)
        recentCalls.forEach(::add)
        out
    }

    // Live T9 & number suggestions from pre-indexed contacts + real recent calls
    val suggestions = remember(searchPool, number) {
        val q = number.trim()
        if (q.isEmpty()) emptyList()
        else {
            val lq = q.lowercase()
            val qDigits = digitsOnly(q)
            val qCanon = if (qDigits.isNotEmpty()) canonicalDigits(q) else ""
            val qAllDigits = q.all { it.isDigit() }
            val qHasLetters = q.any { it.isLetter() }
            val qT9 = if (qHasLetters) toT9(q) else ""
            val qLetters = if (qHasLetters) lq.filter { it.isLetter() } else ""
            val words = lq.split(" ", ",", ";").filter { it.isNotBlank() }
            val out = ArrayList<Person>(6)
            for ((p, lowerName, meta) in searchPool) {
                val digits = meta[0]
                val canon = meta[1]
                val nameT9 = meta[2]
                val initials = meta[3]
                val matched =
                    lowerName.contains(lq) ||
                    (words.size > 1 && words.all { lowerName.contains(it) }) ||
                    (qDigits.isNotEmpty() && (
                        digits.contains(qDigits) ||
                        (qCanon.isNotEmpty() && canon.contains(qCanon)) ||
                        (qCanon.length >= 4 && canon.endsWith(qCanon)) ||
                        (qAllDigits && q.length >= 2 && nameT9.contains(qDigits))
                    )) ||
                    (qHasLetters && (
                        (qT9.isNotEmpty() && digits.contains(qT9)) ||
                        (qLetters.length > 1 && initials.contains(qLetters))
                    ))
                if (matched) {
                    out.add(p)
                    if (out.size >= 6) break
                }
            }
            out
        }
    }
    val matchName = suggestions.firstOrNull()?.name
    val appTitle = try { context.getString(R.string.app_name) } catch (_: Exception) { "CallerX" }

    Column(
        Modifier.fillMaxSize().background(bgColor).navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        /* ---- Top strip in the app theme colour ---- */
        Box(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).statusBarsPadding()
                .height(HeaderBarHeight).padding(start = 4.dp, end = 4.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, lx("Back", "ফিরুন"), tint = MaterialTheme.colorScheme.onSurface)
            }
            /* The app's own name, centred in the strip (same wordmark as the home header). */
            Text(
                appTitle, Modifier.align(Alignment.Center).padding(horizontal = 56.dp), textAlign = TextAlign.Center,
                fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.6).sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
            if (balanceLabel.isNotBlank()) {
                HeaderBalanceChip(label = balanceLabel, onClick = onRefreshBalance)
            }
            if (voicemailCount > 0) {
                Surface(
                    onClick = onVoicemail,
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF0A33A).copy(alpha = 0.18f),
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    Row(Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Filled.Voicemail, null, tint = Color(0xFFB26A12), modifier = Modifier.size(12.dp))
                        Text("$voicemailCount", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB26A12))
                    }
                }
            }
            if (number.isNotBlank()) {
                IconButton(onClick = { openAddContact(context, number) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Filled.PersonAdd, lx("Save contact", "কন্টাক্ট সেভ"), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                }
            } else {
                IconButton(onClick = onScanQr, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Filled.QrCodeScanner, lx("Scan QR", "কিউআর স্ক্যান"), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                }
            }
            }
        }

        /* ---- Dynamic T9 & Contact Suggestion Area (100% real contacts/recents) ---- */
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = if (number.isBlank() || suggestions.isEmpty()) Alignment.Center else Alignment.TopCenter
        ) {
            if (number.isBlank()) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        lx("Dial number or T9 name", "নম্বর বা T9 নাম ডায়াল করুন"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = textVar
                    )
                    if (quickContacts.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            quickContacts.forEach { person ->
                                val col = avatarTint(person.name, accent)
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        playTone("5")
                                        onNumber(person.number)
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = surfaceColor,
                                    border = BorderStroke(1.dp, outlineColor),
                                    shadowElevation = 1.dp
                                ) {
                                    Row(
                                        Modifier.padding(start = 6.dp, end = 11.dp, top = 5.dp, bottom = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (person.photoUri.isNotBlank()) {
                                            PersonAvatar(person, person.photoUri, col, 22.dp, {})
                                        } else {
                                            Box(
                                                Modifier.size(22.dp).clip(CircleShape).background(col.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    person.initials.take(1).uppercase(),
                                                    color = col,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Text(
                                            person.name.trim().substringBefore(" "),
                                            color = textPrimary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (suggestions.isEmpty()) {
                /* Nothing to suggest: the area stays empty. The old "No matching contacts for
                   018888…" line was drawn here and overlapped the number bar. */
                Spacer(Modifier.height(1.dp))
            } else {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = surfaceColor,
                    border = BorderStroke(1.dp, outlineColor),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                        suggestions.forEachIndexed { idx, person ->
                            val col = avatarTint(person.name, accent)
                            val key = canonicalDigits(person.number).ifBlank { person.number }
                            val tag = person.source.ifBlank { recentSourceByNum[key].orEmpty() }.ifBlank {
                                if (person.number.contains("@") || digitsOnly(person.number).length in 2..5) "SIP" else ""
                            }
                            val isSipTag = tag.contains("SIP", ignoreCase = true)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        playTone("5")
                                        onNumber(person.number)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                if (person.photoUri.isNotBlank()) {
                                    PersonAvatar(person, person.photoUri, col, 38.dp, {})
                                } else {
                                    Box(
                                        Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(col.copy(alpha = 0.13f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            person.initials.take(1).uppercase(),
                                            color = col,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = highlightT9NameAnnotated(person.name, number, accent),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = highlightNumberAnnotated(person.number, number, accent),
                                        fontSize = 12.sp,
                                        color = textVar,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 1.dp)
                                    )
                                }
                                if (tag.isNotBlank()) {
                                    Box(
                                        Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (isSipTag) greenSoft else accent.copy(alpha = 0.13f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            tag,
                                            color = if (isSipTag) greenText else accent,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (idx < suggestions.lastIndex) {
                                HorizontalDivider(color = outlineColor.copy(alpha = 0.6f), thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }

        /* ---- Smart prefix routing check ---- */
        val smartRoute = remember(number, availableRoutes) {
            if (number.isBlank()) null
            else resolveSmartRoute(number, RoutingRuleStore.all(context))?.takeIf { it in availableRoutes }
        }

        /* ---- Contextual Mini Action Chips (+ Save Contact / SIP Chat / Smart route) in a fixed-height row so keypad never jumps ---- */
        Row(
            Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (number.length >= 3) {
                Surface(
                    onClick = { openAddContact(context, number) },
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
                ) {
                    Text(
                        "+ ${lx("Save Contact", "কন্টাক্ট সেভ")}",
                        color = accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    onClick = { onSipChat(number, matchName ?: number) },
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Message, null, tint = accent, modifier = Modifier.size(12.dp))
                        Text(
                            lx("SIP Chat", "SIP চ্যাট"),
                            color = accent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            } else if (selectedRoute == "Auto" && smartRoute != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.12f)
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Filled.AltRoute, null, tint = accent, modifier = Modifier.size(12.dp))
                        Text("${lx("Smart route", "স্মার্ট রুট")}: $smartRoute", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = accent, maxLines = 1)
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))

        /* ---- Number Display Bar ---- */
        NumberBar(
            number = number,
            surfaceColor = surfaceColor,
            outlineColor = outlineColor,
            textPrimary = textPrimary,
            secondaryText = textVar,
            onCopy = { copyNumber() },
            onDelete = { deleteLast() },
            onClear = { clearAll() },
            onPaste = { pasteNumber() }
        )

        /* ---- Material 3 Tactile 3x4 Keypad ---- */
        val keys = remember {
            listOf(
                "1" to "", "2" to "ABC", "3" to "DEF",
                "4" to "GHI", "5" to "JKL", "6" to "MNO",
                "7" to "PQRS", "8" to "TUV", "9" to "WXYZ",
                "*" to "", "0" to "+", "#" to ""
            )
        }
        val configuredLongPressDigits = remember(contacts) {
            buildSet {
                add("0")
                if (!speedPrefs.getString("setting:voicemail", "").isNullOrBlank()) add("1")
                ('1'..'9').forEach { d ->
                    if (!speedPrefs.getString("speed:$d", "").isNullOrBlank()) add(d.toString())
                }
            }
        }
        val handleDigitTap = remember {
            { d: String ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                playTone(d)
                append(d)
            }
        }
        val handleDigitLongPress = remember {
            { d: String ->
                if (d == "0") {
                    playTone(d)
                    insertPlus()
                } else {
                    speedDial(d)
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            keys.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { (digit, letters) ->
                        key(digit) {
                            DialKey(
                                digit = digit,
                                letters = letters,
                                keyBg = keyBg,
                                accent = accent,
                                dark = dark,
                                textPrimary = textPrimary,
                                textVar = textVar,
                                modifier = Modifier.weight(1f),
                                enableLongPress = digit in configuredLongPressDigits,
                                onDigitTap = handleDigitTap,
                                onDigitLongPress = handleDigitLongPress
                            )
                        }
                    }
                }
            }
        }

        /* ---- Call Route Selector Pills (Auto / SIP / SIM 1 / SIM 2) ---- */
        if (availableRoutes.isNotEmpty()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (listOf("Auto") + availableRoutes).forEach { routeOpt ->
                    val chosen = selectedRoute == routeOpt
                    val routeLabel = when (routeOpt) {
                        "Auto" -> lx("Auto", "অটো")
                        "SIP" -> if (sipAccountLabel.isNotBlank()) "SIP · $sipAccountLabel" else "SIP"
                        "SIM 1" -> lx("SIM 1", "সিম ১")
                        "SIM 2" -> lx("SIM 2", "সিম ২")
                        else -> routeOpt
                    }
                    Surface(
                        onClick = { selectedRoute = routeOpt },
                        shape = RoundedCornerShape(999.dp),
                        color = if (chosen) accent else surfaceColor,
                        border = BorderStroke(1.dp, if (chosen) accent else outlineColor),
                        shadowElevation = if (chosen) 3.dp else 0.dp
                    ) {
                        Text(
                            text = routeLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (chosen) Color.White else textVar,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        /* ---- Primary Call Action Row (Video + Green Call Pill + Contacts) ---- */
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = {
                    if (number.isBlank()) {
                        Toast.makeText(context, lx("Enter a number first", "আগে একটি নম্বর লিখুন"), Toast.LENGTH_SHORT).show()
                    } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        onVideoCall()
                    } else {
                        camPermLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                shape = CircleShape,
                color = surfaceColor,
                border = BorderStroke(1.dp, outlineColor),
                shadowElevation = 2.dp,
                modifier = Modifier.size(48.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Videocam, lx("Video Call", "ভিডিও কল"), tint = textVar, modifier = Modifier.size(20.dp))
                }
            }

            Box(
                Modifier
                    .width(152.dp)
                    .height(56.dp)
                    .shadow(10.dp, RoundedCornerShape(999.dp), ambientColor = green.copy(alpha = 0.34f), spotColor = green.copy(alpha = 0.34f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.linearGradient(listOf(green, greenDark)))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (number.isBlank()) Toast.makeText(context, lx("Enter a number first", "আগে একটি নম্বর লিখুন"), Toast.LENGTH_SHORT).show()
                        else if (selectedRoute != "Auto" && selectedRoute in availableRoutes) onCallWithRoute(selectedRoute)
                        else onCall()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Call, lx("Call", "কল"), tint = Color.White, modifier = Modifier.size(20.dp))
                    Text(lx("Call", "কল"), color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Surface(
                onClick = onOpenContacts,
                shape = CircleShape,
                color = surfaceColor,
                border = BorderStroke(1.dp, outlineColor),
                shadowElevation = 2.dp,
                modifier = Modifier.size(48.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.People, lx("Contacts", "কন্টাক্ট"), tint = textVar, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

private fun highlightNumberAnnotated(text: String, query: String, primary: Color): AnnotatedString {
    val q = query.trim()
    if (q.isEmpty()) return AnnotatedString(text)
    val idx = text.indexOf(q, ignoreCase = true)   // lowercase() can change the length (İ) and break substring()
    if (idx < 0 || idx + q.length > text.length) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text.substring(0, idx))
        withStyle(SpanStyle(color = primary, fontWeight = FontWeight.Bold, background = primary.copy(alpha = 0.13f))) {
            append(text.substring(idx, idx + q.length))
        }
        append(text.substring(idx + q.length))
    }
}

private fun highlightT9NameAnnotated(name: String, query: String, primary: Color): AnnotatedString {
    val q = query.trim()
    if (q.isEmpty()) return AnnotatedString(name)
    val directIdx = name.indexOf(q, ignoreCase = true)
    if (directIdx >= 0 && directIdx + q.length <= name.length) {
        return buildAnnotatedString {
            append(name.substring(0, directIdx))
            withStyle(SpanStyle(color = primary, fontWeight = FontWeight.Bold, background = primary.copy(alpha = 0.13f))) {
                append(name.substring(directIdx, directIdx + q.length))
            }
            append(name.substring(directIdx + q.length))
        }
    }
    val digits = q.filter { it.isDigit() }
    if (digits.isEmpty() || !q.all { it.isDigit() }) return AnnotatedString(name)
    val cleanDigits = StringBuilder()
    val origIndices = mutableListOf<Int>()
    name.forEachIndexed { idx, ch ->
        val d = T9_MAP[ch.lowercaseChar()]
        if (d != null) {
            cleanDigits.append(d)
            origIndices.add(idx)
        }
    }
    val matchPos = cleanDigits.toString().indexOf(digits)
    if (matchPos < 0) return AnnotatedString(name)
    val startOrig = origIndices[matchPos]
    val endOrig = origIndices[matchPos + digits.length - 1]
    return buildAnnotatedString {
        append(name.substring(0, startOrig))
        withStyle(SpanStyle(color = primary, fontWeight = FontWeight.Bold, background = primary.copy(alpha = 0.13f))) {
            append(name.substring(startOrig, endOrig + 1))
        }
        append(name.substring(endOrig + 1))
    }
}

@Composable
private fun NumberBar(
    number: String,
    surfaceColor: Color,
    outlineColor: Color,
    textPrimary: Color,
    secondaryText: Color,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    onPaste: () -> Unit
) {
    /* Flat, like the Google dialer: no outline and no shadow, so a freshly typed number does
       not look "selected"/highlighted. */
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = surfaceColor,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (number.isNotEmpty()) {
                IconAction(Icons.Filled.ContentCopy, lx("Copy", "কপি"), secondaryText, onTap = onCopy)
            } else {
                IconAction(Icons.Filled.ContentPaste, lx("Paste", "পেস্ট"), secondaryText, onTap = onPaste)
            }

            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 38.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (number.isEmpty()) lx("Enter a number", "নম্বর লিখুন") else number,
                    fontSize = when {
                        number.isEmpty() -> 13.5.sp
                        number.length > 15 -> 20.sp
                        number.length > 11 -> 24.sp
                        else -> 28.sp
                    },
                    fontWeight = if (number.isEmpty()) FontWeight.Medium else FontWeight.Bold,
                    letterSpacing = if (number.isEmpty()) 0.sp else 0.8.sp,
                    color = if (number.isEmpty()) secondaryText else textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            IconAction(
                Icons.Filled.Backspace,
                lx("Backspace", "মুছুন"),
                secondaryText,
                enabled = number.isNotEmpty(),
                onTap = onDelete,
                onLongPress = onClear
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IconAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean = true,
    onTap: () -> Unit,
    onLongPress: (() -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier.size(36.dp).clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                onClick = onTap,
                onLongClick = onLongPress
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, tint = tint.copy(alpha = if (enabled) 1f else 0.35f), modifier = Modifier.size(19.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialKey(
    digit: String,
    letters: String,
    keyBg: Color,
    accent: Color,
    dark: Boolean,
    textPrimary: Color,
    textVar: Color,
    modifier: Modifier = Modifier,
    enableLongPress: Boolean = false,
    onDigitTap: (String) -> Unit,
    onDigitLongPress: (String) -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.93f else 1f, tween(55), label = "keyScale")
    val latestTap by rememberUpdatedState(onDigitTap)
    val latestLongPress by rememberUpdatedState(onDigitLongPress)
    val activeBg = if (pressed) {
        Color(
            red = keyBg.red + (accent.red - keyBg.red) * (if (dark) 0.24f else 0.14f),
            green = keyBg.green + (accent.green - keyBg.green) * (if (dark) 0.24f else 0.14f),
            blue = keyBg.blue + (accent.blue - keyBg.blue) * (if (dark) 0.24f else 0.14f),
            alpha = 1f
        )
    } else keyBg

    val clickMod = if (enableLongPress) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = { latestTap(digit) },
            onLongClick = { latestLongPress(digit) }
        )
    } else {
        Modifier.clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = { latestTap(digit) }
        )
    }

    Box(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .then(clickMod)
    ) {
        Surface(
            shape = RoundedCornerShape(29.dp),
            color = activeBg,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    digit,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 24.sp,
                    color = textPrimary
                )
                if (letters.isNotBlank()) {
                    Text(
                        letters,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = textVar,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(activity: MainActivity, onBack: () -> Unit, onTheme: () -> Unit, onSettings: () -> Unit, onNotifications: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var name by remember { mutableStateOf(prefs.getString("profile:name", "") ?: "") }
    var mobile by remember { mutableStateOf(prefs.getString("profile:number", "") ?: "") }
    var email by remember { mutableStateOf(prefs.getString("profile:email", "") ?: "") }
    var status by remember { mutableStateOf(prefs.getString("profile:status", "Available · auto backup on") ?: "") }
    var photo by remember(activity.profileTick) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(activity.profileTick) {
        photo = withContext(Dispatchers.IO) {
            val f = File(context.filesDir, "profile_photo.jpg")
            if (f.exists()) try { android.graphics.BitmapFactory.decodeFile(f.absolutePath) } catch (_: Exception) { null } else null
        }
    }
    val primary = MaterialTheme.colorScheme.primary
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Profile & Backup", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(primary), contentAlignment = Alignment.Center) {
                val bmp = photo
                if (bmp != null) Image(bmp.asImageBitmap(), "Profile photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Text(name.ifBlank { "C" }.first().uppercaseChar().toString(), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = { activity.pickProfilePhoto() }) { Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(5.dp)); Text("Change photo", fontSize = 12.sp) }
                if (photo != null) TextButton(onClick = { activity.clearProfilePhoto() }) { Text("Remove photo", fontSize = 12.sp, color = Color(0xFFD64545)) }
            }
            Text(name.ifBlank { "Your name" }, Modifier.padding(top = 2.dp), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(mobile.ifBlank { "Mobile number not set" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(email.ifBlank { "Gmail not set" }, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.height(16.dp))
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Edit profile", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    OutlinedTextField(name, { name = it; prefs.edit().putString("profile:name", it).apply() }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Name", fontSize = 13.sp) }, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(mobile, { mobile = it; prefs.edit().putString("profile:number", it).apply() }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Mobile number", fontSize = 13.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(email, { email = it; prefs.edit().putString("profile:email", it).apply() }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Gmail / email", fontSize = 13.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(status, { status = it; prefs.edit().putString("profile:status", it).apply() }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Status", fontSize = 13.sp) }, shape = RoundedCornerShape(14.dp))
                    Text("Changes are saved automatically on this device.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
            /* Backup: Google account first (system account picker), then a plain
               file in phone storage, and a restore action for the newest copy. */
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backup", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(activity.lastBackupLabel(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(onClick = { activity.chooseGoogleBackupAccount() }, shape = RoundedCornerShape(14.dp),
                        color = primary.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudUpload, null, tint = primary, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Backup with Google account", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    activity.googleBackupAccount().ifBlank { "Pick a Google account already on this phone" },
                                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                    Surface(onClick = { activity.exportBackupToCloud() }, shape = RoundedCornerShape(14.dp),
                        color = primary.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudUpload, null, tint = primary, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Save backup to Google Drive", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Opens the phone's file picker: Drive, Dropbox or storage", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                    Surface(onClick = { activity.backupToPhoneStorage() }, shape = RoundedCornerShape(14.dp),
                        color = primary.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Save, null, tint = primary, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Backup to phone storage", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Saved in Downloads/CallerX as a read-able file", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Restores SIP accounts, blocked numbers, favourites, theme and profile from the newest backup.", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        TextButton(onClick = { activity.restoreFromBackup() }) { Text("Restore", fontSize = 12.sp, maxLines = 1, softWrap = false) }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(Modifier.fillMaxWidth()) {
                SettingRow(Icons.Filled.Settings, primary, "Notifications", "Open Android notification settings for CallerX", onClick = onNotifications)
                SettingRow(Icons.Filled.Palette, primary, "Theme", "Change the accent color of the whole app", onClick = onTheme)
                SettingRow(Icons.Filled.Settings, primary, "Settings", "Back to all settings", onClick = onSettings)
            }
        }
    }
}

/* ---------- Favorites tab: starred contacts in one place ---------- */
@Composable
private fun FavoritesTab(
    favorites: List<Person>,
    favoriteNumbers: Set<String>,
    photos: Map<String, String>,
    onOpen: (Person) -> Unit,
    onCall: (Person) -> Unit,
    onMessage: (Person) -> Unit,
    onUnstar: (Person) -> Unit,
    onBrowseContacts: () -> Unit = {}
) {
    val rows = remember(favorites) { favorites.chunked(2) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 90.dp)) {
        item { SectionTitle("FAVORITES · ${favorites.size}") }
        if (favorites.isEmpty()) {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFE0A106).copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Star, null, tint = Color(0xFFE0A106), modifier = Modifier.size(30.dp))
                    }
                    Text("No favorites yet", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 14.dp))
                    Text("Open any contact and tap Favorite to pin them here for 1-tap calling.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = onBrowseContacts, shape = RoundedCornerShape(50)) {
                        Icon(Icons.Filled.Contacts, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Browse Contacts", fontSize = 13.sp)
                    }
                }
            }
        }
        itemsIndexed(rows, key = { i, pair -> "favrow-$i-${pair.first().number}" }) { _, pair ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { p ->
                    val cardTint = avatarTint(p.name.ifBlank { p.number }, MaterialTheme.colorScheme.primary)
                    Card(
                        onClick = { onCall(p) },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Spacer(Modifier.size(26.dp))
                                PersonAvatar(p, photos[canonicalDigits(p.number)] ?: p.photoUri, cardTint, 56.dp) { onOpen(p) }
                                IconButton(onClick = { onUnstar(p) }, modifier = Modifier.size(26.dp)) {
                                    Icon(Icons.Filled.Star, "Remove favorite", tint = Color(0xFFE0A106), modifier = Modifier.size(17.dp))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(p.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(p.number, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = { onCall(p) },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF1EAA62).copy(alpha = 0.14f),
                                    modifier = Modifier.weight(1f).height(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Call, "Call ${p.name}", tint = Color(0xFF1EAA62), modifier = Modifier.size(16.dp))
                                    }
                                }
                                Surface(
                                    onClick = { onMessage(p) },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.weight(1f).height(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Filled.Message, "Message ${p.name}", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/* ---------- Call forwarding (SIP 302) ---------- */
@Composable
private fun ForwardingScreen(activity: MainActivity, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var always by remember { mutableStateOf(prefs.getString("fwd:always", "") ?: "") }
    var busy by remember { mutableStateOf(prefs.getString("fwd:busy", "") ?: "") }
    var noAnswer by remember { mutableStateOf(prefs.getString("fwd:noanswer", "") ?: "") }
    var delay by remember { mutableIntStateOf(prefs.getInt("fwd:delay", 20)) }
    fun digitsOnly(value: String) = value.filter { !it.isWhitespace() }   // number or SIP address (letters, @ and . allowed)

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Call forwarding", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(
                "Incoming SIP calls are redirected with a SIP 302 (Moved Temporarily). Your provider forwards the caller when it honours 302 — most SIP servers and PBXs do.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = always, onValueChange = { always = digitsOnly(it) }, singleLine = true,
                label = { Text("Forward all calls to") }, placeholder = { Text("e.g. 01712345678") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = busy, onValueChange = { busy = digitsOnly(it) }, singleLine = true,
                label = { Text("When busy (already on a call)") }, placeholder = { Text("Number or SIP address") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = noAnswer, onValueChange = { noAnswer = digitsOnly(it) }, singleLine = true,
                label = { Text("When unanswered") }, placeholder = { Text("Voicemail or another number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Text("Ring for ${delay}s before the no-answer rule fires", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Slider(value = delay.toFloat(), onValueChange = { delay = it.toInt() }, valueRange = 10f..60f, steps = 9)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        prefs.edit()
                            .putString("fwd:always", always.trim())
                            .putString("fwd:busy", busy.trim())
                            .putString("fwd:noanswer", noAnswer.trim())
                            .putInt("fwd:delay", delay)
                            .apply()
                        activity.resumeTick++
                        activity.errorMessage = "Forwarding saved. " + activity.forwardingSummary()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Save rules") }
                OutlinedButton(
                    onClick = {
                        always = ""; busy = ""; noAnswer = ""
                        prefs.edit().putString("fwd:always", "").putString("fwd:busy", "").putString("fwd:noanswer", "").apply()
                        activity.resumeTick++
                        activity.errorMessage = "Call forwarding is off."
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Turn off") }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Tip: if your provider ignores 302, use its own star code instead (for example *21*number# for always, *67*number# for busy). CallerX still logs the call as forwarded.",
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/* ---------- Call quality report ---------- */
@Composable
private fun CallQualityScreen(activity: MainActivity, onBack: () -> Unit) {
    val entries = remember(activity.resumeTick) { activity.qualityLog() }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Call quality", onBack)
        if (entries.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Filled.Speed, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                Text("No measurements yet", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                Text("Finish a SIP call and its RTCP statistics (jitter, loss, delay) will appear here.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                item {
                    Text("MOS is estimated from the measured delay, packet loss and jitter — it is a report, not a network probe.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                }
                itemsIndexed(entries, key = { i, e -> "q-$i-${e.ts}" }) { _, e ->
                    val tint = when { e.mos >= 4f -> Color(0xFF22A06B); e.mos >= 3.2f -> Color(0xFFD47622); else -> Color(0xFFD64545) }
                    val label = when { e.mos >= 4f -> "Excellent"; e.mos >= 3.2f -> "Fair"; else -> "Poor" }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(46.dp).clip(CircleShape).background(tint.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(String.format("%.1f", e.mos), color = tint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("MOS", color = tint, fontSize = 8.sp)
                                    }
                                }
                                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                    Text(e.name.ifBlank { e.number }, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "$label · " + try { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(e.ts)) } catch (_: Exception) { "" },
                                        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (e.srtp.isNotBlank() && e.srtp != "None") CallInfoChip(Icons.Filled.Lock, e.srtp, tint)
                            }
                            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CallInfoChip(Icons.Filled.SwapVert, "Delay ${e.rttMs.toInt()} ms", MaterialTheme.colorScheme.primary)
                                CallInfoChip(Icons.Filled.GraphicEq, "Jitter ${e.jitterMs.toInt()} ms", MaterialTheme.colorScheme.primary)
                                CallInfoChip(Icons.Filled.SignalCellularAlt, "Loss ${String.format("%.1f", e.loss)}%", if (e.loss > 3f) Color(0xFFD64545) else Color(0xFF22A06B))
                            }
                            Text("${e.downKbps.toInt()} kbps down · ${e.upKbps.toInt()} kbps up · ${e.number}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
                item {
                    TextButton(onClick = { activity.clearQualityLog() }, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) { Text("Clear measurements") }
                }
            }
        }
    }
}

/* ---------- Call recordings: play, share, delete (all inside CallerX) ---------- */
@Composable
private fun RecordingsScreen(activity: MainActivity, onBack: () -> Unit) {
    var tick by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var playing by remember { mutableStateOf<File?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var positionMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(0) }
    var speed by remember { mutableFloatStateOf(1f) }
    val allFiles = remember(tick, activity.resumeTick) { activity.recordingFiles() }
    val files = remember(allFiles, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allFiles else allFiles.filter { f ->
            val dateStr = try { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(f.lastModified())).lowercase() } catch (_: Exception) { "" }
            f.name.lowercase().contains(q) || dateStr.contains(q)
        }
    }

    fun stopPlayback() {
        try { player?.stop() } catch (_: Exception) { }
        try { player?.release() } catch (_: Exception) { }
        player = null
        playing = null
        positionMs = 0
        durationMs = 0
    }

    fun applySpeed(value: Float) {
        speed = value
        try { player?.playbackParams = android.media.PlaybackParams().setSpeed(value).setPitch(1f) } catch (_: Exception) { }
    }

    fun play(file: File) {
        stopPlayback()
        var mp: MediaPlayer? = null
        try {
            mp = MediaPlayer()
            mp.setDataSource(file.absolutePath)
            mp.prepare()
            mp.start()
            try { mp.playbackParams = android.media.PlaybackParams().setSpeed(speed).setPitch(1f) } catch (_: Exception) { }
            mp.setOnCompletionListener { stopPlayback() }
            player = mp
            playing = file
            durationMs = try { mp.duration.coerceAtLeast(0) } catch (_: Exception) { 0 }
            positionMs = 0
        } catch (e: Exception) {
            try { mp?.release() } catch (_: Exception) { }   // a corrupt file used to leak the player
            stopPlayback()
            activity.errorMessage = "Could not play this recording: ${e.message ?: "unsupported file"}"
        }
    }

    /* Live position for the seek bar (0.4 s is smooth and cheap). */
    LaunchedEffect(playing) {
        while (playing != null) {
            positionMs = try { player?.currentPosition ?: 0 } catch (_: Exception) { 0 }
            durationMs = try { player?.duration?.coerceAtLeast(0) ?: durationMs } catch (_: Exception) { durationMs }
            delay(400)
        }
    }

    DisposableEffect(Unit) { onDispose { try { player?.release() } catch (_: Exception) { } } }

    fun clock(ms: Int): String {
        val total = (ms / 1000).coerceAtLeast(0)
        return String.format("%d:%02d", total / 60, total % 60)
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(lx("Call recordings", "কল রেকর্ডিং"), onBack)
        if (allFiles.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Filled.Mic, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                Text(lx("No recordings yet", "এখনো কোনো রেকর্ডিং নেই"), fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.padding(top = 12.dp))
                Text(lx("Press Record during a call, or turn on Auto Call Recording in Settings.", "কলের সময় Record চাপুন অথবা Settings থেকে Auto Recording চালু করুন।"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
            }
        } else {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(lx("Search recordings by number or date", "নম্বর বা তারিখ দিয়ে খুঁজুন"), fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp)) }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
            )
            if (files.isEmpty()) {
                Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Filled.SearchOff, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
                    Text(lx("No matching recordings", "কোনো রেকর্ডিং পাওয়া যায়নি"), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.padding(top = 10.dp))
                    TextButton(onClick = { query = "" }) { Text(lx("Clear search", "সার্চ মুছুন")) }
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(bottom = 24.dp)) {
                items(files.size) { index ->
                    val file = files[index]
                    val isPlaying = playing?.absolutePath == file.absolutePath
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                onClick = { if (isPlaying) stopPlayback() else play(file) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, if (isPlaying) "Stop" else "Play", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                }
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(
                                    try { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(file.lastModified())) } catch (_: Exception) { file.name },
                                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text("${file.length() / 1024} KB · ${file.name}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { activity.shareRecording(file) }) { Icon(Icons.Filled.Share, "Share", modifier = Modifier.size(19.dp)) }
                            IconButton(onClick = {
                                if (isPlaying) stopPlayback()
                                if (activity.deleteRecording(file)) tick++
                            }) { Icon(Icons.Filled.Delete, "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(19.dp)) }
                        }
                        /* Seek bar + speed control, shown for the playing recording. */
                        if (isPlaying) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(clock(positionMs), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Slider(
                                    value = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f,
                                    onValueChange = { fraction ->
                                        if (durationMs > 0) {
                                            positionMs = (fraction * durationMs).toInt()
                                            try { player?.seekTo(positionMs) } catch (_: Exception) { }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                Text(clock(durationMs), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0.5f, 1f, 1.5f, 2f).forEach { value ->
                                    FilterChip(
                                        selected = speed == value,
                                        onClick = { applySpeed(value) },
                                        label = { Text(if (value == 1f) "1×" else "${value}×", fontSize = 11.sp) },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(Modifier.padding(start = 66.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                }
            }
            }
        }
    }
}

@Composable
private fun SpeedDialScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var tick by remember { mutableIntStateOf(0) }
    val accent = MaterialTheme.colorScheme.primary
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(lx("Speed dial", "স্পিড ডায়াল"), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(lx("Hold a key in the dial pad to call the number saved on it.", "ডায়ালপ্যাডে সংখ্যা চেপে ধরে সরাসরি কল করুন।"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            (1..9).forEach { digit ->
                val saved = remember(tick) { prefs.getString("speed:$digit", "") ?: "" }
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(34.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                            Text("$digit", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = accent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            if (saved.isBlank()) lx("Not set", "সেট নেই") else saved,
                            fontSize = 14.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = if (saved.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                        if (saved.isNotBlank()) {
                            TextButton(onClick = { prefs.edit().remove("speed:$digit").apply(); tick++ }) {
                                Text(lx("Remove", "মুছুন"), fontSize = 12.sp, color = Color(0xFFD64545), maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeScreen(
    selected: Int,
    onSelect: (Int) -> Unit,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    white: Boolean = false,
    onWhite: (Boolean) -> Unit = {},
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(lx("Theme color", "থিম রঙ"), onBack)
        Text(lx("The selected accent is applied to every screen, including settings and the call UI.", "নির্বাচিত রঙ সেটিংস ও কল স্ক্রিনসহ পুরো অ্যাপে ব্যবহার হবে।"), Modifier.padding(horizontal = 18.dp, vertical = 8.dp), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.padding(horizontal = 16.dp)) {
            Palette.chunked(3).forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEachIndexed { colIndex, color ->
                        val index = rowIndex * 3 + colIndex
                        Column(Modifier.clickable { onSelect(index) }.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(52.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) { if (selected == index) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(22.dp)) }
                            Text(PaletteNames[index], Modifier.padding(top = 6.dp), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            /* White theme: the whole app turns pure white (headers, lists, status-bar strip).
               It is the light counterpart of the AMOLED black option. */
            SettingRow(
                Icons.Filled.LightMode,
                Color(0xFF9AA6B2),
                lx("White theme", "সাদা থিম"),
                if (white && !dark) lx("On · every surface pure white", "চালু · সব জায়গা সাদা")
                else lx("Off · keep the soft slate tint", "বন্ধ · হালকা ধূসর আভা থাকবে"),
                toggle = true, checked = white && !dark,
                onClick = { onWhite(!(white && !dark)) }
            )
            SettingRow(Icons.Filled.DarkMode, MaterialTheme.colorScheme.primary, lx("Dark Mode", "ডার্ক মোড"), if (dark) lx("On", "চালু") else lx("Off", "বন্ধ"), toggle = true, checked = dark, onClick = { onDark(!dark) })
        }
    }
}

@Composable
private fun SectionTitle(label: String) { Text(label, Modifier.fillMaxWidth().padding(start = 20.dp, top = 16.dp, bottom = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
