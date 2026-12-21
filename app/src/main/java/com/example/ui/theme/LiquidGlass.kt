package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Shared spring specification for navigation bar and category pill sliding indicators.
 */
val HarmoniSlideSpring = spring<Dp>(
    dampingRatio = 0.80f,
    stiffness = 460f
)

/**
 * Clean solid Liquid Glass backdrop without gradients.
 */
@Composable
fun LiquidAuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalLiquidGlassConfig.current
    val cs = MaterialTheme.colorScheme
    val isDark = config.isDark

    val baseColor = when {
        config.useCustomAurora -> cs.background
        isDark -> ObsidianBackgroundDark
        else -> MistBackgroundLight
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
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
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.975f else 1f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "glass_scale"
        )
        Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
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
    } else {
        Modifier.clip(shape)
    }

    Column(
        modifier = modifier
            .then(scaleModifier)
            .then(clickableModifier)
            .background(fillColor, shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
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

    val targetXDp = with(density) { (activeBounds?.xPx ?: 0f).toDp() }
    val targetWidthDp = with(density) { (activeBounds?.widthPx ?: 0f).toDp() }
    val targetHeightDp = with(density) { (activeBounds?.heightPx ?: 0f).toDp() }

    val pillX by animateDpAsState(
        targetValue = targetXDp,
        animationSpec = if (smooth) HarmoniSlideSpring else tween(0),
        label = "seg_pill_x"
    )
    val pillW by animateDpAsState(
        targetValue = targetWidthDp,
        animationSpec = if (smooth) HarmoniSlideSpring else tween(0),
        label = "seg_pill_w"
    )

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

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(containerBg)
            .border(1.dp, containerBorder, RoundedCornerShape(22.dp))
            .padding(4.dp)
    ) {
        val innerWidth = maxWidth
        val useWeighted = tabs.size == 2
        val trackModifier = if (useWeighted) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .horizontalScroll(scrollState)
                .widthIn(min = innerWidth)
        }

        Box(modifier = trackModifier) {
            // Sliding capsule indicator behind labels
            if (activeBounds != null && pillW > 0.dp && targetHeightDp > 0.dp) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(pillX.roundToPx(), 0) }
                        .width(pillW)
                        .height(targetHeightDp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(pillBg)
                        .then(
                            if (pillBorder != Color.Transparent) {
                                Modifier.border(1.dp, pillBorder, RoundedCornerShape(18.dp))
                            } else Modifier
                        )
                )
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
