package com.siam.siamo.presentation.chat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class ChatFormattersTest {

    @Test
    fun remainingTimeComputesHoursAndMinutesAccurately() {
        val now = Instant.parse("2026-12-26T12:00:00Z").toEpochMilli()
        val expiresInTwoHoursThirty = now + (2 * 60 + 30) * 60_000L
        assertEquals(2L to 30L, ChatFormatters.remainingTime(expiresInTwoHoursThirty, now))
        assertNull(ChatFormatters.remainingTime(now, now))
        assertNull(ChatFormatters.remainingTime(now - 5_000L, now))
    }

    @Test
    fun formatUtcClockRendersUtcTime() {
        val instant = Instant.parse("2026-12-26T09:05:00Z").toEpochMilli()
        assertEquals("09:05 UTC", ChatFormatters.formatUtcClock(instant))
    }

    @Test
    fun formatFileSizeAndDuration() {
        assertEquals("0 B", ChatFormatters.formatFileSize(0L))
        assertEquals("512 B", ChatFormatters.formatFileSize(512L))
        assertEquals("2 KB", ChatFormatters.formatFileSize(2048L))
        assertEquals("1:05", ChatFormatters.formatDuration(65_000L))
    }
}
