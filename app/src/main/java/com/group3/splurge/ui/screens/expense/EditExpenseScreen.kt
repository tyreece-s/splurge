package com.group3.splurge.ui.screens.expense

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Money
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.components.common.LoadingOverlay
import com.group3.splurge.ui.components.field.BottomSheetField
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.components.form.FormScreenHeader
import com.group3.splurge.ui.components.picker.BottomSheetDatePicker
import com.group3.splurge.ui.components.picker.BottomSheetPicker
import com.group3.splurge.ui.components.picker.BottomSheetTimePicker
import com.group3.splurge.ui.components.picker.PickerItem
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.onColorFor
import com.group3.splurge.ui.converters.textToIcon
import com.group3.splurge.ui.helpers.createCameraUri
import com.group3.splurge.ui.helpers.saveImageToInternalStorage
import com.group3.splurge.ui.models.RecurrenceUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.viewmodel.ExpenseViewModel
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseScreen(
    expenseId: Int,
    onNavigateBack: (Int) -> Unit = {},
    onAddCategory: () -> Unit = {},
    viewModel: ExpenseViewModel = hiltViewModel()
) {
    val expense by viewModel.currentExpense.collectAsState()
    val categories by viewModel.getAllCategoriesWithTail().collectAsState(initial = emptyList())
    val isSaving by viewModel.isSaving.collectAsState()

    LaunchedEffect(expenseId) {
        viewModel.loadExpense(expenseId)
    }

    if (expense == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        return
    }

    val loadedExpense = expense!!

    var amount: Double? by remember { mutableStateOf(loadedExpense.value) }
    var categoryId: Int? by remember { mutableStateOf(loadedExpense.categoryId) }
    var date: OffsetDateTime by remember { mutableStateOf(loadedExpense.date) }
    var startTime: LocalTime? by remember { mutableStateOf(loadedExpense.startTime?.toLocalTime()) }
    var endTime: LocalTime? by remember { mutableStateOf(loadedExpense.endTime?.toLocalTime()) }
    var description: String? by remember { mutableStateOf(loadedExpense.description) }
    var recurrenceOption: Recurrence by remember { mutableStateOf(loadedExpense.recurrence) }
    var photoUrl: String? by remember { mutableStateOf(loadedExpense.photoUrl) }

    var amountFormatted: String? by remember {
        mutableStateOf("R${String.format("%.2f", loadedExpense.value)}")
    }
    var categoryName: String? by remember {
        mutableStateOf(categories.find { it.categoryId == loadedExpense.categoryId }?.name)
    }
    var recurrenceFormatted: String by remember {
        mutableStateOf(
            when (loadedExpense.recurrence) {
                Recurrence.NEVER -> "Never"
                Recurrence.DAILY -> "Daily"
                Recurrence.WEEKLY -> "Weekly"
                Recurrence.MONTHLY -> "Monthly"
                Recurrence.YEARLY -> "Yearly"
            }
        )
    }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showAmountSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var showDescriptionSheet by remember { mutableStateOf(false) }
    var showRecurrencePicker by remember { mutableStateOf(false) }
    var showPhotoSourcePicker by remember { mutableStateOf(false) }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    var amountError: String? by remember { mutableStateOf(null) }
    var categoryError: String? by remember { mutableStateOf(null) }

    val recurrenceOptions = listOf(
        RecurrenceUiModel("Never", Icons.Outlined.Close, Recurrence.NEVER),
        RecurrenceUiModel("Daily", Icons.Outlined.EventRepeat, Recurrence.DAILY),
        RecurrenceUiModel("Weekly", Icons.Outlined.EventRepeat, Recurrence.WEEKLY),
        RecurrenceUiModel("Monthly", Icons.Outlined.EventRepeat, Recurrence.MONTHLY),
        RecurrenceUiModel("Yearly", Icons.Outlined.EventRepeat, Recurrence.YEARLY)
    )

    // Banner + save button take on the selected category's colour, falling back to the
    // theme primary while nothing is chosen.
    val selectedCategoryColor = categoryId?.let { id ->
        categories.firstOrNull { it.categoryId == id }?.color?.takeIf { it.isNotBlank() }?.let { hexToColor(it) }
    }
    val accentColor = selectedCategoryColor ?: MaterialTheme.colorScheme.primary
    val onAccentColor = onColorFor(accentColor)

    val context = LocalContext.current

    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUrl = saveImageToInternalStorage(context, uri)
        }
    }

    var cameraUri: Uri? by remember { mutableStateOf(null) }
    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraUri != null) {
            photoUrl = saveImageToInternalStorage(context, cameraUri!!)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
    ) {
        FormScreenHeader(
            title = "Edit Expense",
            backgroundColor = accentColor,
            contentColor = onAccentColor,
            onNavigateBack = { onNavigateBack(expenseId) },
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .offset(y = (-60).dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            FormRow(
                title = "Amount",
                icon = Icons.Outlined.Money,
                description = amountFormatted ?: "Enter an amount",
                errorMessage = amountError,
                accentColor = accentColor,
                onClick = { showAmountSheet = true }
            )

            FormRow(
                title = "Category",
                icon = Icons.Outlined.Category,
                description = categoryName ?: "Select a category",
                errorMessage = categoryError,
                accentColor = accentColor,
                onClick = { showCategoryPicker = true }
            )

            FormRow(
                title = "Date",
                icon = Icons.Outlined.CalendarToday,
                description = date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                accentColor = accentColor,
                onClick = { showDatePicker = true }
            )

            FormRow(
                title = "Start Time",
                icon = Icons.Outlined.Schedule,
                description = startTime?.format(timeFormatter) ?: "Optional",
                accentColor = accentColor,
                onClick = { showStartTimePicker = true }
            )

            FormRow(
                title = "End Time",
                icon = Icons.Outlined.Schedule,
                description = endTime?.format(timeFormatter) ?: "Optional",
                accentColor = accentColor,
                onClick = { showEndTimePicker = true }
            )

            FormRow(
                title = "Description",
                icon = Icons.Outlined.Description,
                description = description ?: "Optional",
                accentColor = accentColor,
                onClick = { showDescriptionSheet = true }
            )

            FormRow(
                title = "Photo",
                icon = Icons.Outlined.AddPhotoAlternate,
                description = if (photoUrl != null) "Photo attached" else "Optional",
                accentColor = accentColor,
                onClick = { showPhotoSourcePicker = true }
            )

            FormRow(
                title = "Recurrence",
                icon = Icons.Outlined.Autorenew,
                description = recurrenceFormatted,
                accentColor = accentColor,
                onClick = { showRecurrencePicker = true }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            enabled = !isSaving,
            onClick = {
                var hasError = false
                if (amount == null) { amountError = "Please enter an amount"; hasError = true }
                if (categoryId == null) { categoryError = "Please pick a category"; hasError = true }

                if (!hasError) {
                    viewModel.updateExpense(
                        loadedExpense.copy(
                            value = amount ?: 0.0,
                            categoryId = categoryId ?: 0,
                            description = description,
                            recurrence = recurrenceOption,
                            photoUrl = photoUrl,
                            date = date,
                            startTime = startTime?.let {
                                date.toLocalDate().atTime(it).atOffset(ZoneOffset.UTC)
                            },
                            endTime = endTime?.let {
                                date.toLocalDate().atTime(it).atOffset(ZoneOffset.UTC)
                            }
                        ),
                        onComplete = { onNavigateBack(expenseId) }
                    )
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = onAccentColor
            )
        ) {
            Text(
                text = "Update Expense",
                color = onAccentColor,
                style = AppTypography.bodyMedium
            )
        }

        if (showAmountSheet) {
            BottomSheetField(
                name = "Amount",
                title = "Enter An Amount",
                initialValue = amount?.toString() ?: "",
                onDismiss = { showAmountSheet = false },
                onConfirm = { input ->
                    if (input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        amount = input.toDoubleOrNull()
                        amountFormatted = "R${String.format("%.2f", amount)}"
                        amountError = null
                    } else {
                        amountError = "Please enter a valid number"
                    }
                    showAmountSheet = false
                }
            )
        }

        if (showCategoryPicker) {
            BottomSheetPicker(
                title = "Select Category",
                items = categories,
                onDismissRequest = {
                    if (categoryId == null) categoryError = "Please pick a category"
                    showCategoryPicker = false
                }
            ) { item ->
                if (item.categoryId == -1) {
                    PickerItem(
                        label = item.name,
                        icon = Icons.Outlined.AddBox,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = { onAddCategory() }
                    )
                } else {
                    PickerItem(
                        label = item.name,
                        icon = textToIcon(item.icon),
                        color = hexToColor(item.color),
                        onClick = {
                            categoryId = item.categoryId
                            categoryName = item.name
                            categoryError = null
                            showCategoryPicker = false
                        }
                    )
                }
            }
        }

        if (showDatePicker) {
            BottomSheetDatePicker(
                title = "Pick a date",
                initialDate = date,
                onDismiss = { showDatePicker = false },
                onConfirm = { date = it; showDatePicker = false }
            )
        }

        if (showStartTimePicker) {
            BottomSheetTimePicker(
                title = "Pick a start time",
                initialTime = startTime ?: LocalTime.of(9, 0),
                onClear = { startTime = null; showStartTimePicker = false },
                onDismiss = { showStartTimePicker = false },
                onConfirm = { startTime = it; showStartTimePicker = false }
            )
        }

        if (showEndTimePicker) {
            BottomSheetTimePicker(
                title = "Pick an end time",
                initialTime = endTime ?: startTime ?: LocalTime.of(10, 0),
                onClear = { endTime = null; showEndTimePicker = false },
                onDismiss = { showEndTimePicker = false },
                onConfirm = { endTime = it; showEndTimePicker = false }
            )
        }

        if (showDescriptionSheet) {
            BottomSheetField(
                name = "Description",
                title = "Enter a Description",
                initialValue = description ?: "",
                singleLine = false,
                onDismiss = { showDescriptionSheet = false },
                onConfirm = { description = it; showDescriptionSheet = false }
            )
        }

        if (showRecurrencePicker) {
            BottomSheetPicker(
                title = "Choose Recurrence Period",
                items = recurrenceOptions,
                onDismissRequest = { showRecurrencePicker = false }
            ) { item ->
                PickerItem(
                    label = item.label,
                    icon = item.icon,
                    onClick = {
                        recurrenceOption = item.recurrence
                        recurrenceFormatted = item.label
                        showRecurrencePicker = false
                    }
                )
            }
        }

        if (showPhotoSourcePicker) {
            BottomSheetPicker(
                title = "Add Photo",
                items = listOf("camera", "gallery"),
                onDismissRequest = { showPhotoSourcePicker = false }
            ) { source ->
                when (source) {
                    "camera" -> PickerItem(
                        label = "Take Photo",
                        icon = Icons.Outlined.PhotoCamera,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = {
                            val uri = createCameraUri(context)
                            cameraUri = uri
                            takePicture.launch(uri)
                            showPhotoSourcePicker = false
                        }
                    )
                    else -> PickerItem(
                        label = "Choose from Gallery",
                        icon = Icons.Outlined.PhotoLibrary,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = {
                            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            showPhotoSourcePicker = false
                        }
                    )
                }
            }
        }
    }

        if (isSaving) {
            LoadingOverlay()
        }
    }
}