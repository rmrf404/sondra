package com.example.sondra.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.example.sondra.core.constants.AppConstants
import com.example.sondra.presentation.theme.PrimaryBlack
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun WaveformVisualizer(
    amplitudes: List<Float>,
    isRecording: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = PrimaryBlack
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val animationPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val barCount = AppConstants.WAVEFORM_BAR_COUNT

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val maxBarHeight = height * 0.8f
        val centerY = height / 2f

        val barWidth = width / (barCount * 2f)

        for (i in 0 until barCount) {
            val x = (i * 2 + 1) * barWidth

            val barHeight = when {
                amplitudes.isNotEmpty() && isRecording -> {
                    val ampIndex = (i.toFloat() / barCount * amplitudes.size).toInt()
                        .coerceIn(0, amplitudes.size - 1)
                    amplitudes[ampIndex] * maxBarHeight
                }
                isRecording -> {
                    val sineValue = sin(animationPhase + i * 0.5f)
                    abs(sineValue) * maxBarHeight * 0.5f + maxBarHeight * 0.05f
                }
                else -> maxBarHeight * 0.05f
            }

            val alpha = when {
                amplitudes.isNotEmpty() && isRecording -> 1f
                isRecording -> 0.7f
                else -> 0.3f
            }

            drawLine(
                color = barColor.copy(alpha = alpha),
                start = Offset(x, centerY - barHeight / 2),
                end = Offset(x, centerY + barHeight / 2),
                strokeWidth = barWidth * 0.6f,
                cap = StrokeCap.Round
            )
        }
    }
}
