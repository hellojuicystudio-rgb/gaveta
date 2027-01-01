// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.core.model

@JvmInline
value class SourceId(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "SourceId.value must not be blank." }
    }
}

@JvmInline
value class FileId(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "FileId.value must not be blank." }
    }
}

@JvmInline
value class VolumeId(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "VolumeId.value must not be blank." }
    }
}

@JvmInline
value class ReleaseId(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "ReleaseId.value must not be blank." }
    }
}

@JvmInline
value class ReleaseAssetId(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "ReleaseAssetId.value must not be blank." }
    }
}
