package com.ffmpegplaydownloader.app.ui.components

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.ffmpegplaydownloader.app.MainActivity
import com.ffmpegplaydownloader.app.data.CookiesStatus
import com.ffmpegplaydownloader.app.data.SearchPlan
import com.ffmpegplaydownloader.app.model.DownloadJob
import com.ffmpegplaydownloader.app.model.DownloadStatus
import com.ffmpegplaydownloader.app.model.LibrarySection
import com.ffmpegplaydownloader.app.model.LocalMediaFile
import com.ffmpegplaydownloader.app.model.LocalMediaTypeFilter
import com.ffmpegplaydownloader.app.model.LocalPlaylist
import com.ffmpegplaydownloader.app.model.MainTab
import com.ffmpegplaydownloader.app.model.MediaItem
import com.ffmpegplaydownloader.app.model.MediaPlatform
import com.ffmpegplaydownloader.app.model.ResultPlatformFilter
import com.ffmpegplaydownloader.app.model.SearchSourceFilter
import com.ffmpegplaydownloader.app.model.StreamMode
import com.ffmpegplaydownloader.app.model.isLocalAudio
import com.ffmpegplaydownloader.app.model.toMediaItem
import com.ffmpegplaydownloader.app.player.PipHelper
import com.ffmpegplaydownloader.app.ui.theme.AppTheme
import com.ffmpegplaydownloader.app.viewmodel.MainUiState
import com.ffmpegplaydownloader.app.viewmodel.MainViewModel
import com.ffmpegplaydownloader.app.voice.VoiceSearchController
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val BUY_ME_A_COFFEE_URL = "https://buymeacoffee.com/patrikmohler"

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val colors = AppTheme.colors
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val isPipSupported = remember(context) { PipHelper.isPipSupported(context) }

    var isPlayerExpanded by rememberSaveable { mutableStateOf(true) }
    var showClearHistoryConfirmDialog by remember { mutableStateOf(false) }
    var showClearFavoritesConfirmDialog by remember { mutableStateOf(false) }
    var deletePlaylistConfirmTarget by remember { mutableStateOf<LocalPlaylist?>(null) }
    var deleteFileConfirmTarget by remember { mutableStateOf<LocalMediaFile?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var renamePlaylistTarget by remember { mutableStateOf<LocalPlaylist?>(null) }
    var pendingAddFilesPlaylistId by remember { mutableStateOf<String?>(null) }

    val pickLocalFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onPickedLocalFiles(uris)
        }
    }

    val pickLocalFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { viewModel.onPickedLocalFolder(it) }
    }

    val pickPlaylistFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.onPickedPlaylistFile(it) }
    }

    val addFilesToPlaylistLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val targetPlaylistId = pendingAddFilesPlaylistId
        pendingAddFilesPlaylistId = null
        if (targetPlaylistId != null && uris.isNotEmpty()) {
            viewModel.addPickedFilesToPlaylist(targetPlaylistId, uris)
        }
    }

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.refreshLibrary()
    }

    LaunchedEffect(state.currentMedia?.id, state.currentMedia?.url, state.currentMedia?.localPath) {
        val media = state.currentMedia
        if (media != null) {
            val isVideoPlaying = !media.isLocalAudio() && (media.isLocal || state.streamMode != StreamMode.AUDIO_ONLY)
            if (state.selectedTab == MainTab.SEARCH || isVideoPlaying) {
                isPlayerExpanded = true
            }
        }
    }

    val fallbackRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = VoiceSearchController.extractFallbackResult(result.data)
            if (!spoken.isNullOrBlank()) {
                viewModel.onVoiceResult(spoken)
            } else {
                viewModel.onVoiceError("Nepodařilo se rozpoznat řeč. Zkuste to prosím znovu.")
            }
        } else {
            viewModel.onVoiceCancelled()
        }
    }

    val launchSystemVoiceFallback: () -> Unit = {
        viewModel.prepareForSystemVoiceFallback()
        try {
            val intent = VoiceSearchController.createFallbackRecognizerIntent()
            fallbackRecognizerLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            viewModel.onVoiceError("V zařízení není dostupná žádná aplikace pro rozpoznávání hlasu.")
        } catch (_: Exception) {
            viewModel.onVoiceError("Nepodařilo se spustit systémový mikrofon.")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && VoiceSearchController.isDirectSpeechAvailable(context)) {
            viewModel.startVoiceListening()
        } else {
            launchSystemVoiceFallback()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.voiceFallbackEvents.collect {
            launchSystemVoiceFallback()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.exitAppEvents.collect {
            activity?.finishAndRemoveTask()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.cancelVoiceIfListening()
        }
    }

    val onMicClick: () -> Unit = {
        focusManager.clearFocus()
        if (state.isVoiceListening) {
            viewModel.cancelVoiceListening()
        } else if (VoiceSearchController.hasMicPermission(context)) {
            if (VoiceSearchController.isDirectSpeechAvailable(context)) {
                viewModel.startVoiceListening()
            } else {
                launchSystemVoiceFallback()
            }
        } else if (VoiceSearchController.isDirectSpeechAvailable(context)) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            launchSystemVoiceFallback()
        }
    }

    val triggerPip: () -> Unit = {
        val mainActivity = activity as? MainActivity
        if (mainActivity != null) {
            mainActivity.enterPipMode(viewModel.isVideoPipMode())
        } else if (activity != null) {
            PipHelper.enterPip(activity, viewModel.isVideoPipMode())
        }
    }

    val activeDownloadCount = state.downloads.count {
        it.status == DownloadStatus.STARTING ||
            it.status == DownloadStatus.DOWNLOADING ||
            it.status == DownloadStatus.PROCESSING
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.isInPipMode) {
            PipPlayerSurface(
                state = state,
                exoPlayer = viewModel.playerController.exoPlayer
            )
        } else if (state.isFullscreen) {
            FullscreenPlayerOverlay(
                state = state,
                exoPlayer = viewModel.playerController.exoPlayer,
                isPipSupported = isPipSupported,
                onTogglePlayPause = viewModel::togglePlayPause,
                onSeekToMs = viewModel::seekToMs,
                onSeekByMs = viewModel::seekByMs,
                onToggleSubtitles = viewModel::toggleSubtitles,
                onOpenEqualizer = viewModel::openEqualizer,
                onOpenSleepTimerAndSpeed = viewModel::openSleepTimerDialog,
                onOpenShare = {
                    state.currentMedia?.let { viewModel.openShareModal(it) }
                },
                onEnterPip = triggerPip,
                onToggleZoom = viewModel::toggleFullscreenZoom,
                onNextInQueue = viewModel::playNextInQueue,
                onExitFullscreen = viewModel::exitFullscreen
            )
        } else {
            Scaffold(
                containerColor = colors.bgMain,
                bottomBar = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val current = state.currentMedia
                        if (current != null && !isPlayerExpanded) {
                            CompactMiniPlayer(
                                item = current,
                                isPlaying = state.isPlaying,
                                currentPositionMs = state.currentPositionMs,
                                totalDurationMs = state.totalDurationMs,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onExpand = { isPlayerExpanded = true }
                            )
                        }
                        BottomNavigationBar(
                            state = state,
                            activeDownloadCount = activeDownloadCount,
                            onSelectTab = { tab ->
                                isPlayerExpanded = false
                                viewModel.selectTab(tab)
                            }
                        )
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(colors.bgMain)
                ) {
                    TopStudioHeader(
                        ytdlpVersion = state.ytdlpVersion,
                        ffmpegVersion = state.ffmpegVersion,
                        isUpdating = state.isUpdatingYtDlp,
                        cookiesStatus = state.cookiesStatus,
                        historyCount = state.history.size,
                        onUpdateClick = viewModel::checkAndAutoUpdateYtDlp,
                        onCookiesClick = viewModel::openCookiesDialog,
                        onClearHistoryClick = { showClearHistoryConfirmDialog = true },
                        onReadmeClick = viewModel::openReadmeDialog,
                        onBuyMeACoffeeClick = {
                            try {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(BUY_ME_A_COFFEE_URL)
                                ).apply {
                                    if (context !is Activity) {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                }
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                viewModel.showStatusBanner("V zařízení nebyl nalezen prohlížeč pro otevření $BUY_ME_A_COFFEE_URL")
                            } catch (_: Exception) {
                                viewModel.showStatusBanner("Nepodařilo se otevřít odkaz $BUY_ME_A_COFFEE_URL")
                            }
                        },
                        onExitClick = viewModel::requestExitApp
                    )

                    AnimatedVisibility(visible = state.statusBanner != null) {
                        state.statusBanner?.let { banner ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.primaryBlue.copy(alpha = if (colors.isDark) 0.16f else 0.12f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    banner,
                                    color = colors.textPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = viewModel::dismissBanner,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Zavřít",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (state.selectedTab == MainTab.SEARCH) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val canClearSearch = state.searchQuery.isNotEmpty() ||
                                state.searchResults.isNotEmpty() ||
                                state.searchError != null
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = viewModel::updateSearchQuery,
                                placeholder = {
                                    Text(
                                        "Hledat video, hudbu nebo URL...",
                                        fontSize = 12.sp,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            focusManager.clearFocus()
                                            viewModel.clearSearchField()
                                        },
                                        enabled = canClearSearch
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (canClearSearch) colors.bgHover else Color.Transparent
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Vymazat vyhledávací pole",
                                                tint = if (canClearSearch) {
                                                    colors.textPrimary
                                                } else {
                                                    colors.textSecondary.copy(alpha = 0.35f)
                                                },
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        focusManager.clearFocus()
                                        viewModel.search()
                                    }
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.primaryBlue,
                                    unfocusedBorderColor = colors.border,
                                    focusedTextColor = colors.textPrimary,
                                    unfocusedTextColor = colors.textPrimary,
                                    focusedContainerColor = colors.bgSurface,
                                    unfocusedContainerColor = colors.bgSurface,
                                    cursorColor = colors.primaryBlue
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = onMicClick,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (state.isVoiceListening) colors.accentRed else colors.bgElevated,
                                    contentColor = if (state.isVoiceListening) Color.White else colors.textPrimary
                                ),
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(52.dp)
                                    .border(
                                        1.dp,
                                        if (state.isVoiceListening) colors.accentRed else colors.border,
                                        RoundedCornerShape(10.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = if (state.isVoiceListening) Icons.Default.GraphicEq else Icons.Default.Mic,
                                    contentDescription = "Hlasové vyhledávání"
                                )
                            }
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.search()
                                },
                                enabled = !state.isSearching,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primaryBlue,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .width(50.dp)
                                    .height(52.dp)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Hledat", tint = Color.White)
                            }
                        }

                        AnimatedVisibility(visible = state.voiceError != null) {
                            state.voiceError?.let { errMsg ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                        .padding(bottom = 6.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.accentRed.copy(alpha = if (colors.isDark) 0.16f else 0.10f))
                                        .border(1.dp, colors.accentRed.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.MicOff,
                                        contentDescription = null,
                                        tint = colors.accentRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = errMsg,
                                        color = colors.textPrimary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = viewModel::dismissVoiceError,
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Zavřít chybu hlasu",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }

                        SearchOptionsStrip(
                            selectedSource = state.searchSourceFilter,
                            smartEnabled = state.smartSearchEnabled,
                            onSelectSource = viewModel::updateSearchSourceFilter,
                            onToggleSmart = viewModel::toggleSmartSearch
                        )
                    }

                    // Main scrollable body
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (state.currentMedia != null && isPlayerExpanded) {
                            item(key = "player_section") {
                                PlayerSection(
                                    state = state,
                                    exoPlayer = viewModel.playerController.exoPlayer,
                                    isFavorite = viewModel.isFavorite(state.currentMedia),
                                    isPipSupported = isPipSupported,
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onSeekToMs = viewModel::seekToMs,
                                    onSeekByMs = viewModel::seekByMs,
                                    onToggleSubtitles = viewModel::toggleSubtitles,
                                    onStreamModeChange = viewModel::changeStreamMode,
                                    onAudioFilterChange = viewModel::changeAudioFilter,
                                    onOpenEqualizer = viewModel::openEqualizer,
                                    onOpenSleepTimerAndSpeed = viewModel::openSleepTimerDialog,
                                    onEnterPip = triggerPip,
                                    onToggleFavorite = {
                                        state.currentMedia?.let { viewModel.toggleFavorite(it) }
                                    },
                                    onOpenShare = {
                                        state.currentMedia?.let { viewModel.openShareModal(it) }
                                    },
                                    onOpenDownload = {
                                        state.currentMedia?.let { viewModel.openDownloadModal(it) }
                                    },
                                    onToggleFullscreen = viewModel::toggleFullscreen,
                                    onCollapse = { isPlayerExpanded = false }
                                )
                            }
                        }

                        when (state.selectedTab) {
                            MainTab.SEARCH -> {
                                if (state.isSearching) {
                                    item {
                                        val msg = when (state.searchSourceFilter) {
                                            SearchSourceFilter.YOUTUBE_MUSIC -> "Vyhledávám skladby na YouTube Music..."
                                            SearchSourceFilter.YOUTUBE -> "Vyhledávám videa na YouTube..."
                                            SearchSourceFilter.ALL -> "Vyhledávám na YouTube a YouTube Music..."
                                        }
                                        LoadingCard(msg)
                                    }
                                } else if (state.searchError != null) {
                                    item {
                                        EmptyStateCard(state.searchError ?: "")
                                    }
                                } else if (state.searchResults.isEmpty()) {
                                    item {
                                        SearchQuickTagsCard(
                                            onSelectTag = { query ->
                                                viewModel.search(queryOverride = query)
                                            }
                                        )
                                    }
                                } else {
                                    val ytCount = state.searchResults.count { it.platform == MediaPlatform.YOUTUBE }
                                    val ytmCount = state.searchResults.count { it.platform == MediaPlatform.YOUTUBE_MUSIC }
                                    val otherCount = state.searchResults.count { it.platform == MediaPlatform.OTHER }

                                    val displayedResults = when (state.resultPlatformFilter) {
                                        ResultPlatformFilter.ALL -> state.searchResults
                                        ResultPlatformFilter.YOUTUBE -> state.searchResults.filter { it.platform == MediaPlatform.YOUTUBE }
                                        ResultPlatformFilter.YOUTUBE_MUSIC -> state.searchResults.filter { it.platform == MediaPlatform.YOUTUBE_MUSIC }
                                        ResultPlatformFilter.OTHER -> state.searchResults.filter { it.platform == MediaPlatform.OTHER }
                                    }

                                    state.activeSearchPlan?.takeIf { it.isNaturalLanguage }?.let { plan ->
                                        item(key = "smart_plan") {
                                            SmartSearchPlanCard(
                                                plan = plan,
                                                onSearchLiteral = {
                                                    viewModel.search(
                                                        queryOverride = plan.originalQuery,
                                                        bypassSmartNlp = true
                                                    )
                                                }
                                            )
                                        }
                                    }

                                    item(key = "results_header") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                SectionHeader(
                                                    title = "Výsledky",
                                                    badge = "${displayedResults.size}"
                                                )
                                                TextButton(
                                                    onClick = {
                                                        focusManager.clearFocus()
                                                        viewModel.clearSearchField()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = null,
                                                        tint = colors.textSecondary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        "Vymazat",
                                                        fontSize = 12.sp,
                                                        color = colors.textSecondary
                                                    )
                                                }
                                            }
                                            PlatformFilterRow(
                                                selected = state.resultPlatformFilter,
                                                totalCount = state.searchResults.size,
                                                ytCount = ytCount,
                                                ytmCount = ytmCount,
                                                otherCount = otherCount,
                                                onSelect = viewModel::selectResultPlatformFilter
                                            )
                                        }
                                    }

                                    if (displayedResults.isEmpty()) {
                                        item {
                                            EmptyStateCard("Pro zvolenou platformu nebyly v těchto výsledcích nalezeny položky.")
                                        }
                                    } else {
                                        items(displayedResults, key = { "${it.platform.name}_${it.id}_${it.url}" }) { item ->
                                            MediaSearchCard(
                                                item = item,
                                                isFavorite = viewModel.isFavorite(item),
                                                onPlayVideo = { viewModel.playMedia(item, StreamMode.FAST_VIDEO) },
                                                onPlayAudio = { viewModel.playMedia(item, StreamMode.AUDIO_ONLY) },
                                                onAddQueue = { viewModel.addToQueue(item) },
                                                onToggleFav = { viewModel.toggleFavorite(item) },
                                                onShare = { viewModel.openShareModal(item) },
                                                onDownload = { viewModel.openDownloadModal(item) }
                                            )
                                        }
                                    }
                                    if (state.canLoadMore) {
                                        item {
                                            Button(
                                                onClick = { viewModel.search(queryOverride = state.lastSearchQuery, append = true) },
                                                enabled = !state.isLoadingMore,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = colors.primaryBlue,
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                            ) {
                                                Text(
                                                    if (state.isLoadingMore) "Načítám dalších 20..." else "Načíst dalších 20 výsledků",
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            MainTab.QUEUE -> {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SectionHeader("Fronta", "${state.queue.size}")
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            FilledTonalButton(
                                                onClick = viewModel::playNextInQueue,
                                                enabled = state.queue.isNotEmpty(),
                                                colors = ButtonDefaults.filledTonalButtonColors(
                                                    containerColor = colors.bgElevated,
                                                    contentColor = colors.textPrimary
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Další", fontSize = 12.sp)
                                            }
                                            OutlinedButton(
                                                onClick = viewModel::clearQueue,
                                                enabled = state.queue.isNotEmpty(),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (state.queue.isNotEmpty()) colors.border else colors.border.copy(alpha = 0.45f)
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteSweep,
                                                    contentDescription = null,
                                                    tint = if (state.queue.isNotEmpty()) colors.textSecondary else colors.textSecondary.copy(alpha = 0.45f),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    "Vyčistit",
                                                    fontSize = 12.sp,
                                                    color = if (state.queue.isNotEmpty()) colors.textSecondary else colors.textSecondary.copy(alpha = 0.45f)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (state.queue.isEmpty()) {
                                    item { EmptyStateCard("Fronta přehrávání je prázdná.") }
                                } else {
                                    itemsIndexed(state.queue) { idx, item ->
                                        SideListMediaCard(
                                            item = item,
                                            isPlaying = isSameMedia(state.currentMedia, item),
                                            isFavorite = viewModel.isFavorite(item),
                                            subtitleExtra = null,
                                            onPlayVideo = { viewModel.playMedia(item, if (item.isLocal) null else StreamMode.FAST_VIDEO) },
                                            onPlayAudio = if (item.isLocal) null else {
                                                { viewModel.playMedia(item, StreamMode.AUDIO_ONLY) }
                                            },
                                            onAddQueue = null,
                                            onToggleFav = { viewModel.toggleFavorite(item) },
                                            onShare = { viewModel.openShareModal(item) },
                                            onDownload = if (item.isLocal) null else {
                                                { viewModel.openDownloadModal(item) }
                                            },
                                            onRemove = { viewModel.removeFromQueue(idx) }
                                        )
                                    }
                                }
                            }

                            MainTab.FAVORITES -> {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SectionHeader("Oblíbené", "${state.favorites.size}")
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(
                                                onClick = viewModel::playAllFavorites,
                                                enabled = state.favorites.isNotEmpty(),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = colors.primaryBlue,
                                                    contentColor = Color.White
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Přehrát vše", fontSize = 12.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { showClearFavoritesConfirmDialog = true },
                                                enabled = state.favorites.isNotEmpty(),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (state.favorites.isNotEmpty()) colors.border else colors.border.copy(alpha = 0.45f)
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteSweep,
                                                    contentDescription = "Vyčistit oblíbené",
                                                    tint = if (state.favorites.isNotEmpty()) colors.textSecondary else colors.textSecondary.copy(alpha = 0.45f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (state.favorites.isEmpty()) {
                                    item { EmptyStateCard("Zatím nemáte žádná oblíbená videa. Klepněte na hvězdičku u videa.") }
                                } else {
                                    itemsIndexed(state.favorites) { _, item ->
                                        SideListMediaCard(
                                            item = item,
                                            isPlaying = isSameMedia(state.currentMedia, item),
                                            isFavorite = true,
                                            subtitleExtra = null,
                                            onPlayVideo = { viewModel.playMedia(item, if (item.isLocal) null else StreamMode.FAST_VIDEO) },
                                            onPlayAudio = if (item.isLocal) null else {
                                                { viewModel.playMedia(item, StreamMode.AUDIO_ONLY) }
                                            },
                                            onAddQueue = { viewModel.addToQueue(item) },
                                            onToggleFav = { viewModel.toggleFavorite(item) },
                                            onShare = { viewModel.openShareModal(item) },
                                            onDownload = if (item.isLocal) null else {
                                                { viewModel.openDownloadModal(item) }
                                            },
                                            onRemove = { viewModel.toggleFavorite(item) }
                                        )
                                    }
                                }
                            }

                            MainTab.HISTORY -> {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SectionHeader("Historie", "${state.history.size}")
                                        FilledTonalButton(
                                            onClick = { showClearHistoryConfirmDialog = true },
                                            enabled = state.history.isNotEmpty(),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = colors.accentRed.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                                                contentColor = colors.accentRed,
                                                disabledContainerColor = colors.bgElevated,
                                                disabledContentColor = colors.textSecondary.copy(alpha = 0.45f)
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteSweep,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = "Vymazat historii",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                                if (state.history.isEmpty()) {
                                    item { EmptyStateCard("Historie přehrávání je zatím prázdná.") }
                                } else {
                                    itemsIndexed(state.history) { idx, item ->
                                        SideListMediaCard(
                                            item = item,
                                            isPlaying = isSameMedia(state.currentMedia, item),
                                            isFavorite = viewModel.isFavorite(item),
                                            subtitleExtra = formatPlayedAt(item.playedAt),
                                            onPlayVideo = { viewModel.playMedia(item, if (item.isLocal) null else StreamMode.FAST_VIDEO) },
                                            onPlayAudio = if (item.isLocal) null else {
                                                { viewModel.playMedia(item, StreamMode.AUDIO_ONLY) }
                                            },
                                            onAddQueue = { viewModel.addToQueue(item) },
                                            onToggleFav = { viewModel.toggleFavorite(item) },
                                            onShare = { viewModel.openShareModal(item) },
                                            onDownload = if (item.isLocal) null else {
                                                { viewModel.openDownloadModal(item) }
                                            },
                                            onRemove = { viewModel.removeFromHistory(idx) }
                                        )
                                    }
                                }
                            }

                            MainTab.DOWNLOADS -> {
                                item {
                                    SectionHeader("Stahování", "${state.downloads.size}")
                                }
                                if (state.downloads.isEmpty()) {
                                    item { EmptyStateCard("Zatím neprobíhá žádné stahování ani FFmpeg konverze.") }
                                } else {
                                    items(state.downloads, key = { it.id }) { job ->
                                        DownloadJobCard(
                                            job = job,
                                            onPlay = {
                                                job.outputFilePath?.let { path ->
                                                    val actualExt = File(path).extension
                                                        .ifBlank { if (job.format.isAudio) "mp3" else "mp4" }
                                                        .uppercase(Locale.ROOT)
                                                    val displayTitle = (job.outputFileName ?: job.title)
                                                        .substringBeforeLast('.')
                                                        .ifBlank { job.title }
                                                    viewModel.playMedia(
                                                        MediaItem(
                                                            id = path,
                                                            title = displayTitle,
                                                            url = "",
                                                            channel = "Stažené",
                                                            extractor = "Lokální",
                                                            platform = MediaPlatform.LOCAL,
                                                            contentKind = if (job.format.isAudio) "Audio" else "Video",
                                                            isLocal = true,
                                                            localPath = path,
                                                            ext = actualExt
                                                        )
                                                    )
                                                }
                                            },
                                            onCancelOrRemove = { viewModel.cancelOrRemoveDownload(job.id) }
                                        )
                                    }
                                }
                            }

                            MainTab.LIBRARY -> {
                                val allFolders = state.savedSafFolders + state.deviceFolders
                                val hasDevicePerm = hasDeviceMediaPermission(context)

                                item(key = "library_header") {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            SectionHeader(
                                                "Knihovna",
                                                "${computeUniqueLibraryCount(state)}"
                                            )
                                            OutlinedButton(
                                                onClick = viewModel::refreshLibrary,
                                                border = BorderStroke(1.dp, colors.border),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Refresh,
                                                    contentDescription = null,
                                                    tint = colors.textPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text("Obnovit", fontSize = 12.sp, color = colors.textPrimary)
                                            }
                                        }

                                        LibraryQuickActionsBar(
                                            onPickFiles = {
                                                pickLocalFilesLauncher.launch(arrayOf("audio/*", "video/*"))
                                            },
                                            onPickFolder = {
                                                pickLocalFolderLauncher.launch(null)
                                            },
                                            onImportPlaylist = {
                                                pickPlaylistFileLauncher.launch(
                                                    arrayOf(
                                                        "audio/x-mpegurl",
                                                        "audio/mpegurl",
                                                        "application/vnd.apple.mpegurl",
                                                        "audio/x-scpls",
                                                        "*/*"
                                                    )
                                                )
                                            },
                                            onCreatePlaylist = { showCreatePlaylistDialog = true }
                                        )

                                        LibrarySectionChips(
                                            selected = state.selectedLibrarySection,
                                            deviceCount = state.deviceMediaFiles.size,
                                            folderCount = allFolders.size,
                                            playlistCount = state.localPlaylists.size,
                                            downloadedCount = state.libraryFiles.size,
                                            onSelect = viewModel::selectLibrarySection
                                        )
                                    }
                                }

                                when (state.selectedLibrarySection) {
                                    LibrarySection.DEVICE_FILES -> {
                                        val q = state.librarySearchQuery.trim()
                                        val filteredFiles = state.deviceMediaFiles.filter { file ->
                                            val matchesType = when (state.libraryMediaTypeFilter) {
                                                LocalMediaTypeFilter.ALL -> true
                                                LocalMediaTypeFilter.AUDIO -> file.isAudio
                                                LocalMediaTypeFilter.VIDEO -> !file.isAudio
                                            }
                                            val matchesQuery = q.isEmpty() ||
                                                file.name.contains(q, ignoreCase = true) ||
                                                file.folderName.contains(q, ignoreCase = true)
                                            matchesType && matchesQuery
                                        }

                                        item(key = "library_device_filters") {
                                            LibraryFilterControls(
                                                query = state.librarySearchQuery,
                                                mediaTypeFilter = state.libraryMediaTypeFilter,
                                                onQueryChange = viewModel::updateLibrarySearchQuery,
                                                onClearQuery = { viewModel.updateLibrarySearchQuery("") },
                                                onSelectType = viewModel::setLibraryMediaTypeFilter
                                            )
                                        }

                                        if (!hasDevicePerm && state.deviceMediaFiles.isEmpty()) {
                                            item {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(colors.bgSurface)
                                                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                                                        .padding(18.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Text(
                                                        "Pro automatické načtení hudby a videí z telefonu povolte přístup k médiím, nebo vyberte soubory ručně.",
                                                        color = colors.textSecondary,
                                                        fontSize = 13.sp,
                                                        textAlign = TextAlign.Center
                                                    )
                                                    Button(
                                                        onClick = {
                                                            mediaPermissionLauncher.launch(requiredMediaPermissions())
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = colors.primaryBlue,
                                                            contentColor = Color.White
                                                        )
                                                    ) {
                                                        Text("Povolit přístup k médiím", fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        } else if (state.isScanningDeviceMedia && state.deviceMediaFiles.isEmpty()) {
                                            item { LoadingCard("Skenuji média v telefonu...") }
                                        } else if (filteredFiles.isEmpty()) {
                                            item {
                                                EmptyStateCard(
                                                    if (state.deviceMediaFiles.isEmpty()) {
                                                        "V telefonu nebyla nalezena žádná média. Můžete vybrat soubory nebo složku ručně."
                                                    } else {
                                                        "Zadanému filtru neodpovídá žádný soubor."
                                                    }
                                                )
                                            }
                                        } else {
                                            if (filteredFiles.size > 1) {
                                                item(key = "library_device_bulk_actions") {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Button(
                                                            onClick = {
                                                                viewModel.playLocalFiles(
                                                                    files = filteredFiles,
                                                                    startIndex = 0,
                                                                    shuffle = false,
                                                                    sourceLabel = "Soubory z telefonu"
                                                                )
                                                            },
                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = colors.primaryBlue,
                                                                contentColor = Color.White
                                                            ),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                            modifier = Modifier.height(34.dp)
                                                        ) {
                                                            Text("Přehrát vše (${filteredFiles.size})", fontSize = 12.sp)
                                                        }
                                                        OutlinedButton(
                                                            onClick = {
                                                                viewModel.playLocalFiles(
                                                                    files = filteredFiles,
                                                                    shuffle = true,
                                                                    sourceLabel = "Náhodně"
                                                                )
                                                            },
                                                            border = BorderStroke(1.dp, colors.border),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                            modifier = Modifier.height(34.dp)
                                                        ) {
                                                            Text("Náhodně", fontSize = 12.sp, color = colors.textPrimary)
                                                        }
                                                        OutlinedButton(
                                                            onClick = {
                                                                viewModel.addLocalFilesToQueue(
                                                                    files = filteredFiles,
                                                                    sourceLabel = "Knihovna"
                                                                )
                                                            },
                                                            border = BorderStroke(1.dp, colors.border),
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                            modifier = Modifier.height(34.dp)
                                                        ) {
                                                            Text("Do fronty", fontSize = 12.sp, color = colors.textPrimary)
                                                        }
                                                    }
                                                }
                                            }

                                            itemsIndexed(filteredFiles, key = { _, file -> file.path }) { idx, file ->
                                                val mediaItem = file.toMediaItem()
                                                DeviceMediaFileCard(
                                                    file = file,
                                                    isPlaying = isSameMedia(state.currentMedia, mediaItem),
                                                    isFavorite = viewModel.isFavorite(mediaItem),
                                                    onPlay = {
                                                        viewModel.playLocalFiles(
                                                            files = filteredFiles,
                                                            startIndex = idx,
                                                            shuffle = false,
                                                            sourceLabel = "Soubory z telefonu"
                                                        )
                                                    },
                                                    onAddToQueue = { viewModel.addToQueue(mediaItem) },
                                                    onAddToPlaylist = { viewModel.openAddToPlaylistDialog(listOf(mediaItem)) },
                                                    onToggleFav = { viewModel.toggleFavorite(mediaItem) },
                                                    onShare = { viewModel.openShareModal(mediaItem) }
                                                )
                                            }
                                        }
                                    }

                                    LibrarySection.FOLDERS -> {
                                        val openedFolder = state.openedFolderId?.let { id ->
                                            allFolders.find { it.id == id }
                                        }
                                        if (openedFolder != null) {
                                            item(key = "folder_detail_header") {
                                                FolderDetailHeader(
                                                    folder = openedFolder,
                                                    onBack = { viewModel.openFolder(null) },
                                                    onPlayAll = {
                                                        viewModel.playLocalFiles(
                                                            files = openedFolder.items,
                                                            startIndex = 0,
                                                            shuffle = false,
                                                            sourceLabel = openedFolder.name
                                                        )
                                                    },
                                                    onShuffle = {
                                                        viewModel.playLocalFiles(
                                                            files = openedFolder.items,
                                                            shuffle = true,
                                                            sourceLabel = openedFolder.name
                                                        )
                                                    },
                                                    onAddToQueue = {
                                                        viewModel.addLocalFilesToQueue(
                                                            files = openedFolder.items,
                                                            sourceLabel = openedFolder.name
                                                        )
                                                    },
                                                    onSaveAsPlaylist = {
                                                        viewModel.openAddToPlaylistDialog(
                                                            openedFolder.items.map { it.toMediaItem() }
                                                        )
                                                    }
                                                )
                                            }
                                            if (openedFolder.items.isEmpty()) {
                                                item { EmptyStateCard("Tato složka neobsahuje žádná média.") }
                                            } else {
                                                itemsIndexed(
                                                    openedFolder.items,
                                                    key = { _, file -> "${openedFolder.id}_${file.path}" }
                                                ) { idx, file ->
                                                    val mediaItem = file.toMediaItem()
                                                    DeviceMediaFileCard(
                                                        file = file,
                                                        isPlaying = isSameMedia(state.currentMedia, mediaItem),
                                                        isFavorite = viewModel.isFavorite(mediaItem),
                                                        onPlay = {
                                                            viewModel.playLocalFiles(
                                                                files = openedFolder.items,
                                                                startIndex = idx,
                                                                shuffle = false,
                                                                sourceLabel = openedFolder.name
                                                            )
                                                        },
                                                        onAddToQueue = { viewModel.addToQueue(mediaItem) },
                                                        onAddToPlaylist = { viewModel.openAddToPlaylistDialog(listOf(mediaItem)) },
                                                        onToggleFav = { viewModel.toggleFavorite(mediaItem) },
                                                        onShare = { viewModel.openShareModal(mediaItem) }
                                                    )
                                                }
                                            }
                                        } else if (allFolders.isEmpty()) {
                                            item {
                                                EmptyStateCard(
                                                    if (!hasDevicePerm) {
                                                        "Žádné složky. Klepněte na 'Přidat složku' nebo povolte přístup k médiím."
                                                    } else {
                                                        "Žádné složky s médii nebyly nalezeny. Klepněte na 'Přidat složku'."
                                                    }
                                                )
                                            }
                                        } else {
                                            items(allFolders, key = { it.id }) { folder ->
                                                LocalFolderCard(
                                                    folder = folder,
                                                    onOpen = { viewModel.openFolder(folder.id) },
                                                    onPlayAll = {
                                                        viewModel.playLocalFiles(
                                                            files = folder.items,
                                                            startIndex = 0,
                                                            shuffle = false,
                                                            sourceLabel = folder.name
                                                        )
                                                    },
                                                    onShuffle = {
                                                        viewModel.playLocalFiles(
                                                            files = folder.items,
                                                            shuffle = true,
                                                            sourceLabel = folder.name
                                                        )
                                                    },
                                                    onAddToQueue = {
                                                        viewModel.addLocalFilesToQueue(
                                                            files = folder.items,
                                                            sourceLabel = folder.name
                                                        )
                                                    },
                                                    onSaveAsPlaylist = {
                                                        viewModel.openAddToPlaylistDialog(
                                                            folder.items.map { it.toMediaItem() }
                                                        )
                                                    },
                                                    onRemoveSafFolder = if (folder.treeUri != null) {
                                                        { viewModel.removeSavedSafFolder(folder.id) }
                                                    } else {
                                                        null
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    LibrarySection.PLAYLISTS -> {
                                        val openedPlaylist = state.openedPlaylistId?.let { id ->
                                            state.localPlaylists.find { it.id == id }
                                        }
                                        if (openedPlaylist != null) {
                                            item(key = "playlist_detail_header") {
                                                PlaylistDetailHeader(
                                                    playlist = openedPlaylist,
                                                    onBack = { viewModel.openPlaylist(null) },
                                                    onPlayAll = {
                                                        viewModel.playPlaylist(openedPlaylist, startIndex = 0, shuffle = false)
                                                    },
                                                    onShuffle = {
                                                        viewModel.playPlaylist(openedPlaylist, shuffle = true)
                                                    },
                                                    onAddToQueue = { viewModel.addPlaylistToQueue(openedPlaylist) },
                                                    onAddFiles = {
                                                        pendingAddFilesPlaylistId = openedPlaylist.id
                                                        addFilesToPlaylistLauncher.launch(arrayOf("audio/*", "video/*"))
                                                    },
                                                    onRename = { renamePlaylistTarget = openedPlaylist }
                                                )
                                            }
                                            if (openedPlaylist.items.isEmpty()) {
                                                item {
                                                    EmptyStateCard("Playlist je prázdný. Přidejte soubory tlačítkem výše nebo z knihovny.")
                                                }
                                            } else {
                                                itemsIndexed(openedPlaylist.items) { idx, item ->
                                                    SideListMediaCard(
                                                        item = item,
                                                        isPlaying = isSameMedia(state.currentMedia, item),
                                                        isFavorite = viewModel.isFavorite(item),
                                                        subtitleExtra = null,
                                                        onPlayVideo = {
                                                            viewModel.playPlaylist(
                                                                openedPlaylist,
                                                                startIndex = idx,
                                                                shuffle = false
                                                            )
                                                        },
                                                        onPlayAudio = if (item.isLocal) null else {
                                                            { viewModel.playMedia(item, StreamMode.AUDIO_ONLY) }
                                                        },
                                                        onAddQueue = { viewModel.addToQueue(item) },
                                                        onToggleFav = { viewModel.toggleFavorite(item) },
                                                        onShare = { viewModel.openShareModal(item) },
                                                        onDownload = if (item.isLocal) null else {
                                                            { viewModel.openDownloadModal(item) }
                                                        },
                                                        onRemove = {
                                                            viewModel.removeItemFromPlaylist(openedPlaylist.id, idx)
                                                        }
                                                    )
                                                }
                                            }
                                        } else if (state.localPlaylists.isEmpty()) {
                                            item {
                                                EmptyStateCard("Zatím nemáte žádný playlist. Vytvořte nový nebo naimportujte .m3u / .pls soubor.")
                                            }
                                        } else {
                                            items(state.localPlaylists, key = { it.id }) { playlist ->
                                                LocalPlaylistCard(
                                                    playlist = playlist,
                                                    onOpen = { viewModel.openPlaylist(playlist.id) },
                                                    onPlayAll = {
                                                        viewModel.playPlaylist(playlist, startIndex = 0, shuffle = false)
                                                    },
                                                    onShuffle = {
                                                        viewModel.playPlaylist(playlist, shuffle = true)
                                                    },
                                                    onAddToQueue = { viewModel.addPlaylistToQueue(playlist) },
                                                    onRename = { renamePlaylistTarget = playlist },
                                                    onDelete = { deletePlaylistConfirmTarget = playlist }
                                                )
                                            }
                                        }
                                    }

                                    LibrarySection.DOWNLOADED -> {
                                        if (state.libraryFiles.isEmpty()) {
                                            item { EmptyStateCard("Ve složce Downloads/FFMPEGplaydownloader zatím nic není.") }
                                        } else {
                                            items(state.libraryFiles, key = { it.path }) { file ->
                                                val mediaItem = file.toMediaItem()
                                                LibraryFileCard(
                                                    file = file,
                                                    onPlay = { viewModel.playLocalFile(file) },
                                                    onOpenFfmpeg = { viewModel.openLocalFfmpegDialog(file) },
                                                    onAddToQueue = { viewModel.addToQueue(mediaItem) },
                                                    onAddToPlaylist = { viewModel.openAddToPlaylistDialog(listOf(mediaItem)) },
                                                    onShare = { viewModel.openShareModal(mediaItem) },
                                                    onDelete = { deleteFileConfirmTarget = file }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Studio Equalizer Modal
        if (state.showEqualizerDialog && !state.isInPipMode) {
            EqualizerDialog(
                state = state.equalizerState,
                onDismiss = viewModel::closeEqualizer,
                onToggleEnabled = viewModel::setEqualizerEnabled,
                onSelectPreset = viewModel::selectEqualizerPreset,
                onBandLevelChange = viewModel::updateEqualizerBand,
                onBassBoostChange = viewModel::updateBassBoost,
                onLoudnessToggle = viewModel::setLoudnessEnabled,
                onReset = viewModel::resetEqualizer
            )
        }

        // Sleep Timer, Playback Speed, Repeat & Shuffle Modal
        if (state.showSleepTimerDialog && !state.isInPipMode) {
            SleepTimerAndSpeedDialog(
                playbackSpeed = state.playbackExtras.playbackSpeed,
                repeatMode = state.playbackExtras.repeatMode,
                shuffleEnabled = state.playbackExtras.shuffleEnabled,
                sleepTimerPreset = state.playbackExtras.sleepTimerPreset,
                sleepTimerRemainingSec = state.playbackExtras.sleepTimerRemainingSec,
                onSelectSpeed = viewModel::setPlaybackSpeed,
                onSelectRepeatMode = viewModel::setRepeatMode,
                onToggleShuffle = viewModel::setShuffleEnabled,
                onSelectSleepTimer = viewModel::selectSleepTimer,
                onDismiss = viewModel::closeSleepTimerDialog
            )
        }

        // Download / FFmpeg Conversion Modal
        if (!state.isInPipMode) {
            state.downloadModalTarget?.let { targetItem ->
                DownloadDialog(
                    item = targetItem,
                    onDismiss = viewModel::closeDownloadModal,
                    onStartDownload = { fmt, start, end, embedSubs, loudnorm ->
                        viewModel.startDownload(targetItem, fmt, start, end, embedSubs, loudnorm)
                    }
                )
            }
        }

        // Share, Broadcast, Chromecast & Mirroring Modal
        if (!state.isInPipMode) {
            state.shareModalTarget?.let { targetItem ->
                ShareAndCastDialog(
                    item = targetItem,
                    resolvedStreamUrl = state.shareResolvedVideoUrl,
                    resolvedAudioUrl = state.shareResolvedAudioUrl,
                    isResolvingStream = state.isResolvingShareStream,
                    onDismiss = viewModel::closeShareModal,
                    onRequestResolveStream = { viewModel.resolveShareStreams(targetItem) },
                    onShowStatus = viewModel::showStatusBanner
                )
            }
        }

        // Local FFmpeg Conversion Modal for Library files
        if (!state.isInPipMode) {
            state.localFfmpegJob.targetFile?.let { targetFile ->
                LocalFfmpegDialog(
                    file = targetFile,
                    isProcessing = state.localFfmpegJob.isProcessing,
                    progress = state.localFfmpegJob.progress,
                    statusMessage = state.localFfmpegJob.statusMessage,
                    onDismiss = viewModel::closeLocalFfmpegDialog,
                    onStartProcessing = { action, trimStart, trimEnd ->
                        viewModel.startLocalFfmpegProcessing(targetFile, action, trimStart, trimEnd)
                    }
                )
            }
        }

        // Inline Voice Search Listening Overlay Dialog
        if (state.isVoiceListening && !state.isInPipMode) {
            VoiceSearchDialog(
                partialText = state.voicePartialText,
                rmsNormalized = state.voiceRmsNormalized,
                onStopListening = viewModel::stopVoiceListening,
                onSelectHint = viewModel::selectVoiceHint,
                onSystemFallback = launchSystemVoiceFallback,
                onCancel = viewModel::cancelVoiceListening
            )
        }

        // Optional yt-dlp Cookies Settings Dialog
        if (state.showCookiesDialog && !state.isInPipMode) {
            CookiesSettingsDialog(
                status = state.cookiesStatus,
                feedbackMessage = state.cookiesFeedback,
                onImportUri = viewModel::importCookiesUri,
                onToggleEnabled = viewModel::setCookiesEnabled,
                onClearCookies = viewModel::clearCookies,
                onDismiss = viewModel::closeCookiesDialog
            )
        }

        // In-App README / Help Dialog
        if (state.showReadmeDialog && !state.isInPipMode) {
            ReadmeDialog(
                onDismiss = viewModel::closeReadmeDialog
            )
        }

        // Add to Playlist Dialog
        if (!state.isInPipMode) {
            state.addToPlaylistTarget?.let { targetItems ->
                AddToPlaylistDialog(
                    items = targetItems,
                    playlists = state.localPlaylists,
                    onSelectPlaylist = { playlist ->
                        viewModel.addItemsToPlaylist(playlist.id, targetItems)
                    },
                    onCreateAndAdd = { name ->
                        viewModel.createPlaylist(name, targetItems)
                    },
                    onDismiss = viewModel::closeAddToPlaylistDialog
                )
            }
        }

        // Create New Playlist Dialog
        if (showCreatePlaylistDialog && !state.isInPipMode) {
            PlaylistNameDialog(
                title = "Nový playlist",
                initialName = "",
                confirmLabel = "Vytvořit",
                onConfirm = { name ->
                    showCreatePlaylistDialog = false
                    viewModel.createPlaylist(name)
                },
                onDismiss = { showCreatePlaylistDialog = false }
            )
        }

        // Rename Playlist Dialog
        if (!state.isInPipMode) {
            renamePlaylistTarget?.let { target ->
                PlaylistNameDialog(
                    title = "Přejmenovat playlist",
                    initialName = target.name,
                    confirmLabel = "Uložit",
                    onConfirm = { newName ->
                        renamePlaylistTarget = null
                        viewModel.renamePlaylist(target.id, newName)
                    },
                    onDismiss = { renamePlaylistTarget = null }
                )
            }
        }

        // Clear History Confirmation Dialog
        if (showClearHistoryConfirmDialog && !state.isInPipMode) {
            AlertDialog(
                onDismissRequest = { showClearHistoryConfirmDialog = false },
                containerColor = colors.bgSurface,
                titleContentColor = colors.textPrimary,
                textContentColor = colors.textSecondary,
                icon = {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = colors.accentRed
                    )
                },
                title = {
                    Text(
                        text = "Vymazat historii přehrávání?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                text = {
                    Text(
                        text = "Odstraní všech ${state.history.size} položek z historie přehrávání. Tuto akci nelze vrátit.",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showClearHistoryConfirmDialog = false
                            viewModel.clearHistory()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentRed,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Vymazat historii", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearHistoryConfirmDialog = false }) {
                        Text("Zrušit", fontSize = 12.sp, color = colors.textPrimary)
                    }
                }
            )
        }

        // Clear Favorites Confirmation Dialog
        if (showClearFavoritesConfirmDialog && !state.isInPipMode) {
            AlertDialog(
                onDismissRequest = { showClearFavoritesConfirmDialog = false },
                containerColor = colors.bgSurface,
                titleContentColor = colors.textPrimary,
                textContentColor = colors.textSecondary,
                icon = {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = colors.accentRed
                    )
                },
                title = {
                    Text(
                        text = "Vymazat oblíbené?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                text = {
                    Text(
                        text = "Odstraní všech ${state.favorites.size} položek z oblíbených. Tuto akci nelze vrátit.",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showClearFavoritesConfirmDialog = false
                            viewModel.clearFavorites()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentRed,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Vymazat oblíbené", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearFavoritesConfirmDialog = false }) {
                        Text("Zrušit", fontSize = 12.sp, color = colors.textPrimary)
                    }
                }
            )
        }

        // Delete Playlist Confirmation Dialog
        if (!state.isInPipMode) {
            deletePlaylistConfirmTarget?.let { playlist ->
                AlertDialog(
                    onDismissRequest = { deletePlaylistConfirmTarget = null },
                    containerColor = colors.bgSurface,
                    titleContentColor = colors.textPrimary,
                    textContentColor = colors.textSecondary,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = colors.accentRed
                        )
                    },
                    title = {
                        Text(
                            text = "Smazat playlist?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    },
                    text = {
                        Text(
                            text = "Opravdu chcete smazat playlist '${playlist.name}' (${playlist.items.size} položek)? Soubory v zařízení zůstanou zachovány.",
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                deletePlaylistConfirmTarget = null
                                viewModel.deletePlaylist(playlist.id)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accentRed,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Smazat", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { deletePlaylistConfirmTarget = null }) {
                            Text("Zrušit", fontSize = 12.sp, color = colors.textPrimary)
                        }
                    }
                )
            }
        }

        // Delete Local Downloaded File Confirmation Dialog
        if (!state.isInPipMode) {
            deleteFileConfirmTarget?.let { file ->
                AlertDialog(
                    onDismissRequest = { deleteFileConfirmTarget = null },
                    containerColor = colors.bgSurface,
                    titleContentColor = colors.textPrimary,
                    textContentColor = colors.textSecondary,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = colors.accentRed
                        )
                    },
                    title = {
                        Text(
                            text = "Smazat soubor?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    },
                    text = {
                        Text(
                            text = "Soubor '${file.name}' bude trvale odstraněn ze zařízení. Tuto akci nelze vrátit.",
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                deleteFileConfirmTarget = null
                                viewModel.deleteLocalFile(file)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accentRed,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Smazat", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { deleteFileConfirmTarget = null }) {
                            Text("Zrušit", fontSize = 12.sp, color = colors.textPrimary)
                        }
                    }
                )
            }
        }

        // Graceful App Exit Confirmation Dialog
        if (state.showExitConfirmDialog && !state.isInPipMode) {
            val activeFfmpegCount = if (state.localFfmpegJob.isProcessing) 1 else 0
            val activeTasksSummary = buildList {
                if (activeDownloadCount > 0) add("stahování: $activeDownloadCount")
                if (activeFfmpegCount > 0) add("FFmpeg zpracování: $activeFfmpegCount")
            }.joinToString(", ")

            AlertDialog(
                onDismissRequest = viewModel::dismissExitDialog,
                containerColor = colors.bgSurface,
                titleContentColor = colors.textPrimary,
                textContentColor = colors.textSecondary,
                icon = {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = null,
                        tint = colors.accentRed
                    )
                },
                title = {
                    Text(
                        text = "Ukončit aplikaci?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Zastaví přehrávání, ukončí službu na pozadí a uloží aktuální pozici.",
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                        if (activeTasksSummary.isNotEmpty()) {
                            Text(
                                text = "Aktivní úlohy budou zrušeny ($activeTasksSummary).",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.warningAmber
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::confirmExitApp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentRed,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Ukončit aplikaci", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissExitDialog) {
                        Text("Zrušit", fontSize = 12.sp, color = colors.textPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun TopStudioHeader(
    ytdlpVersion: String,
    ffmpegVersion: String,
    isUpdating: Boolean,
    cookiesStatus: CookiesStatus,
    historyCount: Int,
    onUpdateClick: () -> Unit,
    onCookiesClick: () -> Unit,
    onClearHistoryClick: () -> Unit,
    onReadmeClick: () -> Unit,
    onBuyMeACoffeeClick: () -> Unit,
    onExitClick: () -> Unit
) {
    val colors = AppTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bgSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(colors.accentRed, colors.accentOrange)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "FFMPEG Player",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Menu a nástroje",
                                tint = colors.textPrimary
                            )
                            val dotColor = when {
                                isUpdating -> colors.warningAmber
                                cookiesStatus.hasFile && cookiesStatus.enabled -> colors.successGreen
                                else -> null
                            }
                            if (dotColor != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                            }
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(colors.bgElevated)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "FFmpeg: $ffmpegVersion\nyt-dlp: $ytdlpVersion",
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            },
                            onClick = {},
                            enabled = false
                        )
                        HorizontalDivider(color = colors.border)
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = if (isUpdating) "Aktualizuji yt-dlp..." else "Aktualizovat yt-dlp",
                                    color = colors.textPrimary,
                                    fontSize = 13.sp
                                )
                            },
                            enabled = !isUpdating,
                            onClick = {
                                menuExpanded = false
                                onUpdateClick()
                            }
                        )
                        val cookiesSubtitle = when {
                            cookiesStatus.hasFile && cookiesStatus.enabled -> "Aktivní"
                            cookiesStatus.hasFile && !cookiesStatus.enabled -> "Pozastaveno"
                            else -> "Nenastaveno"
                        }
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = null,
                                    tint = when {
                                        cookiesStatus.hasFile && cookiesStatus.enabled -> colors.successGreen
                                        cookiesStatus.hasFile && !cookiesStatus.enabled -> colors.warningAmber
                                        else -> colors.textPrimary
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Column {
                                    Text("Cookies", color = colors.textPrimary, fontSize = 13.sp)
                                    Text(cookiesSubtitle, color = colors.textSecondary, fontSize = 11.sp)
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onCookiesClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = null,
                                    tint = if (historyCount > 0) colors.accentRed else colors.textSecondary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = "Vymazat historii ($historyCount)",
                                    color = if (historyCount > 0) colors.accentRed else colors.textSecondary.copy(alpha = 0.5f),
                                    fontSize = 13.sp
                                )
                            },
                            enabled = historyCount > 0,
                            onClick = {
                                menuExpanded = false
                                onClearHistoryClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = colors.primaryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text("Nápověda / README", color = colors.textPrimary, fontSize = 13.sp)
                            },
                            onClick = {
                                menuExpanded = false
                                onReadmeClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.LocalCafe,
                                    contentDescription = null,
                                    tint = colors.goldStar,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text("Buy Me a Coffee", color = colors.textPrimary, fontSize = 13.sp)
                            },
                            onClick = {
                                menuExpanded = false
                                onBuyMeACoffeeClick()
                            }
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onExitClick,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .border(
                            1.dp,
                            colors.accentRed.copy(alpha = 0.45f),
                            RoundedCornerShape(50)
                        ),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.accentRed.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                        contentColor = colors.accentRed
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Ukončit aplikaci",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Ukončit",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
        HorizontalDivider(color = colors.border)
    }
}

@Composable
private fun CompactMiniPlayer(
    item: MediaItem,
    isPlaying: Boolean,
    currentPositionMs: Long,
    totalDurationMs: Long,
    onTogglePlayPause: () -> Unit,
    onExpand: () -> Unit
) {
    val colors = AppTheme.colors
    val progress = if (totalDurationMs > 0L) {
        (currentPositionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bgSurface)
    ) {
        HorizontalDivider(color = colors.border)
        LinearProgressIndicator(
            progress = { progress },
            color = colors.primaryBlue,
            trackColor = colors.border,
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExpand)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.bgElevated),
                contentAlignment = Alignment.Center
            ) {
                if (item.thumbnail.isNotBlank()) {
                    AsyncImage(
                        model = item.thumbnail,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = colors.primaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (item.isLocal) "Lokální soubor" else item.channel.ifBlank { item.platform.displayName },
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pozastavit" else "Přehrát",
                    tint = colors.primaryBlue
                )
            }
            IconButton(
                onClick = onExpand,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Rozbalit přehrávač",
                    tint = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(
    state: MainUiState,
    activeDownloadCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = AppTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.border)
        NavigationBar(
            containerColor = colors.bgSurface,
            contentColor = colors.textPrimary
        ) {
            MainTab.entries.forEach { tab ->
                val icon = when (tab) {
                    MainTab.SEARCH -> Icons.Default.Search
                    MainTab.QUEUE -> Icons.AutoMirrored.Filled.QueueMusic
                    MainTab.FAVORITES -> Icons.Default.Star
                    MainTab.HISTORY -> Icons.Default.History
                    MainTab.DOWNLOADS -> Icons.Default.Download
                    MainTab.LIBRARY -> Icons.Default.Folder
                }
                val badgeCount = when (tab) {
                    MainTab.QUEUE -> state.queue.size
                    MainTab.FAVORITES -> state.favorites.size
                    MainTab.HISTORY -> state.history.size
                    MainTab.DOWNLOADS -> activeDownloadCount
                    MainTab.LIBRARY -> computeUniqueLibraryCount(state)
                    MainTab.SEARCH -> 0
                }

                NavigationBarItem(
                    selected = state.selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        if (badgeCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = colors.primaryBlue,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = if (badgeCount > 99) "99+" else "$badgeCount",
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            ) {
                                Icon(icon, contentDescription = tab.title, modifier = Modifier.size(20.dp))
                            }
                        } else {
                            Icon(icon, contentDescription = tab.title, modifier = Modifier.size(20.dp))
                        }
                    },
                    label = {
                        Text(
                            text = tab.title,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.primaryBlue,
                        selectedTextColor = colors.primaryBlue,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textSecondary,
                        indicatorColor = colors.primaryBlue.copy(alpha = if (colors.isDark) 0.14f else 0.12f)
                    )
                )
            }
        }
    }
}

@Composable
private fun CompactCardIconAction(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    borderColor: Color,
    containerColor: Color,
    sizeDp: Int = 34,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun MediaSearchCard(
    item: MediaItem,
    isFavorite: Boolean,
    onPlayVideo: () -> Unit,
    onPlayAudio: () -> Unit,
    onAddQueue: () -> Unit,
    onToggleFav: () -> Unit,
    onShare: () -> Unit,
    onDownload: () -> Unit
) {
    val colors = AppTheme.colors
    val isYtMusic = item.platform == MediaPlatform.YOUTUBE_MUSIC
    val accentBorder = if (isYtMusic) {
        colors.youTubeMusicPink.copy(alpha = 0.55f)
    } else {
        colors.border
    }
    val defaultTapAction = if (isYtMusic && !item.contentKind.equals("Video", ignoreCase = true)) {
        onPlayAudio
    } else {
        onPlayVideo
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgElevated)
            .border(1.dp, accentBorder, RoundedCornerShape(10.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(if (colors.isDark) Color(0xFF080B11) else Color(0xFF1E293B))
                .clickable(onClick = defaultTapAction)
        ) {
            if (item.thumbnail.isNotBlank()) {
                AsyncImage(
                    model = item.thumbnail,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            PlatformBadge(
                platform = item.platform,
                extractor = item.extractor,
                contentKind = item.contentKind,
                solid = true,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            )
            IconButton(
                onClick = onToggleFav,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "Oblíbené",
                    tint = if (isFavorite) Color(0xFFFBBF24) else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (item.durationString.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.Black.copy(alpha = 0.82f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(item.durationString, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                item.title,
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            val viewsStr = formatViews(item.viewCount, isMusic = isYtMusic)
            val meta = listOfNotNull(
                item.channel.takeIf { it.isNotBlank() },
                viewsStr.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            Text(meta, color = colors.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isYtMusic) {
                    Button(
                        onClick = onPlayAudio,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.youTubeMusicPink,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Poslech", fontSize = 12.sp, color = Color.White)
                    }
                    FilledTonalButton(
                        onClick = onPlayVideo,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.bgSurface,
                            contentColor = colors.textPrimary
                        ),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Video", fontSize = 12.sp)
                    }
                } else {
                    Button(
                        onClick = onPlayVideo,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Přehrát", fontSize = 12.sp, color = Color.White)
                    }
                    FilledTonalButton(
                        onClick = onPlayAudio,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.bgSurface,
                            contentColor = colors.textPrimary
                        ),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Zvuk", fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.weight(1f))

                CompactCardIconAction(
                    icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                    contentDescription = "Přidat do fronty",
                    tint = colors.textPrimary,
                    borderColor = colors.border,
                    containerColor = colors.bgSurface,
                    onClick = onAddQueue
                )
                CompactCardIconAction(
                    icon = Icons.Default.Share,
                    contentDescription = "Sdílet",
                    tint = colors.textPrimary,
                    borderColor = colors.border,
                    containerColor = colors.bgSurface,
                    onClick = onShare
                )
                CompactCardIconAction(
                    icon = Icons.Default.Download,
                    contentDescription = "Stáhnout",
                    tint = colors.accentRed,
                    borderColor = colors.accentRed.copy(alpha = 0.45f),
                    containerColor = colors.accentRed.copy(alpha = if (colors.isDark) 0.14f else 0.10f),
                    onClick = onDownload
                )
            }
        }
    }
}

@Composable
private fun SideListMediaCard(
    item: MediaItem,
    isPlaying: Boolean,
    isFavorite: Boolean,
    subtitleExtra: String?,
    onPlayVideo: () -> Unit,
    onPlayAudio: (() -> Unit)?,
    onAddQueue: (() -> Unit)?,
    onToggleFav: (() -> Unit)?,
    onShare: (() -> Unit)?,
    onDownload: (() -> Unit)?,
    onRemove: () -> Unit
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isPlaying) colors.primaryBlue.copy(alpha = if (colors.isDark) 0.14f else 0.10f)
                else colors.bgElevated
            )
            .border(1.dp, if (isPlaying) colors.primaryBlue else colors.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onPlayVideo)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PlatformBadge(
                platform = if (item.isLocal) MediaPlatform.LOCAL else item.platform,
                extractor = item.extractor,
                contentKind = item.contentKind
            )
            IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Odebrat", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
            }
        }
        Text(
            text = (if (isPlaying) "▶ " else "") + item.title,
            color = colors.textPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        val sub = listOfNotNull(
            if (item.isLocal) "Lokální (${item.ext})" else item.channel.takeIf { it.isNotBlank() },
            item.durationString.takeIf { it.isNotBlank() },
            subtitleExtra?.takeIf { it.isNotBlank() }
        ).joinToString(" • ")

        if (sub.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(sub, color = colors.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onPlayVideo,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBlue,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přehrát", fontSize = 11.sp, color = Color.White)
            }

            Spacer(Modifier.weight(1f))

            if (onPlayAudio != null) {
                CompactCardIconAction(
                    icon = Icons.Default.Headphones,
                    contentDescription = "Přehrát zvuk",
                    tint = colors.textPrimary,
                    borderColor = colors.border,
                    containerColor = colors.bgSurface,
                    sizeDp = 32,
                    onClick = onPlayAudio
                )
            }
            if (onAddQueue != null) {
                CompactCardIconAction(
                    icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                    contentDescription = "Přidat do fronty",
                    tint = colors.textPrimary,
                    borderColor = colors.border,
                    containerColor = colors.bgSurface,
                    sizeDp = 32,
                    onClick = onAddQueue
                )
            }
            if (onToggleFav != null) {
                CompactCardIconAction(
                    icon = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "Oblíbené",
                    tint = if (isFavorite) colors.goldStar else colors.textPrimary,
                    borderColor = if (isFavorite) colors.goldStar.copy(alpha = 0.6f) else colors.border,
                    containerColor = colors.bgSurface,
                    sizeDp = 32,
                    onClick = onToggleFav
                )
            }
            if (onShare != null) {
                CompactCardIconAction(
                    icon = Icons.Default.Share,
                    contentDescription = "Sdílet",
                    tint = colors.textPrimary,
                    borderColor = colors.border,
                    containerColor = colors.bgSurface,
                    sizeDp = 32,
                    onClick = onShare
                )
            }
            if (onDownload != null) {
                CompactCardIconAction(
                    icon = Icons.Default.Download,
                    contentDescription = "Stáhnout",
                    tint = colors.accentRed,
                    borderColor = colors.accentRed.copy(alpha = 0.45f),
                    containerColor = colors.accentRed.copy(alpha = if (colors.isDark) 0.14f else 0.10f),
                    sizeDp = 32,
                    onClick = onDownload
                )
            }
        }
    }
}

@Composable
private fun DownloadJobCard(
    job: DownloadJob,
    onPlay: () -> Unit,
    onCancelOrRemove: () -> Unit
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgElevated)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                job.title,
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onCancelOrRemove, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Zrušit/Smazat", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
            }
        }

        Text(
            "Formát: ${job.format.id.uppercase()}${if (job.loudnorm) " • Loudnorm" else ""}",
            color = colors.textSecondary,
            fontSize = 11.sp
        )

        LinearProgressIndicator(
            progress = { (job.progress / 100f).coerceIn(0f, 1f) },
            color = if (job.status == DownloadStatus.ERROR) colors.accentRed else colors.successGreen,
            trackColor = colors.bgHover,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )

        val etaPart = if (job.etaSeconds > 0) " (ETA ${job.etaSeconds}s)" else ""
        Text("${job.message}$etaPart", color = colors.textSecondary, fontSize = 11.sp)

        if (job.status == DownloadStatus.COMPLETED && job.outputFilePath != null) {
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBlue,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přehrát stažený soubor", fontSize = 11.sp, color = Color.White)
            }
        }
    }
}

@Composable
private fun LibraryFileCard(
    file: LocalMediaFile,
    onPlay: () -> Unit,
    onOpenFfmpeg: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgElevated)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onPlay)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (file.isAudio) Icons.Default.MusicNote else Icons.Default.Movie,
                    contentDescription = null,
                    tint = colors.primaryBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    file.name,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(26.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Smazat", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(2.dp))
        Text("${file.ext} • ${formatBytes(file.sizeBytes)}", color = colors.textSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBlue,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přehrát", fontSize = 11.sp, color = Color.White)
            }
            OutlinedButton(
                onClick = onOpenFfmpeg,
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(14.dp), tint = colors.textPrimary)
                Spacer(Modifier.width(4.dp))
                Text("FFmpeg", fontSize = 11.sp, color = colors.textPrimary)
            }
            Spacer(Modifier.weight(1f))
            CompactCardIconAction(
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                contentDescription = "Přidat do fronty",
                tint = colors.textPrimary,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                sizeDp = 32,
                onClick = onAddToQueue
            )
            CompactCardIconAction(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                contentDescription = "Přidat do playlistu",
                tint = colors.textPrimary,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                sizeDp = 32,
                onClick = onAddToPlaylist
            )
            CompactCardIconAction(
                icon = Icons.Default.Share,
                contentDescription = "Sdílet",
                tint = colors.textPrimary,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                sizeDp = 32,
                onClick = onShare
            )
        }
    }
}

@Composable
private fun SearchOptionsStrip(
    selectedSource: SearchSourceFilter,
    smartEnabled: Boolean,
    onSelectSource: (SearchSourceFilter) -> Unit,
    onToggleSmart: () -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp)
            .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchSourceFilter.entries.forEach { source ->
            val selected = selectedSource == source
            val accent = when (source) {
                SearchSourceFilter.YOUTUBE_MUSIC -> colors.youTubeMusicPink
                SearchSourceFilter.YOUTUBE -> colors.youTubeRed
                SearchSourceFilter.ALL -> colors.primaryBlue
            }
            FilterChip(
                selected = selected,
                onClick = { onSelectSource(source) },
                label = {
                    Text(source.shortLabel, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colors.bgSurface,
                    labelColor = colors.textSecondary,
                    selectedContainerColor = accent.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                    selectedLabelColor = colors.textPrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = colors.border,
                    selectedBorderColor = accent
                ),
                modifier = Modifier.height(30.dp)
            )
        }

        FilterChip(
            selected = smartEnabled,
            onClick = onToggleSmart,
            leadingIcon = {
                Icon(
                    Icons.Default.Psychology,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = if (smartEnabled) colors.successGreen else colors.textSecondary
                )
            },
            label = {
                Text(
                    "Chytré",
                    fontSize = 11.sp,
                    fontWeight = if (smartEnabled) FontWeight.SemiBold else FontWeight.Normal
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                containerColor = colors.bgSurface,
                labelColor = colors.textSecondary,
                selectedContainerColor = colors.successGreen.copy(alpha = if (colors.isDark) 0.16f else 0.12f),
                selectedLabelColor = colors.successGreen
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = smartEnabled,
                borderColor = colors.border,
                selectedBorderColor = colors.successGreen
            ),
            modifier = Modifier.height(30.dp)
        )
    }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartSearchPlanCard(
    plan: SearchPlan,
    onSearchLiteral: () -> Unit
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.primaryBlue.copy(alpha = if (colors.isDark) 0.10f else 0.08f))
            .border(1.dp, colors.primaryBlue.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.Psychology,
                    contentDescription = null,
                    tint = colors.primaryBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "Inteligentní analýza dotazu",
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            TextButton(
                onClick = onSearchLiteral,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(26.dp)
            ) {
                Text("Hledat doslova", fontSize = 11.sp, color = colors.textSecondary)
            }
        }
        if (plan.explanation.isNotBlank()) {
            Text(plan.explanation, color = colors.textSecondary, fontSize = 11.sp)
        }
        if (plan.intentBadges.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                plan.intentBadges.forEach { badge ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.bgElevated)
                            .border(1.dp, colors.border, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(badge, color = colors.textPrimary, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformFilterRow(
    selected: ResultPlatformFilter,
    totalCount: Int,
    ytCount: Int,
    ytmCount: Int,
    otherCount: Int,
    onSelect: (ResultPlatformFilter) -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val options = buildList {
            add(ResultPlatformFilter.ALL to "Vše ($totalCount)")
            if (ytmCount > 0 || selected == ResultPlatformFilter.YOUTUBE_MUSIC) {
                add(ResultPlatformFilter.YOUTUBE_MUSIC to "YT Music ($ytmCount)")
            }
            if (ytCount > 0 || selected == ResultPlatformFilter.YOUTUBE) {
                add(ResultPlatformFilter.YOUTUBE to "YouTube ($ytCount)")
            }
            if (otherCount > 0 || selected == ResultPlatformFilter.OTHER) {
                add(ResultPlatformFilter.OTHER to "Web ($otherCount)")
            }
        }
        options.forEach { (filter, label) ->
            val isSelected = selected == filter
            val accent = when (filter) {
                ResultPlatformFilter.YOUTUBE_MUSIC -> colors.youTubeMusicPink
                ResultPlatformFilter.YOUTUBE -> colors.youTubeRed
                ResultPlatformFilter.OTHER -> colors.otherPlatformTeal
                ResultPlatformFilter.ALL -> colors.primaryBlue
            }
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(filter) },
                label = {
                    Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colors.bgSurface,
                    labelColor = colors.textSecondary,
                    selectedContainerColor = accent.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                    selectedLabelColor = colors.textPrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = colors.border,
                    selectedBorderColor = accent
                ),
                modifier = Modifier.height(30.dp)
            )
        }
    }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchQuickTagsCard(onSelectTag: (String) -> Unit) {
    val colors = AppTheme.colors
    val tags = listOf(
        "Klidná hudba bez slov" to "chci si pustit klidnou hudbu na soustředění bez slov",
        "Mix do fitka" to "energický mix do fitka na youtube music",
        "Kabát na YT Music" to "najdi mi písničky od Kabát na youtube music",
        "Vesmír CZ titulky" to "dokument o vesmíru 4k s českými titulky"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgSurface)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Hledejte přirozeným jazykem nebo vložte odkaz z YouTube či YouTube Music:",
            color = colors.textSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tags.forEach { (label, query) ->
                FilledTonalButton(
                    onClick = { onSelectTag(query) },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.bgElevated,
                        contentColor = colors.textPrimary
                    )
                ) {
                    Text(label, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, badge: String) {
    val colors = AppTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.bgElevated)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(badge, color = colors.textSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun LoadingCard(text: String) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgSurface)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = colors.primaryBlue)
        Spacer(Modifier.height(10.dp))
        Text(text, color = colors.textSecondary, fontSize = 13.sp)
    }
}

@Composable
private fun EmptyStateCard(message: String) {
    val colors = AppTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgSurface)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = colors.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

private fun formatViews(views: Long?, isMusic: Boolean = false): String {
    if (views == null || views <= 0L) return ""
    val noun = if (isMusic) "přehrání" else "zhlédnutí"
    return when {
        views >= 1_000_000L -> String.format(Locale("cs", "CZ"), "%.1fM %s", views / 1_000_000.0, noun)
        views >= 1_000L -> String.format(Locale("cs", "CZ"), "%.1fK %s", views / 1_000.0, noun)
        else -> "$views $noun"
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB")
    var value = bytes.toDouble()
    var idx = 0
    while (value >= 1024.0 && idx < units.lastIndex) {
        value /= 1024.0
        idx++
    }
    return String.format(Locale("cs", "CZ"), "%.1f %s", value, units[idx])
}

private fun formatPlayedAt(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
    val now = Calendar.getInstance()
    val isToday = cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
        cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
    val timeStr = SimpleDateFormat("HH:mm", Locale("cs", "CZ")).format(Date(epochMs))
    if (isToday) return "Dnes $timeStr"
    val dateStr = SimpleDateFormat("d. M.", Locale("cs", "CZ")).format(Date(epochMs))
    return "$dateStr $timeStr"
}

@OptIn(UnstableApi::class)
@Composable
private fun PipPlayerSurface(
    state: MainUiState,
    exoPlayer: ExoPlayer
) {
    val current = state.currentMedia
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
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
            },
            modifier = Modifier.fillMaxSize()
        )

        if (current != null && ((state.streamMode == StreamMode.AUDIO_ONLY && !current.isLocal) || current.isLocalAudio())) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0E17)),
                contentAlignment = Alignment.Center
            ) {
                if (current.thumbnail.isNotBlank()) {
                    AsyncImage(
                        model = current.thumbnail,
                        contentDescription = current.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

private fun isSameMedia(a: MediaItem?, b: MediaItem): Boolean {
    if (a == null) return false
    return if (a.isLocal || b.isLocal) {
        a.isLocal && b.isLocal && a.localPath == b.localPath
    } else {
        a.url == b.url
    }
}

private fun computeUniqueLibraryCount(state: MainUiState): Int {
    val keys = HashSet<String>()
    fun addFile(file: LocalMediaFile) {
        keys.add("${file.name.lowercase(Locale.ROOT)}|${file.sizeBytes}")
    }
    state.deviceMediaFiles.forEach(::addFile)
    state.libraryFiles.forEach(::addFile)
    state.savedSafFolders.forEach { folder ->
        folder.items.forEach(::addFile)
    }
    return keys.size
}

private fun requiredMediaPermissions(): Array<String> {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.READ_MEDIA_VIDEO
        )
    } else {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}

private fun hasDeviceMediaPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
    } else {
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceSearchDialog(
    partialText: String,
    rmsNormalized: Float,
    onStopListening: () -> Unit,
    onSelectHint: (String) -> Unit,
    onSystemFallback: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = AppTheme.colors
    val animatedRms by animateFloatAsState(
        targetValue = rmsNormalized.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 90),
        label = "voiceRmsScale"
    )
    val hintExamples = remember {
        listOf(
            "Pusť rovnou klidný jazz",
            "Najdi písničky od Kabát na YT Music",
            "Dokument o vesmíru s českými titulky",
            "Energický mix do fitka"
        )
    }

    Dialog(onDismissRequest = onCancel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.bgSurface)
                .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hlasové vyhledávání",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.accentRed.copy(alpha = if (colors.isDark) 0.18f else 0.12f))
                        .border(1.dp, colors.accentRed.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "● Poslouchám (CZ)",
                        color = colors.accentRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clickable(onClick = onStopListening),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .graphicsLayer {
                            val ringScale = 1f + animatedRms * 0.45f
                            scaleX = ringScale
                            scaleY = ringScale
                        }
                        .clip(CircleShape)
                        .background(colors.primaryBlue.copy(alpha = 0.22f + animatedRms * 0.18f))
                )
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .graphicsLayer {
                            val micScale = 1f + animatedRms * 0.14f
                            scaleX = micScale
                            scaleY = micScale
                        }
                        .clip(CircleShape)
                        .background(colors.primaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (animatedRms > 0.15f) Icons.Default.GraphicEq else Icons.Default.Mic,
                        contentDescription = "Dokončit hlasový vstup",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Text(
                text = if (partialText.isNotBlank()) partialText else "Řekněte dotaz přirozeným jazykem...",
                color = if (partialText.isNotBlank()) colors.textPrimary else colors.textSecondary,
                fontSize = if (partialText.isNotBlank()) 15.sp else 13.sp,
                fontWeight = if (partialText.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.bgElevated)
                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Příklady příkazů (klepnutím vyzkoušejte):",
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hintExamples.forEach { example ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.bgElevated)
                                .border(1.dp, colors.border, RoundedCornerShape(50))
                                .clickable { onSelectHint(example) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = example,
                                color = colors.textPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onSystemFallback,
                    border = BorderStroke(1.dp, colors.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        "Systémový mikrofon",
                        fontSize = 12.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.bgElevated,
                        contentColor = colors.textPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Zrušit", fontSize = 12.sp, color = colors.textPrimary, maxLines = 1)
                }
            }
        }
    }
}
