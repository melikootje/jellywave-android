package com.jellywave.presentation.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Wavy music progress slider.
 *
 * - When [isPlaying] is true: animated sine wave scrolls across, thumb dot rides the wave crest.
 * - When [isPlaying] is false: wave flattens to a straight line (amplitude springs to 0).
 * - Drag gesture seeks: calls [onSeek] with normalized progress [0f..1f].
 *
 * Design language: Material You 3.5 Expressive — organic, alive, spring-physics.
 */
@Composable
fun WavyMusicSlider(
    progress: Float,          // 0f..1f
    isPlaying: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    waveHeight: Dp = 6.dp,
    trackHeight: Dp = 3.dp,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    thumbColor: Color = MaterialTheme.colorScheme.primary
) {
    // Scrolling wave phase animation
    val wavePhase = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            // Continuously scroll the wave phase
            wavePhase.animateTo(
                targetValue = wavePhase.value + 100f * PI.toFloat(),
                animationSpec = tween(durationMillis = 100_000, easing = LinearEasing)
            )
        }
    }

    // Amplitude: spring from 0 (paused) to full (playing)
    val amplitude by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.55f),  // DampingRatioMediumBouncy equivalent
        label = "waveAmplitude"
    )

    val waveHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { waveHeight.toPx() }
    val trackHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { trackHeight.toPx() }

    var isDragging by remember { mutableFloatStateOf(-1f) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(waveHeight * 4 + 8.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset -> isDragging = offset.x / size.width },
                    onDragEnd = {
                        if (isDragging >= 0f) {
                            onSeek(isDragging.coerceIn(0f, 1f))
                            isDragging = -1f
                        }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        isDragging = (isDragging + dragAmount / size.width).coerceIn(0f, 1f)
                        onSeek(isDragging)
                    }
                )
            }
    ) {
        val displayProgress = if (isDragging >= 0f) isDragging else progress
        val cy = size.height / 2f
        val maxAmp = waveHeightPx * amplitude
        val wavelength = size.width / 3f
        val phase = wavePhase.value

        // ── Inactive track (right of thumb) ─────────────────────────────
        val inactivePath = Path()
        var firstInactive = true
        val thumbX = size.width * displayProgress

        for (x in (thumbX.toInt())..(size.width.toInt() + 4) step 2) {
            val y = cy + maxAmp * sin((x / wavelength + phase) * 2 * PI).toFloat()
            if (firstInactive) { inactivePath.moveTo(x.toFloat(), y); firstInactive = false }
            else inactivePath.lineTo(x.toFloat(), y)
        }
        drawPath(inactivePath, inactiveColor, style = Stroke(width = trackHeightPx, cap = StrokeCap.Round))

        // ── Active track (left of thumb) ─────────────────────────────────
        val activePath = Path()
        var firstActive = true
        for (x in 0..(thumbX.toInt() + 4) step 2) {
            val y = cy + maxAmp * sin((x / wavelength + phase) * 2 * PI).toFloat()
            if (firstActive) { activePath.moveTo(x.toFloat(), y); firstActive = false }
            else activePath.lineTo(x.toFloat(), y)
        }
        drawPath(activePath, activeColor, style = Stroke(width = trackHeightPx, cap = StrokeCap.Round))

        // ── Thumb dot (rides the wave crest at progress X) ────────────────
        val thumbY = cy + maxAmp * sin((thumbX / wavelength + phase) * 2 * PI).toFloat()
        drawCircle(thumbColor, radius = waveHeightPx * 1.6f, center = Offset(thumbX, thumbY))
        // Inner white dot for contrast
        drawCircle(Color.White, radius = waveHeightPx * 0.6f, center = Offset(thumbX, thumbY))
    }
}
