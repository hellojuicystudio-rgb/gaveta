// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.SourceId
import com.hellojuicystudio.gaveta.core.model.Volume
import java.time.Instant

sealed interface GavetaResult<out T> {
    data class Success<T>(
        val data: T,
    ) : GavetaResult<T>

    data class Failure(
        val error: StorageError,
    ) : GavetaResult<Nothing>
}

sealed interface StorageError {
    data object InvalidName : StorageError

    data object AlreadyExists : StorageError

    data object NotFound : StorageError

    data object UnsupportedOperation : StorageError

    data object PermissionRevoked : StorageError

    data object VerificationFailed : StorageError

    data object DeleteAfterCopyFailed : StorageError

    data object IoFailure : StorageError

    data object Cancelled : StorageError
}

enum class SourceKind {
    APP_PRIVATE,
    ALL_FILES,
    SAF_TREE,
}

data class SourceCapabilities(
    val canCreateFolder: Boolean,
    val canCreateFile: Boolean,
    val canRename: Boolean,
    val canCopy: Boolean,
    val canMove: Boolean,
    val canDelete: Boolean,
    val canImport: Boolean,
)

data class StorageSource(
    val sourceId: SourceId,
    val label: String,
    val kind: SourceKind,
    val rootFileId: String,
    val capabilities: SourceCapabilities,
    val isAccessible: Boolean,
)

data class BreadcrumbEntry(
    val fileId: String?,
    val label: String,
)

data class EnumeratedSourceSummary(
    val sourceId: SourceId,
    val sourceLabel: String,
    val fileCount: Int,
    val folderCount: Int,
    val enumeratedBytes: Long,
    val isPartial: Boolean,
    val sampledAt: Instant,
)

data class StorageOverview(
    val volumes: List<Volume>,
    val summaries: List<EnumeratedSourceSummary>,
)

enum class FileCategory {
    RECENT,
    DOCUMENTS,
    IMAGES,
    VIDEOS,
    AUDIO,
    ARCHIVES,
    APKS,
    MORE,
}

data class CategoryCount(
    val category: FileCategory,
    val count: Int,
)

data class IndexedFileItem(
    val item: FileItem,
    val sourceLabel: String,
    val capabilities: SourceCapabilities,
)

enum class SuggestionKind {
    LARGE_FILES,
    RECENT_FILES,
    DUPLICATES,
}

data class HomeSuggestion(
    val kind: SuggestionKind,
    val title: String,
    val metricText: String,
    val actionLabel: String,
    val items: List<IndexedFileItem>,
)

data class LastOpenedFile(
    val item: FileItem,
    val sourceLabel: String,
    val openedAt: Instant,
)

data class CategoryStorageUsage(
    val category: FileCategory,
    val totalBytes: Long,
    val fileCount: Int,
)

data class DailyActivityPoint(
    val dateLabel: String,
    val count: Int,
    val isToday: Boolean,
)

data class HomeChartInsights(
    val categoryUsages: List<CategoryStorageUsage> = emptyList(),
    val totalCategorizedBytes: Long = 0L,
    val weeklyActivity: List<DailyActivityPoint> = emptyList(),
    val largestFiles: List<IndexedFileItem> = emptyList(),
)

data class HomeDataSnapshot(
    val sources: List<StorageSource>,
    val categoryCounts: List<CategoryCount>,
    val homeSuggestions: List<HomeSuggestion>,
    val recentFiles: List<IndexedFileItem>,
    val emptyFolderCount: Int,
    val charts: HomeChartInsights,
)
