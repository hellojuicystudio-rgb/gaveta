// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.FileItemType
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

object Formatters {
    private val dateTimeFormatter =
        DateTimeFormatter
            .ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR"))
            .withZone(ZoneId.systemDefault())

    fun formatBytes(bytes: Long?): String {
        if (bytes == null) return "Tamanho desconhecido"
        if (bytes < 0L) return "—"
        if (bytes < 1024L) return "$bytes B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val exp = (ln(bytes.toDouble()) / ln(1024.0)).toInt().coerceIn(0, units.lastIndex)
        val value = bytes / 1024.0.pow(exp.toDouble())
        return String.format(Locale.forLanguageTag("pt-BR"), "%.1f %s", value, units[exp])
    }

    fun formatBytesPrecise(bytes: Long?): String {
        if (bytes == null) return "—"
        if (bytes < 0L) return "—"
        if (bytes < 1024L) return "$bytes B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val exp = (ln(bytes.toDouble()) / ln(1024.0)).toInt().coerceIn(0, units.lastIndex)
        val value = bytes / 1024.0.pow(exp.toDouble())
        val pattern = if (exp >= 3) "%.2f %s" else "%.1f %s"
        return String.format(Locale.forLanguageTag("pt-BR"), pattern, value, units[exp])
    }

    fun formatTimestamp(instant: Instant?): String = if (instant == null) "Data indisponível" else dateTimeFormatter.format(instant)

    fun categoryFor(item: FileItem): FileCategory? {
        if (item.type == FileItemType.DIRECTORY) return null
        val mime = item.mimeType?.lowercase(Locale.ROOT).orEmpty()
        val ext = item.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return when {
            ext == "apk" || mime == "application/vnd.android.package-archive" -> FileCategory.APKS
            mime.startsWith("image/") || ext in IMAGE_EXTS -> FileCategory.IMAGES
            mime.startsWith("video/") || ext in VIDEO_EXTS -> FileCategory.VIDEOS
            mime.startsWith("audio/") || ext in AUDIO_EXTS -> FileCategory.AUDIO
            ext in ARCHIVE_EXTS || mime in ARCHIVE_MIMES -> FileCategory.ARCHIVES
            mime.startsWith("text/") || mime == "application/pdf" || ext in DOC_EXTS -> FileCategory.DOCUMENTS
            else -> FileCategory.MORE
        }
    }

    private val IMAGE_EXTS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "svg")
    private val VIDEO_EXTS = setOf("mp4", "mkv", "webm", "mov", "avi", "3gp")
    private val AUDIO_EXTS = setOf("mp3", "wav", "ogg", "flac", "m4a", "aac", "opus")
    private val ARCHIVE_EXTS = setOf("zip", "tar", "gz", "7z", "rar", "xz", "bz2")
    private val DOC_EXTS =
        setOf("pdf", "txt", "md", "html", "htm", "csv", "json", "xml", "doc", "docx", "odt", "xls", "xlsx", "ppt", "pptx", "rtf")
    private val ARCHIVE_MIMES =
        setOf("application/zip", "application/x-tar", "application/gzip", "application/x-7z-compressed")
}

fun StorageError.toPortugueseMessage(): String =
    when (this) {
        StorageError.InvalidName -> "Nome inválido. Use um nome não vazio e sem barras."
        StorageError.AlreadyExists -> "Já existe um item com esse nome neste local."
        StorageError.NotFound -> "Item não encontrado."
        StorageError.UnsupportedOperation -> "Ação não suportada por esta origem."
        StorageError.PermissionRevoked -> "Permissão da pasta SAF revogada ou expirada."
        StorageError.VerificationFailed -> "Verificação SHA-256 falhou. A origem foi preservada."
        StorageError.DeleteAfterCopyFailed -> "Cópia verificada, mas não foi possível remover a origem."
        StorageError.IoFailure -> "Erro de leitura ou escrita no armazenamento."
        StorageError.Cancelled -> "Operação cancelada."
    }
