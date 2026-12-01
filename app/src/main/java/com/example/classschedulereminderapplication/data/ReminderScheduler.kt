package com.example.classschedulereminderapplication.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/** Sets one phone alarm per class reminder, plus one for the daily summary. */
object ReminderScheduler {
    const val SUMMARY_CODE = 900001
    const val EXTRA_KIND = "kind"
    const val EXTRA_CLASS_ID = "classId"
    const val EXTRA_LEAD = "lead"
    const val KIND_CLASS = "class"
    const val KIND_SUMMARY = "summary"

    private const val PREFS = "reminder_alarms"

    private fun pending(context: Context, code: Int, kind: String, classId: Int, lead: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra(EXTRA_KIND, kind)
            .putExtra(EXTRA_CLASS_ID, classId)
            .putExtra(EXTRA_LEAD, lead)
        return PendingIntent.getBroadcast(
            context, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Removes the old alarms and sets new ones from the current classes and settings. */
    fun rescheduleAll(context: Context) {
        val app = context.applicationContext
        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        // 1. cancel everything that was set before
        prefs.getString("ids", "")!!
            .split(",")
            .mapNotNull { it.toIntOrNull() }
            .forEach { alarmManager.cancel(pending(app, it, KIND_CLASS, 0, 0)) }

        val used = mutableListOf<Int>()
        val now = System.currentTimeMillis()

        // 2. class reminders
        if (AppSettings.classNotifications) {
            SampleClasses.weekClasses.forEach { c ->
                val lead = c.reminderMinutes ?: return@forEach
                val at = nextClassTime(c.day, c.startMinutes - lead, now)
                if (at > 0) {
                    schedule(alarmManager, at, pending(app, c.id, KIND_CLASS, c.id, lead))
                    used.add(c.id)
                }
            }
        }

        // 3. daily summary
        if (AppSettings.dailySummary && AppSettings.summaryDays.isNotEmpty() &&
            AuthRepository.currentUserEmail.isNotEmpty()
        ) {
            val at = nextSummaryTime(now)
            if (at > 0) {
                schedule(alarmManager, at, pending(app, SUMMARY_CODE, KIND_SUMMARY, 0, 0))
                used.add(SUMMARY_CODE)
            }
        }

        prefs.edit().putString("ids", used.joinToString(",")).apply()
    }

    private fun schedule(alarmManager: AlarmManager, time: Long, pi: PendingIntent) {
        val canExact = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi)
        }
    }

    /** day: 0 = Monday ... 6 = Sunday. minuteOfDay can be negative (before midnight). */
    private fun nextClassTime(day: Int, minuteOfDay: Int, now: Long): Long {
        val target = (day + 1) % 7 + 1   // Calendar: Sunday = 1, Monday = 2 ...
        return findTime(now) { it == target }.let { _ -> findWith(now, minuteOfDay) { dow -> dow == target } }
    }

    /** summaryDays uses 1 = Monday ... 7 = Sunday. */
    private fun nextSummaryTime(now: Long): Long {
        val days = AppSettings.summaryDays.map { it % 7 + 1 }.toSet()
        return findWith(now, AppSettings.summaryMinutes) { dow -> dow in days }
    }

    private fun findTime(now: Long, accept: (Int) -> Boolean): Boolean = accept(0)

    /** The first moment after now on an accepted weekday at the given minute of the day. */
    private fun findWith(now: Long, minuteOfDay: Int, accept: (Int) -> Boolean): Long {
        for (ahead in 0..8) {
            val c = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, ahead)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (!accept(c.get(Calendar.DAY_OF_WEEK))) continue
            c.add(Calendar.MINUTE, minuteOfDay)
            if (c.timeInMillis > now) return c.timeInMillis
        }
        return -1L
    }
}