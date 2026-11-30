package com.example.classschedulereminderapplication.ui.screens.auth

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.ui.components.AppTextField
import com.example.classschedulereminderapplication.ui.components.BackBar
import com.example.classschedulereminderapplication.ui.components.PrimaryButton
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

/**
 * Forgot password screen (Figma frames "Forgot password - default" 33:1859
 * and "Forgot password - email sent" 33:1893). One screen, two states.
 *
 * No email is actually sent yet (that needs a server). We always show the
 * "Check your email" state for a valid email, so the screen never reveals
 * whether an account exists.
 */
@Composable
fun ForgotPasswordScreen(
    onBackClick: () -> Unit,
    onBackToLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<Int?>(null) }
    var sentTo by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        BackBar(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 32.dp)
        ) {
            val address = sentTo
            if (address == null) {
                ResetForm(
                    email = email,
                    onEmailChange = { email = it; emailError = null },
                    errorRes = emailError,
                    onSendClick = {
                        emailError = when {
                            email.isBlank() -> R.string.signup_error_email_required
                            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                                R.string.signup_error_email_invalid
                            else -> null
                        }
                        if (emailError == null) sentTo = email.trim()
                    }
                )
            } else {
                EmailSentContent(address = address, onBackToLoginClick = onBackToLoginClick)
            }
        }
    }
}

@Composable
private fun ResetForm(
    email: String,
    onEmailChange: (String) -> Unit,
    errorRes: Int?,
    onSendClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
        // Key symbol
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_key_round),
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.forgot_title),
                style = MaterialTheme.typography.headlineMedium.copy(lineHeight = 36.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.forgot_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppTextField(
                label = stringResource(R.string.field_email),
                value = email,
                onValueChange = onEmailChange,
                placeholder = stringResource(R.string.field_email_placeholder),
                keyboardType = KeyboardType.Email,
                isError = errorRes != null
            )
            errorRes?.let {
                Text(
                    text = stringResource(it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        PrimaryButton(
            text = stringResource(R.string.forgot_send_link),
            onClick = onSendClick
        )
    }
}

@Composable
private fun EmailSentContent(address: String, onBackToLoginClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_check_success),
                contentDescription = null,
                modifier = Modifier.size(48.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.forgot_sent_title),
                style = MaterialTheme.typography.headlineMedium.copy(lineHeight = 36.sp),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.forgot_sent_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = stringResource(R.string.forgot_sent_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        PrimaryButton(
            text = stringResource(R.string.forgot_back_to_login),
            onClick = onBackToLoginClick
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ForgotPasswordScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        ForgotPasswordScreen(onBackClick = {}, onBackToLoginClick = {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EmailSentPreview() {
    ClassScheduleReminderApplicationTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            EmailSentContent(address = "pedro.santos@uni.edu", onBackToLoginClick = {})
        }
    }
}