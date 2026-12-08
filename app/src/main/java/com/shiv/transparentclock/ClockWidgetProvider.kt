package com.shiv.transparentclock

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.*
import android.widget.RemoteViews
import kotlin.math.cos
import kotlin.math.sin

class ClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val dialBitmap = renderDialBitmap(720)
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            views.setImageViewBitmap(R.id.clock_dial, dialBitmap)
            appWidgetManager.updateAppWidget(id, views)
        }
    }

    private fun renderDialBitmap(size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = size / 2f
        val cy = size / 2f
        val scale = size / 400f

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            setShadowLayer(6f * scale, 0f, 0f, Color.argb(145, 225, 27, 27))
        }

        for (i in 0 until 60) {
            canvas.save()
            canvas.rotate(i * 6f, cx, cy)
            if (i % 5 == 0) {
                tickPaint.color = Color.parseColor("#FFFFFF")
                val rect = RectF(cx - 4.4f * scale, 14f * scale, cx + 4.4f * scale, 39f * scale)
                canvas.drawRoundRect(rect, 4.4f * scale, 4.4f * scale, tickPaint)
            } else {
                tickPaint.color = Color.parseColor("#C8C8C8")
                val rect = RectF(cx - 1.7f * scale, 19f * scale, cx + 1.7f * scale, 35f * scale)
                canvas.drawRoundRect(rect, 1.7f * scale, 1.7f * scale, tickPaint)
            }
            canvas.restore()
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 37f * scale
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(8f * scale, 0f, 0f, Color.argb(175, 225, 27, 27))
        }
        val numRadius = 132f * scale
        val fm = textPaint.fontMetrics
        val textOffset = (fm.descent + fm.ascent) / 2f

        for (n in 1..12) {
            val rad = Math.toRadians((n * 30 - 90).toDouble())
            val nx = cx + (numRadius * cos(rad)).toFloat()
            val ny = cy + (numRadius * sin(rad)).toFloat() - textOffset
            canvas.drawText(n.toString(), nx, ny, textPaint)
        }

        return bmp
    }
}