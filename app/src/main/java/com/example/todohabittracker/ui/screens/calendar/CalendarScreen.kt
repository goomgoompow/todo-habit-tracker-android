package com.example.todohabittracker.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todohabittracker.data.repo.TodoRepository
import com.example.todohabittracker.ui.AppViewModelFactories
import com.example.todohabittracker.ui.common.CompletionColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    repository: TodoRepository,
    onOpenDate: (Long) -> Unit,
    contentPadding: PaddingValues,
) {
    val vm: CalendarViewModel = viewModel(factory = AppViewModelFactories.calendar(repository))
    val ui by vm.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("캘린더") }) },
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
            MonthHeader(
                yearMonth = ui.yearMonth,
                onPrev = vm::prevMonth,
                onNext = vm::nextMonth,
            )
            Spacer(Modifier.height(8.dp))
            WeekHeader()
            Spacer(Modifier.height(6.dp))
            MonthGrid(
                yearMonth = ui.yearMonth,
                completionRate = { epochDay -> ui.completionRatePercent(epochDay) },
                onClickDay = onOpenDate,
            )
        }
    }
}

@Composable
private fun MonthHeader(
    yearMonth: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrev) {
            Icon(imageVector = Icons.Filled.ChevronLeft, contentDescription = "이전 달")
        }
        Text(
            text = "${yearMonth.year}-${yearMonth.monthValue.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.titleMedium,
        )
        IconButton(onClick = onNext) {
            Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "다음 달")
        }
    }
}

@Composable
private fun WeekHeader(modifier: Modifier = Modifier) {
    val labels = listOf("일", "월", "화", "수", "목", "금", "토")
    Row(modifier = modifier.fillMaxWidth()) {
        labels.forEach { label ->
            Text(
                modifier = Modifier.weight(1f),
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MonthGrid(
    yearMonth: YearMonth,
    completionRate: (Long) -> Int,
    onClickDay: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val first = yearMonth.atDay(1)
    val last = yearMonth.atEndOfMonth()
    val leadingBlanks = blanksBeforeSunday(first.dayOfWeek)

    val cells: List<CalendarCell> = buildList {
        repeat(leadingBlanks) { add(CalendarCell.Empty) }
        var cursor = first
        while (!cursor.isAfter(last)) {
            add(CalendarCell.Day(cursor))
            cursor = cursor.plusDays(1)
        }
    }

    LazyVerticalGrid(
        modifier = modifier.fillMaxWidth(),
        columns = GridCells.Fixed(7),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        itemsIndexed(cells, key = { index, _ -> index }) { _, cell ->
            when (cell) {
                CalendarCell.Empty -> DayCell(
                    label = "",
                    color = Color.Transparent,
                    enabled = false,
                    onClick = {},
                )
                is CalendarCell.Day -> {
                    val epoch = cell.date.toEpochDay()
                    val rate = completionRate(epoch)
                    val color = CompletionColors.colorForRate(rate)
                    DayCell(
                        label = cell.date.dayOfMonth.toString(),
                        color = color,
                        enabled = true,
                        onClick = { onClickDay(epoch) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    label: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val base = modifier
        .height(44.dp)
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
        .background(color)
        .padding(6.dp)

    Box(
        modifier = if (enabled) base.clickable(onClick = onClick) else base,
        contentAlignment = Alignment.TopStart,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

private sealed class CalendarCell {
    data object Empty : CalendarCell()
    data class Day(val date: LocalDate) : CalendarCell()
}

private fun blanksBeforeSunday(dayOfWeek: DayOfWeek): Int =
    when (dayOfWeek) {
        DayOfWeek.SUNDAY -> 0
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
    }
