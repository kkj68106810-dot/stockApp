package com.stockapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.stockapp.domain.PricePoint
import com.stockapp.ui.theme.Hairline

@Composable
fun SparklineChart(
    points: List<PricePoint>,
    color: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier.semantics { this.contentDescription = contentDescription },
    ) {
        if (points.size < 2) return@Canvas
        val closes = points.map { it.close }
        val min = closes.min()
        val max = closes.max()
        val range = (max - min).takeIf { it > 0.0 } ?: 1.0
        val stepX = size.width / (closes.size - 1).coerceAtLeast(1)
        val path = Path()
        closes.forEachIndexed { index, close ->
            val x = index * stepX
            val y = size.height - (((close - min) / range) * size.height).toFloat()
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun PriceChart(
    points: List<PricePoint>,
    color: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { this.contentDescription = contentDescription },
    ) {
        val gridColor = Hairline
        val rows = 4
        for (i in 0..rows) {
            val y = size.height * i / rows
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
            )
        }
        if (points.size < 2) return@Canvas
        val closes = points.map { it.close }
        val min = closes.min()
        val max = closes.max()
        val range = (max - min).takeIf { it > 0.0 } ?: 1.0
        val stepX = size.width / (closes.size - 1).coerceAtLeast(1)
        val line = Path()
        val fill = Path()
        closes.forEachIndexed { index, close ->
            val x = index * stepX
            val y = size.height - (((close - min) / range) * size.height * 0.92f).toFloat() - size.height * 0.04f
            if (index == 0) {
                line.moveTo(x, y)
                fill.moveTo(x, size.height)
                fill.lineTo(x, y)
            } else {
                line.lineTo(x, y)
                fill.lineTo(x, y)
            }
        }
        fill.lineTo(size.width, size.height)
        fill.close()
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.28f), Color.Transparent),
            ),
        )
        drawPath(
            path = line,
            color = color,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
