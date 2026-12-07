package net.ubikapps.mediascreensaver.ui.compose

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackProgressBarTest {

    @Test
    fun formatTime_zeroMillis_returnsZeroTime() {
        val result = formatTime(0L)
        assertEquals("00:00", result)
    }

    @Test
    fun formatTime_underOneSecond_returnsZeroTime() {
        val result = formatTime(999L)
        assertEquals("00:00", result)
    }

    @Test
    fun formatTime_exactSeconds_returnsFormattedTime() {
        val result = formatTime(5000L)
        assertEquals("00:05", result)
    }

    @Test
    fun formatTime_minutesAndSeconds_returnsFormattedTime() {
        val result = formatTime(65000L)
        assertEquals("01:05", result)
    }

    @Test
    fun formatTime_exactMinutes_returnsFormattedTime() {
        val result = formatTime(180000L) // 3 minutes
        assertEquals("03:00", result)
    }

    @Test
    fun formatTime_negativeMillis_returnsZeroTime() {
        val result = formatTime(-5000L)
        assertEquals("00:00", result)
    }

    @Test
    fun formatTime_justUnderOneHour_returnsMinutesAndSeconds() {
        val result = formatTime(3_599_000L) // 59 minutes and 59 seconds
        assertEquals("59:59", result)
    }

    @Test
    fun formatTime_oneHourAndMinutes_returnsHoursMinutesAndSeconds() {
        val result = formatTime(3_661_000L) // 1 hour, 1 minute, and 1 second
        assertEquals("01:01:01", result)
    }

    @Test
    fun formatTime_multipleHours_returnsHoursMinutesAndSeconds() {
        val result = formatTime(7_510_000L) // 2 hours, 5 minutes, and 10 seconds
        assertEquals("02:05:10", result)
    }
}
