package com.callerx.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * v1.5.107 — the small, self-contained "smart" features:
 *
 *  · low-balance alert (reads the balance CallerX already fetched, nothing new goes online)
 *  · incoming-call announcement with the phone's own Bengali voice (TextToSpeech)
 *  · auto-answer for chosen numbers / prefixes (IP phone, helpline, door phone)
 *  · recording auto-backup into the automatic-backup folder (phone, Google Drive, Dropbox)
 *  · a fixed calling line per contact, listed and removable in one place
 *  · per-call call-quality history (MOS) with a small graph
 *
 * Nothing here touches SIP registration, dialling, audio or the call UI: the features are only
 * switched on from this screen, and every hook in MainActivity is wrapped in try/catch so a
 * failure can never break a call.
 */

private fun cxPrefs(context: Context) = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)

/* ------------------------------------------------------------------ 1. low balance alert */

object LowBalanceAlert {
    const val ON = "setting:lowBalanceOn"
    const val LIMIT = "setting:lowBalanceLimit"
    private const val CHANNEL = "callerx_smart"
    private const val REPEAT_MS = 6L * 60 * 60 * 1000  /* same warning at most every 6 hours */

    fun enabled(context: Context): Boolean = try { cxPrefs(context).getBoolean(ON, false) } catch (_: Exception) { false }

    fun limit(context: Context): Double = try {
        cxPrefs(context).getString(LIMIT, "")?.trim()?.toDoubleOrNull() ?: 0.0
    } catch (_: Exception) { 0.0 }

    fun setEnabled(context: Context, on: Boolean) {
        cxPrefs(context).edit().putBoolean(ON, on).apply()
    }

    fun setLimit(context: Context, value: String) {
        cxPrefs(context).edit().putString(LIMIT, value.trim()).apply()
    }

    /**
     * The first number in a balance text: "৳ 37.46" → 37.46, "BDT 1,250.00" → 1250.0,
     * "Balance: 12" → 12.0. A leading minus (a charge row scraped by mistake) is ignored.
     */
    fun parseAmount(text: String): Double? {
        if (text.isBlank()) return null
        val m = Regex("""(-?\d[\d,]*(?:\.\d+)?)""").find(text) ?: return null
        val raw = m.value.replace(",", "")
        return raw.toDoubleOrNull()?.let { if (it < 0) -it else it }
    }

    /** Called after every balance fetch; never throws. */
    fun checkAndNotify(context: Context, accountKey: String, balanceText: String) {
        try {
            if (!enabled(context)) return
            val lim = limit(context)
            if (lim <= 0.0) return
            val amount = parseAmount(balanceText) ?: return
            if (amount > lim) return
            val p = cxPrefs(context)
            val lastAt = p.getLong("bal:alertAt:$accountKey", 0L)
            val lastVal = p.getString("bal:alertVal:$accountKey", "") ?: ""
            val now = System.currentTimeMillis()
            if (now - lastAt < REPEAT_MS && lastVal == balanceText) return
            p.edit().putLong("bal:alertAt:$accountKey", now).putString("bal:alertVal:$accountKey", balanceText).apply()
            notify(context, balanceText, lim)
        } catch (_: Throwable) { }
    }

    fun notify(context: Context, balanceText: String, limitAmount: Double) {
        try {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CHANNEL) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL, context.getString(R.string.app_name) + " · balance", NotificationManager.IMPORTANCE_DEFAULT)
                        .apply { description = "Low balance warning" }
                )
            }
            val open = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("callerx_widget", "sip")
            }
            val pending = PendingIntent.getActivity(
                context, 4701, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val limitText = if (limitAmount > 0) String.format(Locale.US, "%.2f", limitAmount).trimEnd('0').trimEnd('.') else ""
            val builder = androidx.core.app.NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setContentTitle(lx("Low balance", "ব্যালেন্স কম"))
                .setContentText(
                    lx(
                        "Balance $balanceText — below your $limitText warning level. Top up to keep calling.",
                        "ব্যালেন্স $balanceText — আপনার সতর্কতার সীমা $limitText এর নিচে। কল চালু রাখতে রিচার্জ করুন।"
                    )
                )
                .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(
                    lx("Balance $balanceText — below your $limitText warning level.", "ব্যালেন্স $balanceText — সতর্কতার সীমার নিচে।")
                ))
                .setAutoCancel(true)
                .setContentIntent(pending)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            nm.notify(4701, builder.build())
        } catch (_: Throwable) { }
    }
}

/* ------------------------------------------------------------------ 2. voice announcement */

/**
 * Speaks the caller with the phone's own TextToSpeech engine. Bengali is used when the phone has
 * a Bengali voice, otherwise the English sentence — the user hears something either way, and a
 * phone without any TTS engine simply stays silent (no crash, no blocked call).
 */
object VoiceAnnounce {
    const val ON = "setting:announceCaller"

    private var tts: TextToSpeech? = null
    private var ready = false

    fun enabled(context: Context): Boolean = try { cxPrefs(context).getBoolean(ON, false) } catch (_: Exception) { false }

    fun setEnabled(context: Context, on: Boolean) {
        cxPrefs(context).edit().putBoolean(ON, on).apply()
        if (!on) try { tts?.stop() } catch (_: Exception) { }
    }

    fun announce(context: Context, name: String, number: String, force: Boolean = false) {
        try {
            if (!force && !enabled(context)) return
            if (context.getSystemService(android.media.AudioManager::class.java)?.ringerMode ==
                android.media.AudioManager.RINGER_MODE_SILENT) return
            /* More options: announce only saved contacts and/or only while a headset is connected. */
            if (!force && MoreOpt.announceContactsOnly(context) && !MoreOpt.isContact(context, number)) return
            if (!force && MoreOpt.announceHeadsetOnly(context) && !MoreOpt.headsetConnected(context)) return
            val label = name.ifBlank { number }
            if (label.isBlank()) return
            val speak = {
                try {
                    val engine = tts
                    if (engine != null && ready) {
                        /* Bengali first; when the phone has no Bengali voice the English
                           sentence is spoken instead, so the caller is never announced as
                           unreadable Bengali text in an English voice. */
                        var bengaliVoice = false
                        try {
                            val res = engine.isLanguageAvailable(Locale("bn", "BD"))
                            bengaliVoice = res >= TextToSpeech.LANG_AVAILABLE
                            if (bengaliVoice) engine.language = Locale("bn", "BD")
                            else engine.language = Locale.US
                        } catch (_: Throwable) { }
                        /* More options → announce voice speed and pitch. */
                        try {
                            engine.setSpeechRate(MoreOpt.announceRate(context))
                            engine.setPitch(MoreOpt.announcePitch(context))
                        } catch (_: Throwable) { }
                        val sentence =
                            if (CallerXLang.bangla && bengaliVoice) "কল আসছে, $label"
                            else "Incoming call from $label"
                        engine.speak(sentence, TextToSpeech.QUEUE_FLUSH, null, "callerx-incoming")
                    }
                } catch (_: Throwable) { }
            }
            if (tts == null) {
                tts = TextToSpeech(context.applicationContext) { status ->
                    ready = status == TextToSpeech.SUCCESS
                    if (ready) speak()
                    else { try { tts?.shutdown() } catch (_: Throwable) { }; tts = null }   // try again next time
                }
            } else speak()
        } catch (_: Throwable) { }
    }

    /** A short sample for the toggle in the settings screen. */
    fun sample(context: Context) {
        announce(context, lx("CallerX test", "কলারএক্স পরীক্ষা"), "", force = true)
    }

    /** Answering or declining stops the sentence mid-way. */
    fun stop() {
        try { tts?.stop() } catch (_: Throwable) { }
    }

    fun shutdown() {
        try { tts?.stop(); tts?.shutdown() } catch (_: Exception) { }
        tts = null
        ready = false
    }
}

/* ------------------------------------------------------------------ 3. auto answer */

object AutoAnswer {
    const val ON = "setting:autoAnswerOn"
    const val LIST = "setting:autoAnswerList"

    fun enabled(context: Context): Boolean = try { cxPrefs(context).getBoolean(ON, false) } catch (_: Exception) { false }

    fun setEnabled(context: Context, on: Boolean) {
        cxPrefs(context).edit().putBoolean(ON, on).apply()
    }

    fun entries(context: Context): List<String> = try {
        (cxPrefs(context).getString(LIST, "") ?: "")
            .split(',', '\n', ';')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    } catch (_: Exception) { emptyList() }

    fun setEntries(context: Context, list: List<String>) {
        cxPrefs(context).edit().putString(LIST, list.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(",")).apply()
    }

    /** Exact digits, or a prefix when the entry ends with `*` (e.g. "01711*"). */
    fun matches(context: Context, number: String): Boolean {
        try {
            if (!enabled(context)) return false
            val list = entries(context)
            if (list.isEmpty()) return false
            val digits = number.filter { it.isDigit() }
            if (digits.isBlank()) return false
            return list.any { raw ->
                val entry = raw.filter { it.isDigit() || it == '*' }
                when {
                    entry.isEmpty() -> false
                    entry.endsWith("*") -> {
                        numberStartsWith(entry.dropLast(1), number)
                    }
                    else -> entry.filter { it.isDigit() } == digits ||
                        /* +8801… and 01… must both match */
                        entry.filter { it.isDigit() }.trimStart('8', '0') == digits.trimStart('8', '0')
                }
            }
        } catch (_: Throwable) { return false }
    }
}

/* ------------------------------------------------------------------ 4. call quality history */

data class CallQualitySample(
    val ts: Long,
    val account: String,
    val number: String,
    val mos: Float,
    val rttMs: Int,
    val jitterMs: Int,
    val lossPct: Float,
    val seconds: Long
)

object CallQualityStore {
    private const val KEY = "quality:log"
    private const val MAX = 200

    fun all(context: Context): List<CallQualitySample> = try {
        val raw = cxPrefs(context).getString(KEY, "") ?: ""
        if (raw.isBlank()) emptyList() else {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = try { arr.optJSONObject(i) } catch (_: Exception) { null } ?: return@mapNotNull null
                CallQualitySample(
                    ts = o.optLong("ts"),
                    account = o.optString("acc"),
                    number = o.optString("num"),
                    mos = o.optDouble("mos", 0.0).toFloat(),
                    rttMs = o.optInt("rtt"),
                    jitterMs = o.optInt("jit"),
                    lossPct = o.optDouble("loss", 0.0).toFloat(),
                    seconds = o.optLong("sec")
                )
            }.sortedByDescending { it.ts }
        }
    } catch (_: Throwable) { emptyList() }

    fun record(
        context: Context, account: String, number: String,
        mos: Float, rttMs: Int, jitterMs: Int, lossPct: Float, seconds: Long
    ) {
        try {
            if (seconds <= 0L && mos <= 0f) return
            val list = all(context).toMutableList()
            list.add(0, CallQualitySample(System.currentTimeMillis(), account, number, mos, rttMs, jitterMs, lossPct, seconds))
            val arr = JSONArray()
            list.take(MAX).forEach { s ->
                arr.put(
                    JSONObject()
                        .put("ts", s.ts).put("acc", s.account).put("num", s.number)
                        .put("mos", s.mos.toDouble()).put("rtt", s.rttMs).put("jit", s.jitterMs)
                        .put("loss", s.lossPct.toDouble()).put("sec", s.seconds)
                )
            }
            cxPrefs(context).edit().putString(KEY, arr.toString()).apply()
        } catch (_: Throwable) { }
    }

    fun clear(context: Context) {
        try { cxPrefs(context).edit().remove(KEY).apply() } catch (_: Throwable) { }
    }

    fun averageFor(context: Context, account: String): Float {
        val rows = all(context).filter { it.account == account && it.mos > 0f }
        if (rows.isEmpty()) return -1f
        return rows.map { it.mos }.average().toFloat()
    }
}

fun mosLabel(mos: Float): String = when {
    mos < 0f -> "—"
    mos >= 4.3f -> lx("Excellent", "চমৎকার")
    mos >= 4.0f -> lx("Good", "ভালো")
    mos >= 3.6f -> lx("Fair", "মোটামুটি")
    mos >= 3.1f -> lx("Weak", "দুর্বল")
    else -> lx("Poor", "খারাপ")
}

/* ------------------------------------------------------------------ 5. small helpers */

/** "SIP · REAN 09649…" style label for a stored route key. */
fun routeLabel(context: Context, route: String): String {
    if (route.isBlank()) return "—"
    if (route == "SIP") return lx("SIP · default account", "SIP · ডিফল্ট অ্যাকাউন্ট")
    if (route.startsWith("SIP#")) {
        val idx = route.removePrefix("SIP#").toIntOrNull() ?: return route
        val list = loadSipAccounts(context)
        val a = list.getOrNull(idx) ?: return route
        val name = listOf(a.displayName, a.name, a.user).firstOrNull { it.isNotBlank() }.orEmpty()
        return "SIP · $name"
    }
    return route
}

/* ------------------------------------------------------------------ the screen */

@Composable
fun SmartFeaturesScreen(activity: MainActivity, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { cxPrefs(context) }
    var tick by remember { mutableIntStateOf(0) }

    var lowOn by remember(tick) { mutableStateOf(LowBalanceAlert.enabled(context)) }
    var lowLimit by remember(tick) { mutableStateOf(
        prefs.getString(LowBalanceAlert.LIMIT, "") ?: ""
    ) }
    var announceOn by remember(tick) { mutableStateOf(VoiceAnnounce.enabled(context)) }
    var autoOn by remember(tick) { mutableStateOf(AutoAnswer.enabled(context)) }
    var autoList by remember(tick) { mutableStateOf(AutoAnswer.entries(context)) }
    var autoDraft by remember { mutableStateOf("") }
    var syncOn by remember(tick) { mutableStateOf(CloudSyncHelper.autoSyncEnabled(context)) }
    var folderLabel by remember(tick) { mutableStateOf("…") }
    LaunchedEffect(tick) { folderLabel = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { activity.autoBackupFolderLabel() } }
    val backupScope = rememberCoroutineScope()
    var quality by remember(tick) { mutableStateOf(CallQualityStore.all(context)) }
    val contacts = activity.accountsList()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = MaterialTheme.colorScheme.primary) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(56.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, lx("Back", "ফিরুন"), tint = Color.White) }
                Text(
                    lx("Smart features", "স্মার্ট ফিচার"), color = Color.White,
                    fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            /* ---------- 1. low balance ---------- */
            SmartCard(
                icon = Icons.Filled.AccountBalanceWallet,
                title = lx("Low balance alert", "ব্যালেন্স কম হলে জানাবে"),
                subtitle = lx(
                    "CallerX reads the balance it already fetched and shows a notification when it drops below your limit.",
                    "CallerX আগেই যে ব্যালেন্স পড়ে, সেটি আপনার সীমার নিচে নামলে নোটিফিকেশন দেবে।"
                )
            ) {
                SwitchRow(lx("Warn me", "সতর্ক করবে"), lowOn) {
                    lowOn = it; LowBalanceAlert.setEnabled(context, it); tick++
                }
                if (lowOn) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = lowLimit,
                        onValueChange = { v ->
                            lowLimit = v.filter { c -> c.isDigit() || c == '.' }.take(8)
                            LowBalanceAlert.setLimit(context, lowLimit)   // saved as you type, not only by "Save & test"
                        },
                        label = { Text(lx("Warning level", "সতর্কতার সীমা"), fontSize = 12.sp) },
                        placeholder = { Text("20", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        lx("The balance is in your provider's currency (৳ for Bangladeshi operators).", "ব্যালেন্স আপনার প্রোভাইডারের মুদ্রায় (বাংলাদেশি অপারেটরে ৳)।"),
                        fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = {
                        LowBalanceAlert.setLimit(context, lowLimit)
                        val acc = activity.activeSipAccount()
                        if (acc != null) {
                            val key = SipPortalStore.accountKey(acc.user, acc.domain)
                            val bal = SipPortalStore.getBalance(context, key).balanceText
                            if (bal.isNotBlank()) LowBalanceAlert.notify(context, bal, LowBalanceAlert.limit(context))
                            else activity.errorMessage = lx("No balance fetched yet — tap refresh on the home screen first.", "এখনও ব্যালেন্স পড়া হয়নি — আগে হোম স্ক্রিনে রিফ্রেশ করুন।")
                        } else {
                            activity.errorMessage = lx("Add a SIP account first.", "আগে একটি SIP অ্যাকাউন্ট যোগ করুন।")
                        }
                    }) { Text(lx("Save & test the notification", "সেভ করে নোটিফিকেশন পরীক্ষা করুন"), fontSize = 12.5.sp) }
                }
            }

            /* ---------- 2. announce caller ---------- */
            SmartCard(
                icon = Icons.Filled.RecordVoiceOver,
                title = lx("Announce the caller", "কলারের নাম শোনাবে"),
                subtitle = lx(
                    "On an incoming call the phone says who is calling — in Bengali when your phone has a Bengali voice. Turn this on before choosing it.",
                    "কল এলে ফোন বলে দেবে কে কল করছে — ফোনে বাংলা ভয়েস থাকলে বাংলায়। চালু করার আগে একবার চালু করে রাখুন।"
                )
            ) {
                SwitchRow(lx("Speak “Incoming call from …”", "“কল আসছে …” বলে শোনাবে"), announceOn) {
                    announceOn = it; VoiceAnnounce.setEnabled(context, it); tick++
                }
                TextButton(onClick = { VoiceAnnounce.sample(context) }) {
                    Text(lx("Play a test", "পরীক্ষা করে শুনুন"), fontSize = 12.5.sp)
                }
            }

            /* ---------- 3. auto answer ---------- */
            SmartCard(
                icon = Icons.Filled.PhoneCallback,
                title = lx("Auto answer for chosen numbers", "নির্দিষ্ট নম্বরে অটো অ্যানসার"),
                subtitle = lx(
                    "Handy for an IP desk phone or a helpline: these incoming SIP calls are answered after a short ring. End with * to match a whole prefix.",
                    "আইপি ডেস্ক ফোন বা হেল্পলাইনে কাজে লাগে: এই নম্বরগুলো থেকে আসা SIP কল কিছুক্ষণ বেজে নিজেই ধরা হবে। পুরো প্রিফিক্সের জন্য শেষে * দিন।"
                )
            ) {
                SwitchRow(lx("Auto answer on", "অটো অ্যানসার চালু"), autoOn) {
                    autoOn = it; AutoAnswer.setEnabled(context, it); tick++
                }
                Spacer(Modifier.height(6.dp))
                if (autoList.isEmpty()) {
                    Text(lx("No number yet.", "এখনও কোনো নম্বর নেই।"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    autoList.forEach { num ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Phone, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(num, fontSize = 13.sp, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                            IconButton(onClick = {
                                AutoAnswer.setEntries(context, autoList.filter { it != num }); tick++
                            }) { Icon(Icons.Filled.Close, lx("Remove", "বাদ দিন"), modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = autoDraft,
                        onValueChange = { autoDraft = it.take(20) },
                        label = { Text(lx("Number or prefix", "নম্বর বা প্রিফিক্স"), fontSize = 12.sp) },
                        placeholder = { Text("01711*", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val v = autoDraft.trim()
                            if (v.isNotBlank() && (v.any { it.isDigit() })) {
                                AutoAnswer.setEntries(context, autoList + v)
                                autoList = AutoAnswer.entries(context)
                                autoDraft = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(lx("Add", "যোগ"), fontSize = 13.sp) }
                }
            }

            /* ---------- 4. recording backup ---------- */
            SmartCard(
                icon = Icons.Filled.CloudUpload,
                title = lx("Recording auto-backup", "রেকর্ডিং অটো-ব্যাকআপ"),
                subtitle = lx(
                    "New recordings are copied to your automatic-backup folder — that folder can be Google Drive or Dropbox (pick it with the system folder chooser).",
                    "নতুন রেকর্ডিং আপনার অটো-ব্যাকআপ ফোল্ডারে কপি হবে — ফোল্ডারটি Google Drive বা Dropbox-ও হতে পারে (সিস্টেমের ফোল্ডার পিকার দিয়ে বেছে নিন)।"
                )
            ) {
                SwitchRow(lx("Copy recordings & notes automatically", "রেকর্ডিং ও নোট নিজে নিজে কপি হবে"), syncOn) {
                    syncOn = it; CloudSyncHelper.setAutoSync(context, it); tick++
                }
                Spacer(Modifier.height(6.dp))
                Text(folderLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { activity.chooseBackupFolder() }, shape = RoundedCornerShape(12.dp)) {
                        Text(lx("Choose folder", "ফোল্ডার বাছুন"), fontSize = 12.5.sp)
                    }
                    Button(onClick = {
                        backupScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            val ok = try { activity.autoBackupToChosenFolder() } catch (_: Throwable) { false }
                            val label = try { activity.autoBackupFolderLabel() } catch (_: Throwable) { "" }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                folderLabel = label
                                if (ok) activity.errorMessage = lx("Backup copied to the chosen folder.", "ব্যাকআপ নির্বাচিত ফোল্ডারে কপি হয়েছে।")
                            }
                        }
                    }, shape = RoundedCornerShape(12.dp)) {
                        Text(lx("Back up now", "এখনই ব্যাকআপ"), fontSize = 12.5.sp)
                    }
                }
            }

            /* ---------- 5. fixed line per contact ---------- */
            val fixed = remember(tick) {
                prefs.all.entries
                    .filter { it.key.startsWith("route:") && it.key != "route:default" }
                    .mapNotNull { e -> (e.value as? String)?.takeIf { it.isNotBlank() }?.let { e.key.removePrefix("route:") to it } }
                    .distinctBy { canonicalDigits(it.first).ifBlank { it.first } }
            }
            SmartCard(
                icon = Icons.Filled.AltRoute,
                title = lx("Fixed calling line per contact", "প্রতি কন্ট্যাক্টে নির্দিষ্ট লাইন"),
                subtitle = if (fixed.isEmpty())
                    lx("Not set yet. On the call sheet tick “Remember” to always use a line for a number — it appears here.", "এখনও সেট নেই। কল শিটে “মনে রাখুন” টিক দিলে নম্বরটির জন্য সবসময় ওই লাইন ব্যবহার হবে — সেটি এখানে দেখাবে।")
                else lx("${fixed.size} number(s) always call on the line you picked.", "${fixed.size}টি নম্বরে কল সবসময় আপনার বেছে নেওয়া লাইনেই যাবে।")
            ) {
                fixed.take(12).forEach { (num, route) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(num, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(routeLabel(context, route), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { activity.clearContactRoute(num); tick++ }) {
                            Icon(Icons.Filled.Delete, lx("Remove", "বাদ দিন"), modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (fixed.size > 12) {
                    Text(lx("+ ${fixed.size - 12} more", "+ আরও ${fixed.size - 12}টি"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            /* ---------- 6. call quality history ---------- */
            SmartCard(
                icon = Icons.Filled.Speed,
                title = lx("Call quality history", "কল কোয়ালিটি হিস্টরি"),
                subtitle = lx("CallerX keeps the quality (MOS 1–5), latency and packet loss of your last 200 SIP calls.", "CallerX শেষ ২০০টি SIP কলের মান (MOS ১–৫), লেটেন্সি ও প্যাকেট লস মনে রাখে।")
            ) {
                if (quality.isEmpty()) {
                    Text(lx("No SIP call measured yet.", "এখনও কোনো SIP কল মাপা হয়নি।"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    QualitySparkline(quality.take(24).reversed())
                    Spacer(Modifier.height(10.dp))
                    contacts.forEach { acc ->
                        val key = SipPortalStore.accountKey(acc.user, acc.domain)
                        val avg = CallQualityStore.averageFor(context, key)
                        val label = listOf(acc.displayName, acc.name, acc.user).firstOrNull { it.isNotBlank() }.orEmpty()
                        if (avg > 0f) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(String.format(Locale.US, "MOS %.2f · %s", avg, mosLabel(avg)), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    quality.take(6).forEach { s ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(s.number.ifBlank { "—" }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${java.text.SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()).format(java.util.Date(s.ts))} · ${s.seconds}s",
                                    fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                if (s.mos > 0f) String.format(Locale.US, "%.1f", s.mos) else "—",
                                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = if (s.mos >= 4f) Color(0xFF1EAA62) else if (s.mos >= 3.5f) Color(0xFFB45309) else Color(0xFFDC2626)
                            )
                        }
                    }
                    TextButton(onClick = { CallQualityStore.clear(context); tick++ }) {
                        Text(lx("Clear history", "হিস্টরি মুছে ফেলুন"), fontSize = 12.sp)
                    }
                }
            }

            Text(
                lx(
                    "These features are off until you turn them on here. Nothing about calling, SIP registration or audio changes.",
                    "আপনি এখানে চালু না করলে এই ফিচারগুলো বন্ধ থাকে। কলিং, SIP রেজিস্ট্রেশন বা অডিওতে কোনো পরিবর্তন হয় না।"
                ),
                fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
            )
        }
    }
}

@Composable
private fun SmartCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(34.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
                Spacer(Modifier.width(10.dp))
                Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(6.dp))
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        /* ON/OFF in words beside the switch, so the state reads at a glance. */
        Text(
            if (checked) lx("ON", "চালু") else lx("OFF", "বন্ধ"),
            fontSize = 11.sp, fontWeight = FontWeight.Bold,
            color = if (checked) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 4.dp)
        )
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary))
    }
}

/** Small MOS bar graph: one bar per call, green/orange/red by quality. */
@Composable
private fun QualitySparkline(samples: List<CallQualitySample>) {
    if (samples.isEmpty()) return
    val track = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    Canvas(Modifier.fillMaxWidth().height(64.dp)) {
        val n = samples.size.coerceAtLeast(1)
        val gap = size.width / n * 0.22f
        val barW = (size.width / n) - gap
        samples.forEachIndexed { i, s ->
            val v = if (s.mos > 0f) (s.mos / 5f).coerceIn(0.05f, 1f) else 0.06f
            val h = size.height * v
            val x = i * (barW + gap) + gap / 2f
            val color = when {
                s.mos <= 0f -> track
                s.mos >= 4f -> Color(0xFF1EAA62)
                s.mos >= 3.5f -> Color(0xFFF59E0B)
                else -> Color(0xFFDC2626)
            }
            drawRoundRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(x, size.height - h),
                size = androidx.compose.ui.geometry.Size(barW, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 3f, barW / 3f)
            )
        }
    }
}
