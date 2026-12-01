package com.example.classschedulereminderapplication.data

import androidx.compose.runtime.mutableStateListOf
import com.example.classschedulereminderapplication.data.model.SubjectColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class NotificationSection { Today, Earlier }

data class AppNotification(
    val id: Int,
    val title: String,
    val message: String,
    val timeLabel: String,
    val section: NotificationSection,
    val color: SubjectColor,
    val unread: Boolean,
    val createdAt: Long = 0L      // 0 = sample notification
)

/** The notifications of the logged-in account. The list is observable, so screens update when it changes. */
object NotificationRepository {
    val items = mutableStateListOf<AppNotification>()

    val hasUnread: Boolean get() = items.any { it.unread }

    /** What the demo account starts with. */
    fun demoItems(): List<AppNotification> = listOf(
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

    /** Adds a new, unread notification at the top. */
    fun add(title: String, message: String, color: SubjectColor) {
        val id = (items.maxOfOrNull { it.id } ?: 0) + 1
        val now = System.currentTimeMillis()
        items.add(
            0,
            AppNotification(
                id, title, message, labelFor(now),
                NotificationSection.Today, color, unread = true, createdAt = now
            )
        )
    }

    /** Re-works the "Today / Earlier" group and the time text of real notifications. */
    fun refreshLabels() {
        for (i in items.indices) {
            val n = items[i]
            if (n.createdAt > 0L) {
                items[i] = n.copy(
                    timeLabel = labelFor(n.createdAt),
                    section = if (isToday(n.createdAt)) NotificationSection.Today else NotificationSection.Earlier
                )
            }
        }
    }

    fun markRead(id: Int) {
        val index = items.indexOfFirst { it.id == id }
        if (index >= 0) items[index] = items[index].copy(unread = false)
    }

    fun remove(id: Int) {
        items.removeAll { it.id == id }
    }

    private fun isToday(time: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = time }
        val b = Calendar.getInstance()
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun labelFor(time: Long): String {
        val pattern = if (isToday(time)) "h:mm a" else "MMM d, h:mm a"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(time))
    }
}