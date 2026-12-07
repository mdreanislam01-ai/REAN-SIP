package com.callerx.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.widget.Toast

/**
 * Result callback for the PackageInstaller session used by the in-app updater.
 *
 * On Android 12+ the session is committed and the system then sends
 * [PackageInstaller.STATUS_PENDING_USER_ACTION] with the confirmation activity, which we have to
 * start ourselves - that is the screen where the user taps "Install"/"Update".
 */
class UpdateInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = if (Build.VERSION.SDK_INT >= 33) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirm != null) {
                    confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        context.startActivity(confirm)
                        UpdateInstallState.lastStatus = "confirm"
                    } catch (e: Exception) {
                        UpdateInstallState.lastStatus = "confirm failed: ${e.message}"
                        Toast.makeText(context, "Could not open the installer", Toast.LENGTH_LONG).show()
                    }
                }
            }
            PackageInstaller.STATUS_SUCCESS -> UpdateInstallState.lastStatus = "installed"
            else -> {
                UpdateInstallState.lastStatus = "failed: $message"
                Toast.makeText(context, "Update failed: $message", Toast.LENGTH_LONG).show()
            }
        }
    }
}
