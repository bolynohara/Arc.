package com.example.features.home

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.MainTab
import com.example.R
import com.example.core.utils.Formatters
import com.example.core.utils.HijriCalendar
import com.example.core.utils.JavaneseCalendar
import com.example.core.utils.PrayerTimeCalculator
import com.example.core.utils.RamadhanCountdown
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.LpmqIsepMisbahFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

private data class QuickModuleItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tab: MainTab,
    val subTab: Int
)

@Composable
fun HomeScreen(
    viewModel: HarmoniViewModel,
    contentPadding: PaddingValues,
    isLandscape: Boolean = false,
    moduleColumns: Int = 2,
    isTabVisibleProvider: () -> Boolean = { true }
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val agenda by viewModel.agenda.collectAsStateWithLifecycle()
    val finances by viewModel.finances.collectAsStateWithLifecycle()
    val savings by viewModel.savings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val isDark = LocalLiquidGlassConfig.current.isDark

    var showEditNameDialog by remember { mutableStateOf(false) }
    var draftUserName by remember { mutableStateOf("") }
    var showHeroBgDialog by remember { mutableStateOf(false) }

    val customHeroPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.saveHomeHeroCustomImage(uri) { ok ->
                if (ok) {
                    Toast.makeText(context, "Latar jam beranda diperbarui.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Gagal memuat gambar pilihan.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Refresh screen-level summaries once per 30s; the live HH:mm:ss clock ticks inside HomeClockHeroCard
    // so only the clock digits recompose every second instead of the whole LazyColumn.
    var now by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            now = Calendar.getInstance()
        }
    }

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
    val prayerSchedule = remember(city, now.get(Calendar.DAY_OF_YEAR)) {
        PrayerTimeCalculator.calculate(city, now)
    }
    val (nextPrayer, minutesLeft) = remember(prayerSchedule, now.get(Calendar.MINUTE)) {
        PrayerTimeCalculator.getNextPrayer(prayerSchedule, now)
    }
    val hijri = remember(now.get(Calendar.DAY_OF_YEAR)) { HijriCalendar.fromCalendar(now) }
    val jawa = remember(now.get(Calendar.DAY_OF_YEAR)) { JavaneseCalendar.fromCalendar(now) }
    val ramadhanCountdown = remember(now.timeInMillis / 60_000L) {
        HijriCalendar.calculateRamadhanCountdown(now)
    }

    val pendingTasks = remember(tasks) { tasks.count { !it.isCompleted } }
    val pendingAgenda = remember(agenda) { agenda.count { !it.isDone } }
    val totalIncome = remember(finances) { finances.filter { it.isIncome }.sumOf { it.amount } }
    val totalExpense = remember(finances) { finances.filter { !it.isIncome }.sumOf { it.amount } }
    val balance = totalIncome - totalExpense
    val totalSaved = remember(savings) { savings.sumOf { it.currentAmount } }
    val totalTarget = remember(savings) { savings.sumOf { it.targetAmount }.coerceAtLeast(1L) }

    val modules = remember {
        listOf(
            QuickModuleItem("Al-Qur'an", "114 Surah", Icons.Rounded.AutoStories, Color(0xFF0D9488), MainTab.IBADAH, 0),
            QuickModuleItem("Jadwal Solat", "GPS Aktif", Icons.Rounded.Mosque, Color(0xFF0284C7), MainTab.IBADAH, 1),
            QuickModuleItem("Doa & Wirid", "80+ Bacaan", Icons.Rounded.VolunteerActivism, Color(0xFF059669), MainTab.IBADAH, 2),
            QuickModuleItem("Maulid", "7 Kitab Lengkap", Icons.Rounded.MenuBook, Color(0xFF0F766E), MainTab.IBADAH, 3),
            QuickModuleItem("Tajwid", "Makhraj & Hukum", Icons.Rounded.AutoStories, Color(0xFF8B5CF6), MainTab.IBADAH, 4),
            QuickModuleItem("Kalender", "Hijriah & Jawa", Icons.Rounded.CalendarMonth, Color(0xFF6366F1), MainTab.CALENDAR, 0),
            QuickModuleItem("Agenda", "Harian & WO", Icons.Rounded.EventNote, Color(0xFFEC4899), MainTab.PRODUCTIVITY, 0),
            QuickModuleItem("Tugas", "To-Do List", Icons.Rounded.CheckCircle, Color(0xFF10B981), MainTab.PRODUCTIVITY, 1),
            QuickModuleItem("Catatan", "Cepat", Icons.Rounded.EditNote, Color(0xFFF59E0B), MainTab.PRODUCTIVITY, 2),
            QuickModuleItem("Jurnal", "Refleksi", Icons.Rounded.Book, Color(0xFF8B5CF6), MainTab.PRODUCTIVITY, 3),
            QuickModuleItem("Lari & GPS", "Tracker Strava", Icons.AutoMirrored.Rounded.DirectionsRun, Color(0xFFFC4C02), MainTab.PRODUCTIVITY, 4),
            QuickModuleItem("Kebiasaan", "Streak Harian", Icons.Rounded.LocalFireDepartment, Color(0xFFF97316), MainTab.PRODUCTIVITY, 5),
            QuickModuleItem("Heatmap", "30 Hari Aktif", Icons.Rounded.CalendarMonth, Color(0xFF0EA5E9), MainTab.PRODUCTIVITY, 6),
            QuickModuleItem("Keuangan", "Catat Arus", Icons.Rounded.AccountBalanceWallet, Color(0xFF14B8A6), MainTab.FINANCE, 0),
            QuickModuleItem("Nabung", "Target", Icons.Rounded.Savings, Color(0xFF06B6D4), MainTab.FINANCE, 1),
            QuickModuleItem("Hitung Uang", "KPR & Zakat", Icons.Rounded.TrendingUp, Color(0xFF3B82F6), MainTab.FINANCE, 2),
            QuickModuleItem("Struk", "Simpan & Kirim", Icons.Rounded.ReceiptLong, Color(0xFFEF4444), MainTab.FINANCE, 3),
            QuickModuleItem("Kalkulator", "Ilmiah", Icons.Rounded.Calculate, Color(0xFFF97316), MainTab.TOOLS, 0),
            QuickModuleItem("Konversi", "32 Kategori", Icons.Rounded.SwapHoriz, Color(0xFF0EA5E9), MainTab.TOOLS, 1),
            QuickModuleItem("Alat Teks", "Shortlink & QR", Icons.Rounded.TextFields, Color(0xFF7C3AED), MainTab.TOOLS, 2),
            QuickModuleItem("Daftar DNS", "AdBlock & Cepat", Icons.Rounded.Dns, Color(0xFF06B6D4), MainTab.TOOLS, 3),
            QuickModuleItem("Share File", "LAN Lintas OS", Icons.Rounded.Wifi, Color(0xFF10B981), MainTab.TOOLS, 4),
            QuickModuleItem("Downloader", "TikTok & IG", Icons.Rounded.Download, Color(0xFFE11D48), MainTab.TOOLS, 5),
            QuickModuleItem("Sepak Bola", "Jadwal FotMob", Icons.Rounded.SportsSoccer, Color(0xFF10B981), MainTab.TOOLS, 6)
        )
    }

    val rows = remember(modules, moduleColumns) { modules.chunked(moduleColumns) }

    LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (isLandscape) 12.dp else 16.dp,
                end = if (isLandscape) 12.dp else 16.dp,
                top = contentPadding.calculateTopPadding() + if (isLandscape) 4.dp else 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 14.dp)
        ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val displayName = settings.userName.ifBlank { "User" }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .minimumInteractiveComponentSize()
                            .clickable {
                                draftUserName = displayName
                                showEditNameDialog = true
                            }
                            .padding(end = 8.dp)
                            .testTag("home_greeting_edit_btn")
                    ) {
                        Text(
                            text = "${Formatters.greeting(now)}, $displayName",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Ubah nama sapaan",
                            tint = cs.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        LiquidGlassBadge(
                            text = "Offline Ready",
                            color = IncomeEmerald,
                            icon = Icons.Rounded.OfflinePin
                        )
                        if (settings.notifGlobalEnabled) {
                            LiquidGlassBadge(
                                text = "Notifikasi",
                                color = cs.primary,
                                icon = Icons.Rounded.NotificationsActive
                            )
                        }
                    }
                }
                IconButton(
                    onClick = { viewModel.setShowSettings(true) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isDark) Color.White.copy(alpha = 0.08f)
                            else Color.White.copy(alpha = 0.65f)
                        )
                        .testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Pengaturan",
                        tint = cs.onSurface
                    )
                }
            }
        }

        // Liquid Glass Hero Banner + Quick Status (side-by-side in landscape)
        if (isLandscape) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    HomeClockHeroCard(
                        modifier = Modifier
                            .weight(1.35f)
                            .testTag("home_prayer_hero_card"),
                        compact = true,
                        hijriLabel = hijri.formatted,
                        wetonLabel = jawa.weton,
                        nextPrayerName = nextPrayer.name,
                        nextPrayerTime = nextPrayer.formatted,
                        cityLabel = city.fullRegionLabel,
                        countdownLabel = Formatters.countdownText(minutesLeft),
                        heroBgMode = settings.homeHeroBgMode,
                        customImagePath = settings.homeHeroCustomImagePath,
                        isTabVisibleProvider = isTabVisibleProvider,
                        onOpenBgPicker = { showHeroBgDialog = true },
                        onOpenSchedule = { viewModel.navigateTo(MainTab.IBADAH, 1) }
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_finance_summary_card"),
                            padding = 12.dp,
                            onClick = { viewModel.navigateTo(MainTab.FINANCE, 0) }
                        ) {
                            Text(
                                text = "Saldo Keuangan",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = Formatters.rupiah(balance),
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = if (balance >= 0) IncomeEmerald else ExpenseRose,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_tasks_summary_card"),
                            padding = 12.dp,
                            onClick = { viewModel.navigateTo(MainTab.PRODUCTIVITY, 1) }
                        ) {
                            Text(
                                text = "Agenda & Tugas",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = "${pendingTasks + pendingAgenda} Aktif • $pendingAgenda agenda, $pendingTasks tugas",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
        // Makkah & Madinah Rotating Hero Banner: Clock + Date + Next Prayer
        item {
            HomeClockHeroCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_prayer_hero_card"),
                compact = false,
                hijriLabel = hijri.formatted,
                wetonLabel = jawa.weton,
                nextPrayerName = nextPrayer.name,
                nextPrayerTime = nextPrayer.formatted,
                cityLabel = city.fullRegionLabel,
                countdownLabel = Formatters.countdownText(minutesLeft),
                heroBgMode = settings.homeHeroBgMode,
                customImagePath = settings.homeHeroCustomImagePath,
                isTabVisibleProvider = isTabVisibleProvider,
                onOpenBgPicker = { showHeroBgDialog = true },
                onOpenSchedule = { viewModel.navigateTo(MainTab.IBADAH, 1) }
            )
        }

        // Quick Status Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_finance_summary_card"),
                    onClick = { viewModel.navigateTo(MainTab.FINANCE, 0) }
                ) {
                    Text(
                        text = "Saldo Keuangan",
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = Formatters.rupiah(balance),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = if (balance >= 0) IncomeEmerald else ExpenseRose,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (finances.isEmpty()) "Ketuk untuk mencatat" else "${finances.size} transaksi",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }

                LiquidGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_tasks_summary_card"),
                    onClick = { viewModel.navigateTo(MainTab.PRODUCTIVITY, 1) }
                ) {
                    Text(
                        text = "Agenda & Tugas",
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${pendingTasks + pendingAgenda} Aktif",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$pendingAgenda agenda • $pendingTasks tugas",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
        }

        // Compact Ramadhan Countdown Card
        item {
            RamadhanCountdownHomeCard(
                countdown = ramadhanCountdown,
                onClick = { viewModel.navigateTo(MainTab.CALENDAR) }
            )
        }

        // Savings Progress Mini-Bar if user has goals
        if (savings.isNotEmpty()) {
            item {
                val progress = (totalSaved.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f)
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.navigateTo(MainTab.FINANCE, 1) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Savings, contentDescription = null, tint = cs.primary)
                            Column {
                                Text("Total Tabungan", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                                Text(
                                    Formatters.rupiah(totalSaved),
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = cs.onSurface
                                )
                            }
                        }
                        Text(
                            "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        strokeCap = StrokeCap.Round,
                        color = cs.primary,
                        trackColor = cs.primary.copy(alpha = 0.16f)
                    )
                }
            }
        }

        // Launcher Grid Section Title
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Semua Fitur",
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onSurface
                )
                Text(
                    text = "${modules.size} alat",
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )
            }
        }

        // Responsive Liquid Glass grid (2 col portrait, 3-4 col landscape)
        items(rows.size) { rowIndex ->
            val pair = rows[rowIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { mod ->
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_module_${mod.title.lowercase().replace(" ", "_")}"),
                        padding = 14.dp,
                        onClick = { viewModel.navigateTo(mod.tab, mod.subTab) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(mod.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = mod.icon,
                                    contentDescription = mod.title,
                                    tint = mod.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mod.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = mod.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                repeat(moduleColumns - pair.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Ubah Nama Sapaan") },
            text = {
                OutlinedTextField(
                    value = draftUserName,
                    onValueChange = { draftUserName = it },
                    label = { Text("Nama Anda") },
                    placeholder = { Text("Contoh: Budi") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_username_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setUserName(draftUserName)
                        showEditNameDialog = false
                    },
                    modifier = Modifier.testTag("home_username_save_btn")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showHeroBgDialog) {
        HomeHeroBgPickerDialog(
            currentMode = settings.homeHeroBgMode,
            hasCustomImage = settings.homeHeroCustomImagePath.isNotBlank() &&
                remember(settings.homeHeroCustomImagePath) { File(settings.homeHeroCustomImagePath).exists() },
            isLiteMode = LocalLiquidGlassConfig.current.liteMode,
            onSelectMode = { mode -> viewModel.setHomeHeroBgMode(mode) },
            onPickCustomImage = {
                customHeroPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onClearCustomImage = { viewModel.clearHomeHeroCustomImage() },
            onDismiss = { showHeroBgDialog = false }
        )
    }
}

@Composable
private fun RamadhanCountdownHomeCard(
    countdown: RamadhanCountdown,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalLiquidGlassConfig.current.isDark
    val targetDateText = remember(countdown.targetCal.timeInMillis) {
        Formatters.compactDate(countdown.targetCal.timeInMillis)
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_ramadhan_countdown_card"),
        padding = 14.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.primary.copy(alpha = if (isDark) 0.22f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = "Bulan Ramadhan",
                    tint = cs.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (countdown.isRamadhan) {
                            "Ramadhan ${countdown.targetHijriYear - 1} H"
                        } else {
                            "Menuju Ramadhan ${countdown.targetHijriYear} H"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "رَمَضَانُ",
                        fontFamily = LpmqIsepMisbahFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        color = cs.primary
                    )
                }
                Text(
                    text = if (countdown.isRamadhan) {
                        "Hari ke-${countdown.currentRamadhanDay} • ${countdown.daysUntilEid} hari menuju Idul Fitri"
                    } else {
                        "Perkiraan 1 Ramadhan: $targetDateText"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (countdown.isRamadhan) {
                        "Hari ${countdown.currentRamadhanDay}"
                    } else {
                        "${countdown.days} hari"
                    },
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = cs.primary
                )
                Text(
                    text = if (countdown.isRamadhan) {
                        "Kalender"
                    } else {
                        "${countdown.hours}j ${countdown.minutes}m"
                    },
                    fontFamily = InterFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { countdown.progressToTarget.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = cs.primary,
            trackColor = cs.primary.copy(alpha = 0.14f),
            strokeCap = StrokeCap.Round
        )
    }
}

private data class HaramainBackdrop(
    val resId: Int,
    val caption: String
)

private val haramainBackdrops = listOf(
    HaramainBackdrop(R.drawable.img_makkah_haram_1797836774055, "Makkah Al-Mukarramah"),
    HaramainBackdrop(R.drawable.img_madinah_nabawi_1797836775123, "Madinah Al-Munawwarah"),
    HaramainBackdrop(R.drawable.img_makkah_dawn_1797836773882, "Masjidil Haram • Fajar")
)

/**
 * Isolated hero clock card supporting:
 * - "minimal" (default & Lite Mode): crisp minimalist Material You color backdrop with zero image decoding overhead
 * - "haramain": rotating Makkah & Madinah photography
 * - "custom": user-selected photo stored efficiently in app internal storage
 */
@Composable
private fun HomeClockHeroCard(
    modifier: Modifier = Modifier,
    compact: Boolean,
    hijriLabel: String,
    wetonLabel: String,
    nextPrayerName: String,
    nextPrayerTime: String,
    cityLabel: String,
    countdownLabel: String,
    heroBgMode: String = "minimal",
    customImagePath: String = "",
    isTabVisibleProvider: () -> Boolean = { true },
    onOpenBgPicker: () -> Unit = {},
    onOpenSchedule: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val config = LocalLiquidGlassConfig.current
    val smooth = !config.liteMode && config.smoothAnimations
    val isDark = config.isDark

    var dateNow by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            if (isTabVisibleProvider()) {
                dateNow = Calendar.getInstance()
            }
        }
    }
    val dateLabel = remember(dateNow.get(Calendar.DAY_OF_YEAR), dateNow.get(Calendar.YEAR)) {
        Formatters.fullIndonesianDate(dateNow)
    }

    val effectiveMode = if (config.liteMode) "minimal" else heroBgMode

    val customBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = effectiveMode,
        key2 = customImagePath
    ) {
        value = if (effectiveMode == "custom" && customImagePath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val f = File(customImagePath)
                    if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                }.getOrNull()
            }
        } else {
            null
        }
    }

    val showPhoto = (effectiveMode == "haramain") || (effectiveMode == "custom" && customBitmap != null)

    var photoIndex by remember { mutableIntStateOf((System.currentTimeMillis() / 180_000L).toInt().mod(haramainBackdrops.size)) }
    LaunchedEffect(effectiveMode) {
        if (effectiveMode == "haramain") {
            while (true) {
                delay(180_000L)
                if (isTabVisibleProvider()) {
                    photoIndex = (photoIndex + 1) % haramainBackdrops.size
                }
            }
        }
    }

    val currentBackdrop = haramainBackdrops[photoIndex]

    val primaryText = if (showPhoto) Color.White else cs.onSurface
    val secondaryText = if (showPhoto) Color.White.copy(alpha = 0.90f) else cs.onSurfaceVariant
    val accentText = if (showPhoto) Color(0xFFFDE68A) else cs.primary
    val prayerTimeText = if (showPhoto) Color(0xFF6EE7B7) else cs.primary
    val stripBg = if (showPhoto) {
        Color.Black.copy(alpha = 0.38f)
    } else if (isDark) {
        cs.primary.copy(alpha = 0.16f)
    } else {
        cs.primary.copy(alpha = 0.10f)
    }
    val pillBg = if (showPhoto) {
        Color.Black.copy(alpha = 0.34f)
    } else if (isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color.White.copy(alpha = 0.72f)
    }

    val minimalTint = if (isDark) cs.primaryContainer.copy(alpha = 0.20f) else cs.primaryContainer.copy(alpha = 0.16f)

    LiquidGlassCard(
        modifier = modifier,
        tintColor = if (showPhoto) null else minimalTint,
        padding = 0.dp,
        onClick = onOpenSchedule
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (!showPhoto) {
                // Clean minimalist color backdrop (matches the original lightweight design)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            if (config.liteMode) {
                                if (isDark) cs.surfaceContainerHigh else cs.primaryContainer.copy(alpha = 0.42f)
                            } else {
                                if (isDark) cs.primary.copy(alpha = 0.12f) else cs.primaryContainer.copy(alpha = 0.32f)
                            }
                        )
                )
            } else if (effectiveMode == "custom" && customBitmap != null) {
                Image(
                    bitmap = customBitmap!!,
                    contentDescription = "Latar foto kustom",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x9906121C), Color(0x7306121C), Color(0xC206121C))
                            )
                        )
                )
            } else {
                if (smooth) {
                    Crossfade(
                        targetState = currentBackdrop.resId,
                        animationSpec = tween(durationMillis = 1200),
                        modifier = Modifier.matchParentSize(),
                        label = "haramain_photo_crossfade"
                    ) { resId ->
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = currentBackdrop.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Image(
                        painter = painterResource(id = currentBackdrop.resId),
                        contentDescription = currentBackdrop.caption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x9906121C), Color(0x7306121C), Color(0xC206121C))
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (compact) 16.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp)
            ) {
                // Top row: mode badge + Haramain dots + customize background button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        val badgeIcon = when {
                            effectiveMode == "haramain" -> Icons.Rounded.LocationOn
                            effectiveMode == "custom" && customBitmap != null -> Icons.Rounded.Image
                            else -> Icons.Rounded.Palette
                        }
                        val badgeLabel = when {
                            effectiveMode == "haramain" -> currentBackdrop.caption
                            effectiveMode == "custom" && customBitmap != null -> "Foto Kustom"
                            config.liteMode -> "Minimalis • Ringan"
                            else -> "Minimalis"
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(pillBg)
                                .clickable {
                                    if (effectiveMode == "haramain") {
                                        photoIndex = (photoIndex + 1) % haramainBackdrops.size
                                    } else {
                                        onOpenBgPicker()
                                    }
                                }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .testTag("home_haramain_caption"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = "Latar jam beranda",
                                tint = accentText,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (effectiveMode == "haramain") {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                haramainBackdrops.indices.forEach { idx ->
                                    Box(
                                        modifier = Modifier
                                            .size(width = if (idx == photoIndex) 14.dp else 6.dp, height = 6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (idx == photoIndex) Color(0xFFFDE68A)
                                                else Color.White.copy(alpha = 0.45f)
                                            )
                                            .clickable { photoIndex = idx }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50.dp))
                            .background(pillBg)
                            .clickable(onClick = onOpenBgPicker)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("home_hero_bg_picker_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "Ubah latar jam beranda",
                            tint = accentText,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Latar",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = primaryText,
                            maxLines = 1
                        )
                    }
                }

                // Main clock & next prayer row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        HomeLiveClockText(
                            compact = compact,
                            textColor = primaryText,
                            isTabVisibleProvider = isTabVisibleProvider
                        )
                        Text(
                            text = dateLabel,
                            style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                            color = secondaryText
                        )
                        Text(
                            text = "$hijriLabel • $wetonLabel",
                            style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                            color = accentText,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Solat Berikutnya",
                            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                            color = secondaryText
                        )
                        Text(
                            text = nextPrayerName,
                            style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                            color = primaryText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = nextPrayerTime,
                            fontFamily = InterFontFamily,
                            fontSize = if (compact) 18.sp else 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = prayerTimeText
                        )
                    }
                }

                // Bottom location & countdown strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(if (compact) 12.dp else 14.dp))
                        .background(stripBg)
                        .padding(
                            horizontal = if (compact) 10.dp else 12.dp,
                            vertical = if (compact) 7.dp else 9.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Mosque,
                            contentDescription = null,
                            tint = prayerTimeText,
                            modifier = Modifier.size(if (compact) 15.dp else 16.dp)
                        )
                        Text(
                            text = "$cityLabel • $countdownLabel",
                            style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (compact) "Jadwal" else "Lihat Jadwal",
                        style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                        color = accentText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeLiveClockText(
    compact: Boolean,
    textColor: Color = Color.White,
    isTabVisibleProvider: () -> Boolean = { true }
) {
    var clockNow by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (isTabVisibleProvider()) {
                clockNow = Calendar.getInstance()
            }
        }
    }
    Text(
        text = Formatters.clockTimeWithSec(clockNow),
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (compact) 28.sp else 33.sp,
        color = textColor
    )
}

@Composable
private fun HomeHeroBgPickerDialog(
    currentMode: String,
    hasCustomImage: Boolean,
    isLiteMode: Boolean,
    onSelectMode: (String) -> Unit,
    onPickCustomImage: () -> Unit,
    onClearCustomImage: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = cs.primary)
                Text("Latar Jam Beranda")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isLiteMode) {
                    Text(
                        text = "Mode Ringan aktif — kartu jam otomatis menggunakan latar warna minimalis agar lebih ringan dan hemat daya.",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.primary
                    )
                }
                HeroBgOptionRow(
                    title = "Minimalis (Default)",
                    subtitle = "Latar warna bersih mengikuti palet tema, paling ringan",
                    icon = Icons.Rounded.Palette,
                    selected = currentMode == "minimal",
                    tag = "hero_bg_opt_minimal",
                    onClick = { onSelectMode("minimal") }
                )
                HeroBgOptionRow(
                    title = "Galeri Haramain",
                    subtitle = "Foto Makkah & Madinah berganti otomatis",
                    icon = Icons.Rounded.LocationOn,
                    selected = currentMode == "haramain",
                    tag = "hero_bg_opt_haramain",
                    onClick = { onSelectMode("haramain") }
                )
                HeroBgOptionRow(
                    title = "Foto Kustom",
                    subtitle = if (hasCustomImage) "Foto pilihan Anda tersimpan lokal" else "Pilih foto dari galeri HP Anda",
                    icon = Icons.Rounded.Image,
                    selected = currentMode == "custom",
                    tag = "hero_bg_opt_custom",
                    onClick = {
                        if (hasCustomImage) onSelectMode("custom") else onPickCustomImage()
                    }
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onPickCustomImage,
                    modifier = Modifier.fillMaxWidth().testTag("hero_bg_pick_photo_btn")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (hasCustomImage) "Ganti Foto Kustom" else "Pilih Foto dari Galeri")
                }
                if (hasCustomImage) {
                    TextButton(
                        onClick = onClearCustomImage,
                        modifier = Modifier.fillMaxWidth().testTag("hero_bg_clear_photo_btn")
                    ) {
                        Text("Hapus Foto Kustom", color = ExpenseRose)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Selesai") }
        }
    )
}

@Composable
private fun HeroBgOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) cs.primary.copy(alpha = 0.14f) else cs.surfaceContainerHigh.copy(alpha = 0.55f))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) cs.primary else cs.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Aktif",
                tint = cs.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
