package com.ffmpegplaydownloader.app.ui.components

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.ffmpegplaydownloader.app.data.YtDlpRepository
import com.ffmpegplaydownloader.app.model.AudioFilterMode
import com.ffmpegplaydownloader.app.model.MediaPlatform
import com.ffmpegplaydownloader.app.model.PlaybackExtrasState
import com.ffmpegplaydownloader.app.model.StreamMode
import com.ffmpegplaydownloader.app.player.PlaybackExtrasManager
import com.ffmpegplaydownloader.app.player.RepeatModeOption
import com.ffmpegplaydownloader.app.player.SleepTimerPreset
import com.ffmpegplaydownloader.app.ui.theme.AppTheme
import com.ffmpegplaydownloader.app.viewmodel.MainUiState
import kotlin.math.abs

@OptIn(UnstableApi::class)
@Composable
fun PlayerSection(
    state: MainUiState,
    exoPlayer: ExoPlayer,
    isFavorite: Boolean,
    isPipSupported: Boolean,
    onTogglePlayPause: () -> Unit,
    onSeekToMs: (Long) -> Unit,
    onSeekByMs: (Long) -> Unit,
    onToggleSubtitles: () -> Unit,
    onStreamModeChange: (StreamMode) -> Unit,
    onAudioFilterChange: (AudioFilterMode) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimerAndSpeed: () -> Unit,
    onEnterPip: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenDownload: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onCollapse: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val current = state.currentMedia ?: return
    val colors = AppTheme.colors
    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val isAudioStage = state.streamMode == StreamMode.AUDIO_ONLY && !current.isLocal

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.bgSurface)
            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
    ) {
        // Video / Audio Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    when {
                        state.isFullscreen -> Modifier.height(340.dp)
                        isAudioStage -> Modifier.height(156.dp)
                        else -> Modifier.aspectRatio(16f / 9f)
                    }
                )
                .background(if (isAudioStage) colors.bgElevated else Color(0xFF05070B)),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                    if (view.useController) {
                        view.useController = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            if (isAudioStage) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.bgElevated.copy(alpha = 0.97f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        if (current.thumbnail.isNotBlank()) {
                            AsyncImage(
                                model = current.thumbnail,
                                contentDescription = current.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        2.dp,
                                        platformAccentColor(current.platform).copy(alpha = 0.7f),
                                        RoundedCornerShape(12.dp)
                                    )
                            )
                        } else {
                            Text("🎧", fontSize = 36.sp)
                        }
                        PlatformBadge(
                            platform = current.platform,
                            extractor = current.extractor,
                            contentKind = current.contentKind.ifBlank { "Audio" },
                            solid = false
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPipSupported) {
                    IconButton(
                        onClick = onEnterPip,
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureInPictureAlt,
                            contentDescription = "Obraz v obraze (PiP)",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = if (state.isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = "Celá obrazovka",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (onCollapse != null) {
                    IconButton(
                        onClick = onCollapse,
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Minimalizovat přehrávač",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (state.isResolvingStream) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = colors.primaryBlue)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Načítám stream přes yt-dlp...",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (state.streamError != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(colors.accentRed.copy(alpha = 0.92f))
                        .padding(8.dp)
                ) {
                    Text(state.streamError, color = Color.White, fontSize = 12.sp)
                }
            }
        }

        // Seek bar & centered transport controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.bgElevated)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val totalMs = state.totalDurationMs.coerceAtLeast(1L)
            val sliderValue = if (isDraggingSlider) {
                dragFraction
            } else {
                (state.currentPositionMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            }
            val displayCurrentSec = if (isDraggingSlider) {
                ((dragFraction * totalMs) / 1000L).toLong()
            } else {
                state.currentPositionMs / 1000L
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = YtDlpRepository.formatDuration(displayCurrentSec).ifEmpty { "0:00" },
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = sliderValue,
                    onValueChange = {
                        isDraggingSlider = true
                        dragFraction = it
                    },
                    onValueChangeFinished = {
                        val target = (dragFraction * totalMs).toLong()
                        isDraggingSlider = false
                        onSeekToMs(target)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = colors.primaryBlue,
                        activeTrackColor = colors.primaryBlue,
                        inactiveTrackColor = colors.border
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                Text(
                    text = YtDlpRepository.formatDuration(state.totalDurationMs / 1000L)
                        .ifEmpty { current.durationString.ifEmpty { "0:00" } },
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
            }

            SeekControlsRow(
                isPlaying = state.isPlaying,
                subsAvailable = state.currentSubInfo.available && !current.isLocal,
                subtitlesEnabled = state.subtitlesEnabled,
                onTogglePlayPause = onTogglePlayPause,
                onSeekToStart = { onSeekToMs(0L) },
                onSeekByMs = onSeekByMs,
                onToggleSubtitles = onToggleSubtitles
            )
        }

        // Now playing + Primary Actions + Collapsible Advanced Options
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                PlatformBadge(
                    platform = if (current.isLocal) MediaPlatform.LOCAL else current.platform,
                    extractor = current.extractor,
                    contentKind = current.contentKind
                )
            }
            Text(
                text = current.title,
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (current.isLocal) {
                    "Lokální soubor (${current.ext})"
                } else {
                    "${current.channel}${if (current.durationString.isNotBlank()) " • ${current.durationString}" else ""}"
                },
                color = colors.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            StreamOptionsBar(
                isLocal = current.isLocal,
                isFavorite = isFavorite,
                streamMode = state.streamMode,
                audioFilter = state.audioFilter,
                eqEnabled = state.equalizerState.enabled,
                eqPresetLabel = state.equalizerState.preset.label,
                playbackExtras = state.playbackExtras,
                onStreamModeChange = onStreamModeChange,
                onAudioFilterChange = onAudioFilterChange,
                onOpenEqualizer = onOpenEqualizer,
                onOpenSleepTimerAndSpeed = onOpenSleepTimerAndSpeed,
                onToggleFavorite = onToggleFavorite,
                onOpenShare = onOpenShare,
                onOpenDownload = onOpenDownload
            )
        }
    }
}

@Composable
private fun SeekControlsRow(
    isPlaying: Boolean,
    subsAvailable: Boolean,
    subtitlesEnabled: Boolean,
    onTogglePlayPause: () -> Unit,
    onSeekToStart: () -> Unit,
    onSeekByMs: (Long) -> Unit,
    onToggleSubtitles: () -> Unit
) {
    val colors = AppTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        IconButton(
            onClick = onSeekToStart,
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "Od začátku",
                tint = colors.textPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = { onSeekByMs(-10_000L) },
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Replay10,
                contentDescription = "-10 s",
                tint = colors.textPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onTogglePlayPause,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.primaryBlue)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pozastavit" else "Přehrát",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        IconButton(
            onClick = { onSeekByMs(10_000L) },
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Forward10,
                contentDescription = "+10 s",
                tint = colors.textPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onToggleSubtitles,
            enabled = subsAvailable,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (subsAvailable && subtitlesEnabled) {
                        colors.primaryBlue.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
                    } else {
                        Color.Transparent
                    }
                )
        ) {
            Icon(
                imageVector = Icons.Default.ClosedCaption,
                contentDescription = "České titulky",
                tint = when {
                    !subsAvailable -> colors.textSecondary.copy(alpha = 0.4f)
                    subtitlesEnabled -> colors.primaryBlue
                    else -> colors.textSecondary
                },
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun StreamOptionsBar(
    isLocal: Boolean,
    isFavorite: Boolean,
    streamMode: StreamMode,
    audioFilter: AudioFilterMode,
    eqEnabled: Boolean,
    eqPresetLabel: String,
    playbackExtras: PlaybackExtrasState,
    onStreamModeChange: (StreamMode) -> Unit,
    onAudioFilterChange: (AudioFilterMode) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimerAndSpeed: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenDownload: () -> Unit
) {
    val colors = AppTheme.colors
    var showAdvancedOptions by remember { mutableStateOf(false) }
    var modeExpanded by remember { mutableStateOf(false) }
    var filterExpanded by remember { mutableStateOf(false) }
    val extrasBadge = formatPlaybackExtrasBadge(playbackExtras)
    val hasActiveAdvancedOption = eqEnabled ||
        audioFilter != AudioFilterMode.NONE ||
        extrasBadge.isAnyActive ||
        streamMode != StreamMode.FAST_VIDEO
    val disabledTextColor = colors.textSecondary.copy(alpha = 0.55f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onOpenDownload,
                enabled = !isLocal,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentRed,
                    contentColor = Color.White,
                    disabledContainerColor = colors.bgElevated,
                    disabledContentColor = disabledTextColor
                )
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Stáhnout", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            OutlinedButton(
                onClick = onToggleFavorite,
                enabled = !isLocal,
                border = BorderStroke(
                    1.dp,
                    when {
                        isLocal -> colors.border.copy(alpha = 0.55f)
                        isFavorite -> colors.goldStar.copy(alpha = 0.7f)
                        else -> colors.border
                    }
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = if (isFavorite) "V oblíbených" else "Oblíbené",
                    tint = when {
                        isLocal -> disabledTextColor
                        isFavorite -> colors.goldStar
                        else -> colors.textPrimary
                    },
                    modifier = Modifier.size(16.dp)
                )
            }

            OutlinedButton(
                onClick = onOpenShare,
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Cast,
                    contentDescription = "Sdílet / Cast",
                    tint = colors.primaryBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("Sdílet", fontSize = 12.sp, color = colors.textPrimary, maxLines = 1)
            }

            val optionsHighlighted = showAdvancedOptions || hasActiveAdvancedOption
            FilledTonalButton(
                onClick = { showAdvancedOptions = !showAdvancedOptions },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (optionsHighlighted) {
                        colors.primaryBlue.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                    } else {
                        colors.bgElevated
                    },
                    contentColor = if (optionsHighlighted) colors.primaryBlue else colors.textPrimary
                )
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Možnosti", fontSize = 12.sp, maxLines = 1)
                Icon(
                    imageVector = if (showAdvancedOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        AnimatedVisibility(visible = showAdvancedOptions) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.bgElevated)
                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { modeExpanded = true },
                            border = BorderStroke(1.dp, colors.border),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        ) {
                            Text(
                                streamMode.label,
                                fontSize = 11.sp,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(
                            expanded = modeExpanded,
                            onDismissRequest = { modeExpanded = false },
                            modifier = Modifier.background(colors.bgElevated)
                        ) {
                            StreamMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(mode.label, color = colors.textPrimary, fontSize = 13.sp) },
                                    onClick = {
                                        modeExpanded = false
                                        onStreamModeChange(mode)
                                    }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { filterExpanded = true },
                            border = BorderStroke(1.dp, colors.border),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        ) {
                            Text(
                                audioFilter.label,
                                fontSize = 11.sp,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(
                            expanded = filterExpanded,
                            onDismissRequest = { filterExpanded = false },
                            modifier = Modifier.background(colors.bgElevated)
                        ) {
                            AudioFilterMode.entries.forEach { filter ->
                                DropdownMenuItem(
                                    text = { Text(filter.label, color = colors.textPrimary, fontSize = 13.sp) },
                                    onClick = {
                                        filterExpanded = false
                                        onAudioFilterChange(filter)
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenEqualizer,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (eqEnabled) {
                                colors.primaryBlue.copy(alpha = if (colors.isDark) 0.25f else 0.14f)
                            } else {
                                colors.bgSurface
                            },
                            contentColor = if (eqEnabled) colors.primaryBlue else colors.textPrimary
                        )
                    ) {
                        Icon(Icons.Default.Equalizer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (eqEnabled) "EQ: $eqPresetLabel" else "Equalizér",
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FilledTonalButton(
                        onClick = onOpenSleepTimerAndSpeed,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = when {
                                extrasBadge.isTimerActive -> colors.warningAmber.copy(alpha = if (colors.isDark) 0.22f else 0.15f)
                                extrasBadge.isAnyActive -> colors.primaryBlue.copy(alpha = if (colors.isDark) 0.25f else 0.14f)
                                else -> colors.bgSurface
                            },
                            contentColor = when {
                                extrasBadge.isTimerActive -> colors.warningAmber
                                extrasBadge.isAnyActive -> colors.primaryBlue
                                else -> colors.textPrimary
                            }
                        )
                    ) {
                        Text(
                            extrasBadge.label,
                            fontSize = 11.sp,
                            fontWeight = if (extrasBadge.isAnyActive) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

internal data class PlaybackExtrasBadgeInfo(
    val label: String,
    val isTimerActive: Boolean,
    val isAnyActive: Boolean
)

internal fun formatPlaybackExtrasBadge(extras: PlaybackExtrasState): PlaybackExtrasBadgeInfo {
    val hasSpeed = abs(extras.playbackSpeed - 1.0f) > 0.01f
    val hasRepeat = extras.repeatMode != RepeatModeOption.OFF
    val hasShuffle = extras.shuffleEnabled
    val hasTimer = extras.sleepTimerPreset != SleepTimerPreset.OFF

    val parts = buildList {
        if (hasSpeed) {
            add(PlaybackExtrasManager.formatSpeedLabel(extras.playbackSpeed))
        }
        if (hasRepeat) {
            add(if (extras.repeatMode == RepeatModeOption.ONE) "🔁1" else "🔁")
        }
        if (hasShuffle) {
            add("🔀")
        }
        if (extras.sleepTimerPreset == SleepTimerPreset.END_OF_TRACK) {
            add("Po skladbě")
        } else if (hasTimer && extras.sleepTimerRemainingSec > 0L) {
            add(PlaybackExtrasManager.formatRemainingTime(extras.sleepTimerRemainingSec))
        } else if (hasTimer) {
            add(extras.sleepTimerPreset.label)
        }
    }

    val isAnyActive = hasSpeed || hasRepeat || hasShuffle || hasTimer
    val label = if (parts.isEmpty()) {
        "⏱ Časovač / Rychlost"
    } else {
        "⏱ ${parts.joinToString(" • ")}"
    }
    return PlaybackExtrasBadgeInfo(
        label = label,
        isTimerActive = hasTimer,
        isAnyActive = isAnyActive
    )
}
