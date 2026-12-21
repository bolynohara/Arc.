package com.example.features.ibadah

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.notifications.AdzanAudioManager
import com.example.core.notifications.AdzanSoundOption
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import kotlinx.coroutines.launch

@Composable
fun AdzanSoundPickerDialog(
    alarmEnabled: Boolean,
    selectedKey: String,
    onAlarmEnabledChange: (Boolean) -> Unit,
    onSelectSound: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val playingKey by AdzanAudioManager.playingKey.collectAsStateWithLifecycle()
    val isLoading by AdzanAudioManager.isLoading.collectAsStateWithLifecycle()
    var downloadingKey by remember { mutableStateOf<String?>(null) }
    var cacheRefreshTick by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose { AdzanAudioManager.stop() }
    }

    val pickCustomAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = AdzanAudioManager.saveCustomAudio(context, uri)
                res.onSuccess { msg ->
                    cacheRefreshTick++
                    onSelectSound(AdzanSoundOption.CUSTOM.key)
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "Gagal menyimpan file audio", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            AdzanAudioManager.stop()
            onDismiss()
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = cs.primary)
                Text("Alarm & Suara Adzan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.primary.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Alarm Otomatis Saat Solat", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
                        Text(
                            if (alarmEnabled) "Putar suara adzan otomatis saat jadwal solat tiba" else "Hanya notifikasi biasa tanpa suara adzan",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = alarmEnabled,
                        onCheckedChange = onAlarmEnabledChange,
                        modifier = Modifier.testTag("prayer_alarm_enabled_switch")
                    )
                }

                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))

                AdzanSoundOption.entries.forEach { option ->
                    val isSelected = selectedKey == option.key
                    val isThisPlaying = playingKey == option.key
                    val isThisDownloading = downloadingKey == option.key
                    val cached = remember(cacheRefreshTick, option) {
                        AdzanAudioManager.isCached(context, option)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) cs.primary.copy(alpha = 0.12f) else Color.Transparent)
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) cs.primary.copy(alpha = 0.45f) else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                if (option == AdzanSoundOption.CUSTOM && !cached) {
                                    pickCustomAudioLauncher.launch(arrayOf("audio/*"))
                                } else {
                                    onSelectSound(option.key)
                                }
                            }
                            .padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                            .testTag("adzan_option_${option.key}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) cs.primary else cs.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (cached && option.remoteUrl != null) {
                                    LiquidGlassBadge(text = "Offline", color = IncomeEmerald)
                                }
                            }
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 2
                            )
                        }

                        if (option.remoteUrl != null && !cached) {
                            IconButton(
                                onClick = {
                                    if (downloadingKey == null) {
                                        downloadingKey = option.key
                                        scope.launch {
                                            val res = AdzanAudioManager.downloadOption(context, option)
                                            downloadingKey = null
                                            res.onSuccess {
                                                cacheRefreshTick++
                                                Toast.makeText(context, "${option.label} tersimpan offline", Toast.LENGTH_SHORT).show()
                                            }.onFailure { err ->
                                                Toast.makeText(context, err.message ?: "Gagal mengunduh adzan", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("adzan_download_${option.key}")
                            ) {
                                if (isThisDownloading) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = "Unduh ${option.label}", tint = cs.primary, modifier = Modifier.size(20.dp))
                                }
                            }
                        } else if (option.remoteUrl != null && cached) {
                            Icon(
                                Icons.Rounded.CloudDone,
                                contentDescription = "Tersimpan offline",
                                tint = IncomeEmerald,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .size(18.dp)
                            )
                        }

                        if (option != AdzanSoundOption.SILENT) {
                            IconButton(
                                onClick = {
                                    if (isThisPlaying) {
                                        AdzanAudioManager.stop()
                                    } else {
                                        AdzanAudioManager.play(
                                            context = context,
                                            option = option,
                                            isAlarm = false,
                                            onError = { msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("adzan_preview_${option.key}")
                            ) {
                                if (isThisPlaying && isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = if (isThisPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isThisPlaying) "Hentikan contoh suara" else "Putar contoh ${option.label}",
                                        tint = if (isThisPlaying) cs.error else cs.primary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                OutlinedButton(
                    onClick = { pickCustomAudioLauncher.launch(arrayOf("audio/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("adzan_pick_custom_file_btn")
                ) {
                    Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pilih File Audio Adzan dari HP")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                AdzanAudioManager.stop()
                onDismiss()
            }) {
                Text("Selesai")
            }
        }
    )
}

@Composable
fun QuranReciterPickerDialog(
    selectedKey: String,
    onSelectReciter: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val playbackState by QuranAudioPlayer.state.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = cs.primary)
                Text("Pilih Suara Qari Al-Qur'an", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Pilih qari untuk murottal per ayat dan pemutaran berurutan per surah. Ayat yang sudah diputar tersimpan otomatis untuk diputar offline.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                QuranReciter.entries.forEach { reciter ->
                    val isSelected = selectedKey == reciter.key
                    val isThisPreview = playbackState.reciterKey == reciter.key &&
                        playbackState.surahNumber == 1 &&
                        playbackState.ayahNumber == 1 &&
                        (playbackState.isPlaying || playbackState.isLoading)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) cs.primary.copy(alpha = 0.12f) else Color.Transparent)
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) cs.primary.copy(alpha = 0.45f) else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectReciter(reciter.key) }
                            .padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                            .testTag("reciter_option_${reciter.key}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) cs.primary else cs.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reciter.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = reciter.style,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { QuranAudioPlayer.playPreview(context, reciter) },
                            modifier = Modifier.testTag("reciter_preview_${reciter.key}")
                        ) {
                            if (isThisPreview && playbackState.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = if (isThisPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isThisPreview) "Hentikan contoh qari" else "Putar contoh ${reciter.displayName}",
                                    tint = if (isThisPreview) cs.error else cs.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Selesai")
            }
        }
    )
}
