package com.dhruvanbhalara.dozetap.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.ui.theme.LocalDozeTapSemanticColors
import com.dhruvanbhalara.dozetap.ui.util.DialGaugeHelper

/**
 * An interactive circular dial gauge with a sweeping gradient arc, tick marks, and ambient aura.
 *
 * @param currentTimeoutMs Active timeout duration in milliseconds.
 * @param isKeepScreenOnActive True when keep screen on wake lock is active.
 * @param modifier Modifier applied to the outer dial container.
 * @param size Diameter of the dial gauge.
 * @param strokeWidth Thickness of the gauge progress track.
 * @param content Composable rendered in the center of the gauge.
 */
@Composable
fun DialGauge(
    currentTimeoutMs: Int,
    isKeepScreenOnActive: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    strokeWidth: Dp = 12.dp,
    content: @Composable () -> Unit
) {
    val targetProgress = DialGaugeHelper.calculateProgress(currentTimeoutMs)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "dialProgressAnimation"
    )

    // Breathing aura animation for active wake-lock
    val infiniteTransition = rememberInfiniteTransition(label = "dialAuraTransition")
    val auraScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraScale"
    )
    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraAlpha"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
    val tickColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val activeTickColor = MaterialTheme.colorScheme.primary
    val auraColor = if (isKeepScreenOnActive) {
        LocalDozeTapSemanticColors.current.activeKeepScreenOn
    } else {
        primaryColor
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer ambient breathing aura (visible when active)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (isKeepScreenOnActive) auraScale else 1.0f
                    scaleY = if (isKeepScreenOnActive) auraScale else 1.0f
                    alpha = if (isKeepScreenOnActive) auraAlpha else 0.15f
                }
        ) {
            val auraBrush = Brush.radialGradient(
                colors = listOf(
                    auraColor.copy(alpha = 0.45f),
                    auraColor.copy(alpha = 0.15f),
                    Color.Transparent
                ),
                center = center,
                radius = this.size.minDimension / 2f
            )
            drawCircle(brush = auraBrush)
        }

        // Circular Gauge Canvas Track, Sweep Arc, and Ticks
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(strokeWidth / 2)
        ) {
            val canvasSize = this.size.minDimension
            val radius = (canvasSize - strokeWidth.toPx()) / 2f
            val arcSize = Size(radius * 2, radius * 2)
            val arcTopLeft = Offset((this.size.width - arcSize.width) / 2f, (this.size.height - arcSize.height) / 2f)

            val startAngle = 145f
            val totalSweepAngle = 250f
            val strokePx = strokeWidth.toPx()

            // 1. Draw background arc track
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = totalSweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // 2. Draw active progress gradient sweep arc
            val activeSweep = (animatedProgress.coerceIn(0.01f, 1.0f)) * totalSweepAngle
            val gradientColors = listOf(
                primaryColor,
                secondaryColor,
                tertiaryColor
            )
            val sweepBrush = Brush.sweepGradient(
                colors = gradientColors,
                center = center
            )

            drawArc(
                brush = sweepBrush,
                startAngle = startAngle,
                sweepAngle = activeSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // 3. Draw tick marks for preset intervals
            val presets = TimeoutOption.DEFAULT_PRESETS
            val tickRadius = radius + (strokePx * 0.85f)

            for (i in presets.indices) {
                val tickAngle = DialGaugeHelper.calculateTickAngle(
                    index = i,
                    totalSteps = presets.size,
                    startAngle = startAngle,
                    totalSweep = totalSweepAngle
                )
                val (tickX, tickY) = DialGaugeHelper.calculateTickPosition(
                    centerX = center.x,
                    centerY = center.y,
                    radius = tickRadius,
                    angleDegrees = tickAngle
                )

                val isPassed = (i.toFloat() / (presets.size - 1)) <= (animatedProgress + 0.05f)
                val dotColor = if (isPassed) activeTickColor else tickColor
                val dotRadius = if (isPassed) 3.5.dp.toPx() else 2.dp.toPx()

                drawCircle(
                    color = dotColor,
                    radius = dotRadius,
                    center = Offset(tickX, tickY)
                )
            }

            // 4. Draw glowing indicator tip at active sweep end
            val headAngle = startAngle + activeSweep
            val (headX, headY) = DialGaugeHelper.calculateTickPosition(
                centerX = center.x,
                centerY = center.y,
                radius = radius,
                angleDegrees = headAngle
            )
            drawCircle(
                color = Color.White,
                radius = strokePx * 0.35f,
                center = Offset(headX, headY)
            )
        }

        // Center Content (Timer display, label, subtext)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(strokeWidth * 2)
        ) {
            content()
        }
    }
}
