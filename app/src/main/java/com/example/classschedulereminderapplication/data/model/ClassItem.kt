package com.example.classschedulereminderapplication.data.model

/** Subject colors (the 6 colors in the Figma palette). */
enum class SubjectColor(val argb: Long) {
    Indigo(0xFF4F6BED),
    Teal(0xFF14B8A6),
    Pink(0xFFEC4899),
    Orange(0xFFF97316),
    Violet(0xFF8B5CF6),
    Green(0xFF22C55E)
}

data class ClassItem(
    val id: Int,
    val name: String,
    val day: Int,            // 0 = Monday ... 6 = Sunday
    val startMinutes: Int,   // minutes after midnight, e.g. 8:00 AM = 480
    val endMinutes: Int,
    val room: String,
    val color: SubjectColor,
    val instructor: String? = null,
    val shortName: String = name, // shorter name for the narrow timetable blocks
    val notes: String = "",
    val reminderMinutes: Int? = null // null = no reminder
) {
    /** For example "8:00–9:30 AM" or "11:00 AM–1:00 PM". */
    val time: String get() = formatTimeRange(startMinutes, endMinutes)
}

private fun clock(minutes: Int, withSuffix: Boolean): String {
    val hour24 = minutes / 60
    val minute = minutes % 60
    val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    val suffix = if (hour24 < 12) "AM" else "PM"
    val text = "$hour12:${minute.toString().padStart(2, '0')}"
    return if (withSuffix) "$text $suffix" else text
}

/** One time of day, for example "3:30 PM". */
fun formatTime(minutes: Int): String = clock(minutes, true)

fun formatTimeRange(startMinutes: Int, endMinutes: Int): String {
    val sameHalfOfDay = (startMinutes / 60 < 12) == (endMinutes / 60 < 12)
    return if (sameHalfOfDay) {
        "${clock(startMinutes, false)}–${clock(endMinutes, true)}"
    } else {
        "${clock(startMinutes, true)}–${clock(endMinutes, true)}"
    }
}