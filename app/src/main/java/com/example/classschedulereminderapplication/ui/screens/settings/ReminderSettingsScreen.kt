package com.example.classschedulereminderapplication.ui.screens.settings

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.AlertStyle
import com.example.classschedulereminderapplication.data.AppSettings
import com.example.classschedulereminderapplication.data.ReminderNotifier
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.theme.CardBorder
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

private val reminderOptions = listOf(5, 10, 15, 30, 60)

/** Reminder Settings screen (Figma "Reminder Settings" 6:14292). */
@Composable
fun ReminderSettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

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
                text = stringResource(R.string.rs_title),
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
            // ---- Class notifications ----
            SettingsCard {
                ToggleHeader(
                    icon = AppIcons.Bell,
                    title = stringResource(R.string.rs_class_notifications),
                    subtitle = stringResource(R.string.rs_class_notifications_desc),
                    checked = AppSettings.classNotifications,
                    onCheckedChange = { AppSettings.classNotifications = it }
                )
                ReminderDropdown()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.rs_alert_style),
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = colors.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlertChip(
                            label = stringResource(R.string.rs_sound),
                            icon = AppIcons.Volume2,
                            selected = AppSettings.alertStyle == AlertStyle.Sound,
                            onClick = { AppSettings.alertStyle = AlertStyle.Sound },
                            modifier = Modifier.weight(1f)
                        )
                        AlertChip(
                            label = stringResource(R.string.rs_vibrate),
                            icon = AppIcons.Vibrate,
                            selected = AppSettings.alertStyle == AlertStyle.Vibrate,
                            onClick = { AppSettings.alertStyle = AlertStyle.Vibrate },
                            modifier = Modifier.weight(1f)
                        )
                        AlertChip(
                            label = stringResource(R.string.rs_silent),
                            icon = AppIcons.VolumeX,
                            selected = AppSettings.alertStyle == AlertStyle.Silent,
                            onClick = { AppSettings.alertStyle = AlertStyle.Silent },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ---- Daily summary ----
            SettingsCard {
                ToggleHeader(
                    icon = AppIcons.Sunrise,
                    title = stringResource(R.string.rs_daily_summary),
                    subtitle = stringResource(R.string.rs_daily_summary_desc),
                    checked = AppSettings.dailySummary,
                    onCheckedChange = { AppSettings.dailySummary = it }
                )
                SummaryTimeRow()
                DayPicker()
            }

            // ---- Info note ----
            val bannerShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bannerShape)
                    .background(colors.primaryContainer)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.Info,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = colors.primary
                )
                Text(
                    text = stringResource(R.string.rs_override_note),
                    style = TextStyle(fontSize = 13.sp),
                    color = colors.primary
                )
            }

            // ---- Test button ----
            TestReminderButton()
        }
    }
}

@Composable
private fun TestReminderButton() {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val shape = RoundedCornerShape(12.dp)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) ReminderNotifier.postTest(context)
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(shape)
                .background(colors.surface)
                .border(1.dp, colors.primary, shape)
                .clickable {
                    if (ReminderNotifier.notificationsAllowed(context)) {
                        ReminderNotifier.postTest(context)
                    } else if (Build.VERSION.SDK_INT >= 33) {
                        Toast.makeText(context, R.string.rem_permission_denied, Toast.LENGTH_LONG).show()
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = AppIcons.Bell,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.primary
            )
            Text(
                text = stringResource(R.string.rem_test_button),
                modifier = Modifier.padding(start = 8.dp),
                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                color = colors.primary
            )
        }
        Text(
            text = stringResource(R.string.rem_test_desc),
            style = TextStyle(fontSize = 12.sp),
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, CardBorder, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        content()
    }
}

@Composable
private fun ToggleHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = colors.primary
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
            Text(
                text = subtitle,
                style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
                color = colors.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.outline,
                uncheckedBorderColor = colors.outline
            )
        )
    }
}

@Composable
private fun reminderLabel(minutes: Int): String =
    if (minutes == 60) stringResource(R.string.rs_hour_before)
    else stringResource(R.string.rs_minutes_before, minutes)

@Composable
private fun ReminderDropdown() {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .border(1.dp, colors.outline, shape)
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.rs_default_reminder),
                    style = TextStyle(fontSize = 12.sp),
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = reminderLabel(AppSettings.defaultReminderMinutes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurface
                )
            }
            Icon(
                imageVector = AppIcons.ChevronDown,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.onSurfaceVariant
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            reminderOptions.forEach { minutes ->
                DropdownMenuItem(
                    text = { Text(reminderLabel(minutes)) },
                    onClick = {
                        AppSettings.defaultReminderMinutes = minutes
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun AlertChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val tint = if (selected) colors.primary else colors.onSurfaceVariant
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (selected) colors.primaryContainer else colors.surface)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else colors.outline, shape)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = tint
        )
        Text(
            text = label,
            modifier = Modifier.padding(start = 6.dp),
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = tint
        )
    }
}

private fun formatClock(totalMinutes: Int): String {
    val hour = totalMinutes / 60
    val minute = totalMinutes % 60
    val hour12 = if (hour % 12 == 0) 12 else hour % 12
    val suffix = if (hour < 12) "AM" else "PM"
    return "$hour12:${minute.toString().padStart(2, '0')} $suffix"
}

@Composable
private fun SummaryTimeRow() {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val pillShape = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = AppIcons.Clock,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.primary
            )
            Text(
                text = stringResource(R.string.rs_summary_time),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface
            )
        }
        Text(
            text = formatClock(AppSettings.summaryMinutes),
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            color = colors.primary,
            modifier = Modifier
                .clip(pillShape)
                .background(colors.surface)
                .border(1.dp, colors.primary, pillShape)
                .clickable {
                    val current = AppSettings.summaryMinutes
                    TimePickerDialog(
                        context,
                        { _, hour, minute -> AppSettings.summaryMinutes = hour * 60 + minute },
                        current / 60,
                        current % 60,
                        false
                    ).show()
                }
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun DayPicker() {
    val colors = MaterialTheme.colorScheme
    val letters = listOf("M", "T", "W", "T", "F", "S", "S")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        letters.forEachIndexed { index, letter ->
            val day = index + 1
            val selected = day in AppSettings.summaryDays
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.primary else colors.surface)
                    .then(
                        if (selected) Modifier
                        else Modifier.border(1.dp, colors.outline, CircleShape)
                    )
                    .clickable {
                        AppSettings.summaryDays =
                            if (selected) AppSettings.summaryDays - day
                            else AppSettings.summaryDays + day
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    color = if (selected) colors.onPrimary else colors.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ReminderSettingsScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        ReminderSettingsScreen(onBackClick = {})
    }
}