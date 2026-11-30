package com.example.classschedulereminderapplication.ui.screens.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.SampleClasses
import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.ui.components.AddClassFab
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.components.BottomNavBar
import com.example.classschedulereminderapplication.ui.components.BottomNavItem
import com.example.classschedulereminderapplication.ui.components.ClassCard
import com.example.classschedulereminderapplication.ui.components.toColor
import com.example.classschedulereminderapplication.ui.theme.BorderLight
import com.example.classschedulereminderapplication.ui.theme.CardBorder
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme
import com.example.classschedulereminderapplication.ui.theme.Indigo
import com.example.classschedulereminderapplication.ui.theme.Teal
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val ToggleTrack = Color(0xFFF0F2F8)
private val HourHeight = 34.dp   // height of one hour in the timetable
private val HeaderHeight = 16.dp // the day letter above each timetable column
private const val FirstHour = 8  // timetable starts at 8 AM
private const val LastHour = 18  // ...and ends at 6 PM

private enum class ScheduleView { List, Timetable }

/**
 * Schedule screen (Figma frames "Schedule - list" 6:13662 and "Schedule - timetable" 6:13767).
 * One screen with a List / Timetable switch. Tapping a day letter jumps to that day in the list.
 */
@Composable
fun ScheduleScreen(
    onAddClassClick: () -> Unit,
    onClassClick: (ClassItem) -> Unit,
    onNavItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var view by remember { mutableStateOf(ScheduleView.List) }
    // Today as 0 = Monday ... 6 = Sunday
    val todayIndex = remember { (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7 }
    var selectedDay by remember { mutableIntStateOf(todayIndex) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val groups = remember { SampleClasses.weekClasses.groupBy { it.day }.toSortedMap() }
    // Position of each day's heading in the list, so a day chip can scroll to it
    val headingIndex = remember(groups) {
        val positions = mutableMapOf<Int, Int>()
        var index = 0
        groups.forEach { (day, classes) ->
            positions[day] = index
            index += 1 + classes.size
        }
        positions
    }
    val weekLabel = remember { weekRangeLabel() }

    fun selectDay(day: Int) {
        selectedDay = day
        if (view == ScheduleView.List) {
            headingIndex[day]?.let { index ->
                scope.launch { listState.animateScrollToItem(index) }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ScheduleAppBar(onAddClassClick = onAddClassClick)

        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ViewToggle(selected = view, onSelect = { view = it })
                DayChips(selectedDay = selectedDay, onDayClick = { selectDay(it) })

                when (view) {
                    ScheduleView.List -> ClassList(
                        groups = groups,
                        listState = listState,
                        onClassClick = onClassClick,
                        modifier = Modifier.weight(1f)
                    )
                    ScheduleView.Timetable -> Timetable(
                        classes = SampleClasses.weekClasses,
                        selectedDay = selectedDay,
                        weekLabel = weekLabel,
                        onTodayClick = { selectDay(todayIndex) },
                        onClassClick = onClassClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AddClassFab(
                onClick = onAddClassClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }

        BottomNavBar(selected = BottomNavItem.Schedule, onItemClick = onNavItemClick)
    }
}

@Composable
private fun ScheduleAppBar(onAddClassClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 16.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.schedule_title),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onAddClassClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = AppIcons.CalendarPlus,
                contentDescription = stringResource(R.string.home_add_class),
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ViewToggle(selected: ScheduleView, onSelect: (ScheduleView) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp)
    ) {
        ToggleSegment(
            label = stringResource(R.string.schedule_list),
            icon = AppIcons.List,
            isSelected = selected == ScheduleView.List,
            onClick = { onSelect(ScheduleView.List) }
        )
        ToggleSegment(
            label = stringResource(R.string.schedule_timetable),
            icon = AppIcons.CalendarRange,
            isSelected = selected == ScheduleView.Timetable,
            onClick = { onSelect(ScheduleView.Timetable) }
        )
    }
}

@Composable
private fun RowScope.ToggleSegment(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (isSelected) colors.primary else colors.onSurfaceVariant
    Row(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .then(if (isSelected) Modifier.shadow(2.dp, CircleShape) else Modifier)
            .clip(CircleShape)
            .background(if (isSelected) colors.surface else Color.Transparent)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = contentColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = contentColor
        )
    }
}

@Composable
private fun DayChips(selectedDay: Int, onDayClick: (Int) -> Unit) {
    val initials = stringArrayResource(R.array.schedule_day_initials)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        initials.forEachIndexed { index, letter ->
            val isSelected = index == selectedDay
            val colors = MaterialTheme.colorScheme
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 40.dp)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) colors.primary else colors.surface)
                    .border(1.dp, if (isSelected) colors.primary else colors.outline, CircleShape)
                    .clickable { onDayClick(index) }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = if (isSelected) colors.onPrimary else colors.onSurfaceVariant
                )
            }
        }
    }
}

// ---------------------------------------------------------------- List view

@Composable
private fun ClassList(
    groups: Map<Int, List<ClassItem>>,
    listState: LazyListState,
    onClassClick: (ClassItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val dayNames = stringArrayResource(R.array.schedule_day_names)
    val resources = LocalContext.current.resources

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 88.dp) // room for the + button
    ) {
        groups.forEach { (day, classes) ->
            item(key = "day-$day") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dayNames[day],
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = resources.getQuantityString(
                            R.plurals.schedule_class_count, classes.size, classes.size
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(classes, key = { it.id }) { item ->
                ClassCard(item = item, onClick = { onClassClick(item) })
            }
        }
    }
}

// ----------------------------------------------------------- Timetable view

@Composable
private fun Timetable(
    classes: List<ClassItem>,
    selectedDay: Int,
    weekLabel: String,
    onTodayClick: () -> Unit,
    onClassClick: (ClassItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Week range and "Today" shortcut
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = weekLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onBackground
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onTodayClick),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.Calendar,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = colors.primary
                )
                Text(
                    text = stringResource(R.string.schedule_today),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = colors.primary
                )
            }
        }

        WeeklyGrid(classes = classes, selectedDay = selectedDay, onClassClick = onClassClick)

        // Legend
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(Indigo, stringResource(R.string.schedule_legend_lecture))
            LegendItem(Teal, stringResource(R.string.schedule_legend_lab))
            LegendItem(Color(0xFFEC4899), stringResource(R.string.schedule_legend_seminar))
        }
    }
}

@Composable
private fun WeeklyGrid(
    classes: List<ClassItem>,
    selectedDay: Int,
    onClassClick: (ClassItem) -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val initials = stringArrayResource(R.array.schedule_day_initials)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(388.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, CardBorder, shape)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Time axis: 8 AM, 10 AM, 12 PM, 2 PM, 4 PM
        Box(modifier = Modifier
            .width(34.dp)
            .fillMaxHeight()) {
            for (hour in FirstHour..16 step 2) {
                Text(
                    text = hourLabel(hour),
                    style = TextStyle(fontSize = 9.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.offset(y = HeaderHeight + HourHeight * (hour - FirstHour) - 6.dp)
                )
            }
        }

        // One column per day
        for (day in 0..6) {
            val isSelected = day == selectedDay
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Text(
                    text = initials[day],
                    style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(HeaderHeight)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(HourHeight * (LastHour - FirstHour))
                ) {
                    classes.filter { it.day == day }.forEach { item ->
                        TimetableBlock(item = item, onClick = { onClassClick(item) })
                    }
                }
            }
        }
    }
}

/** A colored block positioned by the class's real start and end time. */
@Composable
private fun TimetableBlock(item: ClassItem, onClick: () -> Unit) {
    val start = item.startMinutes.coerceIn(FirstHour * 60, LastHour * 60)
    val end = item.endMinutes.coerceIn(start, LastHour * 60)
    val top = HourHeight * ((start - FirstHour * 60) / 60f)
    val blockHeight = HourHeight * ((end - start) / 60f)
    val color = item.color.toColor()

    Row(
        modifier = Modifier
            .offset(y = top)
            .fillMaxWidth()
            .height(blockHeight)
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.13f))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(color)
        )
        Text(
            text = item.shortName,
            style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, lineHeight = 10.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(4.dp)
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Text(
            text = label,
            style = TextStyle(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun hourLabel(hour24: Int): String {
    val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    return "$hour12 ${if (hour24 < 12) "AM" else "PM"}"
}

/** This week as text, for example "Oct 5–11" or "Nov 30–Dec 6". */
private fun weekRangeLabel(): String {
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    }
    val monthAndDay = SimpleDateFormat("MMM d", Locale.getDefault())
    val start = calendar.time
    val startMonth = calendar.get(Calendar.MONTH)
    calendar.add(Calendar.DAY_OF_YEAR, 6)
    val end = calendar.time
    val endText = if (calendar.get(Calendar.MONTH) == startMonth) {
        SimpleDateFormat("d", Locale.getDefault()).format(end)
    } else {
        monthAndDay.format(end)
    }
    return "${monthAndDay.format(start)}–$endText"
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ScheduleScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        ScheduleScreen(onAddClassClick = {}, onClassClick = {}, onNavItemClick = {})
    }
}