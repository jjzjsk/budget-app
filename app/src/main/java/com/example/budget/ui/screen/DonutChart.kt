package com.example.budget.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.budget.util.Money

private val SliceColors = listOf(
    Color(0xFF2E6B4F),
    Color(0xFF4A90A4),
    Color(0xFFE0A458),
    Color(0xFFB56576),
    Color(0xFF6D597A),
    Color(0xFF8FB996),
    Color(0xFFD98E73),
    Color(0xFF7D8597),
)

fun sliceColor(index: Int): Color = SliceColors[index % SliceColors.size]

@Composable
fun DonutChart(
    slices: List<Pair<String, Long>>,
    totalCents: Long,
    modifier: Modifier = Modifier,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(160.dp)) {
            val strokeWidth = 26.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            val arcSize = Size(diameter, diameter)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            if (totalCents > 0) {
                var startAngle = -90f
                slices.forEachIndexed { index, (_, cents) ->
                    val sweep = 360f * (cents.toFloat() / totalCents.toFloat())
                    drawArc(
                        color = sliceColor(index),
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth),
                    )
                    startAngle += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "¥${Money.format(totalCents)}",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
