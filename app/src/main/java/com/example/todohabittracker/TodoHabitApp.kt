package com.example.todohabittracker

import android.app.Application
import androidx.room.Room
import com.example.todohabittracker.data.db.AppDatabase
import com.example.todohabittracker.data.repo.TodoRepository

class TodoHabitApp : Application() {
    lateinit var database: AppDatabase
        private set

    lateinit var repository: TodoRepository
        private set

    override fun onCreate() {
        super.onCreate()

        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "todo_habit_tracker.db",
        ).build()

        repository = TodoRepository(database.todoDao())
    }
}

