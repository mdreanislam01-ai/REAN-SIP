package com.callerx.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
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
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
private fun ExtraTopBar(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, lx("Back", "পেছনে"), tint = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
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
    val stats = remember(recents) { computeCallAnalytics(recents) }
    val primary = MaterialTheme.colorScheme.primary
    val sipColor = Color(0xFF1EAA62)
    val simColor = primary
    val missedColor = Color(0xFFDC3F45)
    val maxDay = remember(stats) { stats.days.maxOfOrNull { it.sipCalls + it.simCalls }?.coerceAtLeast(1) ?: 1 }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ExtraTopBar(lx("Call Analytics", "কল অ্যানালিটিক্স"), onBack)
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
