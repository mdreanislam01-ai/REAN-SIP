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
import android.provider.CallLog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import org.json.JSONArray
import org.json.JSONObject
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
