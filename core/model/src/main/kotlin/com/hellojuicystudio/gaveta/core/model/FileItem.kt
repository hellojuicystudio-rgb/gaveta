// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.core.model

import java.time.Instant

enum class FileItemType {
    FILE,
    DIRECTORY,
    UNKNOWN,
}

class FileItem(
    val sourceId: SourceId,
    val fileId: FileId,
    val parentId: FileId?,
    val name: String,
    val type: FileItemType,
    sizeBytes: Long?,
    val modifiedAt: Instant?,
    mimeType: String?,
) {
    val sizeBytes: Long? = if (type == FileItemType.DIRECTORY) null else sizeBytes
    val mimeType: String? = mimeType.asOptionalText()

    init {
        require(name.isNotBlank()) { "FileItem.name must not be blank." }
        require(sizeBytes == null || sizeBytes >= 0L) { "FileItem.sizeBytes must not be negative." }
    }

    override fun equals(other: Any?): Boolean =
        this === other ||
            (
                other is FileItem &&
                    sourceId == other.sourceId &&
                    fileId == other.fileId &&
                    parentId == other.parentId &&
                    name == other.name &&
                    type == other.type &&
                    sizeBytes == other.sizeBytes &&
                    modifiedAt == other.modifiedAt &&
                    mimeType == other.mimeType
            )

    override fun hashCode(): Int {
        var result = sourceId.hashCode()
        result = 31 * result + fileId.hashCode()
        result = 31 * result + (parentId?.hashCode() ?: 0)
        result = 31 * result + name.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + (sizeBytes?.hashCode() ?: 0)
        result = 31 * result + (modifiedAt?.hashCode() ?: 0)
        result = 31 * result + (mimeType?.hashCode() ?: 0)
        return result
    }
}

internal fun String?.asOptionalText(): String? = this?.takeUnless { it.isBlank() }
