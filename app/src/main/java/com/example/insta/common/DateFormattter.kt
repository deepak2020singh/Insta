package com.example.insta.common



import android.text.format.DateUtils
import com.google.firebase.Timestamp
import java.util.Date

object DateFormatter {
    fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) return "Unknown time"
        val date: Date = timestamp.toDate()
        return DateUtils.getRelativeTimeSpanString(
            date.time,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE
        ).toString()
    }
}