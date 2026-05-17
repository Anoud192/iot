package com.iot.waterleak.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.iot.waterleak.ui.theme.AquaBlue
import com.iot.waterleak.ui.theme.DeepOcean
import com.iot.waterleak.ui.theme.LeakRed

@Composable
fun MoistureSparkline(
    readings: List<Int>,
    threshold: Int,
    maxValue: Int = 1023,
    modifier: Modifier = Modifier
) {
    val outline = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
    ) {
        val w = size.width
        val h = size.height
        if (readings.isEmpty()) return@Canvas

        val padding = 6.dp.toPx()
        val plotW = w - padding * 2
        val plotH = h - padding * 2
        val step = if (readings.size > 1) plotW / (readings.size - 1) else 0f

        // Threshold guideline
        val thresholdY = padding + plotH * (1f - (threshold.toFloat() / maxValue).coerceIn(0f, 1f))
        drawLine(
            color = LeakRed.copy(alpha = 0.55f),
            start = Offset(padding, thresholdY),
            end = Offset(w - padding, thresholdY),
            strokeWidth = 1.5.dp.toPx()
        )

        // Axes baseline
        drawLine(
            color = outline,
            start = Offset(padding, h - padding),
            end = Offset(w - padding, h - padding),
            strokeWidth = 1.dp.toPx()
        )

        val path = Path()
        val fillPath = Path()
        readings.forEachIndexed { index, value ->
            val x = padding + step * index
            val normalized = (value.toFloat() / maxValue).coerceIn(0f, 1f)
            val y = padding + plotH * (1f - normalized)
            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, h - padding)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(padding + step * (readings.size - 1), h - padding)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(AquaBlue.copy(alpha = 0.35f), AquaBlue.copy(alpha = 0.05f))
            )
        )
        drawPath(
            path = path,
            color = DeepOcean,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
