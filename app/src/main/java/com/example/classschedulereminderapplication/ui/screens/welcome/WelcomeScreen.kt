package com.example.classschedulereminderapplication.ui.screens.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.ui.components.OutlinedAppButton
import com.example.classschedulereminderapplication.ui.components.PrimaryButton
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

/**
 * Welcome screen (Figma frame "Welcome", node 33:1528).
 * The status bar and gesture bar in the design are drawn by Android itself,
 * so they are not rebuilt here.
 */
@Composable
fun WelcomeScreen(
    onLogInClick: () -> Unit,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 40.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        BrandIntroduction()
        ScheduleIllustration()
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PrimaryButton(
                text = stringResource(R.string.welcome_log_in),
                onClick = onLogInClick
            )
            OutlinedAppButton(
                text = stringResource(R.string.welcome_sign_up),
                onClick = onSignUpClick
            )
        }
    }
}

@Composable
private fun BrandIntroduction() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AppLogo()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.welcome_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.welcome_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AppLogo() {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_calendar),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .size(40.dp)
        )
        // Small bell badge in the bottom-right corner of the logo
        Box(
            modifier = Modifier
                .offset(x = 42.dp, y = 40.dp)
                .size(26.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.primary)
                .border(2.dp, Color.White, RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_bell),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** Decorative illustration: a Monday calendar card on a book, with bell and check bubbles. */
@Composable
private fun ScheduleIllustration() {
    val primary = MaterialTheme.colorScheme.primary
    val teal = MaterialTheme.colorScheme.secondary

    Box(modifier = Modifier.size(width = 328.dp, height = 240.dp)) {
        // Soft backdrop circle behind the calendar card
        Box(
            modifier = Modifier
                .offset(x = 48.dp, y = 12.dp)
                .size(width = 232.dp, height = 216.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        )
        // Book cover, pages and notebook
        Box(
            modifier = Modifier
                .offset(x = 42.dp, y = 168.dp)
                .size(width = 232.dp, height = 28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(primary)
        )
        Box(
            modifier = Modifier
                .offset(x = 56.dp, y = 177.dp)
                .size(width = 216.dp, height = 12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White)
        )
        Box(
            modifier = Modifier
                .offset(x = 60.dp, y = 196.dp)
                .size(width = 204.dp, height = 16.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(teal)
        )

        CalendarCard(modifier = Modifier.offset(x = 72.dp, y = 32.dp))

        // Bell bubble (right)
        Box(
            modifier = Modifier
                .offset(x = 232.dp, y = 112.dp)
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(primary),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_bell_ring),
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
        }
        // Check bubble (left)
        Box(
            modifier = Modifier
                .offset(x = 36.dp, y = 76.dp)
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
        // Accent dots
        Box(
            modifier = Modifier
                .offset(x = 274.dp, y = 56.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(teal)
        )
        Box(
            modifier = Modifier
                .offset(x = 40.dp, y = 144.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(primary)
        )
    }
}

@Composable
private fun CalendarCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .size(width = 184.dp, height = 144.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.welcome_illustration_day),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Image(
                painter = painterResource(R.drawable.ic_sun),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ClassBlock(
                accent = MaterialTheme.colorScheme.primary,
                background = MaterialTheme.colorScheme.primaryContainer,
                labelWidth = 80.dp
            )
            ClassBlock(
                accent = MaterialTheme.colorScheme.secondary,
                background = MaterialTheme.colorScheme.secondaryContainer,
                labelWidth = 64.dp
            )
        }
    }
}

@Composable
private fun ClassBlock(accent: Color, background: Color, labelWidth: Dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent)
        )
        Box(
            modifier = Modifier
                .size(width = labelWidth, height = 6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(accent)
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun WelcomeScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        WelcomeScreen(onLogInClick = {}, onSignUpClick = {})
    }
}
