package com.iot.waterleak.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.waterleak.ui.theme.LeakRed
import com.iot.waterleak.ui.theme.SafeGreen

@Composable
fun MoistureGauge(
    value: Int,
    maxValue: Int = 1023,
    threshold: Int,
    isLeak: Boolean,
    modifier: Modifier = Modifier
) {
    val fraction = (value.toFloat() / maxValue).coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 700),
        label = "moisture-gauge"
    )
    val accent = if (isLeak) LeakRed else SafeGreen
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val percent = (fraction * 100).toInt()

    Box(
        modifier = modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(220.dp)) {
            val stroke = 22.dp.toPx()
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2, stroke / 2)

            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(accent.copy(alpha = 0.6f), accent),
                    center = Offset(size.width / 2, size.height / 2)
                ),
                startAngle = 135f,
                sweepAngle = 270f * animated,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Threshold tick
            val thresholdFrac = (threshold.toFloat() / maxValue).coerceIn(0f, 1f)
            val angle = Math.toRadians((135f + 270f * thresholdFrac).toDouble())
            val cx = size.width / 2
            val cy = size.height / 2
            val rOuter = (size.minDimension / 2) - 4f
            val rInner = rOuter - stroke - 4f
            drawLine(
                color = Color(0xFFFFC107),
                start = Offset(
                    cx + (rInner * kotlin.math.cos(angle)).toFloat(),
                    cy + (rInner * kotlin.math.sin(angle)).toFloat()
                ),
                end = Offset(
                    cx + (rOuter * kotlin.math.cos(angle)).toFloat(),
                    cy + (rOuter * kotlin.math.sin(angle)).toFloat()
                ),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Box(contentAlignment = Alignment.Center) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$percent%",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp
                )
                Text(
                    text = "raw $value",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 13.sp
                )
            }
        }
    }
}
