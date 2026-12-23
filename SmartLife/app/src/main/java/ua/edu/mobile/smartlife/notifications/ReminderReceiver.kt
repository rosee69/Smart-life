package ua.edu.mobile.smartlife.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.app.NotificationManagerCompat

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REMIND_LATER -> {
                // Приховуємо поточне сповіщення.
                NotificationManagerCompat.from(context)
                    .cancel(NotificationHelper.NOTIFICATION_ID)

                // Створюємо намір для повторного показу.
                val reminderIntent = Intent(
                    context,
                    ReminderReceiver::class.java
                ).apply {
                    action = ACTION_SHOW_REMINDER
                }

                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    REMINDER_REQUEST_CODE,
                    reminderIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or
                            PendingIntent.FLAG_IMMUTABLE
                )

                // Плануємо повторне сповіщення через 10 хвилин.
                val alarmManager = context.getSystemService(
                    Context.ALARM_SERVICE
                ) as AlarmManager

                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + TEN_MINUTES,
                    pendingIntent
                )
            }

            ACTION_SHOW_REMINDER -> {
                NotificationHelper.showReminderNotification(context)
            }
        }
    }

    companion object {
        const val ACTION_REMIND_LATER =
            "ua.edu.mobile.smartlife.ACTION_REMIND_LATER"

        const val ACTION_SHOW_REMINDER =
            "ua.edu.mobile.smartlife.ACTION_SHOW_REMINDER"

        private const val REMINDER_REQUEST_CODE = 101
        private const val TEN_MINUTES = 10 * 60 * 1000L
    }
}
