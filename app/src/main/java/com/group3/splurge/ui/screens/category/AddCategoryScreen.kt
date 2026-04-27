package com.group3.splurge.ui.screens.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.components.form.FormRow
import com.group3.splurge.ui.theme.AppTypography

@Composable
public fun AddCategoryScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // TODO: Use theme colors
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(0xFFD7C4FF), shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)) // TODO: Use theme colors
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White // TODO: Use theme colors
                )

                Text(
                    text = "Add Category",
                    color = Color.White, // TODO: Use theme colors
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
            colors = CardDefaults.cardColors(containerColor = Color.White), // TODO: Use theme colors
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            FormRow(
                icon = Icons.Outlined.Sell,
                title = "Category",
                description = "Choose a Category",
                onClick = {}
            )

            FormRow(
                icon = Icons.Outlined.Photo,
                title = "Icon",
                description = "Select an icon",
                onClick = {}
            )

            FormRow(
                icon = Icons.Outlined.WaterDrop,
                title = "Color",
                description = "Pick a color",
                onClick = {}
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .height(56 .dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            onClick = { /* TODO */ }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFD7C4FF)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create Category",
                    color = Color.White,
                    style = AppTypography.bodyMedium
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun AddCategoryScreenPreview() {
    AddCategoryScreen()
}