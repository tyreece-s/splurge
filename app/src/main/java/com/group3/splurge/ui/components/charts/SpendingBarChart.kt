package com.group3.splurge.ui.components.charts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import com.group3.splurge.ui.components.common.SplurgeSurfaceCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.ui.theme.AppTypography
import com.group3.splurge.ui.theme.SplurgeTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.columnSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale


enum class ChartMode { WEEK, MONTH }

private val labelListKey = ExtraStore.Key<List<String>>()

@Composable
fun SpendingBarChart(
    expenses: List<Expense>,
    modifier: Modifier = Modifier
) {
    val chartMode = remember { mutableStateOf(ChartMode.MONTH) }
    val modelProducer = remember { CartesianChartModelProducer() }
    val today = LocalDate.now()
    val scope = rememberCoroutineScope()

    LaunchedEffect(expenses, chartMode.value) {
        val (values, labels) = when (chartMode.value) {
            ChartMode.WEEK -> buildWeekData(expenses, today)
            ChartMode.MONTH -> buildMonthData(expenses, today.year, today.monthValue)
        }
        modelProducer.runTransaction {
            columnSeries { series(values) }
            extras { it[labelListKey] = labels }
        }
    }

    SpendingBarChartContent(
        modelProducer = modelProducer,
        chartMode = chartMode.value,
        hasData = expenses.isNotEmpty(),
        onModeChange = { newMode ->
            chartMode.value = newMode
            val today2 = LocalDate.now()
            scope.launch {
                val (values, labels) = when (newMode) {
                    ChartMode.WEEK -> buildWeekData(expenses, today2)
                    ChartMode.MONTH -> buildMonthData(expenses, today2.year, today2.monthValue)
                }
                modelProducer.runTransaction {
                    columnSeries { series(values) }
                    extras { it[labelListKey] = labels }
                }
            }
        },
        modifier = modifier
    )
}

/** Month-only bar chart for a single budget period, using the category accent colour. */
@Composable
fun BudgetMonthSpendingBarChart(
    expenses: List<Expense>,
    year: Int,
    month: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(expenses, year, month) {
        val (values, labels) = buildMonthData(expenses, year, month)
        modelProducer.runTransaction {
            columnSeries { series(values) }
            extras { it[labelListKey] = labels }
        }
    }

    SpendingBarChartContent(
        modelProducer = modelProducer,
        chartMode = ChartMode.MONTH,
        hasData = expenses.isNotEmpty(),
        onModeChange = {},
        barColor = barColor,
        showModeToggle = false,
        modifier = modifier
    )
}

@Composable
private fun SpendingBarChartContent(
    modelProducer: CartesianChartModelProducer,
    chartMode: ChartMode,
    hasData: Boolean,
    onModeChange: (ChartMode) -> Unit,
    barColor: Color = MaterialTheme.colorScheme.primary,
    showModeToggle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val xFormatter = CartesianValueFormatter { context, x, _ ->
        context.model.extraStore[labelListKey].getOrElse(x.toInt()) { "" }
    }

    val yFormatter = CartesianValueFormatter { _, y, _ ->
        "ZAR ${y.toInt()}"
    }

    SplurgeSurfaceCard(modifier = modifier) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spending",
                    style = AppTypography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (showModeToggle) {
                    Row {
                        listOf(ChartMode.WEEK, ChartMode.MONTH).forEach { mode ->
                            val selected = chartMode == mode
                            TextButton(
                                onClick = { onModeChange(mode) },
                                colors = ButtonDefaults.textButtonColors(
                                    containerColor = if (selected)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        Color.Transparent,
                                    contentColor = if (selected)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (mode == ChartMode.WEEK) "Week" else "Month",
                                    style = AppTypography.labelMedium
                                )
                            }
                        }
                    }
                }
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
                        rememberColumnCartesianLayer(
                            columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                                rememberLineComponent(
                                    fill = Fill(barColor),
                                    thickness = 16.dp,
                                    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                )
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(
                            valueFormatter = yFormatter,
                            itemPlacer = VerticalAxis.ItemPlacer.count({ 4 })
                        ),
                        bottomAxis = HorizontalAxis.rememberBottom(
                            valueFormatter = xFormatter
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

// --- Data builders ---

fun buildWeekData(
    expenses: List<Expense>,
    today: LocalDate
): Pair<List<Float>, List<String>> {
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val days = (0..6).map { monday.plusDays(it.toLong()) }
    val labels = days.map { it.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
    val values = days.map { day ->
        expenses.filter { it.date.toLocalDate() == day }.sumOf { it.value }.toFloat()
    }
    return Pair(values, labels)
}

fun buildMonthData(
    expenses: List<Expense>,
    year: Int,
    month: Int
): Pair<List<Float>, List<String>> {
    val firstOfMonth = LocalDate.of(year, month, 1)
    val lastOfMonth = firstOfMonth.with(TemporalAdjusters.lastDayOfMonth())
    val buckets = mutableListOf<Pair<LocalDate, LocalDate>>()
    var start = firstOfMonth
    while (start <= lastOfMonth) {
        val end = minOf(start.plusDays(6), lastOfMonth)
        buckets.add(Pair(start, end))
        start = end.plusDays(1)
    }
    val labels = buckets.map { (s, e) ->
        "${s.dayOfMonth}-${e.dayOfMonth}"  // was "APR 1-7", now just "1-7"
    }
    val values = buckets.map { (s, e) ->
        expenses.filter {
            val date = it.date.toLocalDate()
            date in s..e
        }.sumOf { it.value }.toFloat()
    }
    return Pair(values, labels)
}

// --- Previews ---

@Preview(showBackground = true)
@Composable
fun SpendingBarChartMonthPreview() {
    val now = OffsetDateTime.now()
    val expenses = listOf(
        Expense(1, 1, 450.0, now, null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, now.minusDays(3), null, null, Recurrence.NEVER),
        Expense(3, 2, 280.0, now.minusDays(8), null, null, Recurrence.NEVER),
        Expense(4, 2, 350.0, now.minusDays(15), null, null, Recurrence.NEVER),
        Expense(5, 1, 200.0, now.minusDays(22), null, null, Recurrence.NEVER),
    )

    val today = LocalDate.now()
    val (values, labels) = buildMonthData(expenses, today.year, today.monthValue)
    val modelProducer = remember {
        CartesianChartModelProducer().also { producer ->
            runBlocking {
                producer.runTransaction {
                    columnSeries { series(values) }
                    extras { it[labelListKey] = labels }
                }
            }
        }
    }

    SplurgeTheme {
        SpendingBarChartContent(
            modelProducer = modelProducer,
            chartMode = ChartMode.MONTH,
            hasData = true,
            onModeChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingBarChartWeekPreview() {
    val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    val expenses = listOf(
        Expense(1, 1, 450.0, monday.atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(2, 1, 120.0, monday.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(3, 2, 280.0, monday.plusDays(2).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(4, 2, 350.0, monday.plusDays(3).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
        Expense(5, 1, 90.0, monday.plusDays(5).atStartOfDay().atOffset(ZoneOffset.UTC), null, null, Recurrence.NEVER),
    )

    val today = LocalDate.now()
    val (values, labels) = buildWeekData(expenses, today)

    val modelProducer = remember {
        CartesianChartModelProducer().also { producer ->
            runBlocking {
                producer.runTransaction {
                    columnSeries { series(values) }
                    extras { it[labelListKey] = labels }
                }
            }
        }
    }

    SplurgeTheme {
        SpendingBarChartContent(
            modelProducer = modelProducer,
            chartMode = ChartMode.WEEK,
            hasData = true,
            onModeChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SpendingBarChartEmptyPreview() {
    SplurgeTheme {
        SpendingBarChart(expenses = emptyList())
    }
}