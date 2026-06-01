package com.example.todohabittracker.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query(
        """
        SELECT * FROM todo_items
        WHERE dateEpochDay = :dateEpochDay
        ORDER BY id DESC
        """,
    )
    fun observeByDate(dateEpochDay: Long): Flow<List<TodoEntity>>

    @Insert
    suspend fun insert(entity: TodoEntity): Long

    @Update
    suspend fun update(entity: TodoEntity)

    @Delete
    suspend fun delete(entity: TodoEntity)

    @Query(
        """
        SELECT
          dateEpochDay AS dateEpochDay,
          SUM(CASE WHEN isDone THEN 1 ELSE 0 END) AS doneCount,
          COUNT(*) AS totalCount
        FROM todo_items
        WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay
        GROUP BY dateEpochDay
        """,
    )
    fun observeDailySummary(
        startEpochDay: Long,
        endEpochDay: Long,
    ): Flow<List<DailySummaryRow>>
}

data class DailySummaryRow(
    val dateEpochDay: Long,
    val doneCount: Int,
    val totalCount: Int,
)

