package com.example.todohabittracker.data.repo

import com.example.todohabittracker.data.db.DailySummaryRow
import com.example.todohabittracker.data.db.TodoDao
import com.example.todohabittracker.data.db.TodoEntity
import com.example.todohabittracker.data.model.DailyCompletion
import com.example.todohabittracker.data.model.TodoItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoRepository(
    private val dao: TodoDao,
) {
    fun observeTodosByDate(dateEpochDay: Long): Flow<List<TodoItem>> =
        dao.observeByDate(dateEpochDay).map { list ->
            list.map { it.toModel() }
        }

    suspend fun addTodo(dateEpochDay: Long, title: String) {
        dao.insert(
            TodoEntity(
                dateEpochDay = dateEpochDay,
                title = title.trim(),
                isDone = false,
            ),
        )
    }

    suspend fun updateTitle(id: Long, dateEpochDay: Long, title: String, isDone: Boolean) {
        dao.update(
            TodoEntity(
                id = id,
                dateEpochDay = dateEpochDay,
                title = title.trim(),
                isDone = isDone,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun toggleDone(item: TodoItem) {
        dao.update(
            TodoEntity(
                id = item.id,
                dateEpochDay = item.dateEpochDay,
                title = item.title,
                isDone = !item.isDone,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun delete(item: TodoItem) {
        dao.delete(
            TodoEntity(
                id = item.id,
                dateEpochDay = item.dateEpochDay,
                title = item.title,
                isDone = item.isDone,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    fun observeDailyCompletion(startEpochDay: Long, endEpochDay: Long): Flow<Map<Long, DailyCompletion>> =
        dao.observeDailySummary(startEpochDay, endEpochDay).map { rows: List<DailySummaryRow> ->
            rows.associate { row ->
                row.dateEpochDay to DailyCompletion(
                    dateEpochDay = row.dateEpochDay,
                    doneCount = row.doneCount,
                    totalCount = row.totalCount,
                )
            }
        }

    private fun TodoEntity.toModel(): TodoItem =
        TodoItem(
            id = id,
            dateEpochDay = dateEpochDay,
            title = title,
            isDone = isDone,
        )
}

