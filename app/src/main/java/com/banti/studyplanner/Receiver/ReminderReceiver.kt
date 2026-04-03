package com.banti.studyplanner.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.banti.studyplanner.R

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Android 8+ ke liye channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "study_channel",
                "Study Reminder",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, "study_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Study Reminder")
            .setContentText("Time to study 📚")
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
    }
}
