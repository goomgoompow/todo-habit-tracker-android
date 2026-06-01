package com.example.todohabittracker.data.model

data class TodoItem(
    val id: Long,
    val dateEpochDay: Long,
    val title: String,
    val isDone: Boolean,
)

data class DailyCompletion(
    val dateEpochDay: Long,
    val doneCount: Int,
    val totalCount: Int,
) {
    val completionRatePercent: Int
        get() = if (totalCount <= 0) 0 else ((doneCount * 100.0) / totalCount).toInt()
}

