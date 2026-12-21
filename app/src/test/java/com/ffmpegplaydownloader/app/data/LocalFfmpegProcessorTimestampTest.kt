package com.ffmpegplaydownloader.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalFfmpegProcessorTimestampTest {

    @Test
    fun parseTimestampToSeconds_handlesBlankAndValidFormats() {
        assertNull(LocalFfmpegProcessor.parseTimestampToSeconds(""))
        assertNull(LocalFfmpegProcessor.parseTimestampToSeconds("   "))
        assertEquals(45.0, LocalFfmpegProcessor.parseTimestampToSeconds("45")!!, 0.0001)
        assertEquals(90.0, LocalFfmpegProcessor.parseTimestampToSeconds("1:30")!!, 0.0001)
        assertEquals(3723.5, LocalFfmpegProcessor.parseTimestampToSeconds("01:02:03.5")!!, 0.0001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseTimestampToSeconds_rejectsTooManySegments() {
        LocalFfmpegProcessor.parseTimestampToSeconds("1:2:3:4")
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseTimestampToSeconds_rejectsNonNumeric() {
        LocalFfmpegProcessor.parseTimestampToSeconds("abc")
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseTimestampToSeconds_rejectsNegativeValue() {
        LocalFfmpegProcessor.parseTimestampToSeconds("-5")
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseTimestampToSeconds_rejectsSecondsOver59InMmSs() {
        LocalFfmpegProcessor.parseTimestampToSeconds("1:60")
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseTimestampToSeconds_rejectsMinutesOver59InHhMmSs() {
        LocalFfmpegProcessor.parseTimestampToSeconds("1:60:00")
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseTimestampToSeconds_rejectsSecondsOver59InHhMmSs() {
        LocalFfmpegProcessor.parseTimestampToSeconds("1:00:60")
    }
}
