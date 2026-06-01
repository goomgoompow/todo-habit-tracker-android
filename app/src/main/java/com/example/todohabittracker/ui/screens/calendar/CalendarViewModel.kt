package com.example.todohabittracker.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todohabittracker.data.model.DailyCompletion
import com.example.todohabittracker.data.repo.TodoRepository
import com.example.todohabittracker.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val yearMonth: YearMonth,
    val completionsByDay: Map<Long, DailyCompletion> = emptyMap(),
) {
    fun completionRatePercent(epochDay: Long): Int = completionsByDay[epochDay]?.completionRatePercent ?: 0
}

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val repo: TodoRepository,
) : ViewModel() {
    private val yearMonthFlow = MutableStateFlow(run {
        val today = LocalDate.fromEpochDays(DateUtils.todayEpochDay().toInt())
        YearMonth.of(today.year, today.monthNumber)
    })

    val uiState: StateFlow<CalendarUiState> =
        yearMonthFlow.flatMapLatest { ym ->
            val start = ym.atDay(1)
            val end = ym.atEndOfMonth()
            val startEpoch = start.toEpochDay()
            val endEpoch = end.toEpochDay()
            repo.observeDailyCompletion(startEpoch, endEpoch).map { completions ->
                CalendarUiState(
                    yearMonth = ym,
                    completionsByDay = completions,
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CalendarUiState(yearMonthFlow.value),
        )

    fun prevMonth() {
        yearMonthFlow.value = yearMonthFlow.value.minusMonths(1)
    }

    fun nextMonth() {
        yearMonthFlow.value = yearMonthFlow.value.plusMonths(1)
    }
}
