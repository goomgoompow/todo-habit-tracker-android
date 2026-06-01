package com.example.todohabittracker.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todohabittracker.data.model.DailyCompletion
import com.example.todohabittracker.data.repo.TodoRepository
import com.example.todohabittracker.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class StatsRange(val label: String, val days: Int) {
    WEEK("1주", 7),
    MONTH("1개월", 30),
    QUARTER("1분기", 90),
    YEAR("1년", 365),
}

data class StatsUiState(
    val endEpochDay: Long,
    val startEpochDay: Long,
    val range: StatsRange,
    val completionsByDay: Map<Long, DailyCompletion> = emptyMap(),
) {
    fun completionRatePercent(epochDay: Long): Int = completionsByDay[epochDay]?.completionRatePercent ?: 0

    // Average completion rate across days that have at least 1 todo (i.e., totalCount > 0).
    // If there are no such days in the range, this returns 0.
    val averageCompletionRatePercent: Int
        get() {
            val daysWithTodos = completionsByDay.values.filter { it.totalCount > 0 }
            if (daysWithTodos.isEmpty()) return 0
            val avg = daysWithTodos.map { it.completionRatePercent }.average()
            return avg.toInt()
        }

    val totalDoneCount: Int
        get() = completionsByDay.values.sumOf { it.doneCount }

    val totalTodoCount: Int
        get() = completionsByDay.values.sumOf { it.totalCount }

    val perfectDaysCount: Int
        get() = completionsByDay.values.count { it.totalCount > 0 && it.completionRatePercent == 100 }
}

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val repo: TodoRepository,
) : ViewModel() {
    private val rangeFlow = MutableStateFlow(StatsRange.MONTH)
    private val endEpochDayFlow = MutableStateFlow(DateUtils.todayEpochDay())

    val uiState: StateFlow<StatsUiState> =
        combine(rangeFlow, endEpochDayFlow) { range, end ->
            val start = DateUtils.rangeStartEpochDay(end, range.days)
            Triple(range, start, end)
        }.flatMapLatest { (range, start, end) ->
            repo.observeDailyCompletion(start, end).map { completions ->
                StatsUiState(
                    endEpochDay = end,
                    startEpochDay = start,
                    range = range,
                    completionsByDay = completions,
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = run {
                val end = endEpochDayFlow.value
                val range = rangeFlow.value
                val start = DateUtils.rangeStartEpochDay(end, range.days)
                StatsUiState(endEpochDay = end, startEpochDay = start, range = range)
            },
        )

    fun setRange(range: StatsRange) {
        rangeFlow.value = range
    }

    fun setEndDate(epochDay: Long) {
        endEpochDayFlow.value = epochDay
    }
}
