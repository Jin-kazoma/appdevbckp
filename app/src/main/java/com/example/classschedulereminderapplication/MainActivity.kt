package com.example.classschedulereminderapplication

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import com.example.classschedulereminderapplication.data.AppStorage
import com.example.classschedulereminderapplication.data.LocaleHelper
import com.example.classschedulereminderapplication.data.ThemeMode
import com.example.classschedulereminderapplication.data.ThemeSettings
import com.example.classschedulereminderapplication.navigation.AppNavHost
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

class MainActivity : ComponentActivity() {

    // Use the language chosen in Settings for every text in the app
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Bring back everything that was saved last time
        AppStorage.load(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            val dark = when (ThemeSettings.mode) {
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
                ThemeMode.System -> systemDark
            }

            // Keep the status bar and navigation bar icons readable in both themes
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { _ -> dark },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.argb(0xe6, 0xFF, 0xFF, 0xFF),
                        Color.argb(0x80, 0x1b, 0x1b, 0x1b)
                    ) { _ -> dark }
                )
                onDispose { }
            }

            ClassScheduleReminderApplicationTheme(darkTheme = dark) {
                AppNavHost()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Save everything whenever the app goes to the background
        AppStorage.save(applicationContext)
    }
}