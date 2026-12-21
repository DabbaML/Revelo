package com.example.revelo.util

import com.example.revelo.data.model.UserDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object FormatUtils {

    fun formatActiveSince(user: UserDto): String? {
        val epochSeconds = user.meta?.earliestPostAt
            ?: user.meta?.earliestCommentAt
            ?: user.createdUtc

        if (epochSeconds == null || epochSeconds <= 0) return null
        val date = Date(epochSeconds * 1000)
        val formatter = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        return "Active since ${formatter.format(date)}"
    }

    fun formatCount(count: Long?): String {
        if (count == null) return "0"
        val absCount = abs(count)
        val sign = if (count < 0) "-" else ""
        return when {
            absCount >= 1_000_000 -> String.format(Locale.US, "%s%.1fM", sign, absCount / 1_000_000.0)
            absCount >= 1_000 -> String.format(Locale.US, "%s%.1fk", sign, absCount / 1_000.0)
            else -> count.toString()
        }
    }

    fun formatCount(count: Int?): String = formatCount(count?.toLong())

    fun formatRelativeTime(createdUtc: Long?): String {
        if (createdUtc == null || createdUtc <= 0) return ""
        val nowSeconds = System.currentTimeMillis() / 1000
        val diffSeconds = nowSeconds - createdUtc

        if (diffSeconds < 0) return "just now"

        val diffMinutes = diffSeconds / 60
        val diffHours = diffMinutes / 60
        val diffDays = diffHours / 24
        val diffWeeks = diffDays / 7
        val diffMonths = diffDays / 30
        val diffYears = diffDays / 365

        return when {
            diffYears >= 1 -> "${diffYears}y ago"
            diffMonths >= 1 -> "${diffMonths}mo ago"
            diffWeeks >= 1 -> "${diffWeeks}w ago"
            diffDays >= 1 -> "${diffDays}d ago"
            diffHours >= 1 -> "${diffHours}h ago"
            diffMinutes >= 1 -> "${diffMinutes}m ago"
            else -> "just now"
        }
    }
}