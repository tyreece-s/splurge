package com.group3.splurge.ui.screens.category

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.group3.splurge.ui.components.common.LoadingOverlay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.group3.splurge.ui.components.field.BottomSheetField
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.components.picker.BottomSheetPicker
import com.group3.splurge.ui.components.picker.PickerItem
import com.group3.splurge.ui.converters.colorToHex
import com.group3.splurge.ui.converters.hexToColor
import com.group3.splurge.ui.converters.onColorFor
import com.group3.splurge.ui.models.ColorUiModel
import com.group3.splurge.ui.models.IconUiModel
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.group3.splurge.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun AddCategoryScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: CategoryViewModel = hiltViewModel()
) {
    var showNameSheet by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showIconPicker by remember { mutableStateOf(false) }

    var name: String? by remember { mutableStateOf(null) }
    var color: String? by remember { mutableStateOf(null) }
    var icon: String? by remember { mutableStateOf(null) }

    var iconName: String? by remember { mutableStateOf(null) }
    var colorName: String? by remember { mutableStateOf(null) }

    var nameError: String? by remember { mutableStateOf(null) }
    var colorError: String? by remember { mutableStateOf(null) }
    var iconError: String? by remember { mutableStateOf(null) }

    val isLoading by viewModel.isLoading.collectAsState()

    // Banner + create button take on the chosen category colour, falling back to the
    // theme primary while no colour is picked yet.
    val accentColor = color
        ?.takeIf { it.isNotBlank() }
        ?.let { hexToColor(it) }
        ?: MaterialTheme.colorScheme.primary
    val onAccentColor = onColorFor(accentColor)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(accentColor, shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onNavigateBack() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = onAccentColor
                        )
                    }

                    Text(
                        text = "Add Category",
                        color = onAccentColor,
                        style = AppTypography.titleMedium
                    )

                    Spacer(modifier = Modifier.size(24.dp))
                }
            }

            Card(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .offset(y = (-60).dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                FormRow(
                    icon = Icons.Outlined.Sell,
                    title = "Name",
                    description = name ?: "Enter a name",
                    errorMessage = nameError,
                    onClick = { showNameSheet = true }
                )

                FormRow(
                    icon = Icons.Outlined.Photo,
                    title = "Icon",
                    description = iconName ?: "Select an icon",
                    errorMessage = iconError,
                    onClick = { showIconPicker = true }
                )

                FormRow(
                    icon = Icons.Outlined.WaterDrop,
                    title = "Color",
                    description = colorName ?: "Pick a color",
                    errorMessage = colorError,
                    onClick = { showColorPicker = true }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = onAccentColor
                ),
                onClick = {
                    if (name == null) {
                        nameError = "Please enter a name"
                    }

                    if (icon == null) {
                        iconError = "Please pick an icon"
                    }

                    if (color == null) {
                        colorError = "Please choose a color"
                    }

                    if(
                        nameError == null &&
                        iconError == null &&
                        colorError == null
                    ) {
                        viewModel.addCategory(
                            name = name!!,
                            icon = icon!!,
                            color = color!!,
                            onComplete = { onNavigateBack() }
                        )
                    }
                }
            ) {
                Text(
                    text = "Create Category",
                    color = onAccentColor,
                    style = AppTypography.bodyMedium
                )
            }

            val colors = listOf(
                ColorUiModel("Purple", Color(0xFF9333EA)),
                ColorUiModel("Blue", Color(0xFF2563EB)),
                ColorUiModel("Green", Color(0xFF059669)),
                ColorUiModel("Orange", Color(0xFFEA580C)),
                ColorUiModel("Yellow", Color(0xFFD97706)),
                ColorUiModel("Pink", Color(0xFFE11D48)),
                ColorUiModel("Teal", Color(0xFF0D9488)),
                ColorUiModel("Indigo", Color(0xFF4F46E5)),
            )

            if (showColorPicker) {
                BottomSheetPicker(
                    title = "Pick a Color",
                    items = colors,
                    onDismissRequest = {
                        if (color == null) {
                            colorError = "Please choose a color"
                        }

                        showColorPicker = false
                    },
                    itemContent = { item ->
                        PickerItem(
                            label = item.label,
                            color = item.color,
                            onClick = {
                                color = colorToHex(item.color)
                                colorName = item.label
                                colorError = null
                                showColorPicker = false
                            }
                        )
                    }
                )
            }

            val icons = listOf(
                IconUiModel("GROCERIES", "Groceries", Icons.Outlined.ShoppingCart),
                IconUiModel("HOUSING", "Housing", Icons.Outlined.Home),
                IconUiModel("TRANSPORT", "Transport", Icons.Outlined.DirectionsCar),
                IconUiModel("DINING", "Dining", Icons.Outlined.Restaurant),
                IconUiModel("ENTERTAINMENT", "Entertainment", Icons.Outlined.ConfirmationNumber),
                IconUiModel("HEALTH", "Health", Icons.Outlined.MedicalServices),
                IconUiModel("UTILITIES", "Utilities", Icons.Outlined.Lightbulb),
                IconUiModel("SAVINGS", "Savings", Icons.Outlined.Savings)
            )

            if (showIconPicker) {
                BottomSheetPicker(
                    title = "Select an Icon",
                    items = icons,
                    onDismissRequest = {
                        if (icon == null) {
                            iconError = "Please pick an icon"
                        }

                        showIconPicker = false
                    },
                    itemContent = { item ->
                        PickerItem(
                            label = item.label,
                            icon = item.icon,
                            hasBg = false,
                            onClick = {
                                icon = item.id
                                iconName = item.label
                                iconError = null
                                showIconPicker = false
                            }
                        )
                    }
                )
            }

            if (showNameSheet) {
                BottomSheetField(
                    name = "Category Name",
                    title = "Enter a Name",
                    onDismiss = {
                        if (name == null) {
                            nameError = "Please enter a name"
                        }

                        showNameSheet = false
                    },
                    onConfirm = {
                        name = it
                        nameError = null
                        showNameSheet = false
                    },
                )
            }
        }

        if (isLoading) {
            LoadingOverlay()
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun AddCategoryScreenPreview() {
    SplurgeTheme() {
        AddCategoryScreen()
    }
}