package com.group3.splurge.ui.components.charts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.components.picker.BottomSheetDatePicker
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.lineSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

// --- Filter Mode ---

enum class LineChartFilter(val label: String) {
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    THIS_YEAR("This Year"),
    ALL_TIME("All Time"),
    CUSTOM("Custom Range")
}

private val lineLabelKey = ExtraStore.Key<List<String>>()

// --- Main Component ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendingLineChart(
    expenses: List<Expense>,
    modifier: Modifier = Modifier
) {
    val filter = remember { mutableStateOf(LineChartFilter.THIS_MONTH) }
    val customStart = remember { mutableStateOf<LocalDate?>(null) }
    val customEnd = remember { mutableStateOf<LocalDate?>(null) }
    val customError = remember { mutableStateOf<String?>(null) }

    val showFilterSheet = remember { mutableStateOf(false) }
    val showStartPicker = remember { mutableStateOf(false) }
    val showEndPicker = remember { mutableStateOf(false) }

    val modelProducer = remember { CartesianChartModelProducer() }
    val today = LocalDate.now()

    // Build date range label
    val dateRangeLabel = when (filter.value) {
        LineChartFilter.THIS_WEEK -> {
            val mon = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val sun = mon.plusDays(6)
            "${formatShort(mon)} – ${formatShort(sun)}"
        }
        LineChartFilter.THIS_MONTH -> {
            val first = today.withDayOfMonth(1)
            val last = today.with(TemporalAdjusters.lastDayOfMonth())
            "${formatShort(first)} – ${formatShort(last)}"
        }
        LineChartFilter.THIS_YEAR -> "${today.year}"
        LineChartFilter.ALL_TIME -> "All Time"
        LineChartFilter.CUSTOM -> {
            val s = customStart.value
            val e = customEnd.value
            if (s != null && e != null) "${formatShort(s)} – ${formatShort(e)}"
            else "Select range"
        }
    }

    // Compute data
    val (values, labels, totalSpent) = remember(expenses, filter.value, customStart.value, customEnd.value) {
        buildLineData(expenses, filter.value, today, customStart.value, customEnd.value)
    }

    LaunchedEffect(values, labels) {
        if (values.isNotEmpty()) {
            modelProducer.runTransaction {
                lineSeries { series(values) }
                extras { it[lineLabelKey] = labels }
            }
        }
    }

    SpendingLineChartContent(
        filter = filter.value,
        dateRangeLabel = dateRangeLabel,
        totalSpent = totalSpent,
        modelProducer = modelProducer,
        hasData = values.any { it > 0f },
        customError = customError.value,
        onFilterClick = { showFilterSheet.value = true },
        modifier = modifier
    )

    // Filter bottom sheet
    if (showFilterSheet.value) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet.value = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = "View By",
                    style = AppTypography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 24.dp, top = 8.dp, bottom = 8.dp)
                )

                LineChartFilter.entries.forEach { option ->
                    val isSelected = filter.value == option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                filter.value = option
                                customError.value = null
                                showFilterSheet.value = false
                                if (option == LineChartFilter.CUSTOM) {
                                    showStartPicker.value = true
                                }
                            }
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.label,
                            style = AppTypography.bodyLarge,
                            color = if (isSelected)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        if (isSelected) {
                            Text(
                                text = "✓",
                                color = MaterialTheme.colorScheme.primary,
                                style = AppTypography.bodyLarge
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    // Custom range — start date
    if (showStartPicker.value) {
        BottomSheetDatePicker(
            title = "Select Start Date",
            initialDate = OffsetDateTime.now(),
            onDismiss = { showStartPicker.value = false },
            onConfirm = { date ->
                val selected = date.toLocalDate()
                if (selected.isAfter(today)) {
                    customError.value = "Start date cannot be in the future"
                } else {
                    customStart.value = selected
                    customError.value = null
                    showStartPicker.value = false
                    showEndPicker.value = true
                }
            }
        )
    }

    // Custom range — end date
    if (showEndPicker.value) {
        BottomSheetDatePicker(
            title = "Select End Date",
            initialDate = OffsetDateTime.now(),
            onDismiss = { showEndPicker.value = false },
            onConfirm = { date ->
                val selected = date.toLocalDate()
                val start = customStart.value
                when {
                    selected.isAfter(today) -> {
                        customError.value = "End date cannot be in the future"
                    }
                    start != null && selected.isBefore(start) -> {
                        customError.value = "End date must be after start date"
                    }
                    start != null && selected == start -> {
                        customError.value = "Start and end date cannot be the same"
                    }
                    else -> {
                        customEnd.value = selected
                        customError.value = null
                        showEndPicker.value = false
                    }
                }
            }
        )
    }
}

// --- Content ---

@Composable
private fun SpendingLineChartContent(
    filter: LineChartFilter,
    dateRangeLabel: String,
    totalSpent: Double,
    modelProducer: CartesianChartModelProducer,
    hasData: Boolean,
    customError: String?,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val xFormatter = CartesianValueFormatter { context, x, _ ->
        context.model.extraStore[lineLabelKey].getOrElse(x.toInt()) { "" }
    }

    val yFormatter = CartesianValueFormatter { _, y, _ ->
        "ZAR ${y.toInt()}"
    }

    val lineColor = MaterialTheme.colorScheme.primary
    val areaColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            // Filter selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFilterClick() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = filter.label,
                        style = AppTypography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Change filter",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = dateRangeLabel,
                    style = AppTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Section label
            Text(
                text = "SPENDING",
                style = AppTypography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )

            // Total
            Text(
                text = "ZAR ${"%.2f".format(totalSpent)}",
                style = AppTypography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Custom range error
            if (customError != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = customError,
                    style = AppTypography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!hasData) {
                Text(
                    text = "No expenses to display.",
                    style = AppTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 40.dp)
                )
            } else {
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(
                            lineProvider = LineCartesianLayer.LineProvider.series(
                                LineCartesianLayer.rememberLine(
                                    fill = LineCartesianLayer.LineFill.single(Fill(lineColor)),
                                    areaFill = LineCartesianLayer.AreaFill.single(Fill(areaColor)),
                                    interpolator = LineCartesianLayer.Interpolator.cubic(),
                                    pointProvider = LineCartesianLayer.PointProvider.single(
                                        LineCartesianLayer.Point(
                                            component = rememberShapeComponent(
                                                fill = Fill(lineColor),
                                                shape = RoundedCornerShape(50)
                                            ),
                                            size = 5.dp
                                        )
                                    )
                                )
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(
                            valueFormatter = yFormatter,
                            itemPlacer = VerticalAxis.ItemPlacer.count({ 4 }),
                            guideline = null
                        ),
                        bottomAxis = HorizontalAxis.rememberBottom(
                            valueFormatter = xFormatter,
                            guideline = null
                        )
                    ),
                    modelProducer = modelProducer,
                    scrollState = rememberVicoScrollState(scrollEnabled = false),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
        }
    }
}

// --- Data Builder ---

private data class LineData(
    val values: List<Float>,
    val labels: List<String>,
    val totalSpent: Double
)

private fun buildLineData(
    expenses: List<Expense>,
    filter: LineChartFilter,
    today: LocalDate,
    customStart: LocalDate?,
    customEnd: LocalDate?
): LineData {
    return when (filter) {
        LineChartFilter.THIS_WEEK -> {
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val days = (0..6).map { monday.plusDays(it.toLong()) }
            val labels = days.map { it.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
            val values = days.map { day ->
                expenses.filter { it.createdAt.toLocalDate() == day }.sumOf { it.value }.toFloat()
            }
            LineData(values, labels, values.sumOf { it.toDouble() })
        }

        LineChartFilter.THIS_MONTH -> {
            val firstOfMonth = today.withDayOfMonth(1)
            val lastOfMonth = today.with(TemporalAdjusters.lastDayOfMonth())
            val buckets = mutableListOf<Pair<LocalDate, LocalDate>>()
            var start = firstOfMonth
            while (start <= lastOfMonth) {
                val end = minOf(start.plusDays(6), lastOfMonth)
                buckets.add(Pair(start, end))
                start = end.plusDays(1)
            }
            val labels = buckets.map { (s, e) -> "${s.dayOfMonth}-${e.dayOfMonth}" }
            val values = buckets.map { (s, e) ->
                expenses.filter {
                    val d = it.createdAt.toLocalDate()
                    d in s..e
                }.sumOf { it.value }.toFloat()
            }
            LineData(values, labels, values.sumOf { it.toDouble() })
        }

        LineChartFilter.THIS_YEAR -> {
            val months = (1..12).map { today.withMonth(it).withDayOfMonth(1) }
            val labels = months.map {
                it.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            }
            val values = months.map { monthStart ->
                val monthEnd = monthStart.with(TemporalAdjusters.lastDayOfMonth())
                expenses.filter {
                    val d = it.createdAt.toLocalDate()
                    d in monthStart..monthEnd
                }.sumOf { it.value }.toFloat()
            }
            LineData(values, labels, values.sumOf { it.toDouble() })
        }

        LineChartFilter.ALL_TIME -> {
            if (expenses.isEmpty()) return LineData(emptyList(), emptyList(), 0.0)
            val earliest = expenses.minOf { it.createdAt.toLocalDate() }.withDayOfMonth(1)
            val current = today.withDayOfMonth(1)
            val months = mutableListOf<LocalDate>()
            var m = earliest
            while (!m.isAfter(current)) {
                months.add(m)
                m = m.plusMonths(1)
            }
            val labels = months.map {
                "${it.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${it.year.toString().takeLast(2)}"
            }
            val values = months.map { monthStart ->
                val monthEnd = monthStart.with(TemporalAdjusters.lastDayOfMonth())
                expenses.filter {
                    val d = it.createdAt.toLocalDate()
                    d in monthStart..monthEnd
                }.sumOf { it.value }.toFloat()
            }
            LineData(values, labels, values.sumOf { it.toDouble() })
        }

        LineChartFilter.CUSTOM -> {
            if (customStart == null || customEnd == null) return LineData(emptyList(), emptyList(), 0.0)
            val daysBetween = java.time.temporal.ChronoUnit.DAYS.between(customStart, customEnd)
            when {
                daysBetween <= 14 -> {
                    // Daily
                    val days = (0..daysBetween).map { customStart.plusDays(it) }
                    val labels = days.map { it.format(DateTimeFormatter.ofPattern("d MMM")) }
                    val values = days.map { day ->
                        expenses.filter { it.createdAt.toLocalDate() == day }.sumOf { it.value }.toFloat()
                    }
                    LineData(values, labels, values.sumOf { it.toDouble() })
                }
                daysBetween <= 90 -> {
                    val buckets = mutableListOf<Pair<LocalDate, LocalDate>>()
                    var start: LocalDate = customStart
                    val end: LocalDate = customEnd
                    while (start <= end) {
                        val bucketEnd = minOf(start.plusDays(6), end)
                        buckets.add(Pair(start, bucketEnd))
                        start = bucketEnd.plusDays(1)
                    }
                    val labels = buckets.map { (s, e) -> "${s.dayOfMonth}-${e.dayOfMonth}" }
                    val values = buckets.map { (s, e) ->
                        expenses.filter {
                            val d = it.createdAt.toLocalDate()
                            d in s..e
                        }.sumOf { it.value }.toFloat()
                    }
                    LineData(values, labels, values.sumOf { it.toDouble() })
                }
                else -> {
                    // Monthly
                    val months = mutableListOf<LocalDate>()
                    var m = customStart.withDayOfMonth(1)
                    val endMonth = customEnd.withDayOfMonth(1)
                    while (!m.isAfter(endMonth)) {
                        months.add(m)
                        m = m.plusMonths(1)
                    }
                    val labels = months.map {
                        it.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                    }
                    val values = months.map { monthStart ->
                        val monthEnd = monthStart.with(TemporalAdjusters.lastDayOfMonth())
                        expenses.filter {
                            val d = it.createdAt.toLocalDate()
                            d in monthStart..monthEnd
                        }.sumOf { it.value }.toFloat()
                    }
                    LineData(values, labels, values.sumOf { it.toDouble() })
                }
            }
        }
    }
}

// --- Helpers ---

private fun formatShort(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("d MMM"))

// --- Previews ---

@Preview(showBackground = true)
@Composable
fun SpendingLineChartMonthPreview() {
    val now = OffsetDateTime.now()
    val expenses = listOf(
        Expense(1, 1, 450.0, now, null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, now.minusDays(3), null, null, Recurrence.NEVER),
        Expense(3, 2, 280.0, now.minusDays(8), null, null, Recurrence.NEVER),
        Expense(4, 2, 350.0, now.minusDays(15), null, null, Recurrence.NEVER),
        Expense(5, 1, 200.0, now.minusDays(22), null, null, Recurrence.NEVER),
    )

    val today = LocalDate.now()
    val (values, labels, total) = buildLineData(expenses, LineChartFilter.THIS_MONTH, today, null, null)
    val modelProducer = remember {
        CartesianChartModelProducer().also { producer ->
            kotlinx.coroutines.runBlocking {
                producer.runTransaction {
                    lineSeries { series(values) }
                    extras { it[lineLabelKey] = labels }
                }
            }
        }
    }

    SplurgeTheme {
        SpendingLineChartContent(
            filter = LineChartFilter.THIS_MONTH,
            dateRangeLabel = "Apr 1 – Apr 30",
            totalSpent = total,
            modelProducer = modelProducer,
            hasData = true,
            customError = null,
            onFilterClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingLineChartWeekPreview() {
    val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val expenses = listOf(
        Expense(1, 1, 450.0, monday.atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, monday.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(3, 2, 280.0, monday.plusDays(2).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(4, 2, 350.0, monday.plusDays(3).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(5, 1, 90.0, monday.plusDays(5).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
    )

    val today = LocalDate.now()
    val (values, labels, total) = buildLineData(expenses, LineChartFilter.THIS_WEEK, today, null, null)
    val modelProducer = remember {
        CartesianChartModelProducer().also { producer ->
            kotlinx.coroutines.runBlocking {
                producer.runTransaction {
                    lineSeries { series(values) }
                    extras { it[lineLabelKey] = labels }
                }
            }
        }
    }

    SplurgeTheme {
        SpendingLineChartContent(
            filter = LineChartFilter.THIS_WEEK,
            dateRangeLabel = "Apr 28 – May 4",
            totalSpent = total,
            modelProducer = modelProducer,
            hasData = true,
            customError = null,
            onFilterClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingLineChartYearPreview() {
    val now = OffsetDateTime.now()
    val expenses = listOf(
        Expense(1, 1, 450.0, now, null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, now.minusMonths(1), null, null, Recurrence.NEVER),
        Expense(3, 2, 280.0, now.minusMonths(2), null, null, Recurrence.NEVER),
        Expense(4, 2, 350.0, now.minusMonths(3), null, null, Recurrence.NEVER),
        Expense(5, 1, 200.0, now.minusMonths(4), null, null, Recurrence.NEVER),
        Expense(6, 1, 600.0, now.minusMonths(5), null, null, Recurrence.NEVER),
        Expense(7, 2, 180.0, now.minusMonths(6), null, null, Recurrence.NEVER),
        Expense(8, 1, 420.0, now.minusMonths(7), null, null, Recurrence.NEVER),
    )

    val today = LocalDate.now()
    val (values, labels, total) = buildLineData(expenses, LineChartFilter.THIS_YEAR, today, null, null)
    val modelProducer = remember {
        CartesianChartModelProducer().also { producer ->
            kotlinx.coroutines.runBlocking {
                producer.runTransaction {
                    lineSeries { series(values) }
                    extras { it[lineLabelKey] = labels }
                }
            }
        }
    }

    SplurgeTheme {
        SpendingLineChartContent(
            filter = LineChartFilter.THIS_YEAR,
            dateRangeLabel = "${LocalDate.now().year}",
            totalSpent = total,
            modelProducer = modelProducer,
            hasData = true,
            customError = null,
            onFilterClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingLineChartAllTimePreview() {
    val now = OffsetDateTime.now()
    val expenses = listOf(
        Expense(1, 1, 450.0, now, null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, now.minusMonths(1), null, null, Recurrence.NEVER),
        Expense(3, 2, 280.0, now.minusMonths(3), null, null, Recurrence.NEVER),
        Expense(4, 2, 350.0, now.minusMonths(6), null, null, Recurrence.NEVER),
        Expense(5, 1, 200.0, now.minusMonths(9), null, null, Recurrence.NEVER),
        Expense(6, 1, 600.0, now.minusMonths(12), null, null, Recurrence.NEVER),
        Expense(7, 2, 180.0, now.minusMonths(15), null, null, Recurrence.NEVER),
        Expense(8, 1, 420.0, now.minusMonths(18), null, null, Recurrence.NEVER),
    )

    val today = LocalDate.now()
    val (values, labels, total) = buildLineData(expenses, LineChartFilter.ALL_TIME, today, null, null)
    val modelProducer = remember {
        CartesianChartModelProducer().also { producer ->
            kotlinx.coroutines.runBlocking {
                producer.runTransaction {
                    lineSeries { series(values) }
                    extras { it[lineLabelKey] = labels }
                }
            }
        }
    }

    SplurgeTheme {
        SpendingLineChartContent(
            filter = LineChartFilter.ALL_TIME,
            dateRangeLabel = "All Time",
            totalSpent = total,
            modelProducer = modelProducer,
            hasData = true,
            customError = null,
            onFilterClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingLineChartCustomShortPreview() {
    // Custom range ≤14 days → daily granularity
    val customStart = LocalDate.now().minusDays(7)
    val customEnd = LocalDate.now()
    val expenses = listOf(
        Expense(1, 1, 450.0, customStart.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, customStart.plusDays(2).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(3, 2, 280.0, customStart.plusDays(4).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(4, 2, 350.0, customStart.plusDays(6).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
    )

    val today = LocalDate.now()
    val (values, labels, total) = buildLineData(expenses, LineChartFilter.CUSTOM, today, customStart, customEnd)
    val modelProducer = remember {
        CartesianChartModelProducer().also { producer ->
            kotlinx.coroutines.runBlocking {
                producer.runTransaction {
                    lineSeries { series(values) }
                    extras { it[lineLabelKey] = labels }
                }
            }
        }
    }

    SplurgeTheme {
        SpendingLineChartContent(
            filter = LineChartFilter.CUSTOM,
            dateRangeLabel = "${formatShort(customStart)} – ${formatShort(customEnd)}",
            totalSpent = total,
            modelProducer = modelProducer,
            hasData = true,
            customError = null,
            onFilterClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingLineChartCustomLongPreview() {
    // Custom range >90 days → monthly granularity
    val customStart = LocalDate.now().minusMonths(6)
    val customEnd = LocalDate.now()
    val now = OffsetDateTime.now()
    val expenses = listOf(
        Expense(1, 1, 450.0, now, null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, now.minusMonths(1), null, null, Recurrence.NEVER),
        Expense(3, 2, 280.0, now.minusMonths(2), null, null, Recurrence.NEVER),
        Expense(4, 2, 350.0, now.minusMonths(4), null, null, Recurrence.NEVER),
        Expense(5, 1, 200.0, now.minusMonths(5), null, null, Recurrence.NEVER),
    )

    val today = LocalDate.now()
    val (values, labels, total) = buildLineData(expenses, LineChartFilter.CUSTOM, today, customStart, customEnd)
    val modelProducer = remember {
        CartesianChartModelProducer().also { producer ->
            kotlinx.coroutines.runBlocking {
                producer.runTransaction {
                    lineSeries { series(values) }
                    extras { it[lineLabelKey] = labels }
                }
            }
        }
    }

    SplurgeTheme {
        SpendingLineChartContent(
            filter = LineChartFilter.CUSTOM,
            dateRangeLabel = "${formatShort(customStart)} – ${formatShort(customEnd)}",
            totalSpent = total,
            modelProducer = modelProducer,
            hasData = true,
            customError = null,
            onFilterClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingLineChartCustomErrorPreview() {
    SplurgeTheme {
        SpendingLineChartContent(
            filter = LineChartFilter.CUSTOM,
            dateRangeLabel = "Select range",
            totalSpent = 0.0,
            modelProducer = remember { CartesianChartModelProducer() },
            hasData = false,
            customError = "End date must be after start date",
            onFilterClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingLineChartEmptyPreview() {
    SplurgeTheme {
        SpendingLineChart(expenses = emptyList())
    }
}