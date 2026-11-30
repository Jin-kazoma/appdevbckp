package com.example.classschedulereminderapplication.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemeMode { Light, Dark, System }

/** The theme the person picked. The whole app watches this and changes colors right away. */
object ThemeSettings {
    var mode: ThemeMode by mutableStateOf(ThemeMode.Light)
}