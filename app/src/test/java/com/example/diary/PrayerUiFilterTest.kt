package com.example.diary

import com.example.diary.data.EntryFilter
import com.example.diary.data.EntryUpdate
import com.example.diary.data.PrayerCategory
import com.example.diary.data.PrayerEntry
import com.example.diary.data.PrayerStatus
import com.example.diary.data.PrayerUiFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class PrayerUiFilterTest {

    private val sampleEntries = listOf(
        PrayerEntry(
            id = 1L,
            title = "Morning gratitude",
            body = "Thankful for rest and clarity.",
            category = PrayerCategory.GRATITUDE,
            status = PrayerStatus.ACTIVE,
            createdAtMillis = 1_000L
        ),
        PrayerEntry(
            id = 2L,
            title = "Family travel",
            body = "Safe flight home.",
            category = PrayerCategory.FAMILY,
            status = PrayerStatus.ANSWERED,
            createdAtMillis = 2_000L,
            answeredAtMillis = 2_500L,
            updates = listOf(
                EntryUpdate(id = 10L, entryId = 2L, note = "Landed safely!", createdAtMillis = 2_500L)
            )
        ),
        PrayerEntry(
            id = 3L,
            title = "Old archived note",
            body = "Completed season.",
            category = PrayerCategory.PERSONAL,
            status = PrayerStatus.ARCHIVED,
            createdAtMillis = 500L
        )
    )

    @Test
    fun computeStats_countsEachStatusCorrectly() {
        val stats = PrayerUiFilter.computeStats(sampleEntries)
        assertEquals(3, stats.totalCount)
        assertEquals(1, stats.activeCount)
        assertEquals(1, stats.answeredCount)
        assertEquals(1, stats.archivedCount)
    }

    @Test
    fun filterEntries_allExcludesArchivedByDefault() {
        val result = PrayerUiFilter.filterEntries(
            entries = sampleEntries,
            statusFilter = EntryFilter.ALL,
            categoryFilter = null,
            query = ""
        )
        assertEquals(listOf(2L, 1L), result.map { it.id })
    }

    @Test
    fun filterEntries_matchesFollowUpNoteText() {
        val result = PrayerUiFilter.filterEntries(
            entries = sampleEntries,
            statusFilter = EntryFilter.ALL,
            categoryFilter = null,
            query = "Landed safely"
        )
        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun filterEntries_filtersByCategoryAndArchivedStatus() {
        val result = PrayerUiFilter.filterEntries(
            entries = sampleEntries,
            statusFilter = EntryFilter.ARCHIVED,
            categoryFilter = PrayerCategory.PERSONAL,
            query = ""
        )
        assertEquals(listOf(3L), result.map { it.id })
    }
}
