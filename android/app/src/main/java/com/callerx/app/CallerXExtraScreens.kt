package com.callerx.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/* Same geometry as every other header in the app: 76dp below the status bar
   (the HTML home header is 14 + 52 + 10 as well), so the page title never jumps. */
@Composable
private fun ExtraTopBar(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .height(76.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, lx("Back", "পেছনে"), tint = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.4).sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 4.dp)
        )
        trailing?.invoke()
    }
}

/* ---------- 1. Call Analytics Screen ---------- */
@Composable
fun CallAnalyticsScreen(recents: List<Person>, onBack: () -> Unit) {
    val context = LocalContext.current
    val stats = remember(recents) { computeCallAnalytics(recents) }
    var budgetCfg by remember { mutableStateOf(BudgetStore.load(context)) }
    var showBudgetEdit by remember { mutableStateOf(false) }
    val budget = remember(recents, budgetCfg) { computeBudgetSummary(recents, budgetCfg) }
    val primary = MaterialTheme.colorScheme.primary
    val sipColor = Color(0xFF1EAA62)
    val simColor = primary
    val missedColor = Color(0xFFDC3F45)
    val maxDay = remember(stats) { stats.days.maxOfOrNull { it.sipCalls + it.simCalls }?.coerceAtLeast(1) ?: 1 }

    if (showBudgetEdit) {
        BudgetSettingsDialog(
            initial = budgetCfg,
            onSave = {
                BudgetStore.save(context, it)
                budgetCfg = it
                showBudgetEdit = false
            },
            onDismiss = { showBudgetEdit = false }
        )
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ExtraTopBar(lx("Call Analytics", "কল অ্যানালিটিক্স"), onBack) {
            IconButton(onClick = { showBudgetEdit = true }) {
                Icon(Icons.Filled.AccountBalanceWallet, lx("Budget", "বাজেট"), tint = primary)
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsStatCard(
                    title = lx("SIP Calls", "SIP কল"),
                    value = "${stats.sipCalls}",
                    sub = "${stats.sipMinutes} ${lx("min", "মিনিট")}",
                    tint = sipColor,
                    icon = Icons.Filled.Cloud,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsStatCard(
                    title = lx("SIM Calls", "SIM কল"),
                    value = "${stats.simCalls}",
                    sub = "${stats.simMinutes} ${lx("min", "মিনিট")}",
                    tint = simColor,
                    icon = Icons.Filled.SimCard,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsStatCard(
                    title = lx("Total Calls", "মোট কল"),
                    value = "${stats.totalCalls}",
                    sub = "${stats.sipMinutes + stats.simMinutes} ${lx("min total", "মিনিট মোট")}",
                    tint = Color(0xFF7B61FF),
                    icon = Icons.Filled.Call,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsStatCard(
                    title = lx("Missed Calls", "মিসড কল"),
                    value = "${stats.missedCalls}",
                    sub = if (stats.totalCalls > 0) "${(stats.missedCalls * 100 / stats.totalCalls)}% ${lx("rate", "হার")}" else "0%",
                    tint = missedColor,
                    icon = Icons.Filled.CallMissed,
                    modifier = Modifier.weight(1f)
                )
            }
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            lx("Last 7 Days Activity", "গত ৭ দিনের কল সারসংক্ষেপ"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendDot("SIP", sipColor)
                            LegendDot("SIM", simColor)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth().height(148.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        stats.days.forEach { d ->
                            val total = d.sipCalls + d.simCalls
                            val ratio = total.toFloat() / maxDay.toFloat()
                            Column(
                                Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                if (total > 0) {
                                    Text("$total", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(3.dp))
                                }
                                Box(
                                    Modifier
                                        .width(20.dp)
                                        .height((96f * ratio).coerceAtLeast(if (total > 0) 10f else 4f).dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(if (total == 0) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f) else Color.Transparent)
                                ) {
                                    if (total > 0) {
                                        Column(Modifier.fillMaxSize()) {
                                            if (d.sipCalls > 0) {
                                                Box(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .weight(d.sipCalls.toFloat())
                                                        .background(sipColor)
                                                )
                                            }
                                            if (d.simCalls > 0) {
                                                Box(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .weight(d.simCalls.toFloat())
                                                        .background(simColor)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(d.label, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            val sipShare = if (stats.totalCalls > 0) (stats.sipCalls * 100 / stats.totalCalls) else 0
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(lx("SIP vs SIM Usage", "SIP বনাম SIM ব্যবহার"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    LinearProgressIndicator(
                        progress = { sipShare / 100f },
                        color = sipColor,
                        trackColor = simColor.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50))
                    )
                    Text(
                        lx(
                            "$sipShare% of your recent calls used SIP VoIP (${stats.sipMinutes} min).",
                            "সাম্প্রতিক কলের $sipShare% SIP VoIP দিয়ে হয়েছে (${stats.sipMinutes} মিনিট)।"
                        ),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalanceWallet, null, tint = primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(lx("This Month's Minute Budget & Cost", "এই মাসের মিনিট বাজেট ও খরচ"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showBudgetEdit = true }) {
                            Icon(Icons.Filled.Edit, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(lx("Configure", "সেট করুন"), fontSize = 11.5.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("SIP: ${budget.sipUsedMin} ${if (budgetCfg.sipLimitMin > 0) "/ ${budgetCfg.sipLimitMin} " else ""}${lx("min", "মি.")}", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                            if (budgetCfg.sipLimitMin > 0) {
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { budget.sipRatio.coerceIn(0f, 1f) },
                                    color = if (budget.sipRatio >= 1f) missedColor else sipColor,
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                                )
                            }
                            if (budgetCfg.sipRatePerMin > 0.0) {
                                Text("${budgetCfg.currency}${String.format("%.2f", budget.sipCost)}", fontSize = 11.5.sp, color = sipColor, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 3.dp))
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text("SIM: ${budget.simUsedMin} ${if (budgetCfg.simLimitMin > 0) "/ ${budgetCfg.simLimitMin} " else ""}${lx("min", "মি.")}", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                            if (budgetCfg.simLimitMin > 0) {
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { budget.simRatio.coerceIn(0f, 1f) },
                                    color = if (budget.simRatio >= 1f) missedColor else simColor,
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                                )
                            }
                            if (budgetCfg.simRatePerMin > 0.0) {
                                Text("${budgetCfg.currency}${String.format("%.2f", budget.simCost)}", fontSize = 11.5.sp, color = simColor, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 3.dp))
                            }
                        }
                    }
                    if ((budgetCfg.sipLimitMin > 0 && budget.sipUsedMin >= budgetCfg.sipLimitMin) || (budgetCfg.simLimitMin > 0 && budget.simUsedMin >= budgetCfg.simLimitMin)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = missedColor.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Warning, null, tint = missedColor, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(lx("Monthly minute limit reached!", "মাসিক মিনিট সীমা পূর্ণ হয়েছে!"), fontSize = 12.sp, color = missedColor, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsStatCard(title: String, value: String, sub: String, tint: Color, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = tint, modifier = Modifier.size(13.dp))
                }
                Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 6.dp))
            Text(sub, fontSize = 11.5.sp, color = tint, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/* ---------- 2. Smart Prefix Routing Rules Screen ---------- */
@Composable
fun RoutingRulesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var rules by remember { mutableStateOf(RoutingRuleStore.all(context)) }
    var showAdd by remember { mutableStateOf(false) }
    var pattern by remember { mutableStateOf("") }
    var route by remember { mutableStateOf("SIP") }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            icon = { Icon(Icons.Filled.AltRoute, null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(lx("Add Smart Route Rule", "স্মার্ট রাউটিং নিয়ম যোগ করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        lx(
                            "Examples: +880* (prefix), 100-199 (extension range), or sip: (SIP addresses).",
                            "উদাহরণ: +880* (প্রিফিক্স), 100-199 (এক্সটেনশন রেঞ্জ), অথবা sip:।"
                        ),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pattern,
                        onValueChange = { pattern = it.take(32) },
                        singleLine = true,
                        label = { Text(lx("Prefix or range", "প্রিফিক্স বা রেঞ্জ")) },
                        leadingIcon = { Icon(Icons.Filled.Dialpad, null, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(14.dp)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SIP", "SIM 1", "SIM 2").forEach { r ->
                            FilterChip(
                                selected = route == r,
                                onClick = { route = r },
                                leadingIcon = { Icon(if (r == "SIP") Icons.Filled.Cloud else Icons.Filled.SimCard, null, modifier = Modifier.size(15.dp)) },
                                label = { Text(r, fontSize = 12.sp) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = pattern.isNotBlank(),
                    onClick = {
                        RoutingRuleStore.add(context, pattern, route)
                        rules = RoutingRuleStore.all(context)
                        pattern = ""
                        showAdd = false
                    }
                ) {
                    Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(lx("Save", "সংরক্ষণ"))
                }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(lx("Cancel", "বাতিল")) } }
        )
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            ExtraTopBar(lx("Smart Call Routing", "স্মার্ট কল রাউটিং"), onBack)
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            lx(
                                "Automatically pick SIP, SIM 1, or SIM 2 based on the number you dial. Rules are checked from top to bottom before asking.",
                                "ডায়াল করা নম্বরের ধরন অনুযায়ী স্বয়ংক্রিয়ভাবে SIP, SIM 1 বা SIM 2 নির্বাচন করে। উপর থেকে নিচে নিয়মগুলো যাচাই হয়।"
                            ),
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                if (rules.isEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 44.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AltRoute, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                            }
                            Text(lx("No routing rules yet", "এখনো কোনো নিয়ম যোগ করা হয়নি"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                            Text(
                                lx("Tap + Add rule to route office extensions to SIP or local numbers to SIM.", "অফিস এক্সটেনশন SIP-এ বা লোকাল নম্বর SIM-এ অটো পাঠাতে + নিয়ম যোগ করুন।"),
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
                items(rules, key = { it.id }) { rule ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(if (rule.route == "SIP") Icons.Filled.Cloud else Icons.Filled.SimCard, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(rule.pattern, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${lx("Calls route via", "কল যাবে")} ${rule.route}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = {
                                RoutingRuleStore.delete(context, rule.id)
                                rules = RoutingRuleStore.all(context)
                            }) {
                                Icon(Icons.Filled.Delete, lx("Delete", "মুছুন"), tint = Color(0xFFDC3F45), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { showAdd = true },
            icon = { Icon(Icons.Filled.Add, null) },
            text = { Text(lx("Add rule", "নিয়ম যোগ")) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(18.dp)
        )
    }
}

/* ---------- 3. QR Code Viewer & Share Dialog ---------- */
@Composable
fun QrShowDialog(title: String, subtitle: String, payload: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val bitmap = remember(payload) { QrTools.encodeQrBitmap(payload, 560) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.QrCode2, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                if (bitmap != null) {
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, tonalElevation = 2.dp) {
                        Image(bitmap.asImageBitmap(), title, modifier = Modifier.size(220.dp).padding(12.dp))
                    }
                } else {
                    Text(lx("Unable to generate QR code", "QR কোড তৈরি করা যায়নি"), color = Color(0xFFDC3F45))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (bitmap != null) {
                    try {
                        val file = File(context.filesDir, "callerx_qr.png")
                        file.outputStream().use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_TEXT, title)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(share, lx("Share QR Code", "QR কোড শেয়ার")))
                    } catch (_: Exception) {
                        Toast.makeText(context, lx("Could not share QR", "শেয়ার করা যায়নি"), Toast.LENGTH_SHORT).show()
                    }
                }
            }) {
                Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(lx("Share QR", "শেয়ার"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lx("Close", "বন্ধ")) } }
    )
}

/* ---------- 4. QR Scanner Dialog (Camera Snapshot, Gallery Image, or Paste) ---------- */
@Composable
fun QrScannerDialog(onResult: (QrParseResult) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var manualText by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf("") }

    fun processRaw(raw: String?) {
        if (raw.isNullOrBlank()) {
            statusMsg = lx("No QR code detected. Try a clearer picture or paste the text.", "কোনো QR কোড পাওয়া যায়নি। স্পষ্ট ছবি দিন বা টেক্সট পেস্ট করুন।")
            return
        }
        val parsed = QrTools.parsePayload(raw)
        if (parsed != null) onResult(parsed)
        else statusMsg = lx("Unrecognized QR content: $raw", "অচেনা QR তথ্য: $raw")
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) processRaw(QrTools.decodeFromBitmap(bmp))
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) cameraLauncher.launch(null)
        else statusMsg = lx("Camera permission denied. Choose a QR image from gallery instead.", "ক্যামেরা অনুমতি দেওয়া হয়নি। গ্যালারি থেকে ছবি বাছাই করুন।")
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) processRaw(QrTools.decodeFromUri(context, uri))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.QrCodeScanner, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(lx("Scan QR Code", "QR কোড স্ক্যান")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    lx(
                        "Scan a CallerX SIP account QR, vCard contact QR, or tel:/sip: link.",
                        "CallerX SIP অ্যাকাউন্ট QR, কন্টাক্ট vCard বা tel:/sip: QR স্ক্যান করুন।"
                    ),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                cameraLauncher.launch(null)
                            } else {
                                camPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lx("Camera", "ক্যামেরা"), fontSize = 12.5.sp)
                    }
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Image, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(lx("Gallery", "গ্যালারি"), fontSize = 12.5.sp)
                    }
                }
                OutlinedTextField(
                    value = manualText,
                    onValueChange = { manualText = it },
                    label = { Text(lx("Or paste QR / SIP URI", "অথবা QR / SIP লিংক পেস্ট করুন")) },
                    leadingIcon = { Icon(Icons.Filled.Link, null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                if (statusMsg.isNotBlank()) {
                    Text(statusMsg, fontSize = 11.5.sp, color = Color(0xFFDC3F45))
                }
            }
        },
        confirmButton = {
            TextButton(enabled = manualText.isNotBlank(), onClick = { processRaw(manualText) }) {
                Icon(Icons.Filled.FileDownload, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(lx("Import", "ইম্পোর্ট"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lx("Close", "বন্ধ")) } }
    )
}

/* ---------- 5. Call Notes Dialog ---------- */
@Composable
fun CallNoteDialog(number: String, name: String, onDismiss: () -> Unit, onChanged: () -> Unit = {}) {
    val context = LocalContext.current
    var notes by remember(number) { mutableStateOf(CallNotesStore.forNumber(context, number)) }
    var draft by remember { mutableStateOf("") }
    val fmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.EditNote, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(lx("Call notes · ${name.ifBlank { number }}", "কল নোট · ${name.ifBlank { number }}"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(300) },
                    placeholder = { Text(lx("Write a quick note about this call…", "এই কল সম্পর্কে নোট লিখুন…")) },
                    leadingIcon = { Icon(Icons.Filled.Notes, null, modifier = Modifier.size(18.dp)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    enabled = draft.isNotBlank(),
                    onClick = {
                        CallNotesStore.add(context, number, name, draft)
                        draft = ""
                        notes = CallNotesStore.forNumber(context, number)
                        onChanged()
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(lx("Save note", "নোট সেভ"), fontSize = 12.5.sp)
                }
                if (notes.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        notes.forEach { n ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(n.text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text(fmt.format(Date(n.ts)), fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(
                                        onClick = {
                                            CallNotesStore.delete(context, n.id)
                                            notes = CallNotesStore.forNumber(context, number)
                                            onChanged()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Filled.Close, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(lx("Done", "সম্পন্ন")) } }
    )
}

/* ---------- 6. Callback Reminder Picker Dialog ---------- */
@Composable
fun ReminderPickerDialog(number: String, name: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var note by remember { mutableStateOf("") }
    var customMins by remember { mutableStateOf("30") }
    var existing by remember(number) { mutableStateOf(ReminderStore.forNumber(context, number)) }
    val fmt = remember { SimpleDateFormat("EEE, h:mm a", Locale.getDefault()) }

    fun scheduleAt(ms: Long) {
        ReminderStore.schedule(context, number, name, note, ms)
        existing = ReminderStore.forNumber(context, number)
        Toast.makeText(context, lx("Reminder set for ${fmt.format(Date(ms))}", "রিমাইন্ডার সেট হয়েছে: ${fmt.format(Date(ms))}"), Toast.LENGTH_SHORT).show()
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(lx("Callback reminder", "কল ব্যাক রিমাইন্ডার")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${name.ifBlank { number }} ($number)", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    singleLine = true,
                    label = { Text(lx("Optional note", "ঐচ্ছিক নোট")) },
                    leadingIcon = { Icon(Icons.Filled.EditNote, null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(14.dp)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { scheduleAt(System.currentTimeMillis() + 15 * 60_000L) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Timer, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(lx("15 min", "১৫ মিনিট"), fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { scheduleAt(System.currentTimeMillis() + 60 * 60_000L) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(lx("1 hour", "১ ঘণ্টা"), fontSize = 12.sp)
                    }
                }
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, 1)
                            set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
                        }
                        scheduleAt(cal.timeInMillis)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.WbSunny, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(lx("Tomorrow 9:00 AM", "আগামীকাল সকাল ৯টা"), fontSize = 12.5.sp)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customMins,
                        onValueChange = { customMins = it.filter { c -> c.isDigit() }.take(4) },
                        singleLine = true,
                        label = { Text(lx("Minutes", "মিনিট")) },
                        leadingIcon = { Icon(Icons.Filled.HourglassEmpty, null, modifier = Modifier.size(18.dp)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        enabled = (customMins.toLongOrNull() ?: 0L) > 0L,
                        onClick = {
                            val m = (customMins.toLongOrNull() ?: 30L).coerceAtLeast(1L)
                            scheduleAt(System.currentTimeMillis() + m * 60_000L)
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.AlarmAdd, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(lx("Set", "সেট"))
                    }
                }
                if (existing.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    existing.forEach { r ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                fmt.format(Date(r.triggerAtMs)),
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f).padding(start = 8.dp)
                            )
                            TextButton(onClick = {
                                ReminderStore.cancel(context, r.id)
                                existing = ReminderStore.forNumber(context, number)
                            }) { Text(lx("Cancel", "বাতিল"), color = Color(0xFFDC3F45), fontSize = 11.5.sp) }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(lx("Close", "বন্ধ")) } }
    )
}

/* ---------- 7. Reject Incoming Call with Quick SMS Sheet ---------- */
@Composable
fun QuickSmsReplyDialog(number: String, name: String, onSendAndDecline: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val templates = remember(CallerXLang.bangla) { QuickSmsStore.all(context) }
    var custom by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Quickreply, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(lx("Reject with message", "মেসেজ দিয়ে কল কাটুন")) },
        text = {
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${lx("Send SMS to", "মেসেজ পাঠান")} ${name.ifBlank { number }}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                templates.forEach { msg ->
                    Surface(
                        onClick = { onSendAndDecline(msg) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.Message, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(msg, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                OutlinedTextField(
                    value = custom,
                    onValueChange = { custom = it.take(160) },
                    label = { Text(lx("Write custom reply…", "নিজের মতো লিখুন…")) },
                    leadingIcon = { Icon(Icons.Filled.Edit, null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = custom.isNotBlank(),
                onClick = {
                    val txt = custom.trim()
                    QuickSmsStore.addCustom(context, txt)
                    onSendAndDecline(txt)
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(lx("Send & Decline", "পাঠিয়ে কল কাটুন"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lx("Cancel", "বাতিল")) } }
    )
}

/* ---------- 8. SIP Audio Codec Priority & Bandwidth Dialog ---------- */
@Composable
fun CodecPriorityDialog(onApply: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var codecs by remember { mutableStateOf(SipCodecConfig.order(context)) }
    var lowBw by remember { mutableStateOf(SipCodecConfig.isLowBandwidth(context)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Tune, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(lx("Audio Codecs & Bandwidth", "অডিও কোডেক ও ব্যান্ডউইথ")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    lx("Move preferred codecs up. Opus gives best HD clarity on mobile networks.", "পছন্দের কোডেক উপরে নিন। মোবাইল নেটওয়ার্কে Opus সবচেয়ে ভালো মান দেয়।"),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                codecs.forEachIndexed { idx, codec ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.GraphicEq, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("${idx + 1}. $codec", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            IconButton(
                                enabled = idx > 0,
                                onClick = {
                                    val m = codecs.toMutableList()
                                    val tmp = m[idx - 1]; m[idx - 1] = m[idx]; m[idx] = tmp
                                    codecs = m
                                },
                                modifier = Modifier.size(32.dp)
                            ) { Icon(Icons.Filled.KeyboardArrowUp, null, modifier = Modifier.size(18.dp)) }
                            IconButton(
                                enabled = idx < codecs.lastIndex,
                                onClick = {
                                    val m = codecs.toMutableList()
                                    val tmp = m[idx + 1]; m[idx + 1] = m[idx]; m[idx] = tmp
                                    codecs = m
                                },
                                modifier = Modifier.size(32.dp)
                            ) { Icon(Icons.Filled.KeyboardArrowDown, null, modifier = Modifier.size(18.dp)) }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Speed, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(lx("Low-bandwidth mode", "লো-ব্যান্ডউইথ মোড"), fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        Text(lx("Cap audio bitrate for weak 2G/3G links", "দুর্বল নেটওয়ার্কে ডেটা সাশ্রয় করে"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = lowBw, onCheckedChange = { lowBw = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                SipCodecConfig.saveOrder(context, codecs)
                SipCodecConfig.setLowBandwidth(context, lowBw)
                onApply()
                onDismiss()
            }) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(lx("Apply", "প্রয়োগ করুন"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lx("Cancel", "বাতিল")) } }
    )
}

/* ---------- 9. Monthly Minute Budget & Rate Dialog ---------- */
@Composable
fun BudgetSettingsDialog(initial: BudgetConfig, onSave: (BudgetConfig) -> Unit, onDismiss: () -> Unit) {
    var sipLimit by remember { mutableStateOf(if (initial.sipLimitMin > 0) initial.sipLimitMin.toString() else "") }
    var simLimit by remember { mutableStateOf(if (initial.simLimitMin > 0) initial.simLimitMin.toString() else "") }
    var sipRate by remember { mutableStateOf(if (initial.sipRatePerMin > 0.0) initial.sipRatePerMin.toString() else "") }
    var simRate by remember { mutableStateOf(if (initial.simRatePerMin > 0.0) initial.simRatePerMin.toString() else "") }
    var currency by remember { mutableStateOf(initial.currency) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.AccountBalanceWallet, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(lx("Monthly Budget & Call Rates", "মাসিক মিনিট বাজেট ও খরচ")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sipLimit,
                    onValueChange = { sipLimit = it.filter { c -> c.isDigit() }.take(5) },
                    singleLine = true,
                    label = { Text(lx("SIP monthly limit (minutes, 0 = off)", "SIP মাসিক সীমা (মিনিট)")) },
                    leadingIcon = { Icon(Icons.Filled.Cloud, null, modifier = Modifier.size(18.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = simLimit,
                    onValueChange = { simLimit = it.filter { c -> c.isDigit() }.take(5) },
                    singleLine = true,
                    label = { Text(lx("SIM monthly limit (minutes, 0 = off)", "SIM মাসিক সীমা (মিনিট)")) },
                    leadingIcon = { Icon(Icons.Filled.SimCard, null, modifier = Modifier.size(18.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sipRate,
                        onValueChange = { sipRate = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                        singleLine = true,
                        label = { Text(lx("SIP /min", "SIP /মি.")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = simRate,
                        onValueChange = { simRate = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                        singleLine = true,
                        label = { Text(lx("SIM /min", "SIM /মি.")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it.take(4) },
                    singleLine = true,
                    label = { Text(lx("Currency symbol (৳ / $)", "মুদ্রা প্রতীক (৳ / $)")) },
                    leadingIcon = { Icon(Icons.Filled.AttachMoney, null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    BudgetConfig(
                        sipLimitMin = sipLimit.toIntOrNull() ?: 0,
                        simLimitMin = simLimit.toIntOrNull() ?: 0,
                        sipRatePerMin = sipRate.toDoubleOrNull() ?: 0.0,
                        simRatePerMin = simRate.toDoubleOrNull() ?: 0.0,
                        currency = currency.ifBlank { "৳" }
                    )
                )
            }) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(lx("Save", "সেভ"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lx("Cancel", "বাতিল")) } }
    )
}

/* ---------- 10. BLF (Office Extension Status Board) Screen ---------- */
@Composable
fun BlfBoardScreen(
    defaultDomain: String,
    pickupPrefix: String,
    onCallExt: (String, String) -> Unit,
    onPickupExt: (String) -> Unit,
    onRefreshBlf: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var items by remember { mutableStateOf(BlfStore.all(context)) }
    var showAdd by remember { mutableStateOf(false) }
    var extDraft by remember { mutableStateOf("") }
    var labelDraft by remember { mutableStateOf("") }
    var domainDraft by remember { mutableStateOf(defaultDomain) }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            icon = { Icon(Icons.Filled.Groups, null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(lx("Add Office Extension (BLF)", "অফিস এক্সটেনশন যোগ করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = extDraft,
                        onValueChange = { extDraft = it.take(32) },
                        singleLine = true,
                        label = { Text(lx("Extension or SIP user (e.g. 102)", "এক্সটেনশন (যেমন 102)")) },
                        leadingIcon = { Icon(Icons.Filled.Dialpad, null, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = labelDraft,
                        onValueChange = { labelDraft = it.take(40) },
                        singleLine = true,
                        label = { Text(lx("Colleague name / desk", "নাম বা ডেস্ক")) },
                        leadingIcon = { Icon(Icons.Filled.Person, null, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = domainDraft,
                        onValueChange = { domainDraft = it.take(64) },
                        singleLine = true,
                        label = { Text(lx("SIP domain (optional)", "SIP ডোমেইন (ঐচ্ছিক)")) },
                        leadingIcon = { Icon(Icons.Filled.Cloud, null, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = extDraft.isNotBlank(), onClick = {
                    BlfStore.add(context, extDraft, labelDraft, domainDraft)
                    items = BlfStore.all(context)
                    extDraft = ""; labelDraft = ""
                    showAdd = false
                    onRefreshBlf()
                }) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(lx("Add", "যোগ"))
                }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(lx("Cancel", "বাতিল")) } }
        )
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            ExtraTopBar(lx("Extension Status (BLF)", "অফিস এক্সটেনশন স্ট্যাটাস"), onBack) {
                IconButton(onClick = onRefreshBlf) {
                    Icon(Icons.Filled.Refresh, lx("Refresh", "রিফ্রেশ"), tint = MaterialTheme.colorScheme.primary)
                }
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            lx(
                                "Monitor office extensions via SIP presence (BLF). Tap Call to dial or Pickup ($pickupPrefix) to answer a ringing desk.",
                                "SIP প্রেজেন্সের মাধ্যমে অফিস এক্সটেনশনের লাইভ অবস্থা দেখুন। এক ট্যাপে কল বা পিকআপ ($pickupPrefix) করুন।"
                            ),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                if (items.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(vertical = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Groups, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp))
                            Text(lx("No extensions added", "কোনো এক্সটেনশন যোগ করা হয়নি"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                            Text(lx("Tap + Add extension to monitor colleagues.", "সহকর্মীদের স্ট্যাটাস দেখতে + এক্সটেনশন যোগ করুন।"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
                items(items, key = { it.id }) { item ->
                    val status = BlfStore.statuses[item.ext] ?: BlfStatus.UNKNOWN
                    val (dotColor, statusText) = when (status) {
                        BlfStatus.FREE -> Color(0xFF1EAA62) to lx("Available", "ফ্রি / অনলাইন")
                        BlfStatus.BUSY -> Color(0xFFDC3F45) to lx("Busy / On call", "ব্যস্ত / কলে আছেন")
                        BlfStatus.DND -> Color(0xFFD97706) to lx("Away / DND", "ব্যস্ত (DND)")
                        BlfStatus.OFFLINE -> Color(0xFF6B7280) to lx("Offline", "অফলাইন")
                        BlfStatus.UNKNOWN -> Color(0xFF64748B) to lx("Subscribed · waiting", "অপেক্ষমান")
                    }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp).clip(CircleShape).background(dotColor.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(13.dp).clip(CircleShape).background(dotColor))
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text("${item.label} · ${item.ext}", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(statusText, fontSize = 12.sp, color = dotColor, fontWeight = FontWeight.Medium)
                            }
                            IconButton(onClick = { onCallExt(item.ext, item.label) }) {
                                Icon(Icons.Filled.Call, lx("Call", "কল"), tint = Color(0xFF1EAA62))
                            }
                            if (pickupPrefix.isNotBlank()) {
                                IconButton(onClick = { onPickupExt("$pickupPrefix${item.ext}") }) {
                                    Icon(Icons.Filled.PhoneInTalk, lx("Pickup", "পিকআপ"), tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            IconButton(onClick = {
                                BlfStore.delete(context, item.id)
                                items = BlfStore.all(context)
                            }) {
                                Icon(Icons.Filled.Delete, lx("Delete", "মুছুন"), tint = Color(0xFFDC3F45), modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { showAdd = true },
            icon = { Icon(Icons.Filled.Add, null) },
            text = { Text(lx("Add extension", "এক্সটেনশন")) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(18.dp)
        )
    }
}

/* ---------- 11. Live SIP Log Viewer Screen ---------- */
@Composable
fun SipLogViewerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf("All") }
    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val logs = SipLogBuffer.entries
    DisposableEffect(Unit) {
        SipEngine.setVerboseLogging(true)
        onDispose { SipEngine.setVerboseLogging(false) }
    }
    val visible = remember(logs.size, logs.firstOrNull()?.ts, filter) {
        when (filter) {
            "SIP" -> logs.filter { it.domain.contains("sip", true) || it.message.contains("REGISTER", true) || it.message.contains("INVITE", true) || it.message.contains("belle-sip", true) }
            "Errors" -> logs.filter { it.level.equals("Error", true) || it.level.equals("Warning", true) }
            else -> logs
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ExtraTopBar(lx("Live SIP Logs", "লাইভ SIP লগ"), onBack) {
            IconButton(onClick = {
                val txt = visible.take(150).joinToString("\n") { "${fmt.format(Date(it.ts))} [${it.level}/${it.domain}] ${it.message}" }
                try {
                    val share = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, txt) }
                    context.startActivity(Intent.createChooser(share, lx("Share SIP Logs", "SIP লগ শেয়ার")))
                } catch (_: Exception) { }
            }) {
                Icon(Icons.Filled.Share, lx("Share", "শেয়ার"), tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { SipLogBuffer.clear() }) {
                Icon(Icons.Filled.DeleteSweep, lx("Clear", "মুছুন"), tint = Color(0xFFDC3F45))
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All" to Icons.Filled.FormatListBulleted, "SIP" to Icons.Filled.Cloud, "Errors" to Icons.Filled.ErrorOutline).forEach { (f, fIcon) ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    leadingIcon = { Icon(fIcon, null, modifier = Modifier.size(15.dp)) },
                    label = { Text(f, fontSize = 12.sp) },
                    shape = RoundedCornerShape(50)
                )
            }
        }
        if (visible.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Filled.Terminal, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                Text(lx("No log entries yet", "এখনো কোনো লগ নেই"), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(visible) { e ->
                    val lvlColor = when {
                        e.level.equals("Error", true) -> Color(0xFFDC3F45)
                        e.level.equals("Warning", true) -> Color(0xFFD97706)
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Text("${fmt.format(Date(e.ts))} · ${e.level} · ${e.domain}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = lvlColor)
                            Text(e.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

/* ---------- 12. SIP SIMPLE Chat Thread Dialog ---------- */
@Composable
fun SipChatDialog(
    initialPeer: String,
    initialName: String,
    onSendSip: (peer: String, text: String) -> Unit,
    onCallPeer: (peer: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var peer by remember { mutableStateOf(initialPeer) }
    var draft by remember { mutableStateOf("") }
    val ver = SipMessageStore.version
    val messages = remember(peer, ver) { if (peer.isBlank()) emptyList() else SipMessageStore.forPeer(context, peer) }
    val fmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Forum, null, tint = MaterialTheme.colorScheme.primary) },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (peer.isBlank()) lx("New SIP Message", "নতুন SIP মেসেজ")
                    else "${initialName.ifBlank { SipMessageStore.normalizePeer(peer) }}",
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (peer.isNotBlank()) {
                    IconButton(onClick = { onDismiss(); onCallPeer(peer) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Call, lx("Call", "কল"), tint = Color(0xFF1EAA62), modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
        text = {
            Column(Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (initialPeer.isBlank()) {
                    OutlinedTextField(
                        value = peer,
                        onValueChange = { peer = it.trim() },
                        singleLine = true,
                        label = { Text(lx("SIP extension or sip:user@domain", "SIP নম্বর বা sip:user@domain")) },
                        leadingIcon = { Icon(Icons.Filled.Cloud, null, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .heightIn(min = 120.dp, max = 230.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (messages.isEmpty()) {
                        Text(lx("Send an instant SIP MESSAGE (RFC 3428) over your registered VoIP account.", "আপনার SIP অ্যাকাউন্ট দিয়ে সরাসরি ফ্রি SIP মেসেজ পাঠান।"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    messages.forEach { m ->
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = if (m.outgoing) Alignment.End else Alignment.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (m.outgoing) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Column(Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
                                    Text(m.text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${fmt.format(Date(m.ts))} · ${m.status}", fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it.take(500) },
                        placeholder = { Text(lx("Type SIP message…", "মেসেজ লিখুন…")) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    FilledIconButton(
                        enabled = peer.isNotBlank() && draft.isNotBlank(),
                        onClick = {
                            val txt = draft.trim()
                            draft = ""
                            onSendSip(peer, txt)
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, lx("Send", "পাঠান"), modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(lx("Close", "বন্ধ")) } }
    )
}

/* ---------- 13. Per-Contact Custom Ringtone & Call Screen Color Dialog ---------- */
@Composable
fun ContactStyleDialog(
    number: String,
    name: String,
    onPickRingtone: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedColor by remember(number) { mutableStateOf(ContactStyleStore.contactCallColor(context, number)) }
    val ringLabel = ContactStyleStore.contactRingtoneLabel(context, number)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Palette, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(lx("Call Style · ${name.ifBlank { number }}", "কল স্টাইল · ${name.ifBlank { number }}"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    onClick = onPickRingtone,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(lx("Custom ringtone", "আলাদা রিংটোন"), fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            Text(ringLabel.ifBlank { lx("Using default ringtone", "ডিফল্ট রিংটোন চলছে") }, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.ChevronRight, null, modifier = Modifier.size(18.dp))
                    }
                }
                if (ringLabel.isNotBlank()) {
                    TextButton(onClick = {
                        ContactStyleStore.setContactRingtone(context, number, "", "")
                        onDismiss()
                    }) {
                        Icon(Icons.Filled.Clear, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(lx("Reset to default ringtone", "ডিফল্ট রিংটোন ফেরান"), fontSize = 12.sp)
                    }
                }
                Text(lx("Caller screen accent color", "কল স্ক্রিন রঙ"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                selectedColor = 0L
                                ContactStyleStore.setContactCallColor(context, number, 0L)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedColor == 0L) Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                        else Icon(Icons.Filled.FormatColorReset, null, modifier = Modifier.size(15.dp))
                    }
                    ContactStyleStore.presetColors.forEach { hex ->
                        Box(
                            Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .clickable {
                                    selectedColor = hex
                                    ContactStyleStore.setContactCallColor(context, number, hex)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == hex) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(lx("Done", "সম্পন্ন")) } }
    )
}

/* ---------- 14. Voice Clarity / Noise Cancellation Profile Dialog ---------- */
@Composable
fun VoiceProfileDialog(onApply: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var profile by remember { mutableStateOf(VoiceProfileConfig.current(context)) }
    var echo by remember { mutableStateOf(VoiceProfileConfig.echoCancelEnabled(context)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.RecordVoiceOver, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(lx("Voice Clarity & Noise Control", "ভয়েস ক্লিয়ারিটি ও নয়েজ কন্ট্রোল")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(VoiceProfileConfig.NOISE_CLEAR, lx("Noise Clear (Recommended)", "নয়েজ ক্লিয়ার (সুপারিশকৃত)"), lx("Echo cancellation + adaptive clarity for outdoor calls", "বাইরের শব্দ কমিয়ে স্পষ্ট কথা")),
                    Triple(VoiceProfileConfig.STANDARD, lx("Standard Studio", "স্ট্যান্ডার্ড স্টুডিও"), lx("Full-band audio for quiet indoor Wi-Fi", "শান্ত ঘরে হাই-কোয়ালিটি অডিও")),
                    Triple(VoiceProfileConfig.LOW_DATA, lx("Low-Data / Weak 3G", "লো-ডেটা / দুর্বল নেটওয়ার্ক"), lx("Caps bitrate to prevent choppy audio", "দুর্বল সিগন্যালে কল কাটা রোধ করে"))
                ).forEach { (id, title, sub) ->
                    val chosen = profile == id
                    Surface(
                        onClick = { profile = id },
                        shape = RoundedCornerShape(14.dp),
                        color = if (chosen) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = chosen, onClick = { profile = id })
                            Column(Modifier.padding(start = 4.dp)) {
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(sub, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.GraphicEq, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(lx("Hardware echo cancellation", "ইকো ক্যান্সেলেশন"), fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        Text(lx("Removes speaker echo during calls", "কলের সময় প্রতিধ্বনি দূর করে"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = echo, onCheckedChange = { echo = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                VoiceProfileConfig.set(context, profile)
                VoiceProfileConfig.setEchoCancel(context, echo)
                onApply()
                onDismiss()
            }) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(lx("Apply", "প্রয়োগ করুন"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(lx("Cancel", "বাতিল")) } }
    )
}

/* ---------- 15. Headless SIP Balance Fetcher & In-App Web Portal ---------- */
private fun buildPortalProbeScript(user: String, pass: String, autoLogin: Boolean): String {
    val uQ = JSONObject.quote(user)
    val pQ = JSONObject.quote(pass)
    return """
        (function() {
            try {
                if (!window.__cxHooked) {
                    window.__cxHooked = true;
                    window.__cxProbeCount = 0;
                    var shouldForwardJson = function(url, txt) {
                        if (!txt || txt.length > 65536) return false;
                        var t = txt.trim();
                        if (t[0] !== '{' && t[0] !== '[') return false;
                        var u = (url || '').toLowerCase();
                        if (/payment|recharge|cdr|history|invoice|transaction/.test(u) && !/balance/i.test(t)) return false;
                        return true;
                    };
                    var origFetch = window.fetch;
                    if (origFetch) {
                        window.fetch = function(input) {
                            var reqUrl = (typeof input === 'string') ? input : (input && input.url) ? input.url : '';
                            return origFetch.apply(this, arguments).then(function(resp) {
                                try {
                                    resp.clone().text().then(function(txt) {
                                        if (shouldForwardJson(reqUrl, txt)) {
                                            if (window.CallerXBridge) window.CallerXBridge.onJsonPayload(txt);
                                        }
                                    }).catch(function(){});
                                } catch(e){}
                                return resp;
                            });
                        };
                    }
                    var origOpen = XMLHttpRequest.prototype.open;
                    XMLHttpRequest.prototype.open = function(method, url) {
                        this.__cxUrl = url || '';
                        return origOpen.apply(this, arguments);
                    };
                    var origSend = XMLHttpRequest.prototype.send;
                    XMLHttpRequest.prototype.send = function() {
                        this.addEventListener('load', function() {
                            try {
                                var txt = this.responseText;
                                if (shouldForwardJson(this.__cxUrl, txt)) {
                                    if (window.CallerXBridge) window.CallerXBridge.onJsonPayload(txt);
                                }
                            } catch(e){}
                        });
                        return origSend.apply(this, arguments);
                    };
                }
                window.__cxProbeCount = (window.__cxProbeCount || 0) + 1;
                var uVal = $uQ;
                var pVal = $pQ;
                var pwdEl = document.querySelector('input[type="password"]');
                var isVisible = function(el) {
                    if (!el) return false;
                    var r = el.getBoundingClientRect();
                    return r.width > 0 && r.height > 0;
                };
                var hasPwd = isVisible(pwdEl);
                if ($autoLogin && hasPwd && !window.__cxLoginTried && uVal && pVal) {
                    var usrEl = document.querySelector('input[autocomplete="username"], input[name*="user" i], input[id*="user" i], input[placeholder*="user" i], input[type="email"], input[type="text"]');
                    if (usrEl && isVisible(usrEl)) {
                        window.__cxLoginTried = true;
                        var setVal = function(el, val) {
                            var proto = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value');
                            if (proto && proto.set) proto.set.call(el, val); else el.value = val;
                            el.dispatchEvent(new Event('input', { bubbles: true }));
                            el.dispatchEvent(new Event('change', { bubbles: true }));
                        };
                        setVal(usrEl, uVal);
                        setVal(pwdEl, pVal);
                        setTimeout(function() {
                            var btn = document.querySelector('button[type="submit"], input[type="submit"]');
                            if (!btn) {
                                var btns = Array.prototype.slice.call(document.querySelectorAll('button, a[role="button"]'));
                                btn = btns.find(function(b) { return /sign\s*in|log\s*in|submit|login/i.test(b.innerText || b.textContent || ''); });
                            }
                            if (btn) btn.click();
                            else if (pwdEl.form) pwdEl.form.submit();
                        }, 250);
                    }
                }
                var extraParts = [];
                try {
                    var nodes = document.querySelectorAll('nav, aside, header, .sidebar, [class*="balance" i], [id*="balance" i], [class*="wallet" i]');
                    for (var i = 0; i < nodes.length && i < 20; i++) {
                        var tc = (nodes[i].textContent || '').replace(/\s+/g, ' ').trim();
                        if (tc && tc.length < 400) extraParts.push(tc);
                    }
                } catch(e){}
                var bodyTxt = (document.body && document.body.innerText) ? document.body.innerText : '';
                var combined = (extraParts.length ? (extraParts.join('\n') + '\n') : '') + bodyTxt;
                if (window.CallerXBridge) {
                    window.CallerXBridge.onTextSnapshot(combined.slice(0, 14000), hasPwd);
                }
                if (!hasPwd && window.__cxProbeCount >= 3 && !window.__cxTriedDash) {
                    window.__cxTriedDash = true;
                    /* v1.5.116 — any server-rendered portal whose dashboard lives on a separate
                       page (PaceVoice / Royal Green) is navigated to straight away, so the probe
                       reads the real dashboard instead of a login/error page. SPA-style portals
                       (AmarIP) keep their hash jump. */
                    var links = Array.prototype.slice.call(document.querySelectorAll('a, button'));
                    var dash = links.find(function(el) { return /^\s*(dashboard|my\s*account)\s*$/i.test(el.textContent || ''); });
                    if (dash) { dash.click(); }
                    else if (/amarip\.net/i.test(location.hostname) && location.hash !== '#dashboard' && location.hash !== '#/dashboard') {
                        location.hash = '#dashboard';
                    } else if (/pacevoice\.net/i.test(location.hostname)) {
                        var parts = location.pathname.split('/').filter(Boolean);
                        var last = parts.length ? parts[parts.length - 1] : '';
                        if (!/^(dashboard|index|login|index\.html|dashboard\.html)$/i.test(last)) {
                            location.href = '/dashboard/index';
                        }
                    }
                }
            } catch(e) {}
        })();
    """.trimIndent()
}

/** Remembers the last balance reading from the portal probe so it can be confirmed twice. */
private class BalanceReading {
    var value: String? = null
    var count: Int = 0
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SipBalanceBackgroundWorker(
    request: BalanceFetchRequest?,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    if (request == null) return

    var useWebView by remember(request.requestId) { mutableStateOf(false) }

    LaunchedEffect(request.requestId) {
        SipPortalStore.setLoading(request.accountKey, true)
        val effectiveUser = request.config.portalUser.ifBlank { request.sipUser }
        val effectivePass = request.config.portalPass.ifBlank { request.sipPass }
        if (request.config.balanceApiUrl.isNotBlank()) {
            val (bal, err) = withContext(Dispatchers.IO) {
                SipPortalStore.fetchDirectApi(request.config.balanceApiUrl, effectiveUser, effectivePass, request.config.currencyHint)
            }
            if (!bal.isNullOrBlank()) {
                SipPortalStore.saveBalance(
                    context,
                    request.accountKey,
                    SipBalanceInfo(balanceText = bal, updatedAt = System.currentTimeMillis(), status = "ok")
                )
                onFinished()
                return@LaunchedEffect
            } else if (request.config.portalUrl.isBlank()) {
                val prev = SipPortalStore.getBalance(context, request.accountKey)
                SipPortalStore.saveBalance(
                    context,
                    request.accountKey,
                    prev.copy(status = "error", errorNote = err)
                )
                onFinished()
                return@LaunchedEffect
            }
        }
        if (request.config.portalUrl.isNotBlank()) {
            useWebView = true
        } else {
            onFinished()
        }
    }

    if (useWebView) {
        val mainHandler = remember { Handler(Looper.getMainLooper()) }
        var webViewRef by remember(request.requestId) { mutableStateOf<WebView?>(null) }
        var finished by remember(request.requestId) { mutableStateOf(false) }
        val effectiveUser = remember(request.requestId) { request.config.portalUser.ifBlank { request.sipUser } }
        val effectivePass = remember(request.requestId) { request.config.portalPass.ifBlank { request.sipPass } }
        val portalUrl = remember(request.requestId) { normalizePortalUrl(request.config.portalUrl) }
        /* The portal is polled every ~1.1 s while it renders. A single reading is not trustworthy:
           a half-drawn page can show a call charge or an adjustment ("-30.00") instead of the
           wallet figure. A value is therefore only accepted once two consecutive readings agree
           (three when it is negative), and the previous good balance is kept otherwise. */
        val confirm = remember(request.requestId) { BalanceReading() }

        fun completeWith(bal: String?, err: String = "") {
            if (finished) return
            finished = true
            mainHandler.removeCallbacksAndMessages(null)
            if (!bal.isNullOrBlank()) {
                SipPortalStore.saveBalance(
                    context,
                    request.accountKey,
                    SipBalanceInfo(balanceText = bal, updatedAt = System.currentTimeMillis(), status = "ok")
                )
            } else {
                val prev = SipPortalStore.getBalance(context, request.accountKey)
                SipPortalStore.saveBalance(
                    context,
                    request.accountKey,
                    prev.copy(status = "error", errorNote = err.ifBlank { lx("Could not read balance · tap Open Portal", "ব্যালেন্স পড়া যায়নি · পোর্টাল খুলুন") })
                )
            }
            onFinished()
        }

        fun considerText(parsed: String?) {
            if (finished || parsed.isNullOrBlank()) return
            /* A normal (non-negative) reading is taken immediately, like before, so the chip keeps
               updating live. A negative one could be a charge row, so it must be seen three times
               in a row before it is allowed to replace what we know. */
            if (!Regex("-\\s*\\d").containsMatchIn(parsed)) {
                mainHandler.post { completeWith(parsed) }
                return
            }
            if (confirm.value == parsed) confirm.count += 1 else { confirm.value = parsed; confirm.count = 1 }
            if (confirm.count >= 3) mainHandler.post { completeWith(parsed) }
        }

        DisposableEffect(request.requestId) {
            val timeoutRunnable = Runnable {
                val seen = confirm.value
                if (!seen.isNullOrBlank() && confirm.count >= 2) {
                    completeWith(seen)
                } else {
                    completeWith(null, lx("Timed out reading balance · open portal once to sign in", "সময় শেষ · একবার পোর্টাল খুলে লগইন করুন"))
                }
            }
            /* v1.5.117 — the PaceVoice / Royal Green portal is server-rendered and forces a fresh
               login on every visit (no session history), so the fetch is given a bigger budget
               before it is declared a timeout; amarip-style portals keep the 20 s budget. */
            val fetchTimeoutMs = if (portalUrl.contains("pacevoice.net", ignoreCase = true)) 40_000L else 20_000L
            mainHandler.postDelayed(timeoutRunnable, fetchTimeoutMs)
            onDispose {
                finished = true
                mainHandler.removeCallbacksAndMessages(null)
                val wv = webViewRef
                webViewRef = null
                if (wv != null) {
                    mainHandler.post {
                        try {
                            wv.stopLoading()
                            wv.removeJavascriptInterface("CallerXBridge")
                            (wv.parent as? android.view.ViewGroup)?.removeView(wv)
                            wv.destroy()
                        } catch (_: Throwable) { }
                    }
                }
            }
        }

        Box(Modifier.size(1.dp).alpha(0f)) {
            AndroidView(
                factory = { ctx ->
                    try {
                        WebView(ctx).apply {
                            webViewRef = this
                            try {
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                            } catch (_: Throwable) { }
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadsImagesAutomatically = false
                            settings.blockNetworkImage = true
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                            val bridge = object {
                                @JavascriptInterface
                                fun onJsonPayload(json: String) {
                                    if (finished) return
                                    val parsed = extractBalanceFromJson(json, request.config.currencyHint)
                                    if (!parsed.isNullOrBlank()) {
                                        mainHandler.post { completeWith(parsed) }
                                    }
                                }

                                @JavascriptInterface
                                fun onTextSnapshot(text: String, hasPasswordInput: Boolean) {
                                    if (finished) return
                                    if (!hasPasswordInput) {
                                        considerText(extractBalanceFromText(text, request.config.currencyHint))
                                    } else {
                                        val low = text.lowercase(Locale.US)
                                        if (low.contains("invalid username") || low.contains("invalid password") ||
                                            low.contains("incorrect password") || low.contains("wrong password") ||
                                            low.contains("authentication failed") || low.contains("invalid credentials")
                                        ) {
                                            mainHandler.post {
                                                completeWith(null, lx("Invalid portal username or password", "পোর্টালের ইউজারনেম বা পাসওয়ার্ড ভুল"))
                                            }
                                        }
                                    }
                                }
                            }
                            addJavascriptInterface(bridge, "CallerXBridge")

                            fun scheduleProbe(delayMs: Long) {
                                mainHandler.postDelayed({
                                    if (finished) return@postDelayed
                                    try {
                                        evaluateJavascript(buildPortalProbeScript(effectiveUser, effectivePass, true), null)
                                        scheduleProbe(1100L)
                                    } catch (_: Throwable) { }
                                }, delayMs)
                            }

                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    if (!finished) {
                                        try { view?.evaluateJavascript(buildPortalProbeScript(effectiveUser, effectivePass, true), null) } catch (_: Throwable) { }
                                    }
                                }
                            }
                            val startFetch = {
                                if (!finished) {
                                    scheduleProbe(900L)
                                    try { loadUrl(portalUrl) } catch (_: Throwable) { }
                                }
                            }
                            val needSessionReset = SipPortalStore.activeWebAccountKey != request.accountKey
                            SipPortalStore.activeWebAccountKey = request.accountKey
                            if (needSessionReset) {
                                try { clearCache(true); clearFormData(); clearHistory() } catch (_: Throwable) { }
                                try { WebStorage.getInstance().deleteAllData() } catch (_: Throwable) { }
                                try {
                                    val cm = CookieManager.getInstance()
                                    cm.removeAllCookies {
                                        try { cm.flush() } catch (_: Throwable) { }
                                        mainHandler.post { startFetch() }
                                    }
                                } catch (_: Throwable) {
                                    startFetch()
                                }
                            } else {
                                startFetch()
                            }
                        }
                    } catch (t: Throwable) {
                        mainHandler.post {
                            completeWith(null, t.message ?: lx("WebView unavailable on this device", "এই ডিভাইসে WebView পাওয়া যায়নি"))
                        }
                        android.view.View(ctx)
                    }
                },
                modifier = Modifier.size(1.dp)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SipPortalWebDialog(
    accountKey: String,
    config: SipPortalConfig,
    sipUser: String,
    sipPass: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val effectiveUser = config.portalUser.ifBlank { sipUser }
    val effectivePass = config.portalPass.ifBlank { sipPass }
    val portalUrl = normalizePortalUrl(config.portalUrl)
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var loading by remember { mutableStateOf(true) }
    /* v1.5.117 — generation counter that cancels stale probes when a newer page finishes. */
    val pollGen = remember(accountKey) { java.util.concurrent.atomic.AtomicInteger(0) }
    val balVer = SipPortalStore.version
    val balInfo = remember(accountKey, balVer) { SipPortalStore.getBalance(context, accountKey) }

    /* v1.5.117 — pacevoice.net forces a fresh login on every visit (no portal history), so the
       dialog keeps polling the login page like the background worker does, instead of only
       probing twice. Other portals keep the original two-shot probe. */
    fun schedulePortalProbe(view: WebView?, generation: Int, step: Int = 0) {
        if (generation != pollGen.get()) return
        if (step >= 30) return                                    // ~30 s of polling, like the background worker
        try {
            view?.evaluateJavascript(buildPortalProbeScript(effectiveUser, effectivePass, step == 0), null)
        } catch (_: Throwable) { }
        mainHandler.postDelayed({ schedulePortalProbe(view, generation, step + 1) }, 1150L)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            Modifier.fillMaxSize().padding(10.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Close, lx("Close", "বন্ধ"), tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                        Text(lx("SIP Web Portal", "SIP ওয়েব পোর্টাল"), fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        Text(portalUrl, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (balInfo.balanceText.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.22f)) {
                            Text(balInfo.balanceText, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = { webViewRef?.reload() }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Refresh, lx("Reload", "রিলোড"), tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                DisposableEffect(Unit) {
                    onDispose {
                        mainHandler.removeCallbacksAndMessages(null)
                        val wv = webViewRef
                        webViewRef = null
                        if (wv != null) {
                            mainHandler.post {
                                try {
                                    wv.stopLoading()
                                    wv.removeJavascriptInterface("CallerXBridge")
                                    (wv.parent as? android.view.ViewGroup)?.removeView(wv)
                                    wv.destroy()
                                } catch (_: Throwable) { }
                            }
                        }
                    }
                }
                AndroidView(
                    factory = { ctx ->
                        try {
                            WebView(ctx).apply {
                                webViewRef = this
                                try {
                                    CookieManager.getInstance().setAcceptCookie(true)
                                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                                } catch (_: Throwable) { }
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                                val bridge = object {
                                    /* v1.5.117 — don't re-save a balance that is already known: the
                                       dialog polls every ~1.15 s and saving the same value each
                                       time would recompose the screen forever. */
                                    fun saveOnlyIfChanged(parsed: String) {
                                        val prev = SipPortalStore.getBalance(context, accountKey)
                                        if (prev.balanceText == parsed && System.currentTimeMillis() - prev.updatedAt < 60_000L) return
                                        mainHandler.post {
                                            SipPortalStore.saveBalance(
                                                context,
                                                accountKey,
                                                SipBalanceInfo(balanceText = parsed, updatedAt = System.currentTimeMillis(), status = "ok")
                                            )
                                        }
                                    }

                                    @JavascriptInterface
                                    fun onJsonPayload(json: String) {
                                        val parsed = extractBalanceFromJson(json, config.currencyHint)
                                        if (!parsed.isNullOrBlank()) saveOnlyIfChanged(parsed)
                                    }

                                    @JavascriptInterface
                                    fun onTextSnapshot(text: String, hasPasswordInput: Boolean) {
                                        if (!hasPasswordInput) {
                                            val parsed = extractBalanceFromText(text, config.currencyHint)
                                            if (!parsed.isNullOrBlank()) saveOnlyIfChanged(parsed)
                                        }
                                    }
                                }
                                addJavascriptInterface(bridge, "CallerXBridge")

                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        loading = true
                                    }
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        loading = false
                                        val host = url?.let { try { java.net.URI(it).host ?: "" } catch (_: Exception) { "" } }.orEmpty()
                                        if (host.contains("pacevoice.net", ignoreCase = true)) {
                                            val generation = pollGen.incrementAndGet()
                                            mainHandler.postDelayed({ schedulePortalProbe(view, generation, 0) }, 650L)
                                        } else {
                                            mainHandler.postDelayed({
                                                try { view?.evaluateJavascript(buildPortalProbeScript(effectiveUser, effectivePass, true), null) } catch (_: Throwable) { }
                                            }, 650L)
                                            mainHandler.postDelayed({
                                                try { view?.evaluateJavascript(buildPortalProbeScript(effectiveUser, effectivePass, false), null) } catch (_: Throwable) { }
                                            }, 2200L)
                                        }
                                    }
                                }
                                val startLoad = {
                                    try { loadUrl(portalUrl) } catch (_: Throwable) { }
                                }
                                val needSessionReset = SipPortalStore.activeWebAccountKey != accountKey
                                SipPortalStore.activeWebAccountKey = accountKey
                                if (needSessionReset) {
                                    try { clearCache(true); clearFormData(); clearHistory() } catch (_: Throwable) { }
                                    try { WebStorage.getInstance().deleteAllData() } catch (_: Throwable) { }
                                    try {
                                        val cm = CookieManager.getInstance()
                                        cm.removeAllCookies {
                                            try { cm.flush() } catch (_: Throwable) { }
                                            mainHandler.post { startLoad() }
                                        }
                                    } catch (_: Throwable) {
                                        startLoad()
                                    }
                                } else {
                                    startLoad()
                                }
                            }
                        } catch (t: Throwable) {
                            loading = false
                            android.widget.TextView(ctx).apply {
                                text = lx("Android WebView is unavailable: ${t.message ?: "error"}", "এই ডিভাইসে WebView চালু করা যায়নি")
                                setPadding(32, 32, 32, 32)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}


