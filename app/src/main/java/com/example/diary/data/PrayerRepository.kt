package com.example.diary.data

import kotlinx.coroutines.flow.StateFlow

interface PrayerRepository {
    val entries: StateFlow<List<PrayerEntry>>

    fun addEntry(
        title: String,
        body: String,
        category: PrayerCategory
    ): Long

    fun updateEntry(
        id: Long,
        title: String,
        body: String,
        category: PrayerCategory
    )

    fun updateStatus(id: Long, newStatus: PrayerStatus)

    fun deleteEntry(id: Long)

    fun addFollowUpNote(entryId: Long, note: String)

    fun deleteFollowUpNote(noteId: Long)
}
