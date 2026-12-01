package com.example.classschedulereminderapplication.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.classschedulereminderapplication.MainActivity
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.model.SubjectColor

/** Creates the notification channels and shows the notifications. */
object ReminderNotifier {
    private const val CH_SOUND = "class_reminders_sound"
    private const val CH_VIBRATE = "class_reminders_vibrate"
    private const val CH_SILENT = "class_reminders_silent"
    private const val TEST_ID = 900002

    fun notificationsAllowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val sound = NotificationChannel(
            CH_SOUND, context.getString(R.string.rem_channel_sound), NotificationManager.IMPORTANCE_HIGH
        ).apply { enableVibration(true) }

        val vibrate = NotificationChannel(
            CH_VIBRATE, context.getString(R.string.rem_channel_vibrate), NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300, 200, 300)
        }

        val silent = NotificationChannel(
            CH_SILENT, context.getString(R.string.rem_channel_silent), NotificationManager.IMPORTANCE_LOW
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }

        manager.createNotificationChannels(listOf(sound, vibrate, silent))
    }

    /** Shows a phone notification. Also used for the daily summary and the test. */
    @SuppressLint("MissingPermission")
    fun post(context: Context, id: Int, title: String, text: String) {
        if (!notificationsAllowed(context)) return
        ensureChannels(context)

        val style = AppSettings.alertStyle
        val channel = when (style) {
            AlertStyle.Sound -> CH_SOUND
            AlertStyle.Vibrate -> CH_VIBRATE
            AlertStyle.Silent -> CH_SILENT
        }

        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(if (style == AlertStyle.Silent) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setDefaults(
                when (style) {
                    AlertStyle.Sound -> NotificationCompat.DEFAULT_ALL
                    AlertStyle.Vibrate -> NotificationCompat.DEFAULT_VIBRATE
                    AlertStyle.Silent -> 0
                }
            )

        runCatching { NotificationManagerCompat.from(context).notify(id, builder.build()) }
    }

    /** The "Send a test reminder" button. */
    fun postTest(context: Context) {
        val title = context.getString(R.string.rem_test_title)
        val message = context.getString(R.string.rem_test_message)
        post(context, TEST_ID, title, message)
        NotificationRepository.add(title, message, SubjectColor.Indigo)
    }
}