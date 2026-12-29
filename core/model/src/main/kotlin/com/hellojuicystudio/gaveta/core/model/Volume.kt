// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.core.model

import java.time.Instant

class Volume(
    val volumeId: VolumeId,
    val sourceId: SourceId,
    name: String?,
    val capacity: VolumeCapacitySnapshot?,
) {
    val name: String? = name.asOptionalText()

    override fun equals(other: Any?): Boolean =
        this === other ||
            (
                other is Volume &&
                    volumeId == other.volumeId &&
                    sourceId == other.sourceId &&
                    name == other.name &&
                    capacity == other.capacity
            )

    override fun hashCode(): Int {
        var result = volumeId.hashCode()
        result = 31 * result + sourceId.hashCode()
        result = 31 * result + (name?.hashCode() ?: 0)
        result = 31 * result + (capacity?.hashCode() ?: 0)
        return result
    }
}

data class VolumeCapacitySnapshot(
    val totalBytes: Long?,
    val freeBytes: Long?,
    val availableBytes: Long?,
    val sampledAt: Instant,
) {
    init {
        require(totalBytes == null || totalBytes >= 0L) { "totalBytes must not be negative." }
        require(freeBytes == null || freeBytes >= 0L) { "freeBytes must not be negative." }
        require(availableBytes == null || availableBytes >= 0L) {
            "availableBytes must not be negative."
        }
    }
}
