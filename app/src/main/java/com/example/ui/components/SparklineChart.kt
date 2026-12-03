package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalAppStrings

@Composable
fun SparklineChart(
    points: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = strings.priceTrendDesc }
    ) {
        if (points.size < 2) return@Canvas

        val width = size.width
        val height = size.height
        val padHorizontal = 4.dp.toPx()
        val padVertical = 6.dp.toPx()
        val drawWidth = (width - padHorizontal * 2).coerceAtLeast(1f)
        val drawHeight = (height - padVertical * 2).coerceAtLeast(1f)

        val minVal = points.minOrNull() ?: 0.0
        val maxVal = points.maxOrNull() ?: 1.0
        val range = (maxVal - minVal).takeIf { it > 0.0001 } ?: 1.0

        // Subtle dashed mid-reference line
        drawLine(
            color = gridColor,
            start = Offset(padHorizontal, height * 0.5f),
            end = Offset(width - padHorizontal, height * 0.5f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        )

        val coords = points.mapIndexed { index, value ->
            val x = padHorizontal + (index.toFloat() / (points.size - 1)) * drawWidth
            val normalizedY = ((value - minVal) / range).toFloat()
            val y = padVertical + (1f - normalizedY) * drawHeight
            Offset(x, y)
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, height)
            lineTo(coords.first().x, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.28f),
                    lineColor.copy(alpha = 0.02f)
                )
            )
        )

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(
                width = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Highlight latest price node
        val lastPoint = coords.last()
        drawCircle(
            color = lineColor.copy(alpha = 0.25f),
            radius = 5.5.dp.toPx(),
            center = lastPoint
        )
        drawCircle(
            color = lineColor,
            radius = 3.dp.toPx(),
            center = lastPoint
        )
    }
}
