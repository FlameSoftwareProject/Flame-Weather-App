package app.flameproject.weather.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.flameproject.weather.MainActivity
import app.flameproject.weather.R
import app.flameproject.weather.domain.model.AlertType
import app.flameproject.weather.domain.model.WeatherAlert
import java.util.Locale

class AlertDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val id = intent?.getIntExtra(EXTRA_NOTIFICATION_ID, WeatherAlertNotifier.APPROACH_ID)
            ?: WeatherAlertNotifier.APPROACH_ID
        NotificationManagerCompat.from(context).cancel(id)
    }

    companion object {
        const val EXTRA_NOTIFICATION_ID = "notification_id"
    }
}

object WeatherAlertNotifier {

    const val APPROACH_ID = 4101

    private const val CHANNEL_DEFAULT = "weather_alerts_default"
    private const val CHANNEL_HIGH = "weather_alerts_high"
    private const val PREFS = "weather_alerts_state"
    private const val KEY_NOTIFIED = "notified_keys"

    fun titleRes(type: AlertType): Int = when (type) {
        AlertType.RAIN_APPROACH -> R.string.alert_title_approach
        AlertType.HEAVY_RAIN -> R.string.alert_title_heavy_rain
        AlertType.DELUGE -> R.string.alert_title_deluge
        AlertType.HEAVY_SNOW -> R.string.alert_title_heavy_snow
        AlertType.THUNDERSTORM -> R.string.alert_title_thunderstorm
        AlertType.FOG -> R.string.alert_title_fog
    }

    fun bodyText(context: Context, alert: WeatherAlert): String = when (alert.type) {
        AlertType.RAIN_APPROACH -> context.getString(
            R.string.alert_body_minutes_until,
            alert.minutesUntil
        )
        AlertType.FOG -> context.getString(
            R.string.alert_body_fog,
            alert.fogPercent ?: 0.0
        )
        AlertType.THUNDERSTORM -> alert.gustSpeed?.let { gust ->
            context.getString(R.string.alert_body_thunder_gust, gust)
        } ?: context.getString(R.string.alert_body_amount, alert.peakMmPerHour ?: 0.0)
        else -> context.getString(R.string.alert_body_amount, alert.peakMmPerHour ?: 0.0)
    }

    fun notifyNew(context: Context, alerts: List<WeatherAlert>, force: Boolean = false) {
        val manager = NotificationManagerCompat.from(context)
        val desiredIds = alerts.map { notificationId(it) }.toSet()
        allNotificationIds().filter { it !in desiredIds }.forEach { manager.cancel(it) }
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val notified = prefs.getStringSet(KEY_NOTIFIED, emptySet())?.toMutableSet() ?: mutableSetOf()
        var changed = false
        for (alert in alerts) {
            // Reposting refreshes the chip time silently; onlyAlertOnce keeps repeats quiet.
            post(context, alert)
            if (notified.add(alert.dedupeKey)) changed = true
        }
        if (changed) {
            prefs.edit().putStringSet(KEY_NOTIFIED, notified).apply()
        }
    }

    private fun allNotificationIds(): List<Int> =
        listOf(APPROACH_ID) + AlertType.entries
            .filter { it != AlertType.RAIN_APPROACH }
            .flatMap { type -> (1..3).map { severity -> 4200 + type.ordinal * 10 + severity } }

    private fun smallIconFor(type: AlertType): Int = when (type) {
        AlertType.RAIN_APPROACH -> R.drawable.ic_stat_rain
        AlertType.HEAVY_RAIN -> R.drawable.ic_stat_heavy_rain
        AlertType.DELUGE -> R.drawable.ic_stat_heavy_rain
        AlertType.HEAVY_SNOW -> R.drawable.ic_stat_snow
        AlertType.THUNDERSTORM -> R.drawable.ic_stat_thunder
        AlertType.FOG -> R.drawable.ic_stat_fog
    }

    fun notifyDirect(context: Context, alert: WeatherAlert) {
        // Delayed so a manual test can background the app and observe the heads-up banner.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            post(context, alert)
        }, 1500)
    }

    private fun notificationId(alert: WeatherAlert): Int =
        if (alert.type == AlertType.RAIN_APPROACH) APPROACH_ID else 4200 + alert.type.ordinal * 10 + alert.severity

    private fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_DEFAULT) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_DEFAULT,
                    context.getString(R.string.alert_channel_default),
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
        if (manager.getNotificationChannel(CHANNEL_HIGH) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_HIGH,
                    context.getString(R.string.alert_channel_high),
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }
    }

    private fun post(context: Context, alert: WeatherAlert) {
        ensureChannels(context)
        val isApproach = alert.type == AlertType.RAIN_APPROACH
        val channelId = if (alert.severity >= 2 || isApproach) CHANNEL_HIGH else CHANNEL_DEFAULT
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId(alert),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val accent = accentColor(context)
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(smallIconFor(alert.type))
            .setColor(accent)
            .setContentTitle(context.getString(titleRes(alert.type)))
            .setContentText(bodyText(context, alert))
            .setContentIntent(contentIntent)
            .setPriority(
                if (alert.severity >= 2 || isApproach) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setAutoCancel(false)
        if (isApproach && Build.VERSION.SDK_INT >= 33) {
            val completed = ((120 - alert.minutesUntil) * 100 / 120).coerceIn(0, 100)
            builder.setStyle(
                NotificationCompat.ProgressStyle()
                    .setProgressSegments(
                        listOf(NotificationCompat.ProgressStyle.Segment(100).setColor(accent))
                    )
                    .setProgress(completed)
                    .setProgressIndeterminate(false)
            )
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(bodyText(context, alert)))
        }
        val dismissIntent = PendingIntent.getBroadcast(
            context,
            notificationId(alert),
            Intent(context, AlertDismissReceiver::class.java).apply {
                putExtra(AlertDismissReceiver.EXTRA_NOTIFICATION_ID, notificationId(alert))
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(0, context.getString(R.string.alert_action_dismiss), dismissIntent)
        if (Build.VERSION.SDK_INT >= 36) {
            builder
                .setRequestPromotedOngoing(true)
                .setShortCriticalText(timeText(alert))
        }
        NotificationManagerCompat.from(context).notify(notificationId(alert), builder.build())
    }

    private fun accentColor(context: Context): Int {
        if (Build.VERSION.SDK_INT < 31) return android.graphics.Color.rgb(80, 140, 220)
        val night = (context.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val resId = if (night) android.R.color.system_accent1_100 else android.R.color.system_accent1_200
        return androidx.core.content.ContextCompat.getColor(context, resId)
    }

    private fun timeText(alert: WeatherAlert): String =
        java.time.format.DateTimeFormatter.ofPattern("HH:mm")
            .format(alert.start.atZone(java.time.ZoneId.systemDefault()))
}
