package com.example.diary.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatters {
    fun formatShortDate(millis: Long): String =
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))

    fun formatDateTime(millis: Long): String =
        SimpleDateFormat("MMM d, yyyy '·' h:mm a", Locale.getDefault()).format(Date(millis))

    fun formatDayHeader(millis: Long): String =
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(millis))
}
