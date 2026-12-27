package com.callerx.app

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * v1.5.104 — CallerX account setup.
 *
 * Layout rules that fixed the clipped screens of v1.5.103:
 *  · every page is a Column with the scrolling body on `weight(1f)` and the primary button
 *    pinned at the bottom, so nothing is cut off on any screen size,
 *  · the top bar is inset below the status bar (`statusBarsPadding`) and the bottom actions
 *    respect the navigation bar, so the title no longer sits under the clock,
 *  · lists use `weight(1f)` (a `fillMaxSize` list inside a Column overflowed before),
 *  · pages animate in with a short slide+fade, the splash logo scales in, the ready tick pops.
 *
 * Content is entirely CallerX's own (logo, colours from the app theme, terms, privacy). The
 * provider list pre-fills server, port, transport and the balance portal, so the user only
 * types the username and password their provider sent.
 */
@Composable
fun SipOnboardingScreen(
    activity: MainActivity,
    onDone: () -> Unit,
    onSkip: () -> Unit,
    onQr: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("callerx", android.content.Context.MODE_PRIVATE) }

    var step by remember { mutableStateOf("splash") }
    var provider by remember { mutableStateOf<SipProvider?>(null) }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var server by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("5060") }
    var authUser by remember { mutableStateOf("") }
    var proxy by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var editServer by remember { mutableStateOf(false) }
    var pendingKey by remember { mutableStateOf("") }
    var pendingExisted by remember { mutableStateOf(false) }
    var savedTransport by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    /* balance website (v1.5.104) — pre-filled from the provider, editable for any company */
    var portalUrl by remember { mutableStateOf("") }
    var portalUser by remember { mutableStateOf("") }
    var portalPass by remember { mutableStateOf("") }
    var balanceApi by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("৳") }
    var showBalance by remember { mutableStateOf(false) }

    fun finishOnboarding() {
        try { prefs.edit().putBoolean("onboard:done", true).apply() } catch (_: Throwable) { }
    }

    fun openUrl(url: String) {
        if (url.isBlank()) return
        try {
            val full = if (url.startsWith("http", true)) url else "https://$url"
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(full)))
        } catch (_: Throwable) {
            android.widget.Toast.makeText(context, lx("No browser on this phone", "এই ফোনে ব্রাউজার নেই"), android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun connect() {
        val cleanUser = user.trim()
        val cleanServer = server.trim()
        if (cleanUser.isBlank() || pass.isBlank()) {
            error = lx("Enter the username and password from your provider.", "প্রোভাইডার যে ইউজারনেম ও পাসওয়ার্ড দিয়েছে সেটি লিখুন।")
            return
        }
        if (cleanServer.isBlank()) {
            error = lx("Enter the SIP server (domain or IP) your provider gave you.", "প্রোভাইডার যে SIP সার্ভার (ডোমেইন বা IP) দিয়েছে সেটি লিখুন।")
            return
        }
        error = ""
        val existingList = activity.accountsList()
        val already = existingList.indexOfFirst {
            it.user.trim().equals(cleanUser, true) && it.domain.trim().equals(cleanServer, true)
        }
        val entry = SipAccount(
            name = provider?.name?.takeIf { it.isNotBlank() } ?: cleanUser,
            user = cleanUser,
            pass = pass,
            domain = cleanServer,
            port = port.trim().ifBlank { "5060" },
            transport = "AUTO",
            proxy = proxy.trim(),
            displayName = "",
            autoBoot = true,
            enabled = true,
            isDefault = existingList.isEmpty() || (already >= 0 && existingList[already].isDefault)
        )
        pendingExisted = already >= 0
        activity.upsertAccount(entry, if (already >= 0) already else -1)
        val normalized = normalizeSipAccount(entry)
        val key = SipPortalStore.accountKey(normalized.user, normalized.domain)
        pendingKey = key
        /* The balance portal is saved with the account, so the balance chip works from the first
           call — no second trip through Settings. */
        try {
            if (portalUrl.isNotBlank() || balanceApi.isNotBlank()) {
                SipPortalStore.saveConfig(context, key, SipPortalConfig(
                    portalUrl = portalUrl,
                    portalUser = portalUser,
                    portalPass = portalPass,
                    balanceApiUrl = balanceApi,
                    currencyHint = currency
                ))
            }
        } catch (_: Throwable) { }
        savedTransport = ""
        step = "detect"
    }

    fun leaveDetection() {
        try {
            /* going back must not delete an account the user already had before this wizard run */
            if (!pendingExisted) {
                val idx = activity.accountsList().indexOfFirst { SipPortalStore.accountKey(it.user, it.domain) == pendingKey }
                if (idx >= 0) activity.removeAccount(idx)
                if (pendingKey.isNotBlank()) SipPortalStore.clear(context, pendingKey)
            }
        } catch (_: Throwable) { }
        pendingKey = ""
        step = "credentials"
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                )
            )
    ) {
        Column(Modifier.fillMaxSize()) {
            if (step != "splash") {
                SetupBar(
                    title = when (step) {
                        "terms" -> lx("Welcome", "স্বাগতম")
                        "ready" -> "CallerX"
                        else -> lx("Account setup", "অ্যাকাউন্ট সেটআপ")
                    },
                    canGoBack = step != "ready",
                    onBack = {
                        step = when (step) {
                            "terms" -> "splash"
                            "login" -> "terms"
                            "providers" -> "login"
                            "provider" -> "providers"
                            "credentials" -> if (provider != null) "provider" else "login"
                            "hostname" -> "login"
                            "auth" -> "hostname"
                            "detect" -> { leaveDetection(); "credentials" }
                            else -> "login"
                        }
                    },
                    onClose = { finishOnboarding(); onSkip() }
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(tween(190)) + slideInHorizontally(tween(220)) { it / 10 }) togetherWith
                        (fadeOut(tween(120)) + slideOutHorizontally(tween(200)) { -it / 14 })
                },
                label = "setup-step",
                modifier = Modifier.weight(1f)
            ) { current ->
                when (current) {
                    "splash" -> SplashStep(onContinue = { step = "terms" })

                    "terms" -> TermsStep(onAgree = { step = "login" })

                    "login" -> LoginStep(
                        user = user, pass = pass, showPass = showPass, error = error,
                        onUser = { user = it; if (it.contains("@") && server.isBlank()) server = it.substringAfter("@") },
                        onPass = { pass = it },
                        onTogglePass = { showPass = !showPass },
                        onLogin = {
                            if (user.isBlank() || pass.isBlank()) {
                                error = lx("Please enter your username and password to continue.", "চালিয়ে যেতে ইউজারনেম ও পাসওয়ার্ড দিন।")
                            } else {
                                error = ""
                                if (user.contains("@") && server.isBlank()) server = user.substringAfter("@")
                                if (portalUrl.isBlank()) portalUrl = ""
                                step = "hostname"
                            }
                        },
                        onProviders = { step = "providers" },
                        onQr = onQr
                    )

                    "providers" -> ProvidersStep(
                        onPick = { p ->
                            provider = p
                            server = p.host
                            port = p.port
                            portalUrl = SipProviderCatalog.portalFor(p)
                            if (p.id == "amarip" || p.id == "royalgreen") currency = "৳"
                            /* a provider that publishes a balance portal starts with it filled in */
                            showBalance = p.portal.isNotBlank()
                            step = "provider"
                        }
                    )

                    "provider" -> ProviderStep(
                        provider = provider,
                        onSignup = { openUrl(provider?.portal.orEmpty()) },
                        onRates = { openUrl(provider?.portal.orEmpty()) },
                        onGetConfig = {
                            val p = provider
                            if (p != null && p.host.isBlank()) step = "hostname"
                            else {
                                server = p?.host.orEmpty()
                                port = p?.port ?: "5060"
                                if (portalUrl.isBlank()) portalUrl = p?.portal.orEmpty()
                                error = ""
                                step = "credentials"
                            }
                        }
                    )

                    "credentials" -> CredentialsStep(
                        provider = provider,
                        user = user, pass = pass, server = server, port = port,
                        showPass = showPass, editServer = editServer, error = error,
                        portalUrl = portalUrl, portalUser = portalUser, portalPass = portalPass,
                        balanceApi = balanceApi, currency = currency, showBalance = showBalance,
                        onUser = { user = it },
                        onPass = { pass = it },
                        onServer = { server = it },
                        onPort = { port = it },
                        onTogglePass = { showPass = !showPass },
                        onEditServer = { editServer = !editServer },
                        onPortalUrl = { portalUrl = it },
                        onPortalUser = { portalUser = it },
                        onPortalPass = { portalPass = it },
                        onBalanceApi = { balanceApi = it },
                        onCurrency = { currency = it.take(4) },
                        onToggleBalance = { showBalance = !showBalance },
                        onConnect = { connect() },
                        onOpenPortal = { openUrl(provider?.portal.orEmpty()) }
                    )

                    "hostname" -> HostnameStep(
                        value = server, error = error,
                        onChange = { server = it },
                        onNext = {
                            if (server.isBlank()) error = lx("Enter the server your provider gave you.", "প্রোভাইডার যে সার্ভার দিয়েছে সেটি লিখুন।")
                            else { error = ""; step = "auth" }
                        }
                    )

                    "auth" -> AuthStep(
                        authUser = authUser, proxy = proxy,
                        onAuthUser = { authUser = it },
                        onProxy = { proxy = it },
                        onNext = {
                            if (authUser.isNotBlank() && !authUser.trim().equals(user.trim(), true)) user = authUser.trim()
                            step = "credentials"
                        }
                    )

                    "detect" -> DetectStep(
                        activity = activity,
                        pendingKey = pendingKey,
                        server = pendingKey.substringAfter("@", server),
                        onContinue = {
                            savedTransport = SipEngine.tuneWinner.ifBlank {
                                activity.accountsList().firstOrNull {
                                    SipPortalStore.accountKey(it.user, it.domain) == pendingKey
                                }?.transport.orEmpty()
                            }
                            try {
                                val acc = activity.accountsList().firstOrNull {
                                    SipPortalStore.accountKey(it.user, it.domain) == pendingKey
                                }
                                if (acc != null) activity.refreshSipBalance(acc, force = true, manual = false)
                            } catch (_: Throwable) { }
                            step = "ready"
                        },
                        onEdit = { leaveDetection() }
                    )

                    "ready" -> ReadyStep(
                        activity = activity,
                        user = user,
                        providerName = provider?.name?.takeIf { it.isNotBlank() } ?: server,
                        transport = savedTransport.ifBlank { SipEngine.tuneWinner },
                        balanceOn = portalUrl.isNotBlank() || balanceApi.isNotBlank(),
                        onGoToDialer = {
                            finishOnboarding()
                            try { activity.applyAccounts() } catch (_: Throwable) { }
                            activity.accountsTick++
                            onDone()
                        },
                        onAddAnother = {
                            user = ""; pass = ""; server = ""; port = "5060"; provider = null
                            pendingKey = ""; savedTransport = ""; error = ""
                            portalUrl = ""; portalUser = ""; portalPass = ""; balanceApi = ""; showBalance = false
                            step = "login"
                        }
                    )

                    else -> SplashStep(onContinue = { step = "terms" })
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ frame */

@Composable
private fun SetupBar(title: String, canGoBack: Boolean, onBack: () -> Unit, onClose: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.primary, tonalElevation = 3.dp, shadowElevation = 3.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (canGoBack) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
            } else {
                Spacer(Modifier.width(8.dp))
                CallerxMark(30, tinted = false)
                Spacer(Modifier.width(10.dp))
            }
            Text(
                title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Close", tint = Color.White) }
        }
    }
}

@Composable
private fun CallerxMark(size: Int = 68, tinted: Boolean = true) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Box(
        Modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 3.2f).dp))
            .background(
                if (tinted) Brush.linearGradient(listOf(primary, tertiary))
                else Brush.linearGradient(listOf(Color.White, Color(0xFFEFF4FA)))
            )
            .then(if (tinted) Modifier else Modifier.border(1.dp, primary.copy(alpha = 0.25f), RoundedCornerShape((size / 3.2f).dp))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Filled.PhoneInTalk, null,
            tint = if (tinted) Color.White else primary,
            modifier = Modifier.size((size * 0.52f).toInt().dp)
        )
    }
}

/** The primary action pinned at the bottom of a page, above the navigation bar. */
@Composable
private fun BottomActions(content: @Composable ColumnScope.() -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background, tonalElevation = 1.dp) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            content = content
        )
    }
}

/* ------------------------------------------------------------------ pages */

@Composable
private fun SplashStep(onContinue: () -> Unit) {
    val scale = remember { Animatable(0.7f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(Unit) {
        fade.animateTo(1f, tween(500))
        delay(1100)
        onContinue()
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                )
            )
            .clickable { onContinue() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(scale.value).alpha(fade.value)) {
            CallerxMark(104, tinted = false)
            Spacer(Modifier.height(20.dp))
            Text("CallerX", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                lx("VoIP · Chat · Video", "VoIP · চ্যাট · ভিডিও"),
                color = Color.White.copy(alpha = 0.9f), fontSize = 13.5.sp, letterSpacing = 1.4.sp
            )
        }
    }
}

@Composable
private fun TermsStep(onAgree: () -> Unit) {
    var dialog by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CallerxMark(56)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("CallerX", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Text(lx("VoIP · Chat · Video", "VoIP · চ্যাট · ভিডিও"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(lx("Terms & data disclosure", "শর্তাবলি ও ডেটা নীতি"), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(10.dp))
            Text(
                lx(
                    "CallerX stores your SIP accounts, contacts and call history on this phone only. Nothing is uploaded to CallerX servers.",
                    "CallerX আপনার SIP অ্যাকাউন্ট, কন্টাক্ট ও কল হিস্ট্রি শুধু এই ফোনেই রাখে। CallerX-এর কোনো সার্ভারে কিছু পাঠানো হয় না।"
                ),
                fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 21.sp
            )
            Spacer(Modifier.height(20.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(lx("This data is used for:", "এই ডেটা ব্যবহৃত হয়:"), fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(10.dp))
                    listOf(
                        lx("Registering your SIP account with your provider", "প্রোভাইডারের সাথে SIP অ্যাকাউন্ট রেজিস্টার করতে"),
                        lx("Placing and receiving calls", "কল করা ও নেওয়ার জন্য"),
                        lx("Crash reports that never contain your password", "ক্র্যাশ রিপোর্টে (পাসওয়ার্ড কখনো যায় না)")
                    ).forEach {
                        Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF1EAA62), modifier = Modifier.size(15.dp).padding(top = 2.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 19.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                lx(
                    "CallerX is a SIP client. Your provider owns the number and the rates, and emergency calls (999) are not guaranteed over SIP.",
                    "CallerX শুধু একটি SIP ক্লায়েন্ট। নম্বর ও রেট আপনার প্রোভাইডারের, এবং SIP-এ জরুরি কল (৯৯৯) নিশ্চিত নয়।"
                ),
                fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp
            )
            Spacer(Modifier.height(10.dp))
        }
        BottomActions {
            Button(onClick = onAgree, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
                Text(lx("Agree & continue", "সম্মত হয়ে এগিয়ে যান"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TextButton(onClick = { dialog = "terms" }) { Text(lx("General terms", "সাধারণ শর্তাবলি"), fontSize = 12.5.sp) }
                TextButton(onClick = { dialog = "privacy" }) { Text(lx("Privacy", "প্রাইভেসি"), fontSize = 12.5.sp) }
            }
        }
    }
    if (dialog.isNotBlank()) {
        AlertDialog(
            onDismissRequest = { dialog = "" },
            title = { Text(if (dialog == "terms") lx("CallerX general terms", "CallerX সাধারণ শর্তাবলি") else lx("CallerX privacy", "CallerX প্রাইভেসি")) },
            text = {
                Text(
                    if (dialog == "terms") lx(
                        "CallerX is a SIP/VoIP client. The SIP account, the phone number and the calling rates belong to your provider. You are responsible for using the service within your provider's terms and your country's telecom rules. Emergency numbers may not work over SIP.",
                        "CallerX একটি SIP/VoIP ক্লায়েন্ট। SIP অ্যাকাউন্ট, নম্বর ও কল রেট আপনার প্রোভাইডারের। প্রোভাইডারের শর্ত ও দেশের টেলিকম নিয়ম মেনে ব্যবহার করার দায়িত্ব আপনার। SIP-এ জরুরি নম্বর কাজ না-ও করতে পারে।"
                    ) else lx(
                        "SIP credentials and call audio stay between this phone and your provider. CallerX keeps accounts, contacts, call logs and recordings on the device. Diagnostics you share from Settings → Live SIP logs are sent only when you tap Share.",
                        "SIP ক্রেডেনশিয়াল ও কল অডিও এই ফোন ও আপনার প্রোভাইডারের মধ্যেই থাকে। CallerX অ্যাকাউন্ট, কন্টাক্ট, কল লগ ও রেকর্ডিং ডিভাইসেই রাখে। Settings → Live SIP logs থেকে Share চাপলেই কেবল ডায়াগনস্টিক পাঠানো হয়।"
                    ),
                    fontSize = 13.sp, lineHeight = 19.sp
                )
            },
            confirmButton = { TextButton(onClick = { dialog = "" }) { Text(lx("Close", "বন্ধ")) } }
        )
    }
}

@Composable
private fun LoginStep(
    user: String, pass: String, showPass: Boolean, error: String,
    onUser: (String) -> Unit, onPass: (String) -> Unit, onTogglePass: () -> Unit,
    onLogin: () -> Unit, onProviders: () -> Unit, onQr: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                CallerxMark(54)
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("CallerX", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(lx("VoIP · Chat · Video", "VoIP · চ্যাট · ভিডিও"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(28.dp))
            OutlineField(
                value = user, onChange = onUser,
                label = lx("Username / extension", "ইউজারনেম / এক্সটেনশন"),
                placeholder = lx("or username@provider.com", "অথবা username@provider.com")
            )
            Spacer(Modifier.height(12.dp))
            SecretField(value = pass, onChange = onPass, show = showPass, onToggle = onTogglePass, label = lx("Password", "পাসওয়ার্ড"))
            AnimatedVisibility(visible = error.isNotBlank()) {
                Column {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(error, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onQr() }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.QrCodeScanner, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text(lx("Login with a QR code", "QR কোড দিয়ে লগইন"), fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
        BottomActions {
            Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
                Text(lx("Login", "লগইন"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(9.dp))
            OutlinedButton(onClick = onProviders, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
                Icon(Icons.Filled.Apartment, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(lx("Providers list", "প্রোভাইডার তালিকা"), fontSize = 15.5.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                lx("Pick your provider and only the username and password are needed.",
                   "প্রোভাইডার বেছে নিলে শুধু ইউজারনেম ও পাসওয়ার্ড দিলেই হবে।"),
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(), lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun ProvidersStep(onPick: (SipProvider) -> Unit) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf("Bangladesh") }
    var showAllBd by remember { mutableStateOf(false) }
    val results = remember(query) { SipProviderCatalog.search(query) }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            query, { query = it },
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            label = { Text(lx("Search provider or country", "প্রোভাইডার বা দেশ খুঁজুন"), fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        if (query.isNotBlank()) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp)
            ) {
                if (results.isEmpty()) {
                    item {
                        Text(
                            lx("Nothing matched. Use “Other provider / own PBX” to type the server yourself.",
                               "কিছু মেলেনি। নিজে সার্ভার লিখতে “অন্য প্রোভাইডার / নিজের PBX” ব্যবহার করুন।"),
                            modifier = Modifier.padding(vertical = 20.dp), fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(results, key = { it.id }) { p -> ProviderCardRow(p, onPick = { onPick(p) }) }
            }
        } else {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(SipProviderCatalog.countryOrder, key = { it }) { country ->
                    val flag = SipProviderCatalog.flagOf(country)
                    val list = SipProviderCatalog.byCountry(country)
                    val open = expanded == country
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { expanded = if (open) "" else country }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(flag, fontSize = 20.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                if (country == "Bangladesh") lx("Bangladesh", "বাংলাদেশ") else country,
                                fontSize = 16.sp,
                                fontWeight = if (open) FontWeight.Bold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                                Text(
                                    "${list.size}", fontSize = 12.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)
                            )
                        }
                        AnimatedVisibility(visible = open) {
                            Column(Modifier.padding(horizontal = 12.dp).padding(bottom = 8.dp)) {
                                val visible = if (country == "Bangladesh" && !showAllBd) list.take(4) else list
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(Modifier.fillMaxWidth()) {
                                        visible.forEachIndexed { index, p ->
                                            ProviderRow(p) { onPick(p) }
                                            if (index != visible.lastIndex) {
                                                HorizontalDivider(
                                                    Modifier.padding(start = 62.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                                )
                                            }
                                        }
                                        if (country == "Bangladesh" && !showAllBd && list.size > 4) {
                                            TextButton(onClick = { showAllBd = true }, modifier = Modifier.fillMaxWidth()) {
                                                Text(lx("Show ${list.size - 4} more providers", "আরও ${list.size - 4}টি প্রোভাইডার দেখুন"), fontSize = 13.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderRow(p: SipProvider, onPick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onPick() }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProviderLogo(p, 40)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.name, fontSize = 14.5.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val sub = listOf(p.prefix, p.host).filter { it.isNotBlank() }.joinToString(" · ")
            if (sub.isNotBlank()) {
                Text(sub, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ProviderCardRow(p: SipProvider, onPick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        ProviderRow(p, onPick)
    }
}

/**
 * Provider logo. A real logo file wins (`res/drawable/logo_<providerId>`); otherwise the
 * provider gets its own permanent brand-coloured tile with its initials, so the list still
 * looks like a proper logo grid for every company.
 */
@Composable
fun ProviderLogo(p: SipProvider, size: Int = 40) {
    val context = LocalContext.current
    val resId = remember(p.id) {
        try { context.resources.getIdentifier("logo_${p.id}", "drawable", context.packageName) } catch (_: Throwable) { 0 }
    }
    val brand = remember(p.id) {
        try { Color(android.graphics.Color.parseColor(SipProviderCatalog.brandColorHex(p.id))) }
        catch (_: Throwable) { Color(0xFF546E7A) }
    }
    Box(
        Modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 3f).dp))
            .background(Brush.linearGradient(listOf(brand, brand.copy(alpha = 0.78f)))),
        contentAlignment = Alignment.Center
    ) {
        if (resId != 0) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(resId),
                contentDescription = p.name,
                modifier = Modifier.fillMaxSize().padding(3.dp)
            )
        } else {
            Text(
                SipProviderCatalog.monogram(p.name),
                color = Color.White,
                fontSize = (size * 0.32f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProviderStep(
    provider: SipProvider?,
    onSignup: () -> Unit,
    onRates: () -> Unit,
    onGetConfig: () -> Unit
) {
    val name = provider?.name.orEmpty()
    var info by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(6.dp))
            ProviderLogo(provider ?: SipProvider("", name, "", "🌍", ""), 104)
            Spacer(Modifier.height(16.dp))
            Text(
                name.ifBlank { lx("Your provider", "আপনার প্রোভাইডার") },
                fontSize = 21.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(6.dp))
            val note = if (CallerXLang.bangla) provider?.noteBn.orEmpty() else provider?.noteEn.orEmpty()
            if (note.isNotBlank()) {
                Text(note, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
            }
            val pv = provider
            if (pv != null && pv.host.isNotBlank()) {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Dns, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${pv.host}:${pv.port}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                lx("Server, port and transport are filled in for you — only the username and password are needed.",
                   "সার্ভার, পোর্ট ও ট্রান্সপোর্ট আগেই বসানো থাকবে — শুধু ইউজারনেম ও পাসওয়ার্ড দিলেই হবে।"),
                fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, lineHeight = 16.sp
            )
        }
        BottomActions {
            Button(onClick = onGetConfig, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
                Text(lx("Get configuration", "কনফিগারেশন নিন"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedButton(onClick = onSignup, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Filled.OpenInNew, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(lx("Sign up", "সাইন আপ"), fontSize = 13.5.sp)
                }
                OutlinedButton(onClick = {
                    info = lx(
                        "Calling rates are set by your provider, not by CallerX. Open their portal or ask their support for the current per-minute rate.",
                        "কল রেট আপনার প্রোভাইডার নির্ধারণ করে, CallerX নয়। চলতি প্রতি-মিনিট রেট জানতে পোর্টাল বা সাপোর্টে যোগাযোগ করুন।"
                    )
                }, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Filled.Payments, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(lx("Rates", "রেট"), fontSize = 13.5.sp)
                }
            }
        }
    }
    if (info.isNotBlank()) {
        AlertDialog(
            onDismissRequest = { info = "" },
            title = { Text(lx("Rates", "রেট")) },
            text = { Text(info, fontSize = 13.sp) },
            confirmButton = { TextButton(onClick = { info = "" }) { Text(lx("OK", "ঠিক আছে")) } }
        )
    }
}

@Composable
private fun CredentialsStep(
    provider: SipProvider?,
    user: String, pass: String, server: String, port: String,
    showPass: Boolean, editServer: Boolean, error: String,
    portalUrl: String, portalUser: String, portalPass: String, balanceApi: String,
    currency: String, showBalance: Boolean,
    onUser: (String) -> Unit, onPass: (String) -> Unit, onServer: (String) -> Unit,
    onPort: (String) -> Unit, onTogglePass: () -> Unit, onEditServer: () -> Unit,
    onPortalUrl: (String) -> Unit, onPortalUser: (String) -> Unit, onPortalPass: (String) -> Unit,
    onBalanceApi: (String) -> Unit, onCurrency: (String) -> Unit, onToggleBalance: () -> Unit,
    onConnect: () -> Unit, onOpenPortal: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (provider != null) {
                    ProviderLogo(provider, 44)
                    Spacer(Modifier.width(11.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        provider?.name?.takeIf { it.isNotBlank() } ?: lx("Your SIP account", "আপনার SIP অ্যাকাউন্ট"),
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        lx("Enter the username and password your provider sent you.", "প্রোভাইডার যে ইউজারনেম ও পাসওয়ার্ড পাঠিয়েছে সেটি দিন।"),
                        fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlineField(value = user, onChange = onUser, label = lx("Username *", "ইউজারনেম *"), placeholder = "09649997742")
            Spacer(Modifier.height(11.dp))
            SecretField(value = pass, onChange = onPass, show = showPass, onToggle = onTogglePass, label = lx("Password *", "পাসওয়ার্ড *"))

            Spacer(Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Dns, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (server.isBlank()) lx("Server not set", "সার্ভার দেওয়া নেই") else "$server : ${port.ifBlank { "5060" }}",
                            fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onEditServer) {
                            Text(if (editServer) lx("Done", "সম্পন্ন") else lx("Change", "বদলান"), fontSize = 11.5.sp)
                        }
                    }
                    AnimatedVisibility(visible = editServer) {
                        Column {
                            Spacer(Modifier.height(8.dp))
                            OutlineField(value = server, onChange = onServer, label = lx("SIP server / domain", "SIP সার্ভার / ডোমেইন"), placeholder = "sip.provider.com")
                            Spacer(Modifier.height(9.dp))
                            OutlineField(value = port, onChange = onPort, label = lx("Port", "পোর্ট"), placeholder = "5060", numeric = true)
                        }
                    }
                    if (provider?.hostIsGuess == true) {
                        Text(
                            lx("Filled in automatically — change it if your provider gave a different server.",
                               "স্বয়ংক্রিয়ভাবে বসানো — প্রোভাইডার অন্য সার্ভার দিলে বদলে নিন।"),
                            fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 14.sp
                        )
                    }
                }
            }

            /* ---------- balance website ---------- */
            Spacer(Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth().clickable { onToggleBalance() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AccountBalanceWallet, null, tint = Color(0xFF1EAA62), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text(lx("Balance website (optional)", "ব্যালেন্স ওয়েবসাইট (ঐচ্ছিক)"), fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                if (portalUrl.isNotBlank()) portalUrl else lx("Shows your balance inside CallerX", "অ্যাপের ভেতরেই ব্যালেন্স দেখাবে"),
                                fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(if (showBalance) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                    AnimatedVisibility(visible = showBalance) {
                        Column {
                            Spacer(Modifier.height(10.dp))
                            OutlineField(
                                value = portalUrl, onChange = onPortalUrl,
                                label = lx("Provider balance page", "প্রোভাইডারের ব্যালেন্স পেজ"),
                                placeholder = "https://amarip.net/"
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                lx("Any company works: paste the page you normally log into to see the balance. CallerX fills the SIP username and password in already.",
                                   "যেকোনো কোম্পানির জন্যই চলবে: যে পেজে ঢুকে আপনি ব্যালেন্স দেখেন সেটি বসান। SIP ইউজারনেম ও পাসওয়ার্ড আগেই বসানো থাকে।"),
                                fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 14.sp
                            )
                            Spacer(Modifier.height(9.dp))
                            OutlineField(value = portalUser, onChange = onPortalUser, label = lx("Portal username (if different)", "পোর্টাল ইউজারনেম (আলাদা হলে)"), placeholder = user)
                            Spacer(Modifier.height(8.dp))
                            SecretField(value = portalPass, onChange = onPortalPass, show = showPass, onToggle = onTogglePass, label = lx("Portal password (if different)", "পোর্টাল পাসওয়ার্ড (আলাদা হলে)"))
                            Spacer(Modifier.height(9.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                Box(Modifier.weight(1.7f)) {
                                    OutlineField(value = balanceApi, onChange = onBalanceApi, label = lx("Direct balance API (optional)", "ডিরেক্ট ব্যালেন্স API (ঐচ্ছিক)"), placeholder = "https://…/balance?user={user}")
                                }
                                Box(Modifier.weight(0.6f)) {
                                    OutlineField(value = currency, onChange = onCurrency, label = lx("Currency", "মুদ্রা"), placeholder = "৳")
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = error.isNotBlank()) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(error, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        BottomActions {
            Button(onClick = onConnect, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
                Text(lx("Connect account", "অ্যাকাউন্ট কানেক্ট করুন"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onOpenPortal, modifier = Modifier.fillMaxWidth()) {
                Text(lx("I don't have these — open the provider portal", "এগুলো নেই — প্রোভাইডার পোর্টাল খুলুন"), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun HostnameStep(value: String, error: String, onChange: (String) -> Unit, onNext: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp)) {
            Text(lx("Enter your hostname or provider", "আপনার হোস্টনেম বা প্রোভাইডার লিখুন"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(16.dp))
            OutlineField(value = value, onChange = onChange, label = lx("SIP server / domain", "SIP সার্ভার / ডোমেইন"), placeholder = "sip.provider.com")
            Spacer(Modifier.height(8.dp))
            Text(
                lx("This can be called “Domain”, “SIP server” or “PBX” in your provider's welcome message.",
                   "প্রোভাইডারের মেসেজে এটিকে “Domain”, “SIP server” বা “PBX” বলা হতে পারে।"),
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp
            )
            AnimatedVisibility(visible = error.isNotBlank()) {
                Text(error, fontSize = 12.sp, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }
        }
        BottomActions {
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
                Text(lx("Next", "পরবর্তী"), fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun AuthStep(
    authUser: String, proxy: String,
    onAuthUser: (String) -> Unit, onProxy: (String) -> Unit, onNext: () -> Unit
) {
    var show by remember { mutableStateOf(authUser.isNotBlank() || proxy.isNotBlank()) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp)) {
            Text(lx("Optional authentication", "ঐচ্ছিক অথেনটিকেশন"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().clickable { show = !show }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = show, onCheckedChange = { show = it })
                Text(
                    lx("My provider needs a different authentication username or an outbound proxy",
                       "আমার প্রোভাইডার আলাদা অথেনটিকেশন ইউজারনেম বা আউটবাউন্ড প্রক্সি চায়"),
                    fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp
                )
            }
            AnimatedVisibility(visible = show) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    OutlineField(value = authUser, onChange = onAuthUser, label = lx("Authentication username", "অথেনটিকেশন ইউজারনেম"), placeholder = "")
                    Spacer(Modifier.height(11.dp))
                    OutlineField(value = proxy, onChange = onProxy, label = lx("Outbound proxy", "আউটবাউন্ড প্রক্সি"), placeholder = "sip.proxy.com:5060")
                }
            }
        }
        BottomActions {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onNext, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(15.dp)) {
                    Text(lx("Skip", "বাদ দিন"), fontSize = 15.sp)
                }
                Button(onClick = onNext, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(15.dp)) {
                    Text(lx("Next", "পরবর্তী"), fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun DetectStep(
    activity: MainActivity, pendingKey: String, server: String,
    onContinue: () -> Unit, onEdit: () -> Unit
) {
    val registered = activity.registered
    val winner = SipEngine.tuneWinner
    val running = SipEngine.tuneRunning
    val states = SipEngine.tuneStates
    val done = !running && (states.isNotEmpty() || registered || pendingKey.isBlank())

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (winner.isNotBlank() || registered) {
                    Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF1EAA62), modifier = Modifier.size(22.dp))
                } else {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    if (winner.isNotBlank() || registered) lx("Configuration found", "কনফিগারেশন পাওয়া গেছে")
                    else lx("Checking configurations…", "কনফিগারেশন যাচাই হচ্ছে…"),
                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.height(6.dp))
            Text("${lx("Testing server", "সার্ভার যাচাই")}: $server", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            listOf("udp" to "SIP UDP", "tcp" to "SIP TCP", "tls" to "SIP TLS").forEach { (key, label) ->
                val st = states[key].orEmpty()
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (st == "found") Color(0xFF1EAA62).copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, fontSize = 14.5.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        AnimatedContent(targetState = st, label = "transport-$key") { state ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                when (state) {
                                    "found" -> {
                                        Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF1EAA62), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(lx("Found", "পাওয়া গেছে"), fontSize = 12.sp, color = Color(0xFF1EAA62), fontWeight = FontWeight.Bold)
                                    }
                                    "notfound" -> Text(lx("Not found", "পাওয়া যায়নি"), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                    "testing" -> {
                                        CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text(lx("Testing…", "যাচাই হচ্ছে…"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    else -> Text(lx("Waiting", "অপেক্ষায়"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            if (winner.isNotBlank() || registered) {
                Text(
                    lx("This transport is saved on the account, so the next app start uses it straight away.",
                       "এই ট্রান্সপোর্ট অ্যাকাউন্টে সেভ থাকবে, পরের বার অ্যাপ খুললেই সরাসরি এটি ব্যবহার হবে।"),
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp
                )
            } else if (done) {
                Text(
                    lx("No transport registered yet. Check the username, password and server — then connect again.",
                       "কোনো ট্রান্সপোর্ট এখনো রেজিস্টার হয়নি। ইউজারনেম, পাসওয়ার্ড ও সার্ভার দেখে আবার কানেক্ট করুন।"),
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.error, lineHeight = 18.sp
                )
            }
        }
        BottomActions {
            if (done && winner.isBlank() && !registered) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(lx("Change the details", "তথ্য বদলান"), fontSize = 14.sp)
                }
                Spacer(Modifier.height(8.dp))
            }
            Button(
                onClick = onContinue,
                enabled = winner.isNotBlank() || registered || done,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1EAA62))
            ) {
                Text(
                    if (done && winner.isBlank() && !registered) lx("Save anyway", "যেভাবে আছে সেভ করুন") else lx("Finish", "শেষ করুন"),
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ReadyStep(
    activity: MainActivity, user: String, providerName: String, transport: String,
    balanceOn: Boolean, onGoToDialer: () -> Unit, onAddAnother: () -> Unit
) {
    val scale = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
    }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier.size(88.dp).scale(scale.value).clip(CircleShape).background(Color(0xFF1EAA62).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(60.dp).clip(CircleShape).background(Color(0xFF1EAA62)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(lx("Account is ready", "অ্যাকাউন্ট তৈরি"), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(4.dp))
            Text(
                if (activity.registered) lx("Registered with your provider — ready for VoIP calls.", "প্রোভাইডারে রেজিস্টার্ড — VoIP কলের জন্য প্রস্তুত।")
                else lx("Saved. The status pill shows SIP Online once it registers.", "সেভ হয়েছে। রেজিস্টার হলে স্ট্যাটাসে SIP Online দেখাবে।"),
                fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, lineHeight = 18.sp
            )
            Spacer(Modifier.height(18.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryRow(lx("Username", "ইউজারনেম"), user)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SummaryRow(lx("Provider / host", "প্রোভাইডার / হোস্ট"), providerName)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SummaryRow(lx("Transport", "ট্রান্সপোর্ট"), "SIP ${transport.ifBlank { "UDP" }.uppercase()}")
                    if (balanceOn) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        SummaryRow(lx("Balance website", "ব্যালেন্স ওয়েবসাইট"), lx("connected", "যুক্ত হয়েছে"))
                    }
                }
            }
        }
        BottomActions {
            Button(
                onClick = onGoToDialer,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1EAA62))
            ) { Text(lx("Go to the CallerX dialer", "CallerX ডায়ালারে যান"), fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.height(9.dp))
            OutlinedButton(onClick = onAddAnother, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp)) {
                Text(lx("Add another account", "আরেকটি অ্যাকাউন্ট যোগ করুন"), fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label.uppercase(), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(
            value.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End,
            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.4f)
        )
    }
}

/* ------------------------------------------------------------------ fields */

@Composable
private fun OutlineField(
    value: String, onChange: (String) -> Unit, label: String,
    placeholder: String = "", numeric: Boolean = false
) {
    OutlinedTextField(
        value, onChange,
        Modifier.fillMaxWidth(),
        label = { Text(label, fontSize = 12.sp) },
        placeholder = if (placeholder.isBlank()) null else {
            { Text(placeholder, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default
    )
}

@Composable
private fun SecretField(
    value: String, onChange: (String) -> Unit, show: Boolean, onToggle: () -> Unit, label: String
) {
    OutlinedTextField(
        value, onChange,
        Modifier.fillMaxWidth(),
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onToggle) {
                Icon(if (show) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Show password", modifier = Modifier.size(18.dp))
            }
        }
    )
}
