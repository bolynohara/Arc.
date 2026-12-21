package com.example.features.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import kotlinx.coroutines.delay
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
    contentPadding: PaddingValues
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val agenda by viewModel.agenda.collectAsStateWithLifecycle()
    val finances by viewModel.finances.collectAsStateWithLifecycle()
    val savings by viewModel.savings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    val isDark = LocalLiquidGlassConfig.current.isDark

    var showEditNameDialog by remember { mutableStateOf(false) }
    var draftUserName by remember { mutableStateOf("") }

    var now by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Calendar.getInstance()
            delay(1000L)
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
    val ramadhanCountdown = remember(now.timeInMillis / 1000L) {
        HijriCalendar.calculateRamadhanCountdown(now)
    }

    val pendingTasks = remember(tasks) { tasks.count { !it.isCompleted } }
    val pendingAgenda = remember(agenda) { agenda.count { !it.isDone } }
    val totalIncome = remember(finances) { finances.filter { it.isIncome }.sumOf { it.amount } }
    val totalExpense = remember(finances) { finances.filter { !it.isIncome }.sumOf { it.amount } }
    val balance = totalIncome - totalExpense
    val totalSaved = remember(savings) { savings.sumOf { it.currentAmount } }
    val totalTarget = remember(savings) { savings.sumOf { it.targetAmount }.coerceAtLeast(1L) }

    val modules = remember(cs) {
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
            QuickModuleItem("Keuangan", "Catat Arus", Icons.Rounded.AccountBalanceWallet, Color(0xFF14B8A6), MainTab.FINANCE, 0),
            QuickModuleItem("Nabung", "Target", Icons.Rounded.Savings, Color(0xFF06B6D4), MainTab.FINANCE, 1),
            QuickModuleItem("Hitung Uang", "KPR & Zakat", Icons.Rounded.TrendingUp, Color(0xFF3B82F6), MainTab.FINANCE, 2),
            QuickModuleItem("Struk", "Simpan & Kirim", Icons.Rounded.ReceiptLong, Color(0xFFEF4444), MainTab.FINANCE, 3),
            QuickModuleItem("Kalkulator", "Ilmiah", Icons.Rounded.Calculate, Color(0xFFF97316), MainTab.TOOLS, 0),
            QuickModuleItem("Konversi", "32 Kategori", Icons.Rounded.SwapHoriz, Color(0xFF0EA5E9), MainTab.TOOLS, 1),
            QuickModuleItem("Alat Teks", "Shortlink & QR", Icons.Rounded.TextFields, Color(0xFF7C3AED), MainTab.TOOLS, 2),
            QuickModuleItem("Daftar DNS", "AdBlock & Cepat", Icons.Rounded.Dns, Color(0xFF06B6D4), MainTab.TOOLS, 3),
            QuickModuleItem("Share File", "LAN Lintas OS", Icons.Rounded.Wifi, Color(0xFF10B981), MainTab.TOOLS, 4)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth >= 560.dp
        val moduleColumns = when {
            maxWidth >= 860.dp -> 4
            maxWidth >= 560.dp -> 3
            else -> 2
        }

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
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1.35f)
                            .testTag("home_prayer_hero_card"),
                        padding = 0.dp,
                        onClick = { viewModel.navigateTo(MainTab.IBADAH, 1) }
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_glass_aurora_1797681868112),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(if (isDark) 0.42f else 0.32f)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        if (isDark) cs.surface.copy(alpha = 0.70f)
                                        else Color.White.copy(alpha = 0.56f)
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            text = Formatters.clockTimeWithSec(now),
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 28.sp,
                                            color = cs.onSurface
                                        )
                                        Text(
                                            text = Formatters.fullIndonesianDate(now),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurface.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = "${hijri.formatted} • ${jawa.weton}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = cs.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Solat Berikutnya",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurface.copy(alpha = 0.78f)
                                        )
                                        Text(
                                            text = nextPrayer.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = cs.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = nextPrayer.formatted,
                                            fontFamily = InterFontFamily,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = cs.primary
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isDark) Color.Black.copy(alpha = 0.28f)
                                            else Color.White.copy(alpha = 0.62f)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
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
                                            tint = cs.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "${city.fullRegionLabel} • ${Formatters.countdownText(minutesLeft)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = cs.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Jadwal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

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
        // Liquid Glass Hero Banner: Clock + Date + Next Prayer
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_prayer_hero_card"),
                padding = 0.dp,
                onClick = { viewModel.navigateTo(MainTab.IBADAH, 1) }
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_glass_aurora_1797681868112),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(if (isDark) 0.42f else 0.32f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                if (isDark) cs.surface.copy(alpha = 0.70f)
                                else Color.White.copy(alpha = 0.56f)
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = Formatters.clockTimeWithSec(now),
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 32.sp,
                                    color = cs.onSurface
                                )
                                Text(
                                    text = Formatters.fullIndonesianDate(now),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurface.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "${hijri.formatted} • ${jawa.weton}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cs.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Solat Berikutnya",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onSurface.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = nextPrayer.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = nextPrayer.formatted,
                                    fontFamily = InterFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.primary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isDark) Color.Black.copy(alpha = 0.28f)
                                    else Color.White.copy(alpha = 0.62f)
                                )
                                .padding(horizontal = 12.dp, vertical = 9.dp),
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
                                    tint = cs.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${city.fullRegionLabel} • ${Formatters.countdownText(minutesLeft)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Lihat Jadwal",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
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
        val rows = modules.chunked(moduleColumns)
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

