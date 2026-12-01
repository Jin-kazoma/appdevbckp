package com.example.classschedulereminderapplication.data

import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.data.model.SubjectColor
import java.util.Calendar

/** The class that is coming up next, worked out from the real schedule and the real time. */
data class UpcomingClass(
    val item: ClassItem,
    val minutesUntil: Int,    // minutes from now until it starts (can be negative while it is running)
    val daysAhead: Int,       // 0 = today, 1 = tomorrow ...
    val inProgress: Boolean
)

/**
 * The classes of the account that is logged in right now.
 * AppStorage fills weekClasses when someone logs in. New accounts start empty.
 */
object SampleClasses {
    private fun at(hour: Int, minute: Int = 0) = hour * 60 + minute

    /** Kept so old code still compiles. It is only part of the demo account's classes. */
    val nextClass = ClassItem(
        id = 1, name = "Math 101", day = 0,
        startMinutes = at(8), endMinutes = at(9, 30),
        room = "Room 204", color = SubjectColor.Indigo, instructor = "Dr. Anika Patel"
    )

    /** The classes only the demo account (student@uni.edu) starts with. */
    fun demoClasses(): List<ClassItem> {
        val biologyLab =
            ClassItem(2, "Biology Lab", 0, at(10), at(11, 20), "CS Lab", SubjectColor.Teal, shortName = "Bio Lab")
        val english =
            ClassItem(4, "English", 0, at(15), at(16), "Room 111", SubjectColor.Pink)
        return listOf(
            // Monday
            nextClass,
            biologyLab,
            english,
            // Tuesday
            ClassItem(5, "Modern History", 1, at(9), at(10, 15), "Room 110", SubjectColor.Orange, shortName = "History"),
            ClassItem(6, "Design Studio", 1, at(14, 30), at(16), "Studio 5", SubjectColor.Violet, shortName = "Design"),
            // Wednesday
            ClassItem(7, "Math 101", 2, at(8), at(9, 30), "Room 204", SubjectColor.Indigo),
            ClassItem(8, "English", 2, at(15), at(16), "Room 111", SubjectColor.Pink),
            // Thursday
            ClassItem(9, "Modern History", 3, at(9), at(10, 15), "Room 110", SubjectColor.Orange, shortName = "History"),
            ClassItem(10, "Design Studio", 3, at(14, 30), at(16), "Studio 5", SubjectColor.Violet, shortName = "Design"),
            // Friday
            ClassItem(11, "Math 101", 4, at(8), at(9, 30), "Room 204", SubjectColor.Indigo),
            ClassItem(12, "Chemistry Lab", 4, at(10, 30), at(12), "Lab 3", SubjectColor.Green, shortName = "Lab")
        ).map { it.copy(reminderMinutes = 15) }
    }

    /** The whole week for the logged-in account, shown on the Schedule screen. */
    val weekClasses = mutableListOf<ClassItem>()

    /** Classes happening today (0 = Monday ... 6 = Sunday), earliest first. Shown on Home. */
    val todaysClasses: List<ClassItem>
        get() {
            val today = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
            return weekClasses.filter { it.day == today }.sortedBy { it.startMinutes }
        }

    /** The class that is running now, or the next one that will start. Null if there are no classes. */
    fun upcoming(): UpcomingClass? {
        val now = Calendar.getInstance()
        val today = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        for (ahead in 0..7) {
            val day = (today + ahead) % 7
            val classes = weekClasses.filter { it.day == day }.sortedBy { it.startMinutes }
            val pick = if (ahead == 0) {
                classes.firstOrNull { it.endMinutes > nowMinutes }   // running now, or still to come today
            } else {
                classes.firstOrNull()
            }
            if (pick != null) {
                return UpcomingClass(
                    item = pick,
                    minutesUntil = ahead * 24 * 60 + pick.startMinutes - nowMinutes,
                    daysAhead = ahead,
                    inProgress = ahead == 0 && pick.startMinutes <= nowMinutes
                )
            }
        }
        return null
    }

    fun find(id: Int): ClassItem? = weekClasses.firstOrNull { it.id == id }

    fun remove(id: Int) {
        weekClasses.removeAll { it.id == id }
    }

    fun update(item: ClassItem) {
        val index = weekClasses.indexOfFirst { it.id == item.id }
        if (index >= 0) weekClasses[index] = item
    }

    fun nextId(): Int = (weekClasses.maxOfOrNull { it.id } ?: 0) + 1

    /** A class on the same day whose time overlaps the given time, or null if it is free. */
    fun conflictFor(day: Int, start: Int, end: Int, ignoreId: Int? = null): ClassItem? =
        weekClasses.firstOrNull {
            it.id != ignoreId && it.day == day && start < it.endMinutes && end > it.startMinutes
        }
}