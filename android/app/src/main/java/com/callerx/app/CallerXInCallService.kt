package com.callerx.app

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.Ringtone
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.telecom.PhoneAccount
import android.telecom.TelecomManager
import android.telephony.SubscriptionManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal fun triggerCallAnswerVibration(context: Context?) {
    if (context == null) return
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator == null || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            vibrator.vibrate(VibrationEffect.createOneShot(75L, VibrationEffect.DEFAULT_AMPLITUDE), attrs)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(75L)
        }
    } catch (_: Throwable) { }
}

object ProximityScreenController {
    private var proximityLock: PowerManager.WakeLock? = null

    @Synchronized
    fun update(context: Context, inActiveCall: Boolean, speakerOn: Boolean, videoOn: Boolean = false) {
        try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            if (!pm.isWakeLockLevelSupported(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK)) return
            val headsetOn = hasExternalAudioRoute(context)
            val shouldHold = inActiveCall && !speakerOn && !headsetOn && !videoOn
            if (shouldHold) {
                if (proximityLock == null) {
                    proximityLock = pm.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, "callerx:proximity")
                        .apply { setReferenceCounted(false) }
                }
                if (proximityLock?.isHeld == false) proximityLock?.acquire()
            } else {
                if (proximityLock?.isHeld == true) {
                    proximityLock?.release(PowerManager.RELEASE_FLAG_WAIT_FOR_NO_PROXIMITY)
                }
            }
        } catch (_: Throwable) { }
    }

    private fun hasExternalAudioRoute(context: Context): Boolean {
        return try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
            if (Build.VERSION.SDK_INT >= 23) {
                am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { dev ->
                    dev.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                        dev.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                        dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                        dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                        dev.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                        (Build.VERSION.SDK_INT >= 31 && dev.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
                }
            } else {
                @Suppress("DEPRECATION")
                am.isWiredHeadsetOn || am.isBluetoothScoOn
            }
        } catch (_: Throwable) { false }
    }
}

/** State of a telecom call, with the API-31 details fallback used everywhere below. */
internal fun telecomCallState(call: Call): Int = try {
    if (Build.VERSION.SDK_INT >= 31) call.details.state else @Suppress("DEPRECATION") call.state
} catch (_: Throwable) { -1 }

object TelecomCallBridge {
    var service: CallerXInCallService? = null
    var currentCall: Call? = null
    var state by mutableStateOf("")
    var remoteNumber by mutableStateOf("")
    var source by mutableStateOf("SIM 1")
    var launchCallUi by mutableStateOf(false)
    var audioSpeakerOrExternal by mutableStateOf(false)
    var callConnected by mutableStateOf(false)
    var callStartedAt by mutableLongStateOf(0L)
    var connectedVibrationFired = false
    var wasOutgoingCall = false

    /* Call waiting / hold / swap / merge need every live call, not just the last one.
       These are Compose state so the in-call sheet shows Swap/Merge the moment a
       second call appears and hides them again when it ends. */
    var callCount by mutableStateOf(0)
    var heldExists by mutableStateOf(false)
    var waitingIncoming by mutableStateOf(false)
    internal val calls = mutableListOf<Call>()

    internal fun track(call: Call) {
        if (!calls.contains(call)) calls.add(call)
        syncCalls()
    }

    internal fun untrack(call: Call) {
        calls.remove(call)
        syncCalls()
    }

    internal fun syncCalls() {
        callCount = calls.size
        heldExists = calls.any { telecomCallState(it) == Call.STATE_HOLDING }
        val ringing = calls.count { telecomCallState(it) == Call.STATE_RINGING }
        val busy = calls.any { c ->
            val st = telecomCallState(c)
            st == Call.STATE_ACTIVE || st == Call.STATE_HOLDING
        }
        waitingIncoming = ringing > 0 && busy
    }

    /** The call the user is talking on right now. */
    fun activeCall(): Call? = calls.firstOrNull { telecomCallState(it) == Call.STATE_ACTIVE }

    /** The call parked on hold (call 1 while call 2 is answered). */
    fun heldCall(): Call? = calls.firstOrNull { telecomCallState(it) == Call.STATE_HOLDING }

    /** A second incoming call while another one is connected (call waiting). */
    fun waitingCall(): Call? = calls.firstOrNull { telecomCallState(it) == Call.STATE_RINGING }

    /** True when a second line exists, so the sheet offers Swap / Merge. */
    fun hasSecondLine(): Boolean = calls.count {
        val st = telecomCallState(it)
        st == Call.STATE_ACTIVE || st == Call.STATE_HOLDING
    } > 1

    /** Swap: park the connected call, resume the held one. */
    fun swapCalls(): Boolean {
        return try {
            val active = activeCall() ?: return false
            val held = heldCall() ?: return false
            try { active.hold() } catch (_: Throwable) { }
            try { held.unhold() } catch (_: Throwable) { }
            syncCalls()
            true
        } catch (_: Throwable) { false }
    }

    /** Merge: conference the connected call with the held (or just answered) one. */
    fun mergeCalls(): Boolean {
        if (Build.VERSION.SDK_INT < 23) return false
        return try {
            val active = activeCall() ?: return false
            val other = calls.firstOrNull {
                it !== active && (telecomCallState(it) == Call.STATE_HOLDING || telecomCallState(it) == Call.STATE_ACTIVE)
            } ?: return false
            try { active.conference(other) } catch (_: Throwable) { other.conference(active) }
            try { state = "Conference" } catch (_: Throwable) { }
            true
        } catch (_: Throwable) { false }
    }

    /** Call waiting: answer the second call and park the one already connected. */
    fun answerWaiting(): Boolean {
        return try {
            val ringing = waitingCall() ?: return false
            try { activeCall()?.hold() } catch (_: Throwable) { }
            ringing.answer(android.telecom.VideoProfile.STATE_AUDIO_ONLY)
            waitingIncoming = false
            syncCalls()
            true
        } catch (_: Throwable) { false }
    }

    /** Call waiting: reject the second call and keep talking. */
    fun declineWaiting(): Boolean {
        return try {
            val ringing = waitingCall() ?: return false
            ringing.disconnect()   /* rejecting a ringing call == disconnecting it */
            waitingIncoming = false
            syncCalls()
            true
        } catch (_: Throwable) { false }
    }
}

class CallerXInCallService : InCallService() {
    private val callback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            updateCallUi(call)
        }
        override fun onDetailsChanged(call: Call, details: Call.Details) {
            updateCallUi(call)
        }
    }

    private fun compatCallState(call: Call): Int = try {
        if (Build.VERSION.SDK_INT >= 31) call.details.state else @Suppress("DEPRECATION") call.state
    } catch (_: Throwable) {
        try { @Suppress("DEPRECATION") call.state } catch (_: Throwable) { Call.STATE_NEW }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        try {
            TelecomCallBridge.service = this
            TelecomCallBridge.track(call)
            /* A second call must not reset the timer of the one already connected. */
            val firstCall = TelecomCallBridge.calls.count {
                val st = telecomCallState(it)
                st == Call.STATE_ACTIVE || st == Call.STATE_HOLDING || st == Call.STATE_DIALING || st == Call.STATE_CONNECTING
            } <= 1
            TelecomCallBridge.currentCall = call
            if (firstCall) {
                TelecomCallBridge.callConnected = false
                TelecomCallBridge.callStartedAt = 0L
            }
            TelecomCallBridge.connectedVibrationFired = false
            val st = compatCallState(call)
            TelecomCallBridge.wasOutgoingCall = st == Call.STATE_DIALING || st == Call.STATE_CONNECTING || st == Call.STATE_NEW
            call.registerCallback(callback)
            updateCallUi(call)
            TelecomCallBridge.launchCallUi = true
            startActivity(Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("callerx_open_call", true))
        } catch (_: Throwable) { }
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        super.onCallAudioStateChanged(audioState)
        try {
            val route = audioState.route
            TelecomCallBridge.audioSpeakerOrExternal =
                (route and (CallAudioState.ROUTE_SPEAKER or CallAudioState.ROUTE_BLUETOOTH or CallAudioState.ROUTE_WIRED_HEADSET)) != 0
            syncProximity(TelecomCallBridge.currentCall)
        } catch (_: Throwable) { }
    }

    fun setSpeakerRoute(on: Boolean) {
        TelecomCallBridge.audioSpeakerOrExternal = on
        try { setAudioRoute(if (on) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_EARPIECE) } catch (_: Throwable) { }
        syncProximity(TelecomCallBridge.currentCall)
    }

    override fun onCallRemoved(call: Call) {
        try { call.unregisterCallback(callback) } catch (_: Throwable) { }
        try {
            TelecomCallBridge.untrack(call)
            refreshRinging()
            val remaining = TelecomCallBridge.calls.firstOrNull {
                val st = telecomCallState(it)
                st == Call.STATE_ACTIVE || st == Call.STATE_HOLDING || st == Call.STATE_DIALING ||
                    st == Call.STATE_CONNECTING || st == Call.STATE_RINGING
            }
            if (remaining != null) {
                /* One of two calls ended: the other one keeps running on screen. */
                if (TelecomCallBridge.currentCall == call) TelecomCallBridge.currentCall = remaining
                updateCallUi(remaining)
            } else if (TelecomCallBridge.currentCall == call) {
                TelecomCallBridge.currentCall = null
                TelecomCallBridge.service = null
                TelecomCallBridge.state = "Call ended"
                TelecomCallBridge.audioSpeakerOrExternal = false
                TelecomCallBridge.callConnected = false
                TelecomCallBridge.callStartedAt = 0L
                TelecomCallBridge.connectedVibrationFired = false
                TelecomCallBridge.wasOutgoingCall = false
                CallBridge.activity?.let { a ->
                    a.callConnected = false
                    a.callStartedAt = 0L
                }
                ProximityScreenController.update(this, inActiveCall = false, speakerOn = false)
                try {
                    CallBridge.activity?.let { a ->
                        /* The last cellular call is gone: clear the mirror so the "call is
                           running" strip and the forced call screen stop immediately. A SIP
                           call that is still up keeps its own state. */
                        if (!SipEngine.callActive) a.callState = "Call ended"
                    }
                    SipEngine.cancelCallNotification(this)
                } catch (_: Throwable) { }
                /* The row for a finished cellular call must show up without a restart. */
                CallBridge.activity?.let { a -> a.scheduleDataRefresh(300) }
            }
        } catch (_: Throwable) { }
        super.onCallRemoved(call)
    }

    /* ---- v1.5.91: identical ringing for SIM and SIP -----------------------------------
       The service now declares android.telecom.IN_CALL_SERVICE_RINGING, so Android no longer
       rings on its own and this code rings with exactly the ringtone a SIP call uses
       (CallerXRingtone: contact -> account -> Settings -> Ringtone -> phone default).
       Ringer mode is respected, and the "silent during active call" setting is honoured so a
       waiting call never blasts the ringtone into a running conversation. */
    private var ringTone: Ringtone? = null
    private var ringingVibrator: Vibrator? = null
    private var ringingFor: String = ""
    private var ringingActive = false
    /* v1.5.119 — SIM calls get the same smart extras SIP calls already had: the pending
       auto-answer is kept here so it can be cancelled the moment ringing stops. */
    private val autoAnswerHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var autoAnswerRunnable: Runnable? = null

    /** Same quiet-hours window the SIP path uses (Settings → Audio → Quiet hours). */
    private fun quietHoursActive(): Boolean {
        val prefs = CallerXRingtone.prefs(this)
        if (!prefs.getBoolean("setting:quietOn", false)) return false
        val start = prefs.getInt("setting:quietStart", 22).coerceIn(0, 23)
        val end = prefs.getInt("setting:quietEnd", 7).coerceIn(0, 23)
        if (start == end) return false
        val cal = java.util.Calendar.getInstance()
        if (!MoreOpt.quietDayEnabled(this, cal)) return false
        val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
        return if (start < end) hour in start until end else (hour >= start || hour < end)
    }

    /** Saved contact name for the caller, or the number itself when unknown. */
    private fun callerName(number: String): String {
        if (number.isBlank()) return ""
        return try {
            val uri = android.net.Uri.withAppendedPath(
                android.provider.ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                android.net.Uri.encode(number)
            )
            contentResolver.query(uri, arrayOf(android.provider.ContactsContract.PhoneLookup.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getString(0).orEmpty() else "" }
                ?.ifBlank { number } ?: number
        } catch (_: Throwable) { number }
    }

    /** Stops the smart extras that run while a SIM call rings (flip-to-silence, caller
     *  announce, pending auto-answer) — called from onSilenceRinger and stopRinging. */
    private fun stopRingExtras() {
        try { FlipToSilenceDetector.stop() } catch (_: Throwable) { }
        try { VoiceAnnounce.stop() } catch (_: Throwable) { }
        autoAnswerRunnable?.let { try { autoAnswerHandler.removeCallbacks(it) } catch (_: Throwable) { } }
        autoAnswerRunnable = null
    }

    private fun refreshRinging() {
        try {
            val ringCall = TelecomCallBridge.calls.firstOrNull { compatCallState(it) == Call.STATE_RINGING }
            val busy = TelecomCallBridge.calls.any { other ->
                if (other === ringCall) false else {
                    val st = telecomCallState(other)
                    st == Call.STATE_ACTIVE || st == Call.STATE_HOLDING || st == Call.STATE_DIALING
                }
            }
            if (ringCall == null || busy) { stopRinging(); return }
            val number = try { ringCall.details?.handle?.schemeSpecificPart.orEmpty() } catch (_: Throwable) { "" }
            val prefs = CallerXRingtone.prefs(this)
            val silent = try { prefs.getBoolean("setting:silentDuringCall", false) } catch (_: Throwable) { false }
            if (silent && TelecomCallBridge.calls.size > 1) { stopRinging(); return }
            /* Quiet hours: the call still comes in, only the sound stays off — unless the
               caller is starred (and "Allow Favorites during Quiet Hours" is on) or is on
               the always-ring list. Same rule as the SIP path. */
            val norm = number.filter { it.isDigit() || it == '+' }
            val isFavCaller = norm.isNotBlank() && try { prefs.getBoolean("fav:$norm", false) } catch (_: Throwable) { false }
            val allowFavQuiet = try { prefs.getBoolean("setting:quietFavs", true) } catch (_: Throwable) { true } && isFavCaller
            val allowAlwaysQuiet = try { MoreOpt.isQuietAlways(this, number) } catch (_: Throwable) { false }
            if (quietHoursActive() && !allowFavQuiet && !allowAlwaysQuiet) { stopRinging(); return }
            if (ringingActive && ringingFor == number) return
            stopRinging()
            ringingFor = number
            ringingActive = true
            val audioManager = getSystemService(AudioManager::class.java)
            val ringerMode = try { audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL } catch (_: Throwable) { AudioManager.RINGER_MODE_NORMAL }
            /* Normal = tone + vibration, vibrate mode = vibration only, silent = nothing. */
            if (ringerMode == AudioManager.RINGER_MODE_NORMAL) {
                ringTone = CallerXRingtone.start(this, CallerXRingtone.uri(this, number, ""))
            }
            if (ringerMode != AudioManager.RINGER_MODE_SILENT) startRingingVibration()
            /* Smart extras, exactly like a SIP call: announce the caller, watch for a
               face-down flip, and auto-answer numbers on the auto-answer list. */
            if (ringerMode != AudioManager.RINGER_MODE_SILENT) {
                try { VoiceAnnounce.announce(this, callerName(number), number) } catch (_: Throwable) { }
            }
            try { FlipToSilenceDetector.start(this) { stopRinging() } } catch (_: Throwable) { }
            val autoHeadsetOk = try { !MoreOpt.autoAnswerHeadsetOnly(this) || MoreOpt.headsetConnected(this) } catch (_: Throwable) { true }
            if (autoHeadsetOk && try { AutoAnswer.matches(this, number) } catch (_: Throwable) { false }) {
                val target = ringCall
                val r = Runnable {
                    try {
                        if (compatCallState(target) == Call.STATE_RINGING) {
                            target.answer(android.telecom.VideoProfile.STATE_AUDIO_ONLY)
                        }
                    } catch (_: Throwable) { }
                }
                autoAnswerRunnable = r
                autoAnswerHandler.postDelayed(r, try { MoreOpt.autoAnswerDelayMs(this) } catch (_: Throwable) { 1500L })
            }
        } catch (_: Throwable) { }
    }

    private fun startRingingVibration() {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return
            val pattern = CallerXRingtone.vibrationPattern(this)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0), CallerXRingtone.vibrationAttributes())
            } else {
                @Suppress("DEPRECATION") vibrator.vibrate(pattern, 0)
            }
            ringingVibrator = vibrator
        } catch (_: Throwable) { }
    }

    /** Volume / power key: silence the ringer (we ring ourselves because of IN_CALL_SERVICE_RINGING). */
    override fun onSilenceRinger() {
        try { super.onSilenceRinger() } catch (_: Throwable) { }
        CallerXRingtone.stop(ringTone)
        ringTone = null
        try { ringingVibrator?.cancel() } catch (_: Throwable) { }
        ringingVibrator = null
        stopRingExtras()
    }

    private fun stopRinging() {
        CallerXRingtone.stop(ringTone)
        ringTone = null
        ringingFor = ""
        ringingActive = false
        try { ringingVibrator?.cancel() } catch (_: Throwable) { }
        ringingVibrator = null
        stopRingExtras()
    }

    override fun onDestroy() {
        stopRinging()
        super.onDestroy()
    }

    private fun syncProximity(call: Call?) {
        val st = call?.let { compatCallState(it) }
        val active = st == Call.STATE_DIALING || st == Call.STATE_CONNECTING || st == Call.STATE_ACTIVE
        ProximityScreenController.update(this, inActiveCall = active, speakerOn = TelecomCallBridge.audioSpeakerOrExternal)
    }

    private fun updateCallUi(call: Call) {
        try {
            TelecomCallBridge.syncCalls()
            refreshRinging()
            val stNow = compatCallState(call)
            /* Call waiting: the second (ringing) call must not overwrite the details of the
               call that is already connected — it only turns on the waiting banner. */
            val connected = TelecomCallBridge.calls.firstOrNull {
                val st = telecomCallState(it)
                (st == Call.STATE_ACTIVE || st == Call.STATE_HOLDING) && it !== call
            }
            if (stNow == Call.STATE_RINGING && connected != null) {
                TelecomCallBridge.waitingIncoming = true
                return
            }
            val details = call.details
            TelecomCallBridge.remoteNumber = details?.handle?.schemeSpecificPart.orEmpty()
            val handle = details?.accountHandle
            val telecom = getSystemService(TelecomManager::class.java)
            val account = try { handle?.let { telecom?.getPhoneAccount(it) } } catch (_: Throwable) { null }
            TelecomCallBridge.source = if (account?.hasCapabilities(PhoneAccount.CAPABILITY_SIM_SUBSCRIPTION) == true) {
                val simSlot = try {
                    getSystemService(SubscriptionManager::class.java)?.activeSubscriptionInfoList.orEmpty()
                        .firstOrNull { it.subscriptionId.toString() == handle?.id }?.simSlotIndex
                } catch (_: Throwable) { null }
                "SIM ${(simSlot ?: 0) + 1}"
            } else "SIP VOIP · HD AUDIO"
            val st = compatCallState(call)
            val wasConnected = TelecomCallBridge.callConnected
            if (st == Call.STATE_DIALING || st == Call.STATE_CONNECTING) {
                TelecomCallBridge.wasOutgoingCall = true
            }
            if (st == Call.STATE_ACTIVE) {
                TelecomCallBridge.callConnected = true
                if (TelecomCallBridge.callStartedAt == 0L) TelecomCallBridge.callStartedAt = System.currentTimeMillis()
                CallBridge.activity?.let { a ->
                    a.callConnected = true
                    if (a.callStartedAt == 0L) a.callStartedAt = TelecomCallBridge.callStartedAt
                }
                if (TelecomCallBridge.wasOutgoingCall && !TelecomCallBridge.connectedVibrationFired) {
                    TelecomCallBridge.connectedVibrationFired = true
                    triggerCallAnswerVibration(applicationContext)
                }
            } else if (st == Call.STATE_RINGING || st == Call.STATE_DISCONNECTED) {
                if (st == Call.STATE_DISCONNECTED && wasConnected && MoreOpt.vibrateOnEnd(applicationContext)) {
                    MoreOpt.endVibrate(applicationContext)
                }
                TelecomCallBridge.callConnected = false
                TelecomCallBridge.callStartedAt = 0L
                CallBridge.activity?.let { a ->
                    a.callConnected = false
                    a.callStartedAt = 0L
                }
            }
            TelecomCallBridge.state = when (st) {
                Call.STATE_RINGING -> "Incoming cellular call"
                Call.STATE_CONNECTING, Call.STATE_DIALING -> "Calling…"
                Call.STATE_ACTIVE -> "Connected"
                Call.STATE_HOLDING -> "On hold"
                Call.STATE_DISCONNECTING, Call.STATE_DISCONNECTED -> "Call ended"
                else -> "Connecting…"
            }
            /* v1.5.92: mirror the cellular call into the Activity fields the ongoing-call
               notification reads, then post it - a SIM call now has the same notification as a
               SIP call, with the number on it, so tapping it returns to the call screen. */
            try {
                CallBridge.activity?.let { a ->
                    a.activeNumber = TelecomCallBridge.remoteNumber
                    a.callState = TelecomCallBridge.state
                    a.activeCallSource = TelecomCallBridge.source
                }
                if (st != Call.STATE_DISCONNECTED && st != Call.STATE_NEW && st != Call.STATE_SELECT_PHONE_ACCOUNT) {
                    SipEngine.showCallNotification(this)
                }
            } catch (_: Throwable) { }
            syncProximity(call)
        } catch (_: Throwable) { }
    }
}
