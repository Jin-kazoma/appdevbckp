package com.example.classschedulereminderapplication.ui.screens.classes

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.SampleClasses
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme

/** Add class screen (Figma "Add class" 6:13894 and "conflict dialog" 6:13970). */
@Composable
fun AddClassScreen(
    onBackClick: () -> Unit,
    onClassSaved: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClassFormScreen(
        title = stringResource(R.string.add_class_title),
        saveLabel = stringResource(R.string.add_class_save),
        initial = null,
        showImport = true,
        onBackClick = onBackClick,
        onSave = { newClass ->
            SampleClasses.weekClasses.add(newClass)
            onClassSaved()
        },
        modifier = modifier,
        onImportClick = onImportClick
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun AddClassScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        AddClassScreen(onBackClick = {}, onClassSaved = {}, onImportClick = {})
    }
}