package com.callerx.app

import android.app.Application
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.DateFormat
import java.util.Date

/**
 * Installs an uncaught-exception handler so a crash leaves a readable log inside
 * the app (files/crash-log.txt). The log can be shared from Settings → Send crash log,
 * which keeps debugging possible without any crash-reporting service or account.
 *
 * The log is APPENDED to (the previous one was overwritten on every crash, so the
 * interesting first report was lost as soon as the app was reopened and crashed again).
 * It is trimmed from the top when it grows past 256 KB.
 */
class CallerXApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                val sw = StringWriter()
                error.printStackTrace(PrintWriter(sw))
                val file = File(filesDir, "crash-log.txt")
                if (file.exists() && file.length() > 256 * 1024) {
                    /* Keep the newest half so a long-lived log stays shareable. */
                    val kept = file.readText().takeLast(128 * 1024)
                    file.writeText(kept.substringAfter('\n', kept) + "\n")
                }
                val stamp = DateFormat.getDateTimeInstance().format(Date())
                val version = try {
                    packageManager.getPackageInfo(packageName, 0).versionName
                } catch (_: Exception) { "?" }
                file.appendText(
                    "\nCallerX crash · $stamp · v$version\n" +
                        "thread: ${thread.name}\n\n$sw\n"
                )
            } catch (_: Exception) { }
            try { previous?.uncaughtException(thread, error) } catch (_: Exception) { }
        }
    }
}
