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
            TelecomCallBridge.currentCall = call
            TelecomCallBridge.callConnected = false
            TelecomCallBridge.callStartedAt = 0L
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
            if (TelecomCallBridge.currentCall == call) {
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
