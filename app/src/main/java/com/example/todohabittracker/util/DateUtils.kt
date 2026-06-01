package com.example.todohabittracker.util

import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

object DateUtils {
    fun todayEpochDay(timeZone: TimeZone = TimeZone.currentSystemDefault()): Long {
        val today = Clock.System.now().toLocalDateTime(timeZone).date
        return today.toEpochDays().toLong()
    }

    fun formatEpochDay(epochDay: Long): String =
        LocalDate.fromEpochDays(epochDay.toInt()).toString() // yyyy-mm-dd

    fun rangeStartEpochDay(endEpochDay: Long, days: Int): Long {
        val end = LocalDate.fromEpochDays(endEpochDay.toInt())
        val start = end.minus(days - 1, DateTimeUnit.DAY)
        return start.toEpochDays().toLong()
    }

    fun epochDayToStartMillis(
        epochDay: Long,
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): Long {
        val date = LocalDate.fromEpochDays(epochDay.toInt())
        return date.atStartOfDayIn(timeZone).toEpochMilliseconds()
    }

    fun epochDayFromMillis(
        millis: Long,
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): Long {
        val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(timeZone).date
        return date.toEpochDays().toLong()
    }
}
