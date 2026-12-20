package ua.edu.mobile.smartlife.workers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import ua.edu.mobile.smartlife.R
import ua.edu.mobile.smartlife.data.local.RecordDao
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@HiltWorker
class DailySummaryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val recordDao: RecordDao
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val records = recordDao.observeRecords().first()

            val today = SimpleDateFormat(
                "dd.MM.yyyy",
                Locale.getDefault()
            ).format(Date())

            val todayRecords = records.filter {
                it.dateTime.startsWith(today)
            }

            val waterAmount = todayRecords
                .filter { it.type == "WATER" }
                .sumOf { it.value }

            val latestPulse = todayRecords
                .filter { it.type == "PULSE" }
                .maxByOrNull { it.id }

            val latestSleep = todayRecords
                .filter { it.type == "SLEEP" }
                .maxByOrNull { it.id }

            val pulseText = latestPulse?.let {
                "${it.value.toInt()} уд/хв"
            } ?: "Не записано"

            val sleepText = latestSleep?.let {
                "${it.value} год"
            } ?: "Не записано"

            val summary = """
                💧 Вода: ${"%.2f".format(waterAmount)} л
                ❤️ Пульс: $pulseText
                💤 Сон: $sleepText
            """.trimIndent()

            if (
                android.os.Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return Result.success()
            }

            val notification = NotificationCompat.Builder(
                applicationContext,
                "smart_life_reminders"
            )
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Твій день у Smart Life")
                .setContentText("Щоденний підсумок показників")
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(summary)
                )
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(applicationContext)
                .notify(1002, notification)

            Result.success()

        } catch (exception: Exception) {
            Result.retry()
        }
    }
}