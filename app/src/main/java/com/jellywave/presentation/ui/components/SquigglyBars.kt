package com.jellywave.presentation.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animated equalizer bars (Material You Expressive).
 *
 * - 4 bars animate up/down when [isPlaying] is true.
 * - When paused, bars are rendered at a static 30% height.
 * - Each bar has a staggered phase offset for a natural, non-synchronized look.
 */
@Composable
fun SquigglyBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 4,
    barColor: Color = MaterialTheme.colorScheme.primary,
    barWidth: Dp = 3.dp,
    totalWidth: Dp = 20.dp,
    totalHeight: Dp = 20.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "equalizerBars")
    val baseDuration = 600
    val barSpacing = (totalWidth - barWidth * barCount) / (barCount - 1).coerceAtLeast(1)

    // Compute animated heights for each bar
    val animatedHeights = (0 until barCount).map { index ->
        val phaseMs = index * 120
        val animatedFraction by infiniteTransition.animateFloat(
            initialValue = 0.15f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = baseDuration + phaseMs),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$index"
        )
        if (isPlaying) animatedFraction else 0.3f
    }

    Canvas(modifier = modifier.size(totalWidth, totalHeight)) {
        val maxBarHeight = size.height
        val barWidthPx = barWidth.toPx()
        val spacingPx = ((size.width - barWidthPx * barCount) / (barCount - 1).coerceAtLeast(1))
            .coerceAtLeast(1f)

        animatedHeights.forEachIndexed { i, fraction ->
            val barHeight = maxBarHeight * fraction
            val x = i * (barWidthPx + spacingPx)
            val y = maxBarHeight - barHeight
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidthPx, barHeight),
                cornerRadius = CornerRadius(barWidthPx / 2f)
            )
        }
    }
}
