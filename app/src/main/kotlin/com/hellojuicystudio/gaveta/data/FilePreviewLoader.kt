// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.pdf.PdfRenderer
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.util.LruCache
import androidx.core.content.FileProvider
import com.hellojuicystudio.gaveta.core.model.FileItem
import com.hellojuicystudio.gaveta.core.model.FileItemType
import com.hellojuicystudio.gaveta.core.model.SourceId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.Locale

enum class FilePreviewKind {
    IMAGE,
    VIDEO,
    PDF,
    APK,
    TEXT,
    NONE,
}

sealed interface FilePreviewResult {
    data class Thumbnail(
        val bitmap: Bitmap,
    ) : FilePreviewResult

    data class TextSnippet(
        val preview: String,
    ) : FilePreviewResult

    data object Unavailable : FilePreviewResult
}

interface FilePreviewLoader {
    fun previewKindFor(item: FileItem): FilePreviewKind

    fun peekCached(
        item: FileItem,
        targetSizePx: Int,
    ): FilePreviewResult?

    suspend fun loadPreview(
        item: FileItem,
        targetSizePx: Int,
    ): FilePreviewResult

    suspend fun loadDocumentText(
        item: FileItem,
        maxChars: Int = 8192,
    ): String? = null

    suspend fun loadFullImage(
        item: FileItem,
        maxDimPx: Int = 1800,
    ): Bitmap? = null

    suspend fun loadPdfPageCount(item: FileItem): Int = 0

    suspend fun loadPdfPage(
        item: FileItem,
        pageIndex: Int,
        maxDimPx: Int = 1440,
    ): Bitmap? = null

    fun resolveShareUri(item: FileItem): ShareableFile?
}

data class ShareableFile(
    val uri: Uri,
    val mimeType: String,
)

class DefaultFilePreviewLoader(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher,
) : FilePreviewLoader {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver
    private val packageManager: PackageManager = appContext.packageManager
    private val privateRoot: File = File(appContext.filesDir, "gaveta_root").apply { mkdirs() }
    private val privateSourceId = SourceId("app-private")
    private val diskCacheDir: File = File(appContext.cacheDir, "gaveta_thumbs").apply { mkdirs() }
    private val tempApkDir: File = File(appContext.cacheDir, "gaveta_tmp_apk").apply { mkdirs() }

    private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
    private val bitmapCacheSizeKb = (maxMemoryKb / 16).coerceIn(4 * 1024, 16 * 1024)
    private val bitmapMemoryCache =
        object : LruCache<String, Bitmap>(bitmapCacheSizeKb) {
            override fun sizeOf(
                key: String,
                value: Bitmap,
            ): Int = (value.allocationByteCount / 1024).coerceAtLeast(1)
        }

    private val textMemoryCache = LruCache<String, String>(120)

    override fun previewKindFor(item: FileItem): FilePreviewKind {
        if (item.type != FileItemType.FILE) return FilePreviewKind.NONE
        val ext = item.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val mime = item.mimeType?.lowercase(Locale.ROOT).orEmpty()
        return when {
            ext == "pdf" || mime == "application/pdf" -> FilePreviewKind.PDF
            ext == "apk" || mime == "application/vnd.android.package-archive" -> FilePreviewKind.APK
            mime.startsWith("image/") || ext in IMAGE_EXTENSIONS -> FilePreviewKind.IMAGE
            mime.startsWith("video/") || ext in VIDEO_EXTENSIONS -> FilePreviewKind.VIDEO
            mime.startsWith("text/") || mime == "application/json" || ext in TEXT_EXTENSIONS -> FilePreviewKind.TEXT
            else -> FilePreviewKind.NONE
        }
    }

    override fun peekCached(
        item: FileItem,
        targetSizePx: Int,
    ): FilePreviewResult? {
        val kind = previewKindFor(item)
        if (kind == FilePreviewKind.NONE) return FilePreviewResult.Unavailable
        val key = cacheKey(item, kind, targetSizePx)
        return if (kind == FilePreviewKind.TEXT) {
            textMemoryCache.get(key)?.let { FilePreviewResult.TextSnippet(it) }
        } else {
            bitmapMemoryCache.get(key)?.takeUnless { it.isRecycled }?.let { FilePreviewResult.Thumbnail(it) }
        }
    }

    override suspend fun loadPreview(
        item: FileItem,
        targetSizePx: Int,
    ): FilePreviewResult {
        val kind = previewKindFor(item)
        if (kind == FilePreviewKind.NONE) return FilePreviewResult.Unavailable
        val safePx = targetSizePx.coerceIn(64, 512)
        val key = cacheKey(item, kind, safePx)

        // Fast memory cache hit
        if (kind == FilePreviewKind.TEXT) {
            textMemoryCache.get(key)?.let { return FilePreviewResult.TextSnippet(it) }
        } else {
            bitmapMemoryCache.get(key)?.takeUnless { it.isRecycled }?.let {
                return FilePreviewResult.Thumbnail(it)
            }
        }

        return withContext(ioDispatcher) {
            currentCoroutineContext().ensureActive()
            if (kind == FilePreviewKind.TEXT) {
                val snippet = readTextSnippet(item) ?: return@withContext FilePreviewResult.Unavailable
                textMemoryCache.put(key, snippet)
                return@withContext FilePreviewResult.TextSnippet(snippet)
            }

            // Disk cache lookup
            val diskFile = diskFileFor(key, preserveAlpha = kind == FilePreviewKind.APK)
            readFromDiskCache(diskFile)?.let { cached ->
                bitmapMemoryCache.put(key, cached)
                return@withContext FilePreviewResult.Thumbnail(cached)
            }

            currentCoroutineContext().ensureActive()
            val generated =
                try {
                    when (kind) {
                        FilePreviewKind.IMAGE -> decodeImageThumbnail(item, safePx)
                        FilePreviewKind.VIDEO -> decodeVideoThumbnail(item, safePx)
                        FilePreviewKind.PDF -> decodePdfFirstPage(item, safePx)
                        FilePreviewKind.APK -> extractApkIcon(item, safePx)
                        FilePreviewKind.TEXT, FilePreviewKind.NONE -> null
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: SecurityException) {
                    null
                } catch (_: Throwable) {
                    null
                } ?: return@withContext FilePreviewResult.Unavailable

            currentCoroutineContext().ensureActive()
            bitmapMemoryCache.put(key, generated)
            writeToDiskCache(diskFile, generated, preserveAlpha = kind == FilePreviewKind.APK)
            FilePreviewResult.Thumbnail(generated)
        }
    }

    override suspend fun loadDocumentText(
        item: FileItem,
        maxChars: Int,
    ): String? {
        if (item.type != FileItemType.FILE) return null
        val safeMax = maxChars.coerceIn(256, 32 * 1024)
        val cacheId = "doc_${cacheKey(item, FilePreviewKind.TEXT, safeMax)}"
        textMemoryCache.get(cacheId)?.let { return it }
        return withContext(ioDispatcher) {
            currentCoroutineContext().ensureActive()
            val text =
                try {
                    openItemInputStream(item)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                        val buffer = CharArray(safeMax)
                        val read = reader.read(buffer)
                        if (read <= 0) "" else String(buffer, 0, read)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    null
                }
            if (!text.isNullOrEmpty()) {
                textMemoryCache.put(cacheId, text)
            }
            text
        }
    }

    override suspend fun loadFullImage(
        item: FileItem,
        maxDimPx: Int,
    ): Bitmap? =
        withContext(ioDispatcher) {
            currentCoroutineContext().ensureActive()
            try {
                decodeImageThumbnail(item, maxDimPx.coerceIn(512, 2400))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                null
            }
        }

    override suspend fun loadPdfPageCount(item: FileItem): Int =
        withContext(ioDispatcher) {
            currentCoroutineContext().ensureActive()
            try {
                val pfd = openParcelFileDescriptor(item) ?: return@withContext 0
                pfd.use { descriptor ->
                    PdfRenderer(descriptor).use { renderer -> renderer.pageCount }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                0
            }
        }

    override suspend fun loadPdfPage(
        item: FileItem,
        pageIndex: Int,
        maxDimPx: Int,
    ): Bitmap? =
        withContext(ioDispatcher) {
            currentCoroutineContext().ensureActive()
            try {
                val pfd = openParcelFileDescriptor(item) ?: return@withContext null
                pfd.use { descriptor ->
                    PdfRenderer(descriptor).use { renderer ->
                        if (renderer.pageCount <= 0) return@withContext null
                        val safeIdx = pageIndex.coerceIn(0, renderer.pageCount - 1)
                        renderer.openPage(safeIdx).use { page ->
                            val maxDim = maxOf(page.width, page.height).coerceAtLeast(1)
                            val scale = maxDimPx.coerceIn(320, 2000).toFloat() / maxDim.toFloat()
                            val outW = (page.width * scale).toInt().coerceAtLeast(1)
                            val outH = (page.height * scale).toInt().coerceAtLeast(1)
                            val bitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                            val canvas = Canvas(bitmap)
                            canvas.drawColor(Color.rgb(241, 243, 247))
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bitmap
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                null
            }
        }

    override fun resolveShareUri(item: FileItem): ShareableFile? {
        if (item.type != FileItemType.FILE) return null
        val mime = item.mimeType?.takeIf { it.isNotBlank() } ?: guessMimeType(item.name) ?: "*/*"
        return if (fileRootFor(item.sourceId) != null) {
            val file = resolveItemFile(item) ?: return null
            if (!file.exists() || !file.isFile) return null
            val authority = "${appContext.packageName}.fileprovider"
            val uri = runCatching { FileProvider.getUriForFile(appContext, authority, file) }.getOrNull() ?: return null
            ShareableFile(uri = uri, mimeType = mime)
        } else {
            val treeUri = parseSafTreeUri(item.sourceId) ?: return null
            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.fileId.value)
            ShareableFile(uri = docUri, mimeType = mime)
        }
    }

    private fun decodeImageThumbnail(
        item: FileItem,
        targetSizePx: Int,
    ): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source =
                if (fileRootFor(item.sourceId) != null) {
                    val file = resolveItemFile(item)?.takeIf { it.exists() && it.isFile } ?: return null
                    ImageDecoder.createSource(file)
                } else {
                    val treeUri = parseSafTreeUri(item.sourceId) ?: return null
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.fileId.value)
                    ImageDecoder.createSource(resolver, docUri)
                }
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxDim = maxOf(info.size.width, info.size.height).coerceAtLeast(1)
                if (maxDim > targetSizePx) {
                    val scale = targetSizePx.toFloat() / maxDim.toFloat()
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1),
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openItemInputStream(item)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options =
            BitmapFactory.Options().apply {
                inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, targetSizePx)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        return openItemInputStream(item)
            ?.use { BitmapFactory.decodeStream(it, null, options) }
            ?.let { scaleDownIfNeeded(it, targetSizePx) }
    }

    private fun decodeVideoThumbnail(
        item: FileItem,
        targetSizePx: Int,
    ): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            val attached =
                if (fileRootFor(item.sourceId) != null) {
                    val file = resolveItemFile(item)
                    if (file != null && file.exists() && file.isFile) {
                        retriever.setDataSource(file.absolutePath)
                        true
                    } else {
                        false
                    }
                } else {
                    val pfd = openParcelFileDescriptor(item)
                    if (pfd != null) {
                        pfd.use { descriptor ->
                            retriever.setDataSource(descriptor.fileDescriptor)
                        }
                        true
                    } else {
                        false
                    }
                }
            if (!attached) return null
            val frame =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    retriever.getScaledFrameAtTime(
                        1_000_000L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        targetSizePx,
                        targetSizePx,
                    ) ?: retriever.getScaledFrameAtTime(
                        0L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                        targetSizePx,
                        targetSizePx,
                    )
                } else {
                    retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }
            frame?.let { scaleDownIfNeeded(it, targetSizePx) }
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun decodePdfFirstPage(
        item: FileItem,
        targetSizePx: Int,
    ): Bitmap? {
        val pfd = openParcelFileDescriptor(item) ?: return null
        return pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                if (renderer.pageCount <= 0) return null
                renderer.openPage(0).use { page ->
                    val maxDim = maxOf(page.width, page.height).coerceAtLeast(1)
                    val scale = targetSizePx.toFloat() / maxDim.toFloat()
                    val outW = (page.width * scale).toInt().coerceAtLeast(1)
                    val outH = (page.height * scale).toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(Color.rgb(241, 243, 247))
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }
        }
    }

    private fun extractApkIcon(
        item: FileItem,
        targetSizePx: Int,
    ): Bitmap? {
        var tempFile: File? = null
        return try {
            val apkFile =
                if (fileRootFor(item.sourceId) != null) {
                    resolveItemFile(item)?.takeIf { it.exists() && it.isFile }
                } else {
                    val created = File(tempApkDir, "${sha256Hex("${item.sourceId.value}|${item.fileId.value}")}.apk")
                    val copied =
                        openItemInputStream(item)?.use { input ->
                            FileOutputStream(created).use { output ->
                                input.copyTo(output, bufferSize = 16 * 1024)
                            }
                            true
                        } ?: false
                    if (copied) {
                        tempFile = created
                        created
                    } else {
                        created.delete()
                        null
                    }
                } ?: return null

            val info =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.getPackageArchiveInfo(
                        apkFile.absolutePath,
                        PackageManager.PackageInfoFlags.of(0),
                    )
                } else {
                    @Suppress("DEPRECATION")
                    packageManager.getPackageArchiveInfo(apkFile.absolutePath, 0)
                } ?: return null
            val appInfo = info.applicationInfo ?: return null
            appInfo.sourceDir = apkFile.absolutePath
            appInfo.publicSourceDir = apkFile.absolutePath
            val drawable = appInfo.loadIcon(packageManager) ?: return null
            drawableToBitmap(drawable, targetSizePx)
        } finally {
            tempFile?.delete()
        }
    }

    private fun readTextSnippet(item: FileItem): String? {
        return try {
            val raw =
                openItemInputStream(item)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                    val buffer = CharArray(320)
                    val read = reader.read(buffer)
                    if (read <= 0) "" else String(buffer, 0, read)
                } ?: return null
            val lines =
                raw
                    .replace("\r\n", "\n")
                    .replace('\r', '\n')
                    .lineSequence()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .take(4)
                    .joinToString("\n")
            lines.takeIf { it.isNotEmpty() }
        } catch (_: SecurityException) {
            null
        } catch (_: Throwable) {
            null
        }
    }

    private fun drawableToBitmap(
        drawable: Drawable,
        targetSizePx: Int,
    ): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return scaleDownIfNeeded(drawable.bitmap, targetSizePx)
        }
        val size = targetSizePx.coerceIn(64, 256)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        return bitmap
    }

    private fun scaleDownIfNeeded(
        source: Bitmap,
        maxPx: Int,
    ): Bitmap {
        val maxDim = maxOf(source.width, source.height)
        if (maxDim <= maxPx) return source
        val scale = maxPx.toFloat() / maxDim.toFloat()
        val w = (source.width * scale).toInt().coerceAtLeast(1)
        val h = (source.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    private fun computeInSampleSize(
        outWidth: Int,
        outHeight: Int,
        targetPx: Int,
    ): Int {
        var sample = 1
        val maxDim = maxOf(outWidth, outHeight)
        while (maxDim / (sample * 2) >= targetPx) {
            sample *= 2
        }
        return sample
    }

    private fun cacheKey(
        item: FileItem,
        kind: FilePreviewKind,
        targetSizePx: Int,
    ): String {
        val raw =
            "${item.sourceId.value}|${item.fileId.value}|${item.modifiedAt?.toEpochMilli() ?: 0L}" +
                "|${item.sizeBytes ?: -1L}|$targetSizePx|${kind.name}"
        return sha256Hex(raw)
    }

    private fun diskFileFor(
        key: String,
        preserveAlpha: Boolean,
    ): File = File(diskCacheDir, if (preserveAlpha) "$key.png" else "$key.jpg")

    private fun readFromDiskCache(file: File): Bitmap? {
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath)
        }.getOrNull()
    }

    private fun writeToDiskCache(
        file: File,
        bitmap: Bitmap,
        preserveAlpha: Boolean,
    ) {
        runCatching {
            if (!diskCacheDir.exists()) diskCacheDir.mkdirs()
            val format = if (preserveAlpha) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val quality = if (preserveAlpha) 100 else 82
            FileOutputStream(file).use { out ->
                bitmap.compress(format, quality, out)
            }
            pruneDiskCacheIfNeeded()
        }
    }

    private fun pruneDiskCacheIfNeeded() {
        val files = diskCacheDir.listFiles() ?: return
        val maxBytes = 20L * 1024L * 1024L
        var totalBytes = files.sumOf { it.length() }
        if (files.size <= 160 && totalBytes <= maxBytes) return
        val sorted = files.sortedBy { it.lastModified() }
        var remainingCount = files.size
        for (candidate in sorted) {
            if (remainingCount <= 120 && totalBytes <= maxBytes * 3 / 4) break
            val len = candidate.length()
            if (candidate.delete()) {
                totalBytes -= len
                remainingCount--
            }
        }
    }

    private fun openParcelFileDescriptor(item: FileItem): ParcelFileDescriptor? {
        if (fileRootFor(item.sourceId) != null) {
            val file = resolveItemFile(item) ?: return null
            if (!file.exists() || !file.isFile) return null
            return runCatching { ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY) }.getOrNull()
        }
        val treeUri = parseSafTreeUri(item.sourceId) ?: return null
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.fileId.value)
        return runCatching { resolver.openFileDescriptor(docUri, "r") }.getOrNull()
    }

    private fun openItemInputStream(item: FileItem): InputStream? {
        if (fileRootFor(item.sourceId) != null) {
            return resolveItemFile(item)?.takeIf { it.exists() && it.isFile }?.inputStream()
        }
        val treeUri = parseSafTreeUri(item.sourceId) ?: return null
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, item.fileId.value)
        return resolver.openInputStream(docUri)
    }

    private fun fileRootFor(sourceId: SourceId): File? =
        when {
            sourceId == privateSourceId -> privateRoot
            sourceId.value == "all-files" -> Environment.getExternalStorageDirectory()
            sourceId.value.startsWith("all-files:") -> File(sourceId.value.removePrefix("all-files:"))
            else -> null
        }

    private fun resolveItemFile(item: FileItem): File? {
        val root = fileRootFor(item.sourceId) ?: return null
        val relative = item.fileId.value
        if (relative == ".") return root
        val candidate = File(root, relative).canonicalFile
        val rootCanonical = root.canonicalFile
        return if (candidate.path == rootCanonical.path || candidate.path.startsWith(rootCanonical.path + File.separator)) {
            candidate
        } else {
            null
        }
    }


    private fun parseSafTreeUri(sourceId: SourceId): Uri? {
        if (!sourceId.value.startsWith("saf:")) return null
        return runCatching { Uri.parse(sourceId.value.removePrefix("saf:")) }.getOrNull()
    }

    private fun guessMimeType(name: String): String? =
        when (name.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
            "txt", "log" -> "text/plain"
            "md" -> "text/markdown"
            "html", "htm" -> "text/html"
            "json" -> "application/json"
            "csv" -> "text/csv"
            "xml" -> "application/xml"
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "mp4" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "webm" -> "video/webm"
            "mp3" -> "audio/mpeg"
            "zip" -> "application/zip"
            "apk" -> "application/vnd.android.package-archive"
            else -> null
        }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(input.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    companion object {
        private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic")
        private val VIDEO_EXTENSIONS = setOf("mp4", "mkv", "webm", "mov", "avi", "3gp")
        private val TEXT_EXTENSIONS =
            setOf("txt", "md", "log", "json", "csv", "xml", "kt", "java", "py", "js", "html", "css", "yaml", "yml", "toml", "ini")
    }
}
