package com.example.classschedulereminderapplication.ui.screens.classes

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.SampleClasses
import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.data.model.SubjectColor
import com.example.classschedulereminderapplication.ui.components.AppDialog
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.components.FormDropdown
import com.example.classschedulereminderapplication.ui.components.FormTextField
import com.example.classschedulereminderapplication.ui.components.FormTimeField
import com.example.classschedulereminderapplication.ui.components.PrimaryButton
import com.example.classschedulereminderapplication.ui.components.ReminderRow
import com.example.classschedulereminderapplication.ui.components.SubjectColorSelector

private val ReminderMinutes = listOf(5, 10, 15, 30, 60)

/**
 * The class form used by both "Add class" (initial = null) and "Edit class" (initial = the class).
 * It checks the fields, warns about time conflicts, then hands the finished class to [onSave].
 */
@Composable
fun ClassFormScreen(
    title: String,
    saveLabel: String,
    initial: ClassItem?,
    showImport: Boolean,
    onBackClick: () -> Unit,
    onSave: (ClassItem) -> Unit,
    modifier: Modifier = Modifier,
    onImportClick: () -> Unit = {}
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var day by remember { mutableStateOf(initial?.day) }
    var start by remember { mutableStateOf(initial?.startMinutes) }
    var end by remember { mutableStateOf(initial?.endMinutes) }
    var room by remember { mutableStateOf(initial?.room ?: "") }
    var instructor by remember { mutableStateOf(initial?.instructor ?: "") }
    var color by remember { mutableStateOf(initial?.color ?: SubjectColor.Indigo) }
    var reminderOn by remember { mutableStateOf(initial == null || initial.reminderMinutes != null) }
    var reminderIndex by remember {
        mutableStateOf(
            initial?.reminderMinutes
                ?.let { ReminderMinutes.indexOf(it) }
                ?.takeIf { it >= 0 } ?: 2 // 15 minutes before
        )
    }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var submitted by remember { mutableStateOf(false) }
    var conflictWith by remember { mutableStateOf<ClassItem?>(null) }

    val timeOrderWrong = start != null && end != null && end!! <= start!!
    val nameError = submitted && name.isBlank()
    val dayError = submitted && day == null
    val startError = submitted && start == null
    val endError = submitted && (end == null || timeOrderWrong)
    val errorText = when {
        !submitted -> null
        name.isBlank() || day == null || start == null || end == null ->
            stringResource(R.string.add_class_error_required)
        timeOrderWrong -> stringResource(R.string.add_class_error_time)
        else -> null
    }

    fun buildClass() = ClassItem(
        id = initial?.id ?: SampleClasses.nextId(),
        name = name.trim(),
        day = day!!,
        startMinutes = start!!,
        endMinutes = end!!,
        room = room.trim(),
        color = color,
        instructor = instructor.trim().ifEmpty { null },
        shortName = name.trim().take(10),
        notes = notes.trim(),
        reminderMinutes = if (reminderOn) ReminderMinutes[reminderIndex] else null
    )

    fun trySave() {
        submitted = true
        if (name.isBlank() || day == null || start == null || end == null || timeOrderWrong) return
        val conflict = SampleClasses.conflictFor(day!!, start!!, end!!, ignoreId = initial?.id)
        if (conflict != null) conflictWith = conflict else onSave(buildClass())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // App bar: back arrow + title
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
                text = title,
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
            if (showImport) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                        .clickable(onClick = onImportClick),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = AppIcons.Upload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.add_class_import),
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Box(modifier = Modifier.height(8.dp))
            }

            FormTextField(
                label = stringResource(R.string.add_class_subject),
                value = name,
                onValueChange = { name = it },
                placeholder = stringResource(R.string.add_class_subject_hint),
                isError = nameError
            )

            FormDropdown(
                label = stringResource(R.string.add_class_day),
                options = stringArrayResource(R.array.schedule_day_names).toList(),
                selectedIndex = day,
                placeholder = stringResource(R.string.add_class_day_hint),
                onSelect = { day = it },
                mutedPlaceholder = false,
                isError = dayError
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FormTimeField(
                    label = stringResource(R.string.add_class_start),
                    minutes = start,
                    onTimeChange = { start = it },
                    modifier = Modifier.weight(1f),
                    isError = startError
                )
                FormTimeField(
                    label = stringResource(R.string.add_class_end),
                    minutes = end,
                    onTimeChange = { end = it },
                    modifier = Modifier.weight(1f),
                    isError = endError
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FormTextField(
                    label = stringResource(R.string.add_class_room),
                    value = room,
                    onValueChange = { room = it },
                    placeholder = stringResource(R.string.add_class_room_hint),
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    label = stringResource(R.string.add_class_instructor),
                    value = instructor,
                    onValueChange = { instructor = it },
                    placeholder = stringResource(R.string.add_class_instructor_hint),
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.add_class_color),
                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SubjectColorSelector(selected = color, onSelect = { color = it })
            }

            ReminderRow(checked = reminderOn, onCheckedChange = { reminderOn = it })

            if (reminderOn) {
                FormDropdown(
                    label = stringResource(R.string.add_class_reminder_time),
                    options = stringArrayResource(R.array.add_class_reminder_options).toList(),
                    selectedIndex = reminderIndex,
                    placeholder = "",
                    onSelect = { reminderIndex = it }
                )
            }

            FormTextField(
                label = stringResource(R.string.add_class_notes),
                value = notes,
                onValueChange = { notes = it },
                placeholder = stringResource(R.string.add_class_notes_hint),
                height = 76.dp,
                singleLine = false
            )

            if (errorText != null) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            PrimaryButton(
                text = saveLabel,
                onClick = { trySave() },
                height = 48.dp
            )
        }
    }

    conflictWith?.let { other ->
        AppDialog(
            title = stringResource(R.string.add_class_conflict_title),
            message = stringResource(R.string.add_class_conflict_message, other.name),
            dismissText = stringResource(R.string.add_class_conflict_edit),
            confirmText = stringResource(R.string.add_class_conflict_save),
            onDismissClick = { conflictWith = null },
            onConfirmClick = {
                conflictWith = null
                onSave(buildClass())
            }
        )
    }
}