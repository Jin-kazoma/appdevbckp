package com.example.classschedulereminderapplication.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.model.formatTime

/** Runs when a class reminder or the daily summary alarm goes off. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // The app may not be open, so bring the saved data in first
        AppStorage.load(context.applicationContext)

        when (intent.getStringExtra(ReminderScheduler.EXTRA_KIND)) {
            ReminderScheduler.KIND_CLASS -> {
                val id = intent.getIntExtra(ReminderScheduler.EXTRA_CLASS_ID, -1)
                val lead = intent.getIntExtra(ReminderScheduler.EXTRA_LEAD, 0)
                val c = SampleClasses.find(id)
                if (c != null && AppSettings.classNotifications) {
                    val title = if (lead > 0) {
                        context.getString(R.string.rem_class_title, c.name, lead)
                    } else {
                        context.getString(R.string.rem_class_title_now, c.name)
                    }
                    val message = context.getString(R.string.rem_class_message, c.room, c.time)
                    ReminderNotifier.post(context, id, title, message)
                    NotificationRepository.add(title, message, c.color)
                }
            }

            ReminderScheduler.KIND_SUMMARY -> {
                val today = SampleClasses.todaysClasses
                val first = today.firstOrNull()
                if (first != null && AppSettings.dailySummary) {
                    val title = context.getString(R.string.rem_summary_title, today.size)
                    val message = context.getString(
                        R.string.rem_summary_message, first.name, formatTime(first.startMinutes)
                    )
                    ReminderNotifier.post(context, ReminderScheduler.SUMMARY_CODE, title, message)
                    NotificationRepository.add(title, message, first.color)
                }
            }
        }

        // Saves the new notification and sets the next alarms (next week for classes)
        AppStorage.save(context.applicationContext)
    }
}

/** Sets the alarms again after the phone restarts. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(base: Context, intent: Intent) { val context = com.example.classschedulereminderapplication.data.LocaleHelper.wrap(base)
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AppStorage.load(context.applicationContext)
            ReminderScheduler.rescheduleAll(context.applicationContext)
        }
    }
}