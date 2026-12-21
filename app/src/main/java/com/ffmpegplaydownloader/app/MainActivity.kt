package com.ffmpegplaydownloader.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.ffmpegplaydownloader.app.player.PipHelper
import com.ffmpegplaydownloader.app.ui.components.MainScreen
import com.ffmpegplaydownloader.app.ui.theme.AppTheme
import com.ffmpegplaydownloader.app.ui.theme.FfmpegPlayDownloaderTheme
import com.ffmpegplaydownloader.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    var onPipModeChanged: ((Boolean) -> Unit)? = null
    var shouldAutoEnterPip: () -> Boolean = { false }
    var isVideoPipMode: () -> Boolean = { false }

    var isInPipMode: Boolean = false
        private set

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.refreshLibrary()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestRuntimePermissions()
        if (savedInstanceState == null) {
            handleIncomingShareIntent(intent)
        }

        onPipModeChanged = { inPip -> viewModel.setPipMode(inPip) }
        shouldAutoEnterPip = { viewModel.canAutoEnterPip() }
        isVideoPipMode = { viewModel.isVideoPipMode() }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            isInPipMode = isInPictureInPictureMode
            viewModel.setPipMode(isInPictureInPictureMode)
        }

        setContent {
            val darkTheme = isSystemInDarkTheme()
            FfmpegPlayDownloaderTheme(darkTheme = darkTheme) {
                val view = LocalView.current
                val colors = AppTheme.colors
                if (!view.isInEditMode) {
                    SideEffect {
                        val activityWindow = this@MainActivity.window
                        @Suppress("DEPRECATION")
                        activityWindow.statusBarColor = colors.bgMain.toArgb()
                        @Suppress("DEPRECATION")
                        activityWindow.navigationBarColor = if (!darkTheme && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                            Color(0xFF0F172A).toArgb()
                        } else {
                            colors.bgSurface.toArgb()
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            activityWindow.isNavigationBarContrastEnforced = false
                        }
                        val insetsController = WindowCompat.getInsetsController(activityWindow, view)
                        insetsController.isAppearanceLightStatusBars = !darkTheme
                        insetsController.isAppearanceLightNavigationBars = !darkTheme
                    }
                }
                MainScreen(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingShareIntent(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && shouldAutoEnterPip()) {
            PipHelper.enterPip(this, isVideoMode = isVideoPipMode())
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
        onPipModeChanged?.invoke(isInPictureInPictureMode)
    }

    fun enterPipMode(isVideoMode: Boolean = isVideoPipMode()): Boolean {
        return PipHelper.enterPip(this, isVideoMode = isVideoMode)
    }

    private fun handleIncomingShareIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_VIEW -> {
                intent.data?.let { uri ->
                    viewModel.openExternalMediaUris(listOf(uri))
                }
            }
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
                    if (!sharedText.isNullOrBlank()) {
                        val urlMatch = Regex("""https?://\S+""").find(sharedText)?.value ?: sharedText
                        viewModel.search(queryOverride = urlMatch)
                    }
                } else {
                    val streamUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(Intent.EXTRA_STREAM)
                    }
                    if (streamUri != null) {
                        viewModel.openExternalMediaUris(listOf(streamUri))
                    }
                }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val uris = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                }
                if (!uris.isNullOrEmpty()) {
                    viewModel.openExternalMediaUris(uris)
                }
            }
        }
    }

    private fun requestRuntimePermissions() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                needed += Manifest.permission.POST_NOTIFICATIONS
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED) {
                needed += Manifest.permission.READ_MEDIA_VIDEO
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                needed += Manifest.permission.READ_MEDIA_AUDIO
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                needed += Manifest.permission.READ_EXTERNAL_STORAGE
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                needed += Manifest.permission.READ_EXTERNAL_STORAGE
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                needed += Manifest.permission.WRITE_EXTERNAL_STORAGE
            }
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }
}
