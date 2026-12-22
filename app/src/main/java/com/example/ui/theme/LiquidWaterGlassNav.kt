package com.example.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws a refractive liquid-glass water droplet capsule that stretches organically
 * as it glides horizontally between items (leading edge leads, trailing edge follows),
 * preserving droplet volume with subtle vertical compression, caustic sheen, meniscus
 * specular rim, and a tap-triggered water ripple wave.
 *
 * Pure draw-phase GPU Canvas — zero layout passes or recompositions per frame.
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
    modifier: Modifier = Modifier
) {
    val edgeLeft = remember { Animatable(targetIndex.toFloat()) }
    val edgeRight = remember { Animatable(targetIndex.toFloat() + 1f) }
    val rippleProgress = remember { Animatable(1f) }
    val rippleDir = remember { floatArrayOf(0f) } // -1 left, +1 right, 0 tap
    val lastTarget = remember { intArrayOf(targetIndex) }
    val lastTapPulse = remember { intArrayOf(tapPulse) }
    val tapMode = remember { booleanArrayOf(false) }

    // On genuine tap (tapPulse incremented), run elastic water-droplet stretch between old & new tabs
    LaunchedEffect(targetIndex, tapPulse) {
        val prev = lastTarget[0]
        val prevPulse = lastTapPulse[0]
        lastTarget[0] = targetIndex
        lastTapPulse[0] = tapPulse

        if (!smooth || itemWidthPx <= 0f) {
            edgeLeft.snapTo(targetIndex.toFloat())
            edgeRight.snapTo(targetIndex.toFloat() + 1f)
            rippleProgress.snapTo(1f)
            tapMode[0] = false
            return@LaunchedEffect
        }

        val isTapTransition = tapPulse != prevPulse && prev != targetIndex
        if (isTapTransition) {
            val movingRight = targetIndex > prev
            rippleDir[0] = if (movingRight) 1f else -1f
            tapMode[0] = true

            // Keep continuity from current live visual position
            val livePos = pagePositionProvider()
            val startLeft = if (abs(edgeLeft.value - livePos) > 0.6f) livePos else edgeLeft.value
            val startRight = if (abs(edgeRight.value - (livePos + 1f)) > 0.6f) livePos + 1f else edgeRight.value
            edgeLeft.snapTo(startLeft)
            edgeRight.snapTo(startRight)
            rippleProgress.snapTo(0f)

            val leadSpring = spring<Float>(dampingRatio = 0.58f, stiffness = 560f)
            val trailSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 260f)

            launch {
                rippleProgress.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
            }
            if (movingRight) {
                launch { edgeRight.animateTo(targetIndex.toFloat() + 1f, leadSpring) }
                launch {
                    edgeLeft.animateTo(targetIndex.toFloat(), trailSpring)
                    tapMode[0] = false
                }
            } else {
                launch { edgeLeft.animateTo(targetIndex.toFloat(), leadSpring) }
                launch {
                    edgeRight.animateTo(targetIndex.toFloat() + 1f, trailSpring)
                    tapMode[0] = false
                }
            }
        } else if (!tapMode[0]) {
            edgeLeft.snapTo(targetIndex.toFloat())
            edgeRight.snapTo(targetIndex.toFloat() + 1f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (itemWidthPx <= 0f) return@Canvas
        val w = size.width
        val h = size.height

        val livePos = if (smooth) pagePositionProvider() else targetIndex.toFloat()
        val frac = (livePos - kotlin.math.floor(livePos.toDouble()).toFloat()).coerceIn(0f, 1f)
        val swipeWave = if (smooth) sin(frac * PI.toFloat()) else 0f

        val rawLeftSlots: Float
        val rawRightSlots: Float
        if (smooth && tapMode[0]) {
            rawLeftSlots = min(edgeLeft.value, edgeRight.value - 0.72f)
            rawRightSlots = max(edgeRight.value, edgeLeft.value + 0.72f)
        } else {
            // Live swipe water stretch: softly elongates during mid-swipe
            val extra = swipeWave * 0.24f
            rawLeftSlots = livePos - extra * 0.5f
            rawRightSlots = livePos + 1f + extra * 0.5f
        }

        val leftPx = (rawLeftSlots * itemWidthPx + horizontalInsetPx).coerceIn(0f, w)
        val rightPx = (rawRightSlots * itemWidthPx - horizontalInsetPx).coerceIn(leftPx + 12f, w)
        val pillW = (rightPx - leftPx).coerceAtLeast(16f)

        // Conservation of volume: slight vertical compression when horizontally stretched
        val basePillW = (itemWidthPx - horizontalInsetPx * 2f).coerceAtLeast(1f)
        val stretchRatio = ((pillW / basePillW) - 1f).coerceIn(0f, 0.9f)
        val vInset = h * (stretchRatio * 0.09f)
        val topPx = vInset
        val pillH = (h - vInset * 2f).coerceAtLeast(16f)
        val cornerR = pillH / 2f

        val rippleT = rippleProgress.value
        val activeGlow = max(stretchRatio * 1.1f, if (rippleT < 1f) (1f - rippleT) * 0.9f else swipeWave * 0.65f)

        // 1) Outer soft caustic glow halo while gliding like water
        if (smooth && activeGlow > 0.02f) {
            val haloPad = (2.dp.toPx()) + activeGlow * 4.dp.toPx()
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0f),
                        primaryColor.copy(alpha = (if (isDark) 0.28f else 0.18f) * activeGlow),
                        secondaryColor.copy(alpha = (if (isDark) 0.20f else 0.12f) * activeGlow),
                        primaryColor.copy(alpha = 0f)
                    ),
                    startX = leftPx - haloPad,
                    endX = rightPx + haloPad
                ),
                topLeft = Offset(leftPx - haloPad, topPx - haloPad * 0.4f),
                size = Size(pillW + haloPad * 2f, pillH + haloPad * 0.8f),
                cornerRadius = CornerRadius(cornerR + haloPad, cornerR + haloPad)
            )
        }

        // 2) Main translucent refractive glass droplet body
        val bodyTop = if (isDark) {
            Color.White.copy(alpha = 0.16f + 0.06f * activeGlow)
        } else {
            Color.White.copy(alpha = 0.84f)
        }
        val bodyMid = primaryColor.copy(alpha = if (isDark) 0.28f else 0.16f)
        val bodyBottom = secondaryColor.copy(alpha = if (isDark) 0.20f else 0.12f)

        val dropletRectPath = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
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
            path = dropletRectPath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to bodyTop,
                    0.42f to bodyMid,
                    1.0f to bodyBottom
                ),
                startY = topPx,
                endY = topPx + pillH
            )
        )

        // 3) Clipped inner water caustic sheen & expanding ripple wave
        if (smooth) {
            clipPath(dropletRectPath) {
                // Moving top specular highlight (slides gently opposite/along flow direction)
                val sheenShift = if (rippleT < 1f) {
                    (rippleT - 0.5f) * rippleDir[0] * pillW * 0.35f
                } else {
                    (frac - 0.5f) * pillW * 0.25f
                }
                val sheenCenter = Offset(leftPx + pillW * 0.5f + sheenShift, topPx + pillH * 0.22f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.30f else 0.65f),
                            Color.White.copy(alpha = 0f)
                        ),
                        center = sheenCenter,
                        radius = max(pillW * 0.52f, pillH * 0.55f)
                    ),
                    topLeft = Offset(sheenCenter.x - pillW * 0.45f, topPx - pillH * 0.15f),
                    size = Size(pillW * 0.90f, pillH * 0.62f)
                )

                // Expanding translucent water ripple ring when tapped
                if (rippleT < 0.99f) {
                    val rippleAlpha = (1f - rippleT) * (if (isDark) 0.48f else 0.58f)
                    val rippleOriginX = if (rippleDir[0] >= 0f) leftPx + pillW * 0.72f else leftPx + pillW * 0.28f
                    val rippleCenter = Offset(rippleOriginX, topPx + pillH * 0.5f)
                    val maxR = max(pillW, pillH) * 0.95f
                    val currentR = maxR * (0.18f + 0.82f * rippleT)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0f),
                                Color.White.copy(alpha = rippleAlpha * 0.8f),
                                primaryColor.copy(alpha = rippleAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = rippleCenter,
                            radius = currentR
                        ),
                        radius = currentR,
                        center = rippleCenter
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = rippleAlpha * 0.65f),
                        radius = currentR * 0.82f,
                        center = rippleCenter,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                // Bottom refractive bounce tint
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isDark) 0.08f else 0.28f)
                        ),
                        startY = topPx + pillH * 0.68f,
                        endY = topPx + pillH
                    ),
                    topLeft = Offset(leftPx, topPx + pillH * 0.65f),
                    size = Size(pillW, pillH * 0.35f)
                )
            }
        }

        // 4) Crisp liquid surface-tension glass rim
        drawPath(
            path = dropletRectPath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = if (isDark) 0.52f else 0.92f),
                    0.45f to primaryColor.copy(alpha = if (isDark) 0.52f else 0.34f),
                    1.0f to secondaryColor.copy(alpha = if (isDark) 0.32f else 0.22f)
                ),
                startY = topPx,
                endY = topPx + pillH
            ),
            style = Stroke(width = 1.15.dp.toPx())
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
    modifier: Modifier = Modifier
) {
    val edgeTop = remember { Animatable(targetIndex.toFloat()) }
    val edgeBottom = remember { Animatable(targetIndex.toFloat() + 1f) }
    val rippleProgress = remember { Animatable(1f) }
    val lastTarget = remember { intArrayOf(targetIndex) }
    val lastTapPulse = remember { intArrayOf(tapPulse) }
    val tapMode = remember { booleanArrayOf(false) }

    LaunchedEffect(targetIndex, tapPulse) {
        val prev = lastTarget[0]
        val prevPulse = lastTapPulse[0]
        lastTarget[0] = targetIndex
        lastTapPulse[0] = tapPulse
        if (!smooth || stepHeightPx <= 0f) {
            edgeTop.snapTo(targetIndex.toFloat())
            edgeBottom.snapTo(targetIndex.toFloat() + 1f)
            rippleProgress.snapTo(1f)
            tapMode[0] = false
            return@LaunchedEffect
        }
        val isTapTransition = tapPulse != prevPulse && prev != targetIndex
        if (isTapTransition) {
            val movingDown = targetIndex > prev
            tapMode[0] = true
            rippleProgress.snapTo(0f)

            val leadSpring = spring<Float>(dampingRatio = 0.60f, stiffness = 540f)
            val trailSpring = spring<Float>(dampingRatio = 0.73f, stiffness = 270f)

            launch {
                rippleProgress.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
            }
            if (movingDown) {
                launch { edgeBottom.animateTo(targetIndex.toFloat() + 1f, leadSpring) }
                launch {
                    edgeTop.animateTo(targetIndex.toFloat(), trailSpring)
                    tapMode[0] = false
                }
            } else {
                launch { edgeTop.animateTo(targetIndex.toFloat(), leadSpring) }
                launch {
                    edgeBottom.animateTo(targetIndex.toFloat() + 1f, trailSpring)
                    tapMode[0] = false
                }
            }
        } else if (!tapMode[0]) {
            edgeTop.snapTo(targetIndex.toFloat())
            edgeBottom.snapTo(targetIndex.toFloat() + 1f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (stepHeightPx <= 0f || itemHeightPx <= 0f) return@Canvas
        val w = size.width
        val livePos = if (smooth) pagePositionProvider() else targetIndex.toFloat()
        val topSlots: Float
        val bottomSlots: Float
        if (smooth && tapMode[0]) {
            topSlots = min(edgeTop.value, edgeBottom.value - 0.75f)
            bottomSlots = max(edgeBottom.value, edgeTop.value + 0.75f)
        } else {
            topSlots = livePos
            bottomSlots = livePos + 1f
        }

        val gapPx = (stepHeightPx - itemHeightPx).coerceAtLeast(0f)
        val topPx = topSlots * stepHeightPx
        val bottomPx = (bottomSlots * stepHeightPx - gapPx).coerceAtLeast(topPx + 20f)
        val pillH = bottomPx - topPx
        val stretch = ((pillH / itemHeightPx) - 1f).coerceIn(0f, 0.9f)
        val hInset = w * (stretch * 0.08f)
        val pillW = (w - hInset * 2f).coerceAtLeast(16f)
        val cornerR = 18.dp.toPx()

        val dropletPath = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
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
                val center = Offset(w / 2f, topPx + pillH / 2f)
                drawCircle(
                    color = Color.White.copy(alpha = rAlpha),
                    radius = max(pillW, pillH) * (0.2f + 0.8f * rt),
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx())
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
