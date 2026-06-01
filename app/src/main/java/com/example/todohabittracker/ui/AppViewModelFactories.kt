package com.example.todohabittracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.todohabittracker.data.repo.TodoRepository
import com.example.todohabittracker.ui.screens.calendar.CalendarViewModel
import com.example.todohabittracker.ui.screens.stats.StatsViewModel
import com.example.todohabittracker.ui.screens.today.TodosByDateViewModel

object AppViewModelFactories {
    fun todosByDate(repo: TodoRepository, dateEpochDay: Long): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(TodosByDateViewModel::class.java)) {
                    return TodosByDateViewModel(repo, dateEpochDay) as T
                }
                throw IllegalArgumentException("Unknown ViewModel: $modelClass")
            }
        }

    fun stats(repo: TodoRepository): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(StatsViewModel::class.java)) {
                    return StatsViewModel(repo) as T
                }
                throw IllegalArgumentException("Unknown ViewModel: $modelClass")
            }
        }

    fun calendar(repo: TodoRepository): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
                    return CalendarViewModel(repo) as T
                }
                throw IllegalArgumentException("Unknown ViewModel: $modelClass")
            }
        }
}

