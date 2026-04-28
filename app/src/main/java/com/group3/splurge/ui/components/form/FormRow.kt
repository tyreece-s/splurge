package com.group3.splurge.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.theme.AppTypography

@Composable
fun FormRow(
    title: String,
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
//            .then(
//                if (errorMessage != null)
//                {
//                    Modifier.border(1.dp, Color.Red, RoundedCornerShape(8.dp)) // TODO: Use theme colors
//                } else {
//                    Modifier
//                }
//            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    if (errorMessage != null) Color.Red.copy(alpha=0.15f) else Color(0xFFF3EFFF), // TODO: Use theme colors
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (errorMessage != null) Color.Red else Color(0xFF8A52FF), // TODO: Use theme colors
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = AppTypography.titleMedium,
                color = Color.Black
            )

            Text(
                text = errorMessage ?: description,
                style = AppTypography.bodyMedium,
                color = if (errorMessage != null) Color.Red else Color.Gray // TODO: Use theme colors
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.LightGray // TODO: Use theme colors
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun FormRowPreview() {
    FormRow(
        icon = Icons.Default.AccountBalanceWallet,
        title = "Budget Value",
        description = "Enter Value Here",
        errorMessage = "Field is required",
        onClick = {}
    )
}