package com.omarzarifa.currencygold.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.omarzarifa.currencygold.MainActivity
import com.omarzarifa.currencygold.R
import com.omarzarifa.currencygold.data.model.AlertCondition
import com.omarzarifa.currencygold.domain.TriggeredAlert
import com.omarzarifa.currencygold.ui.Format

object NotificationHelper {
    const val CHANNEL_ID = "price_alerts"

    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun ensureChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun message(context: Context, t: TriggeredAlert): String {
        val price = Format.price(t.price)
        val name = t.alert.displayName
        return when (t.alert.condition) {
            AlertCondition.BELOW -> context.getString(R.string.notif_below, name, price, Format.price(t.alert.threshold))
            AlertCondition.ABOVE -> context.getString(R.string.notif_above, name, price, Format.price(t.alert.threshold))
            AlertCondition.CHANGE_PERCENT -> context.getString(
                R.string.notif_change, name, Format.percent(t.changePercent ?: 0.0), price,
            )
        }
    }

    fun notify(context: Context, t: TriggeredAlert) {
        if (!hasPermission(context)) return
        ensureChannel(context)
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notif_title))
            .setContentText(message(context, t))
            .setStyle(NotificationCompat.BigTextStyle().bigText(message(context, t)))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            Build.VERSION.SDK_INT >= 33
        ) return
        try {
            NotificationManagerCompat.from(context).notify(t.alert.id.hashCode(), n)
        } catch (_: SecurityException) {
        }
    }
}
