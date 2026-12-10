package com.callerx.app

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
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
            active.conference(other)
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
                /* The row for a finished cellular call must show up without a restart. */
                CallBridge.activity?.let { a -> a.scheduleDataRefresh(300) }
            }
        } catch (_: Throwable) { }
        super.onCallRemoved(call)
    }

    private fun syncProximity(call: Call?) {
        val st = call?.let { compatCallState(it) }
        val active = st == Call.STATE_DIALING || st == Call.STATE_CONNECTING || st == Call.STATE_ACTIVE
        ProximityScreenController.update(this, inActiveCall = active, speakerOn = TelecomCallBridge.audioSpeakerOrExternal)
    }

    private fun updateCallUi(call: Call) {
        try {
            TelecomCallBridge.syncCalls()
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
                Call.STATE_DISCONNECTED -> "Call ended"
                else -> "Connecting…"
            }
            syncProximity(call)
        } catch (_: Throwable) { }
    }
}
