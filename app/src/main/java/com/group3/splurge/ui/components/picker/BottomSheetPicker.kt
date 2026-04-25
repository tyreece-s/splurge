package com.group3.splurge.ui.components.picker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.theme.AppTypography


@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun <T> BottomSheetPicker(
    title: String,
    items: List<T>,
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(),
    itemContent: @Composable (T) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White, // TODO: Use Theme Colors
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = title,
                style = AppTypography.titleLarge,
                modifier = Modifier.padding(start = 24.dp, bottom = 16.dp),
                color = Color(0xFF1A1A1A) // TODO: Use Theme Colors
            )

            PickerGrid(
                items = items
            ) {
                item -> itemContent(item)
            }
        }
    }
}

// Unfortunately we cannot provide a preview as ModalBottomSheet is a windowing component