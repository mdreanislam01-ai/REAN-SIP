package com.callerx.app

import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build

/**
 * v1.5.91 - ONE ringtone for both kinds of incoming call.
 *
 * Before this file a SIP call used the app's own ringtone (Settings -> Ringtone, which falls
 * back to the phone default) while a SIM call was rung by Android with the system ringtone, so
 * the two sounded different as soon as any custom ringtone was picked. Both paths now resolve
 * the ringtone here, with the same order - contact override, account override, the single app
 * setting, the phone default - and play it with the same volume, looping and vibration, so a
 * fresh install (nothing customised) rings exactly the same for SIP and SIM.
 */
internal object CallerXRingtone {
    const val PREFS = "callerx"

    fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** contact -> account -> app setting -> phone default (the phone default is the default). */
    fun uri(context: Context, number: String, accountKey: String): Uri {
        val contact = try { ContactStyleStore.contactRingtoneUri(context, number) } catch (_: Throwable) { "" }
        val account = try { ContactStyleStore.accountRingtoneUri(context, accountKey) } catch (_: Throwable) { "" }
        val global = try { prefs(context).getString("setting:ringtone", "").orEmpty() } catch (_: Throwable) { "" }
        val stored = contact.ifBlank { account }.ifBlank { global }
        val parsed = if (stored.isBlank()) null else try { Uri.parse(stored) } catch (_: Throwable) { null }
        return parsed ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
    }

    /** Starts the loop; returns the Ringtone so the caller can stop it. Null when it cannot play. */
    fun start(context: Context, uri: Uri): Ringtone? {
        val ringtone = try { RingtoneManager.getRingtone(context, uri) } catch (_: Throwable) { null } ?: return null
        return try {
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            if (Build.VERSION.SDK_INT >= 28) ringtone.isLooping = true
            else startSoftLoop(ringtone)
            /* Settings -> More options / Audio: ringtone volume. Same level for SIP and SIM.
               Ringtone.setVolume needs Android 9 (API 28): on older phones the volume is left
               at the system default instead of throwing. */
            val targetVol = MoreOpt.ringVolume(context)
            if (Build.VERSION.SDK_INT >= 28) {
                try { ringtone.volume = if (MoreOpt.increasingRing(context)) minOf(0.2f, targetVol) else targetVol } catch (_: Throwable) { }
            }
            ringtone.play()
            if (Build.VERSION.SDK_INT >= 28 && MoreOpt.increasingRing(context)) startCrescendo(ringtone, targetVol)
            ringtone
        } catch (_: Throwable) {
            stop(ringtone)
            null
        }
    }

    /* Ringtone.isLooping needs Android 9: older phones rang once and went quiet, so play it again until stopped. */
    private val loopHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val loopers = java.util.WeakHashMap<Ringtone, Runnable>()
    private val crescendos = java.util.WeakHashMap<Ringtone, Runnable>()

    /** Soft start that reaches the chosen ring volume over about eight seconds. */
    private fun startCrescendo(ringtone: Ringtone, target: Float) {
        val started = System.currentTimeMillis()
        val r = object : Runnable {
            override fun run() {
                try {
                    val t = ((System.currentTimeMillis() - started) / 8000f).coerceIn(0f, 1f)
                    val start = minOf(0.2f, target)
                    ringtone.volume = start + (target - start) * t
                    if (t < 1f) loopHandler.postDelayed(this, 250L)
                } catch (_: Throwable) { }
            }
        }
        synchronized(crescendos) { crescendos[ringtone] = r }
        loopHandler.postDelayed(r, 250L)
    }

    private fun startSoftLoop(ringtone: Ringtone) {
        val r = object : Runnable {
            override fun run() {
                try { if (!ringtone.isPlaying) ringtone.play() } catch (_: Throwable) { }
                loopHandler.postDelayed(this, 700L)
            }
        }
        synchronized(loopers) { loopers[ringtone] = r }
        loopHandler.postDelayed(r, 1500L)
    }

    fun stop(ringtone: Ringtone?) {
        if (ringtone != null) {
            val r = synchronized(loopers) { loopers.remove(ringtone) }
            if (r != null) loopHandler.removeCallbacks(r)
            val c = synchronized(crescendos) { crescendos.remove(ringtone) }
            if (c != null) loopHandler.removeCallbacks(c)
        }
        try { ringtone?.stop() } catch (_: Throwable) { }
    }

    /** Settings -> Incoming vibration / More options; shared patterns so both call kinds vibrate alike. */
    fun vibrationPattern(context: Context): LongArray = MoreOpt.vibrationPattern(context)

    fun vibrationAttributes(): AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
}
