package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
 * Core translucent flat Liquid Glass surface with crisp solid border
 * and optional spring press feedback (no gradients).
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

    val fillColor = if (isLite) {
        tintColor?.copy(alpha = 1f) ?: cs.surface
    } else {
        val fillAlpha = if (isDark) (0.28f + 0.34f * intensity) else (0.58f + 0.34f * intensity)
        val baseFill = tintColor ?: if (isDark) Color(0xFF132038) else Color.White
        baseFill.copy(alpha = fillAlpha)
    }

    val borderColor = if (isLite) {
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
    val isLite = config.liteMode
    val intensity = config.intensity.coerceIn(0f, 1f)
    val isGlassActive = !isLite && intensity > 0.35f

    val containerBg = when {
        isLite -> cs.surfaceContainerHigh
        config.isDark && isGlassActive -> Color(0xFF0E1B31).copy(alpha = 0.28f + 0.34f * intensity)
        config.isDark -> cs.surfaceContainerHigh
        isGlassActive -> Color.White.copy(alpha = 0.38f + 0.36f * intensity)
        else -> cs.surfaceContainerHigh
    }
    val containerBorder = when {
        isLite -> cs.outlineVariant.copy(alpha = 0.55f)
        config.isDark && isGlassActive -> Color.White.copy(alpha = 0.12f + 0.14f * intensity)
        config.isDark -> cs.outlineVariant.copy(alpha = 0.35f)
        isGlassActive -> Color.White.copy(alpha = 0.65f + 0.28f * intensity)
        else -> cs.outlineVariant.copy(alpha = 0.45f)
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
        val rowModifier = if (useWeighted) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .horizontalScroll(rememberScrollState())
                .widthIn(min = innerWidth)
        }

        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, title ->
                val selected = index == selectedIndex
                val targetBg = when {
                    selected && isGlassActive && config.isDark -> cs.primary.copy(alpha = 0.30f + 0.28f * intensity)
                    selected && isGlassActive -> Color.White.copy(alpha = 0.72f + 0.22f * intensity)
                    selected -> cs.primary
                    else -> Color.Transparent
                }
                val targetBorder = when {
                    selected && isGlassActive && config.isDark -> cs.primary.copy(alpha = 0.65f)
                    selected && isGlassActive -> cs.primary.copy(alpha = 0.28f)
                    else -> Color.Transparent
                }
                val targetFg = when {
                    selected && isGlassActive && config.isDark -> Color.White
                    selected && isGlassActive -> cs.primary
                    selected -> cs.onPrimary
                    else -> cs.onSurfaceVariant
                }

                val chipBg = if (isLite || !config.smoothAnimations) {
                    targetBg
                } else {
                    animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = tween(220),
                        label = "tab_bg"
                    ).value
                }
                val chipBorder = if (isLite || !config.smoothAnimations) {
                    targetBorder
                } else {
                    animateColorAsState(
                        targetValue = targetBorder,
                        animationSpec = tween(220),
                        label = "tab_border"
                    ).value
                }
                val chipFg = if (isLite || !config.smoothAnimations) {
                    targetFg
                } else {
                    animateColorAsState(
                        targetValue = targetFg,
                        animationSpec = tween(220),
                        label = "tab_fg"
                    ).value
                }
                val tabScaleModifier = if (isLite || !config.smoothAnimations) {
                    Modifier
                } else {
                    val chipScale by animateFloatAsState(
                        targetValue = if (selected) 1.0f else 0.97f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "tab_scale"
                    )
                    Modifier.graphicsLayer {
                        scaleX = chipScale
                        scaleY = chipScale
                    }
                }

                Box(
                    modifier = (if (useWeighted) Modifier.weight(1f) else Modifier)
                        .then(tabScaleModifier)
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(chipBg)
                        .border(
                            width = if (selected && isGlassActive) 1.dp else 0.dp,
                            color = chipBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelect(index) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("${tagPrefix}_${index}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = chipFg,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

