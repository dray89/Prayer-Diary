package com.example.diary.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.diary.data.PrayerRepository
import com.example.diary.ui.detail.DetailScreen
import com.example.diary.ui.editor.EditorScreen
import com.example.diary.ui.home.HomeScreen

private sealed interface DiaryRoute {
    data object Home : DiaryRoute
    data class Detail(val entryId: Long) : DiaryRoute
    data class Editor(val entryId: Long?) : DiaryRoute
}

@Composable
fun DiaryApp(repository: PrayerRepository) {
    val entries by repository.entries.collectAsState()
    var route by remember { mutableStateOf<DiaryRoute>(DiaryRoute.Home) }

    BackHandler(enabled = route !is DiaryRoute.Home) {
        route = when (val current = route) {
            is DiaryRoute.Editor -> {
                if (current.entryId != null) DiaryRoute.Detail(current.entryId) else DiaryRoute.Home
            }
            is DiaryRoute.Detail -> DiaryRoute.Home
            DiaryRoute.Home -> DiaryRoute.Home
        }
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "diary_navigation"
    ) { currentRoute ->
        when (currentRoute) {
            DiaryRoute.Home -> {
                HomeScreen(
                    entries = entries,
                    onEntryClick = { id -> route = DiaryRoute.Detail(id) },
                    onAddClick = { route = DiaryRoute.Editor(entryId = null) }
                )
            }

            is DiaryRoute.Detail -> {
                val entry = entries.firstOrNull { it.id == currentRoute.entryId }
                if (entry == null) {
                    HomeScreen(
                        entries = entries,
                        onEntryClick = { id -> route = DiaryRoute.Detail(id) },
                        onAddClick = { route = DiaryRoute.Editor(entryId = null) }
                    )
                } else {
                    DetailScreen(
                        entry = entry,
                        onBack = { route = DiaryRoute.Home },
                        onEdit = { route = DiaryRoute.Editor(entry.id) },
                        onStatusChange = { status -> repository.updateStatus(entry.id, status) },
                        onDelete = {
                            repository.deleteEntry(entry.id)
                            route = DiaryRoute.Home
                        },
                        onAddFollowUp = { note -> repository.addFollowUpNote(entry.id, note) },
                        onDeleteFollowUp = { noteId -> repository.deleteFollowUpNote(noteId) }
                    )
                }
            }

            is DiaryRoute.Editor -> {
                val existing = currentRoute.entryId?.let { id ->
                    entries.firstOrNull { it.id == id }
                }
                EditorScreen(
                    existingEntry = existing,
                    onBack = {
                        route = if (existing != null) {
                            DiaryRoute.Detail(existing.id)
                        } else {
                            DiaryRoute.Home
                        }
                    },
                    onSave = { title, body, category ->
                        if (existing == null) {
                            val newId = repository.addEntry(title, body, category)
                            route = if (newId != -1L) DiaryRoute.Detail(newId) else DiaryRoute.Home
                        } else {
                            repository.updateEntry(existing.id, title, body, category)
                            route = DiaryRoute.Detail(existing.id)
                        }
                    }
                )
            }
        }
    }
}
