package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MinimalSplashScreen(
    smoothAnimations: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    val emblemAlpha = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(if (smoothAnimations) 0.78f else 1f) }
    val ringScale = remember { Animatable(if (smoothAnimations) 0.65f else 1f) }
    val ringAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(if (smoothAnimations) 22f else 0f) }
    val accentWidth = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (smoothAnimations) {
            launch {
                emblemAlpha.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
            }
            launch {
                emblemScale.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
            }
            launch {
                delay(60)
                ringAlpha.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
            }
            launch {
                delay(60)
                ringScale.animateTo(1f, tween(durationMillis = 620, easing = FastOutSlowInEasing))
            }
            launch {
                delay(180)
                textAlpha.animateTo(1f, tween(durationMillis = 400, easing = FastOutSlowInEasing))
            }
            launch {
                delay(180)
                textOffsetY.animateTo(0f, tween(durationMillis = 460, easing = FastOutSlowInEasing))
            }
            launch {
                delay(320)
                accentWidth.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
            }
            delay(1150)
        } else {
            emblemAlpha.snapTo(1f)
            ringAlpha.snapTo(1f)
            textAlpha.snapTo(1f)
            accentWidth.snapTo(1f)
            delay(380)
        }
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .safeDrawingPadding()
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(104.dp),
                contentAlignment = Alignment.Center
            ) {
                // Minimal expanding outer hairline ring (no gradient)
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .graphicsLayer {
                            scaleX = ringScale.value
                            scaleY = ringScale.value
                            alpha = ringAlpha.value
                        }
                        .border(
                            width = 1.dp,
                            color = cs.primary.copy(alpha = 0.22f),
                            shape = CircleShape
                        )
                )
                // Flat tinted emblem badge
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            scaleX = emblemScale.value
                            scaleY = emblemScale.value
                            alpha = emblemAlpha.value
                        }
                        .clip(CircleShape)
                        .background(cs.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_notification),
                        contentDescription = stringResource(id = R.string.app_name),
                        tint = cs.primary,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp
                ),
                color = cs.onBackground,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetY.value
                }
            )

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .width((36f * accentWidth.value).dp)
                    .height(2.dp)
                    .alpha(textAlpha.value)
                    .clip(RoundedCornerShape(1.dp))
                    .background(cs.primary.copy(alpha = 0.65f))
            )
        }
    }
}
