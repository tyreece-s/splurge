package com.group3.splurge.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme

@Composable
fun FormScreenHeader(
    title: String,
    backgroundColor: Color,
    contentColor: Color,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector = Icons.Default.Close
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(
                backgroundColor,
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            )
    ) {
        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 16.dp, start = 4.dp)
        ) {
            Icon(
                imageVector = navigationIcon,
                contentDescription = "Back",
                tint = contentColor
            )
        }

        Text(
            text = title,
            color = contentColor,
            style = AppTypography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FormScreenHeaderPreview() {
    SplurgeTheme {
        FormScreenHeader(
            title = "Add Expense",
            backgroundColor = Color(0xFF7004DC),
            contentColor = Color.White,
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FormScreenHeaderBackPreview() {
    SplurgeTheme {
        FormScreenHeader(
            title = "Edit Expense",
            backgroundColor = Color(0xFFEA580C),
            contentColor = Color.White,
            onNavigateBack = {},
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack
        )
    }
}
