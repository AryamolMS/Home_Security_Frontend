package com.example.smartsecurityapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        // 🔥 DEBUG LOG
        Log.d("FCM_DEBUG", "FULL DATA: ${remoteMessage.data}")

        val imageUrl = remoteMessage.data["imageUrl"]
        val time = remoteMessage.data["time"]
        val type = remoteMessage.data["type"]

        Log.d("FCM_DEBUG", "type: $type")

        // ✅ Title based on alert type
        val title = when(type) {
            "THEFT" -> "🚨 Theft Detected"
            "UNKNOWN" -> "⚠ Unknown Person Detected"
            else -> "🚨 Security Alert"
        }

        val intent = Intent(this, AlertActivity::class.java)
        intent.putExtra("imageUrl", imageUrl)
        intent.putExtra("time", time)
        intent.putExtra("type", type)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "alert_channel"

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // ✅ Create notification channel (important for Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Security Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        if (imageUrl != null) {

            Thread {
                try {
                    val url = java.net.URL(imageUrl)
                    val bitmap = android.graphics.BitmapFactory
                        .decodeStream(url.openConnection().getInputStream())

                    val notificationBuilder = NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(android.R.drawable.ic_dialog_alert)
                        .setContentTitle(title)
                        .setContentText(time ?: "Tap to view details")
                        .setStyle(
                            NotificationCompat.BigPictureStyle()
                                .bigPicture(bitmap)
                        )
                        .setPriority(NotificationCompat.PRIORITY_HIGH)   // 🔥 IMPORTANT
                        .setDefaults(NotificationCompat.DEFAULT_ALL)     // 🔥 SOUND + VIBRATION
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent)

                    // 🔥 UNIQUE ID (VERY IMPORTANT)
                    notificationManager.notify(
                        System.currentTimeMillis().toInt(),
                        notificationBuilder.build()
                    )

                } catch (e: Exception) {
                    Log.e("FCM_ERROR", e.message.toString())
                }
            }.start()

        } else {
            // fallback (no image)

            val notificationBuilder = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(time ?: "Tap to view details")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            notificationManager.notify(
                System.currentTimeMillis().toInt(),
                notificationBuilder.build()
            )
        }
    }
}