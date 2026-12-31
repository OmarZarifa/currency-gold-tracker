package com.omarzarifa.currencygold.ui.charts

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.core.content.FileProvider
import com.omarzarifa.currencygold.data.model.PricePoint
import com.omarzarifa.currencygold.ui.Format
import java.io.File

/** Renders a chart to a PNG in the cache directory and opens the Android share sheet. */
object ChartExporter {
    fun render(title: String, points: List<PricePoint>, width: Int = 1080, height: Int = 700): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFF0B1220.toInt())
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE6EAF2.toInt(); textSize = 44f; isFakeBoldText = true }
        val small = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFA9B3C7.toInt(); textSize = 28f }
        c.drawText(title, 40f, 70f, text)
        if (points.size < 2) return bmp
        val (lo, hi) = ChartMath.yRange(points)
        val left = 150f; val right = width - 40f; val top = 130f; val bottom = height - 70f
        fun x(i: Int) = left + (right - left) * i / (points.size - 1)
        fun y(v: Double) = (top + (bottom - top) * (1 - (v - lo) / (hi - lo))).toFloat()
        val grid = Paint().apply { color = 0x33A9B3C7; strokeWidth = 2f }
        for (k in 0..3) {
            val gy = top + (bottom - top) * k / 3
            c.drawLine(left, gy, right, gy, grid)
            c.drawText(Format.price(hi - (hi - lo) * k / 3), 0f, gy + 10f, small)
        }
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD4AF37.toInt(); strokeWidth = 6f; style = Paint.Style.STROKE }
        val path = Path()
        points.forEachIndexed { i, p -> if (i == 0) path.moveTo(x(i), y(p.value)) else path.lineTo(x(i), y(p.value)) }
        c.drawPath(path, line)
        c.drawText(points.first().date, left, height - 20f, small)
        c.drawText(points.last().date, right - small.measureText(points.last().date), height - 20f, small)
        val last = points.last().value
        c.drawText(Format.price(last), 40f, 110f, small)
        return bmp
    }

    fun share(context: Context, title: String, points: List<PricePoint>) {
        val dir = File(context.cacheDir, "charts").apply { mkdirs() }
        val file = File(dir, "chart.png")
        file.outputStream().use { render(title, points).compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
