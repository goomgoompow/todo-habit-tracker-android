package com.example.todohabittracker.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todohabittracker.data.repo.TodoRepository
import com.example.todohabittracker.ui.AppViewModelFactories
import com.example.todohabittracker.ui.common.CompletionColors
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    repository: TodoRepository,
    onOpenDate: (Long) -> Unit,
    contentPadding: PaddingValues,
) {
    val vm: StatsViewModel = viewModel(factory = AppViewModelFactories.stats(repository))
    val ui by vm.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("성과") })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + contentPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + contentPadding.calculateBottomPadding(),
                ),
        ) {
            RangeSelector(
                selected = ui.range,
                onSelected = vm::setRange,
            )
            Spacer(Modifier.size(8.dp))
            StatsSummaryRow(
                avgRatePercent = ui.averageCompletionRatePercent,
                done = ui.totalDoneCount,
                total = ui.totalTodoCount,
                perfectDays = ui.perfectDaysCount,
            )
            Spacer(Modifier.size(12.dp))
            ContributionGrid(
                startEpochDay = ui.startEpochDay,
                endEpochDay = ui.endEpochDay,
                completionRate = { epochDay -> ui.completionRatePercent(epochDay) },
                onClickDay = onOpenDate,
            )
            Spacer(Modifier.size(12.dp))
            Text(
                text = "${LocalDate.fromEpochDays(ui.startEpochDay.toInt())} ~ ${LocalDate.fromEpochDays(ui.endEpochDay.toInt())}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatsSummaryRow(
    avgRatePercent: Int,
    done: Int,
    total: Int,
    perfectDays: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        text = "평균 완료율 ${avgRatePercent}% · 완료 $done/$total · 100% ${perfectDays}일",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
    )
}

@Composable
private fun RangeSelector(
    selected: StatsRange,
    onSelected: (StatsRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatsRange.entries.forEach { r ->
            FilterChip(
                selected = r == selected,
                onClick = { onSelected(r) },
                label = { Text(r.label) },
            )
        }
    }
}

@Composable
private fun ContributionGrid(
    startEpochDay: Long,
    endEpochDay: Long,
    completionRate: (Long) -> Int,
    onClickDay: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val startDate = LocalDate.fromEpochDays(startEpochDay.toInt())
    val endDate = LocalDate.fromEpochDays(endEpochDay.toInt())

    val alignedStart = startDate.minusDays(daysBeforeMonday(startDate.dayOfWeek))
    val alignedEnd = endDate.plusDays(6 - daysBeforeMonday(endDate.dayOfWeek))

    val weeks = buildList {
        var cursor = alignedStart
        while (cursor <= alignedEnd) {
            add(cursor)
            cursor = cursor.plusDays(7)
        }
    }

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        weeks.forEach { weekStart ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0..6) {
                    val day = weekStart.plusDays(row)
                    val epoch = day.toEpochDays().toLong()
                    val inRange = epoch in startEpochDay..endEpochDay
                    val color = if (!inRange) Color.Transparent else CompletionColors.colorForRate(completionRate(epoch))
                    DayBlock(
                        color = color,
                        enabled = inRange,
                        onClick = { onClickDay(epoch) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DayBlock(
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val base = modifier
        .size(16.dp)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
        .background(color)
    if (enabled) {
        Spacer(base.clickable(onClick = onClick))
    } else {
        Spacer(base)
    }
}

private fun daysBeforeMonday(dayOfWeek: DayOfWeek): Int =
    when (dayOfWeek) {
        DayOfWeek.MONDAY -> 0
        DayOfWeek.TUESDAY -> 1
        DayOfWeek.WEDNESDAY -> 2
        DayOfWeek.THURSDAY -> 3
        DayOfWeek.FRIDAY -> 4
        DayOfWeek.SATURDAY -> 5
        DayOfWeek.SUNDAY -> 6
    }

private fun LocalDate.plusDays(days: Int): LocalDate =
    LocalDate.fromEpochDays(this.toEpochDays() + days)

private fun LocalDate.minusDays(days: Int): LocalDate =
    LocalDate.fromEpochDays(this.toEpochDays() - days)
