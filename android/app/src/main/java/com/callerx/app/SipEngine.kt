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
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import org.linphone.core.*

/* SIP account persistence and the foreground SIP engine live together so the engine does not
   depend on the Activity's private implementation details. */
internal fun saveSipAccounts(context: Context, list: List<SipAccount>) {
    val arr = JSONArray()
    list.forEach { a ->
        arr.put(JSONObject().put("name", a.name).put("user", a.user).put("pass", SecretBox.encrypt(a.pass)).put("domain", a.domain)
            .put("port", a.port).put("transport", a.transport).put("proxy", a.proxy).put("displayName", a.displayName)
            .put("autoBoot", a.autoBoot).put("enabled", a.enabled).put("default", a.isDefault))
    }
    context.getSharedPreferences("callerx", Context.MODE_PRIVATE).edit().putString("sip_accounts", arr.toString()).apply()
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

/* One place that creates every notification channel, so missed calls, ongoing calls
   and backups each get their own importance and sound in Android settings. */
internal fun ensureNotificationChannels(ctx: Context) {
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
    private var dialIdentityDomain = ""
    private var dialProxyHost = ""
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
    /* v1.5.117 — automatic repeated dialing (একের পর এক call): for ANY number, once every
       number format, every transport rescue stage and the G.711-only attempt are exhausted,
       the app keeps dialing one after the next automatically — no fixed cap — until the call
       connects or the user stops the call (End / Decline). */
    private var dialLoopActive = false
    private var dialLoopGen = 0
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
    private var endVibrationFired = false
    var voicemailCount = 0
    /* When the current call actually connected; mirrored so a recreated Activity keeps the
       running clock instead of restarting at 00:00. */
    var callStartedAtMirror = 0L
    /* A re-register that was requested while a call was up: runs once the call has ended. */
    private var refreshPending = false
    /* Most recent result of the "SIP network policy" (Wi-Fi only / mobile data only). */
    private var sipPolicyAllowed = true

    private val refreshRunnable = Runnable {
        /* Never send a REGISTER while a call is established: on several SIP providers that
           resets the dialog (the call drops) and liblinphone is re-entered from the UI thread
           while its own signalling thread is busy — one of the ways a call used to die. */
        if (callActive) { refreshPending = true }
        else try {
            val ctx = appContext
            val allowed = try { ctx?.let { More2.sipAllowedNow(it) } ?: true } catch (_: Throwable) { true }
            if (!allowed) {
                /* More options → SIP network policy pauses SIP on the disallowed transport. */
                sipPolicyAllowed = false
                try { core?.setNetworkReachable(false) } catch (_: Exception) { }
                isRegistered = false
                regFailCount = 0
                val msg = try { ctx?.let { More2.networkPolicyPausedLabel(it) } ?: "SIP Offline" } catch (_: Throwable) { "SIP Offline" }
                lastRegistrationMessage = msg
                CallBridge.activity?.registered = false
                CallBridge.activity?.registrationMessage = msg
            } else {
                /* Re-declare the network as reachable so liblinphone re-binds its SIP sockets to
                   the new Wi-Fi/mobile interface before registering again. */
                try { core?.setNetworkReachable(true) } catch (_: Exception) { }
                if (!sipPolicyAllowed) {
                    sipPolicyAllowed = true
                    /* Accounts were added while the policy blocked registration: rebuild them now. */
                    ctx?.let { applyAccounts(it) }
                } else core?.refreshRegisters()
            }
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
        /* onLost intentionally does nothing for normal use: refreshing on lost only causes
           register flapping when switching between Wi-Fi and mobile data. When a SIP network
           policy is active, re-check shortly so SIP pauses the moment its allowed network is gone. */
        override fun onLost(network: Network) {
            try {
                val policy = appContext?.let { More2.networkPolicy(it) } ?: 0
                if (policy != 0 && !callActive) scheduleRefresh(2500)
            } catch (_: Throwable) { }
        }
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
                                val remoteNumber = call.remoteAddress?.username ?: call.remoteAddressAsString.orEmpty()
                                /* More options → can hide the provider's display name and show the number only. */
                                val sipNameOn = appContext?.let { More2.showSipName(it) } ?: true
                                val remoteName = if (sipNameOn) {
                                    call.remoteAddress?.displayName?.takeIf { it.isNotBlank() } ?: remoteNumber.ifBlank { "Incoming caller" }
                                } else remoteNumber.ifBlank { "Incoming caller" }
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
                                    val moreAllowed = smartCtx != null && !isBlockedNumber(smartCtx, remoteNumber) &&
                                        (!MoreOpt.whitelistOn(smartCtx) || MoreOpt.whitelistAllows(smartCtx, remoteNumber, contactNameFor(remoteNumber))) &&
                                        !(MoreOpt.blockPrivate(smartCtx) && remoteNumber.filter { it.isDigit() }.isBlank())
                                    if (smartCtx != null && moreAllowed) {
                                        if (!silent) VoiceAnnounce.announce(smartCtx, remoteName, remoteNumber)
                                        val autoHeadsetOk = !MoreOpt.autoAnswerHeadsetOnly(smartCtx) || MoreOpt.headsetConnected(smartCtx)
                                        if (!waiting && autoHeadsetOk && AutoAnswer.matches(smartCtx, remoteNumber)) {
                                            mainHandler.postDelayed({
                                                try {
                                                    if (call.state == Call.State.IncomingReceived) {
                                                        SipLogBuffer.append("INFO", "call", "auto answer — " + remoteNumber + " is on the auto-answer list")
                                                        answerCall()
                                                    }
                                                } catch (_: Throwable) { }
                                            }, MoreOpt.autoAnswerDelayMs(smartCtx))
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
                                    endVibrationFired = false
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
                                /* More options → whitelist mode / private-number block. */
                                val moreBlocked = ctx != null && (
                                    (MoreOpt.blockPrivate(ctx) && remoteNumber.filter { it.isDigit() }.isBlank()) ||
                                    (MoreOpt.whitelistOn(ctx) && !MoreOpt.whitelistAllows(ctx, remoteNumber, contactNameFor(remoteNumber)))
                                )
                                /* Settings → Calling: call waiting off means a second call is refused. */
                                val waitingRefused = waiting && !sipPrefBool("setting:callWaiting", true)
                                when {
                                    ctx != null && isBlockedNumber(ctx, remoteNumber) -> {
                                        incomingCallerNumber = ""
                                        missedReplyDone = true
                                        try { call.decline(Reason.Busy) } catch (_: Exception) { }
                                    }
                                    moreBlocked -> {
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
                                        val allowAlwaysQuiet = ctx != null && MoreOpt.isQuietAlways(ctx, remoteNumber)
                                        if (quietHoursActive() && !allowFavQuiet && !allowAlwaysQuiet) {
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
                                endVibrationFired = false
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
                                /* A bounce to our own extension walks the dial plan to the next
                                   form (see handleSelfCallBounce); only the last candidate is
                                   reported once and left running. */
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
                                rememberDialHost(call)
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
                                /* The foreground leg ended while another call is still live underneath it
                                   (Add-call used, then the second party hung up — or the red button ended
                                   just that leg): bring the held call back instead of tearing the whole
                                   call UI down around a conversation that never actually ended. Without
                                   this, the teardown below zeroed the timer/connected mirror and nothing
                                   ever resumed the held call, so it stayed silently on hold — the call
                                   looked dropped even though liblinphone still had it. */
                                val heldOther = try {
                                    core.calls.firstOrNull { o ->
                                        o !== call && (o.state == Call.State.Paused || o.state == Call.State.Pausing || o.state == Call.State.Resuming)
                                    } ?: core.calls.firstOrNull { o ->
                                        o !== call && (o.state == Call.State.StreamsRunning || o.state == Call.State.Connected)
                                    }
                                } catch (_: Throwable) { null }
                                if (heldOther != null) {
                                    stopIncomingVibration()
                                    if (a != null) a.callWaiting = false
                                    activeCall = heldOther
                                    callActive = true
                                    val hNum = try { heldOther.remoteAddress?.username.orEmpty() } catch (_: Throwable) { "" }
                                    val hName = try { heldOther.remoteAddress?.displayName?.takeIf { it.isNotBlank() } ?: hNum } catch (_: Throwable) { hNum }
                                    if (hNum.isNotBlank()) {
                                        activeSipNumber = hNum
                                        if (a != null) { a.activeNumber = hNum; a.activeCallName = hName }
                                    }
                                    try {
                                        val sd = heldOther.callLog?.startDate ?: 0L
                                        if (sd > 0L) {
                                            callStartedAt = sd * 1000L
                                            callStartedAtMirror = sd * 1000L
                                            if (a != null) a.callStartedAt = sd * 1000L
                                        }
                                    } catch (_: Throwable) { }
                                    val hConnected = try { heldOther.state == Call.State.StreamsRunning || heldOther.state == Call.State.Connected } catch (_: Throwable) { false }
                                    callConnected = hConnected
                                    sipCallIncoming = false
                                    lastCallState = if (hConnected) "In call" else "Calling\u2026"
                                    if (a != null) { a.callState = lastCallState; a.callConnected = hConnected }
                                    try {
                                        val hst = heldOther.state
                                        if (hst == Call.State.Paused || hst == Call.State.Pausing) heldOther.resume()
                                    } catch (_: Throwable) { }
                                    showCallNotification()
                                    refreshCallMirror()
                                    return@post
                                }
                                stopIncomingVibration()
                                if (a != null && a.callWaiting && call.remoteAddress?.username.orEmpty() == a.waitingNumber) a.callWaiting = false
                                cancelForwardTimer()
                                val startedTs = callStartedAt.takeIf { it > 0L } ?: callStartedAtMirror.takeIf { it > 0L } ?: a?.callStartedAt ?: 0L
                                val wasConnected = callConnected || (a?.callConnected == true)
                                if (wasConnected && !endVibrationFired) {
                                    endVibrationFired = true
                                    appContext?.let { c -> if (MoreOpt.vibrateOnEnd(c)) MoreOpt.endVibrate(c) }
                                }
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
                                        if (dialLoopActive && !sipCallIncoming) {
                                            /* v1.5.117 — no fixed cap: keep dialing one after the
                                               next automatically until the call connects or the
                                               user stops the call (End / Decline). */
                                            try {
                                                SipLogBuffer.append("WARN", "dial", "no number format or transport left for “$dialOriginalNumber” → retrying automatically (একের পর এক call)")
                                            } catch (_: Throwable) { }
                                            try {
                                                val ctx = appContext
                                                if (ctx != null) mainHandler.post {
                                                    try { android.widget.Toast.makeText(ctx, lx("Retrying automatically — the provider is not letting this call through…", "স্বয়ংক্রিয়ভাবে আবার চেষ্টা করা হচ্ছে — প্রোভাইডারটি কলটি যেতে দিচ্ছে না…"), android.widget.Toast.LENGTH_LONG).show() } catch (_: Throwable) { }
                                                }
                                            } catch (_: Throwable) { }
                                            /* Mark this call as the one meant to be replaced: its
                                               late teardown must not reset the fresh call. */
                                            dialRetryFrom = call
                                            sipCallLogged = true
                                            val stale = activeSipLogTs
                                            activeSipLogTs = 0L
                                            appContext?.let { removeSipLogRow(it, stale) }
                                            /* Don't flash the dead “call failed” screen — a fresh dial is coming. */
                                            a?.errorMessage = ""
                                            scheduleDialLoopRetry(call, 2_000L)
                                        } else {
                                            if (a != null) a.errorMessage = outgoingDialHelp(dialOriginalNumber, why)
                                        }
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
                                /* v1.5.117 — a clean End/Released (remote hung up, or a successful
                                   call) is the end of the dial: disarm the automatic retry loop.
                                   Only for outgoing calls — an incoming leg ending must not
                                   kill an active outgoing loop — and Error-with-loop is
                                   handled by the give-up branch above. */
                                if (!sipCallIncoming && state != Call.State.Error && retryDialUri == null && pendingRetryStage == null) {
                                    dialLoopActive = false
                                }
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

    /** More options → SIP network policy changed: pause or resume SIP right away. */
    fun applyNetworkPolicy() {
        if (callActive) { refreshPending = true; return }
        scheduleRefresh(120)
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
        val policyOk = try { More2.sipAllowedNow(context) } catch (_: Throwable) { true }
        sipPolicyAllowed = policyOk
        try { c.setNetworkReachable(policyOk) } catch (_: Exception) { }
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
                params.setRegisterEnabled(a.enabled && policyOk)
                /* 120 s keeps mobile 4G+ CGNAT bindings warm so incoming INVITEs reach the phone. */
                try { params.setExpires(More2.sipExpirySec(context)) } catch (_: Exception) { }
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
            lastRegistrationMessage = when {
                !policyOk -> More2.networkPolicyPausedLabel(context)
                c.accountList.isNotEmpty() -> "Registering…"
                else -> "SIP Offline"
            }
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
                /* G.722 is a 16 kHz codec: writing rate=8000 (the old else-branch) clocked a
                   negotiated G.722 stream wrong at the engine — garbled, choppy voice. */
                val rate = if (mime == "opus" || mime.equals("G722", true)) "16000" else "8000"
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
            /* Jitter buffer: jittery mobile paths (BD 4G to an IPTSP server) underrun the stock
               ~60 ms nominal buffer audibly — speech arrives in pieces. Adaptive jitter
               compensation on with a 120 ms nominal size absorbs typical spikes at a modest
               latency cost. Reflection because the binding name varies between liblinphone builds. */
            try {
                c.javaClass.methods.firstOrNull { it.name == "enableAudioAdaptiveJittcomp" && it.parameterTypes.size == 1 }?.invoke(c, true)
            } catch (_: Throwable) { }
            try {
                c.javaClass.methods.firstOrNull { it.name == "setAudioJittcomp" && it.parameterTypes.size == 1 }?.invoke(c, 120)
            } catch (_: Throwable) { }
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
            val pattern = MoreOpt.vibrationPattern(ctx)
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

    private fun dialHostKey(accountKey: String) = "sip:dialhost:" + accountKey.trim().lowercase(java.util.Locale.US)

    /** The account's proxy/server host (from its saved proxy field), or "" when it has none. */
    private fun proxyHostOfAccount(accountKey: String): String = try {
        val ctx = appContext ?: return ""
        val m = loadSipAccounts(ctx).firstOrNull { accountKeyOf(it.user, it.domain) == accountKey } ?: return ""
        val raw = m.proxy.trim().lowercase(java.util.Locale.US)
        if (raw.isBlank()) "" else raw
            .removePrefix("sips:").removePrefix("sip:")
            .substringAfterLast('@')
            .substringBefore(';').substringBefore('/').substringBefore(':').trim()
    } catch (_: Exception) { "" }

    /** Which Request-URI host actually routed a call for this account: "proxy" or "identity". */
    private fun rememberedDialHost(accountKey: String): String = try {
        if (accountKey.isBlank()) "" else sipPrefs()?.getString(dialHostKey(accountKey), "").orEmpty()
    } catch (_: Exception) { "" }

    /**
     * Remembers which R-URI host routed this connected outgoing call, so the next call to the
     * same account starts with the host the provider accepts (ICC-style panels: the proxy host).
     * A call bounced back to our own extension never counts as a success.
     */
    private fun rememberDialHost(call: Call) {
        try {
            if (sipCallIncoming || activeAccountKey.isBlank() || dialUsedUri.isBlank()) return
            if (isBouncedToSelf(call)) return
            val mode = if (dialUsedUri.contains('@') && dialProxyHost.isNotBlank() &&
                dialUsedUri.substringAfter('@').substringBefore(';').substringBefore(':').trim().equals(dialProxyHost, true)) {
                "proxy"
            } else "identity"
            sipPrefs()?.edit()?.putString(dialHostKey(activeAccountKey), mode)?.apply()
        } catch (_: Throwable) { }
    }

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

        /* v1.5.117 — Bangladesh country-code numbers (+880…, 880…, 00880…).
           A saved contact written as +8801786721079 used to be tried first and the provider
           answered "number is wrong", while the same number typed as 01890047742 went through.
           The national 0-prefixed form is what routes, so it is tried first — a saved contact
           with a +88 prefix now works by itself, with zero manual fixes. Every other legal form
           (national, 880…, +880…, 00880…) stays behind it as the automatic retry ladder, and the
           as-typed form is always kept as one of them so nothing is ever lost. */
        val intlDigits = digits.removePrefix("00")
        if (intlDigits.startsWith("880") && intlDigits.length in 12..14) {
            val national = intlDigits.substring(3).removePrefix("0")
            if (national.length in 6..12 && national.all { it.isDigit() }) {
                push("0" + national)                 // 0178... : the form the provider routes
                push(national)                        // bare national: 178...
                push("880" + national)                // international, no '+'
                if (typed.startsWith("+")) push(typed)            // as typed (with '+')
                else push("+880" + national)                      // +880178...
                push("00" + intlDigits)               // 00... : 00-prefix fallback
                if (out.size > 1) return out.take(5)
            }
        }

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
                    ?.remove(dialHostKey(accountKey))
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
        /* The provider answered with our own extension: this INVITE form (number format and/or
           Request-URI host) is unroutable on that panel — ICC-style panels route only
           number@<proxy host> and bounce number@<identity domain> back to the caller, which is
           why such an account shows online and receives calls but no outgoing call ever
           arrives. A leg ringing ourselves has no real party on it, so dropping it and walking
           the dial plan to the next candidate (like the dial watchdog does on silence) cannot
           hurt a real conversation. Only when the plan is exhausted is the call left running
           and reported once, as in v1.6.0. */
        if (dialRetryFrom !== call && !sipCallIncoming && dialIndex < dialCandidates.lastIndex) {
            val nextForm = dialCandidates.getOrNull(dialIndex + 1)
            if (nextForm != null) {
                dialIndex += 1
                try {
                    SipLogBuffer.append("WARN", "dial", "provider connected the INVITE to $dialOriginalNumber back to our own extension ($dialUsedUri) -> trying next form \u201c$nextForm\u201d")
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
                return true
            }
        }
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
                    val stage = nextTransportStage()
                    if (stage == null) {
                        /* v1.5.117 — no number format or transport stage left: keep dialing one
                           after the next automatically, until the call connects or the user stops. */
                        if (dialLoopActive) {
                            try {
                                SipLogBuffer.append("WARN", "dial", "no SIP reply to the INVITE to ${dialUsedUri} for 18 s and no format or transport left → retrying automatically (একের পর এক call)")
                            } catch (_: Throwable) { }
                            dialRetryFrom = call
                            sipCallLogged = true
                            val stale = activeSipLogTs
                            activeSipLogTs = 0L
                            appContext?.let { removeSipLogRow(it, stale) }
                            scheduleDialLoopRetry(call, 2_000L)
                        }
                        return
                    }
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

    /** v1.5.117 — stop the automatic retry loop (user pressed End / Decline, or a new dial superseded it). */
    private fun cancelDialLoop() {
        dialLoopActive = false
        dialLoopGen += 1
    }

    /**
     * v1.5.117 — schedules the next full-cycle retry of the current dial (every number format,
     * every transport rescue stage, the G.711-only attempt — one after the next, automatically,
     * with no fixed cap). Stale timers die on the generation check.
     */
    private fun scheduleDialLoopRetry(call: Call?, delayMs: Long) {
        if (!dialLoopActive) return
        val gen = dialLoopGen
        val number = dialOriginalNumber
        val name = dialName
        val account = dialAccountIndex
        val video = dialVideo
        if (number.isBlank()) return
        mainHandler.postDelayed({
            if (!dialLoopActive || gen != dialLoopGen) return@postDelayed
            try { call?.terminate() } catch (_: Throwable) { }
            try { startSipCall(number, name, account, video) } catch (_: Throwable) { }
        }, delayMs)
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
        if (!rescue && uriNumber.isBlank()) {
            val policyCtx: Context? = appContext ?: a
            if (policyCtx != null && !More2.sipAllowedNow(policyCtx)) {
                a?.errorMessage = More2.networkPolicyBlockedMessage(policyCtx)
                return false
            }
        }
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
                dialLoopGen += 1              /* invalidate stale scheduled loop retries */
                dialLoopActive = true
                /* NOTE (v1.5.117): do NOT clear dialRetryFrom here. A scheduled loop redial
                   leaves an old, already-torn-down call as dialRetryFrom; the fresh dial
                   must NOT reset that guard, otherwise the old call's late End/Released
                   event would tear this fresh call's mirror down. */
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
                   exactly like Linphone does.
                   ICC / IP-PBX panels (the v1.5.90 case, dropped again in v1.5.99) route ONLY
                   when the Request-URI host is their proxy/server host: offered the identity
                   domain they bounce the INVITE back to our own extension, so the account shows
                   online and receives calls yet no outgoing call reaches its destination —
                   while Linphone/Zoiper, entered with a single server field, dial
                   number@<server> and work. So when the account's proxy host differs from its
                   identity domain, the same formats are appended as sip:<format>@<proxy host>,
                   tried automatically after the standard forms fail or bounce; providers that
                   route the identity domain never reach them. A remembered working host
                   (rememberDialHost) is tried first instead. Automatic — no setting needed. */
                val plan = dialFormats(clean, activeAccountKey)
                val identityDomain = account?.params?.identityAddress?.domain.orEmpty()
                val proxyHost = proxyHostOfAccount(activeAccountKey)
                dialIdentityDomain = identityDomain
                dialProxyHost = proxyHost
                val proxyForms = if (proxyHost.isNotBlank() && !proxyHost.equals(identityDomain, true)) {
                    plan.filter { !it.contains('@') && !it.startsWith("sip:", true) }.map { f -> "sip:$f@$proxyHost" }
                } else emptyList()
                val hostFirst = rememberedDialHost(activeAccountKey)
                dialCandidates = if (hostFirst == "proxy" && proxyForms.isNotEmpty()) {
                    (proxyForms + plan).distinct()
                } else {
                    (plan + proxyForms).distinct()
                }.take(10)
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
            endVibrationFired = false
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
            /* ICC-style panels route only number@<proxy host> (see startSipCall): once a normal
               call has learned that this account needs the proxy host, second calls go there
               straight away instead of bouncing back to ourselves. */
            val learnedProxy = if (rememberedDialHost(activeAccountKey) == "proxy") proxyHostOfAccount(activeAccountKey) else ""
            val hostForSecond = learnedProxy.ifBlank { domain }
            val target = if (clean.startsWith("sip:") || clean.contains("@")) clean else "sip:$clean@$hostForSecond"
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
            val live = try {
                c.calls.filter {
                    it.state == Call.State.StreamsRunning || it.state == Call.State.Connected ||
                        it.state == Call.State.Paused || it.state == Call.State.Pausing || it.state == Call.State.Resuming
                }
            } catch (_: Exception) { emptyList() }
            if (live.size < 2) return false
            /* Bring the held leg back first and WAIT until both calls are connected
               before conferencing: addAllToConference() while the other call is still
               Pausing/Resuming made liblinphone refuse the conference (or drop a leg),
               which looked like "Merge drops the call". Nothing is terminated here, so
               a failed merge leaves both calls exactly as they were. */
            live.filter { it.state == Call.State.Paused || it.state == Call.State.Pausing }.forEach {
                try { it.resume() } catch (_: Exception) { }
            }
            fun tryConference(tries: Int) {
                try {
                    val up = try { c.calls.count { it.state == Call.State.StreamsRunning || it.state == Call.State.Connected } } catch (_: Exception) { 0 }
                    if (up >= 2 || tries >= 16) {
                        try { c.addAllToConference() } catch (_: Exception) { }
                        try { c.enterConference() } catch (_: Exception) { }
                        lastCallState = "Conference"
                        CallBridge.activity?.callState = "Conference"
                        showCallNotification()
                        refreshCallMirror()
                        return
                    }
                } catch (_: Exception) { }
                mainHandler.postDelayed({ tryConference(tries + 1) }, 250L)
            }
            tryConference(0)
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
        cancelDialLoop()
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
    /* Ends only the call the user is talking on. If another call is held, it is brought
       back instead of dropping everything: pressing the red button during Add-call or
       an attended transfer must never kill the first conversation. Returns true when a
       held call was resumed (the call screen stays up). */
    fun endForegroundCall(preferIncoming: Boolean = false): Boolean {
        cancelDialLoop()
        val c = core ?: return false
        return try {
            fun liveState(s: Call.State) = s != Call.State.End && s != Call.State.Error && s != Call.State.Released
            val all = try { c.calls.toList() } catch (_: Exception) { emptyList() }
            val target = (if (preferIncoming) all.firstOrNull { it.state == Call.State.IncomingReceived } else null)
                ?: all.firstOrNull { it.state == Call.State.StreamsRunning }
                ?: all.firstOrNull { it === activeCall && liveState(it.state) }
                ?: all.firstOrNull { liveState(it.state) }
                ?: return false
            val held = all.firstOrNull { it !== target && (it.state == Call.State.Paused || it.state == Call.State.Pausing || it.state == Call.State.Resuming) }
                ?: all.firstOrNull { it !== target && liveState(it.state) }
            fun kill(call: Call) {
                try {
                    val st = call.state
                    if (st == Call.State.IncomingReceived) call.decline(Reason.Declined)
                    else if (liveState(st)) call.terminate()
                } catch (_: Exception) { }
            }
            kill(target)
            /* Re-sweep the SAME call only, in case a late 200 OK arrives right after End. */
            mainHandler.postDelayed({ try { if (liveState(target.state)) kill(target) } catch (_: Throwable) { } }, 350L)
            mainHandler.postDelayed({ try { if (liveState(target.state)) kill(target) } catch (_: Throwable) { } }, 950L)
            /* Deliberately no scheduleReleaseCallLocks(): a held call takes over. */
            if (held != null) {
                activeCall = held
                fun resumeHeld(tries: Int) {
                    try {
                        val st = held.state
                        if ((st == Call.State.Paused || st == Call.State.Pausing) && tries < 12) {
                            try { held.resume() } catch (_: Exception) { }
                            mainHandler.postDelayed({ resumeHeld(tries + 1) }, 250L)
                        }
                    } catch (_: Throwable) { }
                    refreshCallMirror()
                }
                mainHandler.postDelayed({ resumeHeld(0) }, 300L)
                refreshCallMirror()
                true
            } else {
                scheduleReleaseCallLocks()
                false
            }
        } catch (_: Exception) { false }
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
    private var codecFallbackReverted = false
    private var poorQualitySamples = 0
    private var goodQualitySamples = 0
    private var codecWatchStartedAt = 0L

    private fun startCodecWatch() {
        stopCodecWatch()
        val ctx = appContext ?: return
        if (!ctx.getSharedPreferences("callerx", Context.MODE_PRIVATE).getBoolean("setting:autoCodec", true)) return
        codecWatchStartedAt = System.currentTimeMillis()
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
                /* Warm-up grace: the first seconds of a mobile-data call often measure badly
                   while the path, jitter buffer and adaptive rate control settle. The old
                   watcher switched to low-bandwidth (narrowband, no Opus) on two such early
                   samples and never switched back — the whole call stayed muffled and broken
                   sounding ("voice is not clear"). Wait ~15 s, demand sustained poor quality,
                   and restore full bandwidth if the dip turns out to be transient. */
                val warmupDone = System.currentTimeMillis() - codecWatchStartedAt > 15_000L
                if (warmupDone && quality in 0.05f..1.6f) {
                    poorQualitySamples++
                    goodQualitySamples = 0
                } else if (quality > 2.2f) {
                    goodQualitySamples++
                    poorQualitySamples = 0
                } else {
                    poorQualitySamples = 0
                    goodQualitySamples = 0
                }
                if (!codecFallbackApplied && poorQualitySamples >= 4) {
                    if (updateCallParams(call) { p -> p.setLowBandwidthEnabled(true); true }) {
                        codecFallbackApplied = true
                        CallBridge.activity?.errorMessage = "Weak network detected \u00b7 switched to low-bandwidth audio to keep the call stable."
                    }
                } else if (codecFallbackApplied && !codecFallbackReverted && goodQualitySamples >= 3) {
                    /* The dip was transient: give the caller full-bandwidth audio back instead
                       of leaving the rest of the call narrowband. One revert per call. */
                    if (updateCallParams(call) { p -> p.setLowBandwidthEnabled(false); true }) {
                        codecFallbackReverted = true
                        codecFallbackApplied = false
                        goodQualitySamples = 0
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
        codecFallbackReverted = false
        poorQualitySamples = 0
        goodQualitySamples = 0
        codecWatchStartedAt = 0L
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
        val active = calls.firstOrNull { it.state == Call.State.StreamsRunning || it.state == Call.State.Connected }
        val other = calls.firstOrNull { it != active && (it.state == Call.State.Paused || it.state == Call.State.StreamsRunning || it.state == Call.State.Connected) }
        if (active == null || other == null) {
            CallBridge.activity?.errorMessage = "Attended transfer needs two connected calls \u2014 answer the second call first, then transfer."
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
        val cal = java.util.Calendar.getInstance()
        /* More options → quiet-day selection (defaults to every day). */
        appContext?.let { ctx -> if (!MoreOpt.quietDayEnabled(ctx, cal)) return false }
        val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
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
            val privateNotif = More2.notifPrivacy(ctx)
            val builder = androidx.core.app.NotificationCompat.Builder(ctx, "callerx_missed")
                .setSmallIcon(android.R.drawable.sym_call_missed)
                .setContentTitle(
                    if (privateNotif) (if (count > 1) "$count missed calls" else "Missed call")
                    else if (count > 1) "$count missed calls" else "Missed call · ${name.ifBlank { number }}"
                )
                .setContentText(
                    if (privateNotif) "Tap to open CallerX"
                    else buildString {
                        if (count > 1) append("Last: ${name.ifBlank { number }} · ")
                        append(number)
                        if (accountLabel.isNotBlank()) append(" · ").append(accountLabel)
                    }
                )
                .setSubText(if (accountLabel.isNotBlank() && !privateNotif) accountLabel else null)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setNumber(count)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            if (privateNotif) builder.setVisibility(androidx.core.app.NotificationCompat.VISIBILITY_SECRET)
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
            try { AutoUpdate.tick(this@SipKeepAliveService.applicationContext) } catch (_: Throwable) { }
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
        try { AutoUpdate.tick(applicationContext) } catch (_: Throwable) { }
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
