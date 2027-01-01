package com.omarzarifa.currencygold.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.omarzarifa.currencygold.data.model.PricePoint
import com.omarzarifa.currencygold.ui.Format
import com.omarzarifa.currencygold.ui.theme.Gold
import kotlin.math.abs

/** Layout math shared by the on-screen chart and the PNG exporter. */
object ChartMath {
    fun yRange(points: List<PricePoint>): Pair<Double, Double> {
        val min = points.minOf { it.value }
        val max = points.maxOf { it.value }
        val pad = if (max - min < 1e-12) abs(max) * 0.01 + 1e-9 else (max - min) * 0.1
        return (min - pad) to (max + pad)
    }

    fun nearestIndex(x: Float, width: Float, count: Int): Int {
        if (count <= 1 || width <= 0f) return 0
        return ((x / width) * (count - 1)).let { Math.round(it) }.coerceIn(0, count - 1)
    }
}

@Composable
fun PriceLineChart(points: List<PricePoint>, modifier: Modifier = Modifier) {
    if (points.size < 2) return
    var selected by remember(points) { mutableStateOf<Int?>(null) }
    val line = Gold
    val grid = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
    val label = MaterialTheme.colorScheme.onSurfaceVariant
    val tooltipBg = MaterialTheme.colorScheme.surfaceVariant
    val tooltipFg = MaterialTheme.colorScheme.onSurface

    Box(modifier.fillMaxWidth().height(260.dp)) {
        Canvas(
            Modifier.fillMaxSize()
                .pointerInput(points) {
                    detectTapGestures { selected = ChartMath.nearestIndex(it.x - LEFT_PAD, size.width - LEFT_PAD, points.size) }
                }
                .pointerInput(points) {
                    detectHorizontalDragGestures(onDragEnd = {}) { change, _ ->
                        selected = ChartMath.nearestIndex(change.position.x - LEFT_PAD, size.width - LEFT_PAD, points.size)
                    }
                },
        ) {
            val (lo, hi) = ChartMath.yRange(points)
            val left = LEFT_PAD
            val top = 12f
            val bottom = size.height - 28f
            val w = size.width - left - 8f
            val h = bottom - top
            fun x(i: Int) = left + w * i / (points.size - 1)
            fun y(v: Double) = (top + h * (1 - (v - lo) / (hi - lo))).toFloat()

            val paint = android.graphics.Paint().apply {
                color = label.hashCode().let { android.graphics.Color.argb((label.alpha * 255).toInt(), (label.red * 255).toInt(), (label.green * 255).toInt(), (label.blue * 255).toInt()) }
                textSize = 24f
                isAntiAlias = true
            }
            for (k in 0..3) {
                val gy = top + h * k / 3
                drawLine(grid, Offset(left, gy), Offset(size.width, gy), 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                val value = hi - (hi - lo) * k / 3
                drawContext.canvas.nativeCanvas.drawText(Format.price(value), 0f, gy + 8f, paint)
            }
            val showYearMonth = runCatching {
                val firstDate = java.time.LocalDate.parse(points.first().date)
                val lastDate = java.time.LocalDate.parse(points.last().date)
                firstDate.year != lastDate.year || java.time.temporal.ChronoUnit.DAYS.between(firstDate, lastDate) > 120
            }.getOrDefault(false)
            listOf(0, points.size / 2, points.size - 1).forEach { i ->
                val text = if (showYearMonth) points[i].date.take(7) else points[i].date.takeLast(5)
                val tw = paint.measureText(text)
                drawContext.canvas.nativeCanvas.drawText(text, (x(i) - tw / 2).coerceIn(left, size.width - tw), size.height - 4f, paint)
            }

            val path = Path()
            points.forEachIndexed { i, p -> if (i == 0) path.moveTo(x(i), y(p.value)) else path.lineTo(x(i), y(p.value)) }
            val fill = Path().apply {
                addPath(path)
                lineTo(x(points.size - 1), bottom)
                lineTo(x(0), bottom)
                close()
            }
            drawPath(fill, Brush.verticalGradient(listOf(line.copy(alpha = 0.35f), Color.Transparent), startY = top, endY = bottom))
            drawPath(path, line, style = Stroke(width = 5f))

            selected?.let { i ->
                val px = x(i)
                val py = y(points[i].value)
                drawLine(line.copy(alpha = 0.6f), Offset(px, top), Offset(px, bottom), 2f)
                drawCircle(line, 10f, Offset(px, py))
                val text = "${points[i].date}  ${Format.price(points[i].value)}"
                val tp = android.graphics.Paint().apply {
                    textSize = 28f; isAntiAlias = true
                    color = android.graphics.Color.argb(255, (tooltipFg.red * 255).toInt(), (tooltipFg.green * 255).toInt(), (tooltipFg.blue * 255).toInt())
                }
                val tw = tp.measureText(text)
                val bx = (px - tw / 2 - 12).coerceIn(left, size.width - tw - 24)
                drawRoundRect(tooltipBg, Offset(bx, top), androidx.compose.ui.geometry.Size(tw + 24, 44f), androidx.compose.ui.geometry.CornerRadius(12f))
                drawContext.canvas.nativeCanvas.drawText(text, bx + 12, top + 31f, tp)
            }
        }
    }
}

private const val LEFT_PAD = 110f
