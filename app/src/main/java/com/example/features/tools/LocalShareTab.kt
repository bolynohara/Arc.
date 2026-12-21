package com.example.features.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color as AndroidColor
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import kotlinx.coroutines.launch

@Composable
fun LocalShareTab(bottomPadding: Dp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme

    val server = remember(context) { LocalShareServer(context.applicationContext) }
    DisposableEffect(server) {
        onDispose { server.stop() }
    }

    val isRunning by server.isRunning.collectAsStateWithLifecycle()
    val serverUrl by server.serverUrl.collectAsStateWithLifecycle()
    val errorMsg by server.errorMessage.collectAsStateWithLifecycle()
    val outgoingFiles by server.outgoingFiles.collectAsStateWithLifecycle()
    val incomingFiles by server.incomingFiles.collectAsStateWithLifecycle()
    val statusLog by server.statusLog.collectAsStateWithLifecycle()

    val qrBitmap = remember(serverUrl) {
        if (serverUrl.isBlank()) null
        else QrCodeGenerator.generateBitmap(
            content = serverUrl,
            sizePx = 640,
            foregroundArgb = AndroidColor.BLACK,
            backgroundArgb = AndroidColor.WHITE
        )
    }

    val pickFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            server.addOutgoingUris(uris)
            Toast.makeText(context, "${uris.size} file siap dibagikan", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Server Control Card
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("local_share_hero_card"),
                tintColor = if (isRunning) IncomeEmerald.copy(alpha = 0.12f) else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background((if (isRunning) IncomeEmerald else cs.primary).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = if (isRunning) IncomeEmerald else cs.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Arc. Local Share",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                            LiquidGlassBadge(
                                text = if (isRunning) "Aktif" else "Siaga",
                                color = if (isRunning) IncomeEmerald else cs.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Kirim & terima file tanpa kabel ke Windows, macOS, iOS, iPad, Linux, atau Android via Wi-Fi / Hotspot yang sama.",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (isRunning) server.stop() else server.start()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) ExpenseRose else cs.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("local_share_toggle_btn")
                    ) {
                        Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRunning) "Hentikan Server" else "Mulai Berbagi")
                    }
                    OutlinedButton(
                        onClick = { pickFilesLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.testTag("local_share_pick_files_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pilih File")
                    }
                }

                if (errorMsg != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.error
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = statusLog,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        // Active URL + QR Code
        if (isRunning && serverUrl.isNotBlank()) {
            item {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_share_qr_card")
                ) {
                    Text(
                        text = "Buka di Browser Perangkat Tujuan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Scan QR pakai kamera iPhone/iPad/Android, atau ketik alamat berikut di Safari/Chrome pada Laptop & Mac.",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(210.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White)
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = "QR Code untuk membuka Arc Local Share di perangkat lain",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(cs.primary.copy(alpha = 0.10f))
                            .border(1.dp, cs.primary.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = serverUrl,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = cs.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Arc Share URL", serverUrl))
                                Toast.makeText(context, "Alamat disalin: $serverUrl", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("local_share_copy_url_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Salin alamat server", tint = cs.primary)
                        }
                    }
                }
            }
        }

        // Outgoing Files (HP -> Other Devices)
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "File Dibagikan (${outgoingFiles.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface
                    )
                    OutlinedButton(onClick = { pickFilesLauncher.launch(arrayOf("*/*")) }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah")
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (outgoingFiles.isEmpty()) {
                    Text(
                        text = "Belum ada file dipilih. Ketuk Tambah untuk membagikan foto, video, dokumen, APK, atau PDF ke perangkat lain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                } else {
                    outgoingFiles.forEachIndexed { idx, file ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.InsertDriveFile, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = LocalShareServer.formatBytes(file.sizeBytes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { server.removeOutgoingFile(file.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus ${file.name}", tint = cs.onSurfaceVariant)
                            }
                        }
                        if (idx < outgoingFiles.lastIndex) {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.2f))
                        }
                    }
                }
            }
        }

        // Incoming Files (Other Devices -> HP)
        if (incomingFiles.isNotEmpty()) {
            item {
                Text(
                    text = "File Diterima (${incomingFiles.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(incomingFiles, key = { it.id }) { incoming ->
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.InsertDriveFile, contentDescription = null, tint = IncomeEmerald)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = incoming.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = LocalShareServer.formatBytes(incoming.sizeBytes),
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            scope.launch {
                                val res = LocalShareServer.saveReceivedToDownloads(context, incoming)
                                res.onSuccess { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() }
                                    .onFailure { err -> Toast.makeText(context, err.message ?: "Gagal menyimpan", Toast.LENGTH_LONG).show() }
                            }
                        }) {
                            Icon(Icons.Rounded.Download, contentDescription = "Simpan ke Downloads", tint = cs.primary)
                        }
                        IconButton(onClick = {
                            scope.launch {
                                LocalShareServer.shareReceivedFile(context, incoming)
                            }
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Bagikan ${incoming.name}", tint = cs.primary)
                        }
                        IconButton(onClick = { server.removeIncomingFile(incoming.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus file diterima", tint = cs.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
