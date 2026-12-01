package com.example.classschedulereminderapplication.data

import android.content.Context
import android.content.SharedPreferences
import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.data.model.SubjectColor
import org.json.JSONArray
import org.json.JSONObject

/**
 * Saves the app's data on the phone and loads it again when the app opens.
 * load() runs when the app starts, save() runs whenever the app goes to the background.
 */
object AppStorage {
    private const val PREFS = "class_schedule_reminder"

    /** true: a brand-new install starts with the sample classes (good for demos). false: starts empty. */
    private const val START_WITH_SAMPLE_CLASSES = true

    private var loaded = false

    private fun colorOf(name: String): SubjectColor =
        SubjectColor.values().firstOrNull { it.name == name } ?: SubjectColor.Indigo

    // ------------------------------------------------------------------ load

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        runCatching { prefs.getString("auth", null)?.let { AuthRepository.importJson(it) } }
        runCatching {
            prefs.getString("theme", null)?.let { saved ->
                ThemeMode.values().firstOrNull { it.name == saved }?.let { ThemeSettings.mode = it }
            }
        }
        runCatching { loadSettings(prefs) }
        runCatching { loadClasses(prefs) }
        runCatching { loadNotifications(prefs) }
    }

    private fun loadSettings(prefs: SharedPreferences) {
        prefs.getString("language", null)?.let { AppSettings.language = it }
        if (prefs.contains("classNotifications")) {
            AppSettings.classNotifications = prefs.getBoolean("classNotifications", true)
        }
        if (prefs.contains("defaultReminder")) {
            AppSettings.defaultReminderMinutes = prefs.getInt("defaultReminder", 15)
        }
        prefs.getString("alertStyle", null)?.let { saved ->
            AlertStyle.values().firstOrNull { it.name == saved }?.let { AppSettings.alertStyle = it }
        }
        if (prefs.contains("dailySummary")) {
            AppSettings.dailySummary = prefs.getBoolean("dailySummary", true)
        }
        if (prefs.contains("summaryMinutes")) {
            AppSettings.summaryMinutes = prefs.getInt("summaryMinutes", 7 * 60)
        }
        prefs.getString("summaryDays", null)?.let { saved ->
            AppSettings.summaryDays = saved.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        }
    }

    private fun loadClasses(prefs: SharedPreferences) {
        val list = SampleClasses.weekClasses
        val saved = prefs.getString("classes", null)
        if (saved == null) {
            // First launch ever
            if (!START_WITH_SAMPLE_CLASSES) list.clear()
            return
        }
        val array = JSONArray(saved)
        list.clear()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            list.add(
                ClassItem(
                    id = o.getInt("id"),
                    name = o.getString("name"),
                    day = o.getInt("day"),
                    startMinutes = o.getInt("start"),
                    endMinutes = o.getInt("end"),
                    room = o.getString("room"),
                    color = colorOf(o.getString("color")),
                    instructor = if (o.isNull("instructor")) null else o.getString("instructor"),
                    shortName = o.getString("shortName"),
                    notes = o.optString("notes", ""),
                    reminderMinutes = if (o.isNull("reminder")) null else o.getInt("reminder")
                )
            )
        }
    }

    private fun loadNotifications(prefs: SharedPreferences) {
        val saved = prefs.getString("notifications", null) ?: return
        val array = JSONArray(saved)
        val items = NotificationRepository.items
        items.clear()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            items.add(
                AppNotification(
                    id = o.getInt("id"),
                    title = o.getString("title"),
                    message = o.getString("message"),
                    timeLabel = o.getString("timeLabel"),
                    section = NotificationSection.values()
                        .firstOrNull { it.name == o.getString("section") } ?: NotificationSection.Earlier,
                    color = colorOf(o.getString("color")),
                    unread = o.getBoolean("unread")
                )
            )
        }
    }

    // ------------------------------------------------------------------ save

    fun save(context: Context) {
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()

        editor.putString("auth", AuthRepository.exportJson())
        editor.putString("theme", ThemeSettings.mode.name)

        editor.putString("language", AppSettings.language)
        editor.putBoolean("classNotifications", AppSettings.classNotifications)
        editor.putInt("defaultReminder", AppSettings.defaultReminderMinutes)
        editor.putString("alertStyle", AppSettings.alertStyle.name)
        editor.putBoolean("dailySummary", AppSettings.dailySummary)
        editor.putInt("summaryMinutes", AppSettings.summaryMinutes)
        editor.putString("summaryDays", AppSettings.summaryDays.joinToString(","))

        val classes = JSONArray()
        SampleClasses.weekClasses.forEach { c ->
            classes.put(
                JSONObject()
                    .put("id", c.id)
                    .put("name", c.name)
                    .put("day", c.day)
                    .put("start", c.startMinutes)
                    .put("end", c.endMinutes)
                    .put("room", c.room)
                    .put("color", c.color.name)
                    .put("instructor", c.instructor ?: JSONObject.NULL)
                    .put("shortName", c.shortName)
                    .put("notes", c.notes)
                    .put("reminder", c.reminderMinutes ?: JSONObject.NULL)
            )
        }
        editor.putString("classes", classes.toString())

        val notifications = JSONArray()
        NotificationRepository.items.forEach { n ->
            notifications.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("message", n.message)
                    .put("timeLabel", n.timeLabel)
                    .put("section", n.section.name)
                    .put("color", n.color.name)
                    .put("unread", n.unread)
            )
        }
        editor.putString("notifications", notifications.toString())

        editor.apply()
    }
}