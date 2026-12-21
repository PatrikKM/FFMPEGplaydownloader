package com.ffmpegplaydownloader.app.data

import com.ffmpegplaydownloader.app.model.MediaItem
import com.ffmpegplaydownloader.app.model.MediaPlatform
import com.ffmpegplaydownloader.app.model.SearchSourceFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NaturalLanguageSearchEngineTest {

    @Test
    fun analyze_directUrl_bypassesNaturalLanguageProcessing() {
        val url = "https://music.youtube.com/watch?v=abc123"
        val plan = NaturalLanguageSearchEngine.analyze(
            rawQuery = url,
            userSourceFilter = SearchSourceFilter.ALL,
            smartEnabled = true
        )

        assertTrue(plan.isDirectUrl)
        assertFalse(plan.isNaturalLanguage)
        assertEquals(url, plan.youtubeQuery)
        assertEquals(url, plan.youtubeMusicQuery)
    }

    @Test
    fun analyze_czechYouTubeMusicQuery_infersMusicIntentAndPlatform() {
        val plan = NaturalLanguageSearchEngine.analyze(
            rawQuery = "najdi mi písničky od Kabát na youtube music",
            userSourceFilter = SearchSourceFilter.ALL,
            smartEnabled = true
        )

        assertTrue(plan.isNaturalLanguage)
        assertTrue(plan.inferredMusicIntent)
        assertEquals(SearchSourceFilter.YOUTUBE_MUSIC, plan.effectiveSource)
        assertTrue(plan.intentBadges.contains("🎧 Preferuje YT Music"))
    }

    @Test
    fun analyze_voiceImmediatePlayTrigger_setsAutoPlayFlagAndBadge() {
        val plan = NaturalLanguageSearchEngine.analyze(
            rawQuery = "Pusť rovnou klidný jazz",
            userSourceFilter = SearchSourceFilter.ALL,
            smartEnabled = true
        )

        assertTrue(plan.autoPlayFirstResult)
        assertTrue(plan.isNaturalLanguage)
        assertTrue(plan.intentBadges.contains("🎙️ Okamžité spuštění"))
    }

    @Test
    fun analyze_smartDisabled_returnsLiteralQuery() {
        val raw = "najdi mi písničky od Kabát na youtube music"
        val plan = NaturalLanguageSearchEngine.analyze(
            rawQuery = raw,
            userSourceFilter = SearchSourceFilter.ALL,
            smartEnabled = false
        )

        assertFalse(plan.isNaturalLanguage)
        assertEquals(raw, plan.youtubeQuery)
        assertEquals(raw, plan.youtubeMusicQuery)
        assertTrue(plan.intentBadges.isEmpty())
    }

    @Test
    fun scoreAndMergeResults_deduplicatesAndPrefersMatchingMusicPlatform() {
        val plan = NaturalLanguageSearchEngine.analyze(
            rawQuery = "klidný jazz",
            userSourceFilter = SearchSourceFilter.ALL,
            smartEnabled = true
        )
        val ytItem = MediaItem(
            id = "shared-id",
            title = "Klidný jazz",
            url = "https://www.youtube.com/watch?v=shared-id",
            platform = MediaPlatform.YOUTUBE,
            contentKind = "Video"
        )
        val ytmItem = MediaItem(
            id = "shared-id",
            title = "Klidný jazz",
            url = "https://music.youtube.com/watch?v=shared-id",
            platform = MediaPlatform.YOUTUBE_MUSIC,
            contentKind = "Skladba"
        )

        val merged = NaturalLanguageSearchEngine.scoreAndMergeResults(
            youtubeItems = listOf(ytItem),
            youtubeMusicItems = listOf(ytmItem),
            plan = plan
        )

        assertEquals(1, merged.size)
        assertEquals(MediaPlatform.YOUTUBE_MUSIC, merged.first().platform)
    }
}
