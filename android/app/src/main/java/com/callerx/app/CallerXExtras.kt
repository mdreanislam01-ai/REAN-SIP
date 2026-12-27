package com.callerx.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.documentfile.provider.DocumentFile
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/* ---------- 1. Bilingual UI helper (English / Bangla) ---------- */
object CallerXLang {
    var bangla by mutableStateOf(false)

    fun load(context: Context) {
        bangla = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("setting:lang", "en") == "bn"
    }

    fun set(context: Context, isBangla: Boolean) {
        bangla = isBangla
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            .edit().putString("setting:lang", if (isBangla) "bn" else "en").apply()
    }
}

fun lx(en: String, bn: String): String = if (CallerXLang.bangla) bn else en

/* ---------- 2. Call Notes Store ---------- */
data class CallNote(val id: String, val key: String, val number: String, val name: String, val text: String, val ts: Long)

object CallNotesStore {
    private const val PREF_KEY = "notes:list"

    fun all(context: Context): List<CallNote> {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString(PREF_KEY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                CallNote(
                    id = o.optString("id"),
                    key = o.optString("key"),
                    number = o.optString("number"),
                    name = o.optString("name"),
                    text = o.optString("text"),
                    ts = o.optLong("ts")
                )
            }.sortedByDescending { it.ts }
        } catch (_: Exception) { emptyList() }
    }

    fun forNumber(context: Context, number: String): List<CallNote> {
        val k = canonicalDigits(number).ifBlank { number.trim() }
        if (k.isBlank()) return emptyList()
        return all(context).filter { it.key == k }
    }

    fun latestText(context: Context, number: String): String = forNumber(context, number).firstOrNull()?.text.orEmpty()

    fun add(context: Context, number: String, name: String, text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        val k = canonicalDigits(number).ifBlank { number.trim() }
        val existing = all(context).toMutableList()
        existing.add(
            0,
            CallNote(
                id = "${System.currentTimeMillis()}-${(100..999).random()}",
                key = k,
                number = number.trim(),
                name = name.ifBlank { number.trim() },
                text = clean,
                ts = System.currentTimeMillis()
            )
        )
        save(context, existing.take(250))
    }

    fun delete(context: Context, id: String) {
        save(context, all(context).filterNot { it.id == id })
    }

    private fun save(context: Context, list: List<CallNote>) {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id); put("key", n.key); put("number", n.number)
                put("name", n.name); put("text", n.text); put("ts", n.ts)
            })
        }
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString(PREF_KEY, arr.toString()).apply()
    }
}

/* ---------- 3. Scheduled Callback Reminders ---------- */
data class CallReminder(val id: Int, val number: String, val name: String, val note: String, val triggerAtMs: Long)

object ReminderStore {
    private const val PREF_KEY = "reminders:list"

    fun all(context: Context): List<CallReminder> {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString(PREF_KEY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        val now = System.currentTimeMillis()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                CallReminder(
                    id = o.optInt("id"),
                    number = o.optString("number"),
                    name = o.optString("name"),
                    note = o.optString("note"),
                    triggerAtMs = o.optLong("triggerAtMs")
                )
            }.filter { it.triggerAtMs > now - 60_000L }.sortedBy { it.triggerAtMs }
        } catch (_: Exception) { emptyList() }
    }

    fun forNumber(context: Context, number: String): List<CallReminder> {
        val k = canonicalDigits(number).ifBlank { number.trim() }
        return all(context).filter { canonicalDigits(it.number).ifBlank { it.number.trim() } == k }
    }

    fun schedule(context: Context, number: String, name: String, note: String, triggerAtMs: Long): CallReminder {
        val id = ((System.currentTimeMillis() / 1000L) % 100000L).toInt() + (1..999).random()
        val item = CallReminder(id, number.trim(), name.ifBlank { number.trim() }, note.trim(), triggerAtMs)
        val list = (all(context) + item).sortedBy { it.triggerAtMs }.take(50)
        save(context, list)
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(context, item)
        if (am != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
                } else {
                    am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
                }
            } catch (_: Exception) {
                try { am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) } catch (_: Exception) { }
            }
        }
        return item
    }

    fun cancel(context: Context, id: Int) {
        val existing = all(context).firstOrNull { it.id == id }
        save(context, all(context).filterNot { it.id == id })
        if (existing != null) {
            try {
                context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context, existing))
            } catch (_: Exception) { }
        }
    }

    /** Alarms are wiped by a reboot / app update: schedule every saved reminder again. */
    fun rearmAll(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        all(context).filter { it.triggerAtMs > now }.forEach { r ->
            try { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, r.triggerAtMs, pendingIntent(context, r)) } catch (_: Throwable) { }
        }
    }

    private fun pendingIntent(context: Context, r: CallReminder): PendingIntent {
        val intent = Intent(context, CallerXReminderReceiver::class.java).apply {
            putExtra("id", r.id)
            putExtra("number", r.number)
            putExtra("name", r.name)
            putExtra("note", r.note)
        }
        return PendingIntent.getBroadcast(
            context, r.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun save(context: Context, list: List<CallReminder>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id); put("number", r.number); put("name", r.name)
                put("note", r.note); put("triggerAtMs", r.triggerAtMs)
            })
        }
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString(PREF_KEY, arr.toString()).apply()
    }
}

class CallerXReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("id", 7001)
        val number = intent.getStringExtra("number").orEmpty()
        val name = intent.getStringExtra("name").orEmpty().ifBlank { number }
        val note = intent.getStringExtra("note").orEmpty()
        if (number.isBlank()) return
        ReminderStore.cancel(context, id)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val chId = "callerx_reminders"
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(chId, "Callback Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Scheduled reminders to call someone back"
                }
            )
        }
        val callIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("callerx_reminder_call", number)
            putExtra("callerx_reminder_name", name)
        }
        val callPi = PendingIntent.getActivity(
            context, id + 50000, callIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, chId)
            .setSmallIcon(android.R.drawable.sym_call_outgoing)
            .setContentTitle(lx("Callback reminder: $name", "কল রিমাইন্ডার: $name"))
            .setContentText(if (note.isNotBlank()) "$number · $note" else number)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(callPi)
            .addAction(android.R.drawable.sym_call_outgoing, lx("Call now", "কল করুন"), callPi)
            .build()
        try { nm.notify(71000 + (id % 9000), notif) } catch (_: Exception) { }
    }
}

/* ---------- 4. Smart Prefix Routing Rules ---------- */
data class RoutingRule(val id: String, val pattern: String, val route: String)

fun resolveSmartRoute(number: String, rules: List<RoutingRule>): String? {
    val clean = number.trim().replace(" ", "").replace("-", "")
    if (clean.isBlank()) return null
    for (rule in rules) {
        val p = rule.pattern.trim().replace(" ", "")
        if (p.isBlank()) continue
        if (p.contains("-")) {
            val parts = p.split("-", limit = 2)
            val lo = parts[0].toLongOrNull()
            val hi = parts[1].toLongOrNull()
            val numVal = clean.toLongOrNull()
            if (lo != null && hi != null && numVal != null && numVal in minOf(lo, hi)..maxOf(lo, hi)) {
                return rule.route
            }
        }
        if (p.endsWith("*")) {
            val prefix = p.dropLast(1)
            if (clean.startsWith(prefix, ignoreCase = true)) return rule.route
        } else if (clean.startsWith(p, ignoreCase = true) || clean.equals(p, ignoreCase = true)) {
            return rule.route
        }
    }
    return null
}

object RoutingRuleStore {
    private const val PREF_KEY = "routing:rules"

    fun all(context: Context): List<RoutingRule> {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString(PREF_KEY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val pat = o.optString("pattern")
                val route = o.optString("route")
                if (pat.isBlank() || route.isBlank()) null
                else RoutingRule(o.optString("id"), pat, route)
            }
        } catch (_: Exception) { emptyList() }
    }

    fun add(context: Context, pattern: String, route: String) {
        val p = pattern.trim()
        if (p.isBlank()) return
        val list = all(context).toMutableList()
        list.add(RoutingRule("${System.currentTimeMillis()}-${(10..99).random()}", p, route))
        save(context, list)
    }

    fun delete(context: Context, id: String) {
        save(context, all(context).filterNot { it.id == id })
    }

    private fun save(context: Context, list: List<RoutingRule>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply { put("id", r.id); put("pattern", r.pattern); put("route", r.route) })
        }
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString(PREF_KEY, arr.toString()).apply()
    }
}

/* ---------- 5. Call Analytics (pure helper + 7-day chart) ---------- */
data class DayCallStat(val label: String, val sipCalls: Int, val simCalls: Int, val totalMinutes: Int)

data class CallAnalytics(
    val totalCalls: Int,
    val sipCalls: Int,
    val simCalls: Int,
    val missedCalls: Int,
    val sipMinutes: Int,
    val simMinutes: Int,
    val days: List<DayCallStat>
)

fun computeCallAnalytics(recents: List<Person>, nowMs: Long = System.currentTimeMillis()): CallAnalytics {
    val sipList = recents.filter { it.source.contains("SIP", ignoreCase = true) }
    val simList = recents.filter { !it.source.contains("SIP", ignoreCase = true) }
    val missed = recents.count { it.callType == 3 } // CallLog.Calls.MISSED_TYPE
    val sipMin = (sipList.sumOf { it.dur } / 60L).toInt()
    val simMin = (simList.sumOf { it.dur } / 60L).toInt()
    val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val dayStats = (6 downTo 0).map { daysAgo ->
        val dayStart = cal.timeInMillis - daysAgo * 86_400_000L
        val dayEnd = dayStart + 86_400_000L
        val items = recents.filter { it.ts in dayStart until dayEnd }
        val s = items.count { it.source.contains("SIP", ignoreCase = true) }
        val m = items.count { !it.source.contains("SIP", ignoreCase = true) }
        val mins = (items.sumOf { it.dur } / 60L).toInt()
        DayCallStat(dayFmt.format(Date(dayStart)), s, m, mins)
    }
    return CallAnalytics(recents.size, sipList.size, simList.size, missed, sipMin, simMin, dayStats)
}

/* ---------- 6. Quick SMS Templates ---------- */
object QuickSmsStore {
    private const val PREF_KEY = "quick_sms:custom"
    private val defaultsEn = listOf(
        "I'm in a call right now, I'll call you back shortly.",
        "Can't talk right now. Please send me a text.",
        "In a meeting — will reach out soon.",
        "On my way, talk soon!"
    )
    private val defaultsBn = listOf(
        "আমি এখন ব্যস্ত আছি, একটু পরে কল দেব।",
        "এখন কথা বলতে পারছি না, অনুগ্রহ করে মেসেজ করুন।",
        "মিটিংয়ে আছি — শেষ হলেই কল করব।"
    )

    fun all(context: Context): List<String> {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString(PREF_KEY, "") ?: ""
        val custom = try {
            if (raw.isBlank()) emptyList()
            else JSONArray(raw).let { a -> (0 until a.length()).map { a.optString(it) }.filter { it.isNotBlank() } }
        } catch (_: Exception) { emptyList() }
        return (custom + if (CallerXLang.bangla) defaultsBn + defaultsEn.take(2) else defaultsEn + defaultsBn.take(1)).distinct()
    }

    fun addCustom(context: Context, msg: String) {
        val clean = msg.trim()
        if (clean.isBlank()) return
        val prefs = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
        val raw = prefs.getString(PREF_KEY, "") ?: ""
        val list = try {
            if (raw.isBlank()) mutableListOf()
            else JSONArray(raw).let { a -> (0 until a.length()).map { a.optString(it) }.filter { it.isNotBlank() }.toMutableList() }
        } catch (_: Exception) { mutableListOf() }
        list.add(0, clean)
        prefs.edit().putString(PREF_KEY, JSONArray(list.distinct().take(8)).toString()).apply()
    }
}

/* ---------- 7. Flip-to-Silence Accelerometer Detector ---------- */
object FlipToSilenceDetector {
    private var manager: SensorManager? = null
    private var listener: SensorEventListener? = null
    private var wasFaceUp = false

    fun start(context: Context, onFlip: () -> Unit) {
        stop()
        val enabled = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:flipToSilence", true)
        if (!enabled) return
        val sm = context.getSystemService(SensorManager::class.java) ?: return
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        wasFaceUp = false
        val l = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val z = event.values.getOrNull(2) ?: return
                if (z > 4.5f) wasFaceUp = true
                else if (wasFaceUp && z < -6.5f) {
                    wasFaceUp = false
                    stop()
                    onFlip()
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }
        }
        try {
            sm.registerListener(l, accel, SensorManager.SENSOR_DELAY_UI)
            manager = sm
            listener = l
        } catch (_: Exception) { }
    }

    fun stop() {
        val l = listener ?: return
        try { manager?.unregisterListener(l) } catch (_: Exception) { }
        listener = null
        manager = null
        wasFaceUp = false
    }
}

/* ---------- 8. QR Code Generator & Decoder (Contact / SIP) ---------- */
sealed class QrParseResult {
    data class SipProvision(val account: SipAccount) : QrParseResult()
    data class ContactOrNumber(val name: String, val number: String) : QrParseResult()
}

object QrTools {
    fun encodeQrBitmap(content: String, sizePx: Int = 520): Bitmap? {
        return try {
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bmp.setPixel(x, y, if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
                }
            }
            bmp
        } catch (_: Exception) { null }
    }

    fun decodeFromBitmap(bmp: Bitmap): String? {
        return try {
            val scaled = if (bmp.width > 1200 || bmp.height > 1200) {
                val ratio = 1200f / maxOf(bmp.width, bmp.height)
                Bitmap.createScaledBitmap(bmp, (bmp.width * ratio).toInt().coerceAtLeast(1), (bmp.height * ratio).toInt().coerceAtLeast(1), true)
            } else bmp
            val pixels = IntArray(scaled.width * scaled.height)
            scaled.getPixels(pixels, 0, scaled.width, 0, 0, scaled.width, scaled.height)
            val source = RGBLuminanceSource(scaled.width, scaled.height, pixels)
            val binary = BinaryBitmap(HybridBinarizer(source))
            MultiFormatReader().decode(binary).text
        } catch (_: Exception) { null }
    }

    fun decodeFromUri(context: Context, uri: Uri): String? {
        return try {
            val bmp = context.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it) } ?: return null
            decodeFromBitmap(bmp)
        } catch (_: Exception) { null }
    }

    fun contactVCard(name: String, number: String): String {
        val cleanName = name.ifBlank { number }.replace("\n", " ")
        val cleanNum = number.trim()
        return "BEGIN:VCARD\nVERSION:3.0\nFN:$cleanName\nTEL:$cleanNum\nEND:VCARD"
    }

    fun sipProvisionJson(acc: SipAccount): String {
        return JSONObject().apply {
            put("callerx_sip", 1)
            put("name", acc.name)
            put("user", acc.user)
            put("pass", acc.pass)
            put("domain", acc.domain)
            put("port", acc.port)
            put("transport", acc.transport)
            put("proxy", acc.proxy)
            put("displayName", acc.displayName)
        }.toString()
    }

    fun parsePayload(raw: String): QrParseResult? {
        val text = raw.trim()
        if (text.isBlank()) return null
        if (text.startsWith("{")) {
            try {
                val o = JSONObject(text)
                if (o.has("domain") && o.has("user")) {
                    return QrParseResult.SipProvision(
                        SipAccount(
                            name = o.optString("name", o.optString("domain")),
                            user = o.optString("user"),
                            pass = o.optString("pass"),
                            domain = o.optString("domain"),
                            port = o.optString("port", "5060"),
                            transport = o.optString("transport", "udp"),
                            proxy = o.optString("proxy"),
                            displayName = o.optString("displayName"),
                            autoBoot = true,
                            enabled = true,
                            isDefault = true
                        )
                    )
                }
            } catch (_: Exception) { }
        }
        if (text.startsWith("callerx://sip", ignoreCase = true)) {
            try {
                val query = text.substringAfter("?", "")
                val params = query.split("&").mapNotNull { kv ->
                    val idx = kv.indexOf("=")
                    if (idx <= 0) null
                    else java.net.URLDecoder.decode(kv.substring(0, idx), "UTF-8") to
                        java.net.URLDecoder.decode(kv.substring(idx + 1), "UTF-8")
                }.toMap()
                val user = params["user"].orEmpty()
                val domain = params["domain"].orEmpty()
                if (user.isNotBlank() && domain.isNotBlank()) {
                    return QrParseResult.SipProvision(
                        SipAccount(
                            name = params["name"].orEmpty().ifBlank { domain },
                            user = user,
                            pass = params["pass"].orEmpty(),
                            domain = domain,
                            port = params["port"].orEmpty().ifBlank { "5060" },
                            transport = params["transport"].orEmpty().ifBlank { "udp" },
                            proxy = params["proxy"].orEmpty(),
                            displayName = params["displayName"].orEmpty(),
                            autoBoot = true,
                            enabled = true,
                            isDefault = true
                        )
                    )
                }
            } catch (_: Exception) { }
        }
        if (text.contains("BEGIN:VCARD", ignoreCase = true)) {
            var fn = ""
            var tel = ""
            text.lines().forEach { line ->
                val l = line.trim()
                if (l.startsWith("FN:", ignoreCase = true)) fn = l.substringAfter(":").trim()
                else if (l.startsWith("TEL", ignoreCase = true) && l.contains(":")) tel = l.substringAfter(":").trim()
            }
            if (tel.isNotBlank()) return QrParseResult.ContactOrNumber(fn.ifBlank { tel }, tel)
        }
        if (text.startsWith("tel:", ignoreCase = true)) {
            val num = text.removePrefix("tel:").trim()
            if (num.isNotBlank()) return QrParseResult.ContactOrNumber(num, num)
        }
        if (text.startsWith("sip:", ignoreCase = true)) {
            return QrParseResult.ContactOrNumber(text.removePrefix("sip:").substringBefore("@"), text)
        }
        val digits = text.filter { it.isDigit() || it == '+' }
        if (digits.length >= 3) return QrParseResult.ContactOrNumber(digits, digits)
        return null
    }
}

/* ---------- 9. SIP Codec Priority Config ---------- */
object SipCodecConfig {
    val defaultOrder = listOf("opus", "G722", "PCMA", "PCMU")

    fun order(context: Context): List<String> {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("setting:codecOrder", "") ?: ""
        val parsed = raw.split(",").map { it.trim() }.filter { it in defaultOrder }
        return if (parsed.size == defaultOrder.size) parsed else defaultOrder
    }

    fun saveOrder(context: Context, codecs: List<String>) {
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            .edit().putString("setting:codecOrder", codecs.joinToString(",")).apply()
    }

    fun isLowBandwidth(context: Context): Boolean =
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:lowBw", false)

    fun setLowBandwidth(context: Context, on: Boolean) {
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            .edit().putBoolean("setting:lowBw", on).apply()
    }
}

/* ---------- 10. SIP SIMPLE Chat / Messaging Store ---------- */
data class SipChatMessage(
    val id: String,
    val peer: String,
    val displayName: String,
    val text: String,
    val outgoing: Boolean,
    val status: String, // "Sent", "Delivered", "Failed", "Received"
    val ts: Long
)

object SipMessageStore {
    private const val PREF_KEY = "sip_chat:messages"
    var version by mutableStateOf(0)

    fun normalizePeer(raw: String): String {
        val clean = raw.trim().removePrefix("sip:").removePrefix("sips:").substringBefore(";")
        return clean.substringBefore("@").ifBlank { clean }
    }

    fun all(context: Context): List<SipChatMessage> {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString(PREF_KEY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                SipChatMessage(
                    id = o.optString("id"),
                    peer = o.optString("peer"),
                    displayName = o.optString("displayName"),
                    text = o.optString("text"),
                    outgoing = o.optBoolean("outgoing"),
                    status = o.optString("status", "Sent"),
                    ts = o.optLong("ts")
                )
            }.sortedBy { it.ts }
        } catch (_: Exception) { emptyList() }
    }

    fun threads(context: Context): List<SipChatMessage> {
        return all(context).sortedByDescending { it.ts }
            .distinctBy { normalizePeer(it.peer) }
    }

    fun forPeer(context: Context, peer: String): List<SipChatMessage> {
        val key = normalizePeer(peer)
        return all(context).filter { normalizePeer(it.peer) == key }
    }

    fun add(context: Context, peer: String, displayName: String, text: String, outgoing: Boolean, status: String = if (outgoing) "Sent" else "Received"): SipChatMessage {
        val msg = SipChatMessage(
            id = "${System.currentTimeMillis()}-${(100..999).random()}",
            peer = peer.trim(),
            displayName = displayName.ifBlank { normalizePeer(peer) },
            text = text.trim(),
            outgoing = outgoing,
            status = status,
            ts = System.currentTimeMillis()
        )
        val list = (all(context) + msg).takeLast(400)
        save(context, list)
        version++
        return msg
    }

    fun updateStatus(context: Context, id: String, status: String) {
        val list = all(context).map { if (it.id == id) it.copy(status = status) else it }
        save(context, list)
        version++
    }

    fun clearPeer(context: Context, peer: String) {
        val key = normalizePeer(peer)
        save(context, all(context).filterNot { normalizePeer(it.peer) == key })
        version++
    }

    private fun save(context: Context, list: List<SipChatMessage>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id); put("peer", m.peer); put("displayName", m.displayName)
                put("text", m.text); put("outgoing", m.outgoing); put("status", m.status); put("ts", m.ts)
            })
        }
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString(PREF_KEY, arr.toString()).apply()
    }
}

/* ---------- 11. Per-Contact & Per-Account Ringtone + Call Color ---------- */
object ContactStyleStore {
    val presetColors = listOf(
        0xFF1F6FEB, // Cobalt Blue
        0xFF1EAA62, // Emerald
        0xFF7B61FF, // Violet
        0xFFE65100, // Deep Orange
        0xFFC62828, // Crimson
        0xFF00838F, // Teal
        0xFFAD1457  // Berry
    )

    private fun keyFor(number: String): String =
        canonicalDigits(number).ifBlank { number.trim() }

    fun contactRingtoneUri(context: Context, number: String): String {
        val k = keyFor(number); if (k.isBlank()) return ""
        return context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("ring:c:$k", "") ?: ""
    }

    fun contactRingtoneLabel(context: Context, number: String): String {
        val k = keyFor(number); if (k.isBlank()) return ""
        return context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("ringLabel:c:$k", "") ?: ""
    }

    fun setContactRingtone(context: Context, number: String, uri: String, label: String) {
        val k = keyFor(number); if (k.isBlank()) return
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
            .putString("ring:c:$k", uri)
            .putString("ringLabel:c:$k", label)
            .apply()
    }

    fun contactCallColor(context: Context, number: String): Long {
        val k = keyFor(number); if (k.isBlank()) return 0L
        return context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getLong("color:c:$k", 0L)
    }

    fun setContactCallColor(context: Context, number: String, argb: Long) {
        val k = keyFor(number); if (k.isBlank()) return
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
            .putLong("color:c:$k", argb)
            .apply()
    }

    fun accountRingtoneUri(context: Context, accountKey: String): String {
        if (accountKey.isBlank()) return ""
        return context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("ring:acc:$accountKey", "") ?: ""
    }

    fun accountRingtoneLabel(context: Context, accountKey: String): String {
        if (accountKey.isBlank()) return ""
        return context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("ringLabel:acc:$accountKey", "") ?: ""
    }

    fun setAccountRingtone(context: Context, accountKey: String, uri: String, label: String) {
        if (accountKey.isBlank()) return
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
            .putString("ring:acc:$accountKey", uri)
            .putString("ringLabel:acc:$accountKey", label)
            .apply()
    }
}

/* ---------- 12. BLF (Busy Lamp Field) Office Extension Status Board ---------- */
data class BlfExtension(val id: String, val ext: String, val label: String, val domain: String = "")

enum class BlfStatus { FREE, BUSY, DND, OFFLINE, UNKNOWN }

object BlfStore {
    private const val PREF_KEY = "blf:extensions"
    val statuses = mutableStateMapOf<String, BlfStatus>()

    fun all(context: Context): List<BlfExtension> {
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString(PREF_KEY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val ext = o.optString("ext")
                if (ext.isBlank()) null
                else BlfExtension(o.optString("id"), ext, o.optString("label", ext), o.optString("domain"))
            }
        } catch (_: Exception) { emptyList() }
    }

    fun add(context: Context, ext: String, label: String, domain: String = "") {
        val clean = ext.trim()
        if (clean.isBlank()) return
        val list = all(context).toMutableList()
        list.removeAll { it.ext.equals(clean, ignoreCase = true) }
        list.add(BlfExtension("${System.currentTimeMillis()}-${(10..99).random()}", clean, label.ifBlank { clean }, domain.trim()))
        save(context, list)
    }

    fun delete(context: Context, id: String) {
        save(context, all(context).filterNot { it.id == id })
    }

    private fun save(context: Context, list: List<BlfExtension>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().apply {
                put("id", e.id); put("ext", e.ext); put("label", e.label); put("domain", e.domain)
            })
        }
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString(PREF_KEY, arr.toString()).apply()
    }
}

/* ---------- 13. Live SIP Log Buffer & Voice Noise Profile ---------- */
data class SipLogEntry(val ts: Long, val level: String, val domain: String, val message: String)

object SipLogBuffer {
    val entries = mutableStateListOf<SipLogEntry>()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun append(level: String, domain: String, message: String) {
        try {
            val msg = message.trim()
            if (msg.isBlank()) return
            val entry = SipLogEntry(System.currentTimeMillis(), level, domain.ifBlank { "sip" }, msg)
            if (Looper.myLooper() == Looper.getMainLooper()) {
                entries.add(0, entry)
                while (entries.size > 250) entries.removeAt(entries.lastIndex)
            } else {
                mainHandler.post {
                    try {
                        entries.add(0, entry)
                        while (entries.size > 250) entries.removeAt(entries.lastIndex)
                    } catch (_: Throwable) { }
                }
            }
        } catch (_: Throwable) { }
    }

    fun clear() {
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                entries.clear()
            } else {
                mainHandler.post { try { entries.clear() } catch (_: Throwable) { } }
            }
        } catch (_: Throwable) { }
    }
}

object VoiceProfileConfig {
    const val STANDARD = "standard"
    const val NOISE_CLEAR = "noise_clear"
    const val LOW_DATA = "low_data"

    fun current(context: Context): String =
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("setting:voiceProfile", NOISE_CLEAR) ?: NOISE_CLEAR

    fun set(context: Context, profile: String) {
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString("setting:voiceProfile", profile).apply()
    }

    fun echoCancelEnabled(context: Context): Boolean =
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:echoCancel", true)

    fun setEchoCancel(context: Context, on: Boolean) {
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putBoolean("setting:echoCancel", on).apply()
    }

    fun label(profile: String): String = when (profile) {
        STANDARD -> lx("Standard Studio", "স্ট্যান্ডার্ড স্টুডিও")
        LOW_DATA -> lx("Low-Data / Weak 3G", "লো-ডেটা / দুর্বল ৩জি")
        else -> lx("Noise Clear", "নয়েজ ক্লিয়ার")
    }
}

/* ---------- 14. Monthly Minute Budget & Call Cost Tracker ---------- */
data class BudgetConfig(
    val sipLimitMin: Int = 0,
    val simLimitMin: Int = 0,
    val sipRatePerMin: Double = 0.0,
    val simRatePerMin: Double = 0.0,
    val currency: String = "৳"
)

data class BudgetSummary(
    val sipUsedMin: Int,
    val simUsedMin: Int,
    val sipCost: Double,
    val simCost: Double,
    val sipRatio: Float,
    val simRatio: Float
)

object BudgetStore {
    fun load(context: Context): BudgetConfig {
        val p = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
        return BudgetConfig(
            sipLimitMin = p.getInt("budget:sipLimit", 0),
            simLimitMin = p.getInt("budget:simLimit", 0),
            sipRatePerMin = p.getFloat("budget:sipRate", 0f).toDouble(),
            simRatePerMin = p.getFloat("budget:simRate", 0f).toDouble(),
            currency = p.getString("budget:currency", "৳") ?: "৳"
        )
    }

    fun save(context: Context, cfg: BudgetConfig) {
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
            .putInt("budget:sipLimit", cfg.sipLimitMin.coerceAtLeast(0))
            .putInt("budget:simLimit", cfg.simLimitMin.coerceAtLeast(0))
            .putFloat("budget:sipRate", cfg.sipRatePerMin.toFloat().coerceAtLeast(0f))
            .putFloat("budget:simRate", cfg.simRatePerMin.toFloat().coerceAtLeast(0f))
            .putString("budget:currency", cfg.currency.ifBlank { "৳" })
            .apply()
    }
}

fun computeBudgetSummary(recents: List<Person>, cfg: BudgetConfig, nowMs: Long = System.currentTimeMillis()): BudgetSummary {
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMs
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val monthStart = cal.timeInMillis
    val thisMonth = recents.filter { it.ts >= monthStart && it.dur > 0L }
    val sipSec = thisMonth.filter { it.source.contains("SIP", ignoreCase = true) }.sumOf { it.dur }
    val simSec = thisMonth.filter { !it.source.contains("SIP", ignoreCase = true) }.sumOf { it.dur }
    val sipMin = ((sipSec + 59L) / 60L).toInt()
    val simMin = ((simSec + 59L) / 60L).toInt()
    val sipRatio = if (cfg.sipLimitMin > 0) (sipMin.toFloat() / cfg.sipLimitMin.toFloat()).coerceIn(0f, 1.5f) else 0f
    val simRatio = if (cfg.simLimitMin > 0) (simMin.toFloat() / cfg.simLimitMin.toFloat()).coerceIn(0f, 1.5f) else 0f
    return BudgetSummary(
        sipUsedMin = sipMin,
        simUsedMin = simMin,
        sipCost = sipMin * cfg.sipRatePerMin,
        simCost = simMin * cfg.simRatePerMin,
        sipRatio = sipRatio,
        simRatio = simRatio
    )
}

/* ---------- 15. Cloud / Backup Folder Sync for Notes & Recordings ---------- */
object CloudSyncHelper {
    private fun folderUriString(context: Context): String {
        val p = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
        return (p.getString("backup:folder", null) ?: p.getString("backup:folderUri", "")).orEmpty()
    }

    fun autoSyncEnabled(context: Context): Boolean =
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:autoSyncMedia", false)

    fun isAutoSyncEnabled(context: Context): Boolean = autoSyncEnabled(context)

    fun setAutoSync(context: Context, on: Boolean) {
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putBoolean("setting:autoSyncMedia", on).apply()
    }

    fun setAutoSyncEnabled(context: Context, on: Boolean) = setAutoSync(context, on)

    fun hasBackupFolder(context: Context): Boolean = folderUriString(context).isNotBlank()

    fun lastSyncLabel(context: Context): String {
        val ms = context.getSharedPreferences("callerx", Context.MODE_PRIVATE).getLong("sync:lastMs", 0L)
        if (!hasBackupFolder(context)) return lx("Pick an Automatic backup folder first", "প্রথমে অটো ব্যাকআপ ফোল্ডার নির্বাচন করুন")
        if (ms <= 0L) return lx("Not synced yet · tap to sync notes & recordings", "এখনও সিঙ্ক হয়নি · সিঙ্ক করতে ট্যাপ করুন")
        val fmt = SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault())
        return "${lx("Last synced", "সর্বশেষ সিঙ্ক")}: ${fmt.format(Date(ms))}"
    }

    fun syncNotesNow(context: Context): Boolean {
        val folderUri = folderUriString(context)
        if (folderUri.isBlank()) return false
        return try {
            val tree = DocumentFile.fromTreeUri(context, Uri.parse(folderUri)) ?: return false
            val notes = CallNotesStore.all(context)
            val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val sb = StringBuilder()
            notes.forEach { n ->
                sb.append("[").append(fmt.format(Date(n.ts))).append("] ")
                    .append(n.name).append(" (").append(n.number).append("): ")
                    .append(n.text).append("\n")
            }
            tree.findFile("callerx-notes.txt")?.delete()
            val out = tree.createFile("text/plain", "callerx-notes.txt") ?: return false
            context.contentResolver.openOutputStream(out.uri)?.use { it.write(sb.toString().toByteArray(Charsets.UTF_8)) }
            true
        } catch (_: Exception) { false }
    }

    fun syncRecordingFile(context: Context, file: File): Boolean {
        val folderUri = folderUriString(context)
        if (folderUri.isBlank() || !file.exists()) return false
        return try {
            val tree = DocumentFile.fromTreeUri(context, Uri.parse(folderUri)) ?: return false
            val sub = tree.findFile("Recordings") ?: tree.createDirectory("Recordings") ?: tree
            if (sub.findFile(file.name) != null) return true
            val mime = if (file.extension.equals("mkv", true)) "audio/x-matroska" else "audio/wav"
            val out = sub.createFile(mime, file.name) ?: return false
            context.contentResolver.openOutputStream(out.uri)?.use { dest ->
                file.inputStream().use { src -> src.copyTo(dest) }
            }
            true
        } catch (_: Exception) { false }
    }

    fun syncNow(context: Context): Pair<String, Boolean> {
        if (!hasBackupFolder(context)) {
            return lx("Pick an Automatic backup folder first (Backup & restore).", "প্রথমে ব্যাকআপ ও রিস্টোর থেকে ফোল্ডার নির্বাচন করুন।") to false
        }
        val notesOk = syncNotesNow(context)
        val recDir = File(context.filesDir, "recordings")
        var syncedCount = 0
        if (recDir.exists()) {
            recDir.listFiles()?.forEach { f ->
                if (f.isFile && syncRecordingFile(context, f)) syncedCount++
            }
        }
        if (notesOk || syncedCount > 0) {
            context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
                .putLong("sync:lastMs", System.currentTimeMillis()).apply()
            return lx("Synced notes and $syncedCount recordings to backup folder.", "নোট ও ${syncedCount}টি রেকর্ডিং ব্যাকআপ ফোল্ডারে সিঙ্ক হয়েছে।") to true
        }
        return lx("Backup folder sync failed or folder is unreachable.", "ব্যাকআপ ফোল্ডারে সিঙ্ক ব্যর্থ হয়েছে।") to false
    }
}

/* ---------- 16. Per-Account SIP Balance & Web Portal Integration (AmarIP & Any Provider) ---------- */
data class SipPortalConfig(
    val portalUrl: String = "",
    val portalUser: String = "",
    val portalPass: String = "",
    val balanceApiUrl: String = "",
    val currencyHint: String = ""
)

data class SipBalanceInfo(
    val balanceText: String = "",
    val updatedAt: Long = 0L,
    val status: String = "idle", // "idle", "loading", "ok", "error"
    val errorNote: String = ""
)

data class BalanceFetchRequest(
    val accountKey: String,
    val config: SipPortalConfig,
    val sipUser: String,
    val sipPass: String,
    val requestId: Long = System.currentTimeMillis()
)

fun normalizePortalUrl(raw: String): String {
    val t = raw.trim()
    if (t.isBlank()) return ""
    return if (t.startsWith("http://", true) || t.startsWith("https://", true)) t else "https://$t"
}

fun formatBalanceWithCurrency(rawValue: String, currency: String = ""): String {
    val clean = rawValue.trim().replace(Regex("([৳$€£₹])\\s+"), "$1")
    if (clean.isBlank()) return ""
    val hasSymbolOrCode = Regex("[৳$€£₹]|\\b(BDT|USD|EUR|GBP|TK|INR)\\b", RegexOption.IGNORE_CASE).containsMatchIn(clean)
    val formattedNum = clean.toDoubleOrNull()?.let { d ->
        String.format(Locale.US, "%.2f", d)
    } ?: clean
    if (hasSymbolOrCode || currency.isBlank()) return formattedNum
    return when (val cur = currency.trim()) {
        "৳", "$", "€", "£", "₹" -> "$cur$formattedNum"
        else -> "$formattedNum $cur"
    }
}

fun extractBalanceFromJson(rawJson: String, currencyHint: String = ""): String? {
    val s = rawJson.trim()
    if (s.isBlank() || (!s.startsWith("{") && !s.startsWith("["))) return null
    val currencyMatch = Regex("\"(?:currency|currency_symbol|currency_code|unit)\"\\s*:\\s*\"([^\"]{1,8})\"", RegexOption.IGNORE_CASE)
        .find(s)?.groupValues?.getOrNull(1)?.trim().orEmpty().ifBlank { currencyHint }

    // 1. Prioritize explicit account/wallet balance keys (never match generic "amount" from payment/CDR rows).
    val primaryKeyRegex = Regex(
        "\"(?:available_balance|current_balance|account_balance|remaining_balance|user_balance|wallet_balance|net_balance|balance|wallet)\"\\s*:\\s*(?:\"([^\"]{1,32})\"|(-?\\d+(?:\\.\\d+)?))",
        RegexOption.IGNORE_CASE
    )
    primaryKeyRegex.find(s)?.let { m ->
        val value = m.groupValues[1].ifBlank { m.groupValues[2] }.trim()
        if (value.isNotBlank() && Regex("-?\\d").containsMatchIn(value)) {
            return formatBalanceWithCurrency(value, currencyMatch)
        }
    }

    // 2. Fallback to "credit"/"funds" only when payload is NOT a payment/transaction/CDR list.
    val low = s.lowercase(Locale.US)
    val looksLikeTxList = s.startsWith("[") ||
        low.contains("\"sslcommerz\"") || low.contains("\"recharge\"") ||
        low.contains("\"calldate\"") || low.contains("\"billsec\"") ||
        low.contains("\"type\":\"credit\"") || low.contains("\"type\": \"credit\"")
    if (!looksLikeTxList) {
        val secondaryKeyRegex = Regex(
            "\"(?:available_credit|remaining_credit|credit|funds)\"\\s*:\\s*(?:\"([^\"]{1,32})\"|(-?\\d+(?:\\.\\d+)?))",
            RegexOption.IGNORE_CASE
        )
        secondaryKeyRegex.find(s)?.let { m ->
            val value = m.groupValues[1].ifBlank { m.groupValues[2] }.trim()
            if (value.isNotBlank() && Regex("-?\\d").containsMatchIn(value)) {
                return formatBalanceWithCurrency(value, currencyMatch)
            }
        }
    }
    return null
}

fun extractBalanceFromText(text: String, currencyHint: String = ""): String? {
    if (text.isBlank()) return null
    // Drop payment / recharge / CDR history lines (e.g. "04/12/2026 CREDIT ৳10.00 Online recharge via SSLCommerz")
    // so a past recharge row is never mistaken for the current wallet balance.
    val filteredLines = text.replace('\u00A0', ' ').lines().filterNot { line ->
        val l = line.trim().lowercase(Locale.US)
        l.contains("sslcommerz") ||
            l.contains("online recharge") ||
            l.contains("recharge bonus") ||
            l.contains("from merchant") ||
            Regex("\\b(credit|bonus|debit)\\b").containsMatchIn(l) && !l.contains("balance") && !l.contains("available credit") && !l.contains("remaining credit")
    }
    val normalized = filteredLines.joinToString("\n").replace(Regex("[ \\t]+"), " ")

    // Pattern 1: Explicit balance / available credit label followed closely (same line or next line) by amount
    val p1 = Regex(
        "(?:available\\s+balance|current\\s+balance|account\\s+balance|remaining\\s+balance|wallet\\s+balance|total\\s+balance|available\\s+credit|remaining\\s+credit|balance|ব্যালেন্স)\\s*(?::|[-–](?=\\s))?\\s*(?:\\n\\s*)?([৳$€£₹]?\\s*-?\\d[\\d,]*(?:\\.\\d{1,4})?(?:\\s*(?:BDT|USD|EUR|GBP|TK|INR|৳|\\$))?)",
        RegexOption.IGNORE_CASE
    )
    /* Score every candidate instead of taking the first one. Portals also print call charges,
       adjustments and "balance transfer" rows (usually negative and dated); matching the first
       "balance ... 30.00" on the page is what produced spurious values such as "-30.00". */
    var best: String? = null
    var bestScore = Int.MIN_VALUE
    p1.findAll(normalized).forEach { match ->
        val candidate = match.groupValues[1].trim()
        val digitsOnly = candidate.filter { it.isDigit() }
        // Skip empty, dates like 2026, or huge IDs (> 9 digits)
        /* "07" out of "07/12/2026" is a date fragment, not money. */
        val tail = normalized.substring((match.range.last + 1).coerceIn(0, normalized.length)).substringBefore('\n')
        val dateFragment = Regex("^\\s*[/.\\-]\\s*\\d").containsMatchIn(tail)
        val plausible = digitsOnly.isNotEmpty() && digitsOnly.length <= 9 && !dateFragment &&
            !candidate.startsWith("202") && !Regex("^\\d{4}-\\d{2}").containsMatchIn(candidate)
        if (plausible) {
            val lineStart = normalized.lastIndexOf('\n', match.range.first).let { if (it < 0) 0 else it + 1 }
            val lineEnd = normalized.indexOf('\n', match.range.first).let { if (it < 0) normalized.length else it }
            val line = normalized.substring(lineStart.coerceIn(0, normalized.length), lineEnd.coerceIn(0, normalized.length))
            /* Real clock times or calendar dates only - "37.46" is a decimal, not a date. */
            val dated = Regex("\\d{1,2}:\\d{2}").containsMatchIn(line) ||
                Regex("\\d{1,2}[/.]\\d{1,2}[/.]\\d{2,4}").containsMatchIn(line) ||
                Regex("\\d{4}-\\d{2}-\\d{2}").containsMatchIn(line)
            val negative = Regex("-\\s*\\d").containsMatchIn(candidate)
            val txWord = Regex(
                "\\b(call|charge|cost|usage|recharge|payment|adjust|adjustment|transfer|invoice|refund|topup|top-up)\\b",
                RegexOption.IGNORE_CASE
            ).containsMatchIn(line)
            // A negative figure on a dated / transaction line is a charge row, never the wallet balance.
            if (!(negative && (dated || txWord))) {
                var score = 0
                if (Regex("[৳$€£₹]|\\b(BDT|USD|EUR|GBP|TK|INR)\\b", RegexOption.IGNORE_CASE).containsMatchIn(candidate)) score += 4
                if (Regex("available|current|account|remaining|wallet|total", RegexOption.IGNORE_CASE).containsMatchIn(match.value)) score += 3
                if (!dated) score += 2
                if (!negative) score += 2
                val value = formatBalanceWithCurrency(candidate.replace(",", ""), currencyHint)
                if (value.isNotBlank() && score > bestScore) {
                    bestScore = score
                    best = value
                }
            }
        }
    }
    best?.let { return it }

    // Pattern 2: Currency symbol followed by number right before "balance" / "available"
    val p2 = Regex(
        "([৳$€£₹]\\s*-?\\d[\\d,]*(?:\\.\\d{1,4})?)\\s*(?:balance|available)",
        RegexOption.IGNORE_CASE
    )
    p2.find(normalized)?.let { m ->
        return formatBalanceWithCurrency(m.groupValues[1].trim().replace(",", ""), currencyHint)
    }
    return null
}

fun formatBalanceAge(updatedAt: Long): String {
    if (updatedAt <= 0L) return ""
    val diffSec = ((System.currentTimeMillis() - updatedAt) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> lx("just now", "এইমাত্র")
        diffSec < 3600L -> "${diffSec / 60L}${lx("m ago", " মি. আগে")}"
        diffSec < 86400L -> "${diffSec / 3600L}${lx("h ago", " ঘণ্টা আগে")}"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(updatedAt))
    }
}

object SipPortalStore {
    const val AMARIP_URL = "https://amarip.net/"
    const val PACEVOICE_URL = "https://pacevoice.net/dashboard/index"
    var version by mutableStateOf(0)
    val liveStatus = mutableStateMapOf<String, String>()
    @Volatile var activeWebAccountKey: String = ""

    fun accountKey(user: String, domain: String): String =
        "${user.trim()}@${domain.trim().lowercase(Locale.US)}"

    fun defaultPortalSuggestion(domain: String): String = when {
        domain.contains("amarip", ignoreCase = true) -> AMARIP_URL
        /* PaceVoice (Royal Green Limited, IPTSP 09603) — server-rendered portal, so the exact
           dashboard URL the company publishes is the one CallerX should load. */
        domain.contains("pacevoice", ignoreCase = true) || domain.contains("royalgreen", ignoreCase = true) -> PACEVOICE_URL
        else -> ""
    }

    /** Portal URL + currency hint for a SIP domain, empty when the domain has no known portal. */
    fun suggestedPortalAndCurrency(domain: String): Pair<String, String> {
        val url = defaultPortalSuggestion(domain)
        if (url.isBlank()) return "" to ""
        return url to "৳"
    }

    fun getConfig(context: Context, accountKey: String): SipPortalConfig {
        if (accountKey.isBlank()) return SipPortalConfig()
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            .getString("portal:cfg:$accountKey", "") ?: ""
        if (raw.isBlank()) {
            val dom = accountKey.substringAfter("@", "")
            val (suggestedUrl, suggestedCur) = suggestedPortalAndCurrency(dom)
            return if (suggestedUrl.isNotBlank()) SipPortalConfig(portalUrl = suggestedUrl, currencyHint = suggestedCur) else SipPortalConfig()
        }
        return try {
            val o = JSONObject(raw)
            SipPortalConfig(
                portalUrl = o.optString("portalUrl"),
                portalUser = o.optString("portalUser"),
                portalPass = SecretBox.decrypt(o.optString("portalPass")),
                balanceApiUrl = o.optString("balanceApiUrl"),
                currencyHint = o.optString("currencyHint")
            )
        } catch (_: Exception) { SipPortalConfig() }
    }

    fun saveConfig(context: Context, accountKey: String, cfg: SipPortalConfig) {
        if (accountKey.isBlank()) return
        val o = JSONObject().apply {
            put("portalUrl", normalizePortalUrl(cfg.portalUrl))
            put("portalUser", cfg.portalUser.trim())
            put("portalPass", SecretBox.encrypt(cfg.portalPass))
            put("balanceApiUrl", cfg.balanceApiUrl.trim())
            put("currencyHint", cfg.currencyHint.trim())
        }
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
            .putString("portal:cfg:$accountKey", o.toString())
            .apply()
        version++
    }

    fun getBalance(context: Context, accountKey: String): SipBalanceInfo {
        if (accountKey.isBlank()) return SipBalanceInfo()
        val raw = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
            .getString("portal:bal:$accountKey", "") ?: ""
        val live = liveStatus[accountKey]
        if (raw.isBlank()) return SipBalanceInfo(status = live ?: "idle")
        return try {
            val o = JSONObject(raw)
            SipBalanceInfo(
                balanceText = o.optString("balanceText"),
                updatedAt = o.optLong("updatedAt"),
                status = live ?: o.optString("status", "idle"),
                errorNote = o.optString("errorNote")
            )
        } catch (_: Exception) { SipBalanceInfo(status = live ?: "idle") }
    }

    fun saveBalance(context: Context, accountKey: String, info: SipBalanceInfo) {
        if (accountKey.isBlank()) return
        val o = JSONObject().apply {
            put("balanceText", info.balanceText)
            put("updatedAt", info.updatedAt)
            put("status", info.status)
            put("errorNote", info.errorNote)
        }
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
            .putString("portal:bal:$accountKey", o.toString())
            .apply()
        liveStatus[accountKey] = info.status
        version++
    }

    fun setLoading(accountKey: String, loading: Boolean) {
        if (accountKey.isBlank()) return
        liveStatus[accountKey] = if (loading) "loading" else (liveStatus[accountKey] ?: "idle")
        version++
    }

    fun clear(context: Context, accountKey: String) {
        if (accountKey.isBlank()) return
        context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit()
            .remove("portal:cfg:$accountKey")
            .remove("portal:bal:$accountKey")
            .apply()
        liveStatus.remove(accountKey)
        version++
    }

    fun fetchDirectApi(apiUrl: String, user: String, pass: String, currencyHint: String = ""): Pair<String?, String> {
        val clean = normalizePortalUrl(apiUrl)
        if (clean.isBlank()) return null to ""
        return try {
            val uEnc = URLEncoder.encode(user, "UTF-8")
            val pEnc = URLEncoder.encode(pass, "UTF-8")
            val finalUrl = clean.replace("{user}", uEnc).replace("{pass}", pEnc)
            val conn = (URL(finalUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json, text/plain, */*")
                if (!clean.contains("{user}") && user.isNotBlank()) {
                    val token = android.util.Base64.encodeToString("$user:$pass".toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
                    setRequestProperty("Authorization", "Basic $token")
                }
            }
            val code = conn.responseCode
            val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                return null to "HTTP $code"
            }
            val parsed = extractBalanceFromJson(body, currencyHint)
                ?: extractBalanceFromText(body, currencyHint)
                ?: body.trim().take(24).takeIf { Regex("^-?\\d[\\d.,]*$").matches(it) }
                    ?.let { formatBalanceWithCurrency(it, currencyHint) }
            if (parsed != null) parsed to "" else null to lx("Balance field not found in API response", "API রেসপন্সে ব্যালেন্স পাওয়া যায়নি")
        } catch (e: Exception) {
            null to (e.message ?: "Network error")
        }
    }
}


