package com.example.features.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassCard
import android.net.Uri
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.CircularProgressIndicator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import kotlin.math.roundToInt

private suspend fun shortenUrlOnline(rawUrl: String): Result<String> = withContext(Dispatchers.IO) {
    val normalized = rawUrl.trim().let {
        if (it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)) it
        else "https://$it"
    }
    if (!normalized.contains(".") || normalized.contains(" ")) {
        return@withContext Result.failure(IllegalArgumentException("Format URL tidak valid. Contoh: https://example.com"))
    }
    val encoded = URLEncoder.encode(normalized, "UTF-8")
    val endpoints = listOf(
        "https://is.gd/create.php?format=simple&url=$encoded",
        "https://tinyurl.com/api-create.php?url=$encoded"
    )
    var lastError: String? = null
    for (endpoint in endpoints) {
        try {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "ArcApp/1.0")
            }
            val code = conn.responseCode
            val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()
                ?.use { it.readText().trim() }
                .orEmpty()
            conn.disconnect()
            if (code in 200..299 && body.startsWith("http", ignoreCase = true)) {
                return@withContext Result.success(body)
            } else {
                lastError = body.ifBlank { "HTTP $code" }
            }
        } catch (e: Exception) {
            lastError = e.message ?: "Koneksi gagal"
        }
    }
    Result.failure(IllegalStateException(lastError ?: "Gagal membuat shortlink. Periksa koneksi internet Anda."))
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Disalin: $label", Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TextToolsTab(bottomPadding: Dp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    var text by remember { mutableStateOf("") }
    var shortlinkInput by remember { mutableStateOf("") }
    var shortlinkResult by remember { mutableStateOf("") }
    var shortlinkError by remember { mutableStateOf<String?>(null) }
    var isShortening by remember { mutableStateOf(false) }
    var qrColorArgb by remember { mutableStateOf(AndroidColor.BLACK) }
    var showQrZoomDialog by remember { mutableStateOf(false) }

    val qrColors = remember {
        listOf(
            "Hitam" to AndroidColor.BLACK,
            "Teal" to AndroidColor.parseColor("#0A7E78"),
            "Biru" to AndroidColor.parseColor("#0369A1"),
            "Ungu" to AndroidColor.parseColor("#6D28D9"),
            "Mawar" to AndroidColor.parseColor("#BE123C")
        )
    }
    val qrBitmap: Bitmap? = remember(text, qrColorArgb) {
        if (text.isBlank()) null
        else QrCodeGenerator.generateBitmap(
            content = text,
            sizePx = 768,
            foregroundArgb = qrColorArgb,
            backgroundArgb = AndroidColor.WHITE
        )
    }

    val chars = text.length
    val charsNoSpace = text.count { !it.isWhitespace() }
    val words = remember(text) { text.trim().split(Regex("\\s+")).count { it.isNotEmpty() } }
    val lines = remember(text) { if (text.isEmpty()) 0 else text.lines().size }
    val readMin = ((words / 200.0) * 60).roundToInt()

    val transforms = listOf(
        "HURUF BESAR" to { t: String -> t.uppercase() },
        "huruf kecil" to { t: String -> t.lowercase() },
        "Title Case" to { t: String -> t.lowercase().split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } } },
        "camelCase" to { t: String ->
            val parts = t.trim().split(Regex("[\\s_-]+")).filter { it.isNotEmpty() }
            parts.mapIndexed { idx, s -> if (idx == 0) s.lowercase() else s.lowercase().replaceFirstChar { it.uppercase() } }.joinToString("")
        },
        "snake_case" to { t: String -> t.trim().lowercase().replace(Regex("[\\s-]+"), "_") },
        "kebab-case" to { t: String -> t.trim().lowercase().replace(Regex("[\\s_]+"), "-") },
        "Balik Teks" to { t: String -> t.reversed() },
        "Rapikan Spasi" to { t: String -> t.trim().replace(Regex("[ \\t]+"), " ") },
        "Hapus Duplikat Baris" to { t: String -> t.lines().distinct().joinToString("\n") },
        "Base64 Encode" to { t: String -> Base64.encodeToString(t.toByteArray(), Base64.NO_WRAP) },
        "Base64 Decode" to { t: String -> runCatching { String(Base64.decode(t.trim(), Base64.DEFAULT)) }.getOrDefault(t) },
        "URL Encode" to { t: String -> runCatching { URLEncoder.encode(t, "UTF-8") }.getOrDefault(t) },
        "URL Decode" to { t: String -> runCatching { URLDecoder.decode(t, "UTF-8") }.getOrDefault(t) }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Masukkan atau tempel teks di sini...") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth().testTag("text_tool_input")
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatMini("Karakter", "$chars")
                    StatMini("Tanpa Spasi", "$charsNoSpace")
                    StatMini("Kata", "$words")
                    StatMini("Baris", "$lines")
                    StatMini("Baca", "${readMin}d")
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { if (text.isNotEmpty()) copyToClipboard(context, "Teks", text) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Salin")
                    }
                    OutlinedButton(onClick = {
                        if (text.isNotEmpty()) {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, text)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Bagikan teks"))
                        }
                    }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan")
                    }
                    OutlinedButton(onClick = { text = "" }) {
                        Text("Reset")
                    }
                }
            }
        }

        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Transformasi Cepat", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    transforms.forEach { (label, fn) ->
                        AssistChip(
                            onClick = { if (text.isNotEmpty()) text = fn(text) },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }
        }

        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("text_shortlink_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Link, contentDescription = null, tint = cs.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Shortlink & QR", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text(
                            "Pendekkan tautan panjang (is.gd / TinyURL) lalu ubah langsung ke Kode QR.",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = shortlinkInput,
                    onValueChange = {
                        shortlinkInput = it
                        shortlinkError = null
                    },
                    label = { Text("URL panjang (mis. https://contoh.com/...)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shortlink_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val target = shortlinkInput.ifBlank { text.trim() }
                            if (target.isBlank()) {
                                shortlinkError = "Masukkan URL terlebih dahulu."
                                return@Button
                            }
                            if (shortlinkInput.isBlank()) shortlinkInput = target
                            isShortening = true
                            shortlinkError = null
                            scope.launch {
                                val res = shortenUrlOnline(target)
                                isShortening = false
                                res.onSuccess { shortUrl ->
                                    shortlinkResult = shortUrl
                                    text = shortUrl
                                    Toast.makeText(context, "Shortlink & QR siap!", Toast.LENGTH_SHORT).show()
                                }.onFailure { err ->
                                    shortlinkError = err.message ?: "Gagal memendekkan tautan."
                                }
                            }
                        },
                        enabled = !isShortening,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortlink_create_btn")
                    ) {
                        if (isShortening) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = cs.onPrimary
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Memproses...")
                        } else {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pendekkan + QR")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val candidate = shortlinkInput.ifBlank { text.trim() }
                            if (candidate.isNotBlank()) {
                                text = candidate
                                Toast.makeText(context, "QR dibuat dari tautan", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("shortlink_qr_only_btn")
                    ) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("QR Saja")
                    }
                }
                if (shortlinkError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = shortlinkError!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.error
                    )
                }
                if (shortlinkResult.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(cs.primary.copy(alpha = 0.10f))
                            .border(1.dp, cs.primary.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = shortlinkResult,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = cs.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { copyToClipboard(context, "Shortlink", shortlinkResult) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Salin")
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(shortlinkResult)))
                                    }.onFailure {
                                        Toast.makeText(context, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Buka")
                            }
                        }
                    }
                }
            }
        }

        // QR Code Generator Card
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("text_qr_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = cs.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kode QR dari Teks", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text(
                            "Otomatis membuat QR siap scan dari teks, tautan, nomor, atau catatan.",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                if (qrBitmap == null) {
                    Text(
                        text = "Ketik atau tempel teks di atas untuk menampilkan kode QR secara instan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .clickable { showQrZoomDialog = true }
                                .padding(12.dp)
                                .testTag("text_qr_preview"),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Kode QR hasil konversi teks, ketuk untuk memperbesar",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Ketuk gambar QR untuk memperbesar agar lebih mudah di-scan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        qrColors.forEach { (name, colorInt) ->
                            val selected = qrColorArgb == colorInt
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { qrColorArgb = colorInt }
                                    .testTag("qr_color_${name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(colorInt))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) cs.primary else Color.White.copy(alpha = 0.7f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Warna QR $name dipilih",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val res = QrCodeGenerator.saveToGallery(context, qrBitmap)
                                    res.onSuccess { msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }.onFailure { err ->
                                        Toast.makeText(context, err.message ?: "Gagal menyimpan QR", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qr_save_btn")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Simpan PNG")
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val res = QrCodeGenerator.shareQrImage(context, qrBitmap)
                                    res.onFailure { err ->
                                        Toast.makeText(context, err.message ?: "Gagal membagikan QR", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qr_share_btn")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bagikan QR")
                        }
                    }
                }
            }
        }
    }

    if (showQrZoomDialog && qrBitmap != null) {
        AlertDialog(
            onDismissRequest = { showQrZoomDialog = false },
            title = { Text("Scan Kode QR") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(260.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Kode QR diperbesar",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = text.trim().take(120) + if (text.trim().length > 120) "…" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrZoomDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
