package com.example.todohabittracker.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todohabittracker.data.model.TodoItem
import com.example.todohabittracker.data.repo.TodoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodosByDateUiState(
    val dateEpochDay: Long,
    val todos: List<TodoItem> = emptyList(),
    val completionRatePercent: Int = 0,
)

class TodosByDateViewModel(
    private val repo: TodoRepository,
    private val dateEpochDay: Long,
) : ViewModel() {

    val uiState: StateFlow<TodosByDateUiState> =
        repo.observeTodosByDate(dateEpochDay)
            .map { todos ->
                val total = todos.size
                val done = todos.count { it.isDone }
                val rate = if (total == 0) 0 else ((done * 100.0) / total).toInt()
                TodosByDateUiState(
                    dateEpochDay = dateEpochDay,
                    todos = todos,
                    completionRatePercent = rate,
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = TodosByDateUiState(dateEpochDay = dateEpochDay),
            )

    fun add(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repo.addTodo(dateEpochDay = dateEpochDay, title = trimmed)
        }
    }

    fun toggle(item: TodoItem) {
        viewModelScope.launch {
            repo.toggleDone(item)
        }
    }

    fun updateTitle(item: TodoItem, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repo.updateTitle(
                id = item.id,
                dateEpochDay = item.dateEpochDay,
                title = trimmed,
                isDone = item.isDone,
            )
        }
    }

    fun delete(item: TodoItem) {
        viewModelScope.launch {
            repo.delete(item)
        }
    }
}

