package com.example.todohabittracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todo_items")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val title: String,
    val isDone: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

