package com.callerx.app

import android.telecom.Call
import android.telecom.CallScreeningService

/**
 * Rejects blocked / wildcard-matched numbers *before* the phone rings.
 * Only active when Android has granted CallerX the call-screening role
 * (the system asks for it once CallerX is the default dialer), and only
 * when "Block before ringing" is enabled in Settings.
 */
class CallerXScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val response = CallResponse.Builder()
        try {
            val prefs = getSharedPreferences("callerx", MODE_PRIVATE)
            /* Outgoing calls are screened too on Android 10+: never block the user's own dial-out. */
            if (android.os.Build.VERSION.SDK_INT >= 29 && callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
                respondToCall(callDetails, response.build())
                return
            }
            val enabled = prefs.getBoolean("setting:screening", true)
            val number = callDetails.handle?.schemeSpecificPart.orEmpty()
            if (!enabled) {
                respondToCall(callDetails, response.build())
                return
            }
            /* More options → private-number block and whitelist mode are also enforced
               before the phone rings (when CallerX holds the screening role). */
            val privateBlocked = MoreOpt.blockPrivate(this) && number.filter { it.isDigit() }.isBlank()
            val whitelistBlocked = MoreOpt.whitelistOn(this) && !MoreOpt.whitelistAllows(this, number)
            /* Settings → Security → Block unknown callers: a number that is not in the
               phone's contacts never rings, exactly like a blocked number. */
            val unknownBlocked = prefs.getBoolean("setting:blockUnknown", false) &&
                number.isNotBlank() && !MoreOpt.isContact(this, number)
            val blocked = isBlockedNumber(this, number) || privateBlocked || whitelistBlocked || unknownBlocked
            if (blocked) {
                response.setDisallowCall(true)
                response.setRejectCall(true)
                /* A screened-out call must not ring, vibrate or even leave a notification. */
                response.setSkipNotification(true)
                response.setSilenceCall(true)
            }
        } catch (_: Exception) { }
        try { respondToCall(callDetails, response.build()) } catch (_: Exception) { }
    }
}
