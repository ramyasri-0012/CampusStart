package com.android.demo.campusstart

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.android.demo.campusstart.core.work.SyncWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class CampusStartApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        AppCheckInitializer.install(this)
        SyncWorker.schedulePeriodicSync(this)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_ACADEMIC_REMINDERS,
                    "Academic & Onboarding Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Reminders for assignments, classes, and onboarding tasks"
                },
                NotificationChannel(
                    CHANNEL_CAMPUS_EVENTS,
                    "Campus Events & Notices",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "University announcements and bookmarked event alerts"
                }
            )
            manager.createNotificationChannels(channels)
        }
    }

    companion object {
        const val CHANNEL_ACADEMIC_REMINDERS = "campusstart_reminders"
        const val CHANNEL_CAMPUS_EVENTS = "campusstart_events"
    }
}
