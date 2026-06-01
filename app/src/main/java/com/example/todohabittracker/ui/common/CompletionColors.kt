package com.example.todohabittracker.ui.common

import androidx.compose.ui.graphics.Color

object CompletionColors {
    val None = Color.White
    val VeryLight = Color(0xFFE8F5E9)
    val Light = Color(0xFFC8E6C9)
    val Medium = Color(0xFF81C784)
    val Dark = Color(0xFF43A047)
    val Darkest = Color(0xFF1B5E20)

    fun colorForRate(ratePercent: Int): Color =
        when {
            ratePercent <= 0 -> None
            ratePercent in 1..25 -> VeryLight
            ratePercent in 26..50 -> Light
            ratePercent in 51..75 -> Medium
            ratePercent in 76..99 -> Dark
            else -> Darkest
        }
}

