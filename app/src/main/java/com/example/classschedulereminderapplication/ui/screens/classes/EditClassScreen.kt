package com.example.classschedulereminderapplication.ui.screens.classes

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.SampleClasses

/** Edit class screen (Figma "Edit class" 6:14131): the same form, filled in with the class. */
@Composable
fun EditClassScreen(
    classId: Int,
    onBackClick: () -> Unit,
    onClassUpdated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = SampleClasses.find(classId)
    if (item == null) {
        ClassNotFound(onBackClick = onBackClick, modifier = modifier)
    } else {
        ClassFormScreen(
            title = stringResource(R.string.edit_class_title),
            saveLabel = stringResource(R.string.edit_class_save),
            initial = item,
            showImport = false,
            onBackClick = onBackClick,
            onSave = { updated ->
                SampleClasses.update(updated)
                onClassUpdated()
            },
            modifier = modifier
        )
    }
}