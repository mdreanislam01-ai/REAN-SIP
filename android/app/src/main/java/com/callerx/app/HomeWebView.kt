package com.callerx.app

import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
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
    val contactsJson: String = "[]",
    val callsJson: String = "[]",
    val groupsJson: String = "[]",
    val dark: Boolean = false,
    val white: Boolean = false,          /* "White" theme: pure white surfaces, no slate tint */
    val accent: String = "#0087FF",
    val sim1Operator: String = "",
    val sim2Operator: String = "",
    /* One entry per enabled SIP account: {"index","label","number","online","balance"}.
       The call-route sheet renders a card per line, so every account can be dialled from. */
    val sipAccountsJson: String = "[]",
    /* v1.5.119 — the rest of Settings, pushed to the page so the WebView home follows the
       native app: AMOLED black, language, text size, app font and contact avatar shape. */
    val amoled: Boolean = false,
    val lang: String = "en",              // "en" | "bn"
    val fontScale: Float = 1f,            // applied as WebView textZoom (75..160)
    val fontKey: String = "default",      // "default" | "serif" | "mono" | "cursive"
    val avatarShape: Int = 0              // 0 circle · 1 rounded square (10px) · 2 squircle (14px)
)

class WebHomeActions(
    val callRoute: (number: String, name: String, route: String, setDefault: Boolean) -> Unit = { _, _, _, _ -> },
    /* Fallback / native line picker: `force = true` means the user explicitly asked to choose
       a line (e.g. "Choose SIP / SIM" or contact profile), so saved default routes are skipped. */
    val chooseLine: (number: String, name: String, force: Boolean) -> Unit = { _, _, _ -> },
    val dialer: (number: String) -> Unit = {},
    val sip: () -> Unit = {},
    val favorites: () -> Unit = {},
    val balance: () -> Unit = {},
    val analytics: () -> Unit = {},
    val theme: (dark: Boolean) -> Unit = {},
    val copy: (text: String) -> Unit = {},
    val sms: (number: String) -> Unit = {},
    val block: (number: String, name: String, blocked: Boolean) -> Unit = { _, _, _ -> },
    val deleteCall: (number: String, ts: Long) -> Unit = { _, _ -> },
    val deleteHistory: (number: String) -> Unit = {},
    val openApp: (app: String, number: String, email: String) -> Unit = { _, _, _ -> }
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
        /* Text size from Settings applies to the whole page, exactly like the native UI. */
        try {
            wv.settings.textZoom = (s.fontScale * 100f).toInt().coerceIn(75, 160)
        } catch (_: Exception) {
        }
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
        send("white", "if (window.CX_setWhite) window.CX_setWhite(${if (s.white) "true" else "false"});")
        send("amoled", "if (window.CX_setAmoled) window.CX_setAmoled(${if (s.amoled) "true" else "false"});")
        send("lang", "if (window.CX_setLang) window.CX_setLang(${JSONObject.quote(s.lang)});")
        send("font", "if (window.CX_setFont) window.CX_setFont(${JSONObject.quote(s.fontKey)});")
        send("avatars", "if (window.CX_setAvatarShape) window.CX_setAvatarShape(${s.avatarShape.coerceIn(0, 2)});")
        send("status", "window.CX_setStatus('${s.status}');")
        send("balance", "window.CX_setBalance(${JSONObject.quote(s.balance)});")
        send("data", "window.CX_setData(${JSONObject.quote(s.contactsJson)}, ${JSONObject.quote(s.callsJson)}, ${JSONObject.quote(s.groupsJson)});")
        send("sims", "window.CX_setSimOperators(${JSONObject.quote(s.sim1Operator)}, ${JSONObject.quote(s.sim2Operator)});")
        send("sipaccts", "if (window.CX_setSipAccounts) window.CX_setSipAccounts(${JSONObject.quote(s.sipAccountsJson)});")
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
    fun callRoute(number: String, name: String, route: String, setDefault: Boolean) {
        val a = holder.actions ?: return
        run { a.callRoute(number, name, route, setDefault) }
    }

    /** The page's own sheet could not be shown (or user asked for native line picker). */
    @JavascriptInterface
    fun chooseLine(number: String, name: String) {
        val a = holder.actions ?: return
        run { a.chooseLine(number, name, false) }
    }

    @JavascriptInterface
    fun chooseLine(number: String, name: String, force: Boolean) {
        val a = holder.actions ?: return
        run { a.chooseLine(number, name, force) }
    }

    @JavascriptInterface
    fun copy(text: String) {
        val a = holder.actions ?: return
        run { a.copy(text) }
    }

    @JavascriptInterface
    fun sms(number: String) {
        val a = holder.actions ?: return
        run { a.sms(number) }
    }

    @JavascriptInterface
    fun block(number: String, name: String, blocked: Boolean) {
        val a = holder.actions ?: return
        run { a.block(number, name, blocked) }
    }

    @JavascriptInterface
    fun deleteCall(number: String, ts: String) {
        val a = holder.actions ?: return
        val stamp = ts.toDoubleOrNull()?.toLong() ?: ts.toLongOrNull() ?: 0L
        run { a.deleteCall(number, stamp) }
    }

    @JavascriptInterface
    fun deleteHistory(number: String) {
        val a = holder.actions ?: return
        run { a.deleteHistory(number) }
    }

    @JavascriptInterface
    fun openApp(app: String, number: String, email: String) {
        val a = holder.actions ?: return
        run { a.openApp(app, number, email) }
    }

    /** Real clipboard text for the dialpad's long-press paste (returns "" when empty). */
    @JavascriptInterface
    fun pasteNumber(): String {
        return try {
            val ctx: Context = holder.webView?.context ?: return ""
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = cm.primaryClip ?: return ""
            if (clip.itemCount <= 0) "" else clip.getItemAt(0).coerceToText(ctx)?.toString().orEmpty()
        } catch (_: Throwable) {
            ""
        }
    }

    @JavascriptInterface
    fun dialer(number: String) {
        val a = holder.actions ?: return
        run { a.dialer(number) }
    }

    @JavascriptInterface
    fun sip() {
        val a = holder.actions ?: return
        run { a.sip() }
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
    /* false while another tab covers the home page: the WebView keeps its rendered content but
       stops taking touches, so it never eats a tap meant for the tab drawn above it. */
    interactive: Boolean = true,
    /* false hides the view without detaching it - the rendered page (scroll position, layout,
       animations) survives, so returning to the Calls tab is instant instead of a white repaint. */
    visible: Boolean = true,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            val view = holder.webView ?: WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                /* the page only ever loads from file:///android_asset, which stays reachable with file access off */
                settings.allowContentAccess = true   // contact photos are content:// URIs
                settings.allowFileAccess = true
                @Suppress("DEPRECATION") run {
                    settings.allowFileAccessFromFileURLs = false
                    settings.allowUniversalAccessFromFileURLs = false
                }
                settings.javaScriptCanOpenWindowsAutomatically = false
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                settings.textZoom = 100
                webViewClient = object : WebViewClient() {
                    /* nothing may navigate this page away from the bundled design (it holds the native bridge) */
                    override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                        val u = request?.url?.toString().orEmpty()
                        return !u.startsWith("file:///android_asset/")
                    }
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
            wv.isEnabled = interactive
            wv.visibility = if (visible) android.view.View.VISIBLE else android.view.View.INVISIBLE
            holder.push(state)
        }
    )
}
