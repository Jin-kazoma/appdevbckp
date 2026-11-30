package com.example.classschedulereminderapplication.ui.screens.classes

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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.SampleClasses
import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.ui.components.AppDialog
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.components.toColor
import com.example.classschedulereminderapplication.ui.theme.CardBorder
import com.example.classschedulereminderapplication.ui.theme.ErrorRed

private val DangerSoft: Color
    @Composable get() = MaterialTheme.colorScheme.errorContainer

/**
 * Class details screen (Figma "Class details" 6:14057 and "delete confirmation" 6:14207).
 * The header uses the subject's color. Edit opens the form; Delete asks first.
 */
@Composable
fun ClassDetailsScreen(
    classId: Int,
    onBackClick: () -> Unit,
    onEditClick: (ClassItem) -> Unit,
    onClassDeleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = SampleClasses.find(classId)
    if (item == null) {
        ClassNotFound(onBackClick = onBackClick, modifier = modifier)
    } else {
        ClassDetailsContent(
            item = item,
            onBackClick = onBackClick,
            onEditClick = { onEditClick(item) },
            onDeleteConfirmed = {
                SampleClasses.remove(item.id)
                onClassDeleted()
            },
            modifier = modifier
        )
    }
}

@Composable
private fun ClassDetailsContent(
    item: ClassItem,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val none = stringResource(R.string.class_details_none)
    val dayName = stringArrayResource(R.array.schedule_day_names)[item.day]
    val reminderText = when (val minutes = item.reminderMinutes) {
        null -> stringResource(R.string.class_details_no_reminder)
        60 -> stringResource(R.string.class_details_reminder_hour)
        else -> stringResource(R.string.class_details_reminder_minutes, minutes)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Colored header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(item.color.toColor())
                .statusBarsPadding()
                .height(152.dp)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_left),
                        contentDescription = stringResource(R.string.back),
                        modifier = Modifier.size(22.dp),
                        tint = Color.White
                    )
                }
                Box {
                    HeaderButton(onClick = { menuOpen = true }) {
                        Icon(
                            imageVector = AppIcons.EllipsisVertical,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = Color.White
                        )
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.class_details_edit)) },
                            onClick = {
                                menuOpen = false
                                onEditClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.class_details_delete)) },
                            onClick = {
                                menuOpen = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.class_details_label).uppercase(),
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = item.name,
                    style = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Details card and the two buttons
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val cardShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(colors.surface)
                    .border(1.dp, CardBorder, cardShape)
                    .padding(horizontal = 12.dp)
            ) {
                DetailRow(
                    AppIcons.CalendarDays, stringResource(R.string.class_details_day),
                    stringResource(R.string.class_details_every_day, dayName)
                )
                DetailRow(AppIcons.Clock, stringResource(R.string.class_details_time), item.time)
                DetailRow(
                    AppIcons.MapPin, stringResource(R.string.class_details_room),
                    item.room.ifBlank { none }
                )
                DetailRow(
                    AppIcons.UserRound, stringResource(R.string.class_details_instructor),
                    item.instructor ?: none
                )
                DetailRow(AppIcons.BellRing, stringResource(R.string.class_details_reminder), reminderText)
                DetailRow(
                    AppIcons.NotebookPen, stringResource(R.string.class_details_notes),
                    item.notes.ifBlank { none }, showDivider = false
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(
                    text = stringResource(R.string.class_details_edit),
                    icon = AppIcons.Pencil,
                    textColor = colors.primary,
                    background = Color.Transparent,
                    borderColor = colors.outline,
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    text = stringResource(R.string.class_details_delete),
                    icon = AppIcons.Trash2,
                    textColor = ErrorRed,
                    background = DangerSoft,
                    borderColor = Color.Transparent,
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showDeleteDialog) {
        AppDialog(
            title = stringResource(R.string.class_details_delete_title, item.name),
            message = stringResource(R.string.class_details_delete_message),
            dismissText = stringResource(R.string.class_details_cancel),
            confirmText = stringResource(R.string.class_details_delete),
            onDismissClick = { showDeleteDialog = false },
            onConfirmClick = {
                showDeleteDialog = false
                onDeleteConfirmed()
            },
            confirmColor = DangerSoft,
            confirmTextColor = ErrorRed
        )
    }
}

@Composable
private fun HeaderButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.13f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    showDivider: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = colors.primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = label,
                    style = TextStyle(fontSize = 11.sp),
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                    color = colors.onSurface
                )
            }
        }
        if (showDivider) HorizontalDivider(color = CardBorder)
    }
}

@Composable
private fun ActionButton(
    text: String,
    icon: ImageVector,
    textColor: Color,
    background: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(background)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = textColor
        )
        Text(
            text = text,
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            color = textColor
        )
    }
}

/** Shown if the class was deleted or the id is wrong. */
@Composable
internal fun ClassNotFound(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = stringResource(R.string.class_not_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.back),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onBackClick)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}