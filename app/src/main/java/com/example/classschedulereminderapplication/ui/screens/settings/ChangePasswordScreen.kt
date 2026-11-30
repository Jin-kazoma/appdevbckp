package com.example.classschedulereminderapplication.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.AuthRepository
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.components.AppTextField
import com.example.classschedulereminderapplication.ui.components.PrimaryButton
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

private enum class PasswordError { Missing, WrongCurrent, TooShort, SameAsCurrent, Mismatch }

/**
 * Change Password screen (Figma: default, error and success states).
 * One screen: the form first, then the "Password updated" page after a successful change.
 */
@Composable
fun ChangePasswordScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    var current by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var currentVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<PasswordError?>(null) }
    var done by remember { mutableStateOf(false) }

    fun submit() {
        error = when {
            current.isBlank() || newPassword.isBlank() || confirm.isBlank() -> PasswordError.Missing
            !AuthRepository.checkPassword(current) -> PasswordError.WrongCurrent
            newPassword.length < 8 -> PasswordError.TooShort
            newPassword == current -> PasswordError.SameAsCurrent
            newPassword != confirm -> PasswordError.Mismatch
            else -> null
        }
        if (error == null) {
            AuthRepository.changePassword(newPassword)
            done = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // App bar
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
                text = stringResource(R.string.change_password_title),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
                color = colors.onBackground
            )
        }

        if (done) {
            // Success state
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(88.dp))
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = colors.primary
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.change_password_done_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.change_password_done_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.change_password_done_note),
                    style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                PrimaryButton(
                    text = stringResource(R.string.change_password_back),
                    onClick = onBackClick
                )
            }
        } else {
            // Form state
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = stringResource(R.string.change_password_intro),
                    style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
                    color = colors.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Current password
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppTextField(
                            label = stringResource(R.string.change_password_current),
                            value = current,
                            onValueChange = { current = it; error = null },
                            placeholder = stringResource(R.string.change_password_current_hint),
                            isError = error == PasswordError.WrongCurrent ||
                                    (error == PasswordError.Missing && current.isBlank()),
                            isPassword = true,
                            passwordVisible = currentVisible,
                            onTogglePasswordVisibility = { currentVisible = !currentVisible }
                        )
                        if (error == PasswordError.WrongCurrent) {
                            ErrorText(stringResource(R.string.change_password_wrong_current))
                        }
                    }

                    // New password
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppTextField(
                            label = stringResource(R.string.change_password_new),
                            value = newPassword,
                            onValueChange = { newPassword = it; error = null },
                            placeholder = stringResource(R.string.change_password_new_hint),
                            isError = error == PasswordError.TooShort ||
                                    error == PasswordError.SameAsCurrent ||
                                    (error == PasswordError.Missing && newPassword.isBlank()),
                            isPassword = true,
                            passwordVisible = newVisible,
                            onTogglePasswordVisibility = { newVisible = !newVisible }
                        )
                        if (error == PasswordError.SameAsCurrent) {
                            ErrorText(stringResource(R.string.change_password_same))
                        }
                    }

                    // Confirm new password
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppTextField(
                            label = stringResource(R.string.change_password_confirm),
                            value = confirm,
                            onValueChange = { confirm = it; error = null },
                            placeholder = stringResource(R.string.change_password_confirm_hint),
                            isError = error == PasswordError.Mismatch ||
                                    (error == PasswordError.Missing && confirm.isBlank()),
                            isPassword = true,
                            passwordVisible = confirmVisible,
                            onTogglePasswordVisibility = { confirmVisible = !confirmVisible }
                        )
                        if (error == PasswordError.Mismatch) {
                            ErrorText(stringResource(R.string.change_password_mismatch))
                        }
                        if (error == PasswordError.Missing) {
                            ErrorText(stringResource(R.string.change_password_missing))
                        }
                    }

                    Text(
                        text = stringResource(R.string.change_password_rule),
                        style = TextStyle(fontSize = 12.sp),
                        color = if (error == PasswordError.TooShort) colors.error
                        else colors.onSurfaceVariant
                    )
                }

                PrimaryButton(
                    text = stringResource(R.string.change_password_update),
                    onClick = { submit() }
                )
            }
        }
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ChangePasswordScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        ChangePasswordScreen(onBackClick = {})
    }
}