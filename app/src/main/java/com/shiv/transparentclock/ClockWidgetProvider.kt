package com.shiv.transparentclock

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.widget.RemoteViews
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

class ClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateAllWidgets(context, appWidgetManager, appWidgetIds)
        scheduleNextMinuteUpdate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TICK || intent.action == Intent.ACTION_TIME_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, ClockWidgetProvider::class.java))
            updateAllWidgets(context, mgr, ids)
            scheduleNextMinuteUpdate(context)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextMinuteUpdate(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmMgr.cancel(getTickPendingIntent(context))
    }

    private fun scheduleNextMinuteUpdate(context: Context) {
        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val nextMinute = ((now / 60000L) + 1L) * 60000L
        try {
            alarmMgr.setExactAndAllowWhileIdle(AlarmManager.RTC, nextMinute, getTickPendingIntent(context))
        } catch (e: Exception) {
            alarmMgr.set(AlarmManager.RTC, nextMinute, getTickPendingIntent(context))
        }
    }

    private fun getTickPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ClockWidgetProvider::class.java).apply {
            action = ACTION_TICK
        }
        return PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun updateAllWidgets(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        if (ids.isEmpty()) return
        val bitmap = renderClockBitmap(720)
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            views.setImageViewBitmap(R.id.clock_image, bitmap)
            mgr.updateAppWidget(id, views)
        }
    }

    private fun renderClockBitmap(size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = size / 2f
        val cy = size / 2f
        val scale = size / 400f

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            setShadowLayer(4.5f * scale, 3.5f * scale, 6.5f * scale, Color.argb(92, 0, 0, 0))
        }

        for (i in 0 until 60) {
            canvas.save()
            canvas.rotate(i * 6f, cx, cy)
            if (i % 5 == 0) {
                tickPaint.color = Color.parseColor("#090909")
                val rect = RectF(cx - 4.4f * scale, 14f * scale, cx + 4.4f * scale, 39f * scale)
                canvas.drawRoundRect(rect, 4.4f * scale, 4.4f * scale, tickPaint)
            } else {
                tickPaint.color = Color.parseColor("#4B4B4B")
                val rect = RectF(cx - 1.7f * scale, 19f * scale, cx + 1.7f * scale, 35f * scale)
                canvas.drawRoundRect(rect, 1.7f * scale, 1.7f * scale, tickPaint)
            }
            canvas.restore()
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B0B0B")
            textSize = 37f * scale
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(4.5f * scale, 3.5f * scale, 6.5f * scale, Color.argb(92, 0, 0, 0))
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

        val cal = Calendar.getInstance()
        val minute = cal.get(Calendar.MINUTE)
        val hour = (cal.get(Calendar.HOUR) % 12) + minute / 60f

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            setShadowLayer(3.5f * scale, 3f * scale, 6f * scale, Color.argb(105, 0, 0, 0))
        }

        canvas.save()
        canvas.rotate(hour * 30f, cx, cy)
        val leftHour = Path().apply {
            moveTo(cx, cy + 24f * scale)
            lineTo(cx - 7.5f * scale, cy)
            lineTo(cx, cy - 112f * scale)
            close()
        }
        val rightHour = Path().apply {
            moveTo(cx, cy + 24f * scale)
            lineTo(cx + 7.5f * scale, cy)
            lineTo(cx, cy - 112f * scale)
            close()
        }
        handPaint.color = Color.parseColor("#090909")
        canvas.drawPath(leftHour, handPaint)
        handPaint.color = Color.parseColor("#464646")
        canvas.drawPath(rightHour, handPaint)
        canvas.restore()

        canvas.save()
        canvas.rotate(minute * 6f, cx, cy)
        val leftMin = Path().apply {
            moveTo(cx, cy + 30f * scale)
            lineTo(cx - 5.5f * scale, cy)
            lineTo(cx, cy - 152f * scale)
            close()
        }
        val rightMin = Path().apply {
            moveTo(cx, cy + 30f * scale)
            lineTo(cx + 5.5f * scale, cy)
            lineTo(cx, cy - 152f * scale)
            close()
        }
        handPaint.color = Color.parseColor("#141414")
        canvas.drawPath(leftMin, handPaint)
        handPaint.color = Color.parseColor("#5A5A5A")
        canvas.drawPath(rightMin, handPaint)
        canvas.restore()

        val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E11B1B")
            style = Paint.Style.FILL
            setShadowLayer(3f * scale, 2f * scale, 4f * scale, Color.argb(95, 0, 0, 0))
        }
        canvas.save()
        canvas.rotate(210f, cx, cy)
        val accentNeedle = Path().apply {
            moveTo(cx, cy + 36f * scale)
            lineTo(cx - 2.4f * scale, cy)
            lineTo(cx - 0.6f * scale, cy - 158f * scale)
            lineTo(cx + 0.6f * scale, cy - 158f * scale)
            lineTo(cx + 2.4f * scale, cy)
            close()
        }
        canvas.drawPath(accentNeedle, redPaint)
        canvas.restore()

        canvas.drawCircle(cx, cy, 7f * scale, redPaint)

        val whiteDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5F5F5")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, 2.6f * scale, whiteDot)

        return bmp
    }

    companion object {
        private const val ACTION_TICK = "com.shiv.transparentclock.ACTION_TICK"
    }
}