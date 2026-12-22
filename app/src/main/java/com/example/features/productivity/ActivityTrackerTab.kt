package com.example.features.productivity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.data.ActivityRecord
import com.example.core.fitness.ActivityTrackerEngine
import com.example.core.fitness.GpsStatus
import com.example.core.fitness.KmSplit
import com.example.core.fitness.RoutePoint
import com.example.core.fitness.SportType
import com.example.core.utils.Formatters
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

private val StravaOrange = Color(0xFFFC4C02)

private fun sportIcon(sport: SportType): ImageVector = when (sport) {
    SportType.LARI -> Icons.AutoMirrored.Rounded.DirectionsRun
    SportType.JALAN -> Icons.AutoMirrored.Rounded.DirectionsWalk
    SportType.SEPEDA -> Icons.AutoMirrored.Rounded.DirectionsBike
    SportType.HIKING -> Icons.Rounded.Landscape
    SportType.WORKOUT -> Icons.Rounded.FitnessCenter
}

private fun hasLocationPermission(context: android.content.Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

@Composable
fun ActivityTrackerTab(
    viewModel: HarmoniViewModel,
    bottomPadding: Dp
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val isDark = LocalLiquidGlassConfig.current.isDark
    val session by ActivityTrackerEngine.state.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var locationGranted by remember { mutableStateOf(hasLocationPermission(context)) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showPosterDialog by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var draftNote by remember { mutableStateOf("") }
    var selectedRecord by remember { mutableStateOf<ActivityRecord?>(null) }
    var pendingGpxRecord by remember { mutableStateOf<ActivityRecord?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        locationGranted = granted
        if (granted && !session.isTracking) {
            ActivityTrackerEngine.startSession(context, true)
        } else if (!granted) {
            Toast.makeText(context, "Izin lokasi dibutuhkan untuk melacak rute GPS.", Toast.LENGTH_SHORT).show()
        }
    }

    val exportGpxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/gpx+xml")
    ) { uri ->
        val record = pendingGpxRecord
        pendingGpxRecord = null
        if (uri != null && record != null) {
            runCatching {
                val gpx = ActivityTrackerEngine.exportToGpx(record)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(gpx.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                Toast.makeText(context, "File GPX berhasil disimpan.", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Gagal mengekspor GPX.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        locationGranted = hasLocationPermission(context)
    }

    // Unified weekly summary widget data computed from real persisted ActivityRecord & TaskItem entries
    val weeklySummary = remember(activities, tasks, settings.userName) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -6)
        }
        val weekStart = cal.timeInMillis
        val endCal = Calendar.getInstance()
        val fmtShort = SimpleDateFormat("d MMM", Locale.forLanguageTag("id-ID"))
        val fmtFull = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID"))
        val dateRangeLabel = "${fmtShort.format(Date(weekStart))} – ${fmtFull.format(endCal.time)}"

        val dailyKm = FloatArray(7)
        val dailyMin = FloatArray(7)
        var totalKm = 0.0
        var totalSec = 0L
        var totalCal = 0
        var count = 0
        var bestRouteRecord: ActivityRecord? = null
        val dayLabels = Array(7) { idx ->
            val d = Calendar.getInstance().apply {
                timeInMillis = weekStart
                add(Calendar.DAY_OF_YEAR, idx)
            }
            when (d.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "S"
                Calendar.TUESDAY -> "S"
                Calendar.WEDNESDAY -> "R"
                Calendar.THURSDAY -> "K"
                Calendar.FRIDAY -> "J"
                Calendar.SATURDAY -> "S"
                else -> "M"
            }
        }

        activities.forEach { rec ->
            if (rec.startedAtMillis >= weekStart) {
                val dayIdx = (((rec.startedAtMillis - weekStart) / 86_400_000L).toInt()).coerceIn(0, 6)
                val km = rec.distanceMeters / 1000.0
                dailyKm[dayIdx] += km.toFloat()
                dailyMin[dayIdx] += (rec.durationSeconds / 60f)
                totalKm += km
                totalSec += rec.durationSeconds
                totalCal += rec.caloriesBurned
                count++
                if (rec.routePointsJson.length > 20 &&
                    (bestRouteRecord == null || rec.distanceMeters > bestRouteRecord!!.distanceMeters)
                ) {
                    bestRouteRecord = rec
                }
            }
        }

        val activeDays = dailyMin.count { it > 0f }
        val completedTasks = tasks.count { it.isCompleted }
        val totalTasks = tasks.size
        val featuredRoute = bestRouteRecord?.let {
            ActivityTrackerEngine.decodeRoutePoints(it.routePointsJson)
        } ?: emptyList()

        WeeklySummaryData(
            userName = settings.userName,
            dateRangeLabel = dateRangeLabel,
            totalActiveSeconds = totalSec,
            totalKm = totalKm,
            totalCalories = totalCal,
            sessionCount = count,
            activeDaysCount = activeDays,
            completedTasks = completedTasks,
            totalTasks = totalTasks,
            dailyActiveMinutes = dailyMin.toList(),
            dailyKm = dailyKm.toList(),
            dayLabels = dayLabels.toList(),
            featuredRoute = featuredRoute
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("activity_tracker_list"),
        contentPadding = PaddingValues(bottom = bottomPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Sport selector row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SportType.entries, key = { it.name }) { sport ->
                    val selected = session.sportType == sport
                    FilterChip(
                        selected = selected,
                        onClick = { ActivityTrackerEngine.selectSport(sport) },
                        enabled = !session.isTracking,
                        label = { Text(sport.label, maxLines = 1) },
                        leadingIcon = {
                            Icon(
                                imageVector = sportIcon(sport),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("activity_sport_${sport.name.lowercase()}")
                    )
                }
            }
        }

        // 2. Live GPS Tracker Card (Strava-style console)
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_live_card"),
                tintColor = if (session.isTracking) StravaOrange.copy(alpha = 0.08f) else cs.primary.copy(alpha = 0.05f),
                padding = 14.dp
            ) {
                // Header: sport badge + GPS signal indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (session.isTracking) StravaOrange.copy(alpha = 0.18f) else cs.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = sportIcon(session.sportType),
                                contentDescription = session.sportType.label,
                                tint = if (session.isTracking) StravaOrange else cs.primary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column {
                            Text(
                                text = when {
                                    session.isTracking && session.isPaused -> "Dijeda • ${session.sportType.label}"
                                    session.isTracking && session.isAutoPaused -> "Auto-Pause • ${session.sportType.label}"
                                    session.isTracking -> "Merekam ${session.sportType.label}"
                                    else -> "Pelacak GPS • ${session.sportType.label}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                            Text(
                                text = if (session.sportType.usesGpsByDefault) {
                                    "Rekam rute real-time, pace, split & GPX"
                                } else {
                                    "Stopwatch & kalori otomatis"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }

                    val (gpsLabel, gpsColor, gpsIcon) = when {
                        !session.sportType.usesGpsByDefault -> Triple("Timer", cs.primary, Icons.Rounded.Timer)
                        session.gpsStatus == GpsStatus.READY -> Triple(
                            "±${(session.lastAccuracyMeters ?: 0f).roundToInt()}m",
                            IncomeEmerald,
                            Icons.Rounded.GpsFixed
                        )
                        session.gpsStatus == GpsStatus.SEARCHING -> Triple("Mencari…", WarningAmber, Icons.Rounded.GpsFixed)
                        session.gpsStatus == GpsStatus.DISABLED -> Triple("GPS Off", ExpenseRose, Icons.Rounded.GpsOff)
                        !locationGranted || session.gpsStatus == GpsStatus.NO_PERMISSION -> Triple("Izin GPS", WarningAmber, Icons.Rounded.GpsOff)
                        else -> Triple("Siap GPS", cs.primary, Icons.Rounded.GpsFixed)
                    }
                    LiquidGlassBadge(text = gpsLabel, color = gpsColor, icon = gpsIcon)
                }

                Spacer(Modifier.height(12.dp))

                // Interactive Route Map Canvas
                RouteMapCanvas(
                    points = session.routePoints,
                    accentColor = if (session.isTracking) StravaOrange else cs.primary,
                    isLive = session.isTracking && !session.isPaused && !session.isAutoPaused,
                    isDark = isDark,
                    emptyLabel = when {
                        !session.sportType.usesGpsByDefault -> "Mode ${session.sportType.label} menggunakan stopwatch & estimasi kalori."
                        session.isTracking && session.routePoints.isEmpty() -> "Menunggu kunci sinyal GPS pertama…"
                        else -> "Rute GPS langsung akan tergambar di sini saat bergerak."
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(18.dp))
                )

                session.statusMessage?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarningAmber
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Primary telemetry readout (Strava 3-column metrics)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TelemetryStat(
                        label = "JARAK",
                        value = ActivityTrackerEngine.formatDistanceKm(session.distanceMeters),
                        unit = "km",
                        accent = cs.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryStat(
                        label = "WAKTU",
                        value = ActivityTrackerEngine.formatDuration(session.activeDurationSec),
                        unit = if (session.isAutoPaused) "auto-jeda" else "aktif",
                        accent = if (session.isTracking) StravaOrange else cs.primary,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryStat(
                        label = if (session.sportType.prefersSpeedOverPace) "KECEPATAN" else "PACE RATA²",
                        value = if (session.sportType.prefersSpeedOverPace) {
                            ActivityTrackerEngine.formatSpeedKmh(session.avgSpeedKmh)
                        } else {
                            ActivityTrackerEngine.formatPace(session.avgPaceSecPerKm)
                        },
                        unit = if (session.sportType.prefersSpeedOverPace) "km/j" else "/km",
                        accent = cs.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
                Spacer(Modifier.height(10.dp))

                // Secondary metrics row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniMetricChip(
                        icon = Icons.Rounded.Speed,
                        label = if (session.sportType.prefersSpeedOverPace) "Maks" else "Pace kini",
                        value = if (session.sportType.prefersSpeedOverPace) {
                            "${ActivityTrackerEngine.formatSpeedKmh(session.maxSpeedKmh)} km/j"
                        } else {
                            "${ActivityTrackerEngine.formatPace(session.currentPaceSecPerKm)} /km"
                        },
                        tint = cs.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniMetricChip(
                        icon = Icons.Rounded.Landscape,
                        label = "Elevasi",
                        value = "+${session.elevationGainMeters.roundToInt()} m",
                        tint = IncomeEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    MiniMetricChip(
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = "Kalori",
                        value = "${session.caloriesBurned} kkal",
                        tint = StravaOrange,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Auto-pause & weight settings strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Auto-Pause",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurfaceVariant
                        )
                        Switch(
                            checked = session.autoPauseEnabled,
                            onCheckedChange = { ActivityTrackerEngine.setAutoPauseEnabled(it) },
                            modifier = Modifier.testTag("activity_autopause_switch")
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = { ActivityTrackerEngine.setWeightKg(session.weightKg - 1.0) },
                            modifier = Modifier.testTag("activity_weight_minus")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi berat badan", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "${session.weightKg.roundToInt()} kg",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = cs.onSurface
                        )
                        IconButton(
                            onClick = { ActivityTrackerEngine.setWeightKg(session.weightKg + 1.0) },
                            modifier = Modifier.testTag("activity_weight_plus")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah berat badan", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Primary control buttons
                if (!session.isTracking) {
                    Button(
                        onClick = {
                            if (session.sportType.usesGpsByDefault && !hasLocationPermission(context)) {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            } else {
                                locationGranted = hasLocationPermission(context)
                                ActivityTrackerEngine.startSession(context, locationGranted)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StravaOrange,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("activity_start_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Mulai Rekam ${session.sportType.label}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (session.isPaused) {
                                    ActivityTrackerEngine.resumeSession(context, hasLocationPermission(context))
                                } else {
                                    ActivityTrackerEngine.pauseSession()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (session.isPaused) IncomeEmerald else WarningAmber,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("activity_pause_resume_btn")
                        ) {
                            Icon(
                                imageVector = if (session.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (session.isPaused) "Lanjut" else "Jeda", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                ActivityTrackerEngine.pauseSession()
                                draftTitle = "${session.sportType.defaultTitlePrefix} • ${ActivityTrackerEngine.formatDistanceKm(session.distanceMeters)} km"
                                draftNote = ""
                                showSaveDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("activity_finish_btn")
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Simpan", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                ActivityTrackerEngine.discardSession()
                                Toast.makeText(context, "Sesi dibatalkan.", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("activity_discard_btn")
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Buang sesi",
                                tint = ExpenseRose,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Live per-kilometer splits
        if (session.splits.isNotEmpty()) {
            item {
                SplitsCard(
                    title = "Split per Kilometer (Live)",
                    splits = session.splits,
                    accentColor = StravaOrange
                )
            }
        }

        // 4. Strava-inspired Weekly Summary Widget (Active Hours + Completed Tasks + Aesthetic Poster Export)
        item {
            WeeklySummaryWidgetCard(
                summary = weeklySummary,
                accentColor = cs.primary,
                isDark = isDark,
                onExportPoster = { showPosterDialog = true }
            )
        }

        // 5. Activity Feed Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Aktivitas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                LiquidGlassBadge(
                    text = "${activities.size} sesi",
                    color = cs.primary,
                    icon = Icons.Rounded.Route
                )
            }
        }

        // 6. Activity History Feed or Honest Empty State
        if (activities.isEmpty()) {
            item {
                EmptyGlassState(
                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                    title = "Belum Ada Aktivitas Tercatat",
                    subtitle = "Aktifkan GPS lalu tekan Mulai Rekam untuk menyimpan rute lari, jalan, sepeda, dan ekspor GPX ke Strava."
                )
            }
        } else {
            items(activities, key = { it.id }) { record ->
                ActivityFeedCard(
                    record = record,
                    isDark = isDark,
                    onClick = { selectedRecord = record },
                    onExportGpx = {
                        pendingGpxRecord = record
                        val safeName = record.title.replace(Regex("[^a-zA-Z0-9_-]+"), "_").lowercase(Locale.ROOT)
                        exportGpxLauncher.launch("${safeName.ifBlank { "aktivitas" }}.gpx")
                    },
                    onShare = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, ActivityTrackerEngine.buildShareSummary(record))
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Bagikan Aktivitas"))
                    },
                    onDelete = { viewModel.deleteActivity(record) }
                )
            }
        }
    }

    // Save session dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Simpan Aktivitas") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${ActivityTrackerEngine.formatDistanceKm(session.distanceMeters)} km • ${ActivityTrackerEngine.formatDuration(session.activeDurationSec)} • ${session.caloriesBurned} kkal",
                        style = MaterialTheme.typography.labelLarge,
                        color = StravaOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        label = { Text("Judul aktivitas") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("activity_title_input")
                    )
                    OutlinedTextField(
                        value = draftNote,
                        onValueChange = { draftNote = it },
                        label = { Text("Catatan (opsional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("activity_note_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val record = ActivityTrackerEngine.buildRecordAndReset(draftTitle, draftNote)
                        viewModel.saveActivity(record)
                        showSaveDialog = false
                        Toast.makeText(context, "Aktivitas disimpan!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("activity_confirm_save_btn")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Detail dialog for a saved activity
    selectedRecord?.let { rec ->
        val decodedPoints = remember(rec.id, rec.routePointsJson) {
            ActivityTrackerEngine.decodeRoutePoints(rec.routePointsJson)
        }
        val decodedSplits = remember(rec.id, rec.splitsJson) {
            ActivityTrackerEngine.decodeSplits(rec.splitsJson)
        }
        val sport = SportType.fromLabel(rec.sportType)
        AlertDialog(
            onDismissRequest = { selectedRecord = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(sportIcon(sport), contentDescription = null, tint = StravaOrange)
                    Text(rec.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RouteMapCanvas(
                        points = decodedPoints,
                        accentColor = StravaOrange,
                        isLive = false,
                        isDark = isDark,
                        emptyLabel = "Tidak ada titik koordinat GPS pada sesi ini.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Text(
                        text = Formatters.compactDate(rec.startedAtMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TelemetryStat("JARAK", ActivityTrackerEngine.formatDistanceKm(rec.distanceMeters), "km", cs.onSurface, Modifier.weight(1f))
                        TelemetryStat("WAKTU", ActivityTrackerEngine.formatDuration(rec.durationSeconds), "aktif", StravaOrange, Modifier.weight(1f))
                        TelemetryStat(
                            if (sport.prefersSpeedOverPace) "KEC. RATA²" else "PACE",
                            if (sport.prefersSpeedOverPace) ActivityTrackerEngine.formatSpeedKmh(rec.avgSpeedKmh) else ActivityTrackerEngine.formatPace(rec.avgPaceSecPerKm),
                            if (sport.prefersSpeedOverPace) "km/j" else "/km",
                            cs.onSurface,
                            Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "Elevasi +${rec.elevationGainMeters.roundToInt()} m • Kalori ${rec.caloriesBurned} kkal • Maks ${ActivityTrackerEngine.formatSpeedKmh(rec.maxSpeedKmh)} km/j",
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                    if (decodedSplits.isNotEmpty()) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                        decodedSplits.take(6).forEach { sp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Km ${sp.kmNumber}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${ActivityTrackerEngine.formatPace(sp.splitSeconds.toDouble())} /km  (+${sp.elevationDeltaM.roundToInt()}m)",
                                    fontFamily = InterFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (rec.note.isNotBlank()) {
                        Text(rec.note, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                pendingGpxRecord = rec
                                val safeName = rec.title.replace(Regex("[^a-zA-Z0-9_-]+"), "_").lowercase(Locale.ROOT)
                                exportGpxLauncher.launch("${safeName.ifBlank { "aktivitas" }}.gpx")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("GPX")
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, ActivityTrackerEngine.buildShareSummary(rec))
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Aktivitas"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bagikan")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedRecord = null }) { Text("Tutup") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteActivity(rec)
                        selectedRecord = null
                    }
                ) {
                    Text("Hapus", color = ExpenseRose)
                }
            }
        )
    }
    // Aesthetic weekly summary poster preview & export dialog
    if (showPosterDialog) {
        WeeklyPosterExportDialog(
            data = weeklySummary,
            onDismiss = { showPosterDialog = false },
            onSaveGallery = { style, aspect, onDone ->
                scope.launch {
                    val res = WeeklySummaryPosterGenerator.savePosterToGallery(context, weeklySummary, style, aspect)
                    res.onSuccess { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }.onFailure { err ->
                        Toast.makeText(context, err.message ?: "Gagal menyimpan poster.", Toast.LENGTH_SHORT).show()
                    }
                    onDone()
                }
            },
            onShare = { style, aspect, onDone ->
                scope.launch {
                    val res = WeeklySummaryPosterGenerator.sharePosterImage(context, weeklySummary, style, aspect)
                    res.onFailure { err ->
                        Toast.makeText(context, err.message ?: "Gagal membagikan poster.", Toast.LENGTH_SHORT).show()
                    }
                    onDone()
                }
            }
        )
    }
}

@Composable
private fun WeeklySummaryWidgetCard(
    summary: WeeklySummaryData,
    accentColor: Color,
    isDark: Boolean,
    onExportPoster: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val maxDayMinutes = remember(summary.dailyActiveMinutes) {
        max(summary.dailyActiveMinutes.maxOrNull() ?: 0f, 30f)
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_summary_widget"),
        tintColor = accentColor.copy(alpha = 0.06f),
        padding = 16.dp
    ) {
        // Header row + Aesthetic Poster Export trigger
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ringkasan Mingguan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
                Text(
                    text = "${summary.dateRangeLabel} • Aktif ${summary.activeDaysCount}/7 hari",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onExportPoster,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("weekly_export_poster_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = StravaOrange,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "Simpan Poster",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Dual Hero KPI row: Total Active Hours & Completed Tasks
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(StravaOrange.copy(alpha = if (isDark) 0.16f else 0.10f))
                    .border(
                        1.dp,
                        StravaOrange.copy(alpha = if (isDark) 0.34f else 0.22f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = StravaOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "JAM AKTIF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Text(
                        text = summary.formattedHoursShort,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = cs.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = "${summary.formattedHoursCompact} • ${summary.sessionCount} sesi",
                        style = MaterialTheme.typography.labelSmall,
                        color = StravaOrange,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(IncomeEmerald.copy(alpha = if (isDark) 0.16f else 0.10f))
                    .border(
                        1.dp,
                        IncomeEmerald.copy(alpha = if (isDark) 0.34f else 0.22f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = IncomeEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "TUGAS SELESAI",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (summary.totalTasks > 0) {
                            "${summary.completedTasks} / ${summary.totalTasks}"
                        } else {
                            "${summary.completedTasks}"
                        },
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = cs.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = "${(summary.taskCompletionRatio * 100f).toInt()}% tuntas",
                        style = MaterialTheme.typography.labelSmall,
                        color = IncomeEmerald,
                        maxLines = 1
                    )
                }
            }
        }

        if (summary.totalTasks > 0) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { summary.taskCompletionRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = IncomeEmerald,
                trackColor = IncomeEmerald.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Jarak: ${String.format(Locale.US, "%.1f km", summary.totalKm)}",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Kalori: ${summary.totalCalories} kkal",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            val barCount = summary.dailyActiveMinutes.size.coerceAtLeast(1)
            val gap = 10.dp.toPx()
            val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(6f)
            val trackColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

            summary.dailyActiveMinutes.forEachIndexed { idx, mins ->
                val x = idx * (barW + gap)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
                if (mins > 0f) {
                    val h = (mins / maxDayMinutes * size.height).coerceIn(8f, size.height)
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(StravaOrange, accentColor)
                        ),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            summary.dayLabels.forEach { day ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyPosterExportDialog(
    data: WeeklySummaryData,
    onDismiss: () -> Unit,
    onSaveGallery: (PosterStyle, PosterAspect, () -> Unit) -> Unit,
    onShare: (PosterStyle, PosterAspect, () -> Unit) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var selectedStyle by remember { mutableStateOf(PosterStyle.AURORA_GLASS) }
    var selectedAspect by remember { mutableStateOf(PosterAspect.POST_4_5) }
    var isBusy by remember { mutableStateOf(false) }

    val previewBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = data,
        key2 = selectedStyle,
        key3 = selectedAspect
    ) {
        value = withContext(Dispatchers.Default) {
            WeeklySummaryPosterGenerator.renderPosterBitmap(
                data = data,
                style = selectedStyle,
                aspect = selectedAspect,
                scale = 0.55f
            ).asImageBitmap()
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Image, contentDescription = null, tint = StravaOrange)
                Text("Poster Ringkasan Mingguan", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Live rendered poster preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (selectedAspect == PosterAspect.STORY_9_16) 0.62f else 0.86f)
                        .heightIn(max = 310.dp)
                        .aspectRatio(
                            selectedAspect.widthPx.toFloat() / selectedAspect.heightPx.toFloat()
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surfaceContainerHigh)
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = previewBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Pratinjau poster ringkasan mingguan",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                    }
                }

                // Style selector chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(PosterStyle.entries, key = { it.name }) { style ->
                        val selected = selectedStyle == style
                        FilterChip(
                            selected = selected,
                            onClick = { selectedStyle = style },
                            label = { Text(style.label, fontSize = 12.sp, maxLines = 1) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(style.accentPrimary), Color(style.accentSecondary))
                                            )
                                        )
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("poster_style_${style.name.lowercase(Locale.ROOT)}")
                        )
                    }
                }

                // Aspect ratio toggle
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PosterAspect.entries.forEach { aspect ->
                        FilterChip(
                            selected = selectedAspect == aspect,
                            onClick = { selectedAspect = aspect },
                            label = { Text(aspect.label, fontSize = 12.sp, maxLines = 1) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("poster_aspect_${aspect.name.lowercase(Locale.ROOT)}")
                        )
                    }
                }

                // Save & Share actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            isBusy = true
                            onSaveGallery(selectedStyle, selectedAspect) { isBusy = false }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StravaOrange,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("poster_save_gallery_btn")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Simpan", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            isBusy = true
                            onShare(selectedStyle, selectedAspect) { isBusy = false }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("poster_share_btn")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Bagikan", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (!isBusy) onDismiss() }) { Text("Tutup") }
        }
    )
}

@Composable
private fun RouteMapCanvas(
    points: List<RoutePoint>,
    accentColor: Color,
    isLive: Boolean,
    isDark: Boolean,
    emptyLabel: String,
    modifier: Modifier = Modifier
) {
    val bgTop = if (isDark) Color(0xFF0D1729) else Color(0xFFEBF2F7)
    val bgBottom = if (isDark) Color(0xFF122138) else Color(0xFFF6F9FC)
    val gridColor = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF0F172A).copy(alpha = 0.06f)
    val textColor = if (isDark) Color.White.copy(alpha = 0.68f) else Color(0xFF334155).copy(alpha = 0.72f)

    Box(
        modifier = modifier
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .border(
                1.dp,
                if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.85f),
                RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle topographic grid lines
            val cols = 6
            val rows = 4
            for (i in 1 until cols) {
                val x = size.width * i / cols
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
            }
            for (j in 1 until rows) {
                val y = size.height * j / rows
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }

            if (points.size >= 2) {
                val pad = 22.dp.toPx()
                val minLat = points.minOf { it.lat }
                val maxLat = points.maxOf { it.lat }
                val minLon = points.minOf { it.lon }
                val maxLon = points.maxOf { it.lon }
                val latSpan = (maxLat - minLat).coerceAtLeast(0.00025)
                val lonSpan = (maxLon - minLon).coerceAtLeast(0.00025)
                val drawW = (size.width - pad * 2).coerceAtLeast(1f)
                val drawH = (size.height - pad * 2).coerceAtLeast(1f)

                val scale = minOf(drawW / lonSpan.toFloat(), drawH / latSpan.toFloat())
                val offsetX = pad + (drawW - lonSpan.toFloat() * scale) / 2f
                val offsetY = pad + (drawH - latSpan.toFloat() * scale) / 2f

                fun toOffset(pt: RoutePoint): Offset = Offset(
                    x = offsetX + ((pt.lon - minLon).toFloat() * scale),
                    y = offsetY + ((maxLat - pt.lat).toFloat() * scale)
                )

                val path = Path()
                points.forEachIndexed { idx, pt ->
                    val o = toOffset(pt)
                    if (idx == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
                }

                // Soft glowing under-stroke
                drawPath(
                    path = path,
                    color = accentColor.copy(alpha = 0.28f),
                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                // Crisp main route line
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                val start = toOffset(points.first())
                val end = toOffset(points.last())
                drawCircle(color = Color.White, radius = 6.dp.toPx(), center = start)
                drawCircle(color = IncomeEmerald, radius = 4.dp.toPx(), center = start)

                if (isLive) {
                    drawCircle(color = accentColor.copy(alpha = 0.28f), radius = 14.dp.toPx(), center = end)
                }
                drawCircle(color = Color.White, radius = 7.dp.toPx(), center = end)
                drawCircle(color = accentColor, radius = 4.5.dp.toPx(), center = end)
            } else if (points.size == 1) {
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = accentColor.copy(alpha = 0.24f), radius = 18.dp.toPx(), center = c)
                drawCircle(color = Color.White, radius = 7.dp.toPx(), center = c)
                drawCircle(color = accentColor, radius = 4.5.dp.toPx(), center = c)
            }
        }

        if (points.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Route,
                    contentDescription = null,
                    tint = accentColor.copy(alpha = 0.65f),
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = emptyLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor,
                    maxLines = 2
                )
            }
        }

        // Compass N marker badge
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .clip(CircleShape)
                .background(if (isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.80f))
                .padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            Text(
                text = "U ▲",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }

        // Live recording dot
        AnimatedVisibility(
            visible = isLive,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(StravaOrange.copy(alpha = 0.90f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Text("LIVE GPS", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TelemetryStat(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = accent,
            maxLines = 1
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun MiniMetricChip(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Column {
            Text(label, fontSize = 9.sp, color = cs.onSurfaceVariant, maxLines = 1)
            Text(
                value,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = cs.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SplitsCard(
    title: String,
    splits: List<KmSplit>,
    accentColor: Color
) {
    val cs = MaterialTheme.colorScheme
    val maxSec = remember(splits) { splits.maxOfOrNull { it.splitSeconds }?.coerceAtLeast(1L) ?: 1L }
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.Flag, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cs.onSurface)
        }
        Spacer(Modifier.height(8.dp))
        splits.forEach { sp ->
            val ratio = (sp.splitSeconds.toFloat() / maxSec.toFloat()).coerceIn(0.2f, 1f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Km ${sp.kmNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(44.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(cs.primary.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }
                Text(
                    text = ActivityTrackerEngine.formatPace(sp.splitSeconds.toDouble()),
                    fontFamily = InterFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(42.dp)
                )
            }
        }
    }
}

@Composable
private fun ActivityFeedCard(
    record: ActivityRecord,
    isDark: Boolean,
    onClick: () -> Unit,
    onExportGpx: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sport = remember(record.sportType) { SportType.fromLabel(record.sportType) }
    val routePoints = remember(record.id, record.routePointsJson) {
        ActivityTrackerEngine.decodeRoutePoints(record.routePointsJson)
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("activity_feed_card_${record.id}"),
        padding = 14.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(StravaOrange.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(sportIcon(sport), contentDescription = null, tint = StravaOrange, modifier = Modifier.size(19.dp))
                }
                Column {
                    Text(
                        text = record.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${sport.label} • ${Formatters.compactDate(record.startedAtMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
            Row {
                IconButton(onClick = onExportGpx) {
                    Icon(Icons.Rounded.Download, contentDescription = "Ekspor GPX", tint = cs.primary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = "Bagikan aktivitas", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus aktivitas", tint = ExpenseRose, modifier = Modifier.size(18.dp))
                }
            }
        }

        if (routePoints.size >= 2) {
            Spacer(Modifier.height(10.dp))
            RouteMapCanvas(
                points = routePoints,
                accentColor = StravaOrange,
                isLive = false,
                isDark = isDark,
                emptyLabel = "",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TelemetryStat(
                label = "JARAK",
                value = ActivityTrackerEngine.formatDistanceKm(record.distanceMeters),
                unit = "km",
                accent = cs.onSurface,
                modifier = Modifier.weight(1f)
            )
            TelemetryStat(
                label = if (sport.prefersSpeedOverPace) "KECEPATAN" else "PACE",
                value = if (sport.prefersSpeedOverPace) {
                    ActivityTrackerEngine.formatSpeedKmh(record.avgSpeedKmh)
                } else {
                    ActivityTrackerEngine.formatPace(record.avgPaceSecPerKm)
                },
                unit = if (sport.prefersSpeedOverPace) "km/j" else "/km",
                accent = cs.primary,
                modifier = Modifier.weight(1f)
            )
            TelemetryStat(
                label = "WAKTU",
                value = ActivityTrackerEngine.formatDuration(record.durationSeconds),
                unit = "${record.caloriesBurned} kkal",
                accent = StravaOrange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
