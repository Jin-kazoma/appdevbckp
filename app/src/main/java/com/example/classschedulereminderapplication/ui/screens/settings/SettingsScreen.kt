package com.example.classschedulereminderapplication.ui.screens.settings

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.AuthRepository
import com.example.classschedulereminderapplication.ui.components.AppDialog
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.components.BottomNavBar
import com.example.classschedulereminderapplication.ui.components.BottomNavItem
import com.example.classschedulereminderapplication.ui.theme.CardBorder
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme
import com.example.classschedulereminderapplication.ui.theme.ErrorRed

private val DangerSoft: Color
    @Composable get() = MaterialTheme.colorScheme.errorContainer

/**
 * Settings screen (Figma "Settings" 51:10163). Rows open other screens; Log Out asks first.
 */
@Composable
fun SettingsScreen(
    onProfileClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onReminderSettingsClick: () -> Unit,
    onThemeClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onHelpClick: () -> Unit,
    onAboutClick: () -> Unit,
    onLoggedOut: () -> Unit,
    onNavItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProfileCard(onClick = onProfileClick)

            SettingsGroup(title = stringResource(R.string.settings_account)) {
                SettingsRow(AppIcons.UserRound, stringResource(R.string.settings_profile), onProfileClick)
                SettingsRow(AppIcons.Lock, stringResource(R.string.settings_change_password), onChangePasswordClick)
            }

            SettingsGroup(title = stringResource(R.string.settings_preferences)) {
                SettingsRow(AppIcons.BellRing, stringResource(R.string.settings_reminder), onReminderSettingsClick)
                SettingsRow(AppIcons.Palette, stringResource(R.string.settings_theme), onThemeClick)
                SettingsRow(AppIcons.Globe, stringResource(R.string.settings_language), onLanguageClick)
            }

            SettingsGroup(title = stringResource(R.string.settings_support)) {
                SettingsRow(AppIcons.CircleHelp, stringResource(R.string.settings_help), onHelpClick)
                SettingsRow(AppIcons.Info, stringResource(R.string.settings_about), onAboutClick)
            }

            SettingsCard {
                SettingsRow(
                    icon = AppIcons.LogOut,
                    label = stringResource(R.string.settings_log_out),
                    onClick = { showLogoutDialog = true },
                    isDanger = true
                )
            }
        }

        BottomNavBar(selected = BottomNavItem.Settings, onItemClick = onNavItemClick)
    }

    if (showLogoutDialog) {
        AppDialog(
            title = stringResource(R.string.logout_title),
            message = stringResource(R.string.logout_message),
            dismissText = stringResource(R.string.logout_cancel),
            confirmText = stringResource(R.string.settings_log_out),
            onDismissClick = { showLogoutDialog = false },
            onConfirmClick = {
                showLogoutDialog = false
                AuthRepository.logout()
                onLoggedOut()
            },
            confirmColor = DangerSoft,
            confirmTextColor = ErrorRed
        )
    }
}

@Composable
private fun ProfileCard(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val name = AuthRepository.currentUserName.ifBlank { "Student" }
    val email = AuthRepository.currentUserEmail

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, CardBorder, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.first().uppercase(),
                style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
                color = colors.primary
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (email.isNotEmpty()) {
                Text(
                    text = email,
                    style = TextStyle(fontSize = 12.sp),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = AppIcons.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = colors.onSurfaceVariant
        )
    }
}

/** A small gray heading with a white rounded card of rows below it. */
@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = TextStyle(
                fontSize = 11.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.7.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SettingsCard(content = content)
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
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    isDanger: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDanger) DangerSoft else colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (isDanger) ErrorRed else colors.primary
            )
        }
        Text(
            text = label,
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
            color = if (isDanger) ErrorRed else colors.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (!isDanger) {
            Icon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SettingsScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        SettingsScreen(
            onProfileClick = {},
            onChangePasswordClick = {},
            onReminderSettingsClick = {},
            onThemeClick = {},
            onLanguageClick = {},
            onHelpClick = {},
            onAboutClick = {},
            onLoggedOut = {},
            onNavItemClick = {}
        )
    }
}