package com.callerx.app

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.telecom.PhoneAccount
import android.telecom.TelecomManager
import android.telephony.SubscriptionManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ProximityScreenController {
    private var proximityLock: PowerManager.WakeLock? = null

    @Synchronized
    fun update(context: Context, inActiveCall: Boolean, speakerOn: Boolean, videoOn: Boolean = false) {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        if (!pm.isWakeLockLevelSupported(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK)) return
        val headsetOn = hasExternalAudioRoute(context)
        val shouldHold = inActiveCall && !speakerOn && !headsetOn && !videoOn
        try {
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
        } catch (_: Exception) { }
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
        } catch (_: Exception) { false }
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

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        TelecomCallBridge.service = this
        TelecomCallBridge.currentCall = call
        call.registerCallback(callback)
        updateCallUi(call)
        TelecomCallBridge.launchCallUi = true
        try {
            startActivity(Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("callerx_open_call", true))
        } catch (_: Exception) { }
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        super.onCallAudioStateChanged(audioState)
        val route = audioState.route
        TelecomCallBridge.audioSpeakerOrExternal =
            (route and (CallAudioState.ROUTE_SPEAKER or CallAudioState.ROUTE_BLUETOOTH or CallAudioState.ROUTE_WIRED_HEADSET)) != 0
        syncProximity(TelecomCallBridge.currentCall)
    }

    fun setSpeakerRoute(on: Boolean) {
        TelecomCallBridge.audioSpeakerOrExternal = on
        try { setAudioRoute(if (on) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_EARPIECE) } catch (_: Exception) { }
        syncProximity(TelecomCallBridge.currentCall)
    }

    override fun onCallRemoved(call: Call) {
        call.unregisterCallback(callback)
        if (TelecomCallBridge.currentCall == call) {
            TelecomCallBridge.currentCall = null
            TelecomCallBridge.service = null
            TelecomCallBridge.state = "Call ended"
            TelecomCallBridge.audioSpeakerOrExternal = false
            ProximityScreenController.update(this, inActiveCall = false, speakerOn = false)
        }
        super.onCallRemoved(call)
    }

    private fun syncProximity(call: Call?) {
        val active = call != null && (call.state == Call.STATE_DIALING || call.state == Call.STATE_CONNECTING || call.state == Call.STATE_ACTIVE)
        ProximityScreenController.update(this, inActiveCall = active, speakerOn = TelecomCallBridge.audioSpeakerOrExternal)
    }

    private fun updateCallUi(call: Call) {
        TelecomCallBridge.remoteNumber = call.details.handle?.schemeSpecificPart.orEmpty()
        val handle = call.details.accountHandle
        val telecom = getSystemService(TelecomManager::class.java)
        val account = try { handle?.let { telecom.getPhoneAccount(it) } } catch (_: Exception) { null }
        TelecomCallBridge.source = if (account?.hasCapabilities(PhoneAccount.CAPABILITY_SIM_SUBSCRIPTION) == true) {
            val simSlot = try { getSystemService(SubscriptionManager::class.java).activeSubscriptionInfoList.orEmpty().firstOrNull { it.subscriptionId.toString() == handle?.id }?.simSlotIndex } catch (_: Exception) { null }
            "SIM ${(simSlot ?: 0) + 1}"
        } else "SIP VOIP · HD AUDIO"
        TelecomCallBridge.state = when (call.state) {
            Call.STATE_RINGING -> "Incoming cellular call"
            Call.STATE_CONNECTING, Call.STATE_DIALING -> "Calling…"
            Call.STATE_ACTIVE -> "Connected"
            Call.STATE_DISCONNECTED -> "Call ended"
            else -> "Connecting…"
        }
        syncProximity(call)
    }
}
