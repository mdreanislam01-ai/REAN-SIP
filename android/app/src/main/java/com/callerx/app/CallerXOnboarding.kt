package com.callerx.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * v1.5.102 — first-run setup, modelled on Zoiper: the very first time CallerX is opened there is
 * one screen that asks for the SIP account (username, password, server) and nothing else.
 *
 * Everything after that is automatic:
 *  · the account details are normalised (sip: prefix, host:port, user@host, portal URL),
 *  · the transport (UDP → TCP → TLS) is discovered by the engine and stored on the account,
 *  · the number format is never touched — the dialler sends exactly what is typed.
 *
 * The same screen is reachable at any time from Settings → SIP accounts → “Add SIP account”, so a
 * second provider can be added without digging through settings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SipOnboardingScreen(
    activity: MainActivity,
    onDone: () -> Unit,
    onSkip: () -> Unit
) {
    val context = LocalContext.current
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var server by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("AUTO") }
    var displayName by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var savedKey by remember { mutableStateOf("") }

    val ready = user.isNotBlank() && pass.isNotBlank() && server.isNotBlank()
    val online = activity.registered
    val statusText = when {
        savedKey.isBlank() -> ""
        online -> lx("Connected · SIP online", "কানেক্টেড · SIP অনলাইন")
        activity.registrationMessage.isNotBlank() -> activity.registrationMessage
        else -> lx("Connecting…", "কানেক্ট করা হচ্ছে…")
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(26.dp))
        Box(
            Modifier
                .size(78.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.PhoneInTalk, null, tint = Color.White, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            lx("Welcome to CallerX", "CallerX-এ স্বাগতম"),
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            lx(
                "Add your SIP account once. CallerX finds the server settings, transport and everything else by itself — no manual tuning, just like Zoiper or Linphone.",
                "একবার আপনার SIP অ্যাকাউন্টটি যোগ করুন। সার্ভার সেটিংস, ট্রান্সপোর্টসহ বাকি সব CallerX নিজেই ঠিক করে নেবে — Zoiper বা Linphone-এর মতো, হাতে কিছু সেট করতে হবে না।"
            ),
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
        Spacer(Modifier.height(22.dp))

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                OutlinedTextField(
                    user, { user = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(lx("Username / Extension *", "ইউজারনেম / এক্সটেনশন *"), fontSize = 12.sp) },
                    placeholder = { Text("09649997742", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    pass, { pass = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(lx("Password *", "পাসওয়ার্ড *"), fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Show password", modifier = Modifier.size(18.dp))
                        }
                    }
                )
                OutlinedTextField(
                    server, { server = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(lx("Server / SIP domain *", "সার্ভার / SIP ডোমেইন *"), fontSize = 12.sp) },
                    placeholder = { Text("sip.sarkercommunication.com", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        port, { port = it },
                        Modifier.weight(1f),
                        label = { Text(lx("Port (optional)", "পোর্ট (ঐচ্ছিক)"), fontSize = 11.5.sp) },
                        placeholder = { Text("5060", fontSize = 12.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        displayName, { displayName = it },
                        Modifier.weight(1.4f),
                        label = { Text(lx("Caller name (optional)", "কলার নাম (ঐচ্ছিক)"), fontSize = 11.5.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
                Text(lx("Transport", "ট্রান্সপোর্ট"), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf("AUTO", "UDP", "TCP", "TLS").forEach { t ->
                        FilterChip(
                            selected = transport == t,
                            onClick = { transport = t },
                            label = { Text(if (t == "AUTO") lx("Auto", "অটো") else t, fontSize = 11.5.sp) },
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                }
                if (transport == "AUTO") {
                    Text(
                        lx("Recommended: CallerX registers over UDP, then TCP/TLS if needed and keeps the one that works.",
                           "প্রস্তাবিত: CallerX প্রথমে UDP-তে রেজিস্টার করে, না হলে TCP/TLS চেষ্টা করে — যেটা কাজ করে সেটাই সেভ থাকে।"),
                        fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 14.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (!ready || saving) return@Button
                saving = true
                val entry = SipAccount(
                    name = displayName.ifBlank { user.trim() },
                    user = user.trim(),
                    pass = pass,
                    domain = server.trim(),
                    port = port.trim(),
                    transport = transport,
                    proxy = "",
                    displayName = displayName.trim(),
                    autoBoot = true,
                    enabled = true,
                    isDefault = activity.accountsList().isEmpty()
                )
                activity.upsertAccount(entry, -1)
                savedKey = SipPortalStore.accountKey(normalizeSipAccount(entry).user, normalizeSipAccount(entry).domain)
                saving = false
            },
            enabled = ready,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(if (savedKey.isBlank()) lx("Connect account", "অ্যাকাউন্ট কানেক্ট করুন") else lx("Save & try again", "সেভ করে আবার চেষ্টা করুন"), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }

        if (savedKey.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(if (online) Color(0xFF1EAA62) else MaterialTheme.colorScheme.primary))
                    Spacer(Modifier.width(10.dp))
                    Text(statusText, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    val prefs = context.getSharedPreferences("callerx", android.content.Context.MODE_PRIVATE)
                    prefs.edit().putBoolean("onboard:done", true).apply()
                    onDone()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1EAA62))
            ) { Text(lx("Start calling", "কল শুরু করুন"), fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold) }
        }

        Spacer(Modifier.height(10.dp))
        TextButton(onClick = {
            val prefs = context.getSharedPreferences("callerx", android.content.Context.MODE_PRIVATE)
            prefs.edit().putBoolean("onboard:done", true).apply()
            onSkip()
        }) {
            Text(lx("Skip for now — add an account later", "এখনই নয় — পরে অ্যাকাউন্ট যোগ করব"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            lx("Numbers are dialled exactly as typed — no automatic +880, no format surprises.",
               "যে ফরম্যাটে লিখবেন ঠিক সেটাই যাবে — নিজে থেকে +৮৮০ বসবে না, ফরম্যাট বদলাবে না।"),
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
    }
}
