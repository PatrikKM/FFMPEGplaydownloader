package com.ffmpegplaydownloader.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CookiesRepositoryParserTest {

    @Test
    fun parseValidCookiesWithHeaderAndHttpOnlyAndFloatExpiry() {
        val raw = listOf(
            "# Netscape HTTP Cookie File",
            "# Comment line",
            ".youtube.com\tTRUE\t/\tTRUE\t1893456000\tSID\tabc123",
            "#HttpOnly_.youtube.com\tTRUE\t/\tTRUE\t1893456000.5\tHSID\txyz789",
            "bad-line-with-wrong-columns"
        ).joinToString("\n")

        val result = CookiesRepository.parseAndValidateNetscapeCookies(raw)

        assertTrue(result.isSuccess)
        val parsed = result.getOrThrow()
        assertEquals(2, parsed.entryCount)
        assertTrue(parsed.contentToWrite.startsWith("# Netscape HTTP Cookie File\n"))
        assertTrue(parsed.contentToWrite.contains("#HttpOnly_.youtube.com\tTRUE\t/\tTRUE\t1893456000.5\tHSID\txyz789"))
    }

    @Test
    fun parseValidCookiesWithoutHeader_prependsNetscapeHeader() {
        val raw = ".youtube.com\tTRUE\t/\tFALSE\t1893456000\tPREF\tf1=50000000"

        val result = CookiesRepository.parseAndValidateNetscapeCookies(raw)

        assertTrue(result.isSuccess)
        val parsed = result.getOrThrow()
        assertEquals(1, parsed.entryCount)
        assertTrue(parsed.contentToWrite.startsWith("# Netscape HTTP Cookie File\n"))
        assertTrue(parsed.contentToWrite.contains(raw))
    }

    @Test
    fun parseInvalidCookies_failsForEmptyWrongColumnsFlagsAndExpiry() {
        assertTrue(CookiesRepository.parseAndValidateNetscapeCookies("").isFailure)
        assertTrue(
            CookiesRepository.parseAndValidateNetscapeCookies(
                "# Netscape HTTP Cookie File\n# only comments"
            ).isFailure
        )
        assertTrue(
            CookiesRepository.parseAndValidateNetscapeCookies(
                ".youtube.com\tTRUE\t/\tTRUE\t1893456000\tSID"
            ).isFailure
        )
        assertTrue(
            CookiesRepository.parseAndValidateNetscapeCookies(
                ".youtube.com\tMAYBE\t/\tTRUE\t1893456000\tSID\tvalue"
            ).isFailure
        )
        assertTrue(
            CookiesRepository.parseAndValidateNetscapeCookies(
                ".youtube.com\tTRUE\t/\tTRUE\tnotanumber\tSID\tvalue"
            ).isFailure
        )
    }
}
