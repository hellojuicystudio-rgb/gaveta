// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.hellojuicystudio.gaveta.core.model.FileId
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.FileItemType
import com.hellojuicystudio.gaveta.core.model.SourceId
import com.hellojuicystudio.gaveta.core.model.Volume
import com.hellojuicystudio.gaveta.core.model.VolumeCapacitySnapshot
import com.hellojuicystudio.gaveta.core.model.VolumeId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

interface StorageRepository {
    suspend fun getSources(): List<StorageSource>

    suspend fun registerSafTree(treeUriString: String): GavetaResult<StorageSource>

    suspend fun removeSafTree(sourceId: SourceId): GavetaResult<Unit>

    suspend fun listChildren(
        sourceId: SourceId,
        parentId: FileId?,
    ): GavetaResult<List<FileItem>>

    suspend fun listAllByCategory(category: FileCategory): GavetaResult<List<IndexedFileItem>>

    suspend fun searchFiles(query: String): GavetaResult<List<IndexedFileItem>>

    suspend fun getHomeSuggestions(): List<HomeSuggestion>

    suspend fun getRecentFiles(limit: Int = 5): List<IndexedFileItem>

    suspend fun getCategoryCounts(): List<CategoryCount>

    suspend fun getHomeInsights(recentLimit: Int = 5): HomeDataSnapshot

    suspend fun createFolder(
        sourceId: SourceId,
        parentId: FileId?,
        name: String,
    ): GavetaResult<FileItem>

    suspend fun createTextFile(
        sourceId: SourceId,
        parentId: FileId?,
        name: String,
        content: String,
        overwrite: Boolean = false,
    ): GavetaResult<FileItem>

    suspend fun importDocument(
        sourceId: SourceId,
        parentId: FileId?,
        documentUriString: String,
    ): GavetaResult<FileItem>

    suspend fun renameItem(
        item: FileItem,
        newName: String,
    ): GavetaResult<FileItem>

    suspend fun copyItem(
        item: FileItem,
        targetSourceId: SourceId,
        targetParentId: FileId?,
    ): GavetaResult<FileItem>

    suspend fun moveItemVerified(
        item: FileItem,
        targetSourceId: SourceId,
        targetParentId: FileId?,
    ): GavetaResult<FileItem>

    suspend fun deleteItems(items: List<FileItem>): GavetaResult<Int>

    suspend fun readTextPreview(
        item: FileItem,
        maxChars: Int = 8192,
    ): GavetaResult<String>

    suspend fun getStorageOverview(): StorageOverview

    suspend fun countDirectChildren(
        sourceId: SourceId,
        folderIds: List<FileId>,
    ): Map<String, Int>

    suspend fun listFolderPreviewItems(
        sourceId: SourceId,
        folderIds: List<FileId>,
        maxPerFolder: Int = 3,
    ): Map<String, List<FileItem>> = emptyMap()
}

class DefaultStorageRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher,
) : StorageRepository {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver
    private val privateRoot: File = File(appContext.filesDir, "gaveta_root").apply { mkdirs() }
    private val privateSourceId = SourceId("app-private")
    private val allFilesSourceId = SourceId("all-files")

    /**
     * Raiz em disco de uma fonte baseada em caminho (`java.io.File`):
     * espaço privado do app ou um volume do armazenamento compartilhado
     * (acesso a todos os arquivos). `null` para fontes SAF.
     */
    private fun fileRootFor(sourceId: SourceId): File? =
        when {
            sourceId == privateSourceId -> privateRoot
            sourceId == allFilesSourceId -> Environment.getExternalStorageDirectory()
            sourceId.value.startsWith("all-files:") -> File(sourceId.value.removePrefix("all-files:"))
            else -> null
        }

    /** Volumes do armazenamento compartilhado visíveis sem root. */
    private fun sharedStorageVolumes(): List<Pair<SourceId, File>> {
        val primary = Environment.getExternalStorageDirectory()
        val volumes = mutableListOf(allFilesSourceId to primary)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val storageManager = appContext.getSystemService(StorageManager::class.java)
            storageManager?.storageVolumes.orEmpty().forEach { volume ->
                val dir = volume.directory ?: return@forEach
                if (dir.canonicalPath != primary.canonicalPath) {
                    volumes += SourceId("all-files:${dir.absolutePath}") to dir
                }
            }
        }
        return volumes
    }

    private val fullCapabilities =
        SourceCapabilities(
            canCreateFolder = true,
            canCreateFile = true,
            canRename = true,
            canCopy = true,
            canMove = true,
            canDelete = true,
            canImport = true,
        )

    private fun safSourceId(treeUri: Uri): SourceId = SourceId("saf:$treeUri")

    private fun isValidName(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.isNotEmpty() && !trimmed.contains('/') && !trimmed.contains('\\') && trimmed != "." && trimmed != ".."
    }

    private fun resolveFile(
        sourceId: SourceId,
        fileId: FileId?,
    ): File? {
        val root = fileRootFor(sourceId) ?: return null
        if (fileId == null || fileId.value == ".") return root
        val candidate = File(root, fileId.value).canonicalFile
        val rootCanonical = root.canonicalFile
        return if (candidate.path == rootCanonical.path || candidate.path.startsWith(rootCanonical.path + File.separator)) {
            candidate
        } else {
            null
        }
    }

    private fun fileIdFor(
        sourceId: SourceId,
        file: File,
    ): FileId {
        val rootCanonical = (fileRootFor(sourceId) ?: privateRoot).canonicalFile
        val rel = file.canonicalFile.relativeTo(rootCanonical).path
        return FileId(if (rel.isEmpty()) "." else rel)
    }

    private fun toFileItem(
        sourceId: SourceId,
        file: File,
    ): FileItem {
        val rootCanonical = (fileRootFor(sourceId) ?: privateRoot).canonicalFile
        val canonical = file.canonicalFile
        val parentFile = canonical.parentFile
        val parentId =
            if (parentFile == null || parentFile.path == rootCanonical.path) {
                null
            } else {
                fileIdFor(sourceId, parentFile)
            }
        val type =
            when {
                canonical.isDirectory -> FileItemType.DIRECTORY
                canonical.isFile -> FileItemType.FILE
                else -> FileItemType.UNKNOWN
            }
        val mime = if (type == FileItemType.FILE) guessMimeType(canonical.name) else null
        return FileItem(
            sourceId = sourceId,
            fileId = fileIdFor(sourceId, canonical),
            parentId = parentId,
            name = canonical.name,
            type = type,
            sizeBytes = if (type == FileItemType.DIRECTORY) null else canonical.length(),
            modifiedAt = Instant.ofEpochMilli(canonical.lastModified()),
            mimeType = mime,
        )
    }

    private fun guessMimeType(name: String): String? =
        when (name.substringAfterLast('.', "").lowercase()) {
            "txt", "log" -> "text/plain"
            "md" -> "text/markdown"
            "html", "htm" -> "text/html"
            "json" -> "application/json"
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "mp4" -> "video/mp4"
            "mp3" -> "audio/mpeg"
            "zip" -> "application/zip"
            "apk" -> "application/vnd.android.package-archive"
            else -> null
        }

    private fun parseSafTreeUri(sourceId: SourceId): Uri? {
        if (!sourceId.value.startsWith("saf:")) return null
        return runCatching { Uri.parse(sourceId.value.removePrefix("saf:")) }.getOrNull()
    }

    private fun safTreeCapabilities(treeUri: Uri): Pair<Boolean, SourceCapabilities> {
        val rootDocId =
            runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
                ?: return false to emptyCapabilities()
        val rootUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootDocId)
        val projection = arrayOf(DocumentsContract.Document.COLUMN_FLAGS)
        return try {
            resolver.query(rootUri, projection, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return false to emptyCapabilities()
                val flags = cursor.getInt(0)
                val canCreate = (flags and DocumentsContract.Document.FLAG_DIR_SUPPORTS_CREATE) != 0
                true to
                    SourceCapabilities(
                        canCreateFolder = canCreate,
                        canCreateFile = canCreate,
                        canRename = true,
                        canCopy = true,
                        canMove = canCreate,
                        canDelete = true,
                        canImport = canCreate,
                    )
            } ?: (false to emptyCapabilities())
        } catch (_: SecurityException) {
            false to emptyCapabilities()
        } catch (_: IllegalArgumentException) {
            false to emptyCapabilities()
        }
    }

    private fun emptyCapabilities() =
        SourceCapabilities(
            canCreateFolder = false,
            canCreateFile = false,
            canRename = false,
            canCopy = false,
            canMove = false,
            canDelete = false,
            canImport = false,
        )

    private fun safTreeDisplayName(treeUri: Uri): String {
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return "Pasta SAF"
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootDocId)
        return try {
            resolver
                .query(docUri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null }
                ?.takeUnless { it.isBlank() }
                ?: "Pasta SAF"
        } catch (_: Exception) {
            "Pasta SAF"
        }
    }

    override suspend fun getSources(): List<StorageSource> =
        withContext(ioDispatcher) {
            val sources = mutableListOf<StorageSource>()
            val hasAllFilesAccess = AllFilesAccess.hasAccess(appContext)
            for ((volumeSourceId, volumeRoot) in sharedStorageVolumes()) {
                currentCoroutineContext().ensureActive()
                val isPrimary = volumeSourceId == allFilesSourceId
                sources +=
                    StorageSource(
                        sourceId = volumeSourceId,
                        label = if (isPrimary) "Todos os arquivos" else "Cartão / volume (${volumeRoot.name})",
                        kind = SourceKind.ALL_FILES,
                        rootFileId = ".",
                        capabilities = if (hasAllFilesAccess) fullCapabilities else emptyCapabilities(),
                        isAccessible = hasAllFilesAccess && volumeRoot.exists() && volumeRoot.canRead(),
                    )
            }
            sources +=
                StorageSource(
                    sourceId = privateSourceId,
                    label = "Espaço do app",
                    kind = SourceKind.APP_PRIVATE,
                    rootFileId = ".",
                    capabilities = fullCapabilities,
                    isAccessible = privateRoot.exists() && privateRoot.canRead(),
                )
            val persisted = resolver.persistedUriPermissions.filter { it.isReadPermission }
            for (perm in persisted) {
                currentCoroutineContext().ensureActive()
                val treeUri = perm.uri
                if (!DocumentsContract.isTreeUri(treeUri)) continue
                val (accessible, caps) = safTreeCapabilities(treeUri)
                val rootId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: continue
                sources +=
                    StorageSource(
                        sourceId = safSourceId(treeUri),
                        label = safTreeDisplayName(treeUri),
                        kind = SourceKind.SAF_TREE,
                        rootFileId = rootId,
                        capabilities = caps,
                        isAccessible = accessible,
                    )
            }
            sources
        }

    override suspend fun registerSafTree(treeUriString: String): GavetaResult<StorageSource> =
        withContext(ioDispatcher) {
            try {
                val treeUri = Uri.parse(treeUriString)
                val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                resolver.takePersistableUriPermission(treeUri, takeFlags)
                val rootId = DocumentsContract.getTreeDocumentId(treeUri)
                val (accessible, caps) = safTreeCapabilities(treeUri)
                GavetaResult.Success(
                    StorageSource(
                        sourceId = safSourceId(treeUri),
                        label = safTreeDisplayName(treeUri),
                        kind = SourceKind.SAF_TREE,
                        rootFileId = rootId,
                        capabilities = caps,
                        isAccessible = accessible,
                    ),
                )
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    override suspend fun removeSafTree(sourceId: SourceId): GavetaResult<Unit> =
        withContext(ioDispatcher) {
            val treeUri = parseSafTreeUri(sourceId) ?: return@withContext GavetaResult.Failure(StorageError.UnsupportedOperation)
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                resolver.releasePersistableUriPermission(treeUri, flags)
                GavetaResult.Success(Unit)
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            }
        }

    override suspend fun listChildren(
        sourceId: SourceId,
        parentId: FileId?,
    ): GavetaResult<List<FileItem>> =
        withContext(ioDispatcher) {
            try {
                if (fileRootFor(sourceId) != null) {
                    if (sourceId != privateSourceId && !AllFilesAccess.hasAccess(appContext)) {
                        return@withContext GavetaResult.Failure(StorageError.PermissionRevoked)
                    }
                    val dir = resolveFile(sourceId, parentId) ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                    if (!dir.exists() || !dir.isDirectory) return@withContext GavetaResult.Failure(StorageError.NotFound)
                    val children =
                        dir
                            .listFiles()
                            .orEmpty()
                            .map {
                                currentCoroutineContext().ensureActive()
                                toFileItem(sourceId, it)
                            }.sortedWith(compareBy<FileItem> { it.type != FileItemType.DIRECTORY }.thenBy { it.name.lowercase() })
                    return@withContext GavetaResult.Success(children)
                }

                val treeUri = parseSafTreeUri(sourceId) ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                val targetDocId = parentId?.value ?: DocumentsContract.getTreeDocumentId(treeUri)
                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, targetDocId)
                val projection =
                    arrayOf(
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE,
                        DocumentsContract.Document.COLUMN_SIZE,
                        DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                    )
                val items = mutableListOf<FileItem>()
                val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
                val effectiveParent = if (targetDocId == rootDocId) null else FileId(targetDocId)
                resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    while (cursor.moveToNext()) {
                        currentCoroutineContext().ensureActive()
                        val docId = cursor.getString(0) ?: continue
                        val name = cursor.getString(1)?.takeUnless { it.isBlank() } ?: continue
                        val mime = cursor.getString(2)
                        val isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
                        val size = if (isDir || cursor.isNull(3)) null else cursor.getLong(3).coerceAtLeast(0L)
                        val mod = if (cursor.isNull(4)) null else Instant.ofEpochMilli(cursor.getLong(4))
                        items +=
                            FileItem(
                                sourceId = sourceId,
                                fileId = FileId(docId),
                                parentId = effectiveParent,
                                name = name,
                                type = if (isDir) FileItemType.DIRECTORY else FileItemType.FILE,
                                sizeBytes = size,
                                modifiedAt = mod,
                                mimeType = if (isDir) null else mime,
                            )
                    }
                } ?: return@withContext GavetaResult.Failure(StorageError.PermissionRevoked)
                GavetaResult.Success(
                    items.sortedWith(compareBy<FileItem> { it.type != FileItemType.DIRECTORY }.thenBy { it.name.lowercase() }),
                )
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    private suspend fun collectAllFiles(
        source: StorageSource,
        maxItems: Int = if (source.kind == SourceKind.ALL_FILES) 5000 else 500,
    ): Pair<List<FileItem>, Boolean> {
        val collected = mutableListOf<FileItem>()
        val queue = ArrayDeque<FileId?>()
        queue.add(null)
        var partial = !source.isAccessible
        while (queue.isNotEmpty() && collected.size < maxItems) {
            currentCoroutineContext().ensureActive()
            val nextParent = queue.removeFirst()
            when (val res = listChildren(source.sourceId, nextParent)) {
                is GavetaResult.Success -> {
                    for (item in res.data) {
                        if (collected.size >= maxItems) {
                            partial = true
                            break
                        }
                        collected += item
                        if (item.type == FileItemType.DIRECTORY) {
                            queue.add(item.fileId)
                        }
                    }
                }

                is GavetaResult.Failure -> {
                    partial = true
                }
            }
        }
        if (queue.isNotEmpty()) partial = true
        return collected to partial
    }

    override suspend fun listAllByCategory(category: FileCategory): GavetaResult<List<IndexedFileItem>> =
        withContext(ioDispatcher) {
            try {
                val sources = getSources()
                val matches = mutableListOf<IndexedFileItem>()
                for (source in sources) {
                    val (items, _) = collectAllFiles(source)
                    for (item in items) {
                        if (item.type == FileItemType.DIRECTORY) continue
                        if (category == FileCategory.RECENT || Formatters.categoryFor(item) == category) {
                            matches += IndexedFileItem(item, source.label, source.capabilities)
                        }
                    }
                }
                val sorted =
                    if (category == FileCategory.RECENT) {
                        matches.sortedByDescending { it.item.modifiedAt ?: Instant.EPOCH }.take(50)
                    } else {
                        matches.sortedBy { it.item.name.lowercase() }
                    }
                GavetaResult.Success(sorted)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    override suspend fun searchFiles(query: String): GavetaResult<List<IndexedFileItem>> =
        withContext(ioDispatcher) {
            val trimmed = query.trim().lowercase()
            if (trimmed.isEmpty()) return@withContext GavetaResult.Success(emptyList())
            try {
                val sources = getSources()
                val matches = mutableListOf<IndexedFileItem>()
                for (source in sources) {
                    currentCoroutineContext().ensureActive()
                    val (items, _) = collectAllFiles(source)
                    for (item in items) {
                        currentCoroutineContext().ensureActive()
                        if (matchesNameOrType(item, trimmed)) {
                            matches += IndexedFileItem(item, source.label, source.capabilities)
                        }
                    }
                }
                val sorted =
                    matches.sortedWith(
                        compareBy<IndexedFileItem> { it.item.type != FileItemType.DIRECTORY }
                            .thenBy { it.item.name.lowercase() },
                    )
                GavetaResult.Success(sorted)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    private fun matchesNameOrType(
        item: FileItem,
        query: String,
    ): Boolean {
        if (item.name.lowercase().contains(query)) return true
        val mime = item.mimeType?.lowercase().orEmpty()
        if (mime.isNotEmpty() && mime.contains(query)) return true
        val ext = item.name.substringAfterLast('.', "").lowercase()
        if (ext.isNotEmpty() && ext.contains(query)) return true
        if (item.type == FileItemType.DIRECTORY) {
            if ("pasta".contains(query) || "folder".contains(query) || "diretorio".contains(query)) return true
            return false
        }
        val categoryKeywords =
            when (Formatters.categoryFor(item)) {
                FileCategory.IMAGES -> listOf("imagem", "imagens", "foto", "fotos", "image")
                FileCategory.VIDEOS -> listOf("video", "videos", "vídeo", "vídeos", "filme")
                FileCategory.AUDIO -> listOf("audio", "áudio", "musica", "música", "musicas", "músicas", "som")
                FileCategory.DOCUMENTS -> listOf("documento", "documentos", "doc", "texto", "nota", "pdf")
                FileCategory.ARCHIVES -> listOf("compactado", "compactados", "zip", "arquivo", "rar", "tar")
                FileCategory.APKS -> listOf("apk", "apks", "instalador", "app")
                else -> listOf("arquivo", "outro")
            }
        return categoryKeywords.any { it.contains(query) }
    }

    override suspend fun getHomeSuggestions(): List<HomeSuggestion> =
        withContext(ioDispatcher) {
            val sources = getSources()
            val allFiles = mutableListOf<IndexedFileItem>()
            for (source in sources) {
                currentCoroutineContext().ensureActive()
                val (items, _) = collectAllFiles(source)
                for (item in items) {
                    if (item.type == FileItemType.FILE) {
                        allFiles += IndexedFileItem(item, source.label, source.capabilities)
                    }
                }
            }
            if (allFiles.isEmpty()) return@withContext emptyList()

            val suggestions = mutableListOf<HomeSuggestion>()

            // 1. Large files strictly above 100 MB for review
            val largeThresholdBytes = 100L * 1024L * 1024L
            val largeFiles =
                allFiles
                    .filter { (it.item.sizeBytes ?: 0L) > largeThresholdBytes }
                    .sortedByDescending { it.item.sizeBytes ?: 0L }
            if (largeFiles.isNotEmpty()) {
                val totalLargeBytes = largeFiles.sumOf { it.item.sizeBytes ?: 0L }
                val countLabel = if (largeFiles.size == 1) "1 arquivo" else "${largeFiles.size} arquivos"
                suggestions +=
                    HomeSuggestion(
                        kind = SuggestionKind.LARGE_FILES,
                        title = "Acima de 100 MB",
                        metricText = "$countLabel • ${Formatters.formatBytes(totalLargeBytes)}",
                        actionLabel = "Revisar",
                        items = largeFiles,
                    )
            }

            // 2. Potential duplicates sharing exact normalized name and known positive size
            val duplicateGroups =
                allFiles
                    .filter { (it.item.sizeBytes ?: 0L) > 0L }
                    .groupBy { it.item.name.lowercase() to (it.item.sizeBytes ?: 0L) }
                    .values
                    .filter { it.size > 1 }
            if (duplicateGroups.isNotEmpty()) {
                val duplicateItems = duplicateGroups.flatten()
                val extraBytes = duplicateGroups.sumOf { group -> (group.size - 1) * (group.first().item.sizeBytes ?: 0L) }
                suggestions +=
                    HomeSuggestion(
                        kind = SuggestionKind.DUPLICATES,
                        title = "Duplicados",
                        metricText = "${duplicateItems.size} itens • ${Formatters.formatBytes(extraBytes)} extras",
                        actionLabel = "Ver itens",
                        items = duplicateItems,
                    )
            }

            suggestions
        }

    override suspend fun getRecentFiles(limit: Int): List<IndexedFileItem> =
        withContext(ioDispatcher) {
            val sources = getSources()
            val allFiles = mutableListOf<IndexedFileItem>()
            for (source in sources) {
                currentCoroutineContext().ensureActive()
                val (items, _) = collectAllFiles(source)
                for (item in items) {
                    if (item.type == FileItemType.FILE) {
                        allFiles += IndexedFileItem(item, source.label, source.capabilities)
                    }
                }
            }
            allFiles
                .sortedWith(
                    compareByDescending<IndexedFileItem> { it.item.modifiedAt != null }
                        .thenByDescending { it.item.modifiedAt }
                        .thenBy { it.item.name.lowercase() },
                ).take(limit)
        }

    override suspend fun getCategoryCounts(): List<CategoryCount> =
        withContext(ioDispatcher) {
            val counts = FileCategory.entries.associateWith { 0 }.toMutableMap()
            val sources = getSources()
            var totalFiles = 0
            for (source in sources) {
                val (items, _) = collectAllFiles(source)
                for (item in items) {
                    if (item.type == FileItemType.DIRECTORY) continue
                    totalFiles++
                    val cat = Formatters.categoryFor(item) ?: continue
                    counts[cat] = (counts[cat] ?: 0) + 1
                }
            }
            counts[FileCategory.RECENT] = totalFiles.coerceAtMost(50)
            FileCategory.entries.map { CategoryCount(it, counts[it] ?: 0) }
        }

    override suspend fun getHomeInsights(recentLimit: Int): HomeDataSnapshot =
        withContext(ioDispatcher) {
            val sources = getSources()
            val allFiles = mutableListOf<IndexedFileItem>()
            val allDirs = mutableListOf<Pair<SourceId, FileId>>()
            val nonEmptyDirs = mutableSetOf<Pair<SourceId, FileId>>()

            for (source in sources) {
                currentCoroutineContext().ensureActive()
                val (items, _) = collectAllFiles(source)
                for (item in items) {
                    val parentId = item.parentId
                    if (parentId != null) {
                        nonEmptyDirs += source.sourceId to parentId
                    }
                    if (item.type == FileItemType.DIRECTORY) {
                        allDirs += source.sourceId to item.fileId
                    } else if (item.type == FileItemType.FILE) {
                        allFiles += IndexedFileItem(item, source.label, source.capabilities)
                    }
                }
            }

            val emptyFolderCount = allDirs.count { it !in nonEmptyDirs }

            val counts = FileCategory.entries.associateWith { 0 }.toMutableMap()
            val chartCategories =
                listOf(
                    FileCategory.IMAGES,
                    FileCategory.VIDEOS,
                    FileCategory.DOCUMENTS,
                    FileCategory.AUDIO,
                    FileCategory.ARCHIVES,
                    FileCategory.APKS,
                )
            val categoryBytes = chartCategories.associateWith { 0L }.toMutableMap()
            val categoryFileCounts = chartCategories.associateWith { 0 }.toMutableMap()

            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val dayDates = (6L downTo 0L).map { today.minusDays(it) }
            val dayCounts = dayDates.associateWith { 0 }.toMutableMap()

            for (indexed in allFiles) {
                val item = indexed.item
                val cat = Formatters.categoryFor(item)
                if (cat != null) {
                    counts[cat] = (counts[cat] ?: 0) + 1
                    if (cat in categoryBytes) {
                        val size = (item.sizeBytes ?: 0L).coerceAtLeast(0L)
                        categoryBytes[cat] = (categoryBytes[cat] ?: 0L) + size
                        categoryFileCounts[cat] = (categoryFileCounts[cat] ?: 0) + 1
                    }
                }
                val modified = item.modifiedAt
                if (modified != null) {
                    val localDate = modified.atZone(zone).toLocalDate()
                    if (localDate in dayCounts) {
                        dayCounts[localDate] = (dayCounts[localDate] ?: 0) + 1
                    }
                }
            }
            counts[FileCategory.RECENT] = allFiles.size.coerceAtMost(50)
            val categoryCounts = FileCategory.entries.map { CategoryCount(it, counts[it] ?: 0) }

            val suggestions = mutableListOf<HomeSuggestion>()
            val largeThresholdBytes = 100L * 1024L * 1024L
            val largeFiles =
                allFiles
                    .filter { (it.item.sizeBytes ?: 0L) > largeThresholdBytes }
                    .sortedByDescending { it.item.sizeBytes ?: 0L }
            if (largeFiles.isNotEmpty()) {
                val totalLargeBytes = largeFiles.sumOf { it.item.sizeBytes ?: 0L }
                val countLabel = if (largeFiles.size == 1) "1 arquivo" else "${largeFiles.size} arquivos"
                suggestions +=
                    HomeSuggestion(
                        kind = SuggestionKind.LARGE_FILES,
                        title = "Acima de 100 MB",
                        metricText = "$countLabel • ${Formatters.formatBytes(totalLargeBytes)}",
                        actionLabel = "Revisar",
                        items = largeFiles,
                    )
            }
            val duplicateGroups =
                allFiles
                    .filter { (it.item.sizeBytes ?: 0L) > 0L }
                    .groupBy { it.item.name.lowercase() to (it.item.sizeBytes ?: 0L) }
                    .values
                    .filter { it.size > 1 }
            if (duplicateGroups.isNotEmpty()) {
                val duplicateItems = duplicateGroups.flatten()
                val extraBytes = duplicateGroups.sumOf { group -> (group.size - 1) * (group.first().item.sizeBytes ?: 0L) }
                suggestions +=
                    HomeSuggestion(
                        kind = SuggestionKind.DUPLICATES,
                        title = "Duplicados",
                        metricText = "${duplicateItems.size} itens • ${Formatters.formatBytes(extraBytes)} extras",
                        actionLabel = "Ver itens",
                        items = duplicateItems,
                    )
            }

            val recentFiles =
                allFiles
                    .sortedWith(
                        compareByDescending<IndexedFileItem> { it.item.modifiedAt != null }
                            .thenByDescending { it.item.modifiedAt }
                            .thenBy { it.item.name.lowercase() },
                    ).take(recentLimit)

            val categoryUsages =
                chartCategories.map { cat ->
                    CategoryStorageUsage(
                        category = cat,
                        totalBytes = categoryBytes[cat] ?: 0L,
                        fileCount = categoryFileCounts[cat] ?: 0,
                    )
                }
            val totalCategorizedBytes = categoryUsages.sumOf { it.totalBytes }

            val dateFormatter = DateTimeFormatter.ofPattern("d/M", Locale.forLanguageTag("pt-BR"))
            val weeklyActivity =
                dayDates.map { date ->
                    DailyActivityPoint(
                        dateLabel = date.format(dateFormatter),
                        count = dayCounts[date] ?: 0,
                        isToday = date == today,
                    )
                }

            val largestFiles =
                allFiles
                    .filter { (it.item.sizeBytes ?: 0L) > 0L }
                    .sortedByDescending { it.item.sizeBytes ?: 0L }
                    .take(5)

            HomeDataSnapshot(
                sources = sources,
                categoryCounts = categoryCounts,
                homeSuggestions = suggestions,
                recentFiles = recentFiles,
                emptyFolderCount = emptyFolderCount,
                charts =
                    HomeChartInsights(
                        categoryUsages = categoryUsages,
                        totalCategorizedBytes = totalCategorizedBytes,
                        weeklyActivity = weeklyActivity,
                        largestFiles = largestFiles,
                    ),
            )
        }

    override suspend fun createFolder(
        sourceId: SourceId,
        parentId: FileId?,
        name: String,
    ): GavetaResult<FileItem> =
        withContext(ioDispatcher) {
            if (!isValidName(name)) return@withContext GavetaResult.Failure(StorageError.InvalidName)
            val cleanName = name.trim()
            try {
                if (fileRootFor(sourceId) != null) {
                    val parent = resolveFile(sourceId, parentId) ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                    val target = File(parent, cleanName)
                    if (target.exists()) return@withContext GavetaResult.Failure(StorageError.AlreadyExists)
                    if (!target.mkdir()) return@withContext GavetaResult.Failure(StorageError.IoFailure)
                    return@withContext GavetaResult.Success(toFileItem(sourceId, target))
                }
                val treeUri = parseSafTreeUri(sourceId) ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                val parentDocId = parentId?.value ?: DocumentsContract.getTreeDocumentId(treeUri)
                val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocId)
                val created =
                    DocumentsContract.createDocument(
                        resolver,
                        parentDocUri,
                        DocumentsContract.Document.MIME_TYPE_DIR,
                        cleanName,
                    ) ?: return@withContext GavetaResult.Failure(StorageError.UnsupportedOperation)
                val createdDocId = DocumentsContract.getDocumentId(created)
                val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
                GavetaResult.Success(
                    FileItem(
                        sourceId = sourceId,
                        fileId = FileId(createdDocId),
                        parentId = if (parentDocId == rootDocId) null else FileId(parentDocId),
                        name = cleanName,
                        type = FileItemType.DIRECTORY,
                        sizeBytes = null,
                        modifiedAt = Instant.now(),
                        mimeType = null,
                    ),
                )
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    override suspend fun createTextFile(
        sourceId: SourceId,
        parentId: FileId?,
        name: String,
        content: String,
        overwrite: Boolean,
    ): GavetaResult<FileItem> =
        withContext(ioDispatcher) {
            if (!isValidName(name)) return@withContext GavetaResult.Failure(StorageError.InvalidName)
            val baseName = name.trim()
            val cleanName = if (baseName.contains('.')) baseName else "$baseName.txt"
            val mimeType =
                when {
                    cleanName.endsWith(".md", ignoreCase = true) -> "text/markdown"
                    cleanName.endsWith(".html", ignoreCase = true) || cleanName.endsWith(".htm", ignoreCase = true) -> "text/html"
                    else -> "text/plain"
                }
            try {
                if (fileRootFor(sourceId) != null) {
                    val parent = resolveFile(sourceId, parentId) ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                    val target = File(parent, cleanName)
                    if (target.exists() && !overwrite) {
                        return@withContext GavetaResult.Failure(StorageError.AlreadyExists)
                    }
                    target.writeText(content, Charsets.UTF_8)
                    return@withContext GavetaResult.Success(toFileItem(sourceId, target))
                }
                val treeUri = parseSafTreeUri(sourceId) ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                val parentDocId = parentId?.value ?: DocumentsContract.getTreeDocumentId(treeUri)
                val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
                val bytes = content.toByteArray(Charsets.UTF_8)
                if (overwrite) {
                    val existingDocId = findSafChildDocIdByName(treeUri, parentDocId, cleanName)
                    if (existingDocId != null) {
                        val existingUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, existingDocId)
                        resolver.openOutputStream(existingUri, "wt")?.use { it.write(bytes) }
                            ?: return@withContext GavetaResult.Failure(StorageError.IoFailure)
                        return@withContext GavetaResult.Success(
                            FileItem(
                                sourceId = sourceId,
                                fileId = FileId(existingDocId),
                                parentId = if (parentDocId == rootDocId) null else FileId(parentDocId),
                                name = cleanName,
                                type = FileItemType.FILE,
                                sizeBytes = bytes.size.toLong(),
                                modifiedAt = Instant.now(),
                                mimeType = mimeType,
                            ),
                        )
                    }
                }
                val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocId)
                val created =
                    DocumentsContract.createDocument(resolver, parentDocUri, mimeType, cleanName)
                        ?: return@withContext GavetaResult.Failure(StorageError.UnsupportedOperation)
                resolver.openOutputStream(created)?.use { it.write(bytes) }
                    ?: return@withContext GavetaResult.Failure(StorageError.IoFailure)
                val createdDocId = DocumentsContract.getDocumentId(created)
                GavetaResult.Success(
                    FileItem(
                        sourceId = sourceId,
                        fileId = FileId(createdDocId),
                        parentId = if (parentDocId == rootDocId) null else FileId(parentDocId),
                        name = cleanName,
                        type = FileItemType.FILE,
                        sizeBytes = bytes.size.toLong(),
                        modifiedAt = Instant.now(),
                        mimeType = mimeType,
                    ),
                )
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    private fun findSafChildDocIdByName(
        treeUri: Uri,
        parentDocId: String,
        targetName: String,
    ): String? {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection =
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
            )
        resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            while (cursor.moveToNext()) {
                val docName = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) else null
                if (mime != DocumentsContract.Document.MIME_TYPE_DIR &&
                    docName != null &&
                    docName.equals(targetName, ignoreCase = true)
                ) {
                    return if (idIdx >= 0) cursor.getString(idIdx) else null
                }
            }
        }
        return null
    }

    override suspend fun importDocument(
        sourceId: SourceId,
        parentId: FileId?,
        documentUriString: String,
    ): GavetaResult<FileItem> =
        withContext(ioDispatcher) {
            try {
                val srcUri = Uri.parse(documentUriString)
                val meta = queryOpenableMeta(srcUri)
                val fileName = meta.first?.takeIf { isValidName(it) } ?: "importado_${System.currentTimeMillis()}"
                val mime = meta.second ?: guessMimeType(fileName) ?: "application/octet-stream"
                val createdItem =
                    createFileTarget(sourceId, parentId, fileName, mime)
                        ?: return@withContext GavetaResult.Failure(StorageError.IoFailure)
                val srcHash =
                    openInputStream(srcUri)?.use { input ->
                        openOutputStream(createdItem)?.use { output ->
                            copyAndHash(input, output)
                        }
                    } ?: return@withContext GavetaResult.Failure(StorageError.IoFailure)
                val dstHash =
                    openItemInputStream(createdItem)?.use { sha256(it) }
                if (dstHash == null || dstHash != srcHash) {
                    deleteSingle(createdItem)
                    return@withContext GavetaResult.Failure(StorageError.VerificationFailed)
                }
                GavetaResult.Success(createdItem)
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    private fun queryOpenableMeta(uri: Uri): Pair<String?, String?> {
        val name =
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        val mime = resolver.getType(uri)
        return name to mime
    }

    override suspend fun renameItem(
        item: FileItem,
        newName: String,
    ): GavetaResult<FileItem> =
        withContext(ioDispatcher) {
            if (!isValidName(newName)) return@withContext GavetaResult.Failure(StorageError.InvalidName)
            val cleanName = newName.trim()
            try {
                if (fileRootFor(item.sourceId) != null) {
                    val file = resolveFile(item.sourceId, item.fileId) ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                    val target = File(file.parentFile, cleanName)
                    if (target.exists() && target.canonicalPath != file.canonicalPath) {
                        return@withContext GavetaResult.Failure(StorageError.AlreadyExists)
                    }
                    if (!file.renameTo(target)) return@withContext GavetaResult.Failure(StorageError.IoFailure)
                    return@withContext GavetaResult.Success(toFileItem(item.sourceId, target))
                }
                val treeUri = parseSafTreeUri(item.sourceId) ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.fileId.value)
                val renamedUri =
                    DocumentsContract.renameDocument(resolver, docUri, cleanName)
                        ?: return@withContext GavetaResult.Failure(StorageError.UnsupportedOperation)
                val newDocId = DocumentsContract.getDocumentId(renamedUri)
                GavetaResult.Success(
                    FileItem(
                        sourceId = item.sourceId,
                        fileId = FileId(newDocId),
                        parentId = item.parentId,
                        name = cleanName,
                        type = item.type,
                        sizeBytes = item.sizeBytes,
                        modifiedAt = Instant.now(),
                        mimeType = item.mimeType,
                    ),
                )
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    override suspend fun copyItem(
        item: FileItem,
        targetSourceId: SourceId,
        targetParentId: FileId?,
    ): GavetaResult<FileItem> =
        withContext(ioDispatcher) {
            if (item.type != FileItemType.FILE) {
                return@withContext GavetaResult.Failure(StorageError.UnsupportedOperation)
            }
            try {
                val srcHash =
                    openItemInputStream(item)?.use { sha256(it) }
                        ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                val targetName = uniqueTargetName(targetSourceId, targetParentId, item.name)
                val created =
                    createFileTarget(
                        targetSourceId,
                        targetParentId,
                        targetName,
                        item.mimeType ?: "application/octet-stream",
                    ) ?: return@withContext GavetaResult.Failure(StorageError.IoFailure)
                val copiedHash =
                    openItemInputStream(item)?.use { input ->
                        openOutputStream(created)?.use { output ->
                            copyAndHash(input, output)
                        }
                    }
                val dstHash = openItemInputStream(created)?.use { sha256(it) }
                if (copiedHash == null || dstHash == null || copiedHash != srcHash || dstHash != srcHash) {
                    deleteSingle(created)
                    return@withContext GavetaResult.Failure(StorageError.VerificationFailed)
                }
                GavetaResult.Success(refreshItemSize(created))
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    override suspend fun moveItemVerified(
        item: FileItem,
        targetSourceId: SourceId,
        targetParentId: FileId?,
    ): GavetaResult<FileItem> =
        withContext(ioDispatcher) {
            // Rule: always copy, verify SHA-256 at destination, and only then delete source.
            when (val copyRes = copyItem(item, targetSourceId, targetParentId)) {
                is GavetaResult.Failure -> {
                    copyRes
                }

                is GavetaResult.Success -> {
                    val deleted = deleteSingle(item)
                    if (!deleted) {
                        GavetaResult.Failure(StorageError.DeleteAfterCopyFailed)
                    } else {
                        copyRes
                    }
                }
            }
        }

    override suspend fun deleteItems(items: List<FileItem>): GavetaResult<Int> =
        withContext(ioDispatcher) {
            var deletedCount = 0
            try {
                for (item in items) {
                    currentCoroutineContext().ensureActive()
                    if (deleteSingle(item)) deletedCount++
                }
                if (deletedCount == items.size) {
                    GavetaResult.Success(deletedCount)
                } else {
                    GavetaResult.Failure(StorageError.IoFailure)
                }
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    override suspend fun readTextPreview(
        item: FileItem,
        maxChars: Int,
    ): GavetaResult<String> =
        withContext(ioDispatcher) {
            if (item.type != FileItemType.FILE) {
                return@withContext GavetaResult.Failure(StorageError.UnsupportedOperation)
            }
            try {
                val content =
                    openItemInputStream(item)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                        val buffer = CharArray(maxChars)
                        val count = reader.read(buffer)
                        if (count <= 0) "" else String(buffer, 0, count)
                    } ?: return@withContext GavetaResult.Failure(StorageError.NotFound)
                GavetaResult.Success(content)
            } catch (_: SecurityException) {
                GavetaResult.Failure(StorageError.PermissionRevoked)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                GavetaResult.Failure(StorageError.IoFailure)
            }
        }

    override suspend fun getStorageOverview(): StorageOverview =
        withContext(ioDispatcher) {
            val now = Instant.now()
            val volumes = mutableListOf<Volume>()
            val stat = runCatching { StatFs(appContext.filesDir.absolutePath) }.getOrNull()
            val snapshot =
                stat?.let {
                    VolumeCapacitySnapshot(
                        totalBytes = it.totalBytes.coerceAtLeast(0L),
                        freeBytes = it.freeBytes.coerceAtLeast(0L),
                        availableBytes = it.availableBytes.coerceAtLeast(0L),
                        sampledAt = now,
                    )
                }
            volumes +=
                Volume(
                    volumeId = VolumeId("internal-app-volume"),
                    sourceId = privateSourceId,
                    name = "Armazenamento interno (StatFs)",
                    capacity = snapshot,
                )

            val sources = getSources()
            val summaries =
                sources.map { source ->
                    currentCoroutineContext().ensureActive()
                    val (items, partial) = collectAllFiles(source)
                    val files = items.filter { it.type == FileItemType.FILE }
                    val folders = items.filter { it.type == FileItemType.DIRECTORY }
                    val hasUnknownSize = files.any { it.sizeBytes == null }
                    EnumeratedSourceSummary(
                        sourceId = source.sourceId,
                        sourceLabel = source.label,
                        fileCount = files.size,
                        folderCount = folders.size,
                        enumeratedBytes = files.sumOf { it.sizeBytes ?: 0L },
                        isPartial = partial || hasUnknownSize,
                        sampledAt = Instant.now(),
                    )
                }
            StorageOverview(volumes = volumes, summaries = summaries)
        }

    override suspend fun countDirectChildren(
        sourceId: SourceId,
        folderIds: List<FileId>,
    ): Map<String, Int> =
        withContext(ioDispatcher) {
            if (folderIds.isEmpty()) return@withContext emptyMap()
            val result = mutableMapOf<String, Int>()
            if (fileRootFor(sourceId) != null) {
                for (folderId in folderIds) {
                    currentCoroutineContext().ensureActive()
                    val dir = resolveFile(sourceId, folderId) ?: continue
                    if (dir.exists() && dir.isDirectory) {
                        result["${sourceId.value}|${folderId.value}"] = dir.listFiles()?.size ?: 0
                    }
                }
                return@withContext result
            }
            val treeUri = parseSafTreeUri(sourceId) ?: return@withContext emptyMap()
            val projection = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            for (folderId in folderIds) {
                currentCoroutineContext().ensureActive()
                val count =
                    try {
                        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, folderId.value)
                        resolver.query(childrenUri, projection, null, null, null)?.use { it.count }
                    } catch (_: SecurityException) {
                        null
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                if (count != null) {
                    result["${sourceId.value}|${folderId.value}"] = count
                }
            }
            result
        }

    override suspend fun listFolderPreviewItems(
        sourceId: SourceId,
        folderIds: List<FileId>,
        maxPerFolder: Int,
    ): Map<String, List<FileItem>> =
        withContext(ioDispatcher) {
            if (folderIds.isEmpty()) return@withContext emptyMap()
            val result = mutableMapOf<String, List<FileItem>>()
            for (folderId in folderIds) {
                currentCoroutineContext().ensureActive()
                when (val res = listChildren(sourceId, folderId)) {
                    is GavetaResult.Success -> {
                        val previewFiles =
                            res.data
                                .filter { it.type == FileItemType.FILE }
                                .sortedByDescending { it.modifiedAt ?: Instant.EPOCH }
                                .take(maxPerFolder)
                        if (previewFiles.isNotEmpty()) {
                            result["${sourceId.value}|${folderId.value}"] = previewFiles
                        }
                    }

                    is GavetaResult.Failure -> {
                        Unit
                    }
                }
            }
            result
        }

    private fun uniqueTargetName(
        sourceId: SourceId,
        parentId: FileId?,
        name: String,
    ): String {
        if (fileRootFor(sourceId) == null) return name
        val parent = resolveFile(sourceId, parentId) ?: return name
        if (!File(parent, name).exists()) return name
        val stem = name.substringBeforeLast('.', name)
        val ext = name.substringAfterLast('.', "").let { if (it.isEmpty() || !name.contains('.')) "" else ".$it" }
        var idx = 1
        while (idx < 1000) {
            val candidate = "$stem ($idx)$ext"
            if (!File(parent, candidate).exists()) return candidate
            idx++
        }
        return "${stem}_${System.currentTimeMillis()}$ext"
    }

    private fun createFileTarget(
        sourceId: SourceId,
        parentId: FileId?,
        name: String,
        mimeType: String,
    ): FileItem? {
        if (fileRootFor(sourceId) != null) {
            val parent = resolveFile(sourceId, parentId) ?: return null
            val target = File(parent, uniqueTargetName(sourceId, parentId, name))
            if (!target.createNewFile()) return null
            return toFileItem(sourceId, target)
        }
        val treeUri = parseSafTreeUri(sourceId) ?: return null
        val parentDocId = parentId?.value ?: DocumentsContract.getTreeDocumentId(treeUri)
        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocId)
        val created = DocumentsContract.createDocument(resolver, parentDocUri, mimeType, name) ?: return null
        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        return FileItem(
            sourceId = sourceId,
            fileId = FileId(DocumentsContract.getDocumentId(created)),
            parentId = if (parentDocId == rootDocId) null else FileId(parentDocId),
            name = name,
            type = FileItemType.FILE,
            sizeBytes = null,
            modifiedAt = Instant.now(),
            mimeType = mimeType,
        )
    }

    private fun refreshItemSize(item: FileItem): FileItem {
        if (fileRootFor(item.sourceId) == null) return item
        val file = resolveFile(item.sourceId, item.fileId) ?: return item
        return toFileItem(item.sourceId, file)
    }

    private fun deleteSingle(item: FileItem): Boolean {
        if (fileRootFor(item.sourceId) != null) {
            val file = resolveFile(item.sourceId, item.fileId) ?: return false
            // Nunca apagar a raiz de um volume.
            if (file.canonicalPath == fileRootFor(item.sourceId)?.canonicalPath) return false
            return file.deleteRecursively()
        }
        val treeUri = parseSafTreeUri(item.sourceId) ?: return false
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.fileId.value)
        return DocumentsContract.deleteDocument(resolver, docUri)
    }

    private fun openInputStream(uri: Uri): InputStream? = resolver.openInputStream(uri)

    private fun openItemInputStream(item: FileItem): InputStream? {
        if (fileRootFor(item.sourceId) != null) {
            val file = resolveFile(item.sourceId, item.fileId) ?: return null
            return if (file.exists() && file.isFile) file.inputStream() else null
        }
        val treeUri = parseSafTreeUri(item.sourceId) ?: return null
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.fileId.value)
        return resolver.openInputStream(docUri)
    }

    private fun openOutputStream(item: FileItem): OutputStream? {
        if (fileRootFor(item.sourceId) != null) {
            val file = resolveFile(item.sourceId, item.fileId) ?: return null
            return file.outputStream()
        }
        val treeUri = parseSafTreeUri(item.sourceId) ?: return null
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.fileId.value)
        return resolver.openOutputStream(docUri)
    }

    private suspend fun copyAndHash(
        input: InputStream,
        output: OutputStream,
    ): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(16 * 1024)
        while (true) {
            currentCoroutineContext().ensureActive()
            val read = input.read(buffer)
            if (read <= 0) break
            digest.update(buffer, 0, read)
            output.write(buffer, 0, read)
        }
        output.flush()
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private suspend fun sha256(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(16 * 1024)
        while (true) {
            currentCoroutineContext().ensureActive()
            val read = input.read(buffer)
            if (read <= 0) break
            digest.update(buffer, 0, read)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
