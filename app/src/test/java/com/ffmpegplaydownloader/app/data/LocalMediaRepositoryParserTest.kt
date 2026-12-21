package com.ffmpegplaydownloader.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalMediaRepositoryParserTest {

    @Test
    fun parseM3uEntries_handlesBomMetadataCommentsAndBlankLines() {
        val raw = """
            |${'\uFEFF'}#EXTM3U
            |
            |#EXTINF:185,Kabát - Malá dáma
            |/storage/emulated/0/Music/Kabat/mala_dama.mp3
            |
            |# Random comment line
            |#EXTINF:-1,Live Radio Stream
            |https://example.com/stream.mp3
            |
            |#EXTINF:malformed-without-comma
            |relative/track.flac
            |
            |/storage/emulated/0/Movies/clip.mp4
        """.trimMargin()

        val entries = LocalMediaRepository.parseM3uEntries(raw)

        assertEquals(4, entries.size)
        assertEquals("/storage/emulated/0/Music/Kabat/mala_dama.mp3", entries[0].location)
        assertEquals("Kabát - Malá dáma", entries[0].title)
        assertEquals(185L, entries[0].durationSec)

        assertEquals("https://example.com/stream.mp3", entries[1].location)
        assertEquals("Live Radio Stream", entries[1].title)
        assertEquals(0L, entries[1].durationSec)

        assertEquals("relative/track.flac", entries[2].location)
        assertEquals("", entries[2].title)
        assertEquals(0L, entries[2].durationSec)

        assertEquals("/storage/emulated/0/Movies/clip.mp4", entries[3].location)
        assertEquals("", entries[3].title)
        assertEquals(0L, entries[3].durationSec)
    }

    @Test
    fun parsePlsEntries_handlesCaseInsensitiveKeysCommentsAndNegativeLengths() {
        val raw = """
            |[playlist]
            |; Generated playlist
            |
            |file1=/music/first.mp3
            |title1=First Song
            |length1=210
            |
            |File2=https://example.com/radio
            |Title2=Online Radio
            |Length2=-1
            |
            |NumberOfEntries=2
            |Version=2
        """.trimIndent()

        val entries = LocalMediaRepository.parsePlsEntries(raw)

        assertEquals(2, entries.size)
        assertEquals("/music/first.mp3", entries[0].location)
        assertEquals("First Song", entries[0].title)
        assertEquals(210L, entries[0].durationSec)

        assertEquals("https://example.com/radio", entries[1].location)
        assertEquals("Online Radio", entries[1].title)
        assertEquals(0L, entries[1].durationSec)
    }

    @Test
    fun compareNatural_ordersNumbersLeadingZerosAndCaseCorrectly() {
        assertTrue(LocalMediaRepository.compareNatural("Track 2.mp3", "Track 10.mp3") < 0)
        assertTrue(LocalMediaRepository.compareNatural("Track 10.mp3", "Track 2.mp3") > 0)
        assertTrue(LocalMediaRepository.compareNatural("01", "1") > 0)
        assertTrue(LocalMediaRepository.compareNatural("alpha", "Beta") < 0)
        assertEquals(0, LocalMediaRepository.compareNatural("Song 02.mp3", "song 02.mp3"))
    }
}
