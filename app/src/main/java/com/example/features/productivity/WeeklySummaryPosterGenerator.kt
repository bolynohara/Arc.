package com.example.features.productivity

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.core.fitness.ActivityTrackerEngine
import com.example.core.fitness.RoutePoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

data class WeeklySummaryData(
    val userName: String,
    val dateRangeLabel: String,
    val totalActiveSeconds: Long,
    val totalKm: Double,
    val totalCalories: Int,
    val sessionCount: Int,
    val activeDaysCount: Int,
    val completedTasks: Int,
    val totalTasks: Int,
    val dailyActiveMinutes: List<Float>,
    val dailyKm: List<Float>,
    val dayLabels: List<String>,
    val featuredRoute: List<RoutePoint>
) {
    val totalActiveHours: Double get() = totalActiveSeconds / 3600.0
    val formattedHoursShort: String get() = String.format(Locale.US, "%.1f jam", totalActiveHours)
    val formattedHoursCompact: String
        get() {
            val totalMin = (totalActiveSeconds / 60L).coerceAtLeast(0L)
            val h = totalMin / 60L
            val m = totalMin % 60L
            return when {
                h > 0 && m > 0 -> "${h}j ${m}m"
                h > 0 -> "${h}j"
                else -> "${m}m"
            }
        }
    val taskCompletionRatio: Float
        get() = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks.toFloat()).coerceIn(0f, 1f) else 0f
}

enum class PosterStyle(
    val label: String,
    val bgTop: Int,
    val bgMid: Int,
    val bgBottom: Int,
    val orbPrimary: Int,
    val orbSecondary: Int,
    val accentPrimary: Int,
    val accentSecondary: Int,
    val cardFill: Int,
    val cardBorder: Int,
    val inkPrimary: Int,
    val inkMuted: Int,
    val gridColor: Int,
    val trackBarColor: Int
) {
    AURORA_GLASS(
        label = "Aurora Glass",
        bgTop = Color.rgb(6, 17, 30),
        bgMid = Color.rgb(10, 29, 44),
        bgBottom = Color.rgb(5, 13, 24),
        orbPrimary = Color.argb(115, 16, 185, 129),
        orbSecondary = Color.argb(95, 56, 189, 248),
        accentPrimary = Color.rgb(52, 211, 153),
        accentSecondary = Color.rgb(56, 189, 248),
        cardFill = Color.argb(38, 255, 255, 255),
        cardBorder = Color.argb(66, 255, 255, 255),
        inkPrimary = Color.rgb(248, 250, 252),
        inkMuted = Color.argb(185, 226, 232, 240),
        gridColor = Color.argb(18, 255, 255, 255),
        trackBarColor = Color.argb(30, 255, 255, 255)
    ),
    STRAVA_EMBER(
        label = "Strava Ember",
        bgTop = Color.rgb(18, 12, 11),
        bgMid = Color.rgb(34, 18, 14),
        bgBottom = Color.rgb(13, 10, 12),
        orbPrimary = Color.argb(128, 252, 76, 2),
        orbSecondary = Color.argb(88, 251, 191, 36),
        accentPrimary = Color.rgb(255, 107, 43),
        accentSecondary = Color.rgb(251, 191, 36),
        cardFill = Color.argb(34, 255, 247, 237),
        cardBorder = Color.argb(64, 254, 215, 170),
        inkPrimary = Color.rgb(255, 250, 245),
        inkMuted = Color.argb(190, 254, 215, 170),
        gridColor = Color.argb(16, 255, 237, 213),
        trackBarColor = Color.argb(30, 255, 255, 255)
    ),
    MIDNIGHT_MINIMAL(
        label = "Midnight",
        bgTop = Color.rgb(12, 14, 28),
        bgMid = Color.rgb(22, 24, 48),
        bgBottom = Color.rgb(9, 11, 22),
        orbPrimary = Color.argb(105, 129, 140, 248),
        orbSecondary = Color.argb(90, 192, 132, 252),
        accentPrimary = Color.rgb(165, 180, 252),
        accentSecondary = Color.rgb(192, 132, 252),
        cardFill = Color.argb(30, 255, 255, 255),
        cardBorder = Color.argb(58, 199, 210, 254),
        inkPrimary = Color.rgb(248, 250, 252),
        inkMuted = Color.argb(180, 199, 210, 254),
        gridColor = Color.argb(15, 224, 231, 255),
        trackBarColor = Color.argb(28, 255, 255, 255)
    ),
    SUNSET_MIST(
        label = "Sunset Mist",
        bgTop = Color.rgb(255, 241, 235),
        bgMid = Color.rgb(253, 232, 236),
        bgBottom = Color.rgb(241, 245, 255),
        orbPrimary = Color.argb(115, 251, 146, 60),
        orbSecondary = Color.argb(105, 244, 114, 182),
        accentPrimary = Color.rgb(225, 29, 72),
        accentSecondary = Color.rgb(234, 88, 12),
        cardFill = Color.argb(165, 255, 255, 255),
        cardBorder = Color.argb(220, 255, 255, 255),
        inkPrimary = Color.rgb(24, 24, 38),
        inkMuted = Color.argb(190, 71, 85, 105),
        gridColor = Color.argb(14, 24, 24, 38),
        trackBarColor = Color.argb(26, 24, 24, 38)
    )
}

enum class PosterAspect(val label: String, val widthPx: Int, val heightPx: Int) {
    POST_4_5("Post 4:5", 1080, 1350),
    STORY_9_16("Story 9:16", 1080, 1920)
}

/**
 * Generates high-resolution, aesthetic editorial weekly recap posters using Android Canvas
 * with multi-stop gradients, radial aurora glows, frosted glass stat tiles, a 7-day activity
 * chart, and an optional silhouette of the user's real recorded GPS route.
 */
object WeeklySummaryPosterGenerator {

    fun renderPosterBitmap(
        data: WeeklySummaryData,
        style: PosterStyle,
        aspect: PosterAspect,
        scale: Float = 1f
    ): Bitmap {
        val w = (aspect.widthPx * scale).toInt().coerceAtLeast(360)
        val h = (aspect.heightPx * scale).toInt().coerceAtLeast(450)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Normalized coordinate space (always design against 1080 × targetLogicalHeight)
        val logicalH = if (aspect == PosterAspect.STORY_9_16) 1920f else 1350f
        canvas.save()
        canvas.scale(w / 1080f, h / logicalH)

        drawBackdrop(canvas, 1080f, logicalH, style)
        drawPosterContent(canvas, 1080f, logicalH, data, style, isStory = aspect == PosterAspect.STORY_9_16)

        canvas.restore()
        return bitmap
    }

    private fun drawBackdrop(canvas: Canvas, w: Float, h: Float, style: PosterStyle) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w * 0.85f, h,
                intArrayOf(style.bgTop, style.bgMid, style.bgBottom),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Glowing top-right aurora orb
        val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.86f, h * 0.14f, w * 0.62f,
                intArrayOf(style.orbPrimary, Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w * 0.86f, h * 0.14f, w * 0.62f, orb1)

        // Glowing bottom-left aurora orb
        val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.14f, h * 0.82f, w * 0.58f,
                intArrayOf(style.orbSecondary, Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w * 0.14f, h * 0.82f, w * 0.58f, orb2)

        // Subtle editorial architectural grid
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.gridColor
            strokeWidth = 1.5f
        }
        val step = 108f
        var x = step
        while (x < w) {
            canvas.drawLine(x, 0f, x, h, gridPaint)
            x += step
        }
        var y = step
        while (y < h) {
            canvas.drawLine(0f, y, w, y, gridPaint)
            y += step
        }
    }

    private fun drawPosterContent(
        canvas: Canvas,
        w: Float,
        h: Float,
        data: WeeklySummaryData,
        style: PosterStyle,
        isStory: Boolean
    ) {
        val padX = 72f
        val contentW = w - padX * 2f
        var cursorY = if (isStory) 168f else 88f

        val bold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val medium = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)

        val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.inkPrimary
            typeface = bold
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.inkMuted
            typeface = medium
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentPrimary
            typeface = bold
        }

        // 1. Header: Brand + Weekly Recap Badge
        inkPaint.textSize = 46f
        canvas.drawText("Arc.", padX, cursorY + 34f, inkPaint)

        val badgeText = "WEEKLY RECAP"
        accentPaint.textSize = 22f
        accentPaint.letterSpacing = 0.14f
        val badgeW = accentPaint.measureText(badgeText) + 44f
        val badgeRect = RectF(w - padX - badgeW, cursorY - 6f, w - padX, cursorY + 46f)
        drawGlassRect(canvas, badgeRect, 26f, style.cardFill, style.cardBorder)
        accentPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(badgeText, badgeRect.centerX(), badgeRect.centerY() + 8f, accentPaint)
        accentPaint.textAlign = Paint.Align.LEFT
        accentPaint.letterSpacing = 0f

        cursorY += if (isStory) 108f else 78f

        // Date range + user name
        mutedPaint.textSize = 28f
        val who = data.userName.ifBlank { "Atlet" }
        canvas.drawText("$who  •  ${data.dateRangeLabel}", padX, cursorY + 24f, mutedPaint)
        cursorY += if (isStory) 118f else 86f

        // 2. Hero Editorial Section: Total Active Hours
        val heroH = if (isStory) 320f else 260f
        val heroRect = RectF(padX, cursorY, w - padX, cursorY + heroH)
        drawGlassRect(canvas, heroRect, 42f, style.cardFill, style.cardBorder)

        // Optional real GPS route silhouette subtly glowing on the right side of the hero card
        if (data.featuredRoute.size >= 2) {
            drawRouteSilhouette(
                canvas = canvas,
                points = data.featuredRoute,
                bounds = RectF(heroRect.right - 340f, heroRect.top + 38f, heroRect.right - 40f, heroRect.bottom - 38f),
                accent = style.accentPrimary,
                secondary = style.accentSecondary
            )
        }

        mutedPaint.textSize = 24f
        mutedPaint.letterSpacing = 0.12f
        canvas.drawText("TOTAL JAM AKTIF", heroRect.left + 48f, heroRect.top + 68f, mutedPaint)
        mutedPaint.letterSpacing = 0f

        val hoursNumber = String.format(Locale.US, "%.1f", data.totalActiveHours)
        inkPaint.textSize = if (isStory) 136f else 118f
        canvas.drawText(hoursNumber, heroRect.left + 44f, heroRect.top + (if (isStory) 216f else 186f), inkPaint)
        val numWidth = inkPaint.measureText(hoursNumber)

        accentPaint.textSize = 40f
        canvas.drawText("jam", heroRect.left + 58f + numWidth, heroRect.top + (if (isStory) 216f else 186f), accentPaint)

        mutedPaint.textSize = 28f
        val subLine = if (data.totalActiveSeconds > 0) {
            "${data.formattedHoursCompact} bergerak  •  Aktif ${data.activeDaysCount}/7 hari"
        } else {
            "Mulai sesi pertama minggu ini"
        }
        canvas.drawText(subLine, heroRect.left + 48f, heroRect.bottom - 38f, mutedPaint)

        cursorY += heroH + 30f

        // 3. Secondary 2×2 Frosted Glass Metric Grid
        val tileGap = 24f
        val tileW = (contentW - tileGap) / 2f
        val tileH = if (isStory) 190f else 160f

        val tile1 = RectF(padX, cursorY, padX + tileW, cursorY + tileH)
        val tile2 = RectF(padX + tileW + tileGap, cursorY, w - padX, cursorY + tileH)
        drawMetricTile(
            canvas, tile1, style, bold, medium,
            label = "TUGAS SELESAI",
            value = "${data.completedTasks}",
            suffix = if (data.totalTasks > 0) "/ ${data.totalTasks}" else "selesai",
            highlightColor = style.accentPrimary
        )
        drawMetricTile(
            canvas, tile2, style, bold, medium,
            label = "TOTAL JARAK",
            value = String.format(Locale.US, "%.1f", data.totalKm),
            suffix = "km",
            highlightColor = style.accentSecondary
        )
        cursorY += tileH + tileGap

        val tile3 = RectF(padX, cursorY, padX + tileW, cursorY + tileH)
        val tile4 = RectF(padX + tileW + tileGap, cursorY, w - padX, cursorY + tileH)
        drawMetricTile(
            canvas, tile3, style, bold, medium,
            label = "SESI AKTIVITAS",
            value = "${data.sessionCount}",
            suffix = "sesi",
            highlightColor = style.accentPrimary
        )
        drawMetricTile(
            canvas, tile4, style, bold, medium,
            label = "EST. KALORI",
            value = formatNumberWithDot(data.totalCalories),
            suffix = "kkal",
            highlightColor = style.accentSecondary
        )
        cursorY += tileH + 30f

        // 4. Task Completion Progress Strip
        val progH = 104f
        val progRect = RectF(padX, cursorY, w - padX, cursorY + progH)
        drawGlassRect(canvas, progRect, 30f, style.cardFill, style.cardBorder)
        mutedPaint.textSize = 22f
        mutedPaint.letterSpacing = 0.08f
        canvas.drawText("PROGRES TUGAS", progRect.left + 38f, progRect.top + 42f, mutedPaint)
        mutedPaint.letterSpacing = 0f

        val pctText = "${(data.taskCompletionRatio * 100f).toInt()}%"
        accentPaint.textSize = 26f
        accentPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(pctText, progRect.right - 38f, progRect.top + 42f, accentPaint)
        accentPaint.textAlign = Paint.Align.LEFT

        val barRect = RectF(progRect.left + 38f, progRect.top + 62f, progRect.right - 38f, progRect.top + 80f)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.trackBarColor }
        canvas.drawRoundRect(barRect, 9f, 9f, trackPaint)
        if (data.taskCompletionRatio > 0f) {
            val fillW = (barRect.width() * data.taskCompletionRatio).coerceAtLeast(18f)
            val fillRect = RectF(barRect.left, barRect.top, barRect.left + fillW, barRect.bottom)
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    fillRect.left, fillRect.top, fillRect.right, fillRect.top,
                    style.accentPrimary, style.accentSecondary,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(fillRect, 9f, 9f, fillPaint)
        }

        cursorY += progH + 30f

        // 5. 7-Day Aesthetic Activity Bar Chart
        val chartH = if (isStory) 420f else 285f
        val chartRect = RectF(padX, cursorY, w - padX, cursorY + chartH)
        drawGlassRect(canvas, chartRect, 38f, style.cardFill, style.cardBorder)

        mutedPaint.textSize = 22f
        mutedPaint.letterSpacing = 0.1f
        canvas.drawText("AKTIVITAS 7 HARI TERAKHIR", chartRect.left + 40f, chartRect.top + 54f, mutedPaint)
        mutedPaint.letterSpacing = 0f

        val chartAreaTop = chartRect.top + 96f
        val chartAreaBottom = chartRect.bottom - 72f
        val chartAreaH = (chartAreaBottom - chartAreaTop).coerceAtLeast(60f)
        val barCount = data.dailyActiveMinutes.size.coerceAtLeast(1)
        val innerPadX = 48f
        val availW = chartRect.width() - innerPadX * 2f
        val barGap = 24f
        val barW = ((availW - barGap * (barCount - 1)) / barCount).coerceAtLeast(18f)
        val maxVal = max(data.dailyActiveMinutes.maxOrNull() ?: 0f, 30f)

        val barTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.trackBarColor }
        mutedPaint.textSize = 24f
        mutedPaint.textAlign = Paint.Align.CENTER

        data.dailyActiveMinutes.forEachIndexed { idx, minutes ->
            val left = chartRect.left + innerPadX + idx * (barW + barGap)
            val fullRect = RectF(left, chartAreaTop, left + barW, chartAreaBottom)
            canvas.drawRoundRect(fullRect, barW / 2f, barW / 2f, barTrackPaint)

            if (minutes > 0f) {
                val fillH = (minutes / maxVal * chartAreaH).coerceIn(barW, chartAreaH)
                val fillRect = RectF(left, chartAreaBottom - fillH, left + barW, chartAreaBottom)
                val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        left, fillRect.top, left, fillRect.bottom,
                        style.accentPrimary, style.accentSecondary,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(fillRect, barW / 2f, barW / 2f, barPaint)
            }

            val dayText = data.dayLabels.getOrNull(idx) ?: ""
            canvas.drawText(dayText, fullRect.centerX(), chartRect.bottom - 30f, mutedPaint)
        }
        mutedPaint.textAlign = Paint.Align.LEFT

        // 6. Clean editorial footer
        val footerY = h - (if (isStory) 118f else 62f)
        mutedPaint.textSize = 24f
        canvas.drawText("Konsistensi kecil setiap hari.", padX, footerY, mutedPaint)

        accentPaint.textSize = 22f
        accentPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Arc. Activity & Productivity", w - padX, footerY, accentPaint)
        accentPaint.textAlign = Paint.Align.LEFT
    }

    private fun drawGlassRect(
        canvas: Canvas,
        rect: RectF,
        radius: Float,
        fillColor: Int,
        borderColor: Int
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor
            this.style = Paint.Style.FILL
        }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 2.2f
            this.style = Paint.Style.STROKE
        }
        canvas.drawRoundRect(rect, radius, radius, fill)
        canvas.drawRoundRect(rect, radius, radius, border)
    }

    private fun drawMetricTile(
        canvas: Canvas,
        rect: RectF,
        style: PosterStyle,
        bold: Typeface,
        medium: Typeface,
        label: String,
        value: String,
        suffix: String,
        highlightColor: Int
    ) {
        drawGlassRect(canvas, rect, 32f, style.cardFill, style.cardBorder)

        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.inkMuted
            typeface = medium
            textSize = 20f
            letterSpacing = 0.1f
        }
        canvas.drawText(label, rect.left + 34f, rect.top + 50f, lblPaint)

        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.inkPrimary
            typeface = bold
            textSize = 58f
        }
        canvas.drawText(value, rect.left + 34f, rect.bottom - 38f, valPaint)
        val valW = valPaint.measureText(value)

        val sufPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = highlightColor
            typeface = bold
            textSize = 24f
        }
        canvas.drawText(suffix, rect.left + 46f + valW, rect.bottom - 38f, sufPaint)
    }

    private fun drawRouteSilhouette(
        canvas: Canvas,
        points: List<RoutePoint>,
        bounds: RectF,
        accent: Int,
        secondary: Int
    ) {
        val minLat = points.minOf { it.lat }
        val maxLat = points.maxOf { it.lat }
        val minLon = points.minOf { it.lon }
        val maxLon = points.maxOf { it.lon }
        val latSpan = (maxLat - minLat).coerceAtLeast(0.00025)
        val lonSpan = (maxLon - minLon).coerceAtLeast(0.00025)
        val scale = minOf(bounds.width() / lonSpan.toFloat(), bounds.height() / latSpan.toFloat())
        val offsetX = bounds.left + (bounds.width() - lonSpan.toFloat() * scale) / 2f
        val offsetY = bounds.top + (bounds.height() - latSpan.toFloat() * scale) / 2f

        val path = Path()
        points.forEachIndexed { idx, pt ->
            val px = offsetX + ((pt.lon - minLon).toFloat() * scale)
            val py = offsetY + ((maxLat - pt.lat).toFloat() * scale)
            if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, Color.red(accent), Color.green(accent), Color.blue(accent))
            strokeWidth = 18f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            style = Paint.Style.STROKE
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                accent, secondary, Shader.TileMode.CLAMP
            )
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            style = Paint.Style.STROKE
        }
        canvas.drawPath(path, glowPaint)
        canvas.drawPath(path, linePaint)
    }

    private fun formatNumberWithDot(value: Int): String {
        val raw = value.coerceAtLeast(0).toString()
        val sb = StringBuilder()
        for (i in raw.indices) {
            if (i > 0 && (raw.length - i) % 3 == 0) sb.append('.')
            sb.append(raw[i])
        }
        return sb.toString()
    }

    suspend fun savePosterToGallery(
        context: Context,
        data: WeeklySummaryData,
        style: PosterStyle,
        aspect: PosterAspect
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = renderPosterBitmap(data, style, aspect)
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val filename = "Arc_Weekly_${style.name.lowercase(Locale.ROOT)}_$stamp.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Arc")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Tidak dapat membuat file gambar di Galeri.")
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: throw IllegalStateException("Gagal menulis file gambar.")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "Tersimpan di Galeri/Pictures/Arc/$filename"
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Arc")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, filename)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                "Tersimpan: ${file.name}"
            }
        }
    }

    suspend fun sharePosterImage(
        context: Context,
        data: WeeklySummaryData,
        style: PosterStyle,
        aspect: PosterAspect
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = renderPosterBitmap(data, style, aspect)
            val cacheDir = File(context.cacheDir, "posters")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val file = File(cacheDir, "arc_weekly_recap.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            withContext(Dispatchers.Main) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Ringkasan Mingguan Arc. (${data.dateRangeLabel}): ${data.formattedHoursShort} aktif • ${data.completedTasks} tugas selesai • ${String.format(Locale.US, "%.1f", data.totalKm)} km!"
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Bagikan Poster Mingguan"))
            }
        }
    }
}
