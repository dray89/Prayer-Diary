package com.example.diary.data

enum class PrayerStatus(val storageValue: String, val label: String) {
    ACTIVE("active", "Active"),
    ANSWERED("answered", "Answered"),
    ARCHIVED("archived", "Archived");

    companion object {
        fun fromStorage(value: String): PrayerStatus =
            entries.firstOrNull { it.storageValue == value } ?: ACTIVE
    }
}

enum class PrayerCategory(val label: String) {
    GRATITUDE("Gratitude"),
    FAMILY("Family"),
    GUIDANCE("Guidance"),
    PERSONAL("Personal"),
    FRIENDS("Friends"),
    OTHER("Other");

    companion object {
        fun fromLabel(label: String): PrayerCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: PERSONAL
    }
}

data class EntryUpdate(
    val id: Long = 0L,
    val entryId: Long,
    val note: String,
    val createdAtMillis: Long
)

data class PrayerEntry(
    val id: Long = 0L,
    val title: String,
    val body: String,
    val category: PrayerCategory = PrayerCategory.PERSONAL,
    val status: PrayerStatus = PrayerStatus.ACTIVE,
    val createdAtMillis: Long,
    val answeredAtMillis: Long? = null,
    val updates: List<EntryUpdate> = emptyList()
)

data class DiaryStats(
    val totalCount: Int,
    val activeCount: Int,
    val answeredCount: Int,
    val archivedCount: Int
)
