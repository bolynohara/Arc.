package com.example.core.fitness

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import com.example.core.data.ActivityRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class SportType(
    val label: String,
    val defaultTitlePrefix: String,
    val metValue: Double,
    val maxRealisticSpeedKmh: Double,
    val autoPauseSpeedMps: Double,
    val prefersSpeedOverPace: Boolean,
    val usesGpsByDefault: Boolean
) {
    LARI("Lari", "Lari", 9.8, 35.0, 0.7, false, true),
    JALAN("Jalan", "Jalan Santai", 3.5, 16.0, 0.4, false, true),
    SEPEDA("Sepeda", "Bersepeda", 7.5, 85.0, 1.0, true, true),
    HIKING("Hiking", "Pendakian", 6.0, 18.0, 0.35, false, true),
    WORKOUT("Workout", "Latihan Fisik", 5.5, 20.0, 0.0, false, false);

    companion object {
        fun fromLabel(label: String): SportType =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: LARI
    }
}

data class RoutePoint(
    val lat: Double,
    val lon: Double,
    val ele: Double = 0.0,
    val tOffsetSec: Long = 0L
)

data class KmSplit(
    val kmNumber: Int,
    val splitSeconds: Long,
    val elevationDeltaM: Double
)

enum class GpsStatus {
    IDLE,
    SEARCHING,
    READY,
    DISABLED,
    NO_PERMISSION
}

data class TrackingSessionState(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val isAutoPaused: Boolean = false,
    val autoPauseEnabled: Boolean = true,
    val sportType: SportType = SportType.LARI,
    val weightKg: Double = 65.0,
    val startedAtMillis: Long = 0L,
    val activeDurationSec: Long = 0L,
    val distanceMeters: Double = 0.0,
    val currentSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val elevationGainMeters: Double = 0.0,
    val lastAccuracyMeters: Float? = null,
    val gpsStatus: GpsStatus = GpsStatus.IDLE,
    val routePoints: List<RoutePoint> = emptyList(),
    val splits: List<KmSplit> = emptyList(),
    val statusMessage: String? = null
) {
    val distanceKm: Double get() = distanceMeters / 1000.0

    val avgSpeedKmh: Double
        get() = if (activeDurationSec >= 3 && distanceMeters > 0.0) {
            (distanceMeters / 1000.0) / (activeDurationSec / 3600.0)
        } else 0.0

    val avgPaceSecPerKm: Double
        get() = if (distanceMeters >= 20.0 && activeDurationSec > 0) {
            activeDurationSec / (distanceMeters / 1000.0)
        } else 0.0

    val currentPaceSecPerKm: Double
        get() = if (currentSpeedKmh >= 0.8) 3600.0 / currentSpeedKmh else 0.0

    val caloriesBurned: Int
        get() {
            val hours = activeDurationSec / 3600.0
            val metCalories = sportType.metValue * weightKg * hours
            return metCalories.roundToInt().coerceAtLeast(0)
        }
}

/**
 * Foreground-only Strava-style GPS & activity tracking engine backed by Android LocationManager.
 * Uses strict accuracy/drift/teleport filtering, Haversine distance, elevation gain smoothing,
 * automatic per-km splits, auto-pause detection, and standard GPX 1.1 export.
 */
object ActivityTrackerEngine {
    private const val MAX_ACCEPTABLE_ACCURACY_M = 35f
    private const val MIN_STEP_DISTANCE_M = 3.0
    private const val MIN_ELEVATION_DELTA_M = 1.5
    private const val AUTO_PAUSE_IDLE_MS = 6_000L
    private const val MAX_SAVED_ROUTE_POINTS = 900

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(TrackingSessionState())
    val state: StateFlow<TrackingSessionState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var locationManager: LocationManager? = null
    private var locationListener: LocationListener? = null
    private var lastValidLocation: Location? = null
    private var lastElevationSmoothed: Double? = null
    private var lastMovingWallMillis: Long = 0L
    private var nextSplitKm: Int = 1
    private var lastSplitElapsedSec: Long = 0L
    private var lastSplitElevationGain: Double = 0.0

    fun selectSport(sport: SportType) {
        if (_state.value.isTracking) return
        _state.update { it.copy(sportType = sport) }
    }

    fun setAutoPauseEnabled(enabled: Boolean) {
        _state.update {
            it.copy(
                autoPauseEnabled = enabled,
                isAutoPaused = if (!enabled) false else it.isAutoPaused
            )
        }
    }

    fun setWeightKg(weightKg: Double) {
        _state.update { it.copy(weightKg = weightKg.coerceIn(30.0, 200.0)) }
    }

    @SuppressLint("MissingPermission")
    fun startSession(context: Context, hasLocationPermission: Boolean) {
        val current = _state.value
        if (current.isTracking) return

        val appCtx = context.applicationContext
        lastValidLocation = null
        lastElevationSmoothed = null
        nextSplitKm = 1
        lastSplitElapsedSec = 0L
        lastSplitElevationGain = 0.0
        lastMovingWallMillis = System.currentTimeMillis()

        val startTime = System.currentTimeMillis()
        val useGps = current.sportType.usesGpsByDefault

        _state.update {
            it.copy(
                isTracking = true,
                isPaused = false,
                isAutoPaused = false,
                startedAtMillis = startTime,
                activeDurationSec = 0L,
                distanceMeters = 0.0,
                currentSpeedKmh = 0.0,
                maxSpeedKmh = 0.0,
                elevationGainMeters = 0.0,
                lastAccuracyMeters = null,
                routePoints = emptyList(),
                splits = emptyList(),
                statusMessage = null,
                gpsStatus = when {
                    !useGps -> GpsStatus.IDLE
                    !hasLocationPermission -> GpsStatus.NO_PERMISSION
                    else -> GpsStatus.SEARCHING
                }
            )
        }

        if (useGps && hasLocationPermission) {
            attachLocationListener(appCtx)
        }

        startTimerLoop()
    }

    fun pauseSession() {
        val current = _state.value
        if (!current.isTracking || current.isPaused) return
        _state.update {
            it.copy(isPaused = true, isAutoPaused = false, currentSpeedKmh = 0.0)
        }
    }

    @SuppressLint("MissingPermission")
    fun resumeSession(context: Context, hasLocationPermission: Boolean) {
        val current = _state.value
        if (!current.isTracking || !current.isPaused) return
        lastValidLocation = null
        lastMovingWallMillis = System.currentTimeMillis()
        _state.update { it.copy(isPaused = false, isAutoPaused = false) }
        if (current.sportType.usesGpsByDefault && hasLocationPermission && locationListener == null) {
            attachLocationListener(context.applicationContext)
        }
    }

    fun discardSession() {
        detachLocationListener()
        timerJob?.cancel()
        timerJob = null
        lastValidLocation = null
        lastElevationSmoothed = null
        val keepSport = _state.value.sportType
        val keepAutoPause = _state.value.autoPauseEnabled
        val keepWeight = _state.value.weightKg
        _state.value = TrackingSessionState(
            sportType = keepSport,
            autoPauseEnabled = keepAutoPause,
            weightKg = keepWeight
        )
    }

    fun buildRecordAndReset(title: String, note: String): ActivityRecord {
        val s = _state.value
        val record = ActivityRecord(
            title = title.trim().ifBlank { "${s.sportType.defaultTitlePrefix} ${timeOfDayLabel(s.startedAtMillis)}" },
            sportType = s.sportType.label,
            startedAtMillis = if (s.startedAtMillis > 0L) s.startedAtMillis else System.currentTimeMillis(),
            durationSeconds = s.activeDurationSec,
            distanceMeters = s.distanceMeters,
            avgPaceSecPerKm = s.avgPaceSecPerKm,
            avgSpeedKmh = s.avgSpeedKmh,
            maxSpeedKmh = s.maxSpeedKmh,
            elevationGainMeters = s.elevationGainMeters,
            caloriesBurned = s.caloriesBurned,
            routePointsJson = encodeRoutePoints(downsamplePoints(s.routePoints, MAX_SAVED_ROUTE_POINTS)),
            splitsJson = encodeSplits(s.splits),
            note = note.trim()
        )
        discardSession()
        return record
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (_state.value.isTracking) {
                delay(1000L)
                val s = _state.value
                if (!s.isTracking || s.isPaused) continue

                val nowMs = System.currentTimeMillis()
                val shouldAutoPause = s.sportType.usesGpsByDefault &&
                    s.autoPauseEnabled &&
                    s.gpsStatus == GpsStatus.READY &&
                    lastValidLocation != null &&
                    (nowMs - lastMovingWallMillis) > AUTO_PAUSE_IDLE_MS

                if (shouldAutoPause) {
                    if (!s.isAutoPaused) {
                        _state.update { it.copy(isAutoPaused = true, currentSpeedKmh = 0.0) }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isAutoPaused = false,
                            activeDurationSec = it.activeDurationSec + 1L
                        )
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun attachLocationListener(context: Context) {
        detachLocationListener()
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val gpsEnabled = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        val fusedEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            runCatching { lm.isProviderEnabled(LocationManager.FUSED_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !networkEnabled && !fusedEnabled) {
            _state.update {
                it.copy(
                    gpsStatus = GpsStatus.DISABLED,
                    statusMessage = "GPS perangkat nonaktif. Aktifkan lokasi untuk merekam rute."
                )
            }
            return
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                handleNewLocation(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

            override fun onProviderEnabled(provider: String) {
                _state.update {
                    if (it.gpsStatus == GpsStatus.DISABLED) it.copy(gpsStatus = GpsStatus.SEARCHING, statusMessage = null)
                    else it
                }
            }

            override fun onProviderDisabled(provider: String) {
                val anyEnabled = runCatching {
                    lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                        lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
                }.getOrDefault(false)
                if (!anyEnabled) {
                    _state.update {
                        it.copy(
                            gpsStatus = GpsStatus.DISABLED,
                            statusMessage = "Sinyal GPS terputus. Aktifkan kembali lokasi."
                        )
                    }
                }
            }
        }

        locationManager = lm
        locationListener = listener

        runCatching {
            if (gpsEnabled) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1.5f, listener, context.mainLooper)
            }
            if (fusedEnabled) {
                lm.requestLocationUpdates(LocationManager.FUSED_PROVIDER, 1500L, 2.0f, listener, context.mainLooper)
            } else if (!gpsEnabled && networkEnabled) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000L, 3.0f, listener, context.mainLooper)
            }
        }.onFailure { err ->
            _state.update {
                it.copy(
                    gpsStatus = GpsStatus.DISABLED,
                    statusMessage = err.message ?: "Gagal mengaktifkan pelacak GPS."
                )
            }
        }
    }

    private fun detachLocationListener() {
        val lm = locationManager
        val listener = locationListener
        if (lm != null && listener != null) {
            runCatching { lm.removeUpdates(listener) }
        }
        locationListener = null
        locationManager = null
    }

    private fun handleNewLocation(loc: Location) {
        val s = _state.value
        if (!s.isTracking) return

        val accuracy = if (loc.hasAccuracy()) loc.accuracy else 999f
        if (accuracy > MAX_ACCEPTABLE_ACCURACY_M) {
            _state.update { it.copy(lastAccuracyMeters = accuracy) }
            return
        }

        _state.update {
            it.copy(
                gpsStatus = GpsStatus.READY,
                lastAccuracyMeters = accuracy,
                statusMessage = null
            )
        }

        if (s.isPaused) {
            lastValidLocation = loc
            return
        }

        val prev = lastValidLocation
        if (prev == null) {
            lastValidLocation = loc
            if (loc.hasAltitude()) {
                lastElevationSmoothed = loc.altitude
            }
            lastMovingWallMillis = System.currentTimeMillis()
            val firstPt = RoutePoint(
                lat = loc.latitude,
                lon = loc.longitude,
                ele = if (loc.hasAltitude()) loc.altitude else 0.0,
                tOffsetSec = s.activeDurationSec
            )
            _state.update { it.copy(routePoints = it.routePoints + firstPt) }
            return
        }

        val dtSec = ((loc.time - prev.time) / 1000.0).coerceAtLeast(0.5)
        val deltaM = haversineMeters(prev.latitude, prev.longitude, loc.latitude, loc.longitude)
        val instantSpeedMps = if (loc.hasSpeed() && loc.speed >= 0f) loc.speed.toDouble() else deltaM / dtSec
        val instantSpeedKmh = instantSpeedMps * 3.6

        // Reject unrealistic GPS spikes / teleports
        if (instantSpeedKmh > s.sportType.maxRealisticSpeedKmh) return

        if (deltaM < MIN_STEP_DISTANCE_M) {
            // Device likely stationary; do not accumulate jitter distance
            if (instantSpeedMps < s.sportType.autoPauseSpeedMps) {
                _state.update { it.copy(currentSpeedKmh = 0.0) }
            }
            return
        }

        lastValidLocation = loc
        if (instantSpeedMps >= s.sportType.autoPauseSpeedMps || !s.autoPauseEnabled) {
            lastMovingWallMillis = System.currentTimeMillis()
        }

        var elevGainAdd = 0.0
        if (loc.hasAltitude()) {
            val smoothedPrev = lastElevationSmoothed
            if (smoothedPrev == null) {
                lastElevationSmoothed = loc.altitude
            } else {
                val filteredEle = smoothedPrev * 0.72 + loc.altitude * 0.28
                val dEle = filteredEle - smoothedPrev
                if (dEle >= MIN_ELEVATION_DELTA_M) {
                    elevGainAdd = dEle
                    lastElevationSmoothed = filteredEle
                } else if (dEle <= -MIN_ELEVATION_DELTA_M) {
                    lastElevationSmoothed = filteredEle
                }
            }
        }

        val newDistance = s.distanceMeters + deltaM
        val newElevGain = s.elevationGainMeters + elevGainAdd
        val newMaxSpeed = max(s.maxSpeedKmh, instantSpeedKmh)
        val newPoint = RoutePoint(
            lat = loc.latitude,
            lon = loc.longitude,
            ele = lastElevationSmoothed ?: if (loc.hasAltitude()) loc.altitude else 0.0,
            tOffsetSec = s.activeDurationSec
        )

        var newSplits = s.splits
        while (newDistance >= nextSplitKm * 1000.0) {
            val splitSec = (s.activeDurationSec - lastSplitElapsedSec).coerceAtLeast(1L)
            val splitElev = (newElevGain - lastSplitElevationGain).coerceAtLeast(0.0)
            newSplits = newSplits + KmSplit(
                kmNumber = nextSplitKm,
                splitSeconds = splitSec,
                elevationDeltaM = splitElev
            )
            lastSplitElapsedSec = s.activeDurationSec
            lastSplitElevationGain = newElevGain
            nextSplitKm++
        }

        _state.update {
            it.copy(
                isAutoPaused = false,
                distanceMeters = newDistance,
                elevationGainMeters = newElevGain,
                currentSpeedKmh = instantSpeedKmh,
                maxSpeedKmh = newMaxSpeed,
                routePoints = it.routePoints + newPoint,
                splits = newSplits
            )
        }
    }

    fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }

    private fun downsamplePoints(points: List<RoutePoint>, maxCount: Int): List<RoutePoint> {
        if (points.size <= maxCount) return points
        val step = (points.size - 1).toDouble() / (maxCount - 1).toDouble()
        return buildList(maxCount) {
            for (i in 0 until maxCount) {
                add(points[(i * step).roundToInt().coerceIn(0, points.lastIndex)])
            }
        }
    }

    fun encodeRoutePoints(points: List<RoutePoint>): String {
        val arr = JSONArray()
        points.forEach { p ->
            arr.put(
                JSONArray().apply {
                    put(p.lat)
                    put(p.lon)
                    put(p.ele)
                    put(p.tOffsetSec)
                }
            )
        }
        return arr.toString()
    }

    fun decodeRoutePoints(json: String): List<RoutePoint> {
        if (json.isBlank() || json == "[]") return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONArray(i) ?: continue
                    if (item.length() >= 2) {
                        add(
                            RoutePoint(
                                lat = item.getDouble(0),
                                lon = item.getDouble(1),
                                ele = item.optDouble(2, 0.0),
                                tOffsetSec = item.optLong(3, 0L)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeSplits(splits: List<KmSplit>): String {
        val arr = JSONArray()
        splits.forEach { sp ->
            arr.put(
                JSONObject().apply {
                    put("km", sp.kmNumber)
                    put("sec", sp.splitSeconds)
                    put("ele", sp.elevationDeltaM)
                }
            )
        }
        return arr.toString()
    }

    fun decodeSplits(json: String): List<KmSplit> {
        if (json.isBlank() || json == "[]") return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        KmSplit(
                            kmNumber = obj.optInt("km", i + 1),
                            splitSeconds = obj.optLong("sec", 0L),
                            elevationDeltaM = obj.optDouble("ele", 0.0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun formatDuration(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val h = safe / 3600L
        val m = (safe % 3600L) / 60L
        val s = safe % 60L
        return if (h > 0) {
            String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.US, "%02d:%02d", m, s)
        }
    }

    fun formatPace(secPerKm: Double): String {
        if (secPerKm <= 0.0 || secPerKm > 3599.0 || !secPerKm.isFinite()) return "--:--"
        val rounded = secPerKm.roundToInt()
        return String.format(Locale.US, "%d:%02d", rounded / 60, rounded % 60)
    }

    fun formatDistanceKm(meters: Double): String =
        String.format(Locale.US, "%.2f", (meters / 1000.0).coerceAtLeast(0.0))

    fun formatSpeedKmh(kmh: Double): String =
        String.format(Locale.US, "%.1f", kmh.coerceAtLeast(0.0))

    private fun timeOfDayLabel(millis: Long): String {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
        return when (cal.get(java.util.Calendar.HOUR_OF_DAY)) {
            in 4..10 -> "Pagi"
            in 11..14 -> "Siang"
            in 15..18 -> "Sore"
            else -> "Malam"
        }
    }

    /** Generates a standard GPX 1.1 XML file compatible with Strava, Garmin, Komoot, and Google Earth. */
    fun exportToGpx(record: ActivityRecord): String {
        val points = decodeRoutePoints(record.routePointsJson)
        val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val escapedTitle = record.title
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
        val escapedSport = record.sportType
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")

        return buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<gpx version="1.1" creator="Arc Activity Tracker" xmlns="http://www.topografix.com/GPX/1/1">""")
            appendLine("  <metadata>")
            appendLine("    <name>$escapedTitle</name>")
            appendLine("    <time>${iso.format(Date(record.startedAtMillis))}</time>")
            appendLine("  </metadata>")
            appendLine("  <trk>")
            appendLine("    <name>$escapedTitle</name>")
            appendLine("    <type>$escapedSport</type>")
            appendLine("    <trkseg>")
            points.forEach { pt ->
                val ts = iso.format(Date(record.startedAtMillis + pt.tOffsetSec * 1000L))
                appendLine(
                    String.format(
                        Locale.US,
                        """      <trkpt lat="%.7f" lon="%.7f"><ele>%.1f</ele><time>%s</time></trkpt>""",
                        pt.lat, pt.lon, pt.ele, ts
                    )
                )
            }
            appendLine("    </trkseg>")
            appendLine("  </trk>")
            appendLine("</gpx>")
        }
    }

    fun buildShareSummary(record: ActivityRecord): String {
        val sport = SportType.fromLabel(record.sportType)
        val metricLine = if (sport.prefersSpeedOverPace) {
            "Kecepatan rata-rata: ${formatSpeedKmh(record.avgSpeedKmh)} km/j"
        } else {
            "Pace rata-rata: ${formatPace(record.avgPaceSecPerKm)} /km"
        }
        return buildString {
            appendLine("${record.title} (${record.sportType})")
            appendLine("Jarak: ${formatDistanceKm(record.distanceMeters)} km")
            appendLine("Waktu: ${formatDuration(record.durationSeconds)}")
            appendLine(metricLine)
            appendLine("Elevasi: +${record.elevationGainMeters.roundToInt()} m")
            appendLine("Kalori: ${record.caloriesBurned} kkal")
            if (record.note.isNotBlank()) {
                appendLine("Catatan: ${record.note}")
            }
        }.trim()
    }
}
