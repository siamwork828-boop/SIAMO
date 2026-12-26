package com.siam.siamo.presentation.chat

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Pure-Kotlin formatting helpers for UTC timestamps and 24-hour expiry windows.
 */
object ChatFormatters {

    private val utcTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm 'UTC'").withZone(ZoneOffset.UTC)

    fun formatUtcClock(utcMillis: Long): String =
        utcTimeFormatter.format(Instant.ofEpochMilli(utcMillis))

    /**
     * Returns remaining `(hours, minutes)` before [expiresAtUtcMillis], or `null` when expired.
     */
    fun remainingTime(expiresAtUtcMillis: Long, nowUtcMillis: Long): Pair<Long, Long>? {
        val diffMillis = expiresAtUtcMillis - nowUtcMillis
        if (diffMillis <= 0L) return null
        val totalMinutes = (diffMillis + 59_999L) / 60_000L
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return hours to minutes
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
            else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
        }
    }

    fun formatDuration(durationMillis: Long): String {
        val totalSeconds = (durationMillis / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return String.format("%d:%02d", minutes, seconds)
    }
}
