package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Shared spring specification for navigation bar and category pill sliding indicators.
 */
val HarmoniSlideSpring = spring<Dp>(
    dampingRatio = 0.80f,
    stiffness = 460f
)

private val HarmoniSlideFloatSpring = spring<Float>(
    dampingRatio = 0.82f,
    stiffness = 500f
)
private val SegmentedTrackShape = RoundedCornerShape(22.dp)
private val SegmentedPillShape = RoundedCornerShape(18.dp)

/**
 * Clean Liquid Glass backdrop with a non-blocking, draw-phase glowing Material You
 * accent aura that tracks touch gestures across the screen (zero recompositions, zero lag).
 */
@Composable
fun LiquidAuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalLiquidGlassConfig.current
    val cs = MaterialTheme.colorScheme
    val isDark = config.isDark
    val glowEnabled = !config.liteMode && config.smoothAnimations
    val intensity = config.intensity.coerceIn(0f, 1f)

    val baseColor = when {
        config.useCustomAurora -> cs.background
        isDark -> ObsidianBackgroundDark
        else -> MistBackgroundLight
    }

    val touchPos = remember { mutableStateOf(Offset.Unspecified) }
    val glowAlpha = remember { Animatable(0f) }
    val glowScope = rememberCoroutineScope()

    val glowModifier = if (glowEnabled) {
        Modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    touchPos.value = down.position
                    glowScope.launch {
                        glowAlpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                        )
                    }
                    do {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val active = event.changes.firstOrNull { it.pressed }
                        if (active != null) {
                            touchPos.value = active.position
                        }
                    } while (event.changes.any { it.pressed })
                    glowScope.launch {
                        glowAlpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                        )
                    }
                }
            }
            .drawWithContent {
                val a = glowAlpha.value
                val p = touchPos.value
                if (a > 0.005f && p != Offset.Unspecified) {
                    val radius = max(size.width, size.height) * 0.42f
                    val primaryStrength = (if (isDark) 0.22f else 0.14f) * (0.55f + 0.45f * intensity) * a
                    val secondaryStrength = (if (isDark) 0.11f else 0.07f) * (0.55f + 0.45f * intensity) * a
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to cs.primary.copy(alpha = primaryStrength),
                                0.42f to cs.secondary.copy(alpha = secondaryStrength),
                                1.0f to Color.Transparent
                            ),
                            center = p,
                            radius = radius
                        ),
                        radius = radius,
                        center = p
                    )
                }
                drawContent()
            }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
            .then(glowModifier)
    ) {
        content()
    }
}

/**
 * Core translucent flat Liquid Glass surface with crisp solid border,
 * safe tint compositing (preserves text contrast in light, dark, and lite modes),
 * and optional spring press feedback.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val config = LocalLiquidGlassConfig.current
    val cs = MaterialTheme.colorScheme
    val isDark = config.isDark
    val intensity = config.intensity
    val isLite = config.liteMode

    val baseSurface = if (isLite) {
        cs.surface
    } else {
        val fillAlpha = if (isDark) (0.38f + 0.30f * intensity) else (0.72f + 0.22f * intensity)
        (if (isDark) Color(0xFF132038) else Color.White).copy(alpha = fillAlpha)
    }

    val fillColor = if (tintColor != null) {
        // Safely composite tintColor over the base surface so caller alpha is respected
        // and text using cs.onSurface / cs.onSurfaceVariant always remains clearly readable.
        val maxTintAlpha = if (isDark) 0.20f else 0.13f
        val effectiveAlpha = if (tintColor.alpha >= 0.99f) {
            if (isDark) 0.16f else 0.10f
        } else {
            tintColor.alpha.coerceIn(0f, maxTintAlpha)
        }
        val tintedBase = if (isLite) cs.surface else (if (isDark) Color(0xFF132038) else Color.White)
        val blended = tintColor.copy(alpha = effectiveAlpha).compositeOver(tintedBase)
        if (isLite) blended else blended.copy(alpha = baseSurface.alpha.coerceAtLeast(0.84f))
    } else {
        baseSurface
    }

    val borderColor = if (tintColor != null && tintColor.alpha > 0f) {
        tintColor.copy(alpha = if (isDark) 0.34f else 0.24f)
    } else if (isLite) {
        cs.outlineVariant.copy(alpha = 0.55f)
    } else if (isDark) {
        Color.White.copy(alpha = 0.10f + 0.10f * intensity)
    } else {
        cs.outlineVariant.copy(alpha = 0.38f + 0.22f * intensity)
    }

    val interactionSource = if (onClick != null && !isLite && config.smoothAnimations) {
        remember { MutableInteractionSource() }
    } else null

    val scaleModifier = if (interactionSource != null) {
        val isPressed by interactionSource.collectIsPressedAsState()
        // Short 50ms confirmation prevents rapid horizontal pager drags starting on top of cards
        // from triggering wasteful press-down/spring-back animations during the first drag frames.
        var confirmedPress by remember { mutableStateOf(false) }
        LaunchedEffect(isPressed) {
            if (isPressed) {
                delay(50L)
                confirmedPress = true
            } else {
                confirmedPress = false
            }
        }
        val scaleState = animateFloatAsState(
            targetValue = if (confirmedPress) 0.975f else 1f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "glass_scale"
        )
        Modifier.graphicsLayer {
            val s = scaleState.value
            if (s != 1f) {
                scaleX = s
                scaleY = s
            }
        }
    } else {
        Modifier
    }

    val clickableModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            )
    } else if (padding == 0.dp) {
        Modifier.clip(shape)
    } else {
        Modifier
    }

    // Card-local glowing Material You accent spotlight & luminous rim highlight on touch
    val cardGlowModifier = if (onClick != null && !isLite && config.smoothAnimations) {
        val localTouch = remember { mutableStateOf(Offset.Unspecified) }
        val localGlowAlpha = remember { Animatable(0f) }
        val localScope = rememberCoroutineScope()
        val glowPrimary = cs.primary
        val glowSecondary = cs.secondary
        val glowRadiusFallback = with(LocalDensity.current) { 180.dp.toPx() }
        val glowStrokePx = with(LocalDensity.current) { 1.4.dp.toPx() }

        Modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    localTouch.value = down.position
                    localScope.launch {
                        localGlowAlpha.animateTo(1f, tween(90, easing = FastOutSlowInEasing))
                    }
                    do {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val active = event.changes.firstOrNull { it.pressed }
                        if (active != null) {
                            localTouch.value = active.position
                        }
                    } while (event.changes.any { it.pressed })
                    localScope.launch {
                        localGlowAlpha.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
                    }
                }
            }
            .drawWithContent {
                drawContent()
                val a = localGlowAlpha.value
                val p = localTouch.value
                if (a > 0.008f && p != Offset.Unspecified) {
                    val r = max(size.width, size.height).coerceAtLeast(glowRadiusFallback) * 0.85f
                    val centerAlpha = (if (isDark) 0.24f else 0.16f) * (0.5f + 0.5f * intensity) * a
                    val rimAlpha = (if (isDark) 0.65f else 0.45f) * a
                    drawRect(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to glowPrimary.copy(alpha = centerAlpha),
                                0.5f to glowSecondary.copy(alpha = centerAlpha * 0.4f),
                                1.0f to Color.Transparent
                            ),
                            center = p,
                            radius = r
                        )
                    )
                    val outline = shape.createOutline(size, layoutDirection, this)
                    drawOutline(
                        outline = outline,
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to glowPrimary.copy(alpha = rimAlpha),
                                0.65f to glowSecondary.copy(alpha = rimAlpha * 0.35f),
                                1.0f to Color.Transparent
                            ),
                            center = p,
                            radius = r * 0.9f
                        ),
                        style = Stroke(width = glowStrokePx)
                    )
                }
            }
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .then(scaleModifier)
            .then(clickableModifier)
            .background(fillColor, shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .then(cardGlowModifier)
            .padding(padding),
        content = content
    )
}

@Composable
fun LiquidGlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.15f))
            .border(0.8.dp, color.copy(alpha = 0.32f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class TabBounds(val xPx: Float, val widthPx: Float, val heightPx: Float)

/**
 * Category segmented tabs with a single unified sliding pill indicator
 * matching the bottom navigation bar animation. Responds immediately on tap
 * without sluggish per-tab color tweens.
 */
@Composable
fun LiquidGlassSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "subtab"
) {
    val config = LocalLiquidGlassConfig.current
    val cs = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val isLite = config.liteMode
    val smooth = !isLite && config.smoothAnimations
    val intensity = config.intensity.coerceIn(0f, 1f)
    val isGlassActive = !isLite && intensity > 0.35f
    val safeIndex = selectedIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))

    val containerBg = when {
        isLite -> cs.surfaceContainerHigh
        config.isDark && isGlassActive -> Color(0xFF0E1B31).copy(alpha = 0.42f + 0.30f * intensity)
        config.isDark -> cs.surfaceContainerHigh
        isGlassActive -> Color.White.copy(alpha = 0.54f + 0.30f * intensity)
        else -> cs.surfaceContainerHigh
    }
    val containerBorder = when {
        isLite -> cs.outlineVariant.copy(alpha = 0.55f)
        config.isDark && isGlassActive -> Color.White.copy(alpha = 0.14f + 0.12f * intensity)
        config.isDark -> cs.outlineVariant.copy(alpha = 0.35f)
        isGlassActive -> Color.White.copy(alpha = 0.72f + 0.22f * intensity)
        else -> cs.outlineVariant.copy(alpha = 0.45f)
    }
    val pillBg = when {
        isGlassActive && config.isDark -> cs.primary.copy(alpha = 0.28f + 0.24f * intensity)
        isGlassActive -> cs.primary.copy(alpha = 0.14f)
        else -> cs.primary
    }
    val pillBorder = when {
        isGlassActive && config.isDark -> cs.primary.copy(alpha = 0.55f)
        isGlassActive -> cs.primary.copy(alpha = 0.32f)
        else -> Color.Transparent
    }

    val scrollState = rememberScrollState()
    val boundsMap = remember(tabs.size) { mutableStateMapOf<Int, TabBounds>() }
    val activeBounds = boundsMap[safeIndex]

    val targetLeftPx = activeBounds?.xPx ?: 0f
    val targetRightPx = (activeBounds?.xPx ?: 0f) + (activeBounds?.widthPx ?: 0f)
    val targetHeightPx = activeBounds?.heightPx ?: 0f
    val targetHeightDp = with(density) { targetHeightPx.toDp() }

    val edgeLeft = remember { Animatable(targetLeftPx) }
    val edgeRight = remember { Animatable(targetRightPx) }
    val rippleProgress = remember { Animatable(1f) }
    val lastTabIndex = remember { intArrayOf(safeIndex) }
    val moveDir = remember { floatArrayOf(1f) }

    LaunchedEffect(safeIndex, targetLeftPx, targetRightPx, smooth) {
        if (targetRightPx <= targetLeftPx) return@LaunchedEffect
        val prev = lastTabIndex[0]
        lastTabIndex[0] = safeIndex
        if (!smooth || edgeRight.value <= edgeLeft.value) {
            edgeLeft.snapTo(targetLeftPx)
            edgeRight.snapTo(targetRightPx)
            rippleProgress.snapTo(1f)
            return@LaunchedEffect
        }
        if (prev != safeIndex) {
            val movingRight = safeIndex > prev
            moveDir[0] = if (movingRight) 1f else -1f
            rippleProgress.snapTo(0f)
            val leadSpring = spring<Float>(dampingRatio = 0.60f, stiffness = 560f)
            val trailSpring = spring<Float>(dampingRatio = 0.74f, stiffness = 270f)
            launch {
                rippleProgress.animateTo(1f, tween(durationMillis = 440, easing = FastOutSlowInEasing))
            }
            if (movingRight) {
                launch { edgeRight.animateTo(targetRightPx, leadSpring) }
                launch { edgeLeft.animateTo(targetLeftPx, trailSpring) }
            } else {
                launch { edgeLeft.animateTo(targetLeftPx, leadSpring) }
                launch { edgeRight.animateTo(targetRightPx, trailSpring) }
            }
        } else {
            edgeLeft.snapTo(targetLeftPx)
            edgeRight.snapTo(targetRightPx)
        }
    }

    // Keep the selected tab comfortably scrolled into view for scrollable tab strips
    LaunchedEffect(safeIndex, activeBounds) {
        if (tabs.size > 2 && activeBounds != null) {
            val viewport = scrollState.viewportSize
            if (viewport > 0) {
                val targetScroll = (activeBounds.xPx + activeBounds.widthPx / 2f - viewport / 2f)
                    .roundToInt()
                    .coerceIn(0, scrollState.maxValue)
                if (smooth) {
                    scrollState.animateScrollTo(targetScroll, tween(220))
                } else {
                    scrollState.scrollTo(targetScroll)
                }
            }
        }
    }

    var trackWidthPx by remember { mutableIntStateOf(0) }
    val innerWidth = with(density) { trackWidthPx.toDp() }
    val useWeighted = tabs.size == 2
    val trackModifier = if (useWeighted) {
        Modifier.fillMaxWidth()
    } else {
        Modifier
            .horizontalScroll(scrollState)
            .let { if (innerWidth > 0.dp) it.widthIn(min = innerWidth) else it }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(SegmentedTrackShape)
            .background(containerBg)
            .border(1.dp, containerBorder, SegmentedTrackShape)
            .padding(4.dp)
            .onSizeChanged { size ->
                if (size.width > 0 && size.width != trackWidthPx) {
                    trackWidthPx = size.width
                }
            }
    ) {
        Box(modifier = trackModifier) {
            // Water-like refractive glass sliding droplet behind tab labels (GPU Canvas)
            if (activeBounds != null && targetHeightDp > 0.dp) {
                val pillPrimary = cs.primary
                val pillSecondary = cs.secondary
                val isDarkTheme = config.isDark
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .matchParentSize()
                ) {
                    val l = kotlin.math.min(edgeLeft.value, edgeRight.value - 24f).coerceAtLeast(0f)
                    val r = kotlin.math.max(edgeRight.value, l + 24f).coerceAtMost(size.width)
                    val pillW = (r - l).coerceAtLeast(24f)
                    val pillH = size.height
                    val corner = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                    val rt = rippleProgress.value

                    if (!isGlassActive) {
                        drawRoundRect(
                            color = pillBg,
                            topLeft = Offset(l, 0f),
                            size = androidx.compose.ui.geometry.Size(pillW, pillH),
                            cornerRadius = corner
                        )
                    } else {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to (if (isDarkTheme) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.85f)),
                                    0.48f to pillPrimary.copy(alpha = if (isDarkTheme) 0.30f else 0.15f),
                                    1.0f to pillSecondary.copy(alpha = if (isDarkTheme) 0.22f else 0.10f)
                                )
                            ),
                            topLeft = Offset(l, 0f),
                            size = androidx.compose.ui.geometry.Size(pillW, pillH),
                            cornerRadius = corner
                        )
                        if (smooth && rt < 0.99f) {
                            val rAlpha = (1f - rt) * (if (isDarkTheme) 0.42f else 0.52f)
                            val cx = if (moveDir[0] >= 0f) l + pillW * 0.7f else l + pillW * 0.3f
                            drawCircle(
                                color = Color.White.copy(alpha = rAlpha),
                                radius = max(pillW, pillH) * (0.15f + 0.6f * rt),
                                center = Offset(cx, pillH * 0.5f),
                                style = Stroke(width = 1.1.dp.toPx())
                            )
                        }
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = if (isDarkTheme) 0.46f else 0.90f),
                                    0.5f to pillPrimary.copy(alpha = if (isDarkTheme) 0.50f else 0.34f),
                                    1.0f to pillSecondary.copy(alpha = if (isDarkTheme) 0.28f else 0.20f)
                                )
                            ),
                            topLeft = Offset(l, 0f),
                            size = androidx.compose.ui.geometry.Size(pillW, pillH),
                            cornerRadius = corner,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }

            Row(
                modifier = if (useWeighted) Modifier.fillMaxWidth() else Modifier.widthIn(min = innerWidth),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, title ->
                    val selected = index == safeIndex
                    val fgColor = when {
                        selected && isGlassActive && config.isDark -> Color.White
                        selected && isGlassActive -> cs.primary
                        selected -> cs.onPrimary
                        else -> cs.onSurfaceVariant
                    }

                    Box(
                        modifier = (if (useWeighted) Modifier.weight(1f) else Modifier)
                            .onGloballyPositioned { coords ->
                                val x = coords.positionInParent().x
                                val w = coords.size.width.toFloat()
                                val h = coords.size.height.toFloat()
                                val prev = boundsMap[index]
                                if (prev == null ||
                                    abs(prev.xPx - x) > 0.75f ||
                                    abs(prev.widthPx - w) > 0.75f ||
                                    abs(prev.heightPx - h) > 0.75f
                                ) {
                                    boundsMap[index] = TabBounds(x, w, h)
                                }
                            }
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { if (index != selectedIndex) onSelect(index) }
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("${tagPrefix}_${index}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = fgColor,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Snappy direction-aware tab content transition with zero fade-in delay so
 * tapping categories feels instant and cohesive across all screens.
 */
@Composable
fun HarmoniTabTransition(
    targetIndex: Int,
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit
) {
    val config = LocalLiquidGlassConfig.current
    if (config.liteMode || !config.smoothAnimations) {
        Box(modifier = modifier) {
            content(targetIndex)
        }
        return
    }

    AnimatedContent(
        targetState = targetIndex,
        transitionSpec = {
            val forward = targetState > initialState
            val slideIn = slideInHorizontally(animationSpec = tween(170)) { width ->
                val offset = (width * 0.08f).roundToInt()
                if (forward) offset else -offset
            } + fadeIn(animationSpec = tween(150))
            val slideOut = slideOutHorizontally(animationSpec = tween(110)) { width ->
                val offset = (width * 0.06f).roundToInt()
                if (forward) -offset else offset
            } + fadeOut(animationSpec = tween(90))
            slideIn togetherWith slideOut
        },
        modifier = modifier,
        label = label
    ) { index ->
        content(index)
    }
}
