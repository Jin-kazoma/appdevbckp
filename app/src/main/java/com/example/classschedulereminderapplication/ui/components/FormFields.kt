package com.example.classschedulereminderapplication.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.model.SubjectColor
import com.example.classschedulereminderapplication.data.model.formatTime

private val FieldShape = RoundedCornerShape(8.dp)

/** Small text field with the label inside the box (Figma "Text field" in the class form). */
@Composable
fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    height: Dp = 52.dp,
    singleLine: Boolean = true,
    isError: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val border = when {
        isError -> BorderStroke(2.dp, colors.error)
        isFocused -> BorderStroke(2.dp, colors.primary)
        else -> BorderStroke(1.dp, colors.outline)
    }
    val labelColor = when {
        isError -> colors.error
        isFocused -> colors.primary
        else -> colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(colors.surface, FieldShape)
            .border(border, FieldShape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
            color = labelColor
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            interactionSource = interactionSource,
            textStyle = TextStyle(fontSize = 14.sp, color = colors.onSurface),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Sentences
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = TextStyle(fontSize = 14.sp),
                            color = colors.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

/** A box that looks like a field but opens something when tapped (day list, time picker). */
@Composable
fun FormSelectField(
    label: String,
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChevron: Boolean = false,
    mutedPlaceholder: Boolean = true,
    isError: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val border = if (isError) BorderStroke(2.dp, colors.error) else BorderStroke(1.dp, colors.outline)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(FieldShape)
            .background(colors.surface)
            .border(border, FieldShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                color = if (isError) colors.error else colors.onSurfaceVariant
            )
            Text(
                text = value ?: placeholder,
                style = TextStyle(fontSize = 14.sp),
                color = if (value == null && mutedPlaceholder) colors.onSurfaceVariant else colors.onSurface,
                maxLines = 1
            )
        }
        if (showChevron) {
            Icon(
                imageVector = AppIcons.ChevronDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.onSurfaceVariant
            )
        }
    }
}

/** Field that opens a dropdown list of options. */
@Composable
fun FormDropdown(
    label: String,
    options: List<String>,
    selectedIndex: Int?,
    placeholder: String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mutedPlaceholder: Boolean = true,
    isError: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        FormSelectField(
            label = label,
            value = selectedIndex?.let { options[it] },
            placeholder = placeholder,
            onClick = { expanded = true },
            showChevron = true,
            mutedPlaceholder = mutedPlaceholder,
            isError = isError
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Field that opens the clock dialog. The time is kept as minutes after midnight. */
@Composable
fun FormTimeField(
    label: String,
    minutes: Int?,
    onTimeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val context = LocalContext.current
    FormSelectField(
        label = label,
        value = minutes?.let { formatTime(it) },
        placeholder = "--:--",
        onClick = {
            val initial = minutes ?: (9 * 60)
            TimePickerDialog(
                context,
                { _, hour, minute -> onTimeChange(hour * 60 + minute) },
                initial / 60,
                initial % 60,
                false
            ).show()
        },
        modifier = modifier,
        isError = isError
    )
}

/** The row of 6 color circles. */
@Composable
fun SubjectColorSelector(
    selected: SubjectColor,
    onSelect: (SubjectColor) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SubjectColor.entries.forEach { option ->
            val color = option.toColor()
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onSelect(option) }
                    .then(
                        if (option == selected) Modifier.border(2.dp, color, CircleShape)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

/** "Reminder - Notify me before class" row with the on/off switch. */
@Composable
fun ReminderRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = AppIcons.BellRing,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.primary
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.add_class_reminder),
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                color = colors.onSurface
            )
            Text(
                text = stringResource(R.string.add_class_reminder_hint),
                style = TextStyle(fontSize = 12.sp),
                color = colors.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.outline,
                uncheckedBorderColor = colors.outline
            )
        )
    }
}