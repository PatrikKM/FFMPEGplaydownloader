package com.ffmpegplaydownloader.app.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ffmpegplaydownloader.app.model.LibrarySection
import com.ffmpegplaydownloader.app.model.LocalMediaFile
import com.ffmpegplaydownloader.app.model.LocalMediaFolder
import com.ffmpegplaydownloader.app.model.LocalMediaTypeFilter
import com.ffmpegplaydownloader.app.model.LocalPlaylist
import com.ffmpegplaydownloader.app.model.MediaItem
import com.ffmpegplaydownloader.app.ui.theme.AppTheme
import java.util.Locale

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryQuickActionsBar(
    onPickFiles: () -> Unit,
    onPickFolder: () -> Unit,
    onImportPlaylist: () -> Unit,
    onCreatePlaylist: () -> Unit
) {
    val colors = AppTheme.colors
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledTonalButton(
            onClick = onPickFiles,
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            modifier = Modifier.height(34.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.primaryBlue.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                contentColor = colors.primaryBlue
            )
        ) {
            Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Vybrat soubory", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        FilledTonalButton(
            onClick = onPickFolder,
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            modifier = Modifier.height(34.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.bgElevated,
                contentColor = colors.textPrimary
            )
        ) {
            Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Přidat složku", fontSize = 12.sp)
        }

        FilledTonalButton(
            onClick = onImportPlaylist,
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            modifier = Modifier.height(34.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.bgElevated,
                contentColor = colors.textPrimary
            )
        ) {
            Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Import M3U/PLS", fontSize = 12.sp)
        }

        OutlinedButton(
            onClick = onCreatePlaylist,
            border = BorderStroke(1.dp, colors.border),
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
            modifier = Modifier.height(34.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Nový playlist", fontSize = 12.sp, color = colors.textPrimary)
        }
    }
}

@Composable
fun LibrarySectionChips(
    selected: LibrarySection,
    deviceCount: Int,
    folderCount: Int,
    playlistCount: Int,
    downloadedCount: Int,
    onSelect: (LibrarySection) -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LibrarySection.entries.forEach { section ->
            val count = when (section) {
                LibrarySection.DEVICE_FILES -> deviceCount
                LibrarySection.FOLDERS -> folderCount
                LibrarySection.PLAYLISTS -> playlistCount
                LibrarySection.DOWNLOADED -> downloadedCount
            }
            val isSelected = selected == section
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(section) },
                label = {
                    Text(
                        "${section.label} ($count)",
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colors.bgSurface,
                    labelColor = colors.textSecondary,
                    selectedContainerColor = colors.primaryBlue.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                    selectedLabelColor = colors.primaryBlue
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = colors.border,
                    selectedBorderColor = colors.primaryBlue
                ),
                modifier = Modifier.height(32.dp)
            )
        }
    }
}

@Composable
fun LibraryFilterControls(
    query: String,
    mediaTypeFilter: LocalMediaTypeFilter,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onSelectType: (LocalMediaTypeFilter) -> Unit
) {
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    "Filtrovat podle názvu nebo složky...",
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
                val canClear = query.isNotEmpty()
                IconButton(
                    onClick = onClearQuery,
                    enabled = canClear
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (canClear) colors.bgHover else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Vymazat filtr",
                            tint = if (canClear) colors.textPrimary else colors.textSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            },
            singleLine = true,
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
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LocalMediaTypeFilter.entries.forEach { filter ->
                val isSelected = mediaTypeFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectType(filter) },
                    label = {
                        Text(
                            filter.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = colors.bgSurface,
                        labelColor = colors.textSecondary,
                        selectedContainerColor = colors.primaryBlue.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                        selectedLabelColor = colors.primaryBlue
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = colors.border,
                        selectedBorderColor = colors.primaryBlue
                    ),
                    modifier = Modifier.height(28.dp)
                )
            }
        }
    }
}

@Composable
fun LocalFolderCard(
    folder: LocalMediaFolder,
    onOpen: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onAddToQueue: () -> Unit,
    onSaveAsPlaylist: () -> Unit,
    onRemoveSafFolder: (() -> Unit)?
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgElevated)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onOpen)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.primaryBlue.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = colors.primaryBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val counts = buildList {
                    if (folder.audioCount > 0) add("${folder.audioCount} audio")
                    if (folder.videoCount > 0) add("${folder.videoCount} video")
                    if (isEmpty()) add("${folder.itemCount} položek")
                }.joinToString(" • ")
                val subtitle = if (folder.pathLabel.isNotBlank()) "$counts • ${folder.pathLabel}" else counts
                Text(
                    text = subtitle,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onRemoveSafFolder != null) {
                IconButton(onClick = onRemoveSafFolder, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Odebrat složku",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Otevřít složku",
                    tint = colors.textSecondary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onPlayAll,
                enabled = folder.items.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBlue,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přehrát vše", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = onShuffle,
                enabled = folder.items.isNotEmpty(),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Náhodně", fontSize = 11.sp, color = colors.textPrimary)
            }
            Spacer(Modifier.weight(1f))
            SmallLibraryIconButton(
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                contentDescription = "Přidat složku do fronty",
                tint = colors.textPrimary,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                onClick = onAddToQueue
            )
            SmallLibraryIconButton(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                contentDescription = "Uložit složku jako playlist",
                tint = colors.primaryBlue,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                onClick = onSaveAsPlaylist
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FolderDetailHeader(
    folder: LocalMediaFolder,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onAddToQueue: () -> Unit,
    onSaveAsPlaylist: () -> Unit
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgSurface)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Zpět na složky",
                    tint = colors.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${folder.itemCount} položek${if (folder.pathLabel.isNotBlank()) " • ${folder.pathLabel}" else ""}",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onPlayAll,
                enabled = folder.items.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBlue, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přehrát vše", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = onShuffle,
                enabled = folder.items.isNotEmpty(),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Náhodně", fontSize = 11.sp, color = colors.textPrimary)
            }
            OutlinedButton(
                onClick = onAddToQueue,
                enabled = folder.items.isNotEmpty(),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Do fronty", fontSize = 11.sp, color = colors.textPrimary)
            }
            OutlinedButton(
                onClick = onSaveAsPlaylist,
                enabled = folder.items.isNotEmpty(),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Jako playlist", fontSize = 11.sp, color = colors.primaryBlue)
            }
        }
    }
}

@Composable
fun LocalPlaylistCard(
    playlist: LocalPlaylist,
    onOpen: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onAddToQueue: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgElevated)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onOpen)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.youTubeMusicPink.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                    contentDescription = null,
                    tint = colors.youTubeMusicPink,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.items.size} skladeb / videí",
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = onRename, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Přejmenovat", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Smazat playlist", tint = colors.accentRed, modifier = Modifier.size(16.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onPlayAll,
                enabled = playlist.items.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBlue, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přehrát", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = onShuffle,
                enabled = playlist.items.isNotEmpty(),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Náhodně", fontSize = 11.sp, color = colors.textPrimary)
            }
            Spacer(Modifier.weight(1f))
            SmallLibraryIconButton(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                contentDescription = "Přidat playlist do fronty",
                tint = colors.textPrimary,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                onClick = onAddToQueue
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaylistDetailHeader(
    playlist: LocalPlaylist,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddFiles: () -> Unit,
    onRename: () -> Unit
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.bgSurface)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zpět na playlisty", tint = colors.textPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.items.size} položek",
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = onRename, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Přejmenovat", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onPlayAll,
                enabled = playlist.items.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBlue, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přehrát vše", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = onShuffle,
                enabled = playlist.items.isNotEmpty(),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Náhodně", fontSize = 11.sp, color = colors.textPrimary)
            }
            OutlinedButton(
                onClick = onAddToQueue,
                enabled = playlist.items.isNotEmpty(),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Do fronty", fontSize = 11.sp, color = colors.textPrimary)
            }
            FilledTonalButton(
                onClick = onAddFiles,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.bgElevated,
                    contentColor = colors.primaryBlue
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přidat soubory", fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun DeviceMediaFileCard(
    file: LocalMediaFile,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleFav: () -> Unit,
    onShare: () -> Unit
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
            .clickable(onClick = onPlay)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (file.isAudio) Icons.Default.MusicNote else Icons.Default.Movie,
                contentDescription = null,
                tint = if (file.isAudio) colors.youTubeMusicPink else colors.primaryBlue,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = (if (isPlaying) "▶ " else "") + file.name,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = buildList {
                    if (file.ext.isNotBlank()) add(file.ext)
                    if (file.durationMs > 0L) add(formatLocalMetaDuration(file.durationMs / 1000L))
                    if (file.sizeBytes > 0L) add(formatLocalMetaBytes(file.sizeBytes))
                    if (file.folderName.isNotBlank()) add(file.folderName)
                }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBlue, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Přehrát", fontSize = 11.sp)
            }
            Spacer(Modifier.weight(1f))
            SmallLibraryIconButton(
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                contentDescription = "Přidat do fronty",
                tint = colors.textPrimary,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                onClick = onAddToQueue
            )
            SmallLibraryIconButton(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                contentDescription = "Přidat do playlistu",
                tint = colors.textPrimary,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                onClick = onAddToPlaylist
            )
            SmallLibraryIconButton(
                icon = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = "Oblíbené",
                tint = if (isFavorite) colors.goldStar else colors.textPrimary,
                borderColor = if (isFavorite) colors.goldStar.copy(alpha = 0.6f) else colors.border,
                containerColor = colors.bgSurface,
                onClick = onToggleFav
            )
            SmallLibraryIconButton(
                icon = Icons.Default.Share,
                contentDescription = "Sdílet",
                tint = colors.textPrimary,
                borderColor = colors.border,
                containerColor = colors.bgSurface,
                onClick = onShare
            )
        }
    }
}

@Composable
fun AddToPlaylistDialog(
    items: List<MediaItem>,
    playlists: List<LocalPlaylist>,
    onSelectPlaylist: (LocalPlaylist) -> Unit,
    onCreateAndAdd: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    var newName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.bgSurface)
                .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Přidat do playlistu",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = if (items.size == 1) items.first().title else "${items.size} položek",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Zavřít", tint = colors.textSecondary)
                }
            }

            if (playlists.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    playlists.forEach { playlist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.bgElevated)
                                .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                                .clickable { onSelectPlaylist(playlist) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlaylistAddCheck,
                                    contentDescription = null,
                                    tint = colors.primaryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = playlist.name,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${playlist.items.size}",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                HorizontalDivider(color = colors.border)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = {
                        Text("Název nového playlistu...", fontSize = 12.sp, color = colors.textSecondary)
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primaryBlue,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedContainerColor = colors.bgElevated,
                        unfocusedContainerColor = colors.bgElevated
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onCreateAndAdd(newName.ifBlank { "Nový playlist" }) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBlue, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Vytvořit", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun PlaylistNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    var name by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSurface,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = {
                    Text("Název playlistu...", fontSize = 13.sp, color = colors.textSecondary)
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primaryBlue,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedContainerColor = colors.bgElevated,
                    unfocusedContainerColor = colors.bgElevated
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryBlue, contentColor = Color.White)
            ) {
                Text(confirmLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Zrušit", fontSize = 12.sp, color = colors.textPrimary)
            }
        }
    )
}

@Composable
private fun SmallLibraryIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    borderColor: Color,
    containerColor: Color,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(32.dp)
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

private fun formatLocalMetaDuration(sec: Long): String {
    if (sec <= 0L) return ""
    val s = sec % 60
    val m = (sec / 60) % 60
    val h = sec / 3600
    return if (h > 0) {
        String.format(Locale("cs", "CZ"), "%d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale("cs", "CZ"), "%d:%02d", m, s)
    }
}

private fun formatLocalMetaBytes(bytes: Long): String {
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
