package com.example.todohabittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.todohabittracker.ui.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as TodoHabitApp

        setContent {
            MaterialTheme {
                Surface {
                    AppRoot(repository = app.repository)
                }
            }
        }
    }
}

