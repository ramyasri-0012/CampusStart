package com.android.demo.campusstart.core.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.android.demo.campusstart.CampusStartApp
import com.android.demo.campusstart.MainActivity
import com.android.demo.campusstart.R
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class CampusMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: "CampusStart Update"
        val body = message.notification?.body ?: message.data["body"] ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            title.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CampusStartApp.CHANNEL_CAMPUS_EVENTS)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(this).notify(System.currentTimeMillis().toInt(), notification)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Token refresh handled when authenticated user syncs notification settings.
    }

    companion object {
        fun updateUniversitySubscriptions(
            context: android.content.Context,
            previousUniversityId: String?,
            newUniversityId: String,
            enabled: Boolean
        ) {
            if (FirebaseApp.getApps(context).isEmpty()) return
            val messaging = runCatching { FirebaseMessaging.getInstance() }.getOrNull() ?: return
            if (!previousUniversityId.isNullOrBlank() && previousUniversityId != newUniversityId) {
                messaging.unsubscribeFromTopic("uni_${previousUniversityId}_events")
                messaging.unsubscribeFromTopic("uni_${previousUniversityId}_announcements")
            }
            if (enabled) {
                messaging.subscribeToTopic("uni_${newUniversityId}_events")
                messaging.subscribeToTopic("uni_${newUniversityId}_announcements")
            } else {
                messaging.unsubscribeFromTopic("uni_${newUniversityId}_events")
                messaging.unsubscribeFromTopic("uni_${newUniversityId}_announcements")
            }
        }
    }
}
