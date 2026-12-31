package com.example.diary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.example.diary.data.SqlitePrayerRepository
import com.example.diary.ui.DiaryApp
import com.example.diary.ui.theme.DiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repository = remember { SqlitePrayerRepository(applicationContext) }
            DiaryTheme {
                DiaryApp(repository = repository)
            }
        }
    }
}
