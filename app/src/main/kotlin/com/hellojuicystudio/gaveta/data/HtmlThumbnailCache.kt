// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.hellojuicystudio.gaveta.core.model.FileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import kotlin.coroutines.resume

/**
 * Generates and caches rendered bitmap thumbnails for `.html` notes using a strictly sandboxed
 * off-screen WebView:
 * - JavaScript is ALWAYS disabled (`javaScriptEnabled = false`).
 * - Network loads, external navigation, content access, and local file access are ALL blocked.
 * - Thumbnails are persisted to disk (`cacheDir/gaveta_html_thumbs`) keyed by file metadata
 *   (`sourceId`, `fileId`, `modifiedAt`, `sizeBytes`, dimensions, theme polarity) and regenerated
 *   strictly when the file changes.
 */
object HtmlThumbnailCache {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val memoryCache =
        object : LruCache<String, Bitmap>(6 * 1024) {
            override fun sizeOf(
                key: String,
                value: Bitmap,
            ): Int = (value.allocationByteCount / 1024).coerceAtLeast(1)
        }

    private fun cacheDir(context: Context): File =
        File(context.applicationContext.cacheDir, "gaveta_html_thumbs").apply {
            if (!exists()) mkdirs()
        }

    private fun cacheKey(
        item: FileItem,
        widthPx: Int,
        heightPx: Int,
        isDark: Boolean,
    ): String {
        val raw =
            "${item.sourceId.value}|${item.fileId.value}|" +
                "${item.modifiedAt?.toEpochMilli() ?: 0L}|${item.sizeBytes ?: -1L}|" +
                "${widthPx}x$heightPx|dark=$isDark"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun peekMemory(
        item: FileItem,
        widthPx: Int,
        heightPx: Int,
        isDark: Boolean,
    ): Bitmap? {
        val key = cacheKey(item, widthPx, heightPx, isDark)
        return memoryCache.get(key)?.takeUnless { it.isRecycled }
    }

    suspend fun getOrRender(
        context: Context,
        item: FileItem,
        htmlContent: String,
        widthPx: Int,
        heightPx: Int,
        backgroundArgb: Int,
        isDark: Boolean,
    ): Bitmap? {
        if (htmlContent.isBlank()) return null
        val safeW = widthPx.coerceIn(120, 640)
        val safeH = heightPx.coerceIn(80, 360)
        val key = cacheKey(item, safeW, safeH, isDark)

        memoryCache.get(key)?.takeUnless { it.isRecycled }?.let { return it }

        val diskFile = File(cacheDir(context), "$key.jpg")
        val cachedDisk =
            withContext(Dispatchers.IO) {
                if (diskFile.exists() && diskFile.length() > 0L) {
                    runCatching { BitmapFactory.decodeFile(diskFile.absolutePath) }.getOrNull()
                } else {
                    null
                }
            }
        if (cachedDisk != null) {
            memoryCache.put(key, cachedDisk)
            return cachedDisk
        }

        val rendered =
            renderOnMainThread(
                context = context.applicationContext,
                html = htmlContent,
                widthPx = safeW,
                heightPx = safeH,
                backgroundArgb = backgroundArgb,
                isDark = isDark,
            ) ?: return null

        memoryCache.put(key, rendered)
        withContext(Dispatchers.IO) {
            runCatching {
                FileOutputStream(diskFile).use { out ->
                    rendered.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }
                pruneDiskCache(cacheDir(context))
            }
        }
        return rendered
    }

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun renderOnMainThread(
        context: Context,
        html: String,
        widthPx: Int,
        heightPx: Int,
        backgroundArgb: Int,
        isDark: Boolean,
    ): Bitmap? =
        withContext(Dispatchers.Main.immediate) {
            suspendCancellableCoroutine { continuation ->
                var settled = false
                var webView: WebView? = null
                var timeoutRunnable: Runnable? = null

                fun finish(result: Bitmap?) {
                    if (settled) return
                    settled = true
                    timeoutRunnable?.let { mainHandler.removeCallbacks(it) }
                    webView?.let { view ->
                        runCatching {
                            view.stopLoading()
                            view.destroy()
                        }
                    }
                    webView = null
                    if (continuation.isActive) {
                        continuation.resume(result)
                    }
                }

                continuation.invokeOnCancellation {
                    mainHandler.post { finish(null) }
                }

                runCatching {
                    val view = WebView(context)
                    webView = view
                    view.setBackgroundColor(backgroundArgb)
                    view.settings.apply {
                        javaScriptEnabled = false
                        blockNetworkLoads = true
                        blockNetworkImage = true
                        allowFileAccess = false
                        allowContentAccess = false
                        @Suppress("DEPRECATION")
                        allowFileAccessFromFileURLs = false
                        @Suppress("DEPRECATION")
                        allowUniversalAccessFromFileURLs = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        cacheMode = WebSettings.LOAD_NO_CACHE
                        domStorageEnabled = false
                        @Suppress("DEPRECATION")
                        databaseEnabled = false
                        javaScriptCanOpenWindowsAutomatically = false
                        setSupportMultipleWindows(false)
                        loadWithOverviewMode = true
                        useWideViewPort = false
                    }

                    val widthSpec = View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY)
                    val heightSpec = View.MeasureSpec.makeMeasureSpec(heightPx, View.MeasureSpec.EXACTLY)
                    view.measure(widthSpec, heightSpec)
                    view.layout(0, 0, widthPx, heightPx)

                    view.webViewClient =
                        object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean = true

                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): WebResourceResponse =
                                WebResourceResponse(
                                    "text/plain",
                                    "utf-8",
                                    ByteArrayInputStream(ByteArray(0)),
                                )

                            override fun onPageFinished(
                                v: WebView?,
                                url: String?,
                            ) {
                                if (settled) return
                                mainHandler.postDelayed({
                                    if (settled || v == null) return@postDelayed
                                    val captured =
                                        runCatching {
                                            v.measure(widthSpec, heightSpec)
                                            v.layout(0, 0, widthPx, heightPx)
                                            val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
                                            val canvas = Canvas(bmp)
                                            canvas.drawColor(backgroundArgb)
                                            v.draw(canvas)
                                            bmp
                                        }.getOrNull()
                                    finish(captured)
                                }, 90L)
                            }
                        }

                    val timeout = Runnable { finish(null) }
                    timeoutRunnable = timeout
                    mainHandler.postDelayed(timeout, 2500L)

                    val themedHtml = wrapWithThemeDefaultIfNeeded(html, isDark)
                    view.loadDataWithBaseURL(null, themedHtml, "text/html", "UTF-8", null)
                }.onFailure {
                    finish(null)
                }
            }
        }

    /**
     * Provides a subtle dark-friendly default text color only when the note itself does not
     * declare `<style>` or `color` rules, preventing illegible black-on-charcoal thumbnails.
     */
    private fun wrapWithThemeDefaultIfNeeded(
        rawHtml: String,
        isDark: Boolean,
    ): String {
        val lower = rawHtml.lowercase()
        if (lower.contains("<style") || lower.contains("color:")) {
            return rawHtml
        }
        val fg = if (isDark) "#E6E6EC" else "#151820"
        val bg = if (isDark) "#222224" else "#EFF3FA"
        return """
            <!DOCTYPE html>
            <html>
            <head><meta charset="utf-8"><style>
            html,body{margin:0;padding:10px;background:$bg;color:$fg;font-family:sans-serif;font-size:13px;line-height:1.45;}
            h1,h2,h3{margin:0 0 6px 0;font-weight:700;}
            p,ul,ol{margin:0 0 6px 0;}
            </style></head>
            <body>$rawHtml</body>
            </html>
            """.trimIndent()
    }

    private fun pruneDiskCache(dir: File) {
        val files = dir.listFiles() ?: return
        val maxBytes = 12L * 1024L * 1024L
        var total = files.sumOf { it.length() }
        if (files.size <= 100 && total <= maxBytes) return
        val sorted = files.sortedBy { it.lastModified() }
        var remaining = files.size
        for (file in sorted) {
            if (remaining <= 70 && total <= maxBytes * 3 / 4) break
            val len = file.length()
            if (file.delete()) {
                total -= len
                remaining--
            }
        }
    }
}
