// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.core.model

import java.time.Instant
import java.util.Collections

class Release(
    val releaseId: ReleaseId,
    val tag: String,
    title: String?,
    notes: String?,
    val isPrerelease: Boolean,
    val publishedAt: Instant?,
    assets: List<ReleaseAsset> = emptyList(),
) {
    val title: String? = title.asOptionalText()
    val notes: String? = notes.asOptionalText()
    val assets: List<ReleaseAsset> = Collections.unmodifiableList(assets.toList())

    init {
        require(tag.isNotBlank()) { "Release.tag must not be blank." }
    }

    override fun equals(other: Any?): Boolean =
        this === other ||
            (
                other is Release &&
                    releaseId == other.releaseId &&
                    tag == other.tag &&
                    title == other.title &&
                    notes == other.notes &&
                    isPrerelease == other.isPrerelease &&
                    publishedAt == other.publishedAt &&
                    assets == other.assets
            )

    override fun hashCode(): Int {
        var result = releaseId.hashCode()
        result = 31 * result + tag.hashCode()
        result = 31 * result + (title?.hashCode() ?: 0)
        result = 31 * result + (notes?.hashCode() ?: 0)
        result = 31 * result + isPrerelease.hashCode()
        result = 31 * result + (publishedAt?.hashCode() ?: 0)
        result = 31 * result + assets.hashCode()
        return result
    }
}

class InvalidReleaseAssetException(
    message: String,
) : IllegalArgumentException(message)

class ReleaseAsset(
    val id: ReleaseAssetId,
    val name: String,
    sizeBytes: Long?,
    sha256: String?,
) {
    val sizeBytes: Long? = sizeBytes
    val sha256: String? =
        sha256
            .asOptionalText()
            ?.lowercase()
            ?.also { digest ->
                if (!SHA256_PATTERN.matches(digest)) {
                    throw InvalidReleaseAssetException("ReleaseAsset.sha256 must be 64 hexadecimal characters.")
                }
            }

    init {
        if (name.isBlank()) {
            throw InvalidReleaseAssetException("ReleaseAsset.name must not be blank.")
        }
        require(sizeBytes == null || sizeBytes >= 0L) { "ReleaseAsset.sizeBytes must not be negative." }
    }

    override fun equals(other: Any?): Boolean =
        this === other ||
            (
                other is ReleaseAsset &&
                    id == other.id &&
                    name == other.name &&
                    sizeBytes == other.sizeBytes &&
                    sha256 == other.sha256
            )

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + (sizeBytes?.hashCode() ?: 0)
        result = 31 * result + (sha256?.hashCode() ?: 0)
        return result
    }

    private companion object {
        val SHA256_PATTERN = Regex("[0-9a-f]{64}")
    }
}
