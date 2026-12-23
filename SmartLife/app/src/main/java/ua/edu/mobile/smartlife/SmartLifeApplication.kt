package ua.edu.mobile.smartlife

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import ua.edu.mobile.smartlife.notifications.NotificationHelper
import ua.edu.mobile.smartlife.workers.DailySummaryScheduler
import javax.inject.Inject

@HiltAndroidApp
class SmartLifeApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()

        NotificationHelper.createNotificationChannel(this)
        DailySummaryScheduler.schedule(this)
    }
}
