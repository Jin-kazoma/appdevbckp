package com.example.classschedulereminderapplication.ui.screens.auth

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.AuthRepository
import com.example.classschedulereminderapplication.ui.components.AppTextField
import com.example.classschedulereminderapplication.ui.components.PrimaryButton
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

/**
 * Sign up screen (Figma frames "Sign up - default" 33:1676, "passwords don't match" 33:1731
 * and "email already in use" 33:1795). One screen covers all three states.
 */
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit,
    onSignUpSuccess: () -> Unit,
    onLogInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    // Error states. The message is a string resource id, or null when there is no error.
    var nameError by remember { mutableStateOf<Int?>(null) }
    var emailError by remember { mutableStateOf<Int?>(null) }
    var passwordTooShort by remember { mutableStateOf(false) }
    var passwordsMismatch by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Back arrow row (56dp tall, 40dp tap target)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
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
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Introduction
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.signup_title),
                    style = MaterialTheme.typography.headlineMedium.copy(lineHeight = 36.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.signup_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Account details
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(
                        label = stringResource(R.string.field_full_name),
                        value = fullName,
                        onValueChange = { fullName = it; nameError = null },
                        placeholder = stringResource(R.string.field_full_name_placeholder),
                        isError = nameError != null
                    )
                    nameError?.let { ErrorText(stringResource(it)) }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(
                        label = stringResource(R.string.field_email),
                        value = email,
                        onValueChange = { email = it; emailError = null },
                        placeholder = stringResource(R.string.field_email_placeholder),
                        keyboardType = KeyboardType.Email,
                        isError = emailError != null
                    )
                    emailError?.let { ErrorText(stringResource(it)) }
                }
                AppTextField(
                    label = stringResource(R.string.field_password),
                    value = password,
                    onValueChange = { password = it; passwordTooShort = false; passwordsMismatch = false },
                    placeholder = stringResource(R.string.field_password_placeholder),
                    isError = passwordTooShort,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onTogglePasswordVisibility = { passwordVisible = !passwordVisible }
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(
                        label = stringResource(R.string.field_confirm_password),
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; passwordsMismatch = false },
                        placeholder = stringResource(R.string.field_password_placeholder),
                        isError = passwordsMismatch,
                        isPassword = true,
                        passwordVisible = confirmVisible,
                        onTogglePasswordVisibility = { confirmVisible = !confirmVisible }
                    )
                    if (passwordsMismatch) {
                        ErrorText(stringResource(R.string.signup_error_passwords_mismatch))
                    }
                }
                Text(
                    text = stringResource(R.string.signup_password_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (passwordTooShort) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            // Actions
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                PrimaryButton(
                    text = stringResource(R.string.signup_create_account),
                    onClick = {
                        nameError = if (fullName.isBlank()) R.string.signup_error_name_required else null
                        emailError = when {
                            email.isBlank() -> R.string.signup_error_email_required
                            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                                R.string.signup_error_email_invalid
                            else -> null
                        }
                        passwordTooShort = password.length < 8
                        passwordsMismatch = confirmPassword != password

                        val allValid = nameError == null && emailError == null &&
                                !passwordTooShort && !passwordsMismatch
                        if (allValid) {
                            if (AuthRepository.register(email, password, fullName))  {
                                onSignUpSuccess()
                            } else {
                                emailError = R.string.signup_error_email_in_use
                            }
                        }
                    }
                )
                val prompt = stringResource(R.string.signup_have_account)
                val logIn = stringResource(R.string.welcome_log_in)
                Text(
                    text = buildAnnotatedString {
                        append(prompt)
                        append(" ")
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        ) { append(logIn) }
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onLogInClick)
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
private fun SignUpScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        SignUpScreen(onBackClick = {}, onSignUpSuccess = {}, onLogInClick = {})
    }
}