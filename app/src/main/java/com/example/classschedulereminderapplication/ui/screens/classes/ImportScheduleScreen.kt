package com.example.classschedulereminderapplication.ui.screens.classes

import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classschedulereminderapplication.R
import com.example.classschedulereminderapplication.data.SampleClasses
import com.example.classschedulereminderapplication.data.ScheduleParser
import com.example.classschedulereminderapplication.data.ScheduleReader
import com.example.classschedulereminderapplication.data.model.ClassItem
import com.example.classschedulereminderapplication.data.model.SubjectColor
import com.example.classschedulereminderapplication.data.model.formatTime
import com.example.classschedulereminderapplication.data.model.formatTimeRange
import com.example.classschedulereminderapplication.ui.components.AppIcons
import com.example.classschedulereminderapplication.ui.theme.CardBorder
import com.example.classschedulereminderapplication.ui.theme.ClassScheduleReminderApplicationTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private enum class ImportStep { Choose, Scanning, Review, Failed, Success }

private data class ParsedClass(
    val name: String,
    val day: Int,            // 0 = Monday ... 6 = Sunday
    val start: Int,          // minutes after midnight
    val end: Int,
    val room: String,
    val instructor: String,
    val color: SubjectColor,
    val needsCheck: Boolean = false,
    val checked: Boolean = true
)

private val dayNames =
    listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

private fun displayName(context: Context, uri: Uri): String {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) return cursor.getString(index)
    }
    return "schedule"
}

/**
 * Import Schedule flow: choose a file -> reading -> review -> saved (or failed).
 * The photo or PDF is read on the phone and the classes are found by ScheduleParser.
 */
@Composable
fun ImportScheduleScreen(
    onBackClick: () -> Unit,
    onAddManuallyClick: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    var step by remember { mutableStateOf(ImportStep.Choose) }
    var fileName by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var scanId by remember { mutableStateOf(0) }
    var savedCount by remember { mutableStateOf(0) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    val items = remember { mutableStateListOf<ParsedClass>() }
    val progress = remember { Animatable(0f) }

    fun startScan(uri: Uri, name: String) {
        pickedUri = uri
        fileName = name
        scanId += 1
        step = ImportStep.Scanning
    }

    // ---- File pickers ----
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { taken ->
        val uri = cameraUri
        if (taken && uri != null) {
            startScan(uri, "schedule_photo.jpg")
        } else if (uri != null) {
            // Cancelled: remove the empty picture
            runCatching { context.contentResolver.delete(uri, null, null) }
            cameraUri = null
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) startScan(uri, displayName(context, uri))
    }
    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val type = context.contentResolver.getType(uri).orEmpty()
            val readable = type == "application/pdf" || type.startsWith("image/")
            if (readable) startScan(uri, displayName(context, uri)) else step = ImportStep.Failed
        }
    }

    // ---- Read the file and find the classes. Leaving the Scanning step cancels it. ----
    LaunchedEffect(step, scanId) {
        if (step != ImportStep.Scanning) return@LaunchedEffect
        val uri = pickedUri
        if (uri == null) {
            step = ImportStep.Failed
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        val found = coroutineScope {
            val animation = launch {
                progress.animateTo(0.9f, tween(durationMillis = 6000, easing = LinearEasing))
            }
            val result = try {
                ScheduleParser.parse(ScheduleReader.readText(context, uri))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
            animation.cancel()
            result
        }
        progress.animateTo(1f, tween(durationMillis = 300, easing = LinearEasing))
        if (found.isEmpty()) {
            step = ImportStep.Failed
        } else {
            val palette = SubjectColor.values()
            val order = found.map { it.name }.distinct()
            items.clear()
            found.forEach { f ->
                items.add(
                    ParsedClass(
                        name = f.name,
                        day = f.day,
                        start = f.start,
                        end = f.end,
                        room = f.room,
                        instructor = f.instructor,
                        color = palette[order.indexOf(f.name) % palette.size],
                        needsCheck = f.needsCheck
                    )
                )
            }
            step = ImportStep.Review
        }
    }

    BackHandler(enabled = step != ImportStep.Choose) {
        if (step == ImportStep.Success) onDone() else step = ImportStep.Choose
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (step) {
            ImportStep.Choose -> ChooseStep(
                onBackClick = onBackClick,
                onCameraClick = {
                    try {
                        val values = ContentValues().apply {
                            put(MediaStore.Images.Media.DISPLAY_NAME, "schedule_${System.currentTimeMillis()}.jpg")
                            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                            if (Build.VERSION.SDK_INT >= 29) {
                                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ClassSchedule")
                            }
                        }
                        val uri = context.contentResolver.insert(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
                        )
                        if (uri == null) {
                            step = ImportStep.Failed
                        } else {
                            cameraUri = uri
                            cameraLauncher.launch(uri)
                        }
                    } catch (e: Exception) {
                        step = ImportStep.Failed // no camera app, or no permission to save the photo
                    }
                },
                onGalleryClick = { galleryLauncher.launch("image/*") },
                onPdfClick = { pdfLauncher.launch(arrayOf("*/*")) }
            )

            ImportStep.Scanning -> ScanningStep(
                fileName = fileName,
                progress = progress.value,
                onCancelClick = { step = ImportStep.Choose }
            )

            ImportStep.Review -> ReviewStep(
                items = items,
                onBackClick = { step = ImportStep.Choose },
                onToggle = { index -> items[index] = items[index].copy(checked = !items[index].checked) },
                onEditClick = { index -> editingIndex = index },
                onSaveClick = {
                    var added = 0
                    items.filter { it.checked }.forEach { p ->
                        val alreadyThere = SampleClasses.weekClasses.any {
                            it.name.equals(p.name, ignoreCase = true) &&
                                    it.day == p.day &&
                                    it.startMinutes == p.start &&
                                    it.endMinutes == p.end
                        }
                        if (!alreadyThere) {
                            SampleClasses.weekClasses.add(
                                ClassItem(
                                    id = SampleClasses.nextId(),
                                    name = p.name,
                                    day = p.day,
                                    startMinutes = p.start,
                                    endMinutes = p.end,
                                    room = p.room,
                                    color = p.color,
                                    instructor = p.instructor.ifBlank { null }, reminderMinutes = com.example.classschedulereminderapplication.data.AppSettings.defaultReminderMinutes
                                )
                            )
                            added += 1
                        }
                    }
                    savedCount = added
                    step = ImportStep.Success
                }
            )

            ImportStep.Failed -> FailedStep(
                onBackClick = { step = ImportStep.Choose },
                onTryAgainClick = { step = ImportStep.Choose },
                onAddManuallyClick = onAddManuallyClick
            )

            ImportStep.Success -> SuccessStep(
                count = savedCount,
                onViewScheduleClick = onDone
            )
        }
    }

    // Edit dialog for one found class
    val editing = editingIndex
    if (editing != null && editing in items.indices) {
        EditFoundClassDialog(
            item = items[editing],
            onDismiss = { editingIndex = null },
            onSave = { updated ->
                items[editing] = updated
                editingIndex = null
            }
        )
    }
}

// ---------------------------------------------------------------- shared pieces

@Composable
private fun ImportTopBar(title: String, onBack: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onBack),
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
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
            color = colors.onBackground
        )
    }
}

@Composable
private fun PillButton(
    text: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(CircleShape)
            .background(if (filled) colors.primary else colors.surface)
            .then(if (filled) Modifier else Modifier.border(1.dp, colors.outline, CircleShape))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
            color = if (filled) colors.onPrimary else colors.primary
        )
    }
}

@Composable
private fun ResultStep(
    title: String,
    message: String,
    circleColor: Color,
    icon: ImageVector,
    iconColor: Color,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(bottom = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = iconColor
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        content()
    }
}

// ---------------------------------------------------------------- 1. Choose

@Composable
private fun ColumnScope.ChooseStep(
    onBackClick: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onPdfClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    ImportTopBar(title = stringResource(R.string.imp_title), onBack = onBackClick)
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.imp_intro),
            style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
            color = colors.onSurfaceVariant
        )
        SourceCard(
            icon = AppIcons.Camera,
            title = stringResource(R.string.imp_take_photo),
            description = stringResource(R.string.imp_take_photo_desc),
            onClick = onCameraClick
        )
        SourceCard(
            icon = AppIcons.Photo,
            title = stringResource(R.string.imp_gallery),
            description = stringResource(R.string.imp_gallery_desc),
            onClick = onGalleryClick
        )
        SourceCard(
            icon = AppIcons.FileUp,
            title = stringResource(R.string.imp_pdf),
            description = stringResource(R.string.imp_pdf_desc),
            onClick = onPdfClick
        )
        Text(
            text = stringResource(R.string.imp_supported),
            modifier = Modifier.fillMaxWidth(),
            style = TextStyle(fontSize = 12.sp),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SourceCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, CardBorder, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colors.primary
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
            Text(
                text = description,
                style = TextStyle(fontSize = 12.sp),
                color = colors.onSurfaceVariant
            )
        }
        Icon(
            imageVector = AppIcons.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colors.onSurfaceVariant
        )
    }
}

// ---------------------------------------------------------------- 2. Scanning

@Composable
private fun ColumnScope.ScanningStep(
    fileName: String,
    progress: Float,
    onCancelClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    ImportTopBar(title = stringResource(R.string.imp_title), onBack = null)

    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(modifier = Modifier.height(0.dp))

        // The file being read
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surfaceVariant)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val paperShape = RoundedCornerShape(12.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(paperShape)
                    .background(colors.surface)
                    .border(1.dp, CardBorder, paperShape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = AppIcons.FileText,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = colors.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = fileName,
                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.imp_reading),
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                color = colors.onBackground,
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(colors.primary)
                )
            }
            Text(
                text = stringResource(R.string.imp_reading_hint),
                style = TextStyle(fontSize = 13.sp),
                color = colors.onSurfaceVariant
            )
        }
    }

    PillButton(
        text = stringResource(R.string.imp_cancel),
        filled = false,
        onClick = onCancelClick,
        modifier = Modifier.padding(16.dp)
    )
}

// ---------------------------------------------------------------- 3. Review

@Composable
private fun ColumnScope.ReviewStep(
    items: List<ParsedClass>,
    onBackClick: () -> Unit,
    onToggle: (Int) -> Unit,
    onEditClick: (Int) -> Unit,
    onSaveClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val chosenCount = items.count { it.checked }

    ImportTopBar(title = stringResource(R.string.imp_review_title), onBack = onBackClick)
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.imp_found, items.size),
            style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
            color = colors.onSurfaceVariant
        )
        items.forEachIndexed { index, p ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ImportCheckbox(checked = p.checked, onClick = { onToggle(index) })
                    FoundClassCard(item = p, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { onEditClick(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Pencil,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = colors.primary
                        )
                    }
                }
                if (p.needsCheck) {
                    Row(
                        modifier = Modifier
                            .padding(start = 36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3E2))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AppIcons.TriangleAlert,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color(0xFFB45309)
                        )
                        Text(
                            text = stringResource(R.string.imp_check_time),
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                            color = Color(0xFFB45309)
                        )
                    }
                }
            }
        }
    }

    PillButton(
        text = stringResource(R.string.imp_save, chosenCount),
        filled = true,
        enabled = chosenCount > 0,
        onClick = onSaveClick,
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
private fun ImportCheckbox(checked: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(shape)
            .background(if (checked) colors.primary else colors.surface)
            .then(if (checked) Modifier else Modifier.border(2.dp, colors.outline, shape))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = colors.onPrimary
            )
        }
    }
}

@Composable
private fun FoundClassCard(item: ParsedClass, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, CardBorder, shape)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(Color(item.color.argb))
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp),
                color = colors.onSurface
            )
            Text(
                text = "${dayNames[item.day]} · ${formatTimeRange(item.start, item.end)}",
                style = TextStyle(fontSize = 13.sp),
                color = colors.onSurfaceVariant
            )
            if (item.room.isNotBlank()) {
                Text(
                    text = item.room,
                    style = TextStyle(fontSize = 13.sp),
                    color = colors.onSurfaceVariant
                )
            }
            if (item.instructor.isNotBlank()) {
                Text(
                    text = item.instructor,
                    style = TextStyle(fontSize = 13.sp),
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EditFoundClassDialog(
    item: ParsedClass,
    onDismiss: () -> Unit,
    onSave: (ParsedClass) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(item.name) }
    var room by remember { mutableStateOf(item.room) }
    var instructor by remember { mutableStateOf(item.instructor) }
    var day by remember { mutableStateOf(item.day) }
    var start by remember { mutableStateOf(item.start) }
    var end by remember { mutableStateOf(item.end) }
    var changed by remember { mutableStateOf(false) }

    fun pickTime(current: Int, onPicked: (Int) -> Unit) {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onPicked(hour * 60 + minute)
                changed = true
            },
            current / 60,
            current % 60,
            false
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.imp_edit_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.imp_field_name)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text(stringResource(R.string.imp_field_room)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = instructor,
                    onValueChange = { instructor = it },
                    label = { Text(stringResource(R.string.imp_field_instructor)) },
                    singleLine = true
                )
                TimeChip(
                    label = "Day (tap to change)",
                    value = dayNames[day],
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        day = (day + 1) % 7
                        changed = true
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TimeChip(
                        label = stringResource(R.string.imp_start),
                        value = formatTime(start),
                        modifier = Modifier.weight(1f),
                        onClick = { pickTime(start) { start = it } }
                    )
                    TimeChip(
                        label = stringResource(R.string.imp_end),
                        value = formatTime(end),
                        modifier = Modifier.weight(1f),
                        onClick = { pickTime(end) { end = it } }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        item.copy(
                            name = name.trim().ifBlank { item.name },
                            room = room.trim(),
                            instructor = instructor.trim(),
                            day = day,
                            start = start,
                            end = if (end > start) end else start + 60,
                            needsCheck = item.needsCheck && !changed
                        )
                    )
                }
            ) { Text(stringResource(R.string.imp_save_edit)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.imp_cancel)) }
        }
    )
}

@Composable
private fun TimeChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .border(1.dp, colors.outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(text = label, style = TextStyle(fontSize = 11.sp), color = colors.onSurfaceVariant)
        Text(text = value, style = TextStyle(fontSize = 15.sp), color = colors.onSurface)
    }
}

// ---------------------------------------------------------------- 4. Failed

@Composable
private fun ColumnScope.FailedStep(
    onBackClick: () -> Unit,
    onTryAgainClick: () -> Unit,
    onAddManuallyClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    ImportTopBar(title = stringResource(R.string.imp_title), onBack = onBackClick)
    ResultStep(
        title = stringResource(R.string.imp_failed_title),
        message = stringResource(R.string.imp_failed_hint),
        circleColor = colors.errorContainer,
        icon = AppIcons.FileWarning,
        iconColor = colors.error
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton(
                text = stringResource(R.string.imp_try_again),
                filled = true,
                onClick = onTryAgainClick
            )
            PillButton(
                text = stringResource(R.string.imp_add_manually),
                filled = false,
                onClick = onAddManuallyClick
            )
        }
    }
}

// ---------------------------------------------------------------- 5. Success

@Composable
private fun ColumnScope.SuccessStep(
    count: Int,
    onViewScheduleClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    ImportTopBar(title = stringResource(R.string.imp_title), onBack = null)
    ResultStep(
        title = stringResource(R.string.imp_success_title, count),
        message = stringResource(R.string.imp_success_hint),
        circleColor = colors.primaryContainer,
        icon = AppIcons.Check,
        iconColor = colors.primary
    ) {
        PillButton(
            text = stringResource(R.string.imp_view_schedule),
            filled = true,
            onClick = onViewScheduleClick
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ImportScheduleScreenPreview() {
    ClassScheduleReminderApplicationTheme {
        ImportScheduleScreen(onBackClick = {}, onAddManuallyClick = {}, onDone = {})
    }
}