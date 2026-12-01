package com.example.classschedulereminderapplication.data

import android.content.Context
import android.content.SharedPreferences
import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.data.model.SubjectColor
import org.json.JSONArray
import org.json.JSONObject

/**
 * Saves the app's data on the phone and loads it again when the app opens.
 * Classes and notifications are kept separately for every account.
 * load() runs when the app starts, save() runs whenever the app goes to the background.
 */
object AppStorage {
    private const val PREFS = "class_schedule_reminder"

    /** The demo account starts with sample classes. Every other account starts empty. */
    const val DEMO_EMAIL = "student@uni.edu"

    private var loaded = false
    private var activeEmail = ""
    private var appContext: Context? = null

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun colorOf(name: String): SubjectColor =
        SubjectColor.values().firstOrNull { it.name == name } ?: SubjectColor.Indigo

    // ------------------------------------------------------------------ load

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        appContext = context.applicationContext
        val prefs = prefs(context)

        runCatching { prefs.getString("auth", null)?.let { AuthRepository.importJson(it) } }
        activeEmail = AuthRepository.currentUserEmail

        runCatching {
            prefs.getString("theme", null)?.let { saved ->
                ThemeMode.values().firstOrNull { it.name == saved }?.let { ThemeSettings.mode = it }
            }
        }
        runCatching { loadSettings(prefs) }
        runCatching { loadUserData(prefs, activeEmail) }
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

    /** Puts the classes and notifications of this account into memory. */
    private fun loadUserData(prefs: SharedPreferences, email: String) {
        val classes = SampleClasses.weekClasses
        val notifications = NotificationRepository.items
        classes.clear()
        notifications.clear()
        if (email.isEmpty()) return

        val isDemo = email == DEMO_EMAIL

        // "classes" and "notifications" (no email) are the old, shared keys from the earlier version
        val savedClasses = prefs.getString("classes_$email", null)
            ?: if (isDemo) prefs.getString("classes", null) else null
        if (savedClasses != null) {
            parseClasses(savedClasses, classes)
        } else if (isDemo) {
            classes.addAll(SampleClasses.demoClasses())
        }

        val savedNotifications = prefs.getString("notifications_$email", null)
            ?: if (isDemo) prefs.getString("notifications", null) else null
        if (savedNotifications != null) {
            parseNotifications(savedNotifications, notifications)
        } else if (isDemo) {
            notifications.addAll(NotificationRepository.demoItems())
        }
        NotificationRepository.refreshLabels()
    }

    private fun parseClasses(json: String, list: MutableList<ClassItem>) {
        val array = JSONArray(json)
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

    private fun parseNotifications(json: String, list: MutableList<AppNotification>) {
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            list.add(
                AppNotification(
                    id = o.getInt("id"),
                    title = o.getString("title"),
                    message = o.getString("message"),
                    timeLabel = o.getString("timeLabel"),
                    section = NotificationSection.values()
                        .firstOrNull { it.name == o.getString("section") } ?: NotificationSection.Earlier,
                    color = colorOf(o.getString("color")),
                    unread = o.getBoolean("unread"),
                    createdAt = o.optLong("createdAt", 0L)
                )
            )
        }
    }

    // ------------------------------------------------------------------ save

    fun save(context: Context) {
        if (!loaded) return   // never overwrite saved data with an empty, not-yet-loaded state
        val editor = prefs(context).edit()

        editor.putString("auth", AuthRepository.exportJson())
        editor.putString("theme", ThemeSettings.mode.name)

        editor.putString("language", AppSettings.language)
        editor.putBoolean("classNotifications", AppSettings.classNotifications)
        editor.putInt("defaultReminder", AppSettings.defaultReminderMinutes)
        editor.putString("alertStyle", AppSettings.alertStyle.name)
        editor.putBoolean("dailySummary", AppSettings.dailySummary)
        editor.putInt("summaryMinutes", AppSettings.summaryMinutes)
        editor.putString("summaryDays", AppSettings.summaryDays.joinToString(","))

        saveUserData(editor, activeEmail)
        editor.apply()

        // Rebuild the class reminders from the data that was just saved
        ReminderScheduler.rescheduleAll(context)
    }

    private fun saveUserData(editor: SharedPreferences.Editor, email: String) {
        if (email.isEmpty()) return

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
        editor.putString("classes_$email", classes.toString())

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
                    .put("createdAt", n.createdAt)
            )
        }
        editor.putString("notifications_$email", notifications.toString())
    }

    // ------------------------------------------------------------------ changing account

    /** Called by AuthRepository when someone logs in, signs up or logs out. */
    fun onUserChanged(newEmail: String) {
        val context = appContext ?: return
        if (!loaded) return

        val prefs = prefs(context)
        val editor = prefs.edit()
        saveUserData(editor, activeEmail)                       // keep the previous person's data
        editor.putString("auth", AuthRepository.exportJson())
        editor.apply()

        activeEmail = newEmail
        runCatching { loadUserData(prefs, newEmail) }           // bring in the new person's data
        ReminderScheduler.rescheduleAll(context)
    }
}