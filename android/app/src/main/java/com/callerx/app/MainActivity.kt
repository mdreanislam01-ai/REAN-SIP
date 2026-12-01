package com.callerx.app

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.net.Uri
import android.telecom.TelecomManager
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telephony.SubscriptionManager
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.provider.CallLog
import android.provider.Telephony
import java.text.DateFormat
import java.util.Date
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import org.linphone.core.*

// Theme presets (from the user's Settings HTML design). Selecting one recolors the
// whole app because CallerXApp builds its MaterialTheme colorScheme from Palette[accent].
private data class ThemePreset(val key: String, val name: String, val color: Color)
private val ThemePresets = listOf(
    ThemePreset("indigo", "Indigo Accent", Color(0xFF4F46E5)),
    ThemePreset("blue", "Royal Blue", Color(0xFF2563EB)),
    ThemePreset("teal", "Emerald Teal", Color(0xFF0D9488)),
    ThemePreset("rose", "Crimson Rose", Color(0xFFE11D48)),
    ThemePreset("amber", "Warm Amber", Color(0xFFD97706))
)
private val Palette = ThemePresets.map { it.color }

// Audio codec presets for the Audio & Codec screen (mime type used by Linphone).
private data class CodecPreset(val mime: String, val label: String, val desc: String)
private val CodecPresets = listOf(
    CodecPreset("opus", "Opus (48kHz HD)", "Best voice clarity & adaptive bitrate"),
    CodecPreset("G722", "G.722 Wideband", "HD voice for VoIP networks"),
    CodecPreset("PCMU", "PCMU (G.711 u-law)", "Standard telephony compatibility"),
    CodecPreset("PCMA", "PCMA (G.711 a-law)", "International GSM/SIP fallback"),
    CodecPreset("G729", "G.729", "Ultra-low bandwidth mobile data mode")
)

// Power modes for the Power Mode screen.
private val PowerModes = listOf(
    Triple("Unrestricted", "Unrestricted (Recommended)", "Keeps SIP VoIP online in background for instant incoming calls."),
    Triple("Optimized", "Optimized", "Balances background SIP push notifications and battery life."),
    Triple("Battery Saver", "Battery Saver", "Pauses background SIP registration when screen is locked.")
)
private data class Person(val name: String, val number: String, val initials: String, val verified: Boolean = false, val spam: Boolean = false, val time: String = "", val callType: Int = 0, val source: String = "", val durationSec: Int = 0, val dateMs: Long = 0, val contactId: Long = 0, val lookupKey: String = "", val starred: Boolean = false)
private val people = emptyList<Person>()
private fun loadContacts(context: Context): List<Person> {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return emptyList()
    val result = mutableListOf<Person>()
    context.contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER, ContactsContract.CommonDataKinds.Phone.CONTACT_ID, ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY, ContactsContract.CommonDataKinds.Phone.STARRED), null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " COLLATE NOCASE")?.use { c ->
        while (c.moveToNext()) { val name = c.getString(0).orEmpty(); val number = c.getString(1).orEmpty(); result.add(Person(name.ifBlank { number }, number, name.firstOrNull()?.toString() ?: "?", contactId = c.getLong(2), lookupKey = c.getString(3).orEmpty(), starred = c.getInt(4) == 1)) }
    }
    return result.distinctBy { it.number }
}
private fun loadCallLog(context: Context): List<Person> {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) return emptyList()
    val result = mutableListOf<Person>()
    val subSlots = try { context.getSystemService(SubscriptionManager::class.java).activeSubscriptionInfoList.orEmpty().associate { it.subscriptionId.toString() to (it.simSlotIndex + 1) } } catch (_: Exception) { emptyMap() }
    context.contentResolver.query(CallLog.Calls.CONTENT_URI, arrayOf(CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER, CallLog.Calls.DATE, CallLog.Calls.TYPE, CallLog.Calls.PHONE_ACCOUNT_ID, CallLog.Calls.DURATION), null, null, CallLog.Calls.DATE + " DESC")?.use { c ->
        while (c.moveToNext()) {
            val name = c.getString(0).orEmpty(); val number = c.getString(1).orEmpty(); val date = c.getLong(2); val accountId = c.getString(4).orEmpty()
            val source = subSlots[accountId]?.let { "SIM $it" } ?: if (accountId.isNotBlank() && accountId.toIntOrNull() == null) "SIP" else "SIM 1"
            result.add(Person(name.ifBlank { number }, number, name.firstOrNull()?.toString() ?: "?", time = formatCallTime(date), callType = c.getInt(3), source = source, durationSec = c.getInt(5), dateMs = date))
        }
    }
    return result
}

private fun loadSipCallLog(context: Context): List<Person> {
    val prefs = context.getSharedPreferences("callerx", Context.MODE_PRIVATE)
    val entries = prefs.getStringSet("sip_call_log", emptySet()) ?: emptySet()
    return entries.mapNotNull { e ->
        val parts = e.split("|")
        if (parts.size != 5) return@mapNotNull null
        val dateMs = parts[0].toLongOrNull() ?: return@mapNotNull null
        val number = parts[1]
        val type = parts[2].toIntOrNull() ?: CallLog.Calls.INCOMING_TYPE
        val durationSec = parts[3].toIntOrNull() ?: 0
        val name = parts[4]
        Person(name.ifBlank { number }, number, name.firstOrNull()?.toString() ?: "?", time = formatCallTime(dateMs), callType = type, source = "SIP", durationSec = durationSec, dateMs = dateMs)
    }.sortedByDescending { it.dateMs }
}

private data class SimLine(val slot: Int, val carrier: String, val number: String)

private fun loadSimLines(context: Context): List<SimLine> {
    return try {
        val subs = context.getSystemService(SubscriptionManager::class.java)?.activeSubscriptionInfoList.orEmpty()
        subs.sortedBy { it.simSlotIndex }.map { sub ->
            SimLine(
                slot = sub.simSlotIndex,
                carrier = sub.carrierName?.toString().orEmpty().ifBlank { sub.displayName?.toString().orEmpty() },
                number = try { sub.number.orEmpty() } catch (_: SecurityException) { "" }
            )
        }
    } catch (_: Exception) { emptyList() }
}
private fun loadSms(context: Context): List<Pair<String,String>> {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) return emptyList()
    val rows = mutableListOf<Pair<String,String>>()
    try {
        context.contentResolver.query(Telephony.Sms.Inbox.CONTENT_URI, arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY), null, null, Telephony.Sms.DATE + " DESC")?.use { c -> while (c.moveToNext()) rows.add((c.getString(0).orEmpty()) to c.getString(1).orEmpty()) }
    } catch (_: SecurityException) { }
    return rows
}

private fun normalizeDigits(number: String): String = number.filter { it.isDigit() }.takeLast(11)

private fun formatDuration(sec: Int): String {
    if (sec <= 0) return "0 sec"
    val m = sec / 60; val s = sec % 60
    return if (m == 0) "$s secs" else "$m min${if (m == 1) "" else "s"} ${"%02d".format(s)} secs"
}

private fun formatTotalTalkTime(totalSec: Int): String {
    val m = totalSec / 60; val s = totalSec % 60
    return "${m}m ${s}s"
}

private fun formatCallTime(dateMs: Long): String {
    val cal = java.util.Calendar.getInstance()
    val now = java.util.Calendar.getInstance()
    cal.timeInMillis = dateMs
    val timeFmt = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
    val time = timeFmt.format(java.util.Date(dateMs))
    val sameDay = cal.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR) && cal.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR)
    if (sameDay) return "Today, $time"
    val yesterday = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }
    val isYesterday = cal.get(java.util.Calendar.YEAR) == yesterday.get(java.util.Calendar.YEAR) && cal.get(java.util.Calendar.DAY_OF_YEAR) == yesterday.get(java.util.Calendar.DAY_OF_YEAR)
    if (isYesterday) return "Yesterday, $time"
    val dateFmt = java.text.SimpleDateFormat("MMM d, h:mm a", java.util.Locale.getDefault())
    return dateFmt.format(java.util.Date(dateMs))
}

private val contactColors = listOf(Color(0xFF0284C7), Color(0xFF4F46E5), Color(0xFF0D9488), Color(0xFF7C3AED), Color(0xFFE11D48), Color(0xFF059669), Color(0xFFD97706))
private fun contactColor(name: String): Color {
    if (name.isBlank()) return contactColors[0]
    val h = name.fold(0) { acc, ch -> acc * 31 + ch.code }
    return contactColors[Math.floorMod(h, contactColors.size)]
}

// Notification actions + channel for the ongoing-call notification.
private const val ACTION_CALL_END = "callerx.action.END_CALL"
private const val ACTION_CALL_SPEAKER = "callerx.action.TOGGLE_SPEAKER"
private const val ACTION_CALL_MUTE = "callerx.action.TOGGLE_MUTE"
private const val ACTION_CALL_ANSWER = "callerx.action.ANSWER_CALL"
private const val CALL_CHANNEL_ID = "callerx_ongoing_call"
private const val CALL_NOTIFICATION_ID = 1001

// One SIP account in the "My SIP Accounts" list. Stored as JSON in prefs "sip_accounts".
// The password is kept in the app's private storage so the account can auto-connect
// on app start (Auto-Boot); it is only ever sent to the user's own SIP server.
data class SipAccount(
    val id: String,
    val name: String,
    val username: String,
    val password: String,
    val domain: String,
    val port: String,
    val transport: String,
    val proxy: String,
    val displayName: String,
    val autoBoot: Boolean,
    val enabled: Boolean,
    val isDefault: Boolean
)

fun sipAccountToJson(a: SipAccount): org.json.JSONObject = org.json.JSONObject().apply {
    put("id", a.id); put("name", a.name); put("username", a.username); put("password", a.password)
    put("domain", a.domain); put("port", a.port); put("transport", a.transport); put("proxy", a.proxy)
    put("displayName", a.displayName); put("autoBoot", a.autoBoot); put("enabled", a.enabled); put("isDefault", a.isDefault)
}

fun sipAccountFromJson(o: org.json.JSONObject): SipAccount? = try {
    SipAccount(
        id = o.optString("id", "").ifBlank { java.util.UUID.randomUUID().toString() },
        name = o.optString("name", ""),
        username = o.optString("username", ""),
        password = o.optString("password", ""),
        domain = o.optString("domain", ""),
        port = o.optString("port", "5060"),
        transport = o.optString("transport", "UDP"),
        proxy = o.optString("proxy", ""),
        displayName = o.optString("displayName", ""),
        autoBoot = o.optBoolean("autoBoot", true),
        enabled = o.optBoolean("enabled", true),
        isDefault = o.optBoolean("isDefault", false)
    )
} catch (_: Exception) { null }

class MainActivity : ComponentActivity() {
    private var core: Core? = null
    var registered by mutableStateOf(false)
    var registrationMessage by mutableStateOf("SIP Offline")
    var callState by mutableStateOf("")
    var activeNumber by mutableStateOf("")
    var activeCallName by mutableStateOf("")
    var activeCallSource by mutableStateOf("SIP VOIP · HD AUDIO")
    private var activeCall: Call? = null
    var errorMessage by mutableStateOf("")
    var dialIntentNumber by mutableStateOf("")
    var callUiRequested by mutableStateOf(false)
    var dialerRoleTick by mutableIntStateOf(0)
    var resumeTick by mutableIntStateOf(0)
    var sipTick by mutableIntStateOf(0)
    var callEndedTick by mutableIntStateOf(0)
    var sipStates by mutableStateOf(emptyMap<String, String>())
    var callMuted by mutableStateOf(false)
    var callSpeaker by mutableStateOf(false)
    var callRecording by mutableStateOf(false)
    private val callActionReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_CALL_END -> endActiveCall()
                ACTION_CALL_SPEAKER -> toggleCallSpeaker()
                ACTION_CALL_MUTE -> toggleCallMute()
                ACTION_CALL_ANSWER -> answerActiveCall()
            }
        }
    }
    private var pendingCellNumber = ""
    private var pendingCellSlot = 0
    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startSipCall(activeNumber, activeCallName) else errorMessage = "Microphone permission is needed for SIP audio calls."
    }
    private val cellPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) placeCellCall(pendingCellNumber, pendingCellSlot) else errorMessage = "Phone permission is needed to start a cellular call."
    }
    private val runtimePermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        val denied = results.filterValues { !it }.keys
        if (denied.isNotEmpty()) errorMessage = "Some permissions were declined. You can enable them later in Android Settings."
    }
    private val defaultDialerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        dialerRoleTick++
        if (!isDefaultDialer()) errorMessage = "Android did not set CallerX as the default dialer. Check Settings → Apps → Default apps → Phone app, then select CallerX. If CallerX is not listed, your Android device may not accept it as a dialer due to its role requirements."
    }

    fun requestSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            runtimePermissionLauncher.launch(arrayOf(Manifest.permission.READ_SMS))
        }
    }

    fun markAllSmsRead() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) { errorMessage = "Grant SMS access first."; return }
        try {
            val values = android.content.ContentValues().apply { put(Telephony.Sms.READ, 1) }
            val changed = contentResolver.update(Telephony.Sms.Inbox.CONTENT_URI, values, "${Telephony.Sms.READ}=0", null)
            errorMessage = if (changed > 0) "Marked $changed messages as read." else "There are no unread SMS messages."
        } catch (_: SecurityException) { errorMessage = "Android allows marking SMS as read only for the default SMS app. Set CallerX as your default SMS app to use this action." }
        resumeTick++
    }

    fun requestStartupPermissions() {
        val permissions = mutableListOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG, Manifest.permission.READ_CONTACTS, Manifest.permission.READ_SMS, Manifest.permission.RECORD_AUDIO)
        if (android.os.Build.VERSION.SDK_INT >= 33) permissions += Manifest.permission.POST_NOTIFICATIONS
        val missing = permissions.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) runtimePermissionLauncher.launch(missing.toTypedArray())
    }

    fun isDefaultDialer(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_DIALER)
        else (getSystemService(TELECOM_SERVICE) as TelecomManager).defaultDialerPackage == packageName
    }

    fun requestDefaultDialer() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val roles = getSystemService(RoleManager::class.java)
            if (!roles.isRoleAvailable(RoleManager.ROLE_DIALER)) { errorMessage = "This Android device does not offer the dialer role to CallerX. Check your phone manufacturer's default-app settings."; return }
            if (roles.isRoleHeld(RoleManager.ROLE_DIALER)) return
            defaultDialerLauncher.launch(roles.createRequestRoleIntent(RoleManager.ROLE_DIALER))
        } else {
            @Suppress("DEPRECATION")
            defaultDialerLauncher.launch(Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName))
        }
    }

    fun startCellCall(number: String, simSlot: Int) {
        activeCallSource = "SIM ${simSlot + 1}"
        val cleaned = number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (cleaned.isBlank()) { errorMessage = "Enter a phone number first."; return }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            pendingCellNumber = cleaned; pendingCellSlot = simSlot
            cellPermission.launch(Manifest.permission.CALL_PHONE)
        } else placeCellCall(cleaned, simSlot)
    }

    private fun placeCellCall(number: String, simSlot: Int) {
        try {
            val telecom = getSystemService(TelecomManager::class.java)
            val simAccounts = telecom.callCapablePhoneAccounts.filter { handle ->
                telecom.getPhoneAccount(handle)?.hasCapabilities(PhoneAccount.CAPABILITY_SIM_SUBSCRIPTION) == true
            }
            if (simAccounts.isEmpty()) { errorMessage = "No active SIM calling account was found. Check that the SIM is enabled and CallerX has Phone permission."; return }
            val subscriptions = try { getSystemService(SubscriptionManager::class.java).activeSubscriptionInfoList.orEmpty() } catch (_: SecurityException) { emptyList() }
            val orderedAccounts = simAccounts.sortedBy { handle -> subscriptions.firstOrNull { it.subscriptionId == handle.id.toIntOrNull() }?.simSlotIndex ?: Int.MAX_VALUE }
            val subId = subscriptions.firstOrNull { it.simSlotIndex == simSlot }?.subscriptionId
            val account = if (subId != null) simAccounts.firstOrNull { it.id.toIntOrNull() == subId }
                ?: orderedAccounts.getOrNull(simSlot) else orderedAccounts.getOrNull(simSlot)
            if (account == null) { errorMessage = "SIM ${simSlot + 1} is not available. Check the SIM is inserted and enabled."; return }
            val extras = Bundle().apply { putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, account) }
            telecom.placeCall(Uri.fromParts("tel", number, null), extras)
        } catch (e: Exception) { errorMessage = "Could not start SIM ${simSlot + 1} call: ${e.message ?: "check SIM and Phone permission"}" }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.statusBarColor = android.graphics.Color.WHITE
        window.navigationBarColor = android.graphics.Color.rgb(234, 240, 252)
        intent?.data?.schemeSpecificPart?.let { dialIntentNumber = it }
        callUiRequested = intent?.getBooleanExtra("callerx_open_call", false) == true
        initializeLinphone()
        registerAllSipAccounts(onlyAutoBoot = true)
        try {
            val filter = android.content.IntentFilter().apply { addAction(Intent.ACTION_SCREEN_OFF); addAction(Intent.ACTION_SCREEN_ON) }
            registerReceiver(screenReceiver, filter)
        } catch (_: Exception) { }
        try {
            androidx.core.content.ContextCompat.registerReceiver(this, callActionReceiver, android.content.IntentFilter().apply {
                addAction(ACTION_CALL_END); addAction(ACTION_CALL_SPEAKER); addAction(ACTION_CALL_MUTE); addAction(ACTION_CALL_ANSWER)
            }, androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
        } catch (_: Exception) { }
        setContent { CallerXApp(this) }
    }

    override fun onResume() { super.onResume(); resumeTick++ }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.schemeSpecificPart?.let { dialIntentNumber = it }
        callUiRequested = intent.getBooleanExtra("callerx_open_call", false)
    }

    private fun initializeLinphone() {
        try {
            val c = Factory.instance().createCore(null, null, applicationContext)
            core = c
            c.addListener(object : CoreListenerStub() {
                override fun onAccountRegistrationStateChanged(core: Core, account: Account, state: RegistrationState, message: String) {
                    runOnUiThread {
                        val id = sipIdForAccount(account)
                        val label = when (state) {
                            RegistrationState.Ok -> "Online"
                            RegistrationState.Progress -> "Registering…"
                            RegistrationState.Failed -> "Failed"
                            else -> "Offline"
                        }
                        if (id != null) {
                            sipStates = sipStates + (id to label)
                            refreshSipGlobalState()
                        }
                    }
                }
                override fun onCallStateChanged(core: Core, call: Call, state: Call.State, message: String) {
                    runOnUiThread {
                        if (state == Call.State.IncomingReceived) {
                            val remote = call.remoteAddress?.username ?: call.remoteAddressAsString.orEmpty()
                            if (isBlockedNumber(remote)) { try { call.terminate() } catch (_: Exception) { }; return@runOnUiThread }
                        }
                        if (state == Call.State.StreamsRunning) {
                            val autoRec = getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("auto_record", true)
                            if (autoRec && !sipRecordingActive) { try { call.startRecording(); sipRecordingActive = true; callRecording = true } catch (_: Exception) { } }
                        }
                        if (state == Call.State.End || state == Call.State.Error || state == Call.State.Released) {
                            if (sipRecordingActive) { try { call.stopRecording() } catch (_: Exception) { }; sipRecordingActive = false; callRecording = false }
                            saveSipCall(call)
                            callEndedTick++
                            // Surface the real SIP failure reason (e.g. Not Found / Request Timeout)
                            // so a failed outgoing call can be diagnosed instead of silently ending.
                            if (state == Call.State.Error && call.dir == Call.Dir.Outgoing) {
                                errorMessage = "SIP call failed: ${message.ifBlank { "no response from server" }}"
                            }
                        }
                        activeCall = if (state == Call.State.End || state == Call.State.Error || state == Call.State.Released) null else call
                        if (state == Call.State.IncomingReceived) {
                            activeCallName = call.remoteAddress?.displayName?.takeIf { it.isNotBlank() } ?: "Incoming caller"
                            activeNumber = call.remoteAddress?.username ?: call.remoteAddressAsString.orEmpty()
                        }
                        callState = when (state) {
                            Call.State.IncomingReceived -> "Incoming SIP call"
                            Call.State.OutgoingInit, Call.State.OutgoingProgress, Call.State.OutgoingRinging -> "Calling…"
                            Call.State.Connected -> "Connected"
                            Call.State.StreamsRunning -> "In call"
                            Call.State.End, Call.State.Released -> "Call ended"
                            Call.State.Error -> "Call failed: $message"
                            else -> callState
                        }
                    }
                }
            })
            c.start()
            applyAudioSettings()
        } catch (e: Exception) {
            errorMessage = "VoIP engine couldn't start: ${e.message ?: "unknown error"}"
        }
    }

    // ---- SIP accounts (multi-account) ----
    fun loadSipAccounts(): List<SipAccount> {
        val prefs = getSharedPreferences("callerx", Context.MODE_PRIVATE)
        val raw = prefs.getString("sip_accounts", null)
        if (!raw.isNullOrBlank()) {
            try {
                val arr = org.json.JSONArray(raw)
                val list = (0 until arr.length()).mapNotNull { i -> try { sipAccountFromJson(arr.getJSONObject(i)) } catch (_: Exception) { null } }
                if (list.isNotEmpty()) return list
            } catch (_: Exception) { }
        }
        // Migrate the old single account (username/domain/port/transport/display name).
        // Its password was never saved, so the migrated account needs its password re-entered once.
        val user = prefs.getString("user", "") ?: ""
        val domain = prefs.getString("domain", "") ?: ""
        if (user.isBlank() || domain.isBlank()) return emptyList()
        val migrated = SipAccount(
            id = java.util.UUID.randomUUID().toString(),
            name = (prefs.getString("display_name", "") ?: "").ifBlank { user },
            username = user, password = "",
            domain = domain,
            port = prefs.getString("port", "5060") ?: "5060",
            transport = prefs.getString("transport", "UDP") ?: "UDP",
            proxy = "", displayName = prefs.getString("display_name", "") ?: "",
            autoBoot = true, enabled = true, isDefault = true
        )
        saveSipAccounts(listOf(migrated))
        return listOf(migrated)
    }

    fun saveSipAccounts(list: List<SipAccount>) {
        val arr = org.json.JSONArray()
        list.forEach { arr.put(sipAccountToJson(it)) }
        val prefs = getSharedPreferences("callerx", Context.MODE_PRIVATE)
        prefs.edit().putString("sip_accounts", arr.toString()).apply()
        // Keep the legacy keys in sync with the default account (Settings subtitle / call sheet).
        val def = list.firstOrNull { it.isDefault } ?: list.firstOrNull()
        if (def != null) {
            prefs.edit().putString("user", def.username).putString("domain", def.domain).putString("port", def.port).putString("transport", def.transport).putString("display_name", def.displayName).apply()
        }
        sipTick++
    }

    fun defaultSipAccount(): SipAccount? {
        val list = loadSipAccounts()
        return list.firstOrNull { it.isDefault && it.enabled } ?: list.firstOrNull { it.enabled }
    }

    private fun sipIdForAccount(account: Account): String? {
        val ident = try { account.params?.identityAddress } catch (_: Exception) { null } ?: return null
        val u = try { ident.username } catch (_: Exception) { null } ?: return null
        val d = try { ident.domain } catch (_: Exception) { null } ?: return null
        return loadSipAccounts().firstOrNull {
            it.username.trim() == u && it.domain.trim().removePrefix("sip:").substringBefore(':').substringBefore(';') == d
        }?.id
    }

    private fun refreshSipGlobalState() {
        val defState = defaultSipAccount()?.let { sipStates[it.id] }
        registered = defState == "Online"
        registrationMessage = when (defState) {
            "Online" -> "SIP Online"
            "Registering…" -> "Registering…"
            "Failed" -> "SIP Registration Failed"
            else -> "SIP Offline"
        }
    }

    // (Re)builds every SIP account from storage and registers the enabled ones.
    // On app start only Auto-Boot accounts are registered; the list screen registers all enabled ones.
    fun registerAllSipAccounts(onlyAutoBoot: Boolean = false) {
        val c = core ?: run { initializeLinphone(); core } ?: return
        try {
            c.clearAccounts()
            c.clearAllAuthInfo()
            val all = loadSipAccounts()
            val ids = all.map { it.id }.toSet()
            sipStates = sipStates.filterKeys { it in ids }
            val accounts = all.filter {
                it.enabled && it.username.isNotBlank() && it.domain.isNotBlank() && it.password.isNotBlank() && (!onlyAutoBoot || it.autoBoot)
            }
            if (accounts.isEmpty()) {
                c.defaultAccount = null
                registered = false
                registrationMessage = "SIP Offline"
                return
            }
            registrationMessage = "Registering…"
            var def: Account? = null
            accounts.forEach { acct ->
                val acc = createSipAccount(c, acct) ?: return@forEach
                c.addAccount(acc)
                if (acct.isDefault) def = acc
            }
            c.defaultAccount = def ?: c.accountList.firstOrNull()
            applyAudioSettings()
        } catch (e: Exception) {
            registered = false
            registrationMessage = "SIP Offline"
            errorMessage = "SIP setup failed: ${e.message ?: "check the account details"}"
        }
    }

    private fun createSipAccount(c: Core, acct: SipAccount): Account? {
        return try {
            val cleanDomain = acct.domain.trim().removePrefix("sip:").substringBefore(';')
            val port = acct.port.trim().ifBlank { "5060" }
            val transport = acct.transport.trim().ifBlank { "UDP" }.lowercase()
            val auth = Factory.instance().createAuthInfo(acct.username.trim(), null, acct.password, null, null, cleanDomain)
            val params = c.createAccountParams()
            val identity = Factory.instance().createAddress("sip:${acct.username.trim()}@$cleanDomain")
            if (acct.displayName.isNotBlank()) { try { identity?.displayName = acct.displayName.trim() } catch (_: Exception) { } }
            val server = Factory.instance().createAddress("sip:$cleanDomain:$port;transport=$transport")
            params.setIdentityAddress(identity)
            params.setServerAddress(server)
            params.setRegisterEnabled(true)
            // Only use an explicit route when the user entered a Proxy. Otherwise leave
            // the route unset, so the INVITE goes to the dialled address the standard
            // way (the same as other SIP apps, and as CallerX did before). Forcing the
            // registrar as the only route broke outgoing calls on this account.
            val proxy = acct.proxy.trim()
            if (proxy.isNotBlank()) {
                val route = try { Factory.instance().createAddress(if (proxy.startsWith("sip:")) proxy else "sip:$proxy") } catch (_: Exception) { null }
                if (route != null) params.setRoutesAddresses(arrayOf(route))
            }
            val account = c.createAccount(params)
            c.addAuthInfo(auth)
            account
        } catch (_: Exception) { null }
    }

    fun unregisterAllSip() {
        try {
            val c = core ?: return
            c.clearAccounts()
            c.clearAllAuthInfo()
            c.defaultAccount = null
            sipStates = emptyMap()
            registered = false
            registrationMessage = "SIP Offline"
        } catch (_: Exception) { }
    }

    fun toast(msg: String) {
        try { android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show() } catch (_: Exception) { }
    }

    fun requestPermission(vararg perms: String) {
        try { runtimePermissionLauncher.launch(arrayOf(*perms)) } catch (_: Exception) { }
    }

    fun openOverlaySettings() {
        try {
            val intent = Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (_: Exception) { errorMessage = "Could not open the overlay permission settings." }
    }

    fun isBlockedNumber(number: String): Boolean {
        val digits = number.filter { it.isDigit() }.takeLast(11)
        if (digits.isEmpty()) return false
        val blocked = getSharedPreferences("callerx", Context.MODE_PRIVATE).getStringSet("blocked_numbers", emptySet()) ?: emptySet()
        return blocked.any { entry ->
            val b = entry.substringBefore("|").filter { it.isDigit() }.takeLast(11)
            b.isNotEmpty() && (b == digits || (b.length >= 10 && digits.length >= 10 && b.takeLast(10) == digits.takeLast(10)))
        }
    }

    // Contact helpers for the Contact Details screen (real device data)
    fun contactIdForNumber(number: String): Long {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return 0
        return try {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
            contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup._ID), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getLong(0) else 0
            } ?: 0
        } catch (_: Exception) { 0 }
    }

    fun contactStarred(contactId: Long): Boolean {
        if (contactId == 0L) return false
        return try {
            contentResolver.query(ContactsContract.Contacts.CONTENT_URI, arrayOf(ContactsContract.Contacts.STARRED), "${ContactsContract.Contacts._ID}=?", arrayOf(contactId.toString()), null)?.use { c ->
                c.moveToFirst() && c.getInt(0) == 1
            } ?: false
        } catch (_: Exception) { false }
    }

    fun setContactStarred(contactId: Long, starred: Boolean) {
        if (contactId == 0L) return
        try {
            val values = android.content.ContentValues().apply { put(ContactsContract.Contacts.STARRED, if (starred) 1 else 0) }
            contentResolver.update(ContactsContract.Contacts.CONTENT_URI, values, "${ContactsContract.Contacts._ID}=?", arrayOf(contactId.toString()))
            resumeTick++
        } catch (_: Exception) { }
    }

    fun contactEmail(number: String): String? {
        val id = contactIdForNumber(number)
        if (id == 0L) return null
        return try {
            contentResolver.query(ContactsContract.CommonDataKinds.Email.CONTENT_URI, arrayOf(ContactsContract.CommonDataKinds.Email.ADDRESS), "${ContactsContract.CommonDataKinds.Email.CONTACT_ID}=?", arrayOf(id.toString()), null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (_: Exception) { null }
    }

    fun openContactEditor(contactId: Long, lookupKey: String) {
        try {
            val uri = if (lookupKey.isNotBlank()) ContactsContract.Contacts.getLookupUri(contactId, lookupKey) else android.content.ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contactId)
            val intent = Intent(Intent.ACTION_EDIT, uri)
            startActivity(intent)
        } catch (_: Exception) { toast("Could not open the contact editor.") }
    }

    fun openWhatsApp(number: String) {
        try {
            val digits = number.filter { it.isDigit() }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits"))
            startActivity(intent)
        } catch (_: Exception) { toast("WhatsApp could not be opened.") }
    }

    fun openSms(number: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number"))
            startActivity(intent)
        } catch (_: Exception) { toast("Could not open messages.") }
    }

    fun openEmail(email: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
            startActivity(intent)
        } catch (_: Exception) { toast("Could not open the email app.") }
    }

    fun copyText(text: String, label: String) {
        try {
            val cm = getSystemService(android.content.ClipboardManager::class.java)
            cm?.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
            toast("Copied: $text")
        } catch (_: Exception) { }
    }

    fun setBlocked(number: String, label: String, blocked: Boolean) {
        val prefs = getSharedPreferences("callerx", Context.MODE_PRIVATE)
        val current = prefs.getStringSet("blocked_numbers", emptySet())?.toMutableSet() ?: mutableSetOf()
        val digits = number.filter { it.isDigit() }.takeLast(11)
        current.removeAll { it.substringBefore("|").filter { ch -> ch.isDigit() }.takeLast(11) == digits }
        if (blocked) current.add("$number|$label")
        prefs.edit().putStringSet("blocked_numbers", current).apply()
        resumeTick++
    }

    fun recordingFiles(): List<java.io.File> {
        return try {
            val dir = java.io.File(filesDir, "recordings")
            if (!dir.exists()) emptyList()
            else dir.listFiles()?.filter { it.isFile && (it.name.endsWith(".wav", true) || it.name.endsWith(".mka", true)) }?.sortedByDescending { it.lastModified() } ?: emptyList()
        } catch (_: Exception) { emptyList() }
    }

    private var sipRecordingActive = false

    private fun recordFileForCall(): String? {
        return try {
            val dir = java.io.File(filesDir, "recordings").apply { mkdirs() }
            java.io.File(dir, "CallerX-${System.currentTimeMillis()}.wav").absolutePath
        } catch (_: Exception) { null }
    }

    private var sipLogDoneFor: Call? = null

    // Saves a finished SIP call into the local call history so it shows in
    // Recents with a "SIP" badge (SIP calls never reach the Android CallLog).
    private fun saveSipCall(call: Call) {
        try {
            if (sipLogDoneFor === call) return
            sipLogDoneFor = call
            val number = call.remoteAddress?.username ?: call.remoteAddressAsString.orEmpty()
            if (number.isBlank()) return
            val duration = try { call.duration } catch (_: Exception) { 0 }
            val type = when {
                call.dir == Call.Dir.Outgoing -> CallLog.Calls.OUTGOING_TYPE
                duration > 0 -> CallLog.Calls.INCOMING_TYPE
                else -> CallLog.Calls.MISSED_TYPE
            }
            val name = activeCallName.takeIf { it.isNotBlank() && it != "Incoming caller" }?.replace("|", "") ?: number
            val prefs = getSharedPreferences("callerx", Context.MODE_PRIVATE)
            val existing = (prefs.getStringSet("sip_call_log", emptySet()) ?: emptySet()).toMutableSet()
            existing.add("${System.currentTimeMillis()}|$number|$type|$duration|$name")
            val capped = existing.sortedByDescending { it.substringBefore("|").toLongOrNull() ?: 0L }.take(100).toSet()
            prefs.edit().putStringSet("sip_call_log", capped).apply()
            resumeTick++
        } catch (_: Exception) { }
    }

    // Applies the saved Audio & Codec settings to the Linphone core.
    fun applyAudioSettings() {
        val c = core ?: return
        val prefs = getSharedPreferences("callerx", Context.MODE_PRIVATE)
        try {
            val enabled = prefs.getStringSet("audio_codecs", setOf("opus", "G722", "PCMU")) ?: setOf("opus", "G722", "PCMU")
            val enabledLower = enabled.map { it.lowercase() }.toSet()
            try {
                c.audioPayloadTypes.forEach { pt ->
                    pt.enable(enabledLower.contains(pt.mimeType.lowercase()))
                }
            } catch (_: Exception) { }
            try { c.setEchoCancellationEnabled(prefs.getBoolean("audio_echo", true)) } catch (_: Exception) { }
            try { c.config?.setInt("sound", "noise_suppression", if (prefs.getBoolean("audio_noise", true)) 1 else 0) } catch (_: Exception) { }
            try { c.micGainDb = prefs.getFloat("audio_mic_gain", 2f) } catch (_: Exception) { }
        } catch (_: Exception) { }
    }

    // Battery Saver: pause the SIP core while the screen is off, resume when it turns on.
    private val screenReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val mode = getSharedPreferences("callerx", Context.MODE_PRIVATE).getString("power_mode", "Unrestricted") ?: "Unrestricted"
            if (mode != "Battery Saver") return
            try {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_OFF -> core?.stop()
                    Intent.ACTION_SCREEN_ON -> { core?.start(); applyAudioSettings() }
                }
            } catch (_: Exception) { }
        }
    }

    fun startSipCall(number: String, name: String) {
        activeCallSource = "SIP VOIP · HD AUDIO"
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            activeNumber = number; activeCallName = name
            micPermission.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        val c = core ?: return
        try {
            val clean = number.trim().replace(" ", "").replace("-", "")
            val domain = c.defaultAccount?.params?.identityAddress?.domain.orEmpty()
            val target = if (clean.startsWith("sip:") || clean.contains("@")) clean else "sip:$clean@$domain"
            val address = c.interpretUrl(target)
            if (address == null) { errorMessage = "Enter a valid SIP address or register a SIP account first."; return }
            activeCallName = name
            try {
                val params = c.createCallParams(null)
                params?.setVideoEnabled(false)
                recordFileForCall()?.let { params?.setRecordFile(it) }
                activeCall = if (params != null) c.inviteAddressWithParams(address, params) else c.inviteAddress(address)
            } catch (_: Exception) {
                activeCall = c.inviteAddress(address)
            }
            callState = "Calling…"
        } catch (e: Exception) { errorMessage = "Call could not start: ${e.message ?: "network unavailable"}" }
    }

    fun answerCall() {
        try {
            core?.currentCall?.let { call ->
                try {
                    val params = core?.createCallParams(call)
                    params?.setVideoEnabled(false)
                    recordFileForCall()?.let { params?.setRecordFile(it) }
                    if (params != null) call.acceptWithParams(params) else call.accept()
                } catch (_: Exception) { call.accept() }
            }
        } catch (e: Exception) { errorMessage = "Could not answer call: ${e.message}" }
    }
    fun answerCellCall() { try { TelecomCallBridge.currentCall?.answer(0) } catch (e: Exception) { errorMessage = "Could not answer call: ${e.message}" } }
    fun endCellCall() { try { TelecomCallBridge.currentCall?.disconnect() } catch (e: Exception) { errorMessage = "Could not end call: ${e.message}" } }
    fun endCall() { try { core?.currentCall?.terminate() ?: core?.terminateAllCalls() } catch (_: Exception) { core?.terminateAllCalls() } }
    fun toggleMute(muted: Boolean) {
        if (TelecomCallBridge.currentCall != null) { TelecomCallBridge.service?.setMuted(muted); return }
        core?.currentCall?.microphoneMuted = muted
    }
    fun toggleHold(held: Boolean) {
        try {
            if (TelecomCallBridge.currentCall != null) { if (held) TelecomCallBridge.currentCall?.hold() else TelecomCallBridge.currentCall?.unhold() }
            else core?.currentCall?.let { if (held) it.pause() else it.resume() }
        } catch (e: Exception) { errorMessage = "Could not ${if (held) "hold" else "resume"} call: ${e.message}" }
    }

    fun setSpeaker(enabled: Boolean) {
        if (TelecomCallBridge.currentCall != null) { TelecomCallBridge.service?.setAudioRoute(if (enabled) android.telecom.CallAudioState.ROUTE_SPEAKER else android.telecom.CallAudioState.ROUTE_EARPIECE); return }
        try {
            val c = core ?: return
            val speaker = c.audioDevices.firstOrNull { if (enabled) it.type == AudioDevice.Type.Speaker else it.type == AudioDevice.Type.Earpiece }
            if (speaker != null) c.outputAudioDevice = speaker
        } catch (_: Exception) { }
    }

    // ---- Call controls shared by the call screen and the notification actions ----
    fun toggleCallMute() {
        callMuted = !callMuted
        toggleMute(callMuted)
    }

    fun toggleCallSpeaker() {
        callSpeaker = !callSpeaker
        setSpeaker(callSpeaker)
    }

    // ---- In-call options, Linphone-style: record toggle, DTMF keypad, blind transfer ----
    fun toggleCallRecording() {
        try {
            val call = core?.currentCall ?: return
            if (callRecording || call.params?.isRecording == true) {
                try { call.stopRecording() } catch (_: Exception) { }
                sipRecordingActive = false
                callRecording = false
            } else {
                try { call.startRecording(); sipRecordingActive = true; callRecording = true } catch (_: Exception) { errorMessage = "Could not start recording." }
            }
        } catch (_: Exception) { }
    }

    fun sendDtmf(digit: String) {
        if (digit.isEmpty()) return
        try {
            val cellCall = TelecomCallBridge.currentCall
            if (cellCall != null) {
                try {
                    cellCall.playDtmfTone(digit[0])
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ try { cellCall.stopDtmfTone() } catch (_: Exception) { } }, 200)
                } catch (_: Exception) { }
                return
            }
            try { core?.currentCall?.sendDtmf(digit[0]) } catch (_: Exception) { }
        } catch (_: Exception) { }
    }

    fun transferSipCall(number: String) {
        try {
            val c = core ?: run { errorMessage = "SIP is not ready."; return }
            val call = c.currentCall ?: run { errorMessage = "No active SIP call to transfer."; return }
            val clean = number.trim().replace(" ", "").replace("-", "")
            if (clean.isBlank()) { errorMessage = "Enter a number to transfer to."; return }
            val domain = c.defaultAccount?.params?.identityAddress?.domain.orEmpty()
            val target = if (clean.startsWith("sip:") || clean.contains("@")) clean else "sip:$clean@$domain"
            val address = c.interpretUrl(target)
            if (address == null) { errorMessage = "Enter a valid SIP address to transfer to."; return }
            if (call.transferTo(address) != 0) errorMessage = "Call transfer failed."
        } catch (e: Exception) { errorMessage = "Call transfer failed: ${e.message ?: "unknown error"}" }
    }

    fun endActiveCall() {
        if (TelecomCallBridge.currentCall != null) endCellCall() else endCall()
        callMuted = false
        callSpeaker = false
        callRecording = false
        callEndedTick++
        cancelCallNotification()
    }

    fun answerActiveCall() {
        if (TelecomCallBridge.currentCall != null) answerCellCall() else answerCall()
    }

    // ---- Ongoing-call notification (notification bar) ----
    private fun ensureCallChannel() {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O) return
        try {
            val mgr = getSystemService(android.app.NotificationManager::class.java)
            if (mgr?.getNotificationChannel(CALL_CHANNEL_ID) == null) {
                val channel = android.app.NotificationChannel(CALL_CHANNEL_ID, "Ongoing calls", android.app.NotificationManager.IMPORTANCE_LOW)
                channel.description = "Shows the ongoing call with speaker, mute and end actions"
                channel.setShowBadge(false)
                mgr?.createNotificationChannel(channel)
            }
        } catch (_: Exception) { }
    }

    fun showCallNotification(name: String, number: String, state: String, source: String) {
        // Never show a notification for a call that already ended.
        if (state == "Call ended" || state.startsWith("Call failed")) { cancelCallNotification(); return }
        try {
            ensureCallChannel()
            val incoming = state.startsWith("Incoming", ignoreCase = true)
            val contentIntent = android.app.PendingIntent.getActivity(
                this, 0,
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP).putExtra("callerx_open_call", true),
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            fun actionIntent(action: String): android.app.PendingIntent {
                return android.app.PendingIntent.getBroadcast(
                    this, action.hashCode(),
                    Intent(action).setPackage(packageName),
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )
            }
            val builder = androidx.core.app.NotificationCompat.Builder(this, CALL_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_call)
                .setContentTitle(if (name.isNotBlank()) name else number)
                .setContentText("$source · $state")
                .setSubText(number)
                .setContentIntent(contentIntent)
                .setOngoing(true)
                .setAutoCancel(false)
                .setOnlyAlertOnce(true)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_LOW)
            if (incoming) {
                builder.addAction(0, "Answer", actionIntent(ACTION_CALL_ANSWER))
                builder.addAction(0, "Decline", actionIntent(ACTION_CALL_END))
            } else {
                builder.addAction(0, if (callMuted) "Unmute" else "Mute", actionIntent(ACTION_CALL_MUTE))
                builder.addAction(0, if (callSpeaker) "Speaker off" else "Speaker", actionIntent(ACTION_CALL_SPEAKER))
                builder.addAction(0, "End call", actionIntent(ACTION_CALL_END))
            }
            androidx.core.app.NotificationManagerCompat.from(this).notify(CALL_NOTIFICATION_ID, builder.build())
        } catch (_: Exception) { }
    }

    fun cancelCallNotification() {
        try { androidx.core.app.NotificationManagerCompat.from(this).cancel(CALL_NOTIFICATION_ID) } catch (_: Exception) { }
    }

    override fun onDestroy() {
        try { unregisterReceiver(screenReceiver) } catch (_: Exception) { }
        try { unregisterReceiver(callActionReceiver) } catch (_: Exception) { }
        try { cancelCallNotification() } catch (_: Exception) { }
        try { core?.stop() } catch (_: Exception) { }
        core = null
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CallerXApp(activity: MainActivity) {
    var tab by remember { mutableStateOf("Calls") }
    var screen by remember { mutableStateOf("home") }
    var filter by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Person?>(null) }
    var contacts by remember { mutableStateOf(emptyList<Person>()) }
    var recentCalls by remember { mutableStateOf(emptyList<Person>()) }
    var messages by remember { mutableStateOf(emptyList<Pair<String,String>>()) }
    var dark by remember { mutableStateOf(false) }
    var accent by remember { mutableIntStateOf(0) }
    var number by remember { mutableStateOf("") }
    var keypadOpen by remember { mutableStateOf(false) }
    var showCallSheet by remember { mutableStateOf(false) }
    var editingSipId by remember { mutableStateOf<String?>(null) }
    var showError by remember { mutableStateOf(false) }
    var showPermissionWelcome by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    LaunchedEffect(activity.resumeTick) {
        contacts = loadContacts(context)
        val sipCalls = loadSipCallLog(context).map { p ->
            val match = contacts.firstOrNull { c ->
                val d1 = normalizeDigits(c.number); val d2 = normalizeDigits(p.number)
                d1.isNotBlank() && d1 == d2
            }
            if (match != null) p.copy(name = match.name, initials = match.initials) else p
        }
        recentCalls = (loadCallLog(context) + sipCalls).sortedByDescending { it.dateMs }
        messages = loadSms(context)
        dark = prefs.getBoolean("dark", false)
        accent = prefs.getInt("accent", 0)
        showPermissionWelcome = !prefs.getBoolean("permission-intro-seen", false)
    }
    LaunchedEffect(activity.dialIntentNumber) { if (activity.dialIntentNumber.isNotBlank()) { number = activity.dialIntentNumber; screen = "dialer"; activity.dialIntentNumber = "" } }
    LaunchedEffect(activity.errorMessage) { if (activity.errorMessage.isNotBlank()) showError = true }
    LaunchedEffect(activity.callState, activity.callUiRequested, TelecomCallBridge.state) {
        if (activity.callState == "Incoming SIP call" || activity.callUiRequested || TelecomCallBridge.state == "Incoming cellular call") {
            screen = "call"
            if (TelecomCallBridge.currentCall != null) { activity.activeNumber = TelecomCallBridge.remoteNumber; activity.activeCallName = "Phone call"; activity.activeCallSource = TelecomCallBridge.source }
            activity.callUiRequested = false
        }
    }
    // "Ask before each call": when off, call straight away with the default line
    // (registered SIP first, then SIM 1, then SIM 2) instead of showing the sheet.
    // Calls always go from the global default line (Settings > Default line for calls:
    // SIP / SIM 1 / SIM 2) when "Ask before each call" is off, so the line never has
    // to be picked again. A per-contact default still wins while asking is on.
    fun startCallFlow(person: Person) {
        val ask = prefs.getBoolean("setting:Ask before each call", true)
        val dialed = person.number
        if (!ask) {
            val defaultLine = prefs.getString("default_line", "") ?: ""
            val usedDefault = when (defaultLine) {
                "SIP" -> if (activity.registered) {
                    activity.activeNumber = dialed; activity.activeCallName = person.name
                    activity.startSipCall(dialed, person.name); screen = "call"; true
                } else false
                "SIM 1" -> if (prefs.getBoolean("setting:SIM 1", true)) {
                    activity.startCellCall(dialed, 0); screen = "home"; true
                } else false
                "SIM 2" -> if (prefs.getBoolean("setting:SIM 2", true)) {
                    activity.startCellCall(dialed, 1); screen = "home"; true
                } else false
                else -> false
            }
            if (usedDefault) return
            if (defaultLine.isNotBlank()) {
                // Default line is set but unavailable right now (e.g. SIP offline):
                // let the user pick a line just this once.
                selected = person
                showCallSheet = true
                return
            }
            // No default line set: first available line (SIP if registered, then SIM 1, then SIM 2).
            if (activity.registered) {
                activity.activeNumber = dialed; activity.activeCallName = person.name
                activity.startSipCall(dialed, person.name); screen = "call"
            } else if (prefs.getBoolean("setting:SIM 1", true)) {
                activity.startCellCall(dialed, 0); screen = "home"
            } else if (prefs.getBoolean("setting:SIM 2", true)) {
                activity.startCellCall(dialed, 1); screen = "home"
            } else {
                activity.errorMessage = "Enable SIM 1, SIM 2 or register SIP to make calls."
            }
            return
        }
        val digits = normalizeDigits(person.number)
        val defaultLine = if (digits.isNotBlank()) prefs.getString("default_line:$digits", null) else null
        when (defaultLine) {
            "SIP" -> if (activity.registered) {
                activity.activeNumber = dialed; activity.activeCallName = person.name
                activity.startSipCall(dialed, person.name); screen = "call"
                return
            }
            "SIM 1" -> if (prefs.getBoolean("setting:SIM 1", true)) {
                activity.startCellCall(dialed, 0); screen = "home"
                return
            }
            "SIM 2" -> if (prefs.getBoolean("setting:SIM 2", true)) {
                activity.startCellCall(dialed, 1); screen = "home"
                return
            }
        }
        selected = person
        showCallSheet = true
    }
    val color = Palette[accent.coerceIn(Palette.indices)]
    val scheme = if (dark) darkColorScheme(primary = color, secondary = color, background = Color(0xFF101318), surface = Color(0xFF1B2027))
        else lightColorScheme(primary = color, secondary = color, background = Color(0xFFF6F8FA), surface = Color.White)
    val isCellCall = TelecomCallBridge.currentCall != null
    val visibleCallState = if (isCellCall) TelecomCallBridge.state else activity.callState
    val visibleCallName = if (isCellCall) "Phone call" else activity.activeCallName.ifBlank { selected?.name ?: "CallerX contact" }
    val visibleCallNumber = if (isCellCall) TelecomCallBridge.remoteNumber else activity.activeNumber.ifBlank { selected?.number ?: number }
    // When a call ends (either side hangs up, or End is tapped from the notification),
    // leave the call screen and show the call log.
    LaunchedEffect(activity.callEndedTick) {
        if (activity.callEndedTick > 0 && screen == "call") {
            screen = "home"; tab = "Calls"
        }
    }
    // Ongoing-call notification in the notification bar while a call is on screen.
    LaunchedEffect(screen, visibleCallState, visibleCallName, visibleCallNumber, activity.activeCallSource, activity.callMuted, activity.callSpeaker) {
        if (screen == "call") {
            activity.showCallNotification(visibleCallName, visibleCallNumber, visibleCallState, activity.activeCallSource)
        } else {
            activity.cancelCallNotification()
        }
    }
    MaterialTheme(colorScheme = scheme) {
        if (screen == "call") {
            NativeCallScreen(visibleCallName, visibleCallNumber, visibleCallState, activity.activeCallSource, dark, activity.callMuted, activity.callSpeaker,
                onTheme = { dark = it; prefs.edit().putBoolean("dark", it).apply() },
                onMute = { activity.toggleCallMute() }, onSpeaker = { activity.toggleCallSpeaker() },
                onHold = { held -> activity.toggleHold(held) }, onAnswer = { activity.answerActiveCall() },
                onDecline = { activity.endActiveCall(); screen = "home" },
                onEnd = { activity.endActiveCall(); activity.resumeTick++; screen = "home"; tab = "Calls" },
                isSip = !isCellCall, recording = activity.callRecording,
                onDtmf = { activity.sendDtmf(it) }, onRecord = { activity.toggleCallRecording() },
                onAddCall = { screen = "dialer" }, onTransfer = { activity.transferSipCall(it) })
        } else if (screen == "sip") {
            SipAccountsScreen(activity, onBack = { screen = "settings" }, onAdd = { editingSipId = null; screen = "sip_form" }, onEdit = { id -> editingSipId = id; screen = "sip_form" })
        } else if (screen == "sip_form") {
            SipAccountFormScreen(activity, editingId = editingSipId, onClose = { screen = "sip" })
        } else if (screen == "dialer") {
            DialerScreen(number, { number = it }, onBack = { screen = "home" }, onCall = { startCallFlow(Person("Dialed number", number, "?")) })
        } else if (screen == "profile") {
            ProfileScreen(onBack = { screen = "home" }, onTheme = { screen = "theme" }, onSettings = { screen = "settings" })
        } else if (screen == "audio") {
            AudioScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "recordings") {
            RecordingsScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "permissions") {
            PermissionsScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "blocked") {
            BlockedScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "power") {
            PowerScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "update") {
            UpdateScreen(activity, onBack = { screen = "settings" })
        } else if (screen == "theme") {
            ThemeScreen(accent, { accent = it; prefs.edit().putInt("accent", it).apply() }, onBack = { screen = "settings" })
        } else if (screen == "settings") {
            SettingsScreen(activity, dark, { dark = it; prefs.edit().putBoolean("dark", it).apply() }, accent, onSip = { screen = "sip" }, onTheme = { screen = "theme" }, onProfile = { screen = "profile" }, onAudio = { screen = "audio" }, onRecordings = { screen = "recordings" }, onPermissions = { screen = "permissions" }, onBlocked = { screen = "blocked" }, onPower = { screen = "power" }, onUpdate = { screen = "update" }, onBack = { screen = "home" })
        } else if (selected != null) {
            ContactDetailScreen(activity, selected!!, recentCalls, onBack = { selected = null }, onCall = { startCallFlow(selected!!) })
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                floatingActionButton = { },
                bottomBar = { NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    listOf("Calls" to Icons.Filled.Dialpad, "Contacts" to Icons.Filled.Contacts, "Messages" to Icons.AutoMirrored.Filled.Message, "Settings" to Icons.Filled.Settings).forEach { (label, icon) ->
                        NavigationBarItem(selected = tab == label, onClick = { tab = label; searchOpen = false; if (label != "Calls") keypadOpen = false }, icon = { Icon(icon, if (label == "Calls") "Keypad" else label) }, label = { Text(if (label == "Calls") "Keypad" else label) }, alwaysShowLabel = true)
                    }
                } }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    if (tab == "Settings") {
                        SettingsScreen(activity, dark, { dark = it; prefs.edit().putBoolean("dark", it).apply() }, accent, onSip = { screen = "sip" }, onTheme = { screen = "theme" }, onProfile = { screen = "profile" }, onAudio = { screen = "audio" }, onRecordings = { screen = "recordings" }, onPermissions = { screen = "permissions" }, onBlocked = { screen = "blocked" }, onPower = { screen = "power" }, onUpdate = { screen = "update" }, onBack = null)
                    } else {
                        Header(tab, activity.registrationMessage, searchOpen, { searchOpen = !searchOpen }, query, { query = it }, { screen = "profile" }, { screen = "sip" })
                        if (tab == "Calls") {
                            Box(Modifier.weight(1f)) {
                                Column(Modifier.fillMaxSize()) {
                            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { Text("Recents", fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp, color = MaterialTheme.colorScheme.primary); Text("SIM 1, SIM 2 & SIP Call History", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 2.dp)) }
                                IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" }) { Icon(Icons.Filled.Search, "Search calls", tint = Color(0xFF64748B)) }
                                IconButton(onClick = { filter = "All"; query = ""; searchOpen = false }) { Icon(Icons.Filled.Refresh, "Reset filters", tint = Color(0xFF64748B)) }
                            }
                            if (searchOpen) OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp), singleLine = true, placeholder = { Text("Search name or number") }, leadingIcon = { Icon(Icons.Filled.Search, null) })
                            Row(Modifier.fillMaxWidth().background(Color(0xFFF8FAFC)).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("All", "Missed", "Received", "Outgoing").forEach { label -> FilterChip(selected = filter == label, onClick = { filter = label }, label = { Text(label, maxLines = 1, fontSize = 12.sp) }, shape = RoundedCornerShape(18.dp)) }
                            }
                            val filtered = recentCalls.filter { person ->
                                val categoryMatches = when (filter) { "Outgoing" -> person.callType == CallLog.Calls.OUTGOING_TYPE; "Received" -> person.callType == CallLog.Calls.INCOMING_TYPE; "Missed" -> person.callType == CallLog.Calls.MISSED_TYPE; else -> true }
                                categoryMatches && (query.isBlank() || person.name.contains(query, true) || person.number.contains(query, true))
                            }
                            LazyColumn(Modifier.weight(if (keypadOpen) .55f else 1f), contentPadding = PaddingValues(bottom = 4.dp)) { if (filtered.isEmpty()) item { Text("No recent calls found on this device.", Modifier.fillMaxWidth().padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }; items(filtered) { person -> CallRow(person, color, onOpen = { selected = person }, onCall = { startCallFlow(person) }) } }
                            if (keypadOpen) KeypadPanel(number, onNumber = { number = it }, onCall = { startCallFlow(Person("Dialed number", number, "?")) }, onHide = { keypadOpen = false })
                                }
                                if (!keypadOpen) FloatingActionButton(onClick = { keypadOpen = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 14.dp), shape = RoundedCornerShape(16.dp), containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White, elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 5.dp)) { Icon(Icons.Filled.Dialpad, "Open keypad", modifier = Modifier.size(23.dp)) }
                            }
                        } else if (tab == "Contacts") {
                            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Contacts", Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" }) { Icon(if (searchOpen) Icons.Filled.Close else Icons.Filled.Search, if (searchOpen) "Close contact search" else "Search contacts", tint = Color(0xFF64748B)) }
                            }
                            if (searchOpen) OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), singleLine = true, placeholder = { Text("Search name or number") }, leadingIcon = { Icon(Icons.Filled.Search, null) })
                            val visibleContacts = contacts.filter { query.isBlank() || it.name.contains(query, true) || it.number.contains(query, true) }
                            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
                                item { SectionTitle("FAVORITES") }
                                items(visibleContacts.take(5)) { ContactRow(it, color, onOpen = { selected = it }, onCall = { startCallFlow(it) }) }
                                item { SectionTitle(if (query.isBlank()) "ALL CONTACTS" else "SEARCH RESULTS") }
                                if (visibleContacts.isEmpty()) item { Text("No matching contacts. Grant Contacts permission or add contacts to your device.", Modifier.fillMaxWidth().padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }; items(visibleContacts) { ContactRow(it, color, onOpen = { selected = it }, onCall = { startCallFlow(it) }) }
                            }
                        } else {
                            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 12.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Messages", Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { activity.markAllSmsRead() }) { Text("Read all", fontSize = 12.sp) }
                            }
                            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 20.dp)) {
                                if (messages.isEmpty()) item { Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) "No SMS messages found in the device inbox." else "SMS access is not granted. Android may restrict SMS inbox access unless CallerX is allowed by your device's SMS-app policy.", color = MaterialTheme.colorScheme.onSurfaceVariant); if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) TextButton(onClick = { activity.requestSmsPermission() }) { Text("Grant SMS access") } } }; itemsIndexed(messages) { i, row ->
                                    Row(Modifier.fillMaxWidth().clickable { }.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Avatar(row.first.take(1), color, 48); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(row.first, fontWeight = FontWeight.SemiBold); Text(row.second, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp) }; Text(if (i == 0) "10:12" else "Yesterday", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }; HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .45f))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showCallSheet && (screen == "home" || selected != null)) {
            val dialedPerson = selected ?: Person("Dialed number", number, "?")
            val dialedNumber = dialedPerson.number
            val dialedName = dialedPerson.name
            val simLines = remember { loadSimLines(context) }
            var setDefault by remember { mutableStateOf(false) }
            val sipUser = activity.defaultSipAccount()?.username ?: ""
            val isRegistered = activity.registered
            fun dialWith(method: String) {
                showCallSheet = false
                val digits = normalizeDigits(dialedNumber)
                if (setDefault && digits.isNotBlank()) {
                    prefs.edit().putString("default_line:$digits", method).apply()
                }
                when (method) {
                    "SIP" -> { activity.activeNumber = dialedNumber; activity.activeCallName = dialedName; activity.startSipCall(dialedNumber, dialedName); screen = "call" }
                    "SIM 1" -> { activity.startCellCall(dialedNumber, 0); screen = "home" }
                    else -> { activity.startCellCall(dialedNumber, 1); screen = "home" }
                }
            }
            androidx.compose.ui.window.Dialog(onDismissRequest = { showCallSheet = false }) {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text(if (dialedName.isBlank() || dialedName == "Dialed number") "Call from" else "Call \"$dialedName\" from", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(dialedNumber, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                        HorizontalDivider(Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .4f))
                        CallSheetRow(iconBg = Color(0xFF4F46E5), icon = Icons.Filled.Public, iconTint = Color.White, badgeNumber = null, badgeColor = Color.Transparent,
                            title = {
                                Text("SIP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(50), color = if (isRegistered) Color(0xFFD1FAE5) else MaterialTheme.colorScheme.surfaceVariant) {
                                    Row(Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(7.dp).clip(CircleShape).background(if (isRegistered) Color(0xFF10B981) else Color(0xFF94A3B8)))
                                        Spacer(Modifier.width(5.dp))
                                        Text(if (isRegistered) "Online · HD Audio" else "Offline", color = if (isRegistered) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            },
                            subtitle = sipUser.ifBlank { "No SIP account" },
                            onClick = { dialWith("SIP") })
                        Spacer(Modifier.height(12.dp))
                        if (prefs.getBoolean("setting:SIM 1", true)) {
                            val line1 = simLines.firstOrNull { it.slot == 0 }
                            CallSheetRow(iconBg = Color(0xFFDBEAFE), icon = Icons.Filled.Call, iconTint = Color(0xFF2563EB), badgeNumber = "1", badgeColor = Color(0xFF2563EB),
                                title = {
                                    Text("SIM 1", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    if (line1?.carrier?.isNotBlank() == true) { Spacer(Modifier.width(8.dp)); Text(line1.carrier, color = Color(0xFF2563EB), fontSize = 15.sp, fontWeight = FontWeight.Medium) }
                                },
                                subtitle = line1?.number.orEmpty(),
                                onClick = { dialWith("SIM 1") })
                            Spacer(Modifier.height(12.dp))
                        }
                        if (prefs.getBoolean("setting:SIM 2", true)) {
                            val line2 = simLines.firstOrNull { it.slot == 1 }
                            CallSheetRow(iconBg = Color(0xFFCCFBF1), icon = Icons.Filled.Call, iconTint = Color(0xFF0D9488), badgeNumber = "2", badgeColor = Color(0xFF0D9488),
                                title = {
                                    Text("SIM 2", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    if (line2?.carrier?.isNotBlank() == true) { Spacer(Modifier.width(8.dp)); Text(line2.carrier, color = Color(0xFF0D9488), fontSize = 15.sp, fontWeight = FontWeight.Medium) }
                                },
                                subtitle = line2?.number.orEmpty(),
                                onClick = { dialWith("SIM 2") })
                            Spacer(Modifier.height(12.dp))
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .4f))
                        Row(Modifier.fillMaxWidth().clickable { setDefault = !setDefault }.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = setDefault, onCheckedChange = { setDefault = it })
                            Spacer(Modifier.width(8.dp))
                            Text("Set default for this contact", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
        if (showError && activity.errorMessage.isNotBlank()) AlertDialog(onDismissRequest = { showError = false; activity.errorMessage = "" }, title = { Text("CallerX") }, text = { Text(activity.errorMessage) }, confirmButton = { TextButton(onClick = { showError = false; activity.errorMessage = "" }) { Text("OK") } })
        if (showPermissionWelcome) AlertDialog(
            onDismissRequest = { showPermissionWelcome = false; prefs.edit().putBoolean("permission-intro-seen", true).apply() },
            title = { Text("Allow CallerX permissions") },
            text = { Text("Phone access lets CallerX start SIM calls, call-log and contacts access enables device data, and microphone access enables SIP audio. Android will ask you separately for each permission.") },
            confirmButton = { TextButton(onClick = { showPermissionWelcome = false; prefs.edit().putBoolean("permission-intro-seen", true).apply(); activity.requestStartupPermissions() }) { Text("Continue") } },
            dismissButton = { TextButton(onClick = { showPermissionWelcome = false; prefs.edit().putBoolean("permission-intro-seen", true).apply() }) { Text("Not now") } }
        )
    }
}

@Composable private fun Header(tab: String, sip: String, searchOpen: Boolean, onSearch: () -> Unit, query: String, onQuery: (String) -> Unit, onProfile: () -> Unit, onSip: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 18.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.primary).clickable(onClick = onProfile), contentAlignment = Alignment.Center) { Text("C", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(9.dp)); Text("CallerX", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.2).sp)
            AssistChip(onClick = onSip, label = { Text(sip, color = Color(0xFF23745C), fontSize = 11.sp, fontWeight = FontWeight.Medium) }, leadingIcon = { Icon(Icons.Filled.Circle, null, tint = if (sip == "SIP Online") Color(0xFF22A06B) else Color(0xFFD64B4B), modifier = Modifier.size(8.dp)) }, colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFFECF8F1)))
        }
    }
}

@Composable private fun KeypadPanel(number: String, onNumber: (String) -> Unit, onCall: () -> Unit, onHide: () -> Unit) {
    val keys = listOf("1" to "", "2" to "ABC", "3" to "DEF", "4" to "GHI", "5" to "JKL", "6" to "MNO", "7" to "PQRS", "8" to "TUV", "9" to "WXYZ", "*" to "", "0" to "+", "#" to "")
    Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), shadowElevation = 8.dp) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().height(32.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text(number.ifBlank { " " }, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f), maxLines = 1)
                if (number.isNotEmpty()) IconButton(onClick = { onNumber(number.dropLast(1)) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.Backspace, "Delete digit", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            keys.chunked(3).forEach { row -> Row(Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically) { row.forEach { (digit, letters) -> Column(Modifier.weight(1f).fillMaxHeight().clickable { onNumber(number + digit) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text(digit, fontSize = 29.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 31.sp); if (letters.isNotEmpty()) Text(letters, fontSize = 9.sp, color = Color(0xFF579575), fontWeight = FontWeight.Bold, letterSpacing = 2.sp) } } } }
            Row(Modifier.fillMaxWidth().height(58.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                IconButton(onClick = onHide) { Icon(Icons.Filled.Dialpad, "Hide keypad", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                FilledIconButton(onClick = onCall, modifier = Modifier.size(58.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF20A45A), contentColor = Color.White)) { Icon(Icons.Filled.Call, "Call", modifier = Modifier.size(27.dp)) }
                IconButton(onClick = { if (number.isNotEmpty()) onNumber(number.dropLast(1)) }) { Icon(Icons.Filled.Backspace, "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@Composable private fun MediumBadge(medium: String) {
    val (label, color) = when (medium) {
        "SIM 1" -> "SIM 1" to Color(0xFF2563EB)
        "SIM 2" -> "SIM 2" to Color(0xFF0D9488)
        "SIP", "SIP VoIP" -> "SIP" to Color(0xFF7C3AED)
        "WhatsApp" -> "WhatsApp" to Color(0xFF047857)
        "Telegram" -> "Telegram" to Color(0xFF0369A1)
        else -> medium to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
}

@Composable private fun CallSheetRow(
    iconBg: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    badgeNumber: String?,
    badgeColor: Color,
    title: @Composable RowScope.() -> Unit,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(60.dp)) {
                Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(iconBg).align(Alignment.Center), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = iconTint, modifier = Modifier.size(26.dp))
                }
                if (badgeNumber != null) {
                    Box(Modifier.size(20.dp).clip(CircleShape).background(badgeColor).align(Alignment.TopEnd), contentAlignment = Alignment.Center) {
                        Text(badgeNumber, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) { title() }
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable private fun CallRow(person: Person, color: Color, onOpen: () -> Unit, onCall: () -> Unit) {
    val isMissed = person.callType == CallLog.Calls.MISSED_TYPE
    val isOutgoing = person.callType == CallLog.Calls.OUTGOING_TYPE
    val dirLabel = if (isMissed) "Missed call" else if (isOutgoing) "Outgoing call" else "Incoming call"
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(person.initials, contactColor(person.name), 48, Modifier.clickable(onClick = onOpen))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(person.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (isMissed) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface)
                    if (person.verified) { Spacer(Modifier.width(5.dp)); Icon(Icons.Filled.Verified, null, tint = color, modifier = Modifier.size(16.dp)) }
                    if (person.source.isNotBlank()) { Spacer(Modifier.width(6.dp)); MediumBadge(person.source) }
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                    Icon(Icons.Filled.AccessTime, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isMissed) "0 sec (Missed)" else formatDuration(person.durationSec), color = if (isMissed) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(" · $dirLabel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(person.time, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(onClick = onCall, modifier = Modifier.size(36.dp)) { Icon(Icons.Filled.Call, "Call", tint = color, modifier = Modifier.size(20.dp)) }
            }
        }
        HorizontalDivider(Modifier.padding(start = 76.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .42f))
    }
}

@Composable private fun ContactRow(person: Person, color: Color, onOpen: () -> Unit, onCall: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(person.initials, contactColor(person.name), 48, Modifier.clickable(onClick = onOpen))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(person.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (person.starred) { Spacer(Modifier.width(5.dp)); Icon(Icons.Filled.Star, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(15.dp)) }
                    if (person.spam) { Spacer(Modifier.width(6.dp)); Text("Spam", color = Color(0xFFC64646), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }
                Text(person.number, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
            }
            IconButton(onClick = onCall, modifier = Modifier.size(40.dp)) { Icon(Icons.Filled.Call, "Call", tint = color, modifier = Modifier.size(20.dp)) }
        }
        HorizontalDivider(Modifier.padding(start = 76.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .42f))
    }
}

@Composable private fun HistoryRow(person: Person) {
    val isMissed = person.callType == CallLog.Calls.MISSED_TYPE
    val isOutgoing = person.callType == CallLog.Calls.OUTGOING_TYPE
    val dirIcon = if (isMissed) Icons.Filled.PhoneMissed else if (isOutgoing) Icons.Filled.CallMade else Icons.Filled.CallReceived
    val dirColor = if (isMissed) Color(0xFFE11D48) else if (isOutgoing) Color(0xFF2563EB) else Color(0xFF059669)
    val dirLabel = if (isMissed) "Missed call" else if (isOutgoing) "Outgoing call" else "Incoming call"
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .6f)), contentAlignment = Alignment.Center) {
            Icon(dirIcon, dirLabel, tint = dirColor, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(dirLabel, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = if (isMissed) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface)
                if (person.source.isNotBlank()) { Spacer(Modifier.width(6.dp)); MediumBadge(person.source) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Icon(Icons.Filled.AccessTime, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isMissed) "0 sec (Missed)" else formatDuration(person.durationSec), color = if (isMissed) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
        Text(person.time, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable private fun Avatar(text: String, color: Color, size: Int, modifier: Modifier = Modifier) {
    Box(modifier.size(size.dp).clip(CircleShape).background(Brush.linearGradient(listOf(color, color.copy(alpha = .72f)))), contentAlignment = Alignment.Center) { Text(text.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size / 2.5f).sp) }
}
@Composable private fun SectionTitle(label: String) { Text(label, Modifier.fillMaxWidth().padding(start = 20.dp, top = 16.dp, bottom = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun SipAccountsScreen(activity: MainActivity, onBack: () -> Unit, onAdd: () -> Unit, onEdit: (String) -> Unit) {
    val tick = activity.sipTick
    val accounts = remember(tick) { activity.loadSipAccounts() }
    val states = activity.sipStates
    var confirmDelete by remember { mutableStateOf<SipAccount?>(null) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(top = 24.dp).padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFDBEAFE)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Dns, null, tint = Color(0xFF2563EB), modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text("SIP Account", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp), contentPadding = PaddingValues(vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("My SIP Accounts", fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = onAdd) {
                                Text("+ Add", color = Color(0xFF2563EB), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (accounts.isEmpty()) {
                            Text("No SIP account yet. Add your SIP account to make and receive internet calls.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                        } else {
                            accounts.forEach { acct ->
                                val state = states[acct.id] ?: "Offline"
                                val online = state == "Online"
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (acct.isDefault) Color(0xFFEAF1FE) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f),
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        // Tapping an account makes it the one used for outgoing calls.
                                        val updated = accounts.map { it.copy(isDefault = it.id == acct.id) }
                                        activity.saveSipAccounts(updated)
                                        activity.registerAllSipAccounts()
                                        activity.toast((acct.name.ifBlank { acct.username }) + " will be used for outgoing calls")
                                    }
                                ) {
                                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (online) {
                                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF16A34A), modifier = Modifier.size(26.dp))
                                        } else {
                                            Box(Modifier.size(26.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .5f), CircleShape))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(acct.name.ifBlank { acct.username }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            Text(
                                                ("${acct.username}@${acct.domain}").let { if (it.length > 30) it.take(27) + "…" else it },
                                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp
                                            )
                                            Text(
                                                when {
                                                    online && acct.isDefault -> "Connected · used for outgoing calls"
                                                    online -> "Connected"
                                                    state == "Registering…" -> "Registering…"
                                                    state == "Failed" -> "Registration failed"
                                                    !acct.enabled -> "Disabled"
                                                    acct.password.isBlank() -> "Password missing — tap Edit to add it"
                                                    else -> "Offline"
                                                },
                                                color = if (online) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 13.sp, fontWeight = if (online) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        }
                                        Switch(
                                            checked = acct.enabled,
                                            onCheckedChange = { on ->
                                                val updated = accounts.map { if (it.id == acct.id) it.copy(enabled = on) else it }
                                                activity.saveSipAccounts(updated)
                                                activity.registerAllSipAccounts()
                                            }
                                        )
                                        IconButton(onClick = { onEdit(acct.id) }) {
                                            Icon(Icons.Filled.Edit, "Edit", tint = Color(0xFF2563EB))
                                        }
                                        IconButton(onClick = { confirmDelete = acct }) {
                                            Icon(Icons.Filled.Delete, "Delete", tint = Color(0xFFDC2626))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text("Tap an account to use it for outgoing calls. Accounts stay connected after the app restarts when Auto-Boot is on.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (confirmDelete != null) {
        val acct = confirmDelete!!
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Delete SIP account?") },
            text = { Text("Remove \"" + acct.name.ifBlank { acct.username } + "\" (" + acct.username + "@" + acct.domain + ")?") },
            confirmButton = {
                TextButton(onClick = {
                    val updated = accounts.filter { it.id != acct.id }
                    // If the default was deleted, make the first remaining account the default.
                    val fixed = if (updated.none { it.isDefault } && updated.isNotEmpty()) updated.mapIndexed { i, a -> if (i == 0) a.copy(isDefault = true) else a } else updated
                    activity.saveSipAccounts(fixed)
                    activity.registerAllSipAccounts()
                    confirmDelete = null
                }) { Text("Delete", color = Color(0xFFDC2626)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable private fun SipAccountFormScreen(activity: MainActivity, editingId: String?, onClose: () -> Unit) {
    val existing = remember(editingId) { editingId?.let { id -> activity.loadSipAccounts().firstOrNull { it.id == id } } }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var username by remember { mutableStateOf(existing?.username ?: "") }
    var password by remember { mutableStateOf(existing?.password ?: "") }
    var passwordVisible by remember { mutableStateOf(false) }
    var domain by remember { mutableStateOf(existing?.domain ?: "") }
    var port by remember { mutableStateOf(existing?.port ?: "") }
    var transport by remember { mutableStateOf(existing?.transport ?: "UDP") }
    var proxy by remember { mutableStateOf(existing?.proxy ?: "") }
    var displayName by remember { mutableStateOf(existing?.displayName ?: "") }
    var autoBoot by remember { mutableStateOf(existing?.autoBoot ?: true) }
    var proxyOpen by remember { mutableStateOf(existing?.proxy?.isNotBlank() == true || existing?.displayName?.isNotBlank() == true) }
    val canSave = name.isNotBlank() && username.isNotBlank() && password.isNotBlank() && domain.isNotBlank()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(top = 24.dp).padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Close") }
            Text(if (existing == null) "Add SIP Account" else "Edit SIP Account", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp), contentPadding = PaddingValues(vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFDBEAFE)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Dns, null, tint = Color(0xFF2563EB), modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(if (existing == null) "New SIP Account" else "Edit SIP Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Extension, Domain & Protocol", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("Auto-Boot", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            Spacer(Modifier.width(8.dp))
                            Switch(checked = autoBoot, onCheckedChange = { autoBoot = it })
                        }
                        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Account Name *") }, singleLine = true)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(username, { username = it }, Modifier.weight(1f), label = { Text("Username *") }, singleLine = true)
                            OutlinedTextField(
                                password, { password = it }, Modifier.weight(1f), label = { Text("Password *") }, singleLine = true,
                                visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Show password")
                                    }
                                }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(domain, { domain = it }, Modifier.weight(1f), label = { Text("SIP Domain / IP *") }, singleLine = true)
                            OutlinedTextField(port, { port = it }, Modifier.weight(.45f), label = { Text("Port") }, singleLine = true)
                        }
                        Text("Port is 5060 when left empty.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf("UDP", "TCP", "TLS").forEach {
                                FilterChip(selected = transport == it, onClick = { transport = it }, label = { Text(if (it == "TLS") "TLS (Secure)" else it) })
                            }
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { proxyOpen = !proxyOpen }) {
                                Text("Proxy / Name " + if (proxyOpen) "▴" else "▾", color = Color(0xFF2563EB), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (proxyOpen) {
                            OutlinedTextField(proxy, { proxy = it }, Modifier.fillMaxWidth(), label = { Text("Proxy (optional)") }, singleLine = true)
                            OutlinedTextField(displayName, { displayName = it }, Modifier.fillMaxWidth(), label = { Text("Display Name (optional)") }, singleLine = true)
                            Text("Proxy is only needed when your provider gives a separate outbound proxy. Display Name is the name others see.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = {
                                val all = activity.loadSipAccounts().toMutableList()
                                val portValue = port.trim().ifBlank { "5060" }
                                if (existing == null) {
                                    val acct = SipAccount(
                                        id = java.util.UUID.randomUUID().toString(),
                                        name = name.trim(), username = username.trim(), password = password,
                                        domain = domain.trim(), port = portValue, transport = transport,
                                        proxy = proxy.trim(), displayName = displayName.trim(),
                                        autoBoot = autoBoot, enabled = true,
                                        isDefault = all.isEmpty()
                                    )
                                    all.add(acct)
                                } else {
                                    val idx = all.indexOfFirst { it.id == existing.id }
                                    if (idx >= 0) {
                                        all[idx] = existing.copy(
                                            name = name.trim(), username = username.trim(), password = password,
                                            domain = domain.trim(), port = portValue, transport = transport,
                                            proxy = proxy.trim(), displayName = displayName.trim(), autoBoot = autoBoot
                                        )
                                    }
                                }
                                activity.saveSipAccounts(all)
                                activity.registerAllSipAccounts()
                                activity.toast("SIP account saved — connecting…")
                                onClose()
                            },
                            enabled = canSave,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save & Connect SIP")
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun TopBar(title: String, onBack: () -> Unit) { Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(top = 24.dp).padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }; Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) } }

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable private fun SettingsScreen(
    activity: MainActivity,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    accent: Int,
    onSip: () -> Unit,
    onTheme: () -> Unit,
    onProfile: () -> Unit,
    onAudio: () -> Unit,
    onRecordings: () -> Unit,
    onPermissions: () -> Unit,
    onBlocked: () -> Unit,
    onPower: () -> Unit,
    onUpdate: () -> Unit,
    onBack: (() -> Unit)?
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    val accentColor = Palette[accent.coerceIn(Palette.indices)]
    fun iconBg(light: Color, tint: Color) = if (dark) tint.copy(alpha = 0.16f) else light

    var sim1 by remember { mutableStateOf(prefs.getBoolean("setting:SIM 1", true)) }
    var sim2 by remember { mutableStateOf(prefs.getBoolean("setting:SIM 2", true)) }
    var ask by remember { mutableStateOf(prefs.getBoolean("setting:Ask before each call", true)) }
    var defaultLine by remember { mutableStateOf(prefs.getString("default_line", "") ?: "") }
    var autoRec by remember { mutableStateOf(prefs.getBoolean("auto_record", true)) }

    val profileName = prefs.getString("profile_name", "Md Rean Islam") ?: "Md Rean Islam"
    val autoBackup = prefs.getBoolean("auto_backup", true)
    val sipDomain = activity.defaultSipAccount()?.domain ?: ""
    val powerMode = prefs.getString("power_mode", "Unrestricted") ?: "Unrestricted"
    val blockedCount = (prefs.getStringSet("blocked_numbers", emptySet()) ?: emptySet()).size
    val recCount = activity.recordingFiles().size
    val codecs = prefs.getStringSet("audio_codecs", setOf("opus", "G722", "PCMU")) ?: setOf("opus", "G722", "PCMU")
    val noiseOn = prefs.getBoolean("audio_noise", true)
    val codecNames = CodecPresets.filter { codecs.contains(it.mime) }.joinToString(", ") { it.label.substringBefore(" (").substringBefore(" ") }
    val audioSub = (if (codecNames.isBlank()) "PCMU" else codecNames) + " · " + if (noiseOn) "Noise suppression on" else "Standard audio"
    val themeName = ThemePresets[accent.coerceIn(ThemePresets.indices)].name

    fun setSim(which: Int, value: Boolean) {
        if (which == 1) { sim1 = value; prefs.edit().putBoolean("setting:SIM 1", value).apply() }
        else { sim2 = value; prefs.edit().putBoolean("setting:SIM 2", value).apply() }
        val s1 = if (which == 1) value else sim1
        val s2 = if (which == 2) value else sim2
        if (!s1 && !s2 && ask) {
            ask = false
            prefs.edit().putBoolean("setting:Ask before each call", false).apply()
            activity.toast("Both SIMs disabled · SIP will be used by default")
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(start = if (onBack != null) 4.dp else 20.dp, end = 20.dp, top = 20.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Column(Modifier.weight(1f)) {
                Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                Text("CallerX VoIP & Dual-SIM Preferences", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
            }
            val registered = activity.registered
            val pillBg = if (registered) Color(0xFFECFDF5) else MaterialTheme.colorScheme.surfaceVariant
            val pillFg = if (registered) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant
            Surface(shape = RoundedCornerShape(50), color = pillBg, border = androidx.compose.foundation.BorderStroke(1.dp, if (registered) Color(0xFFA7F3D0) else MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.clickable(onClick = onSip)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (registered) Color(0xFF10B981) else Color(0xFF94A3B8)))
                    Spacer(Modifier.width(6.dp))
                    Text(if (registered) "SIP Registered" else "SIP Offline", color = pillFg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .4f))
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 24.dp)) {
            stickyHeader {
                Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
                    SectionTitle("ACCOUNT")
                }
            }
            item {
                SettingRow(Icons.Filled.ManageAccounts, Color(0xFFDB2777), iconBg(Color(0xFFFCE7F3), Color(0xFFDB2777)),
                    "My Profile & User Account", "$profileName · Auto backup is ${if (autoBackup) "on" else "off"}", onProfile)
            }
            stickyHeader {
                Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
                    SectionTitle("VOIP & SIP")
                }
            }
            item {
                SettingRow(Icons.Filled.Dns, Color(0xFF2563EB), iconBg(Color(0xFFDBEAFE), Color(0xFF2563EB)),
                    "SIP Account", (if (sipDomain.isBlank()) "No SIP account" else sipDomain) + " · " + if (activity.registered) "Registered" else "Offline", onSip)
            }
            item {
                SettingRow(Icons.Filled.GraphicEq, Color(0xFF7C3AED), iconBg(Color(0xFFEDE9FE), Color(0xFF7C3AED)),
                    "Audio & Codec", audioSub, onAudio)
            }
            stickyHeader {
                Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
                    SectionTitle("SIM CALLING & RECORDING")
                }
            }
            item {
                SettingRow(Icons.Filled.Smartphone, Color(0xFF0284C7), iconBg(Color(0xFFE0F2FE), Color(0xFF0284C7)),
                    "SIM 1", if (sim1) "Show SIM 1 as a call option" else "Hidden from call prompt", {}, toggle = true, checked = sim1, onToggle = { setSim(1, it) }, numberBadge = "1")
            }
            item {
                SettingRow(Icons.Filled.Smartphone, Color(0xFF0D9488), iconBg(Color(0xFFCCFBF1), Color(0xFF0D9488)),
                    "SIM 2", if (sim2) "Show SIM 2 as a call option" else "Hidden from call prompt", {}, toggle = true, checked = sim2, onToggle = { setSim(2, it) }, numberBadge = "2")
            }
            item {
                SettingRow(Icons.Filled.SwapCalls, Color(0xFF4F46E5), iconBg(Color(0xFFE0E7FF), Color(0xFF4F46E5)),
                    "Ask before each call", if (ask) "Choose SIP or an enabled SIM" else if (defaultLine.isBlank()) "Disabled · Uses first available line" else "Disabled · Calls go from $defaultLine", {},
                    toggle = true, checked = ask, onToggle = { ask = it; prefs.edit().putBoolean("setting:Ask before each call", it).apply() })
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).clip(CircleShape).background(iconBg(Color(0xFFE0E7FF), Color(0xFF4F46E5))), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.SwapCalls, null, tint = Color(0xFF4F46E5), modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Default line for calls", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(
                                    if (defaultLine.isBlank()) "Not set · First available line is used"
                                    else "$defaultLine · All calls go from $defaultLine",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("SIP", "SIM 1", "SIM 2").forEach { line ->
                                FilterChip(
                                    selected = defaultLine == line,
                                    onClick = {
                                        defaultLine = line
                                        ask = false
                                        prefs.edit().putString("default_line", line).putBoolean("setting:Ask before each call", false).apply()
                                        activity.toast("Default line set to $line — all calls will go from $line")
                                    },
                                    label = { Text(line) }
                                )
                            }
                        }
                        Text("Picking a line turns off 'Ask before each call', so every call goes from this line without asking again.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            item {
                SettingRow(Icons.Filled.FiberManualRecord, Color(0xFFE11D48), iconBg(Color(0xFFFFE4E6), Color(0xFFE11D48)),
                    "Auto Call Recording", if (autoRec) "On: every call is recorded" else "Off: manual recording only", onRecordings,
                    toggle = true, checked = autoRec, onToggle = { autoRec = it; prefs.edit().putBoolean("auto_record", it).apply() },
                    badge = if (recCount > 0) "$recCount files" else null, badgeBg = Color(0xFFFFF1F2), badgeFg = Color(0xFFBE123C))
            }
            stickyHeader {
                Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
                    SectionTitle("GENERAL & SYSTEM")
                }
            }
            item {
                SettingRow(Icons.Filled.Call, Color(0xFF059669), iconBg(Color(0xFFD1FAE5), Color(0xFF059669)),
                    "Dialer & Default Permission", "Set as Default Dialer · " + if (activity.isDefaultDialer()) "CallerX is default" else "Not default dialer", onPermissions)
            }
            item {
                SettingRow(Icons.Filled.Block, Color(0xFFDC2626), iconBg(Color(0xFFFEE2E2), Color(0xFFDC2626)),
                    "Blocked numbers", "Calls are rejected, messages arrive silently", onBlocked,
                    badge = if (blockedCount > 0) "$blockedCount" else null)
            }
            item {
                SettingRow(Icons.Filled.PowerSettingsNew, Color(0xFFD97706), iconBg(Color(0xFFFEF3C7), Color(0xFFD97706)),
                    "Power Mode", "$powerMode · " + if (powerMode == "Unrestricted") "Best for background SIP" else "Battery conscious", onPower)
            }
            item {
                SettingRow(Icons.Filled.Palette, Color(0xFF7C3AED), iconBg(Color(0xFFEDE9FE), Color(0xFF7C3AED)),
                    "Theme color", themeName, onTheme, swatch = accentColor)
            }
            item {
                SettingRow(Icons.Filled.DarkMode, Color(0xFF475569), iconBg(Color(0xFFE2E8F0), Color(0xFF475569)),
                    "Dark Mode", if (dark) "On · Dark theme active" else "Off · Clean Light theme active", {},
                    toggle = true, checked = dark, onToggle = { onDark(it) })
            }
            item {
                SettingRow(Icons.Filled.Download, Color(0xFF0891B2), iconBg(Color(0xFFCFFAFE), Color(0xFF0891B2)),
                    "App Update", "Check for a new version", onUpdate)
            }
        }
    }
}
@Composable private fun SettingRow(
    icon: ImageVector,
    iconColor: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    toggle: Boolean = false,
    checked: Boolean = false,
    onToggle: ((Boolean) -> Unit)? = null,
    badge: String? = null,
    badgeBg: Color = Color(0xFFF1F5F9),
    badgeFg: Color = Color(0xFF475569),
    swatch: Color? = null,
    numberBadge: String? = null
) {
    Row(
        Modifier.fillMaxWidth().clickable { if (toggle) onToggle?.invoke(!checked) else onClick() }.padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(iconBg), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
            if (numberBadge != null) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(iconColor).align(Alignment.BottomEnd), contentAlignment = Alignment.Center) {
                    Text(numberBadge, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                        Text(badge, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = badgeFg, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            if (subtitle.isNotBlank()) Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        }
        if (swatch != null) {
            Box(Modifier.size(16.dp).clip(CircleShape).background(swatch).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape))
            Spacer(Modifier.width(8.dp))
        }
        if (toggle) Switch(checked = checked, onCheckedChange = { onToggle?.invoke(it) })
        else Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun ContactDetailScreen(activity: MainActivity, person: Person, calls: List<Person>, onBack: () -> Unit, onCall: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    val digits = remember(person.number) { normalizeDigits(person.number) }
    val contactId = remember(person.number, person.contactId) {
        if (person.contactId != 0L) person.contactId else activity.contactIdForNumber(person.number)
    }
    var starred by remember(person.number) { mutableStateOf(if (person.contactId != 0L) person.starred else activity.contactStarred(contactId)) }
    var blocked by remember(person.number) { mutableStateOf(activity.isBlockedNumber(person.number)) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var reportSpam by remember { mutableStateOf(true) }
    val email = remember(person.number) { activity.contactEmail(person.number) }
    // Tags (persisted per contact)
    val defaultTags = listOf("Friend", "Family", "Work")
    var customTags by remember(person.number) { mutableStateOf(prefs.getStringSet("tags_custom:$digits", emptySet()) ?: emptySet()) }
    var activeTags by remember(person.number) { mutableStateOf(prefs.getStringSet("tags:$digits", emptySet()) ?: emptySet()) }
    var showAddTag by remember { mutableStateOf(false) }
    var newTag by remember { mutableStateOf("") }
    // Notes (auto-saving)
    var note by remember(person.number) { mutableStateOf(prefs.getString("note:$digits", "") ?: "") }
    var noteStatus by remember { mutableStateOf("") }
    val noteScope = rememberCoroutineScope()
    var saveJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    // Call history for this contact (real device call log)
    var showAllLogs by remember(person.number) { mutableStateOf(false) }
    val myCalls = remember(calls, person.number) {
        val d = normalizeDigits(person.number)
        if (d.isEmpty()) emptyList() else calls.filter { normalizeDigits(it.number) == d }
    }
    val totalTalk = myCalls.sumOf { it.durationSec }
    val visibleLogs = if (showAllLogs) myCalls else myCalls.take(3)

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Header: back, title, favorite star, edit
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(top = 24.dp).padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Contact details", Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = {
                if (contactId == 0L) { activity.toast("This number is not saved as a contact."); return@IconButton }
                val next = !starred
                activity.setContactStarred(contactId, next)
                starred = next
                activity.toast(if (next) "Added to Favorites" else "Removed from Favorites")
            }) { Icon(if (starred) Icons.Filled.Star else Icons.Filled.StarBorder, "Favorite", tint = if (starred) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant) }
            IconButton(onClick = {
                if (contactId == 0L) { activity.toast("This number is not saved as a contact."); return@IconButton }
                activity.openContactEditor(contactId, person.lookupKey)
            }) { Icon(Icons.Filled.Edit, "Edit contact", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 24.dp)) {
            // 1. Hero: avatar, name, Blocked badge, number, Call + Message pills
            item {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(top = 24.dp, bottom = 24.dp, start = 20.dp, end = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(80.dp).clip(CircleShape).background(contactColor(person.name)), contentAlignment = Alignment.Center) {
                        Text(person.initials.uppercase(), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(person.name, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (blocked) {
                            Spacer(Modifier.width(6.dp))
                            Surface(shape = RoundedCornerShape(50), color = Color(0xFFFFE4E6)) {
                                Text("Blocked", color = Color(0xFFBE123C), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                    }
                    Text(person.number, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.Center) {
                        Surface(onClick = onCall, shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary.copy(alpha = .1f)) {
                            Row(Modifier.padding(horizontal = 28.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Call, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Call", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Surface(onClick = { activity.openSms(person.number) }, shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary.copy(alpha = .1f)) {
                            Row(Modifier.padding(horizontal = 24.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.Message, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Message", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            // 2. Connected Apps & Email card (WhatsApp + Gmail when present; hidden if none)
            item {
                val hasGmail = !email.isNullOrBlank()
                val channelCount = if (hasGmail) 2 else 1
                Card(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                    Column {
                        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Connected Apps & Email", Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("$channelCount ${if (channelCount == 1) "channel" else "channels"}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFD1FAE5)), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Message, null, tint = Color(0xFF059669), modifier = Modifier.size(16.dp)) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("WhatsApp", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(person.number, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Surface(onClick = { activity.openWhatsApp(person.number) }, shape = RoundedCornerShape(8.dp), color = Color(0xFFECFDF5)) {
                                Text("Chat", color = Color(0xFF047857), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Surface(onClick = { activity.openWhatsApp(person.number) }, shape = RoundedCornerShape(8.dp), color = Color(0xFFECFDF5)) {
                                Icon(Icons.Filled.Call, "WhatsApp call", tint = Color(0xFF047857), modifier = Modifier.padding(6.dp).size(14.dp))
                            }
                        }
                        if (hasGmail) {
                            val gmail = email!!
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .4f))
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFFFE4E6)), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Mail, null, tint = Color(0xFFE11D48), modifier = Modifier.size(16.dp)) }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Gmail", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(gmail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Surface(onClick = { activity.copyText(gmail, "Email") }, shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                    Icon(Icons.Filled.ContentCopy, "Copy email", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(6.dp).size(14.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Surface(onClick = { activity.openEmail(gmail) }, shape = RoundedCornerShape(8.dp), color = Color(0xFFFFE4E6)) {
                                    Text("Email", color = Color(0xFFBE123C), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
            // 3. Call History card (real call log for this contact)
            item {
                Card(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                    Column {
                        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Call History", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Duration & call source breakdown", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary.copy(alpha = .1f), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .3f))) {
                                Text("Total: ${formatTotalTalkTime(totalTalk)}", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .4f))
                        if (myCalls.isEmpty()) {
                            Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) { Icon(Icons.Filled.PhoneDisabled, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp)) }
                                Text("No call history with this contact", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                                Text("Call durations and SIM/SIP logs will appear here.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        } else {
                            visibleLogs.forEach { HistoryRow(it) }
                            if (myCalls.size > 3) {
                                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .4f)).padding(vertical = 4.dp), horizontalArrangement = Arrangement.Center) {
                                    TextButton(onClick = { showAllLogs = !showAllLogs }) {
                                        Text(if (showAllLogs) "Show fewer calls" else "See all ${myCalls.size} calls", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // 4. Caller ID details card
            item {
                Card(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Caller ID details", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Detail("Mobile", person.number)
                        Detail("Carrier", "Bangladesh Mobile Network")
                        Detail("Location", "Bangladesh")
                        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Spam score", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                            Surface(shape = RoundedCornerShape(50), color = if (person.spam) Color(0xFFFFE4E6) else Color(0xFFECFDF5)) {
                                Row(Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Verified, null, tint = if (person.spam) Color(0xFFBE123C) else Color(0xFF047857), modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (person.spam) "92%" else "Low", color = if (person.spam) Color(0xFFBE123C) else Color(0xFF047857), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
            // 5. Tags (real, persisted per contact)
            item {
                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                    Text("TAGS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
                    val allTags = defaultTags + customTags.filter { it !in defaultTags }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        allTags.forEach { tag ->
                            val isActive = tag in activeTags
                            Surface(
                                onClick = {
                                    val updated = if (isActive) activeTags - tag else activeTags + tag
                                    activeTags = updated
                                    prefs.edit().putStringSet("tags:$digits", updated).apply()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = if (isActive) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = if (isActive) 2.dp else 0.dp
                            ) {
                                Text(tag, color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                            }
                        }
                        Surface(
                            onClick = { showAddTag = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .5f))
                        ) {
                            Text("+ Add Tag", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                        }
                    }
                    if (showAddTag) {
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(newTag, { newTag = it }, Modifier.weight(1f), singleLine = true, placeholder = { Text("Enter custom tag (e.g. Office, VIP)...", fontSize = 12.sp) }, shape = RoundedCornerShape(12.dp))
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = {
                                val t = newTag.trim()
                                if (t.isEmpty()) return@Button
                                if (t !in allTags) {
                                    val updatedCustom = customTags + t
                                    customTags = updatedCustom
                                    prefs.edit().putStringSet("tags_custom:$digits", updatedCustom).apply()
                                }
                                if (t !in activeTags) {
                                    val updatedActive = activeTags + t
                                    activeTags = updatedActive
                                    prefs.edit().putStringSet("tags:$digits", updatedActive).apply()
                                }
                                newTag = ""; showAddTag = false
                                activity.toast("Tag \"$t\" added")
                            }, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) { Text("Add", fontSize = 12.sp) }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = { showAddTag = false; newTag = "" }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) { Text("Cancel", fontSize = 12.sp) }
                        }
                    }
                }
            }
            // 6. Notes (auto-saving)
            item {
                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("NOTES", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        if (noteStatus.isNotBlank()) Text(noteStatus, color = if (noteStatus == "Saved") Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    OutlinedTextField(note, { newVal ->
                        note = newVal
                        noteStatus = "Saving..."
                        saveJob?.cancel()
                        saveJob = noteScope.launch {
                            kotlinx.coroutines.delay(600)
                            prefs.edit().putString("note:$digits", newVal).apply()
                            noteStatus = "Saved"
                            kotlinx.coroutines.delay(1400)
                            noteStatus = ""
                        }
                    }, Modifier.fillMaxWidth(), placeholder = { Text("Add a note about this contact...") }, minLines = 3, shape = RoundedCornerShape(16.dp))
                }
            }
            // 7. Report or Block
            item {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp), horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = { showBlockDialog = true }) {
                        Icon(Icons.Filled.Block, null, tint = Color(0xFFE11D48), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (blocked) "Unblock this number" else "Report or block number", color = Color(0xFFE11D48), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        // Block / Unblock confirmation dialog
        if (showBlockDialog) {
            AlertDialog(
                onDismissRequest = { showBlockDialog = false },
                icon = { Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFFFE4E6)), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Block, null, tint = Color(0xFFE11D48), modifier = Modifier.size(20.dp)) } },
                title = { Text(if (blocked) "Unblock this number?" else "Block this number?", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(if (blocked) "${person.number} will be able to call and message you again." else "Calls & SMS from ${person.number} will be blocked.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        if (!blocked) {
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .5f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = reportSpam, onCheckedChange = { reportSpam = it })
                                Spacer(Modifier.width(8.dp))
                                Text("Also report as spam to CallerX community", fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val newBlocked = !blocked
                        activity.setBlocked(person.number, person.name, newBlocked)
                        blocked = newBlocked
                        showBlockDialog = false
                        activity.toast(if (newBlocked) "${person.number} blocked" else "${person.number} unblocked")
                    }, colors = ButtonDefaults.buttonColors(containerColor = if (blocked) MaterialTheme.colorScheme.primary else Color(0xFFE11D48))) {
                        Text(if (blocked) "Unblock" else "Block Number", fontSize = 12.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBlockDialog = false }) { Text("Cancel", fontSize = 12.sp) }
                }
            )
        }
    }
}
@Composable private fun Detail(key: String, value: String) { Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text(key, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp); Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium) } }

@Composable private fun DialerScreen(number: String, onNumber: (String) -> Unit, onBack: () -> Unit, onCall: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar("Keypad", onBack); Spacer(Modifier.weight(1f)); Text(number.ifBlank { "Enter a number" }, fontSize = 27.sp, fontWeight = FontWeight.Medium); Spacer(Modifier.height(18.dp))
        val keys = listOf("1" to "", "2" to "ABC", "3" to "DEF", "4" to "GHI", "5" to "JKL", "6" to "MNO", "7" to "PQRS", "8" to "TUV", "9" to "WXYZ", "*" to "", "0" to "+", "#" to "")
        keys.chunked(3).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) { row.forEach { (digit, letters) -> FilledTonalButton(onClick = { onNumber(number + digit) }, modifier = Modifier.size(82.dp), shape = CircleShape) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(digit, fontSize = 23.sp); Text(letters, fontSize = 9.sp) } } } }; Spacer(Modifier.height(5.dp)) }
        Spacer(Modifier.height(15.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Button(onClick = onCall, shape = CircleShape, modifier = Modifier.size(62.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E9C67))) { Icon(Icons.Filled.Call, "Call") }; Spacer(Modifier.width(23.dp)); IconButton(onClick = { if (number.isNotEmpty()) onNumber(number.dropLast(1)) }) { Icon(Icons.Filled.Backspace, "Delete") } }; Spacer(Modifier.weight(1f))
    }
}

private data class CallOption(val icon: ImageVector, val label: String, val selected: Boolean, val onClick: () -> Unit)

@Composable private fun NativeCallScreen(
    name: String, number: String, state: String, source: String, dark: Boolean, muted: Boolean, speaker: Boolean,
    onTheme: (Boolean) -> Unit, onMute: () -> Unit, onSpeaker: () -> Unit, onHold: (Boolean) -> Unit,
    onAnswer: () -> Unit, onDecline: () -> Unit, onEnd: () -> Unit,
    isSip: Boolean = true, recording: Boolean = false,
    onDtmf: (String) -> Unit = {}, onRecord: () -> Unit = {}, onAddCall: () -> Unit = {}, onTransfer: (String) -> Unit = {}
) {
    var hold by remember { mutableStateOf(false) }
    var showKeypad by remember { mutableStateOf(false) }
    var showTransfer by remember { mutableStateOf(false) }
    var sheetExpanded by remember { mutableStateOf(false) }
    var dtmfDigits by remember { mutableStateOf("") }
    var transferNumber by remember { mutableStateOf("") }
    val background = if (dark) Color(0xFF071426) else Color(0xFFF9FAFB)
    val primaryText = if (dark) Color(0xFFF8FAFC) else Color(0xFF111827)
    val secondaryText = if (dark) Color(0xFFA6B2C2) else Color(0xFF64748B)
    val sheetColor = if (dark) Color(0xFF16202E) else Color(0xFFF1F4F8)
    val sourceColor = when { source.startsWith("SIM 1") -> Color(0xFF2563EB); source.startsWith("SIM 2") -> Color(0xFF0F9D8A); else -> Color(0xFF5B5BD6) }
    val incoming = state.startsWith("Incoming", ignoreCase = true)
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(initialValue = 1f, targetValue = 1.08f, animationSpec = infiniteRepeatable(animation = tween(2200, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse))
    val caretRotation by animateFloatAsState(targetValue = if (sheetExpanded) 180f else 0f, animationSpec = tween(300), label = "sheetCaret")
    Box(Modifier.fillMaxSize().background(background)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
                IconButton(onClick = { onTheme(!dark) }, modifier = Modifier.size(36.dp)) {
                    Icon(if (dark) Icons.Filled.LightMode else Icons.Filled.DarkMode, "Toggle call screen theme", tint = secondaryText, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(30.dp))
            Text(name.ifBlank { "Unknown caller" }, color = primaryText, fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(number, color = secondaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium, letterSpacing = .4.sp, modifier = Modifier.padding(top = 6.dp))
            Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(if (incoming) Color(0xFFF59E0B) else Color(0xFF22A06B)))
                Text(state.ifBlank { "Connecting…" }, color = secondaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Surface(shape = RoundedCornerShape(50), color = sourceColor.copy(alpha = if (dark) .22f else .09f), border = androidx.compose.foundation.BorderStroke(1.dp, sourceColor.copy(alpha = .25f)), modifier = Modifier.padding(top = 16.dp)) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(if (source.startsWith("SIP")) Icons.Filled.GraphicEq else Icons.Filled.SimCard, null, tint = sourceColor, modifier = Modifier.size(15.dp))
                    Text(source.uppercase(), color = if (dark) Color(0xFFD7D9FF) else sourceColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .7.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            if (showKeypad && !incoming) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(dtmfDigits.ifBlank { " " }, color = primaryText, fontSize = 20.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 12.dp))
                    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")
                    keys.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                            row.forEach { digit ->
                                FilledTonalButton(onClick = { onDtmf(digit); dtmfDigits += digit }, modifier = Modifier.size(58.dp), shape = CircleShape) { Text(digit, fontSize = 22.sp) }
                            }
                        }
                    }
                    TextButton(onClick = { showKeypad = false; dtmfDigits = "" }) { Text("Close keypad", color = secondaryText, fontSize = 13.sp) }
                }
            } else {
                Box(Modifier.size(224.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(210.dp).graphicsLayer { scaleX = pulse; scaleY = pulse; alpha = .22f }.clip(CircleShape).background(sourceColor.copy(alpha = .15f)))
                    Box(Modifier.size(166.dp).graphicsLayer { scaleX = 2f - pulse; scaleY = 2f - pulse; alpha = .36f }.clip(CircleShape).background(sourceColor.copy(alpha = .12f)))
                    Box(Modifier.size(106.dp).clip(CircleShape).background(sourceColor), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Call, "Call", tint = Color.White, modifier = Modifier.size(42.dp).graphicsLayer { rotationZ = if (incoming) -28f else 0f })
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            if (incoming) {
                Row(Modifier.fillMaxWidth().padding(bottom = 22.dp), horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        FilledIconButton(onClick = onDecline, modifier = Modifier.size(68.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFDC3F45), contentColor = Color.White)) { Icon(Icons.Filled.CallEnd, "Decline", modifier = Modifier.size(29.dp)) }
                        Text("Decline", color = primaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        FilledIconButton(onClick = onAnswer, modifier = Modifier.size(68.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF1EAA62), contentColor = Color.White)) { Icon(Icons.Filled.Call, "Answer", modifier = Modifier.size(29.dp)) }
                        Text("Answer", color = primaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                    }
                }
            } else {
                Spacer(Modifier.height(88.dp))
            }
        }
        // Linphone-style bottom sheet: collapsed bar (handle + End pill + Mute + Speaker).
        // Tap the handle or swipe it up to slide the full options grid open, swipe it down to close.
        if (!incoming) {
            Surface(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), color = sheetColor, shadowElevation = 8.dp, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.fillMaxWidth().height(28.dp).clickable { sheetExpanded = !sheetExpanded }
                            .pointerInput(Unit) {
                                var total = 0f
                                detectVerticalDragGestures(
                                    onVerticalDrag = { _, dragAmount -> total += dragAmount },
                                    onDragEnd = { if (total < -40f) sheetExpanded = true else if (total > 40f) sheetExpanded = false; total = 0f }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.KeyboardArrowUp, if (sheetExpanded) "Close options" else "More options", tint = secondaryText, modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = caretRotation })
                    }
                    AnimatedVisibility(visible = sheetExpanded, enter = expandVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)), exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))) {
                        Column {
                            val controls = buildList {
                                if (isSip) add(CallOption(Icons.Filled.PhoneForwarded, "Transfer", showTransfer) { showTransfer = true; sheetExpanded = false; showKeypad = false })
                                add(CallOption(Icons.Filled.PersonAdd, "Add call", false) { onAddCall() })
                                add(CallOption(Icons.Filled.Dialpad, "Keypad", showKeypad) { showKeypad = true; sheetExpanded = false; showTransfer = false })
                                add(CallOption(Icons.Filled.Pause, if (hold) "Resume" else "Hold", hold) { hold = !hold; onHold(hold) })
                                if (isSip) add(CallOption(Icons.Filled.FiberManualRecord, "Record", recording) { onRecord() })
                            }
                            controls.chunked(4).forEach { row ->
                                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    row.forEach { option -> CallControl(option.icon, option.label, option.selected, dark, secondaryText, option.onClick) }
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = onEnd, modifier = Modifier.width(112.dp).height(56.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC3F45), contentColor = Color.White), contentPadding = PaddingValues(0.dp)) { Icon(Icons.Filled.CallEnd, "End call", modifier = Modifier.size(28.dp)) }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            CallBarButton(Icons.Filled.MicOff, "Mute", muted, dark) { onMute() }
                            CallBarButton(Icons.Filled.VolumeUp, "Speaker", speaker, dark) { onSpeaker() }
                        }
                    }
                }
            }
        }
        if (showTransfer) {
            AlertDialog(
                onDismissRequest = { showTransfer = false },
                title = { Text("Transfer call") },
                text = {
                    OutlinedTextField(value = transferNumber, onValueChange = { transferNumber = it }, label = { Text("Transfer to number") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                },
                confirmButton = { TextButton(onClick = { showTransfer = false; if (transferNumber.isNotBlank()) onTransfer(transferNumber) }) { Text("Transfer") } },
                dismissButton = { TextButton(onClick = { showTransfer = false }) { Text("Cancel") } }
            )
        }
    }
}

@Composable private fun CallControl(icon: ImageVector, label: String, selected: Boolean, dark: Boolean, secondaryText: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(onClick = onClick, colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (selected) Color(0xFF2864DC) else if (dark) Color(0xFF1E2B3D) else Color(0xFFE9EDF3), contentColor = if (selected) Color.White else if (dark) Color.White else Color(0xFF334155))) { Icon(icon, label) }
        Text(label, color = secondaryText, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable private fun CallBarButton(icon: ImageVector, label: String, selected: Boolean, dark: Boolean, onClick: () -> Unit) {
    FilledIconButton(onClick = onClick, modifier = Modifier.size(56.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (selected) Color(0xFF2864DC) else if (dark) Color(0xFF1E2B3D) else Color(0xFFE9EDF3), contentColor = if (selected) Color.White else if (dark) Color.White else Color(0xFF334155))) { Icon(icon, label, modifier = Modifier.size(24.dp)) }
}
@Composable private fun ProfileScreen(onBack: () -> Unit, onTheme: () -> Unit, onSettings: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var name by remember { mutableStateOf(prefs.getString("profile_name", "Md Rean Islam") ?: "Md Rean Islam") }
    var org by remember { mutableStateOf(prefs.getString("profile_org", "RMF Micro Finance") ?: "RMF Micro Finance") }
    var email by remember { mutableStateOf(prefs.getString("profile_email", "rean.islam@rmfmicrofinance.com") ?: "rean.islam@rmfmicrofinance.com") }
    var phone by remember { mutableStateOf(prefs.getString("profile_phone", "+8809649997742") ?: "+8809649997742") }
    var autoBackup by remember { mutableStateOf(prefs.getBoolean("auto_backup", true)) }
    var lastSync by remember { mutableStateOf(prefs.getString("last_sync", "Not backed up yet") ?: "Not backed up yet") }
    var backingUp by remember { mutableStateOf(false) }
    val initials = name.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "C" }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("My Profile & Account", onBack)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                            Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name.ifBlank { "Md Rean Islam" }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(org, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text(phone, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(org, { org = it }, Modifier.fillMaxWidth(), label = { Text("Organization / Caller ID") }, singleLine = true)
                    OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email Address") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(), label = { Text("Phone Number") }, singleLine = true)
                    Button(onClick = {
                        prefs.edit().putString("profile_name", name.trim()).putString("profile_org", org.trim()).putString("profile_email", email.trim()).putString("profile_phone", phone.trim()).apply()
                        android.widget.Toast.makeText(context, "Profile updated", android.widget.Toast.LENGTH_SHORT).show()
                        onBack()
                    }, Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("Save Profile Details") }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Auto Backup & Restore", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Last synced: $lastSync", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            Switch(checked = autoBackup, onCheckedChange = { autoBackup = it; prefs.edit().putBoolean("auto_backup", it).apply() })
                        }
                        OutlinedButton(onClick = {
                            backingUp = true
                            Thread {
                                val ok = backupNow(context)
                                (context as? MainActivity)?.runOnUiThread {
                                    backingUp = false
                                    if (ok) {
                                        lastSync = "Just now"
                                        prefs.edit().putString("last_sync", "Just now").apply()
                                        android.widget.Toast.makeText(context, "Call logs & contacts backed up", android.widget.Toast.LENGTH_SHORT).show()
                                    } else {
                                        android.widget.Toast.makeText(context, "Backup failed", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }.start()
                        }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), enabled = !backingUp) {
                            Text(if (backingUp) "Backing up..." else "Backup Call Logs & Contacts Now")
                        }
                    }
                }
            }
            item {
                SettingRow(Icons.Filled.Palette, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = .11f), "Theme", "Change app colors", onTheme)
                SettingRow(Icons.Filled.Settings, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = .11f), "Settings", "", onSettings)
            }
        }
    }
}
@Composable private fun ThemeScreen(selected: Int, onSelect: (Int) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Theme color", onBack)
        Text("Choose an accent color for active toggles, buttons, and navigation highlights.", Modifier.padding(horizontal = 18.dp, vertical = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(ThemePresets.size) { index ->
                val preset = ThemePresets[index]
                val isSelected = selected == index
                Card(
                    onClick = { onSelect(index) },
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = .08f) else MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(preset.color))
                        Spacer(Modifier.width(12.dp))
                        Text(preset.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        if (isSelected) Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// New Settings sub-screens (from the user's HTML design)
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AudioScreen(activity: MainActivity, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var codecs by remember { mutableStateOf(prefs.getStringSet("audio_codecs", setOf("opus", "G722", "PCMU")) ?: setOf("opus", "G722", "PCMU")) }
    var echo by remember { mutableStateOf(prefs.getBoolean("audio_echo", true)) }
    var noise by remember { mutableStateOf(prefs.getBoolean("audio_noise", true)) }
    var micGain by remember { mutableStateOf(prefs.getFloat("audio_mic_gain", 2f)) }

    fun saveCodecs(next: Set<String>) {
        codecs = next
        prefs.edit().putStringSet("audio_codecs", next).apply()
        activity.applyAudioSettings()
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Audio & Codec", onBack)
        LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text("ENABLED VOIP CODECS (TAP TO TOGGLE)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp) }
            items(CodecPresets.size) { idx ->
                val c = CodecPresets[idx]
                val enabled = codecs.contains(c.mime)
                Card(
                    onClick = {
                        val next = codecs.toMutableSet()
                        if (enabled) next.remove(c.mime) else next.add(c.mime)
                        if (next.isEmpty()) { activity.toast("At least one codec must stay enabled"); return@Card }
                        saveCodecs(next)
                    },
                    colors = CardDefaults.cardColors(containerColor = if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = .08f) else MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(c.label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(c.desc, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                        Surface(shape = RoundedCornerShape(50), color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
                            Text(if (enabled) "Enabled" else "Off", color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Acoustic Echo Cancellation", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Prevents voice feedback on speakerphone", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            Switch(checked = echo, onCheckedChange = { echo = it; prefs.edit().putBoolean("audio_echo", it).apply(); activity.applyAudioSettings() })
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("AI Noise Suppression", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Reduces background traffic & fan noise", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            Switch(checked = noise, onCheckedChange = { noise = it; prefs.edit().putBoolean("audio_noise", it).apply(); activity.applyAudioSettings() })
                        }
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Microphone Gain Boost", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text((if (micGain > 0) "+" else "") + micGain.toInt().toString() + " dB", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                            Slider(value = micGain, onValueChange = { micGain = it }, onValueChangeFinished = { prefs.edit().putFloat("audio_mic_gain", micGain).apply(); activity.applyAudioSettings() }, valueRange = -5f..10f, steps = 14, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun RecordingsScreen(activity: MainActivity, onBack: () -> Unit) {
    var files by remember { mutableStateOf(activity.recordingFiles()) }
    var playingPath by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    DisposableEffect(Unit) {
        onDispose { try { player?.release() } catch (_: Exception) { } }
    }
    fun playFile(file: java.io.File) {
        try {
            if (playingPath == file.absolutePath) {
                try { player?.stop(); player?.release() } catch (_: Exception) { }
                player = null; playingPath = null; return
            }
            try { player?.release() } catch (_: Exception) { }
            val mp = android.media.MediaPlayer()
            mp.setDataSource(file.absolutePath)
            mp.prepare()
            mp.start()
            mp.setOnCompletionListener { playingPath = null; try { mp.release() } catch (_: Exception) { }; player = null }
            player = mp
            playingPath = file.absolutePath
        } catch (_: Exception) {
            playingPath = null
            activity.toast("Could not play this recording")
        }
    }
    fun fmtDuration(ms: Long): String {
        val s = (ms / 1000).toInt()
        return String.format("%02d:%02d", s / 60, s % 60)
    }
    fun fmtDate(ts: Long): String {
        return java.text.SimpleDateFormat("MMM d, h:mm a", java.util.Locale.getDefault()).format(java.util.Date(ts))
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Call Recordings", onBack)
        if (files.isEmpty()) {
            Column(Modifier.weight(1f).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Filled.FiberManualRecord, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                Text("No recordings yet", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.padding(top = 12.dp))
                Text("Turn on Auto Call Recording and your SIP calls will be saved here.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            }
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(files) { file ->
                    val duration = recordingDurationMs(file)
                    val isPlaying = playingPath == file.absolutePath
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("SIP Call Recording", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(fmtDate(file.lastModified()) + " · " + fmtDuration(duration), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            FilledIconButton(onClick = { playFile(file) }, colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)) {
                                Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, if (isPlaying) "Stop" else "Play")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun PermissionRow(name: String, desc: String, granted: Boolean, onRequest: () -> Unit) {
    Card(onClick = onRequest, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(desc, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            Text(if (granted) "Allowed" else "Denied", color = if (granted) Color(0xFF059669) else Color(0xFFDC2626), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }
}

@Composable private fun PermissionsScreen(activity: MainActivity, onBack: () -> Unit) {
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE")
    val resumeTick = activity.resumeTick
    val isDefault = activity.isDefaultDialer()
    val contactsOk = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
    val phoneOk = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
    val micOk = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    val notifOk = if (android.os.Build.VERSION.SDK_INT >= 33) ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED else true
    val overlayOk = android.provider.Settings.canDrawOverlays(context)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Dialer & Permissions", onBack)
        LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = if (isDefault) Color(0xFFECFDF5) else MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(if (isDefault) Color(0xFF059669) else MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Check, null, tint = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(if (isDefault) "CallerX is Default Dialer" else "CallerX is not the default dialer", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Handles SIM 1, SIM 2 & SIP calls seamlessly", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                        }
                        Button(onClick = { activity.requestDefaultDialer() }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))) {
                            Text("Verify / Set as Default Phone App")
                        }
                    }
                }
            }
            item { Text("SYSTEM PERMISSIONS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp) }
            item { PermissionRow("Contacts", "Match caller names & numbers", contactsOk) { activity.requestPermission(Manifest.permission.READ_CONTACTS) } }
            item { PermissionRow("Phone & Call Logs", "Manage SIM 1, SIM 2 & history", phoneOk) { activity.requestPermission(Manifest.permission.CALL_PHONE, Manifest.permission.READ_CALL_LOG) } }
            item { PermissionRow("Microphone", "Required for VoIP & call audio", micOk) { activity.requestPermission(Manifest.permission.RECORD_AUDIO) } }
            item {
                PermissionRow("Notifications", "Incoming call alerts & missed calls", notifOk) {
                    if (android.os.Build.VERSION.SDK_INT >= 33) activity.requestPermission(Manifest.permission.POST_NOTIFICATIONS)
                    else activity.toast("Notifications are always allowed on this Android version")
                }
            }
            item { PermissionRow("Display Over Other Apps", "Show incoming call banner on lockscreen", overlayOk) { activity.openOverlaySettings() } }
        }
    }
}

@Composable private fun BlockedScreen(activity: MainActivity, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var input by remember { mutableStateOf("") }
    var blocked by remember { mutableStateOf(loadBlocked(prefs)) }
    fun saveBlocked(next: List<Pair<String, String>>) {
        blocked = next
        prefs.edit().putStringSet("blocked_numbers", next.map { "${it.first}|${it.second}" }.toSet()).apply()
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Blocked Numbers", onBack)
        Column(Modifier.weight(1f).padding(18.dp)) {
            Text("Blocked callers cannot ring your SIM or SIP lines, and their SMS messages arrive silently.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(input, { input = it }, Modifier.weight(1f), placeholder = { Text("+8801XXXXXXXXX") }, singleLine = true)
                Button(onClick = {
                    val num = input.trim()
                    if (num.isEmpty()) { activity.toast("Enter a phone number to block"); return@Button }
                    if (blocked.any { it.first == num }) { activity.toast("Already blocked"); return@Button }
                    saveBlocked(listOf(num to "Manually Blocked") + blocked)
                    input = ""
                    activity.toast("Blocked $num")
                }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))) { Text("Block") }
            }
            Spacer(Modifier.height(16.dp))
            if (blocked.isEmpty()) {
                Text("No blocked numbers yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(blocked) { entry ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.first, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(entry.second, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                }
                                TextButton(onClick = {
                                    saveBlocked(blocked.filter { it != entry })
                                    activity.toast("Unblocked ${entry.first}")
                                }) { Text("Unblock") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun PowerScreen(activity: MainActivity, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", Context.MODE_PRIVATE) }
    var mode by remember { mutableStateOf(prefs.getString("power_mode", "Unrestricted") ?: "Unrestricted") }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("Power Mode", onBack)
        LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(PowerModes.size) { idx ->
                val m = PowerModes[idx]
                val isSelected = mode == m.first
                Card(
                    onClick = {
                        mode = m.first
                        prefs.edit().putString("power_mode", m.first).apply()
                        activity.toast("Power Mode: ${m.first}")
                    },
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = .08f) else MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(m.second, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(m.third, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                        RadioButton(selected = isSelected, onClick = {
                            mode = m.first
                            prefs.edit().putString("power_mode", m.first).apply()
                            activity.toast("Power Mode: ${m.first}")
                        })
                    }
                }
            }
        }
    }
}

@Composable private fun UpdateScreen(activity: MainActivity, onBack: () -> Unit) {
    val context = LocalContext.current
    var checking by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var latestTag by remember { mutableStateOf<String?>(null) }
    var latestUrl by remember { mutableStateOf<String?>(null) }
    var latestNotes by remember { mutableStateOf("") }
    val pkg = try { context.packageManager.getPackageInfo(context.packageName, 0) } catch (_: Exception) { null }
    val versionName = pkg?.versionName ?: "?"
    val versionCode = if (pkg != null && android.os.Build.VERSION.SDK_INT >= 28) pkg.longVersionCode else pkg?.versionCode?.toLong() ?: 0L
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar("App Update", onBack)
        Column(Modifier.weight(1f).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                Text("C", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            Text("CallerX VoIP & Dialer", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 12.dp))
            Text("Installed Version: v$versionName (Build $versionCode)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(statusText ?: "You are up to date!", color = if (latestTag != null && isNewerVersion(latestTag!!, versionName)) MaterialTheme.colorScheme.primary else Color(0xFF059669), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(if (latestNotes.isNotBlank()) latestNotes.take(600) else "• Enhanced Dual-SIM & SIP call badges" + "\n" + "• Low-latency Opus HD audio codec support" + "\n" + "• Automatic call recording & cloud backup", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
            if (latestTag != null && isNewerVersion(latestTag!!, versionName) && latestUrl != null) {
                Button(onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(latestUrl))
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    } catch (_: Exception) { activity.toast("Could not open the download page") }
                }, Modifier.fillMaxWidth().padding(top = 16.dp).height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("Download ${latestTag}") }
            }
            Button(onClick = {
                checking = true
                statusText = null
                Thread {
                    val result = fetchLatestRelease()
                    activity.runOnUiThread {
                        checking = false
                        if (result == null) {
                            statusText = "Could not check for updates. Check your connection and try again."
                            activity.toast("Update check failed")
                        } else {
                            latestTag = result.first
                            latestUrl = result.second
                            latestNotes = result.third
                            val newer = isNewerVersion(result.first, versionName)
                            statusText = if (newer) "Update available: ${result.first}" else "Latest version ${result.first} is installed!"
                            activity.toast(if (newer) "Update available: ${result.first}" else "CallerX $versionName is the latest version")
                        }
                    }
                }.start()
            }, Modifier.fillMaxWidth().padding(top = 20.dp).height(52.dp), shape = RoundedCornerShape(16.dp), enabled = !checking) {
                Text(if (checking) "Checking server..." else "Check for Updates")
            }
        }
    }
}

// --- helpers for the new screens ---

private fun backupNow(context: Context): Boolean {
    return try {
        val contacts = loadContacts(context)
        val calls = loadCallLog(context)
        val arr = org.json.JSONArray()
        contacts.forEach { p -> arr.put(org.json.JSONObject().put("type", "contact").put("name", p.name).put("number", p.number)) }
        calls.forEach { p -> arr.put(org.json.JSONObject().put("type", "call").put("name", p.name).put("number", p.number).put("time", p.time).put("source", p.source)) }
        val dir = java.io.File(context.filesDir, "backup").apply { mkdirs() }
        val file = java.io.File(dir, "callerx-backup-${System.currentTimeMillis()}.json")
        file.writeText(arr.toString(2))
        true
    } catch (_: Exception) { false }
}

private fun loadBlocked(prefs: android.content.SharedPreferences): List<Pair<String, String>> {
    val set = prefs.getStringSet("blocked_numbers", emptySet()) ?: emptySet()
    return set.map { entry ->
        val parts = entry.split("|", limit = 2)
        (parts.getOrNull(0) ?: "") to (parts.getOrNull(1) ?: "Manually Blocked")
    }.filter { it.first.isNotBlank() }.sortedBy { it.first }
}

private fun recordingDurationMs(file: java.io.File): Long {
    return try {
        val mmr = android.media.MediaMetadataRetriever()
        mmr.setDataSource(file.absolutePath)
        val d = mmr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        mmr.release()
        d
    } catch (_: Exception) { 0L }
}

private fun fetchLatestRelease(): Triple<String, String, String>? {
    return try {
        val url = java.net.URL("https://api.github.com/repos/mdreanislam01-ai/REAN-SIP/releases/latest")
        val conn = url.openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "CallerX")
        val text = conn.inputStream.bufferedReader().readText()
        conn.disconnect()
        val obj = org.json.JSONObject(text)
        Triple(obj.optString("tag_name", ""), obj.optString("html_url", ""), obj.optString("body", ""))
    } catch (_: Exception) { null }
}

private fun isNewerVersion(latest: String, current: String): Boolean {
    fun parts(v: String) = v.trim().removePrefix("callerx-v").removePrefix("callerx-").removePrefix("v").split(".").mapNotNull { it.filter { ch -> ch.isDigit() }.toIntOrNull() }
    val l = parts(latest)
    val c = parts(current)
    for (i in 0 until maxOf(l.size, c.size)) {
        val lv = l.getOrNull(i) ?: 0
        val cv = c.getOrNull(i) ?: 0
        if (lv != cv) return lv > cv
    }
    return false
}
