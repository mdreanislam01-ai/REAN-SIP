package com.callerx.app

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONObject

/**
 * The CallerX home screen is rendered from the designer's own HTML file
 * (assets/web/callerx_home.html) inside a WebView, so what the user sees is exactly the
 * design that was handed over - same markup, same Tailwind classes, same animations.
 *
 * Kotlin only pushes the real data in (call log, frequently called, SIP status, balance,
 * theme) and receives the actions back (call, open tab, dialer, SIP sheet, settings...).
 */
data class WebHomeState(
    val status: String = "none",     // "online" | "offline" | "none"
    val balance: String = "",
    val callsJson: String = "[]",
    val groupsJson: String = "[]",
    val frequentJson: String = "[]",
    val dark: Boolean = false,
    val accent: String = "#0087FF"
)

class WebHomeActions(
    val call: (number: String, name: String) -> Unit = { _, _ -> },
    val navigate: (tab: String) -> Unit = {},
    val dialer: () -> Unit = {},
    val sip: () -> Unit = {},
    val settings: () -> Unit = {},
    val favorites: () -> Unit = {},
    val balance: () -> Unit = {},
    val analytics: () -> Unit = {},
    val theme: (dark: Boolean) -> Unit = {}
)

class WebHomeHolder {
    var webView: WebView? = null
    var actions: WebHomeActions? = null
    private var ready = false
    private var state: WebHomeState? = null
    private val last = HashMap<String, String>()

    fun push(s: WebHomeState) {
        state = s
        val wv = webView ?: return
        if (!ready) return
        fun send(key: String, js: String) {
            if (last[key] == js) return
            last[key] = js
            try {
                wv.evaluateJavascript(js, null)
            } catch (_: Exception) {
            }
        }
        send("accent", "window.CX_setAccent(${JSONObject.quote(s.accent)});")
        send("theme", "window.CX_setTheme(${if (s.dark) "true" else "false"});")
        send("status", "window.CX_setStatus('${s.status}');")
        send("balance", "window.CX_setBalance(${JSONObject.quote(s.balance)});")
        send("calls", "window.CX_setCalls(${JSONObject.quote(s.callsJson)}, ${JSONObject.quote(s.groupsJson)});")
        send("freq", "window.CX_setFrequent(${JSONObject.quote(s.frequentJson)});")
    }

    /** Called by the page once the bridge is alive. */
    fun onPageReady() {
        ready = true
        last.clear()
        state?.let { push(it) }
    }

    fun reset() {
        ready = false
        last.clear()
    }
}

private class CallerXJsBridge(private val holder: WebHomeHolder) {
    private val main = Handler(Looper.getMainLooper())
    private fun run(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else main.post(block)
    }

    @JavascriptInterface
    fun ready() = run { holder.onPageReady() }

    @JavascriptInterface
    fun call(number: String, name: String) {
        val a = holder.actions ?: return
        run { a.call(number, name) }
    }

    @JavascriptInterface
    fun navigate(tab: String) {
        val a = holder.actions ?: return
        run { a.navigate(tab) }
    }

    @JavascriptInterface
    fun dialer() {
        val a = holder.actions ?: return
        run { a.dialer() }
    }

    @JavascriptInterface
    fun sip() {
        val a = holder.actions ?: return
        run { a.sip() }
    }

    @JavascriptInterface
    fun settings() {
        val a = holder.actions ?: return
        run { a.settings() }
    }

    @JavascriptInterface
    fun favorites() {
        val a = holder.actions ?: return
        run { a.favorites() }
    }

    @JavascriptInterface
    fun balance() {
        val a = holder.actions ?: return
        run { a.balance() }
    }

    @JavascriptInterface
    fun analytics() {
        val a = holder.actions ?: return
        run { a.analytics() }
    }

    @JavascriptInterface
    fun theme(dark: Boolean) {
        val a = holder.actions ?: return
        run { a.theme(dark) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CallerXHomeWeb(
    holder: WebHomeHolder,
    state: WebHomeState,
    actions: WebHomeActions,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            val view = holder.webView ?: WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowContentAccess = true
                settings.allowFileAccess = true
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                settings.textZoom = 100
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        /* the page also calls AndroidBridge.ready(); this is the safety net
                           in case the inline script runs before the interface is attached */
                        holder.onPageReady()
                    }
                }
                addJavascriptInterface(CallerXJsBridge(holder), "AndroidBridge")
                loadUrl("file:///android_asset/web/callerx_home.html")
            }
            (view.parent as? ViewGroup)?.removeView(view)
            holder.webView = view
            view
        },
        update = { wv ->
            holder.webView = wv
            holder.actions = actions
            holder.push(state)
        }
    )
}
