package com.example.diary.data

enum class EntryFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    ANSWERED("Answered"),
    ARCHIVED("Archived")
}

object PrayerUiFilter {
    fun computeStats(entries: List<PrayerEntry>): DiaryStats = DiaryStats(
        totalCount = entries.size,
        activeCount = entries.count { it.status == PrayerStatus.ACTIVE },
        answeredCount = entries.count { it.status == PrayerStatus.ANSWERED },
        archivedCount = entries.count { it.status == PrayerStatus.ARCHIVED }
    )

    fun filterEntries(
        entries: List<PrayerEntry>,
        statusFilter: EntryFilter,
        categoryFilter: PrayerCategory?,
        query: String
    ): List<PrayerEntry> {
        val trimmedQuery = query.trim()
        return entries
            .asSequence()
            .filter { entry ->
                when (statusFilter) {
                    EntryFilter.ALL -> entry.status != PrayerStatus.ARCHIVED
                    EntryFilter.ACTIVE -> entry.status == PrayerStatus.ACTIVE
                    EntryFilter.ANSWERED -> entry.status == PrayerStatus.ANSWERED
                    EntryFilter.ARCHIVED -> entry.status == PrayerStatus.ARCHIVED
                }
            }
            .filter { entry ->
                categoryFilter == null || entry.category == categoryFilter
            }
            .filter { entry ->
                if (trimmedQuery.isEmpty()) {
                    true
                } else {
                    entry.title.contains(trimmedQuery, ignoreCase = true) ||
                        entry.body.contains(trimmedQuery, ignoreCase = true) ||
                        entry.category.label.contains(trimmedQuery, ignoreCase = true) ||
                        entry.updates.any { it.note.contains(trimmedQuery, ignoreCase = true) }
                }
            }
            .sortedByDescending { it.createdAtMillis }
            .toList()
    }
}
