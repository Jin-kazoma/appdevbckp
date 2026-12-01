package com.example.classschedulereminderapplication.ui.screens.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.AppSettings
import com.example.classschedulereminderapplication.data.AppStorage
import com.example.classschedulereminderapplication.ui.theme.CardBorder
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

private class LanguageOption(val name: String, val native: String, val available: Boolean)

private val languages = listOf(
    LanguageOption("English", "English", true),
    LanguageOption("Filipino", "Filipino", true),
    LanguageOption("Spanish", "Español", true),
    LanguageOption("Japanese", "日本語", false),
    LanguageOption("Korean", "한국어", false)
)

private fun findActivity(context: Context): Activity? {
    var current = context
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/** Language screen (Figma "Language" 51:10785). */
@Composable
fun LanguageScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.CenterStart
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = stringResource(R.string.back),
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = stringResource(R.string.lang_title),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
                color = colors.onBackground
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.lang_intro),
                style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
                color = colors.onSurfaceVariant
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(colors.surface)
                    .border(1.dp, CardBorder, shape)
            ) {
                languages.forEach { option ->
                    LanguageRow(
                        name = option.name,
                        native = option.native,
                        available = option.available,
                        selected = AppSettings.language == option.name,
                        onClick = {
                            if (option.available && AppSettings.language != option.name) {
                                AppSettings.language = option.name
                                AppStorage.save(context)               // remember it right now
                                findActivity(context)?.recreate()      // redraw everything in the new language
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    name: String,
    native: String,
    available: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) colors.primaryContainer else colors.surface)
            .clickable(enabled = available, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) colors.primary
                else if (available) colors.onSurface
                else colors.onSurfaceVariant
            )
            Text(
                text = native,
                style = TextStyle(fontSize = 12.sp),
                color = colors.onSurfaceVariant
            )
        }
        if (available) {
            LanguageRadio(selected = selected)
        } else {
            Text(
                text = stringResource(R.string.lang_coming_soon),
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                color = colors.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun LanguageRadio(selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    val ring = if (selected) colors.primary else colors.onSurfaceVariant
    Box(
        modifier = Modifier
            .size(24.dp)
            .border(2.dp, ring, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun LanguageScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        LanguageScreen(onBackClick = {})
    }
}