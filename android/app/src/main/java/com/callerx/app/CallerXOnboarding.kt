package com.callerx.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * v1.5.103 — CallerX account setup, built from the Zoiper-style flow the user designed:
 *
 *   splash → terms → login → providers list → provider → username + password → transport
 *   detection → account ready
 *
 * Everything is CallerX's own: the colours come from the app's MaterialTheme, the logo,
 * the terms and the wording are CallerX's, and no Zoiper asset, name or paid-version text is
 * used anywhere. Choosing a provider fills the whole configuration (server, port, transport),
 * so the user only types the username and password their provider gave them — the transport is
 * then discovered by the SIP engine itself and stored on the account.
 */
private val STEPS = listOf("splash", "terms", "login", "providers", "provider", "credentials", "hostname", "auth", "detect", "ready")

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
    var savedLabel by remember { mutableStateOf("") }
    var savedTransport by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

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

    fun accountKeyFor(u: String, d: String) = SipPortalStore.accountKey(u, d)

    /** Creates the account, then hands over to the automatic transport detection. */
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
            isDefault = activity.accountsList().isEmpty()
        )
        val already = activity.accountsList().indexOfFirst {
            it.user.trim().equals(cleanUser, true) && it.domain.trim().equals(cleanServer, true)
        }
        activity.upsertAccount(entry, if (already >= 0) already else -1)
        val normalized = normalizeSipAccount(entry)
        pendingKey = accountKeyFor(normalized.user, normalized.domain)
        savedLabel = normalized.domain
        savedTransport = ""
        step = "detect"
    }

    fun leaveDetection() {
        /* Backing out of the detection screen removes the half-configured account again. */
        try {
            val idx = activity.accountsList().indexOfFirst {
                accountKeyFor(it.user, it.domain) == pendingKey
            }
            if (idx >= 0) activity.removeAccount(idx)
        } catch (_: Throwable) { }
        pendingKey = ""
        step = "credentials"
    }

    /* ---------------------------------------------------------------- frame */
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (step != "splash" && step != "ready") {
            SetupBar(
                title = if (step == "terms") lx("Welcome", "স্বাগতম") else lx("Account setup", "অ্যাকাউন্ট সেটআপ"),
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

        when (step) {
            "splash" -> SplashStep(
                onContinue = { step = "terms" }
            )

            "terms" -> TermsStep(
                onAgree = { step = "login" },
                onOpenLegal = { openUrl("https://github.com/mdreanislam01-ai/REAN-SIP") }
            )

            "login" -> LoginStep(
                user = user,
                pass = pass,
                showPass = showPass,
                error = error,
                onUser = { user = it; if (it.contains("@") && server.isBlank()) server = it.substringAfter("@") },
                onPass = { pass = it },
                onTogglePass = { showPass = !showPass },
                onLogin = {
                    if (user.isBlank() || pass.isBlank()) {
                        error = lx("Please enter your username and password to continue.", "চালিয়ে যেতে ইউজারনেম ও পাসওয়ার্ড দিন।")
                    } else {
                        error = ""
                        if (user.contains("@") && server.isBlank()) server = user.substringAfter("@")
                        provider = null
                        step = "hostname"
                    }
                },
                onProviders = { step = "providers" },
                onQr = onQr
            )

            "providers" -> ProvidersStep(
                onPick = { p -> provider = p; server = p.host; port = p.port; step = "provider" }
            )

            "provider" -> ProviderStep(
                provider = provider,
                onSignup = { openUrl(provider?.portal.orEmpty()) },
                onGetConfig = {
                    val p = provider
                    if (p != null && p.host.isBlank()) {
                        /* "Other provider / own PBX" — ask for the server first. */
                        step = "hostname"
                    } else {
                        server = p?.host.orEmpty()
                        port = p?.port ?: "5060"
                        error = ""
                        step = "credentials"
                    }
                }
            )

            "credentials" -> CredentialsStep(
                provider = provider,
                user = user,
                pass = pass,
                server = server,
                port = port,
                showPass = showPass,
                editServer = editServer,
                error = error,
                onUser = { user = it },
                onPass = { pass = it },
                onServer = { server = it },
                onPort = { port = it },
                onTogglePass = { showPass = !showPass },
                onEditServer = { editServer = !editServer },
                onConnect = { connect() },
                onOpenPortal = { openUrl(provider?.portal.orEmpty()) }
            )

            "hostname" -> HostnameStep(
                value = server,
                error = error,
                onChange = { server = it },
                onNext = {
                    if (server.isBlank()) error = lx("Enter the server your provider gave you.", "প্রোভাইডার যে সার্ভার দিয়েছে সেটি লিখুন।")
                    else { error = ""; step = "auth" }
                }
            )

            "auth" -> AuthStep(
                authUser = authUser,
                proxy = proxy,
                onAuthUser = { authUser = it },
                onProxy = { proxy = it },
                onNext = {
                    if (authUser.isNotBlank() && authUser.trim() != user.trim()) {
                        /* A separate authentication name is a real SIP feature: the app stores it
                           as the account user and keeps the dialling identity in the label. */
                        user = authUser.trim()
                    }
                    step = "credentials"
                }
            )

            "detect" -> DetectStep(
                activity = activity,
                pendingKey = pendingKey,
                server = savedLabel,
                onContinue = {
                    savedTransport = SipEngine.tuneWinner.ifBlank {
                        activity.accountsList().firstOrNull { accountKeyFor(it.user, it.domain) == pendingKey }?.transport.orEmpty()
                    }
                    step = "ready"
                },
                onEdit = { leaveDetection() }
            )

            "ready" -> ReadyStep(
                activity = activity,
                user = user,
                providerName = provider?.name?.takeIf { it.isNotBlank() } ?: savedLabel.ifBlank { server },
                transport = savedTransport.ifBlank { SipEngine.tuneWinner },
                onGoToDialer = {
                    finishOnboarding()
                    try { activity.applyAccounts() } catch (_: Throwable) { }
                    activity.accountsTick++
                    onDone()
                },
                onAddAnother = {
                    user = ""; pass = ""; server = ""; port = "5060"; provider = null
                    pendingKey = ""; savedTransport = ""; error = ""
                    step = "login"
                }
            )
        }
    }
}

/* ------------------------------------------------------------------ pieces */

@Composable
private fun SetupBar(title: String, onBack: () -> Unit, onClose: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
        }
        Text(
            title,
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, "Close", tint = Color.White)
        }
    }
}

@Composable
private fun CallerxMark(size: Int = 68, tinted: Boolean = true) {
    Box(
        Modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 3).dp))
            .background(
                if (tinted) Brush.linearGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                ) else Brush.linearGradient(listOf(Color(0xFFE9EEF5), Color(0xFFE9EEF5)))
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Filled.PhoneInTalk, null,
            tint = if (tinted) Color.White else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size((size * 0.54).toInt().dp)
        )
    }
}

@Composable
private fun SplashStep(onContinue: () -> Unit) {
    var go by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1400)
        go = true
    }
    LaunchedEffect(go) { if (go) onContinue() }
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                )
            )
            .clickable { onContinue() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CallerxMark(96, tinted = false)
            Spacer(Modifier.height(18.dp))
            Text("CallerX", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                lx("VoIP · Chat · Video", "VoIP · চ্যাট · ভিডিও"),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.5.sp,
                letterSpacing = 1.2.sp
            )
        }
    }
}

@Composable
private fun TermsStep(onAgree: () -> Unit, onOpenLegal: () -> Unit) {
    var dialog by remember { mutableStateOf("") }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CallerxMark(58)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("CallerX", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(lx("VoIP · Chat · Video", "VoIP · চ্যাট · ভিডিও"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(lx("Terms & data disclosure", "শর্তাবলি ও ডেটা নীতি"), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(10.dp))
        Text(
            lx(
                "CallerX stores your SIP accounts, contacts and call history on this phone only. Nothing is uploaded to CallerX servers.",
                "CallerX আপনার SIP অ্যাকাউন্ট, কন্টাক্ট ও কল হিস্ট্রি শুধু এই ফোনেই রাখে। CallerX-এর কোনো সার্ভারে কিছু পাঠানো হয় না।"
            ),
            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 20.sp
        )
        Spacer(Modifier.height(18.dp))
        Text(lx("This data is used for:", "এই ডেটা ব্যবহৃত হয়:"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(8.dp))
        listOf(
            lx("• Registering your SIP account with your provider", "• আপনার প্রোভাইডারের সাথে SIP অ্যাকাউন্ট রেজিস্টার করতে"),
            lx("• Placing and receiving calls", "• কল করা ও নেওয়ার জন্য"),
            lx("• Crash reports that never contain your password", "• ক্র্যাশ রিপোর্টে (আপনার পাসওয়ার্ড কখনো যায় না)")
        ).forEach {
            Text(it, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 19.sp)
            Spacer(Modifier.height(6.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            lx(
                "CallerX is a SIP client. Your provider owns the number and the rates, and emergency calls (999) are not guaranteed over SIP.",
                "CallerX শুধু একটি SIP ক্লায়েন্ট। নম্বর ও রেট আপনার প্রোভাইডারের, এবং SIP-এ জরুরি কল (৯৯৯) নিশ্চিত নয়।"
            ),
            fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onAgree,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(lx("Agree & continue", "সম্মত হয়ে এগিয়ে যান"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = { dialog = "terms" }) { Text(lx("General terms", "সাধারণ শর্তাবলি"), fontSize = 12.5.sp) }
            TextButton(onClick = { dialog = "privacy" }) { Text(lx("Privacy", "প্রাইভেসি"), fontSize = 12.5.sp) }
        }
        Spacer(Modifier.height(8.dp))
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
    user: String,
    pass: String,
    showPass: Boolean,
    error: String,
    onUser: (String) -> Unit,
    onPass: (String) -> Unit,
    onTogglePass: () -> Unit,
    onLogin: () -> Unit,
    onProviders: () -> Unit,
    onQr: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            CallerxMark(58)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("CallerX", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(lx("VoIP · Chat · Video", "VoIP · চ্যাট · ভিডিও"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(30.dp))
        OutlineField(
            value = user, onChange = onUser,
            label = lx("Username / extension", "ইউজারনেম / এক্সটেনশন"),
            placeholder = lx("or username@provider.com", "অথবা username@provider.com")
        )
        Spacer(Modifier.height(14.dp))
        SecretField(value = pass, onChange = onPass, show = showPass, onToggle = onTogglePass, label = lx("Password", "পাসওয়ার্ড"))
        if (error.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(error, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(26.dp))
        Button(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(lx("Login", "লগইন"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onProviders,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(lx("Providers list", "প্রোভাইডার তালিকা"), fontSize = 16.sp) }
        Spacer(Modifier.height(22.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onQr() }.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.QrCodeScanner, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(10.dp))
            Text(lx("Login with a QR code", "QR কোড দিয়ে লগইন"), fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            lx("Tip: pick your provider from the list and only the username and password are needed.",
               "টিপ: তালিকা থেকে আপনার প্রোভাইডার বেছে নিলে শুধু ইউজারনেম ও পাসওয়ার্ড দিলেই হবে।"),
            fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ProvidersStep(onPick: (SipProvider) -> Unit) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf("Bangladesh") }
    var showAllBd by remember { mutableStateOf(false) }
    val results = remember(query) { SipProviderCatalog.search(query) }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            OutlinedTextField(
                query, { query = it },
                Modifier.fillMaxWidth(),
                label = { Text(lx("Search provider or country", "প্রোভাইডার বা দেশ খুঁজুন"), fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
        if (query.isNotBlank()) {
            LazyColumn(Modifier.fillMaxSize()) {
                if (results.isEmpty()) {
                    item {
                        Text(
                            lx("Nothing matched. Use “Other provider” to type the server yourself.",
                               "কিছু মেলেনি। নিজে সার্ভার লিখতে “অন্য প্রোভাইডার” ব্যবহার করুন।"),
                            modifier = Modifier.padding(20.dp), fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(results, key = { it.id }) { p -> ProviderRow(p) { onPick(p) } }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(SipProviderCatalog.countryOrder, key = { it }) { country ->
                    val flag = SipProviderCatalog.flagOf(country)
                    val list = SipProviderCatalog.byCountry(country)
                    val open = expanded == country
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { expanded = if (open) "" else country }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(flag, fontSize = 20.sp)
                            Spacer(Modifier.width(14.dp))
                            Text(
                                country,
                                fontSize = 16.sp,
                                fontWeight = if (open) FontWeight.Bold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${list.size}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (open) {
                            val visible = if (country == "Bangladesh" && !showAllBd) list.take(3) else list
                            Column(
                                Modifier
                                    .padding(horizontal = 12.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                            ) {
                                visible.forEach { p ->
                                    ProviderRow(p, compact = true) { onPick(p) }
                                }
                                if (country == "Bangladesh" && !showAllBd && list.size > 3) {
                                    TextButton(
                                        onClick = { showAllBd = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text(lx("Show ${list.size - 3} more", "আরও ${list.size - 3}টি দেখুন"), fontSize = 13.sp) }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderRow(p: SipProvider, compact: Boolean = false, onPick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onPick() }
            .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                SipProviderCatalog.monogram(p.name),
                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.name, fontSize = 14.5.sp, color = MaterialTheme.colorScheme.onSurface)
            if (p.prefix.isNotBlank() || p.host.isNotBlank()) {
                Text(
                    listOf(p.prefix, p.host).filter { it.isNotBlank() }.joinToString(" · "),
                    fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (compact) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}

@Composable
private fun ProviderStep(provider: SipProvider?, onSignup: () -> Unit, onGetConfig: () -> Unit) {
    val name = provider?.name.orEmpty()
    var info by remember { mutableStateOf("") }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                SipProviderCatalog.monogram(name),
                fontSize = 34.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(Modifier.height(14.dp))
        HorizontalDivider(Modifier.width(150.dp), color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(12.dp))
        Text(name.ifBlank { lx("Your provider", "আপনার প্রোভাইডার") }, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        val note = if (CallerXLang.bangla) provider?.noteBn.orEmpty() else provider?.noteEn.orEmpty()
        if (note.isNotBlank()) {
            Text(note, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
        }
        if (!provider?.host.isNullOrBlank()) {
            Text(
                "${provider?.host} · ${provider?.port}",
                fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(26.dp))
        Column(Modifier.fillMaxWidth().widthIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onSignup,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text(lx("Sign up / provider portal", "সাইন আপ / প্রোভাইডার পোর্টাল"), fontSize = 15.sp) }
            OutlinedButton(
                onClick = { info = lx(
                    "Calling rates are set by your provider, not by CallerX. Open their portal or ask their support for the current per-minute rate.",
                    "কল রেট আপনার প্রোভাইডার নির্ধারণ করে, CallerX নয়। চলতি প্রতি-মিনিট রেট জানতে পোর্টাল বা সাপোর্টে যোগাযোগ করুন।"
                ) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text(lx("Rates", "রেট"), fontSize = 15.sp) }
            Button(
                onClick = onGetConfig,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) { Text(lx("Get configuration", "কনফিগারেশন নিন"), fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold) }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            lx("Server, port and transport are filled in for you — only the username and password are needed.",
               "সার্ভার, পোর্ট ও ট্রান্সপোর্ট আগেই বসানো থাকবে — শুধু ইউজারনেম ও পাসওয়ার্ড দিলেই হবে।"),
            fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center
        )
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
    user: String,
    pass: String,
    server: String,
    port: String,
    showPass: Boolean,
    editServer: Boolean,
    error: String,
    onUser: (String) -> Unit,
    onPass: (String) -> Unit,
    onServer: (String) -> Unit,
    onPort: (String) -> Unit,
    onTogglePass: () -> Unit,
    onEditServer: () -> Unit,
    onConnect: () -> Unit,
    onOpenPortal: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {
        val title = provider?.name?.takeIf { it.isNotBlank() } ?: lx("Your SIP account", "আপনার SIP অ্যাকাউন্ট")
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))
        Text(
            lx("Enter the username and password your provider sent you.", "প্রোভাইডার যে ইউজারনেম ও পাসওয়ার্ড পাঠিয়েছে সেটি দিন।"),
            fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        OutlineField(value = user, onChange = onUser, label = lx("Username *", "ইউজারনেম *"), placeholder = "09649997742")
        Spacer(Modifier.height(12.dp))
        SecretField(value = pass, onChange = onPass, show = showPass, onToggle = onTogglePass, label = lx("Password *", "পাসওয়ার্ড *"))
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Dns, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                if (server.isBlank()) lx("Server not set", "সার্ভার দেওয়া নেই") else "$server : ${port.ifBlank { "5060" }}",
                fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onEditServer) {
                Text(if (editServer) lx("Done", "সম্পন্ন") else lx("Change", "বদলান"), fontSize = 11.5.sp)
            }
        }
        if (editServer) {
            OutlineField(value = server, onChange = onServer, label = lx("SIP server / domain", "SIP সার্ভার / ডোমেইন"), placeholder = "sip.provider.com")
            Spacer(Modifier.height(10.dp))
            OutlineField(value = port, onChange = onPort, label = lx("Port", "পোর্ট"), placeholder = "5060", numeric = true)
        }
        if (provider?.hostIsGuess == true) {
            Spacer(Modifier.height(8.dp))
            Text(
                lx("This server is filled in automatically. If your provider gave you a different SIP server, tap Change.",
                   "এই সার্ভারটি স্বয়ংক্রিয়ভাবে বসানো। প্রোভাইডার অন্য SIP সার্ভার দিলে “বদলান” চাপুন।"),
                fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 14.sp
            )
        }
        if (error.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(error, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onConnect,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(lx("Connect account", "অ্যাকাউন্ট কানেক্ট করুন"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onOpenPortal, modifier = Modifier.fillMaxWidth()) {
            Text(lx("I don't have these — open the provider portal", "এগুলো নেই — প্রোভাইডার পোর্টাল খুলুন"), fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            lx("CallerX dials numbers exactly as typed and never rewrites them.",
               "CallerX নম্বর যেভাবে লেখা হয় ঠিক সেভাবেই ডায়াল করে, নিজে থেকে বদলায় না।"),
            fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HostnameStep(value: String, error: String, onChange: (String) -> Unit, onNext: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text(lx("Enter your hostname or provider", "আপনার হোস্টনেম বা প্রোভাইডার লিখুন"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(18.dp))
        OutlineField(value = value, onChange = onChange, label = lx("SIP server / domain", "SIP সার্ভার / ডোমেইন"), placeholder = "sip.provider.com")
        Spacer(Modifier.height(8.dp))
        Text(
            lx("This can be called “Domain”, “SIP server” or “PBX” in your provider's welcome message.",
               "প্রোভাইডারের মেসেজে এটিকে “Domain”, “SIP server” বা “PBX” বলা হতে পারে।"),
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp
        )
        if (error.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(error, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
            Text(lx("Next", "পরবর্তী"), fontSize = 16.sp)
        }
    }
}

@Composable
private fun AuthStep(
    authUser: String, proxy: String,
    onAuthUser: (String) -> Unit, onProxy: (String) -> Unit, onNext: () -> Unit
) {
    var show by remember { mutableStateOf(authUser.isNotBlank() || proxy.isNotBlank()) }
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text(lx("Optional authentication", "ঐচ্ছিক অথেনটিকেশন"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.clickable { show = !show }) {
            Checkbox(checked = show, onCheckedChange = { show = it })
            Text(
                lx("My provider needs a different authentication username or an outbound proxy",
                   "আমার প্রোভাইডার আলাদা অথেনটিকেশন ইউজারনেম বা আউটবাউন্ড প্রক্সি চায়"),
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp)
            )
        }
        if (show) {
            Spacer(Modifier.height(10.dp))
            OutlineField(value = authUser, onChange = onAuthUser, label = lx("Authentication username", "অথেনটিকেশন ইউজারনেম"), placeholder = "")
            Spacer(Modifier.height(12.dp))
            OutlineField(value = proxy, onChange = onProxy, label = lx("Outbound proxy", "আউটবাউন্ড প্রক্সি"), placeholder = "sip.proxy.com:5060")
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onNext, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                Text(lx("Skip", "বাদ দিন"), fontSize = 15.sp)
            }
            Button(onClick = onNext, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                Text(lx("Next", "পরবর্তী"), fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun DetectStep(activity: MainActivity, pendingKey: String, server: String, onContinue: () -> Unit, onEdit: () -> Unit) {
    val registered = activity.registered
    val winner = SipEngine.tuneWinner
    val running = SipEngine.tuneRunning
    val states = SipEngine.tuneStates
    val done = !running && (states.isNotEmpty() || registered || pendingKey.isBlank())

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp)
    ) {
        Text(
            if (winner.isNotBlank() || registered) lx("Configuration found", "কনফিগারেশন পাওয়া গেছে") else lx("Checking configurations…", "কনফিগারেশন যাচাই হচ্ছে…"),
            fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "${lx("Testing server", "সার্ভার যাচাই")}: $server",
            fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        listOf("udp" to "SIP UDP", "tcp" to "SIP TCP", "tls" to "SIP TLS").forEach { (key, label) ->
            val st = states[key].orEmpty()
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, fontSize = 14.5.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    when (st) {
                        "found" -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF1EAA62), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(lx("Found", "পাওয়া গেছে"), fontSize = 12.sp, color = Color(0xFF1EAA62), fontWeight = FontWeight.Bold)
                        }
                        "notfound" -> Text(lx("Not found", "পাওয়া যায়নি"), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                        "testing" -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(lx("Testing…", "যাচাই হচ্ছে…"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        else -> Text(lx("Waiting", "অপেক্ষায়"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        if ((winner.isNotBlank() || registered)) {
            Text(
                lx("The account is registered. This transport is saved on the account, so the next app start uses it straight away.",
                   "অ্যাকাউন্ট রেজিস্টার হয়েছে। এই ট্রান্সপোর্ট অ্যাকাউন্টে সেভ থাকবে, পরের বার অ্যাপ খুললেই সরাসরি এটি ব্যবহার হবে।"),
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp
            )
        } else if (done) {
            Text(
                lx("No transport registered yet. Check the username, password and server — then connect again.",
                   "কোনো ট্রান্সপোর্ট এখনো রেজিস্টার হয়নি। ইউজারনেম, পাসওয়ার্ড ও সার্ভার দেখে আবার কানেক্ট করুন।"),
                fontSize = 12.sp, color = MaterialTheme.colorScheme.error, lineHeight = 18.sp
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Text(lx("Change the details", "তথ্য বদলান"), fontSize = 13.5.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onContinue,
            enabled = winner.isNotBlank() || registered || done,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1EAA62))
        ) { Text(if (done && winner.isBlank() && !registered) lx("Save anyway", "যেভাবে আছে সেভ করুন") else lx("Finish", "শেষ করুন"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun ReadyStep(
    activity: MainActivity,
    user: String,
    providerName: String,
    transport: String,
    onGoToDialer: () -> Unit,
    onAddAnother: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.size(84.dp).clip(CircleShape).background(Color(0xFF1EAA62).copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFF1EAA62)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(lx("Account is ready", "অ্যাকাউন্ট তৈরি"), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))
        Text(
            if (activity.registered) lx("Registered with your provider — ready for VoIP calls.", "প্রোভাইডারে রেজিস্টার্ড — Voip কলের জন্য প্রস্তুত।")
            else lx("Saved. The status pill on the home screen shows SIP Online once it registers.", "সেভ হয়েছে। রেজিস্টার হলে হোম স্ক্রিনের স্ট্যাটাসে SIP Online দেখাবে।"),
            fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryRow(lx("Username", "ইউজারনেম"), user)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SummaryRow(lx("Provider / host", "প্রোভাইডার / হোস্ট"), providerName)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                SummaryRow(lx("Transport", "ট্রান্সপোর্ট"), "SIP ${transport.ifBlank { "UDP" }.uppercase()}")
            }
        }
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onGoToDialer,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1EAA62))
        ) { Text(lx("Go to the CallerX dialer", "CallerX ডায়ালারে যান"), fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onAddAnother, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
            Text(lx("Add another account", "আরেকটি অ্যাকাউন্ট যোগ করুন"), fontSize = 14.sp)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label.uppercase(), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value.ifBlank { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun OutlineField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    numeric: Boolean = false
) {
    OutlinedTextField(
        value, onChange,
        Modifier.fillMaxWidth(),
        label = { Text(label, fontSize = 12.sp) },
        placeholder = if (placeholder.isBlank()) null else {
            { Text(placeholder, fontSize = 13.sp) }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default
    )
}

@Composable
private fun SecretField(
    value: String,
    onChange: (String) -> Unit,
    show: Boolean,
    onToggle: () -> Unit,
    label: String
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
