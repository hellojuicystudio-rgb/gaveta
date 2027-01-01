// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.core.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class CoreModelTest {
    @Test
    fun blankOptionalTextIsNormalizedToNull() {
        val item = fileItem(mimeType = " \t")
        val volume = Volume(VolumeId("volume"), SourceId("source"), "  ", null)
        val release = Release(ReleaseId("release"), "v1", "", "\n ", false, null)

        assertNull(item.mimeType)
        assertNull(volume.name)
        assertNull(release.title)
        assertNull(release.notes)
    }

    @Test
    fun releaseTagMustNotBeBlank() {
        assertThrows(IllegalArgumentException::class.java) {
            Release(ReleaseId("release"), " \t", null, null, false, null)
        }
    }

    @Test
    fun nullParentRepresentsAnItemAtTheSourceRoot() {
        val item = fileItem(parentId = null)

        assertNull(item.parentId)
    }

    @Test
    fun directoryNeverExposesAByteSize() {
        val directory = fileItem(type = FileItemType.DIRECTORY, sizeBytes = 512L)

        assertNull(directory.sizeBytes)
    }

    @Test
    fun directoryRejectsNegativeSizeEvenThoughItsSizeIsNotExposed() {
        assertThrows(IllegalArgumentException::class.java) {
            fileItem(type = FileItemType.DIRECTORY, sizeBytes = -1L)
        }
    }

    @Test
    fun sha256IsLowercaseAndRejectsMalformedValues() {
        val asset = ReleaseAsset(ReleaseAssetId("asset"), "app.apk", 0L, "A".repeat(64))

        assertEquals("a".repeat(64), asset.sha256)
        assertNull(ReleaseAsset(ReleaseAssetId("empty"), "app.apk", null, " ").sha256)
        assertThrows(InvalidReleaseAssetException::class.java) {
            ReleaseAsset(ReleaseAssetId("invalid"), "app.apk", null, "not-a-digest")
        }
    }

    @Test
    fun emptyAssetsMeanTheReleaseHasNoAssetsAndInputIsSnapshotted() {
        val releaseWithoutAssets = Release(ReleaseId("without-assets"), "v1", null, null, false, null)
        val assets = mutableListOf(ReleaseAsset(ReleaseAssetId("asset"), "app.apk", null, null))
        val releaseWithAssets = Release(ReleaseId("with-assets"), "v2", null, null, false, null, assets)
        assets.clear()

        assertTrue(releaseWithoutAssets.assets.isEmpty())
        assertEquals(1, releaseWithAssets.assets.size)
        assertThrows(UnsupportedOperationException::class.java) {
            @Suppress("UNCHECKED_CAST")
            (releaseWithAssets.assets as MutableList<ReleaseAsset>).clear()
        }
    }

    @Test
    fun identifiersAreDistinctTypesEvenWhenTheirValuesMatch() {
        val sourceId = SourceId("same")
        val fileId = FileId("same")
        val volumeId = VolumeId("same")
        val releaseId = ReleaseId("same")
        val assetId = ReleaseAssetId("same")

        assertNotEquals(sourceId as Any, fileId as Any)
        assertNotEquals(fileId as Any, volumeId as Any)
        assertNotEquals(volumeId as Any, releaseId as Any)
        assertNotEquals(releaseId as Any, assetId as Any)
    }

    @Test
    fun identifiersRejectBlankValues() {
        assertThrows(IllegalArgumentException::class.java) { SourceId("  ") }
        assertThrows(IllegalArgumentException::class.java) { FileId("\t") }
        assertThrows(IllegalArgumentException::class.java) { VolumeId("") }
        assertThrows(IllegalArgumentException::class.java) { ReleaseId(" \n") }
        assertThrows(IllegalArgumentException::class.java) { ReleaseAssetId(" ") }
    }

    @Test
    fun negativeSizesAndCapacitiesAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            fileItem(sizeBytes = -1L)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ReleaseAsset(ReleaseAssetId("asset"), "app.apk", -1L, null)
        }
        assertThrows(IllegalArgumentException::class.java) {
            VolumeCapacitySnapshot(-1L, null, null, Instant.parse("2026-12-29T00:00:00Z"))
        }
    }

    @Test
    fun fileAndAssetNamesCannotBeBlankAndKnownZeroSizeIsPreserved() {
        assertThrows(IllegalArgumentException::class.java) {
            fileItem(name = " \t")
        }
        assertThrows(InvalidReleaseAssetException::class.java) {
            ReleaseAsset(ReleaseAssetId("asset"), " ", null, null)
        }
        assertEquals(0L, fileItem(sizeBytes = 0L).sizeBytes)
        assertFalse(fileItem(type = FileItemType.UNKNOWN).type == FileItemType.DIRECTORY)
    }

    private fun fileItem(
        parentId: FileId? = null,
        name: String = "item",
        type: FileItemType = FileItemType.FILE,
        sizeBytes: Long? = null,
        mimeType: String? = null,
    ): FileItem =
        FileItem(
            sourceId = SourceId("source"),
            fileId = FileId("item"),
            parentId = parentId,
            name = name,
            type = type,
            sizeBytes = sizeBytes,
            modifiedAt = null,
            mimeType = mimeType,
        )
}
