// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.core.model

@JvmInline
value class SourceId(
    val value: String,
) {
    init {
        require(value.isNotEmpty()) { "SourceId.value must not be empty." }
    }
}

@JvmInline
value class FileId(
    val value: String,
) {
    init {
        require(value.isNotEmpty()) { "FileId.value must not be empty." }
    }
}

@JvmInline
value class VolumeId(
    val value: String,
) {
    init {
        require(value.isNotEmpty()) { "VolumeId.value must not be empty." }
    }
}

@JvmInline
value class ReleaseId(
    val value: String,
) {
    init {
        require(value.isNotEmpty()) { "ReleaseId.value must not be empty." }
    }
}

@JvmInline
value class ReleaseAssetId(
    val value: String,
) {
    init {
        require(value.isNotEmpty()) { "ReleaseAssetId.value must not be empty." }
    }
}
