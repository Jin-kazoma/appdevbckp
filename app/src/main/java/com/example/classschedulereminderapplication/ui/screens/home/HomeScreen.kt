package com.example.classschedulereminderapplication.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.AuthRepository
import com.example.classschedulereminderapplication.data.SampleClasses
import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.components.BottomNavBar
import com.example.classschedulereminderapplication.ui.components.BottomNavItem
import com.example.classschedulereminderapplication.ui.components.ClassCard
import com.example.classschedulereminderapplication.ui.components.NextClassCard
import com.example.classschedulereminderapplication.ui.theme.CardBorder
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Home screen. Shows the next class and today's classes, or the
 * "No classes yet" page when the schedule is empty.
 * For now the classes are sample data and "Starts in 25 min" is fixed.
 */
@Composable
fun HomeScreen(
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onViewScheduleClick: () -> Unit,
    onAddClassClick: () -> Unit,
    onClassClick: (ClassItem) -> Unit,
    onNavItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
    onImportClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        HomeHeader(
            userName = AuthRepository.currentUserName,
            hasUnread = true,
            onNotificationsClick = onNotificationsClick,
            onProfileClick = onProfileClick
        )

        Box(modifier = Modifier.weight(1f)) {
            if (SampleClasses.weekClasses.isEmpty()) {
                EmptyHome(
                    onAddClick = onAddClassClick,
                    onImportClick = onImportClick
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, bottom = 88.dp), // room for the + button
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NextClassCard(
                        item = SampleClasses.nextClass,
                        minutesUntilStart = 25,
                        onClick = { onClassClick(SampleClasses.nextClass) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.home_todays_classes),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.home_view_schedule),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable(onClick = onViewScheduleClick)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SampleClasses.todaysClasses.forEach { item ->
                            ClassCard(item = item, onClick = { onClassClick(item) })
                        }
                    }
                }
            }

            AddClassButton(
                onClick = onAddClassClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }

        BottomNavBar(selected = BottomNavItem.Home, onItemClick = onNavItemClick)
    }
}

/** "No classes yet" page (Figma "Home - Empty" 6:13612). */
@Composable
private fun EmptyHome(
    onAddClick: () -> Unit,
    onImportClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EmptyIllustration()
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_empty_message),
            style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Filled pill button
        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(CircleShape)
                .background(colors.primary)
                .clickable(onClick = onAddClick)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = AppIcons.Plus,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.onPrimary
            )
            Text(
                text = stringResource(R.string.home_empty_add),
                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                color = colors.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Outlined button
        val outlineShape = RoundedCornerShape(12.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(outlineShape)
                .background(colors.surface)
                .border(1.dp, colors.primary, outlineShape)
                .clickable(onClick = onImportClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = AppIcons.Upload,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.primary
            )
            Text(
                text = stringResource(R.string.home_empty_import),
                modifier = Modifier.padding(start = 8.dp),
                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                color = colors.primary
            )
        }
    }
}

/** A calendar drawing inside a soft circle, with an orange sparkle. */
@Composable
private fun EmptyIllustration() {
    val colors = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(12.dp)

    Box(modifier = Modifier.size(width = 172.dp, height = 152.dp)) {
        Box(
            modifier = Modifier
                .size(148.dp)
                .align(Alignment.CenterStart)
                .clip(CircleShape)
                .background(colors.primaryContainer)
        )
        Column(
            modifier = Modifier
                .size(width = 104.dp, height = 88.dp)
                .align(Alignment.CenterStart)
                .offset(x = 22.dp)
                .clip(cardShape)
                .background(colors.surface)
                .border(3.dp, colors.primary, cardShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(colors.primary)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .border(1.5.dp, colors.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Plus,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = colors.primary
                    )
                }
            }
        }
        Icon(
            imageVector = AppIcons.Sparkle,
            contentDescription = null,
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.TopEnd),
            tint = Color(0xFFF97316)
        )
    }
}

@Composable
private fun HomeHeader(
    userName: String,
    hasUnread: Boolean,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val firstName = userName.substringBefore(" ").ifBlank { "there" }
    val today = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar + greeting: tap to open the profile
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onProfileClick),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = firstName.first().uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = greetingText(firstName),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
                    color = colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = today,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        // Notification bell with a red dot when there is something unread
        Box(modifier = Modifier.size(44.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, CardBorder, CircleShape)
                    .clickable(onClick = onNotificationsClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Bell,
                    contentDescription = stringResource(R.string.home_notifications),
                    modifier = Modifier.size(22.dp),
                    tint = colors.onSurface
                )
            }
            if (hasUnread) {
                Box(
                    modifier = Modifier
                        .offset(x = 28.dp, y = 9.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.error)
                )
            }
        }
    }
}

@Composable
private fun greetingText(firstName: String): String {
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when {
        hour < 12 -> R.string.home_greeting_morning
        hour < 18 -> R.string.home_greeting_afternoon
        else -> R.string.home_greeting_evening
    }
    return stringResource(greeting, firstName)
}

@Composable
private fun AddClassButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .size(56.dp)
            .shadow(6.dp, shape, spotColor = primary.copy(alpha = 0.4f))
            .clip(shape)
            .background(primary)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = AppIcons.Plus,
            contentDescription = stringResource(R.string.home_add_class),
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        HomeScreen(
            onNotificationsClick = {},
            onProfileClick = {},
            onViewScheduleClick = {},
            onAddClassClick = {},
            onClassClick = {},
            onNavItemClick = {}
        )
    }
}