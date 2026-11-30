package com.example.classschedulereminderapplication.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
//import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.ThemeMode
import com.example.classschedulereminderapplication.data.ThemeSettings
import com.example.classschedulereminderapplication.ui.theme.CardBorder
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

private val RightHalf = GenericShape { size, _ ->
    addRect(Rect(size.width / 2f, 0f, size.width, size.height))
}

/**
 * Theme screen (Figma "Theme" 51:10703): Light, Dark or System.
 * Picking one changes the whole app straight away.
 */
@Composable
fun ThemeScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val mode = ThemeSettings.mode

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
                text = stringResource(R.string.theme_title),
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
                text = stringResource(R.string.theme_intro),
                style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
                color = colors.onSurfaceVariant
            )

            ThemeOption(
                title = stringResource(R.string.theme_light),
                description = stringResource(R.string.theme_light_desc),
                selected = mode == ThemeMode.Light,
                onClick = { ThemeSettings.mode = ThemeMode.Light }
            ) { MiniPhone(dark = false) }

            ThemeOption(
                title = stringResource(R.string.theme_dark),
                description = stringResource(R.string.theme_dark_desc),
                selected = mode == ThemeMode.Dark,
                onClick = { ThemeSettings.mode = ThemeMode.Dark }
            ) { MiniPhone(dark = true) }

            ThemeOption(
                title = stringResource(R.string.theme_system),
                description = stringResource(R.string.theme_system_desc),
                selected = mode == ThemeMode.System,
                onClick = { ThemeSettings.mode = ThemeMode.System }
            ) {
                // Left half light, right half dark
                Box(modifier = Modifier.size(width = 96.dp, height = 112.dp)) {
                    MiniPhone(dark = false)
                    MiniPhone(dark = true, modifier = Modifier.clip(RightHalf))
                }
            }
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) colors.primary else CardBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        preview()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
            Text(
                text = description,
                style = TextStyle(fontSize = 12.sp),
                color = colors.onSurfaceVariant
            )
        }
        RadioDot(selected = selected)
    }
}

@Composable
private fun RadioDot(selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    val ringColor = if (selected) colors.primary else colors.onSurfaceVariant
    Box(
        modifier = Modifier
            .size(24.dp)
            .border(2.dp, ringColor, CircleShape),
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

/** A tiny drawing of the Home screen in the light or dark theme. */
@Composable
private fun MiniPhone(dark: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(8.dp)
    val background = if (dark) Color(0xFF121420) else Color(0xFFF7F8FC)
    val rowColor = if (dark) Color(0xFF1E2132) else Color.White
    val cardColor = if (dark) Color(0xFF7C93FF) else Color(0xFF4F6BED)
    val ink = if (dark) Color(0xFFF2F3F8) else Color(0xFF1C1E2B)
    val gray = if (dark) Color(0xFFA5A9BD) else Color(0xFF686B7A)
    val cardInk = if (dark) Color(0xFF14172B) else Color.White
    val avatar = if (dark) Color(0xFF2B3157) else Color(0xFFE8ECFF)

    Column(
        modifier = modifier
            .size(width = 96.dp, height = 112.dp)
            .clip(shape)
            .background(background)
            .then(if (dark) Modifier else Modifier.border(1.dp, Color(0xFFD9DCE7), shape))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(avatar))
            Box(modifier = Modifier.width(44.dp).height(4.dp).clip(CircleShape).background(ink))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(cardColor)
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(modifier = Modifier.width(40.dp).height(4.dp).clip(CircleShape).background(cardInk))
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(cardInk.copy(alpha = 0.6f))
            )
        }
        MiniRow(rowColor, Color(0xFF14B8A6), gray)
        MiniRow(rowColor, Color(0xFFF97316), gray)
    }
}

@Composable
private fun MiniRow(background: Color, strip: Color, line: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(background),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(strip))
        Box(
            modifier = Modifier
                .padding(start = 5.dp)
                .width(34.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(line)
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ThemeScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        ThemeScreen(onBackClick = {})
    }
}