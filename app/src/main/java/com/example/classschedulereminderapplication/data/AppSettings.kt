package com.example.classschedulereminderapplication.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AlertStyle { Sound, Vibrate, Silent }

/** The person's choices on the Language and Reminder Settings screens (kept in memory for now). */
object AppSettings {
    var language by mutableStateOf("English")

    var classNotifications by mutableStateOf(true)
    var defaultReminderMinutes by mutableStateOf(15)
    var alertStyle by mutableStateOf(AlertStyle.Sound)

    var dailySummary by mutableStateOf(true)
    var summaryMinutes by mutableStateOf(7 * 60)          // 7:00 AM

    /** 1 = Monday ... 7 = Sunday */
    var summaryDays by mutableStateOf(setOf(1, 2, 3, 4, 5))
}