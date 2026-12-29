package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.PrayerEngine
import com.example.data.PrayerType
import com.example.data.UserSettings

const val PRAYER_CHANNEL_ID = "prayer_waqt_alerts"
const val EXTRA_PRAYER_KEY = "extra_prayer_key"
const val EXTRA_LOCATION_BN = "extra_location_bn"

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: return
        val locationBn = intent.getStringExtra(EXTRA_LOCATION_BN).orEmpty()
        val prayer = PrayerType.fromKey(prayerKey)

        PrayerNotificationScheduler.ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            prayer.ordinal + 200,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = context.getString(R.string.prayer_alert_title, prayer.nameBn)
        val body = context.getString(R.string.prayer_alert_body, prayer.nameBn, locationBn.ifBlank { "বাংলাদেশ" })

        val notification = NotificationCompat.Builder(context, PRAYER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.notify(prayer.ordinal + 1000, notification)
    }
}

object PrayerNotificationScheduler {

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                PRAYER_CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun syncAlarms(context: Context, settings: UserSettings) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        PrayerType.entries.forEach { prayer ->
            val enabled = settings.notifications[prayer] == true
            val pendingIntent = buildPendingIntent(context, prayer, settings.locationNameBn)
            alarmManager.cancel(pendingIntent)

            if (enabled) {
                val triggerAt = PrayerEngine.getNextOccurrence(settings, prayer).time
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            }
        }
    }

    private fun buildPendingIntent(
        context: Context,
        prayer: PrayerType,
        locationNameBn: String,
    ): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_KEY, prayer.key)
            putExtra(EXTRA_LOCATION_BN, locationNameBn)
        }
        return PendingIntent.getBroadcast(
            context,
            prayer.ordinal + 500,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
