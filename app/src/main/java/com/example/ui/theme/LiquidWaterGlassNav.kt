package com.example.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Refractive liquid-glass water droplet capsule for the bottom navigation bar.
 *
 * Key fixes vs previous version:
 * - Tracks drag vs tap cleanly via [isPagerDraggingProvider] so cancelling a tap
 *   animation never leaves `tapMode` stuck or fights manual horizontal swipes.
 * - Uses structured `coroutineScope` + `try/finally` so interrupted taps immediately
 *   handoff from the droplet's live visual edges without jumping or snapping.
 * - Keeps droplet volume balanced with gentle vertical compression, caustic sheen,
 *   meniscus specular rim, and a subtle expanding water ripple on tap.
 */
@Composable
fun LiquidWaterGlassHorizontalPill(
    pagePositionProvider: () -> Float,
    itemWidthPx: Float,
    targetIndex: Int,
    tapPulse: Int,
    isDark: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    smooth: Boolean,
    horizontalInsetPx: Float = 0f,
    isUserDragging: Boolean = false,
    modifier: Modifier = Modifier
) {
    val edgeLeft = remember { Animatable(targetIndex.toFloat()) }
    val edgeRight = remember { Animatable(targetIndex.toFloat() + 1f) }
    val rippleProgress = remember { Animatable(1f) }
    var activeTapJob by remember { mutableStateOf<Job?>(null) }
    var isTapAnimating by remember { mutableStateOf(false) }
    var rippleDir by remember { mutableIntStateOf(1) }
    var lastHandledPulse by remember { mutableIntStateOf(tapPulse) }
    var lastTargetIndex by remember { mutableIntStateOf(targetIndex) }
    val scope = rememberCoroutineScope()

    // Immediately release tap animation if user begins manually dragging the pager
    LaunchedEffect(isUserDragging) {
        if (isUserDragging && isTapAnimating) {
            activeTapJob?.cancel()
            activeTapJob = null
            isTapAnimating = false
            val pos = pagePositionProvider()
            edgeLeft.snapTo(pos)
            edgeRight.snapTo(pos + 1f)
            rippleProgress.snapTo(1f)
        }
    }

    // Trigger elastic dual-edge water droplet glide ONLY on genuine tap increments
    LaunchedEffect(tapPulse) {
        if (tapPulse == lastHandledPulse) return@LaunchedEffect
        lastHandledPulse = tapPulse
        val dest = targetIndex.toFloat()
        lastTargetIndex = targetIndex

        if (!smooth || itemWidthPx <= 0f) {
            activeTapJob?.cancel()
            isTapAnimating = false
            edgeLeft.snapTo(dest)
            edgeRight.snapTo(dest + 1f)
            rippleProgress.snapTo(1f)
            return@LaunchedEffect
        }

        // Capture live visual edges BEFORE cancelling any previous job for seamless continuity
        val startLeft = if (isTapAnimating) {
            min(edgeLeft.value, edgeRight.value - 0.8f)
        } else {
            pagePositionProvider()
        }
        val startRight = if (isTapAnimating) {
            max(edgeRight.value, edgeLeft.value + 0.8f)
        } else {
            pagePositionProvider() + 1f
        }
        val movingRight = dest >= startLeft
        rippleDir = if (movingRight) 1 else -1

        activeTapJob?.cancel()
        activeTapJob = scope.launch {
            isTapAnimating = true
            try {
                edgeLeft.snapTo(startLeft)
                edgeRight.snapTo(startRight)
                rippleProgress.snapTo(0f)

                val leadSpring = spring<Float>(dampingRatio = 0.62f, stiffness = 540f)
                val trailSpring = spring<Float>(dampingRatio = 0.76f, stiffness = 290f)

                coroutineScope {
                    launch {
                        rippleProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                        )
                    }
                    if (movingRight) {
                        launch { edgeRight.animateTo(dest + 1f, leadSpring) }
                        launch { edgeLeft.animateTo(dest, trailSpring) }
                    } else {
                        launch { edgeLeft.animateTo(dest, leadSpring) }
                        launch { edgeRight.animateTo(dest + 1f, trailSpring) }
                    }
                }
            } finally {
                isTapAnimating = false
            }
        }
    }

    // Keep edges synchronized if the bar re-appears after scroll collapse without a tap
    LaunchedEffect(targetIndex) {
        if (targetIndex != lastTargetIndex) {
            lastTargetIndex = targetIndex
            if (!isTapAnimating) {
                edgeLeft.snapTo(targetIndex.toFloat())
                edgeRight.snapTo(targetIndex.toFloat() + 1f)
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (itemWidthPx <= 0f) return@Canvas
        val w = size.width
        val h = size.height

        val livePos = if (smooth) pagePositionProvider() else targetIndex.toFloat()
        val frac = (livePos - floor(livePos.toDouble()).toFloat()).coerceIn(0f, 1f)
        val swipeWave = if (smooth) sin(frac * PI.toFloat()) else 0f

        val rawLeftSlots: Float
        val rawRightSlots: Float
        if (smooth && isTapAnimating) {
            rawLeftSlots = min(edgeLeft.value, edgeRight.value - 0.78f)
            rawRightSlots = max(edgeRight.value, edgeLeft.value + 0.78f)
        } else {
            val extra = swipeWave * 0.22f
            rawLeftSlots = livePos - extra * 0.5f
            rawRightSlots = livePos + 1f + extra * 0.5f
        }

        val leftPx = (rawLeftSlots * itemWidthPx + horizontalInsetPx).coerceIn(0f, (w - 18f).coerceAtLeast(0f))
        val rightPx = (rawRightSlots * itemWidthPx - horizontalInsetPx).coerceIn(leftPx + 18f, w)
        val pillW = (rightPx - leftPx).coerceAtLeast(18f)

        val basePillW = (itemWidthPx - horizontalInsetPx * 2f).coerceAtLeast(1f)
        val stretchRatio = ((pillW / basePillW) - 1f).coerceIn(0f, 0.85f)
        val vInset = h * (stretchRatio * 0.08f)
        val topPx = vInset
        val pillH = (h - vInset * 2f).coerceAtLeast(18f)
        val cornerR = pillH / 2f

        val rippleT = rippleProgress.value
        val activeGlow = max(
            stretchRatio * 1.05f,
            if (rippleT < 1f) (1f - rippleT) * 0.85f else swipeWave * 0.6f
        )

        // Outer soft caustic halo while flowing
        if (smooth && activeGlow > 0.03f) {
            val haloPad = 2.dp.toPx() + activeGlow * 3.dp.toPx()
            val haloLeft = (leftPx - haloPad).coerceAtLeast(0f)
            val haloRight = (rightPx + haloPad).coerceAtMost(w)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0f),
                        primaryColor.copy(alpha = (if (isDark) 0.26f else 0.16f) * activeGlow),
                        secondaryColor.copy(alpha = (if (isDark) 0.18f else 0.11f) * activeGlow),
                        primaryColor.copy(alpha = 0f)
                    ),
                    startX = haloLeft,
                    endX = haloRight
                ),
                topLeft = Offset(haloLeft, (topPx - 2.dp.toPx()).coerceAtLeast(0f)),
                size = Size((haloRight - haloLeft).coerceAtLeast(1f), (pillH + 4.dp.toPx()).coerceAtMost(h)),
                cornerRadius = CornerRadius(cornerR + haloPad * 0.5f, cornerR + haloPad * 0.5f)
            )
        }

        val bodyTop = if (isDark) {
            Color.White.copy(alpha = 0.15f + 0.06f * activeGlow)
        } else {
            Color.White.copy(alpha = 0.82f)
        }
        val bodyMid = primaryColor.copy(alpha = if (isDark) 0.28f else 0.16f)
        val bodyBottom = secondaryColor.copy(alpha = if (isDark) 0.20f else 0.12f)

        val dropletPath = Path().apply {
            addRoundRect(
                RoundRect(
                    left = leftPx,
                    top = topPx,
                    right = leftPx + pillW,
                    bottom = topPx + pillH,
                    radiusX = cornerR,
                    radiusY = cornerR
                )
            )
        }

        drawPath(
            path = dropletPath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to bodyTop,
                    0.45f to bodyMid,
                    1.0f to bodyBottom
                ),
                startY = topPx,
                endY = topPx + pillH
            )
        )

        if (smooth) {
            clipPath(dropletPath) {
                // Moving top specular highlight
                val sheenShift = if (rippleT < 1f) {
                    (rippleT - 0.5f) * rippleDir * pillW * 0.30f
                } else {
                    (frac - 0.5f) * pillW * 0.22f
                }
                val sheenCenter = Offset(leftPx + pillW * 0.5f + sheenShift, topPx + pillH * 0.20f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.28f else 0.62f),
                            Color.White.copy(alpha = 0f)
                        ),
                        center = sheenCenter,
                        radius = max(pillW * 0.50f, pillH * 0.50f)
                    ),
                    topLeft = Offset(sheenCenter.x - pillW * 0.44f, topPx - pillH * 0.14f),
                    size = Size(pillW * 0.88f, pillH * 0.58f)
                )

                // Tap water ripple ring
                if (rippleT < 0.99f) {
                    val rippleAlpha = (1f - rippleT) * (if (isDark) 0.46f else 0.56f)
                    val rippleOriginX = if (rippleDir >= 0) leftPx + pillW * 0.68f else leftPx + pillW * 0.32f
                    val rippleCenter = Offset(rippleOriginX, topPx + pillH * 0.5f)
                    val currentR = max(pillW, pillH) * (0.18f + 0.78f * rippleT)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0f),
                                Color.White.copy(alpha = rippleAlpha * 0.78f),
                                primaryColor.copy(alpha = rippleAlpha * 0.40f),
                                Color.Transparent
                            ),
                            center = rippleCenter,
                            radius = currentR
                        ),
                        radius = currentR,
                        center = rippleCenter
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = rippleAlpha * 0.6f),
                        radius = currentR * 0.82f,
                        center = rippleCenter,
                        style = Stroke(width = 1.15.dp.toPx())
                    )
                }

                // Soft lower internal reflection
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isDark) 0.08f else 0.25f)
                        ),
                        startY = topPx + pillH * 0.68f,
                        endY = topPx + pillH
                    ),
                    topLeft = Offset(leftPx, topPx + pillH * 0.65f),
                    size = Size(pillW, pillH * 0.35f)
                )
            }
        }

        // Surface-tension meniscus glass rim
        drawPath(
            path = dropletPath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = if (isDark) 0.50f else 0.92f),
                    0.46f to primaryColor.copy(alpha = if (isDark) 0.50f else 0.34f),
                    1.0f to secondaryColor.copy(alpha = if (isDark) 0.30f else 0.22f)
                ),
                startY = topPx,
                endY = topPx + pillH
            ),
            style = Stroke(width = 1.1.dp.toPx())
        )
    }
}

/**
 * Vertical companion of [LiquidWaterGlassHorizontalPill] for landscape/tablet NavigationRail.
 */
@Composable
fun LiquidWaterGlassVerticalPill(
    pagePositionProvider: () -> Float,
    stepHeightPx: Float,
    itemHeightPx: Float,
    targetIndex: Int,
    tapPulse: Int,
    isDark: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    smooth: Boolean,
    isUserDragging: Boolean = false,
    modifier: Modifier = Modifier
) {
    val edgeTop = remember { Animatable(targetIndex.toFloat()) }
    val edgeBottom = remember { Animatable(targetIndex.toFloat() + 1f) }
    val rippleProgress = remember { Animatable(1f) }
    var activeTapJob by remember { mutableStateOf<Job?>(null) }
    var isTapAnimating by remember { mutableStateOf(false) }
    var lastHandledPulse by remember { mutableIntStateOf(tapPulse) }
    var lastTargetIndex by remember { mutableIntStateOf(targetIndex) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(isUserDragging) {
        if (isUserDragging && isTapAnimating) {
            activeTapJob?.cancel()
            activeTapJob = null
            isTapAnimating = false
            val pos = pagePositionProvider()
            edgeTop.snapTo(pos)
            edgeBottom.snapTo(pos + 1f)
            rippleProgress.snapTo(1f)
        }
    }

    LaunchedEffect(tapPulse) {
        if (tapPulse == lastHandledPulse) return@LaunchedEffect
        lastHandledPulse = tapPulse
        val dest = targetIndex.toFloat()
        lastTargetIndex = targetIndex

        if (!smooth || stepHeightPx <= 0f) {
            activeTapJob?.cancel()
            isTapAnimating = false
            edgeTop.snapTo(dest)
            edgeBottom.snapTo(dest + 1f)
            rippleProgress.snapTo(1f)
            return@LaunchedEffect
        }

        val startTop = if (isTapAnimating) min(edgeTop.value, edgeBottom.value - 0.8f) else pagePositionProvider()
        val startBottom = if (isTapAnimating) max(edgeBottom.value, edgeTop.value + 0.8f) else pagePositionProvider() + 1f
        val movingDown = dest >= startTop

        activeTapJob?.cancel()
        activeTapJob = scope.launch {
            isTapAnimating = true
            try {
                edgeTop.snapTo(startTop)
                edgeBottom.snapTo(startBottom)
                rippleProgress.snapTo(0f)

                val leadSpring = spring<Float>(dampingRatio = 0.62f, stiffness = 540f)
                val trailSpring = spring<Float>(dampingRatio = 0.76f, stiffness = 290f)

                coroutineScope {
                    launch {
                        rippleProgress.animateTo(1f, tween(durationMillis = 460, easing = FastOutSlowInEasing))
                    }
                    if (movingDown) {
                        launch { edgeBottom.animateTo(dest + 1f, leadSpring) }
                        launch { edgeTop.animateTo(dest, trailSpring) }
                    } else {
                        launch { edgeTop.animateTo(dest, leadSpring) }
                        launch { edgeBottom.animateTo(dest + 1f, trailSpring) }
                    }
                }
            } finally {
                isTapAnimating = false
            }
        }
    }

    LaunchedEffect(targetIndex) {
        if (targetIndex != lastTargetIndex) {
            lastTargetIndex = targetIndex
            if (!isTapAnimating) {
                edgeTop.snapTo(targetIndex.toFloat())
                edgeBottom.snapTo(targetIndex.toFloat() + 1f)
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (stepHeightPx <= 0f || itemHeightPx <= 0f) return@Canvas
        val w = size.width
        val livePos = if (smooth) pagePositionProvider() else targetIndex.toFloat()
        val topSlots: Float
        val bottomSlots: Float
        if (smooth && isTapAnimating) {
            topSlots = min(edgeTop.value, edgeBottom.value - 0.78f)
            bottomSlots = max(edgeBottom.value, edgeTop.value + 0.78f)
        } else {
            topSlots = livePos
            bottomSlots = livePos + 1f
        }

        val gapPx = (stepHeightPx - itemHeightPx).coerceAtLeast(0f)
        val topPx = (topSlots * stepHeightPx).coerceAtLeast(0f)
        val bottomPx = (bottomSlots * stepHeightPx - gapPx).coerceIn(topPx + 20f, size.height)
        val pillH = bottomPx - topPx
        val stretch = ((pillH / itemHeightPx) - 1f).coerceIn(0f, 0.85f)
        val hInset = w * (stretch * 0.08f)
        val pillW = (w - hInset * 2f).coerceAtLeast(16f)
        val cornerR = 18.dp.toPx()

        val dropletPath = Path().apply {
            addRoundRect(
                RoundRect(
                    left = hInset,
                    top = topPx,
                    right = hInset + pillW,
                    bottom = topPx + pillH,
                    radiusX = cornerR,
                    radiusY = cornerR
                )
            )
        }

        drawPath(
            path = dropletPath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to (if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.84f)),
                    0.5f to primaryColor.copy(alpha = if (isDark) 0.28f else 0.16f),
                    1.0f to secondaryColor.copy(alpha = if (isDark) 0.20f else 0.11f)
                ),
                startY = topPx,
                endY = topPx + pillH
            )
        )

        val rt = rippleProgress.value
        if (smooth && rt < 0.99f) {
            clipPath(dropletPath) {
                val rAlpha = (1f - rt) * (if (isDark) 0.42f else 0.52f)
                drawCircle(
                    color = Color.White.copy(alpha = rAlpha),
                    radius = max(pillW, pillH) * (0.2f + 0.8f * rt),
                    center = Offset(w / 2f, topPx + pillH / 2f),
                    style = Stroke(width = 1.15.dp.toPx())
                )
            }
        }

        drawPath(
            path = dropletPath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = if (isDark) 0.50f else 0.90f),
                    0.5f to primaryColor.copy(alpha = if (isDark) 0.50f else 0.34f),
                    1.0f to secondaryColor.copy(alpha = if (isDark) 0.30f else 0.20f)
                ),
                startY = topPx,
                endY = topPx + pillH
            ),
            style = Stroke(width = 1.1.dp.toPx())
        )
    }
}
