package com.ffmpegplaydownloader.app.model

import com.ffmpegplaydownloader.app.player.PlaybackExtrasManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaModelsAndExtrasTest {

    @Test
    fun isLocalAudio_checksExtLocalPathAndContentKind() {
        val mp3 = MediaItem(id = "1", title = "Song", url = "", isLocal = true, ext = "mp3")
        val opus = MediaItem(id = "2", title = "Song", url = "", isLocal = true, ext = "OPUS")
        val midi = MediaItem(id = "3", title = "Song", url = "", isLocal = true, ext = "midi")
        val mp4 = MediaItem(id = "4", title = "Video", url = "", isLocal = true, ext = "mp4")
        val mkv = MediaItem(id = "5", title = "Video", url = "", isLocal = true, ext = "mkv")
        val onlineMp3 = MediaItem(id = "6", title = "Stream", url = "https://example.com/a.mp3", isLocal = false, ext = "mp3")
        val fromPath = MediaItem(id = "7", title = "Song", url = "", isLocal = true, localPath = "/music/song.flac", ext = "")
        val fromKind = MediaItem(id = "8", title = "Song", url = "", isLocal = true, contentKind = "Audio", ext = "")

        assertTrue(mp3.isLocalAudio())
        assertTrue(opus.isLocalAudio())
        assertTrue(midi.isLocalAudio())
        assertFalse(mp4.isLocalAudio())
        assertFalse(mkv.isLocalAudio())
        assertFalse(onlineMp3.isLocalAudio())
        assertTrue(fromPath.isLocalAudio())
        assertTrue(fromKind.isLocalAudio())
    }

    @Test
    fun localMediaFileToMediaItem_mapsMetadataAndDuration() {
        val audioFile = LocalMediaFile(
            name = "My Track.mp3",
            path = "/storage/emulated/0/Music/My Track.mp3",
            ext = "MP3",
            isAudio = true,
            durationMs = 125_000L,
            folderName = "Music"
        )
        val audioItem = audioFile.toMediaItem()
        assertEquals("My Track", audioItem.title)
        assertEquals("2:05", audioItem.durationString)
        assertEquals(MediaPlatform.LOCAL, audioItem.platform)
        assertTrue(audioItem.isLocal)
        assertEquals("Audio", audioItem.contentKind)

        val videoFile = LocalMediaFile(
            name = "Holiday.mp4",
            path = "/storage/emulated/0/Movies/Holiday.mp4",
            ext = "MP4",
            isAudio = false,
            durationMs = 3_661_000L,
            folderName = "Movies"
        )
        val videoItem = videoFile.toMediaItem()
        assertEquals("Holiday", videoItem.title)
        assertEquals("1:01:01", videoItem.durationString)
        assertEquals(MediaPlatform.LOCAL, videoItem.platform)
        assertTrue(videoItem.isLocal)
        assertEquals("Video", videoItem.contentKind)
    }

    @Test
    fun playbackExtrasManager_formatsRemainingTimeAndSpeedLabels() {
        assertEquals("00:00", PlaybackExtrasManager.formatRemainingTime(0L))
        assertEquals("00:00", PlaybackExtrasManager.formatRemainingTime(-10L))
        assertEquals("01:05", PlaybackExtrasManager.formatRemainingTime(65L))
        assertEquals("1:01:01", PlaybackExtrasManager.formatRemainingTime(3661L))

        assertEquals("0.5x", PlaybackExtrasManager.formatSpeedLabel(0.5f))
        assertEquals("0.75x", PlaybackExtrasManager.formatSpeedLabel(0.75f))
        assertEquals("1.0x", PlaybackExtrasManager.formatSpeedLabel(1.0f))
        assertEquals("1.25x", PlaybackExtrasManager.formatSpeedLabel(1.25f))
        assertEquals("2.0x", PlaybackExtrasManager.formatSpeedLabel(2.0f))
    }
}
