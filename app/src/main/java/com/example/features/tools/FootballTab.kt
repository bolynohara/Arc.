package com.example.features.tools

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.notifications.NotificationHelper
import com.example.core.sports.FootballEngine
import com.example.core.sports.FootballMatch
import com.example.core.sports.FootballMatchDetail
import com.example.core.sports.FootballNotificationManager
import com.example.core.sports.FootballStatsEngine
import com.example.core.sports.FootballTeam
import com.example.core.sports.LeagueStatsBundle
import com.example.core.sports.MatchKeyEvent
import com.example.core.sports.MatchStatRow
import com.example.core.sports.StandingRow
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class MatchDayOption(
    val offsetDays: Int,
    val dayLabel: String,
    val dateNumber: String,
    val dateParam: String
)

private fun buildDayOptions(centerOffset: Int): List<MatchDayOption> {
    val dayFmt = SimpleDateFormat("EEE", Locale.forLanguageTag("id-ID"))
    val numFmt = SimpleDateFormat("d/M", Locale.US)
    return (-2..4).map { delta ->
        val offset = centerOffset + delta
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, offset)
        }
        val label = when (offset) {
            -1 -> "Kemarin"
            0 -> "Hari ini"
            1 -> "Besok"
            else -> dayFmt.format(cal.time).replaceFirstChar { it.uppercase() }
        }
        MatchDayOption(
            offsetDays = offset,
            dayLabel = label,
            dateNumber = numFmt.format(cal.time),
            dateParam = FootballEngine.formatDateParam(cal.timeInMillis)
        )
    }
}

@Composable
fun FootballTab(bottomPadding: Dp) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val followedIds by FootballNotificationManager.followedIds.collectAsStateWithLifecycle()
    var pendingFollowMatch by remember { mutableStateOf<FootballMatch?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingFollowMatch
        pendingFollowMatch = null
        if (granted && pending != null) {
            val enabled = FootballNotificationManager.toggleFollow(context, pending)
            val msg = if (enabled) {
                "Pengingat kick-off & notifikasi gol aktif untuk ${pending.home.shortName} vs ${pending.away.shortName}"
            } else {
                "Notifikasi dimatikan untuk ${pending.home.shortName} vs ${pending.away.shortName}"
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        } else if (!granted) {
            Toast.makeText(
                context,
                "Izin notifikasi diperlukan untuk pengingat kick-off & gol",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun handleToggleFollow(match: FootballMatch) {
        val alreadyFollowed = FootballNotificationManager.isFollowed(context, match)
        if (!alreadyFollowed &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            pendingFollowMatch = match
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        val enabled = FootballNotificationManager.toggleFollow(context, match)
        val msg = if (enabled) {
            "Pengingat kick-off & notifikasi gol aktif untuk ${match.home.shortName} vs ${match.away.shortName}"
        } else {
            "Notifikasi dimatikan untuk ${match.home.shortName} vs ${match.away.shortName}"
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(Unit) {
        FootballNotificationManager.getFollowedIds(context)
    }

    var subMode by remember { mutableIntStateOf(0) } // 0 = Jadwal, 1 = Klasemen, 2 = Statistik
    var selectedLeagueSlug by remember { mutableStateOf(FootballEngine.ALL_LEAGUES_SLUG) }
    var dayCenterOffset by remember { mutableIntStateOf(0) }
    var selectedDayOffset by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var liveOnly by remember { mutableStateOf(false) }
    var refreshCounter by remember { mutableIntStateOf(0) }

    var matches by remember { mutableStateOf<List<FootballMatch>>(emptyList()) }
    var isFallbackNearest by remember { mutableStateOf(false) }
    var fallbackNote by remember { mutableStateOf("") }
    var forceNearestWeek by remember { mutableStateOf(false) }
    var isLoadingMatches by remember { mutableStateOf(true) }
    var matchesError by remember { mutableStateOf<String?>(null) }

    var standings by remember { mutableStateOf<List<StandingRow>>(emptyList()) }
    var isLoadingStandings by remember { mutableStateOf(false) }
    var standingsError by remember { mutableStateOf<String?>(null) }

    var leagueStats by remember { mutableStateOf<LeagueStatsBundle?>(null) }
    var isLoadingStats by remember { mutableStateOf(false) }
    var statsError by remember { mutableStateOf<String?>(null) }

    var activeDetailMatch by remember { mutableStateOf<FootballMatch?>(null) }
    var matchDetail by remember { mutableStateOf<FootballMatchDetail?>(null) }
    var isLoadingDetail by remember { mutableStateOf(false) }
    var detailError by remember { mutableStateOf<String?>(null) }

    val dayOptions = remember(dayCenterOffset) { buildDayOptions(dayCenterOffset) }
    val selectedDateParam = remember(selectedDayOffset) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            add(Calendar.DAY_OF_YEAR, selectedDayOffset)
        }
        FootballEngine.formatDateParam(cal.timeInMillis)
    }

    LaunchedEffect(selectedLeagueSlug, selectedDateParam, refreshCounter, subMode, forceNearestWeek) {
        when (subMode) {
            0 -> {
                isLoadingMatches = true
                matchesError = null
                val res = FootballEngine.fetchMatchesSmart(
                    leagueSlug = selectedLeagueSlug,
                    dateParam = selectedDateParam,
                    selectedDayOffset = selectedDayOffset,
                    forceNearestWeek = forceNearestWeek
                )
                res.onSuccess { fetch ->
                    matches = fetch.matches
                    isFallbackNearest = fetch.isFallbackNearest
                    fallbackNote = fetch.note
                    matchesError = null
                    FootballNotificationManager.checkAndNotifyGoals(context, fetch.matches)
                }.onFailure { err ->
                    matches = emptyList()
                    isFallbackNearest = false
                    fallbackNote = ""
                    matchesError = err.message ?: "Gagal memuat jadwal pertandingan"
                }
                isLoadingMatches = false
            }
            1 -> {
                isLoadingStandings = true
                standingsError = null
                val res = FootballEngine.fetchStandings(selectedLeagueSlug)
                res.onSuccess { list ->
                    standings = list
                    standingsError = null
                }.onFailure { err ->
                    standings = emptyList()
                    standingsError = err.message ?: "Gagal memuat klasemen liga"
                }
                isLoadingStandings = false
            }
            else -> {
                isLoadingStats = true
                statsError = null
                val res = FootballStatsEngine.fetchLeagueStats(selectedLeagueSlug)
                res.onSuccess { bundle ->
                    leagueStats = bundle
                    statsError = null
                }.onFailure { err ->
                    leagueStats = null
                    statsError = err.message ?: "Gagal memuat statistik liga"
                }
                isLoadingStats = false
            }
        }
    }

    // Lightweight 45-second live score polling for followed matches to trigger real goal notifications
    LaunchedEffect(followedIds, selectedLeagueSlug, selectedDateParam, forceNearestWeek, subMode) {
        while (followedIds.isNotEmpty() && subMode == 0) {
            delay(45_000L)
            val res = FootballEngine.fetchMatchesSmart(
                leagueSlug = selectedLeagueSlug,
                dateParam = selectedDateParam,
                selectedDayOffset = selectedDayOffset,
                forceNearestWeek = forceNearestWeek
            )
            res.onSuccess { fetch ->
                if (fetch.matches.isNotEmpty()) {
                    matches = fetch.matches
                    isFallbackNearest = fetch.isFallbackNearest
                    fallbackNote = fetch.note
                    FootballNotificationManager.checkAndNotifyGoals(context, fetch.matches)
                }
            }
        }
    }

    val liveCount = remember(matches) { matches.count { it.isLive } }

    val filteredMatches = remember(matches, searchQuery, liveOnly) {
        matches.filter { m ->
            val passLive = !liveOnly || m.isLive
            val q = searchQuery.trim()
            val passSearch = q.isEmpty() ||
                m.home.name.contains(q, true) ||
                m.away.name.contains(q, true) ||
                m.leagueName.contains(q, true)
            passLive && passSearch
        }
    }

    val groupedMatches = remember(filteredMatches) {
        filteredMatches.groupBy { it.leagueName }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header row: Jadwal / Klasemen + Search + Refresh
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        FilterChip(
                            selected = subMode == 0,
                            onClick = { subMode = 0 },
                            leadingIcon = {
                                Icon(Icons.Rounded.SportsSoccer, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Jadwal", maxLines = 1) },
                            modifier = Modifier.testTag("football_mode_schedule")
                        )
                    }
                    item {
                        FilterChip(
                            selected = subMode == 1,
                            onClick = {
                                subMode = 1
                                if (selectedLeagueSlug == FootballEngine.ALL_LEAGUES_SLUG) {
                                    selectedLeagueSlug = "eng.1"
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Klasemen", maxLines = 1) },
                            modifier = Modifier.testTag("football_mode_standings")
                        )
                    }
                    item {
                        FilterChip(
                            selected = subMode == 2,
                            onClick = {
                                subMode = 2
                                if (selectedLeagueSlug == FootballEngine.ALL_LEAGUES_SLUG) {
                                    selectedLeagueSlug = "eng.1"
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Leaderboard, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Statistik", maxLines = 1) },
                            modifier = Modifier.testTag("football_mode_stats")
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (subMode == 0) {
                        IconButton(
                            onClick = {
                                showSearch = !showSearch
                                if (!showSearch) searchQuery = ""
                            },
                            modifier = Modifier.testTag("football_search_toggle")
                        ) {
                            Icon(
                                if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Cari tim atau liga"
                            )
                        }
                    }
                    IconButton(
                        onClick = { refreshCounter++ },
                        modifier = Modifier.testTag("football_refresh_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Muat ulang data")
                    }
                }
            }
        }

        // Optional search bar
        if (subMode == 0 && showSearch) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari klub atau liga...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("football_search_input")
                )
            }
        }

        // League selector chips
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val visibleLeagues = if (subMode == 0) FootballEngine.LEAGUES else {
                    FootballEngine.LEAGUES.filter { it.slug != FootballEngine.ALL_LEAGUES_SLUG }
                }
                items(visibleLeagues, key = { it.slug }) { league ->
                    FilterChip(
                        selected = selectedLeagueSlug == league.slug,
                        onClick = { selectedLeagueSlug = league.slug },
                        label = { Text(league.shortName, maxLines = 1) },
                        modifier = Modifier.testTag("football_league_${league.slug}")
                    )
                }
            }
        }

        if (subMode == 0) {
            // 7-Day FotMob-style Date Selector
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 8.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                dayCenterOffset -= 3
                                selectedDayOffset = dayCenterOffset
                                forceNearestWeek = false
                                liveOnly = false
                            },
                            modifier = Modifier.testTag("football_date_prev")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Hari sebelumnya")
                        }
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(dayOptions, key = { it.offsetDays }) { opt ->
                                val selected = opt.offsetDays == selectedDayOffset
                                Column(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) cs.primary.copy(alpha = 0.16f) else Color.Transparent)
                                        .border(
                                            width = if (selected) 1.dp else 0.dp,
                                            color = if (selected) cs.primary else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            forceNearestWeek = false
                                            if (opt.offsetDays != 0) liveOnly = false
                                            selectedDayOffset = opt.offsetDays
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("football_day_${opt.dateParam}"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = opt.dayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) cs.primary else cs.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = opt.dateNumber,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) cs.primary else cs.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                dayCenterOffset += 3
                                selectedDayOffset = dayCenterOffset
                                forceNearestWeek = false
                                liveOnly = false
                            },
                            modifier = Modifier.testTag("football_date_next")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Hari berikutnya")
                        }
                    }
                }
            }

            // Smart filter & fallback info row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = forceNearestWeek,
                        onClick = { forceNearestWeek = !forceNearestWeek },
                        label = { Text("Pekan Ini") },
                        modifier = Modifier.testTag("football_week_filter")
                    )
                    if (liveCount > 0 || liveOnly) {
                        FilterChip(
                            selected = liveOnly,
                            onClick = { liveOnly = !liveOnly },
                            label = { Text("LIVE ($liveCount)") },
                            modifier = Modifier.testTag("football_live_filter")
                        )
                    }
                    if (liveCount > 0) {
                        LiquidGlassBadge(
                            text = "Live aktif",
                            color = ExpenseRose
                        )
                    }
                    if (followedIds.isNotEmpty()) {
                        LiquidGlassBadge(
                            text = "${followedIds.size} diikuti",
                            color = WarningAmber
                        )
                    }
                }
            }

            if (isFallbackNearest && fallbackNote.isNotBlank() && !isLoadingMatches) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.primary.copy(alpha = 0.12f))
                            .border(1.dp, cs.primary.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = fallbackNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            when {
                isLoadingMatches -> {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 28.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(30.dp), strokeWidth = 3.dp)
                                Text("Memuat jadwal pertandingan...", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
                matchesError != null -> {
                    item {
                        FootballStatusCard(
                            icon = Icons.Rounded.WifiOff,
                            title = "Tidak dapat memuat jadwal",
                            subtitle = "Pastikan koneksi internet aktif lalu coba muat ulang. (${matchesError})",
                            onRetry = { refreshCounter++ }
                        )
                    }
                }
                groupedMatches.isEmpty() -> {
                    item {
                        FootballStatusCard(
                            icon = Icons.Rounded.SportsSoccer,
                            title = "Tidak ada pertandingan",
                            subtitle = if (liveOnly) {
                                "Belum ada laga yang sedang berlangsung saat ini."
                            } else {
                                "Tidak ada jadwal tercatat untuk tanggal dan liga ini. Coba tampilkan jadwal pekan ini atau pilih Semua Liga."
                            },
                            onRetry = {
                                selectedLeagueSlug = FootballEngine.ALL_LEAGUES_SLUG
                                forceNearestWeek = true
                                liveOnly = false
                                refreshCounter++
                            }
                        )
                    }
                }
                else -> {
                    groupedMatches.forEach { (leagueName, leagueMatches) ->
                        item(key = "hdr_$leagueName") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = leagueName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onSurface
                                )
                                LiquidGlassBadge(
                                    text = "${leagueMatches.size} laga",
                                    color = cs.primary
                                )
                            }
                        }
                        items(leagueMatches, key = { "${it.leagueSlug}_${it.id}" }) { match ->
                            val isFollowed = followedIds.contains(FootballNotificationManager.matchKey(match))
                            FootballMatchCard(
                                match = match,
                                showDateBadge = isFallbackNearest,
                                isFollowed = isFollowed,
                                onToggleFollow = { handleToggleFollow(match) },
                                onClick = {
                                    activeDetailMatch = match
                                    matchDetail = null
                                    detailError = null
                                    isLoadingDetail = true
                                    scope.launch {
                                        val res = FootballEngine.fetchMatchDetail(match)
                                        res.onSuccess { matchDetail = it }
                                            .onFailure { detailError = it.message ?: "Gagal memuat detail" }
                                        isLoadingDetail = false
                                    }
                                }
                            )
                        }
                    }
                }
            }
        } else if (subMode == 1) {
            // Standings / Klasemen mode
            when {
                isLoadingStandings -> {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 28.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(30.dp), strokeWidth = 3.dp)
                                Text("Memuat klasemen...", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
                standingsError != null -> {
                    item {
                        FootballStatusCard(
                            icon = Icons.Rounded.WifiOff,
                            title = "Tidak dapat memuat klasemen",
                            subtitle = "Periksa koneksi internet Anda lalu coba lagi. ($standingsError)",
                            onRetry = { refreshCounter++ }
                        )
                    }
                }
                standings.isEmpty() -> {
                    item {
                        FootballStatusCard(
                            icon = Icons.Rounded.EmojiEvents,
                            title = "Klasemen belum tersedia",
                            subtitle = "Pilih liga lain seperti Premier League, LaLiga, Serie A, atau Bundesliga.",
                            onRetry = null
                        )
                    }
                }
                else -> {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 10.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant, modifier = Modifier.width(24.dp))
                                Text("Klub", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                                Text("M", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                                Text("SG", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
                                Text("P", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.width(32.dp))
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = cs.outlineVariant.copy(alpha = 0.4f))
                            standings.forEachIndexed { idx, row ->
                                StandingRowItem(row)
                                if (idx < standings.lastIndex) {
                                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.18f))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // League Stats mode: Top Skor, Top Assist, Kartu, Saves, Clean Sheet & Statistik Klub
            when {
                isLoadingStats -> {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 28.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(30.dp), strokeWidth = 3.dp)
                                Text("Memuat top skor, assist & statistik...", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
                statsError != null -> {
                    item {
                        FootballStatusCard(
                            icon = Icons.Rounded.WifiOff,
                            title = "Tidak dapat memuat statistik",
                            subtitle = "Periksa koneksi internet Anda lalu coba lagi. ($statsError)",
                            onRetry = { refreshCounter++ }
                        )
                    }
                }
                else -> {
                    item {
                        val activeLeagueName = FootballEngine.LEAGUES
                            .firstOrNull { it.slug == selectedLeagueSlug }?.name ?: selectedLeagueSlug
                        FootballLeagueStatsSection(
                            bundle = leagueStats,
                            leagueName = activeLeagueName
                        )
                    }
                }
            }
        }
    }

    activeDetailMatch?.let { match ->
        val isFollowed = followedIds.contains(FootballNotificationManager.matchKey(match))
        MatchDetailDialog(
            match = match,
            detail = matchDetail,
            isLoading = isLoadingDetail,
            error = detailError,
            isFollowed = isFollowed,
            onToggleFollow = { handleToggleFollow(match) },
            onDismiss = { activeDetailMatch = null }
        )
    }
}

@Composable
private fun FootballMatchCard(
    match: FootballMatch,
    showDateBadge: Boolean = false,
    isFollowed: Boolean = false,
    onToggleFollow: () -> Unit = {},
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val statusColor = when {
        match.isLive -> ExpenseRose
        match.isFinished -> cs.onSurfaceVariant
        else -> cs.primary
    }
    val statusText = when {
        match.isLive -> "LIVE ${match.statusDetail}"
        match.isFinished -> "FT"
        else -> FootballEngine.formatKickoffLocal(match.kickoffMillis)
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("football_match_${match.id}"),
        tintColor = if (match.isLive) ExpenseRose else null,
        padding = 10.dp,
        onClick = onClick
    ) {
        if (showDateBadge && match.kickoffMillis > 0L) {
            Text(
                text = FootballEngine.formatShortDateLocal(match.kickoffMillis),
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Home team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = match.home.shortName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    TeamCrest(match.home, size = 26.dp)
                }

                // Center score / kickoff column
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(68.dp)
                ) {
                    if (match.isLive || match.isFinished) {
                        Text(
                            text = "${match.home.score} - ${match.away.score}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                    } else {
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = if (match.isLive) 0.18f else 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                            maxLines = 1
                        )
                    }
                }

                // Away team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    TeamCrest(match.away, size = 26.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = match.away.shortName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (!match.isFinished) {
                IconButton(
                    onClick = onToggleFollow,
                    modifier = Modifier.testTag("football_bell_${match.id}")
                ) {
                    Icon(
                        imageVector = if (isFollowed) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Rounded.NotificationsNone
                        },
                        contentDescription = if (isFollowed) {
                            "Matikan notifikasi pertandingan"
                        } else {
                            "Aktifkan notifikasi kick-off dan gol"
                        },
                        tint = if (isFollowed) WarningAmber else cs.onSurfaceVariant.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (match.broadcasts.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            BroadcastChannelsStrip(
                broadcasts = match.broadcasts,
                compact = true,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun TeamCrest(team: FootballTeam, size: Dp) {
    val logo by produceState<ImageBitmap?>(initialValue = null, key1 = team.logoUrl) {
        value = FootballEngine.loadTeamLogo(team.logoUrl)
    }
    if (logo != null) {
        Image(
            bitmap = logo!!,
            contentDescription = "Logo ${team.name}",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size)
        )
    } else {
        val bg = remember(team.colorHex) {
            runCatching { Color(android.graphics.Color.parseColor("#${team.colorHex.removePrefix("#")}")) }
                .getOrDefault(Color(0xFF475569))
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(bg.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = team.abbreviation.take(3),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StandingRowItem(row: StandingRow) {
    val cs = MaterialTheme.colorScheme
    val logo by produceState<ImageBitmap?>(initialValue = null, key1 = row.logoUrl) {
        value = FootballEngine.loadTeamLogo(row.logoUrl)
    }
    val zoneColor = remember(row.zoneColorHex) {
        if (row.zoneColorHex.isBlank()) Color.Transparent
        else runCatching {
            Color(android.graphics.Color.parseColor("#${row.zoneColorHex.removePrefix("#")}"))
        }.getOrDefault(Color.Transparent)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(20.dp)
                .clip(CircleShape)
                .background(zoneColor)
        )
        Text(
            text = row.rank.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = cs.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(22.dp)
        )
        if (logo != null) {
            Image(
                bitmap = logo!!,
                contentDescription = row.teamName,
                modifier = Modifier.size(20.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(cs.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    row.shortName.take(1),
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = row.shortName,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = cs.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = row.played.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(28.dp)
        )
        Text(
            text = if (row.goalDiff > 0) "+${row.goalDiff}" else row.goalDiff.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = when {
                row.goalDiff > 0 -> IncomeEmerald
                row.goalDiff < 0 -> ExpenseRose
                else -> cs.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            modifier = Modifier.width(34.dp)
        )
        Text(
            text = row.points.toString(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = cs.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.width(32.dp)
        )
    }
}

@Composable
private fun FootballStatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onRetry: (() -> Unit)?
) {
    val cs = MaterialTheme.colorScheme
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(cs.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(26.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, textAlign = TextAlign.Center)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
            if (onRetry != null) {
                Spacer(Modifier.height(4.dp))
                Button(onClick = onRetry) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Muat Ulang")
                }
            }
        }
    }
}

@Composable
private fun MatchDetailDialog(
    match: FootballMatch,
    detail: FootballMatchDetail?,
    isLoading: Boolean,
    error: String?,
    isFollowed: Boolean,
    onToggleFollow: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var tab by remember { mutableIntStateOf(0) } // 0 Ringkasan, 1 Susunan, 2 Statistik

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = cs.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header scoreboard
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = match.leagueName,
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (!match.isFinished) {
                            IconButton(
                                onClick = onToggleFollow,
                                modifier = Modifier.testTag("match_detail_bell_btn")
                            ) {
                                Icon(
                                    imageVector = if (isFollowed) {
                                        Icons.Rounded.NotificationsActive
                                    } else {
                                        Icons.Rounded.NotificationsNone
                                    },
                                    contentDescription = if (isFollowed) {
                                        "Matikan notifikasi pertandingan"
                                    } else {
                                        "Aktifkan notifikasi kick-off dan gol"
                                    },
                                    tint = if (isFollowed) WarningAmber else cs.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("match_detail_close_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            TeamCrest(match.home, size = 40.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                match.home.shortName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (match.isLive || match.isFinished) "${match.home.score} - ${match.away.score}" else "VS",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (match.isLive) "LIVE ${match.statusDetail}" else if (match.isFinished) "FT" else FootballEngine.formatKickoffLocal(match.kickoffMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (match.isLive) ExpenseRose else cs.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            TeamCrest(match.away, size = 40.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                match.away.shortName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // 4 Compact FotMob-style Tabs: Ringkasan, Susunan, H2H, Statistik
                val detailTabs = listOf(
                    "Ringkasan" to "match_tab_summary",
                    "Susunan" to "match_tab_lineup",
                    "H2H" to "match_tab_h2h",
                    "Statistik" to "match_tab_stats"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.onSurface.copy(alpha = 0.06f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    detailTabs.forEachIndexed { idx, (label, tag) ->
                        val selected = tab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (selected) cs.primary else Color.Transparent)
                                .clickable { tab = idx }
                                .padding(horizontal = 4.dp, vertical = 7.dp)
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) cs.onPrimary else cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Scrollable body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                            }
                        }
                        error != null -> {
                            Text(
                                text = "Detail belum bisa dimuat: $error",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                        detail != null && tab == 0 -> {
                            // Ultra-compact Summary card: info + TV broadcast + key events + H2H quick link
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cs.onSurface.copy(alpha = 0.045f))
                                    .border(0.75.dp, cs.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Stadium,
                                        contentDescription = null,
                                        tint = cs.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = buildString {
                                            append(FootballEngine.formatShortDateLocal(match.kickoffMillis))
                                            append(" • ")
                                            append(FootballEngine.formatKickoffLocal(match.kickoffMillis))
                                            if (detail.venue.isNotBlank()) append(" • ${detail.venue}")
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                val subMeta = buildString {
                                    if (detail.referee.isNotBlank()) append("Wasit: ${detail.referee}")
                                    if (detail.attendance.isNotBlank()) {
                                        if (isNotEmpty()) append(" • ")
                                        append(detail.attendance)
                                    }
                                }
                                if (subMeta.isNotBlank()) {
                                    Text(
                                        text = subMeta,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(start = 20.dp)
                                    )
                                }
                            }

                            // Compact TV & Streaming channels strip
                            if (detail.broadcasts.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Siaran:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = cs.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    BroadcastChannelsStrip(
                                        broadcasts = detail.broadcasts,
                                        compact = false,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Compact H2H quick preview pill (jumps to H2H tab)
                            detail.h2h?.takeIf { it.totalMatches > 0 }?.let { h ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cs.primary.copy(alpha = 0.08f))
                                        .clickable { tab = 2 }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("match_summary_h2h_jump"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "H2H (${h.totalMatches} laga): ${match.home.abbreviation} ${h.homeWins} • Seri ${h.draws} • ${match.away.abbreviation} ${h.awayWins}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Lihat detail H2H",
                                        tint = cs.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.25f))

                            if (detail.events.isEmpty()) {
                                Text(
                                    text = "Belum ada kejadian kunci untuk laga ini.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    detail.events.forEach { ev -> MatchEventLine(ev) }
                                }
                            }
                        }
                        detail != null && tab == 1 -> {
                            MatchLineupSection(
                                homeLineup = detail.homeLineup,
                                awayLineup = detail.awayLineup,
                                isFinished = match.isFinished,
                                isLive = match.isLive
                            )
                        }
                        detail != null && tab == 2 -> {
                            MatchHeadToHeadSection(
                                match = match,
                                h2h = detail.h2h
                            )
                        }
                        detail != null && tab == 3 -> {
                            if (detail.stats.isEmpty()) {
                                Text(
                                    text = "Statistik pertandingan belum tersedia.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            } else {
                                detail.stats.forEach { stat -> MatchStatBar(stat) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchEventLine(ev: MatchKeyEvent) {
    val cs = MaterialTheme.colorScheme
    val badgeColor = when (ev.type) {
        "goal" -> IncomeEmerald
        "yellow" -> WarningAmber
        "red" -> ExpenseRose
        else -> cs.secondary
    }
    val badgeLabel = when (ev.type) {
        "goal" -> "GOL"
        "yellow" -> "KK"
        "red" -> "KM"
        "sub" -> "SUB"
        else -> "INF"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = ev.minute,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            fontWeight = FontWeight.Bold,
            color = cs.primary,
            modifier = Modifier.width(32.dp),
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .width(32.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(badgeColor.copy(alpha = 0.16f))
                .padding(horizontal = 4.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                badgeLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                fontWeight = FontWeight.Bold,
                color = badgeColor,
                maxLines = 1
            )
        }
        Text(
            text = ev.description,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 14.5.sp),
            color = cs.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MatchStatBar(stat: MatchStatRow) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stat.homeValue, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = cs.primary)
            Text(stat.label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Text(stat.awayValue, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = cs.secondary)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(cs.onSurface.copy(alpha = 0.08f))
        ) {
            val hWeight = stat.homeFraction.coerceIn(0.05f, 0.95f)
            Box(
                modifier = Modifier
                    .weight(hWeight)
                    .fillMaxSize()
                    .background(cs.primary)
            )
            Box(
                modifier = Modifier
                    .weight(1f - hWeight)
                    .fillMaxSize()
                    .background(cs.secondary.copy(alpha = 0.65f))
            )
        }
    }
}
