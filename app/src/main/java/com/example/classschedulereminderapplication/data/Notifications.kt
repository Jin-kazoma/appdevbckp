package com.example.classschedulereminderapplication.data

import androidx.compose.runtime.mutableStateListOf
import com.example.classschedulereminderapplication.data.model.SubjectColor

enum class NotificationSection { Today, Earlier }

data class AppNotification(
    val id: Int,
    val title: String,
    val message: String,
    val timeLabel: String,
    val section: NotificationSection,
    val color: SubjectColor,
    val unread: Boolean
)

/**
 * Sample notifications. The list is observable, so screens update when it changes.
 * Later these will be created by real class reminders.
 */
object NotificationRepository {
    val items = mutableStateListOf(
        AppNotification(
            1, "Math 101 starts in 25 min",
            "Your next class is in Room 204. Time to get ready.",
            "Just now", NotificationSection.Today, SubjectColor.Indigo, unread = true
        ),
        AppNotification(
            2, "Tomorrow: 3 classes",
            "Your first class is at 8:00 AM. Take a look at your schedule.",
            "12 hours ago", NotificationSection.Earlier, SubjectColor.Indigo, unread = true
        ),
        AppNotification(
            3, "Reminder set for English 2",
            "We'll notify you 15 minutes before class.",
            "Yesterday", NotificationSection.Earlier, SubjectColor.Pink, unread = false
        )
    )

    val hasUnread: Boolean get() = items.any { it.unread }

    fun markRead(id: Int) {
        val index = items.indexOfFirst { it.id == id }
        if (index >= 0) items[index] = items[index].copy(unread = false)
    }

    fun remove(id: Int) {
        items.removeAll { it.id == id }
    }
}