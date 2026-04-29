package com.group3.splurge.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class PieSlice(
    val label: String,
    val value: Double,
    val color: Color,
    val percentage: Double = 0.0
)

@Composable
fun PieChart(
    slices: List<PieSlice>,
    modifier: Modifier = Modifier,
    size: Int = 180
) {
    val totalValue = slices.sumOf { it.value }

    if (totalValue == 0.0) return

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Canvas(
            modifier = Modifier
                .size(size.dp)
                .padding(8.dp)
        ) {
            var startAngle = -90f

            slices.forEach { slice ->
                val sweepAngle = ((slice.value / totalValue) * 360f).toFloat()
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    size = Size(size.toFloat(), size.toFloat()),
                    style = Fill
                )
                startAngle += sweepAngle
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        slices.forEach { slice ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(slice.color)
                    )
                    Text(
                        text = slice.label,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Text(
                    text = String.format(Locale.US, "%.1f%%", slice.percentage),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}