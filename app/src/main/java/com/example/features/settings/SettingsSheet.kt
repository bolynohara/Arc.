package com.example.features.settings

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.data.DataBackupHelper
import com.example.core.notifications.AdzanSoundOption
import com.example.core.notifications.NotificationHelper
import com.example.core.utils.DisplayRefreshRateHelper
import com.example.core.utils.PrayerTimeCalculator
import com.example.features.finance.FinanceCsvHelper
import com.example.features.ibadah.AdzanSoundPickerDialog
import com.example.features.ibadah.QuranReciter
import com.example.features.ibadah.QuranReciterPickerDialog
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.QuranFontOption
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.themeColorPresets
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    viewModel: HarmoniViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val agenda by viewModel.agenda.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val journals by viewModel.journals.collectAsStateWithLifecycle()
    val finances by viewModel.finances.collectAsStateWithLifecycle()
    val savings by viewModel.savings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var showUserNameDialog by remember { mutableStateOf(false) }
    var showThemeColorDialog by remember { mutableStateOf(false) }
    var showCustomColorDialog by remember { mutableStateOf(false) }
    var showGlassDialog by remember { mutableStateOf(false) }
    var showArabicFontDialog by remember { mutableStateOf(false) }
    var showReciterDialog by remember { mutableStateOf(false) }
    var showAdzanDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val activeFont = remember(settings.quranFontKey) {
        QuranFontOption.fromKey(settings.quranFontKey)
    }
    val activeReciter = remember(settings.quranReciterKey) {
        QuranReciter.fromKey(settings.quranReciterKey)
    }
    val activeAdzan = remember(settings.adzanSoundKey) {
        AdzanSoundOption.fromKey(settings.adzanSoundKey)
    }
    val refreshInfo = remember(context) {
        DisplayRefreshRateHelper.getDisplayRefreshInfo(context)
    }
    val totalRecords = agenda.size + tasks.size + notes.size + journals.size + finances.size + savings.size
    val city = remember(
        settings.selectedCityId,
        settings.useCustomLocation,
        settings.customVillage,
        settings.customDistrict,
        settings.customRegency,
        settings.customProvince,
        settings.customLatitude,
        settings.customLongitude,
        settings.customUtcOffset
    ) {
        PrayerTimeCalculator.resolveActiveLocation(
            cityId = settings.selectedCityId,
            useCustomLocation = settings.useCustomLocation,
            village = settings.customVillage,
            district = settings.customDistrict,
            regency = settings.customRegency,
            province = settings.customProvince,
            latitude = settings.customLatitude,
            longitude = settings.customLongitude,
            utcOffsetHours = settings.customUtcOffset
        )
    }

    val backupCount = notes.size + tasks.size + finances.size
    val backupSubtitle = "${notes.size} catatan • ${tasks.size} tugas • ${finances.size} transaksi"

    val exportAllJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = DataBackupHelper.exportAllToJson(context, uri, notes, tasks, finances)
                res.onSuccess { count ->
                    Toast.makeText(
                        context,
                        "Backup JSON tersimpan ($count data: catatan, tugas & keuangan)",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "Gagal ekspor backup JSON", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val exportAllCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = DataBackupHelper.exportAllToCsv(context, uri, notes, tasks, finances)
                res.onSuccess { count ->
                    Toast.makeText(
                        context,
                        "Backup CSV tersimpan ($count data: catatan, tugas & keuangan)",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "Gagal ekspor backup CSV", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = FinanceCsvHelper.exportToUri(context, uri, finances)
                res.onSuccess { count ->
                    Toast.makeText(context, "Berhasil ekspor $count transaksi ke CSV", Toast.LENGTH_LONG).show()
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "Gagal ekspor CSV", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = FinanceCsvHelper.importFromUri(context, uri)
                res.onSuccess { imported ->
                    if (imported.importedRecords.isNotEmpty()) {
                        viewModel.importFinanceRecords(imported.importedRecords)
                        val skipMsg = if (imported.skippedRows > 0) " (${imported.skippedRows} dilewati)" else ""
                        Toast.makeText(
                            context,
                            "Berhasil impor ${imported.importedRecords.size} transaksi$skipMsg",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(context, "Tidak ada baris transaksi valid di file CSV.", Toast.LENGTH_LONG).show()
                    }
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "Gagal impor CSV", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setNotifGlobalEnabled(true)
            viewModel.sendTestNotification()
            Toast.makeText(context, "Izin notifikasi diaktifkan", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Izin notifikasi ditolak oleh sistem", Toast.LENGTH_SHORT).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pengaturan", style = MaterialTheme.typography.headlineMedium)
                LiquidGlassBadge(text = "Offline", color = IncomeEmerald, icon = Icons.Rounded.OfflinePin)
            }

            // UMUM
            SettingsSectionLabel("UMUM")
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 4.dp) {
                SettingsRowItem(
                    icon = Icons.Rounded.Person,
                    title = "Nama Sapaan",
                    subtitle = settings.userName.ifBlank { "User" },
                    tag = "settings_username_row",
                    onClick = { showUserNameDialog = true }
                )
            }

            // TAMPILAN
            SettingsSectionLabel("TAMPILAN")
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 4.dp) {
                // Mode Tema chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(mode.label, maxLines = 1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_${mode.name.lowercase()}")
                        )
                    }
                }
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Wallpaper,
                    title = "Material You",
                    subtitle = "Ikuti warna wallpaper",
                    checked = settings.dynamicColor,
                    tag = "settings_dynamic_color_switch",
                    onCheckedChange = { viewModel.setDynamicColor(it) }
                )
                SettingsDivider()
                val matchedPreset = if (settings.useCustomThemeColor) {
                    themeColorPresets.firstOrNull { it.argb == settings.customThemeColor }
                } else null
                val themeColorLabel = when {
                    matchedPreset != null -> "${matchedPreset.name} • Glass"
                    settings.useCustomThemeColor -> String.format(Locale.US, "#%06X", 0xFFFFFFL and settings.customThemeColor)
                    settings.dynamicColor -> "Otomatis (Wallpaper)"
                    else -> "Default Teal"
                }
                SettingsRowItem(
                    icon = Icons.Rounded.Palette,
                    title = "Palet Warna Liquid Glass",
                    subtitle = themeColorLabel,
                    tag = "settings_theme_color_row",
                    trailing = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (settings.useCustomThemeColor) Color(settings.customThemeColor) else cs.primary
                                    )
                                    .border(1.dp, cs.outlineVariant, CircleShape)
                            )
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    onClick = { showThemeColorDialog = true }
                )
                // Direct translucent glass palette chips (Emerald, Amethyst, Sunset, Ocean, etc.)
                val glassConfig = LocalLiquidGlassConfig.current
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(themeColorPresets, key = { it.name }) { preset ->
                        val isSelected = settings.useCustomThemeColor && settings.customThemeColor == preset.argb
                        val pColor = Color(preset.argb)
                        val sColor = Color(preset.secondaryArgb)
                        val cardBg = if (isSelected) {
                            pColor.copy(alpha = if (glassConfig.isDark) 0.28f else 0.16f)
                        } else {
                            if (glassConfig.isDark) Color.White.copy(alpha = 0.06f)
                            else cs.surfaceContainerHigh.copy(alpha = 0.72f)
                        }
                        val cardBorder = if (isSelected) {
                            pColor.copy(alpha = if (glassConfig.isDark) 0.85f else 0.65f)
                        } else {
                            cs.outlineVariant.copy(alpha = 0.38f)
                        }
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardBg)
                                .border(if (isSelected) 1.5.dp else 1.dp, cardBorder, RoundedCornerShape(16.dp))
                                .clickable { viewModel.setCustomThemeColor(preset.argb) }
                                .padding(horizontal = 11.dp, vertical = 8.dp)
                                .testTag("palette_chip_${preset.name.lowercase(Locale.US)}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(pColor, sColor)))
                                    .border(1.dp, Color.White.copy(alpha = 0.72f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "${preset.name} aktif",
                                        tint = if (pColor.luminance() > 0.45f) Color(0xFF0F172A) else Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) cs.onSurface else cs.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Speed,
                    title = "Mode Ringan",
                    subtitle = if (settings.liteMode) {
                        "Aktif • Tanpa animasi & efek transparan"
                    } else {
                        "Ramah HP midrange & entry-level"
                    },
                    checked = settings.liteMode,
                    tag = "settings_lite_mode_switch",
                    onCheckedChange = { enabled ->
                        viewModel.setLiteMode(enabled)
                        Toast.makeText(
                            context,
                            if (enabled) "Mode Ringan diaktifkan" else "Mode Ringan dimatikan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
                SettingsDivider()
                val animLabel = if (settings.smoothAnimations) "Halus" else "Hemat"
                SettingsRowItem(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Efek Kaca & Animasi",
                    subtitle = if (settings.liteMode) {
                        "Dinonaktifkan oleh Mode Ringan"
                    } else {
                        "${(settings.glassIntensity * 100).roundToInt()}% • $animLabel"
                    },
                    tag = "settings_glass_row",
                    onClick = { showGlassDialog = true }
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.MenuBook,
                    title = "Label Menu Navigasi",
                    subtitle = if (settings.navShowLabels) "Tampilkan ikon & info teks" else "Tampilkan ikon saja (ringkas)",
                    checked = settings.navShowLabels,
                    tag = "settings_nav_labels_switch",
                    onCheckedChange = { viewModel.setNavShowLabels(it) }
                )
                SettingsDivider()
                val appliedHz = refreshInfo.resolveAppliedHz(settings.targetRefreshRateHz)
                SettingsSwitchRow(
                    icon = Icons.Rounded.Bolt,
                    title = "Aktifkan Refresh Rate",
                    subtitle = if (settings.refreshRateEnabled) {
                        "Target ${settings.targetRefreshRateHz} fps • Layar maks ${refreshInfo.maxSupportedHz} Hz"
                    } else {
                        "Otomatis sistem • Layar maks ${refreshInfo.maxSupportedHz} Hz"
                    },
                    checked = settings.refreshRateEnabled,
                    tag = "settings_refresh_rate_switch",
                    onCheckedChange = { enabled ->
                        viewModel.setRefreshRateEnabled(enabled)
                        Toast.makeText(
                            context,
                            if (enabled) "Refresh rate ${refreshInfo.resolveAppliedHz(settings.targetRefreshRateHz)} fps diaktifkan"
                            else "Refresh rate dikembalikan ke otomatis sistem",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
                AnimatedVisibility(visible = settings.refreshRateEnabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DisplayRefreshRateHelper.SELECTABLE_RATES.forEach { hz ->
                                FilterChip(
                                    selected = settings.targetRefreshRateHz == hz,
                                    onClick = {
                                        viewModel.setTargetRefreshRateHz(hz)
                                        val actual = refreshInfo.resolveAppliedHz(hz)
                                        Toast.makeText(
                                            context,
                                            if (hz > refreshInfo.maxSupportedHz) {
                                                "Layar maks ${refreshInfo.maxSupportedHz} Hz — diterapkan $actual fps"
                                            } else {
                                                "Refresh rate diatur ke $actual fps"
                                            },
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    label = {
                                        Text(
                                            text = "$hz fps",
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("refresh_rate_${hz}")
                                )
                            }
                        }
                        if (settings.targetRefreshRateHz > refreshInfo.maxSupportedHz) {
                            Text(
                                text = "Layar HP ini mendukung hingga ${refreshInfo.maxSupportedHz} Hz (aktif: $appliedHz Hz).",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(start = 2.dp)
                            )
                        }
                    }
                }
            }

            // BACAAN & FONT ARAB
            SettingsSectionLabel("BACAAN & FONT ARAB")
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 4.dp) {
                SettingsRowItem(
                    icon = Icons.Rounded.FormatSize,
                    title = "Font & Ukuran Arab",
                    subtitle = "${activeFont.label} • ${settings.quranFontSizeSp.roundToInt()} sp",
                    tag = "settings_arabic_font_row",
                    onClick = { showArabicFontDialog = true }
                )
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.VolumeUp,
                    title = "Suara Qari Al-Qur'an",
                    subtitle = activeReciter.displayName,
                    tag = "settings_quran_reciter_row",
                    onClick = { showReciterDialog = true }
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.MenuBook,
                    title = "Tampilkan Latin",
                    subtitle = "Transliterasi Al-Qur'an, Doa & Wirid",
                    checked = settings.quranShowLatin,
                    tag = "settings_quran_latin_switch",
                    onCheckedChange = {
                        viewModel.setQuranPrefs(settings.quranFontSizeSp, it, settings.quranShowTranslation)
                    }
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Translate,
                    title = "Tampilkan Arti",
                    subtitle = "Terjemahan Bahasa Indonesia",
                    checked = settings.quranShowTranslation,
                    tag = "settings_quran_trans_switch",
                    onCheckedChange = {
                        viewModel.setQuranPrefs(settings.quranFontSizeSp, settings.quranShowLatin, it)
                    }
                )
            }

            // NOTIFIKASI
            SettingsSectionLabel("NOTIFIKASI")
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 4.dp) {
                SettingsSwitchRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Pengingat Harian",
                    subtitle = "Solat, agenda & tugas",
                    checked = settings.notifGlobalEnabled,
                    tag = "settings_notif_switch",
                    onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.setNotifGlobalEnabled(enabled)
                        }
                    }
                )
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.VolumeUp,
                    title = "Alarm & Suara Adzan",
                    subtitle = if (settings.prayerAlarmEnabled) activeAdzan.label else "Nonaktif • Hanya notifikasi",
                    tag = "settings_adzan_sound_row",
                    onClick = { showAdzanDialog = true }
                )
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.NotificationsNone,
                    title = "Kirim Notifikasi Uji",
                    tag = "test_notif_btn",
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.sendTestNotification()
                            Toast.makeText(context, "Notifikasi uji dikirim", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            // DATA & CADANGAN
            SettingsSectionLabel("DATA & CADANGAN")
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 4.dp) {
                SettingsRowItem(
                    icon = Icons.Rounded.DataObject,
                    title = "Ekspor Backup Lengkap (JSON)",
                    subtitle = backupSubtitle,
                    enabled = backupCount > 0,
                    tag = "settings_export_all_json_btn",
                    onClick = {
                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                        exportAllJsonLauncher.launch("arc_backup_lengkap_$stamp.json")
                    }
                )
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.TableChart,
                    title = "Ekspor Backup Lengkap (CSV)",
                    subtitle = backupSubtitle,
                    enabled = backupCount > 0,
                    tag = "settings_export_all_csv_btn",
                    onClick = {
                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                        exportAllCsvLauncher.launch("arc_backup_lengkap_$stamp.csv")
                    }
                )
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.Download,
                    title = "Ekspor CSV Keuangan",
                    subtitle = "${finances.size} transaksi",
                    enabled = finances.isNotEmpty(),
                    tag = "settings_export_csv_btn",
                    onClick = {
                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                        exportCsvLauncher.launch("arc_keuangan_$stamp.csv")
                    }
                )
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.UploadFile,
                    title = "Impor CSV Keuangan",
                    subtitle = "Pulihkan dari file CSV",
                    tag = "settings_import_csv_btn",
                    onClick = {
                        importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                    }
                )
                SettingsDivider()
                SettingsRowItem(
                    icon = Icons.Rounded.DeleteForever,
                    title = "Hapus Semua Data",
                    subtitle = "$totalRecords catatan lokal",
                    tint = ExpenseRose,
                    tag = "settings_clear_data_row",
                    onClick = { showResetConfirm = true }
                )
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "Arc. • Data 100% lokal di perangkat\nLokasi solat: ${city.fullRegionLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Arc. by bolynohara",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = cs.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_brand_footer")
            )
        }
    }

    if (showUserNameDialog) {
        UserNameDialog(
            initialName = settings.userName,
            onSave = { saved ->
                viewModel.setUserName(saved)
                showUserNameDialog = false
                Toast.makeText(context, "Nama sapaan disimpan: $saved", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showUserNameDialog = false }
        )
    }

    if (showThemeColorDialog) {
        ThemeColorDialog(
            useCustomColor = settings.useCustomThemeColor,
            currentArgb = settings.customThemeColor,
            onSelectPreset = { argb -> viewModel.setCustomThemeColor(argb) },
            onOpenCustomPicker = {
                showThemeColorDialog = false
                showCustomColorDialog = true
            },
            onDismiss = { showThemeColorDialog = false }
        )
    }

    if (showCustomColorDialog) {
        CustomColorPickerDialog(
            initialArgb = settings.customThemeColor,
            onApply = { argb, hex ->
                viewModel.setCustomThemeColor(argb)
                showCustomColorDialog = false
                Toast.makeText(context, "Warna tema diterapkan: $hex", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCustomColorDialog = false }
        )
    }

    if (showGlassDialog) {
        GlassEffectDialog(
            glassIntensity = settings.glassIntensity,
            smoothAnimations = settings.smoothAnimations,
            onGlassIntensityChange = { viewModel.setGlassIntensity(it) },
            onSmoothAnimationsChange = { viewModel.setSmoothAnimations(it) },
            onDismiss = { showGlassDialog = false }
        )
    }

    if (showArabicFontDialog) {
        ArabicFontDialog(
            currentFontKey = settings.quranFontKey,
            currentFontSizeSp = settings.quranFontSizeSp,
            onSelectFont = { viewModel.setQuranFont(it) },
            onFontSizeChange = { size ->
                viewModel.setQuranPrefs(size, settings.quranShowLatin, settings.quranShowTranslation)
            },
            onDismiss = { showArabicFontDialog = false }
        )
    }

    if (showReciterDialog) {
        QuranReciterPickerDialog(
            selectedKey = settings.quranReciterKey,
            onSelectReciter = { viewModel.setQuranReciterKey(it) },
            onDismiss = { showReciterDialog = false }
        )
    }

    if (showAdzanDialog) {
        AdzanSoundPickerDialog(
            alarmEnabled = settings.prayerAlarmEnabled,
            selectedKey = settings.adzanSoundKey,
            onAlarmEnabledChange = { viewModel.setPrayerAlarmEnabled(it) },
            onSelectSound = { viewModel.setAdzanSoundKey(it) },
            onDismiss = { showAdzanDialog = false }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Hapus Semua Data?") },
            text = {
                Text("Seluruh agenda, tugas, catatan, jurnal, tabungan, transaksi keuangan, dan bookmark Al-Qur'an di perangkat ini akan dihapus.")
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.clearAllUserData()
                    showResetConfirm = false
                    Toast.makeText(context, "Semua data lokal dibersihkan", Toast.LENGTH_SHORT).show()
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        modifier = Modifier.padding(start = 52.dp, end = 12.dp)
    )
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    tag: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val contentAlpha = if (enabled) 1f else 0.45f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .let { if (tag != null) it.testTag(tag) else it },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.12f * contentAlpha)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint.copy(alpha = contentAlpha),
                modifier = Modifier.size(19.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = (if (tint == ExpenseRose) ExpenseRose else cs.onSurface).copy(alpha = contentAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant.copy(alpha = contentAlpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = cs.onSurfaceVariant.copy(alpha = contentAlpha),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    tag: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(cs.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(4.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (tag != null) Modifier.testTag(tag) else Modifier
        )
    }
}
