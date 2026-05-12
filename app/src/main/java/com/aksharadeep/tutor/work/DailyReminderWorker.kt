package com.aksharadeep.tutor.work

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.aksharadeep.tutor.R
import com.aksharadeep.tutor.ui.MainActivity

class DailyReminderWorker(
    private val context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_book)
            .setContentTitle("Time to Study! 📚")
            .setContentText("Complete your daily goal — keep your learning streak alive!")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("You haven't completed your daily chapter goal yet. Open AksharaDeepa and take a quick quiz to stay on track!"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)

        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "daily_study_reminder"
        const val CHANNEL_NAME = "Daily Study Reminder"
        const val NOTIFICATION_ID = 1001
        const val WORK_TAG = "daily_study_reminder"
    }
}
