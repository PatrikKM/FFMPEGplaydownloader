package com.ffmpegplaydownloader.app.data

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.ffmpegplaydownloader.app.model.LOCAL_AUDIO_EXTENSIONS
import com.ffmpegplaydownloader.app.model.LOCAL_VIDEO_EXTENSIONS
import com.ffmpegplaydownloader.app.model.LocalMediaFile
import com.ffmpegplaydownloader.app.model.LocalMediaFolder
import com.ffmpegplaydownloader.app.model.MediaItem
import com.ffmpegplaydownloader.app.model.MediaPlatform
import com.ffmpegplaydownloader.app.model.toMediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class DeviceMediaScanResult(
    val files: List<LocalMediaFile>,
    val folders: List<LocalMediaFolder>
)

data class ParsedPlaylistResult(
    val name: String,
    val items: List<MediaItem>,
    val unresolvedCount: Int
)

class LocalMediaRepository(private val context: Context) {

    suspend fun scanDeviceMedia(): DeviceMediaScanResult = withContext(Dispatchers.IO) {
        val bucketFiles = LinkedHashMap<String, MutableList<LocalMediaFile>>()
        val bucketNames = LinkedHashMap<String, String>()
        val bucketPaths = LinkedHashMap<String, String>()
        val allFiles = mutableListOf<LocalMediaFile>()

        queryMediaStoreCollection(
            collectionUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            isAudio = true,
            allFiles = allFiles,
            bucketFiles = bucketFiles,
            bucketNames = bucketNames,
            bucketPaths = bucketPaths
        )
        queryMediaStoreCollection(
            collectionUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            isAudio = false,
            allFiles = allFiles,
            bucketFiles = bucketFiles,
            bucketNames = bucketNames,
            bucketPaths = bucketPaths
        )

        val folders = bucketFiles.entries
            .map { (bucketKey, items) ->
                val sortedItems = items.sortedWith { a, b -> compareNatural(a.name, b.name) }
                val audioCount = sortedItems.count { it.isAudio }
                val videoCount = sortedItems.size - audioCount
                LocalMediaFolder(
                    id = "mediastore:$bucketKey",
                    name = bucketNames[bucketKey].orEmpty().ifBlank { "Neznámá složka" },
                    pathLabel = bucketPaths[bucketKey].orEmpty(),
                    itemCount = sortedItems.size,
                    audioCount = audioCount,
                    videoCount = videoCount,
                    treeUri = null,
                    items = sortedItems
                )
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

        val sortedAllFiles = allFiles.sortedByDescending { it.lastModified }
        DeviceMediaScanResult(files = sortedAllFiles, folders = folders)
    }

    private fun queryMediaStoreCollection(
        collectionUri: Uri,
        isAudio: Boolean,
        allFiles: MutableList<LocalMediaFile>,
        bucketFiles: MutableMap<String, MutableList<LocalMediaFile>>,
        bucketNames: MutableMap<String, String>,
        bucketPaths: MutableMap<String, String>
    ) {
        val projection = buildList {
            add(MediaStore.MediaColumns._ID)
            add(MediaStore.MediaColumns.DISPLAY_NAME)
            add(MediaStore.MediaColumns.SIZE)
            add(MediaStore.MediaColumns.DATE_MODIFIED)
            add(MediaStore.MediaColumns.DURATION)
            add(MediaStore.MediaColumns.BUCKET_ID)
            add(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.MediaColumns.RELATIVE_PATH)
            } else {
                @Suppress("DEPRECATION")
                add(MediaStore.MediaColumns.DATA)
            }
        }.toTypedArray()

        val sortOrder = "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"

        try {
            context.contentResolver.query(collectionUri, projection, null, null, sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndex(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE)
                val modCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED)
                val durCol = cursor.getColumnIndex(MediaStore.MediaColumns.DURATION)
                val bucketIdCol = cursor.getColumnIndex(MediaStore.MediaColumns.BUCKET_ID)
                val bucketNameCol = cursor.getColumnIndex(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
                val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
                } else {
                    -1
                }
                @Suppress("DEPRECATION")
                val dataCol = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                } else {
                    -1
                }

                while (cursor.moveToNext()) {
                    if (idCol < 0) continue
                    val id = cursor.getLong(idCol)
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else ""
                    if (displayName.isBlank()) continue

                    val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                    val modifiedSec = if (modCol >= 0) cursor.getLong(modCol).coerceAtLeast(0L) else 0L
                    val durationMs = if (durCol >= 0) cursor.getLong(durCol).coerceAtLeast(0L) else 0L
                    val bucketIdRaw = if (bucketIdCol >= 0) cursor.getString(bucketIdCol).orEmpty() else ""
                    val bucketDisplay = if (bucketNameCol >= 0) cursor.getString(bucketNameCol).orEmpty() else ""

                    val relPathRaw = when {
                        relPathCol >= 0 -> cursor.getString(relPathCol).orEmpty().trimEnd('/')
                        dataCol >= 0 -> File(cursor.getString(dataCol).orEmpty()).parent.orEmpty()
                        else -> ""
                    }
                    val folderDisplayName = bucketDisplay.ifBlank {
                        relPathRaw.substringAfterLast('/').ifBlank { "Zařízení" }
                    }
                    val bucketKey = bucketIdRaw.ifBlank { relPathRaw.ifBlank { folderDisplayName } }

                    val ext = displayName.substringAfterLast('.', "")
                        .ifBlank { if (isAudio) "MP3" else "MP4" }
                        .uppercase(Locale.ROOT)

                    val contentUri = ContentUris.withAppendedId(collectionUri, id).toString()
                    val item = LocalMediaFile(
                        name = displayName,
                        path = contentUri,
                        sizeBytes = sizeBytes,
                        lastModified = modifiedSec * 1000L,
                        ext = ext,
                        isAudio = isAudio,
                        durationMs = durationMs,
                        folderName = folderDisplayName,
                        isContentUri = true
                    )
                    allFiles.add(item)
                    bucketFiles.getOrPut(bucketKey) { mutableListOf() }.add(item)
                    bucketNames.putIfAbsent(bucketKey, folderDisplayName)
                    if (relPathRaw.isNotBlank()) {
                        bucketPaths.putIfAbsent(bucketKey, relPathRaw)
                    }
                }
            }
        } catch (_: SecurityException) {
            // Permission not granted yet
        } catch (_: Exception) {
        }
    }

    suspend fun resolvePickedDocuments(uris: List<Uri>): List<LocalMediaFile> = withContext(Dispatchers.IO) {
        uris.mapNotNull { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val (displayName, sizeBytes) = queryOpenableMeta(uri)
            val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
            val resolvedName = displayName.ifBlank {
                uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "Vybraný soubor" } ?: "Vybraný soubor"
            }
            val extLower = resolvedName.substringAfterLast('.', "").lowercase(Locale.ROOT)
            val isAudio = mime.startsWith("audio/", ignoreCase = true) || extLower in LOCAL_AUDIO_EXTENSIONS
            val isVideo = mime.startsWith("video/", ignoreCase = true) || extLower in LOCAL_VIDEO_EXTENSIONS
            if (!isAudio && !isVideo && uri.scheme == "content" && mime.isNotBlank() && !mime.equals("application/octet-stream", ignoreCase = true)) {
                return@mapNotNull null
            }
            val resolvedExt = extLower.ifBlank { if (isAudio) "MP3" else "MP4" }.uppercase(Locale.ROOT)
            LocalMediaFile(
                name = resolvedName,
                path = uri.toString(),
                sizeBytes = sizeBytes,
                lastModified = System.currentTimeMillis(),
                ext = resolvedExt,
                isAudio = isAudio,
                durationMs = 0L,
                folderName = "Vybraný soubor",
                isContentUri = true
            )
        }
    }

    suspend fun scanDocumentTreeFolder(treeUri: Uri): LocalMediaFolder? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?: return@withContext null

        val rootFolderName = queryDocumentDisplayName(treeUri, rootDocId)
            ?: rootDocId.substringAfterLast(':').substringAfterLast('/').ifBlank { "Vybraná složka" }

        val collected = mutableListOf<LocalMediaFile>()
        val visitedDocIds = HashSet<String>()

        fun traverse(parentDocId: String, currentFolderName: String, depth: Int) {
            if (depth > MAX_TREE_DEPTH || collected.size >= MAX_TREE_FILES) return
            if (!visitedDocIds.add(parentDocId)) return

            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            )

            try {
                context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                    val modCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                    while (cursor.moveToNext() && collected.size < MAX_TREE_FILES) {
                        if (idCol < 0) continue
                        val docId = cursor.getString(idCol).orEmpty()
                        if (docId.isBlank()) continue
                        val name = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else docId
                        val mime = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""

                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            traverse(docId, name.ifBlank { currentFolderName }, depth + 1)
                            continue
                        }

                        val extLower = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                        val isAudio = mime.startsWith("audio/", ignoreCase = true) || extLower in LOCAL_AUDIO_EXTENSIONS
                        val isVideo = mime.startsWith("video/", ignoreCase = true) || extLower in LOCAL_VIDEO_EXTENSIONS
                        if (!isAudio && !isVideo) continue

                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId).toString()
                        val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                        val lastMod = if (modCol >= 0) cursor.getLong(modCol).coerceAtLeast(0L) else 0L
                        val ext = extLower.ifBlank { if (isAudio) "MP3" else "MP4" }.uppercase(Locale.ROOT)

                        collected.add(
                            LocalMediaFile(
                                name = name,
                                path = docUri,
                                sizeBytes = sizeBytes,
                                lastModified = lastMod,
                                ext = ext,
                                isAudio = isAudio,
                                durationMs = 0L,
                                folderName = currentFolderName,
                                isContentUri = true
                            )
                        )
                    }
                }
            } catch (_: SecurityException) {
            } catch (_: Exception) {
            }
        }

        traverse(rootDocId, rootFolderName, 0)

        val sorted = collected.sortedWith { a, b ->
            val folderCmp = compareNatural(a.folderName, b.folderName)
            if (folderCmp != 0) folderCmp else compareNatural(a.name, b.name)
        }
        val audioCount = sorted.count { it.isAudio }
        val videoCount = sorted.size - audioCount

        LocalMediaFolder(
            id = treeUri.toString(),
            name = rootFolderName,
            pathLabel = "Přidaná složka",
            itemCount = sorted.size,
            audioCount = audioCount,
            videoCount = videoCount,
            treeUri = treeUri.toString(),
            items = sorted
        )
    }

    suspend fun parsePlaylistFile(
        uri: Uri,
        knownFiles: List<LocalMediaFile>
    ): ParsedPlaylistResult = withContext(Dispatchers.IO) {
        val (displayName, _) = queryOpenableMeta(uri)
        val playlistName = displayName
            .substringBeforeLast('.')
            .ifBlank { "Importovaný playlist" }

        val rawText = try {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            }.orEmpty()
        } catch (_: Exception) {
            ""
        }

        if (rawText.isBlank()) {
            return@withContext ParsedPlaylistResult(
                name = playlistName,
                items = emptyList(),
                unresolvedCount = 0
            )
        }

        val knownByName = knownFiles.groupBy { it.name.lowercase(Locale.ROOT) }
        val isPls = displayName.endsWith(".pls", ignoreCase = true) ||
            rawText.lineSequence().any { it.trim().equals("[playlist]", ignoreCase = true) }

        val entries = if (isPls) {
            parsePlsEntries(rawText)
        } else {
            parseM3uEntries(rawText)
        }

        val resolvedItems = mutableListOf<MediaItem>()
        var unresolved = 0

        for ((rawLocation, optionalTitle, optionalDurationSec) in entries) {
            val loc = rawLocation.trim()
            if (loc.isEmpty()) continue

            when {
                loc.startsWith("http://", ignoreCase = true) ||
                    loc.startsWith("https://", ignoreCase = true) -> {
                    val title = optionalTitle.ifBlank {
                        loc.substringAfterLast('/').substringBefore('?').ifBlank { loc }
                    }
                    resolvedItems.add(
                        MediaItem(
                            id = loc,
                            title = title,
                            url = loc,
                            channel = playlistName,
                            durationSec = optionalDurationSec,
                            extractor = "Playlist",
                            platform = MediaPlatform.OTHER,
                            isLocal = false
                        )
                    )
                }

                loc.startsWith("content://", ignoreCase = true) -> {
                    val fileUri = Uri.parse(loc)
                    val (docName, _) = queryOpenableMeta(fileUri)
                    val fileName = docName.ifBlank { optionalTitle.ifBlank { "Lokální položka" } }
                    val extLower = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    val isAudio = extLower in LOCAL_AUDIO_EXTENSIONS
                    resolvedItems.add(
                        MediaItem(
                            id = loc,
                            title = optionalTitle.ifBlank { fileName.substringBeforeLast('.').ifBlank { fileName } },
                            url = "",
                            channel = playlistName,
                            durationSec = optionalDurationSec,
                            extractor = "Lokální",
                            platform = MediaPlatform.LOCAL,
                            contentKind = if (isAudio) "Audio" else "Video",
                            isLocal = true,
                            localPath = loc,
                            ext = extLower.uppercase(Locale.ROOT)
                        )
                    )
                }

                else -> {
                    val rawPath = if (loc.startsWith("file://", ignoreCase = true)) {
                        runCatching { Uri.parse(loc).path }.getOrNull().orEmpty().ifBlank { loc.removePrefix("file://") }
                    } else {
                        loc
                    }
                    val normalizedPath = runCatching { Uri.decode(rawPath) }.getOrElse { rawPath }
                    val directFile = File(normalizedPath).takeIf { it.exists() && it.isFile }
                        ?: if (rawPath != normalizedPath) File(rawPath).takeIf { it.exists() && it.isFile } else null
                    if (directFile != null) {
                        val extLower = directFile.extension.lowercase(Locale.ROOT)
                        val isAudio = extLower in LOCAL_AUDIO_EXTENSIONS
                        resolvedItems.add(
                            MediaItem(
                                id = directFile.absolutePath,
                                title = optionalTitle.ifBlank { directFile.nameWithoutExtension },
                                url = "",
                                channel = directFile.parentFile?.name ?: playlistName,
                                durationSec = optionalDurationSec,
                                extractor = "Lokální",
                                platform = MediaPlatform.LOCAL,
                                contentKind = if (isAudio) "Audio" else "Video",
                                isLocal = true,
                                localPath = directFile.absolutePath,
                                ext = extLower.uppercase(Locale.ROOT)
                            )
                        )
                    } else {
                        val pathParts = normalizedPath
                            .replace('\\', '/')
                            .split('/')
                            .filter { it.isNotBlank() }
                        val fileName = pathParts.lastOrNull().orEmpty().lowercase(Locale.ROOT)
                        val parentFolder = if (pathParts.size >= 2) pathParts[pathParts.size - 2].trim() else ""
                        val candidates = knownByName[fileName]
                        val matched = candidates?.firstOrNull {
                            parentFolder.isNotBlank() && it.folderName.equals(parentFolder, ignoreCase = true)
                        } ?: candidates?.firstOrNull()
                        if (matched != null) {
                            val item = matched.toMediaItem()
                            resolvedItems.add(
                                if (optionalTitle.isNotBlank()) item.copy(title = optionalTitle) else item
                            )
                        } else {
                            unresolved++
                        }
                    }
                }
            }
        }

        ParsedPlaylistResult(
            name = playlistName,
            items = resolvedItems,
            unresolvedCount = unresolved
        )
    }

    fun isPlaylistUri(uri: Uri): Boolean {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty().lowercase(Locale.ROOT)
        if (mime in PLAYLIST_MIME_TYPES) return true
        val (displayName, _) = queryOpenableMeta(uri)
        val checkName = displayName.ifBlank { uri.lastPathSegment.orEmpty() }.lowercase(Locale.ROOT)
        return checkName.endsWith(".m3u") || checkName.endsWith(".m3u8") || checkName.endsWith(".pls")
    }

    private fun queryOpenableMeta(uri: Uri): Pair<String, Long> {
        var displayName = ""
        var size = 0L
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx).orEmpty()
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                }
            }
        } catch (_: Exception) {
        }
        return displayName to size
    }

    private fun queryDocumentDisplayName(treeUri: Uri, docId: String): String? {
        return try {
            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            context.contentResolver.query(
                docUri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val col = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    if (col >= 0) cursor.getString(col)?.takeIf { it.isNotBlank() } else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val MAX_TREE_DEPTH = 8
        private const val MAX_TREE_FILES = 2000
        private val PLAYLIST_MIME_TYPES = setOf(
            "audio/x-mpegurl",
            "audio/mpegurl",
            "application/vnd.apple.mpegurl",
            "application/x-mpegurl",
            "audio/x-scpls"
        )

        internal data class RawPlaylistEntry(
            val location: String,
            val title: String,
            val durationSec: Long
        )

        internal fun parseM3uEntries(rawText: String): List<RawPlaylistEntry> {
            val result = mutableListOf<RawPlaylistEntry>()
            var pendingTitle = ""
            var pendingDuration = 0L

            for (rawLine in rawText.lineSequence()) {
                val line = rawLine.trim().trimStart('\uFEFF')
                if (line.isEmpty()) continue
                if (line.startsWith("#EXTINF:", ignoreCase = true)) {
                    val meta = line.substringAfter(':', "")
                    val commaIdx = meta.indexOf(',')
                    if (commaIdx >= 0) {
                        val durStr = meta.substring(0, commaIdx).trim().substringBefore(' ')
                        pendingDuration = durStr.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                        pendingTitle = meta.substring(commaIdx + 1).trim()
                    } else {
                        pendingTitle = ""
                        pendingDuration = 0L
                    }
                } else if (line.startsWith("#")) {
                    continue
                } else {
                    result.add(
                        RawPlaylistEntry(
                            location = line,
                            title = pendingTitle,
                            durationSec = pendingDuration
                        )
                    )
                    pendingTitle = ""
                    pendingDuration = 0L
                }
            }
            return result
        }

        internal fun parsePlsEntries(rawText: String): List<RawPlaylistEntry> {
            val files = LinkedHashMap<String, String>()
            val titles = HashMap<String, String>()
            val lengths = HashMap<String, Long>()

            for (rawLine in rawText.lineSequence()) {
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("[") || line.startsWith(";")) continue
                val eqIdx = line.indexOf('=')
                if (eqIdx <= 0) continue
                val key = line.substring(0, eqIdx).trim()
                val value = line.substring(eqIdx + 1).trim()
                when {
                    key.startsWith("File", ignoreCase = true) -> {
                        val idx = key.substring(4)
                        files[idx] = value
                    }
                    key.startsWith("Title", ignoreCase = true) -> {
                        val idx = key.substring(5)
                        titles[idx] = value
                    }
                    key.startsWith("Length", ignoreCase = true) -> {
                        val idx = key.substring(6)
                        val sec = value.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                        lengths[idx] = sec
                    }
                }
            }

            return files.entries.map { (idx, loc) ->
                RawPlaylistEntry(
                    location = loc,
                    title = titles[idx].orEmpty(),
                    durationSec = lengths[idx] ?: 0L
                )
            }
        }

        internal fun compareNatural(a: String, b: String): Int {
            var ia = 0
            var ib = 0
            while (ia < a.length && ib < b.length) {
                val ca = a[ia]
                val cb = b[ib]
                if (ca.isDigit() && cb.isDigit()) {
                    val startA = ia
                    while (ia < a.length && a[ia].isDigit()) ia++
                    val startB = ib
                    while (ib < b.length && b[ib].isDigit()) ib++
                    val numA = a.substring(startA, ia).trimStart('0')
                    val numB = b.substring(startB, ib).trimStart('0')
                    if (numA.length != numB.length) return numA.length.compareTo(numB.length)
                    val cmp = numA.compareTo(numB)
                    if (cmp != 0) return cmp
                    val lenDiff = (ia - startA).compareTo(ib - startB)
                    if (lenDiff != 0) return lenDiff
                } else {
                    val cmp = ca.lowercaseChar().compareTo(cb.lowercaseChar())
                    if (cmp != 0) return cmp
                    ia++
                    ib++
                }
            }
            return (a.length - ia).compareTo(b.length - ib)
        }
    }
}
