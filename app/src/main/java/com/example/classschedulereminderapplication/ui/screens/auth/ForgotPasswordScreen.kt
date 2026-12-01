package com.example.classschedulereminderapplication.ui.screens.auth

import android.util.Patterns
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.AppStorage
import com.example.classschedulereminderapplication.data.AuthRepository
import com.example.classschedulereminderapplication.data.EmailSender
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.components.AppTextField
import com.example.classschedulereminderapplication.ui.components.PrimaryButton
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Forgot password: emails a temporary password to the account's email.
 * The password is only changed after the email was sent successfully.
 */
@Composable
fun ForgotPasswordScreen(
    onBackClick: () -> Unit,
    onBackToLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var sentTo by remember { mutableStateOf<String?>(null) }

    val invalidText = stringResource(R.string.fpw_error_invalid)
    val noAccountText = stringResource(R.string.fpw_error_no_account)
    val demoText = stringResource(R.string.fpw_error_demo)
    val notConfiguredText = stringResource(R.string.fpw_error_not_configured)
    val failedText = stringResource(R.string.fpw_error_failed)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Back arrow
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.CenterStart
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = stringResource(R.string.back),
                    modifier = Modifier.size(24.dp),
                    tint = colors.onBackground
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (sentTo == null) AppIcons.Lock else AppIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = colors.primary
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            if (sentTo == null) {
                Text(
                    text = stringResource(R.string.fpw_title),
                    style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.fpw_message),
                    style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, textAlign = TextAlign.Center),
                    color = colors.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))

                AppTextField(
                    label = stringResource(R.string.fpw_email),
                    value = email,
                    onValueChange = { email = it; errorText = null },
                    placeholder = stringResource(R.string.fpw_email_hint),
                    isError = errorText != null
                )
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText.orEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.error
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                PrimaryButton(
                    text = stringResource(if (sending) R.string.fpw_sending else R.string.fpw_send),
                    onClick = {
                        if (!sending) {
                            val key = email.trim().lowercase()
                            when {
                                key.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(key).matches() ->
                                    errorText = invalidText
                                key == AppStorage.DEMO_EMAIL ->
                                    errorText = demoText
                                !AuthRepository.hasAccount(key) ->
                                    errorText = noAccountText
                                !EmailSender.isConfigured() ->
                                    errorText = notConfiguredText
                                else -> {
                                    sending = true
                                    errorText = null
                                    val temp = AuthRepository.newTemporaryPassword()
                                    val subject = context.getString(R.string.fpw_mail_subject)
                                    val body = context.getString(R.string.fpw_mail_body, temp)
                                    scope.launch {
                                        val ok = withContext(Dispatchers.IO) {
                                            EmailSender.send(key, subject, body)
                                        }
                                        if (ok) {
                                            // only now is the password really changed
                                            AuthRepository.setPasswordFor(key, temp)
                                            AppStorage.save(context)
                                            sentTo = key
                                        } else {
                                            errorText = failedText
                                        }
                                        sending = false
                                    }
                                }
                            }
                        }
                    }
                )
            } else {
                Text(
                    text = stringResource(R.string.fpw_sent_title),
                    style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.fpw_sent_message, sentTo.orEmpty()),
                    style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, textAlign = TextAlign.Center),
                    color = colors.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))
                PrimaryButton(
                    text = stringResource(R.string.fpw_back_to_login),
                    onClick = onBackToLoginClick
                )
            }

            if (sentTo == null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.fpw_back_to_login),
                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onBackToLoginClick)
                        .padding(8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ForgotPasswordScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        ForgotPasswordScreen(onBackClick = {}, onBackToLoginClick = {})
    }
}