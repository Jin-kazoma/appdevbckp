package com.example.classschedulereminderapplication.ui.screens.profile

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.AuthRepository
import com.example.classschedulereminderapplication.data.ProfilePhoto
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.components.AppTextField
import com.example.classschedulereminderapplication.ui.components.Avatar
import com.example.classschedulereminderapplication.ui.components.PrimaryButton
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

/**
 * Edit Profile screen (Figma "Edit Profile" 51:10641).
 * The email is shown but cannot be changed (it is the account's login).
 * The photo is saved as soon as it is picked.
 */
@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val profile = remember { AuthRepository.currentProfile() }

    var name by remember { mutableStateOf(profile.name) }
    var studentId by remember { mutableStateOf(profile.studentId) }
    var school by remember { mutableStateOf(profile.school) }
    var course by remember { mutableStateOf(profile.course) }
    var yearLevel by remember { mutableStateOf(com.example.classschedulereminderapplication.data.YearLevels.canonical(profile.yearLevel)) }
    var nameError by remember { mutableStateOf(false) }
    var photoPath by remember { mutableStateOf(profile.photoPath) }

    val failedMessage = stringResource(R.string.edit_profile_photo_failed)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val saved = ProfilePhoto.save(context, uri)
            if (saved != null) {
                photoPath = saved
            } else {
                Toast.makeText(context, failedMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }
    val pickPhoto = { picker.launch("image/*") }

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
                text = stringResource(R.string.edit_profile_title),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
                color = colors.onBackground
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Photo editor
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.size(80.dp)) {
                    Avatar(
                        name = name,
                        photoPath = photoPath,
                        size = 80.dp,
                        fontSize = 36.sp
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                            .border(2.dp, colors.background, CircleShape)
                            .clickable { pickPhoto() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Camera,
                            contentDescription = stringResource(R.string.edit_profile_change_photo),
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.edit_profile_change_photo),
                    style = TextStyle(fontSize = 14.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.primary,
                    modifier = Modifier.clickable { pickPhoto() }
                )
                if (photoPath.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.edit_profile_remove_photo),
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = colors.error,
                        modifier = Modifier.clickable {
                            ProfilePhoto.remove(context)
                            photoPath = ""
                        }
                    )
                }
            }

            // Fields
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(
                        label = stringResource(R.string.edit_profile_name),
                        value = name,
                        onValueChange = { name = it; nameError = false },
                        placeholder = stringResource(R.string.edit_profile_name_hint),
                        isError = nameError
                    )
                    if (nameError) {
                        Text(
                            text = stringResource(R.string.edit_profile_name_required),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.error
                        )
                    }
                }
                ReadOnlyField(
                    label = stringResource(R.string.edit_profile_email),
                    value = profile.email
                )
                AppTextField(
                    label = stringResource(R.string.edit_profile_student_id),
                    value = studentId,
                    onValueChange = { studentId = it },
                    placeholder = stringResource(R.string.edit_profile_student_id_hint)
                )
                AppTextField(
                    label = stringResource(R.string.edit_profile_school),
                    value = school,
                    onValueChange = { school = it },
                    placeholder = stringResource(R.string.edit_profile_school_hint)
                )
                AppTextField(
                    label = stringResource(R.string.edit_profile_course),
                    value = course,
                    onValueChange = { course = it },
                    placeholder = stringResource(R.string.edit_profile_course_hint)
                )
                YearLevelDropdown(
                    label = stringResource(R.string.edit_profile_year),
                    placeholder = stringResource(R.string.edit_profile_year_hint),
                    options = stringArrayResource(R.array.edit_profile_year_levels).toList(),
                    selected = com.example.classschedulereminderapplication.data.YearLevels.display(yearLevel, stringArrayResource(R.array.edit_profile_year_levels).toList()),
                    onSelect = { yearLevel = com.example.classschedulereminderapplication.data.YearLevels.canonical(it) }
                )
            }

            PrimaryButton(
                text = stringResource(R.string.edit_profile_save),
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                    } else {
                        AuthRepository.updateProfile(name, studentId, school, course, yearLevel)
                        onSaved()
                    }
                }
            )
        }
    }
}

/** Looks like a field but can't be edited. */
@Composable
private fun ReadOnlyField(label: String, value: String) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(colors.surface, shape)
            .border(1.dp, colors.outline, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
            color = colors.onSurfaceVariant
        )
        Text(
            text = value,
            style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
            color = colors.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun YearLevelDropdown(
    label: String,
    placeholder: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(shape)
                .background(colors.surface)
                .border(1.dp, colors.outline, shape)
                .clickable { expanded = true }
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
                    style = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = selected.ifBlank { placeholder },
                    style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
                    color = if (selected.isBlank()) colors.onSurfaceVariant else colors.onSurface,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = AppIcons.ChevronDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.onSurfaceVariant
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EditProfileScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        EditProfileScreen(onBackClick = {}, onSaved = {})
    }
}