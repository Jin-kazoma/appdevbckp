package com.example.classschedulereminderapplication.data

/** Year levels are saved in English and shown in the app's language. */
object YearLevels {
    private val english = listOf("1st Year", "2nd Year", "3rd Year", "4th Year", "5th Year")

    // every language the app has, so an old translated value can still be recognised
    private val all = listOf(
        english,
        listOf("Unang Taon", "Ikalawang Taon", "Ikatlong Taon", "Ikaapat na Taon", "Ikalimang Taon"),
        listOf("1.er año", "2.º año", "3.er año", "4.º año", "5.º año")
    )

    /** The English value for any saved or chosen year level. */
    fun canonical(value: String): String {
        for (list in all) {
            val index = list.indexOf(value)
            if (index >= 0) return english[index]
        }
        return value
    }

    /** The text to show, picked from the current language's list. */
    fun display(value: String, localized: List<String>): String {
        val index = english.indexOf(canonical(value))
        return if (index >= 0 && index < localized.size) localized[index] else value
    }
}