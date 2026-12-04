package com.callerx.app;

import android.os.Handler;
import android.os.Looper;

import org.linphone.core.LogLevel;
import org.linphone.core.LoggingService;
import org.linphone.core.LoggingServiceListenerStub;

/**
 * Wraps Linphone's LoggingServiceListenerStub in Java so native JNI log callbacks
 * that pass null for domain/message/level never trigger Kotlin's Intrinsics.checkNotNullParameter NPE.
 */
final class SafeLinphoneLogListener extends LoggingServiceListenerStub {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    @Override
    public void onLogMessageWritten(LoggingService logService, String domain, LogLevel level, String message) {
        try {
            if (message == null || message.isEmpty()) return;
            final String lvl = (level != null) ? level.name() : "INFO";
            final String dom = (domain != null && !domain.isEmpty()) ? domain : "sip";
            final String msg = message;
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    SipLogBuffer.INSTANCE.append(lvl, dom, msg);
                }
            });
        } catch (Throwable ignored) {
        }
    }
}
