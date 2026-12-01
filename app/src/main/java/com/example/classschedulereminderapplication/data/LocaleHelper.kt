package com.example.classschedulereminderapplication.data

import android.content.Context
import java.util.Locale

/** Makes the whole app use the language chosen in Settings. */
object LocaleHelper {
    /** Language names used in AppSettings.language -> language codes. */
    fun codeFor(language: String): String = when (language) {
        "Filipino" -> "fil"
        "Spanish" -> "es"
        else -> "en"
    }

    /**
     * Wraps a context so its texts come from the saved language.
     * It reads the saved choice straight from the phone's storage,
     * because it runs before the rest of the app has loaded.
     */
    fun wrap(context: Context): Context {
        val saved = context.getSharedPreferences("class_schedule_reminder", Context.MODE_PRIVATE)
            .getString("language", "English") ?: "English"
        val locale = Locale(codeFor(saved))
        Locale.setDefault(locale)
        val config = android.content.res.Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}