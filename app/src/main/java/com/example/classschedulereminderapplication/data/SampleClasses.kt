package com.example.classschedulereminderapplication.data

import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.data.model.SubjectColor
import java.util.Calendar

/**
 * Fake classes so the screens have something to show. weekClasses can be changed while the
 * app is open (add / edit / delete). It resets when the app closes; we make it permanent later.
 */
object SampleClasses {
    private fun at(hour: Int, minute: Int = 0) = hour * 60 + minute

    val nextClass = ClassItem(
        id = 1, name = "Math 101", day = 0,
        startMinutes = at(8), endMinutes = at(9, 30),
        room = "Room 204", color = SubjectColor.Indigo, instructor = "Dr. Anika Patel"
    )

    private val biologyLab =
        ClassItem(2, "Biology Lab", 0, at(10), at(11, 20), "CS Lab", SubjectColor.Teal, shortName = "Bio Lab")
    private val english =
        ClassItem(4, "English", 0, at(15), at(16), "Room 111", SubjectColor.Pink)

    /** The whole week, shown on the Schedule screen. */
    val weekClasses = mutableListOf(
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
    )

    /** Classes happening today (0 = Monday ... 6 = Sunday), earliest first. Shown on Home. */
    val todaysClasses: List<ClassItem>
        get() {
            val today = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
            return weekClasses.filter { it.day == today }.sortedBy { it.startMinutes }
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