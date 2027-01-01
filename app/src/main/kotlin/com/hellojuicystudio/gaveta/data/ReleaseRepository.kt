// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import com.hellojuicystudio.gaveta.core.model.InvalidReleaseAssetException
import com.hellojuicystudio.gaveta.core.model.Release
import com.hellojuicystudio.gaveta.core.model.ReleaseAsset
import com.hellojuicystudio.gaveta.core.model.ReleaseAssetId
import com.hellojuicystudio.gaveta.core.model.ReleaseId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

sealed interface ReleaseCheckResult {
    data class Found(
        val releases: List<Release>,
    ) : ReleaseCheckResult

    data object Empty : ReleaseCheckResult

    data object NotModified : ReleaseCheckResult

    data object RateLimited : ReleaseCheckResult

    data class Failure(
        val reason: String,
    ) : ReleaseCheckResult
}

interface ReleaseRepository {
    suspend fun fetchReleases(includePrereleases: Boolean): ReleaseCheckResult
}

class GitHubReleaseRepository(
    private val ioDispatcher: CoroutineDispatcher,
) : ReleaseRepository {
    private var cachedEtag: String? = null
    private var cachedReleases: List<Release> = emptyList()

    override suspend fun fetchReleases(includePrereleases: Boolean): ReleaseCheckResult =
        withContext(ioDispatcher) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL("https://api.github.com/repos/hellojuicystudio-rgb/gaveta/releases?per_page=10")
                connection =
                    (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8_000
                        readTimeout = 8_000
                        setRequestProperty("Accept", "application/vnd.github+json")
                        setRequestProperty("User-Agent", "Gaveta-Android")
                        cachedEtag?.let { setRequestProperty("If-None-Match", it) }
                    }
                val code = connection.responseCode
                when (code) {
                    HttpURLConnection.HTTP_NOT_MODIFIED -> {
                        val filtered = filterReleases(cachedReleases, includePrereleases)
                        if (filtered.isEmpty()) ReleaseCheckResult.Empty else ReleaseCheckResult.NotModified
                    }

                    HttpURLConnection.HTTP_FORBIDDEN, 429 -> {
                        ReleaseCheckResult.RateLimited
                    }

                    HttpURLConnection.HTTP_OK -> {
                        connection.getHeaderField("ETag")?.let { cachedEtag = it }
                        val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                        val parsed = parseReleases(body)
                        cachedReleases = parsed
                        val filtered = filterReleases(parsed, includePrereleases)
                        if (filtered.isEmpty()) {
                            ReleaseCheckResult.Empty
                        } else {
                            ReleaseCheckResult.Found(filtered)
                        }
                    }

                    else -> {
                        ReleaseCheckResult.Failure("Resposta HTTP $code ao consultar releases.")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ReleaseCheckResult.Failure("Sem conexão ou erro ao consultar o GitHub Releases.")
            } finally {
                connection?.disconnect()
            }
        }

    private fun filterReleases(
        releases: List<Release>,
        includePrereleases: Boolean,
    ): List<Release> = if (includePrereleases) releases else releases.filter { !it.isPrerelease }

    private fun parseReleases(jsonBody: String): List<Release> {
        val array = JSONArray(jsonBody)
        val results = mutableListOf<Release>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id").takeIf { it.isNotEmpty() } ?: continue
            val tag = obj.optString("tag_name").takeIf { it.isNotBlank() } ?: continue
            val title = obj.optString("name", "")
            val notes = obj.optString("body", "")
            val isPrerelease = obj.optBoolean("prerelease", false)
            val publishedAt =
                obj
                    .optString(
                        "published_at",
                    ).takeIf { it.isNotBlank() }
                    ?.let { runCatching { Instant.parse(it) }.getOrNull() }
            val assetsArray = obj.optJSONArray("assets") ?: JSONArray()
            val assets = mutableListOf<ReleaseAsset>()
            for (j in 0 until assetsArray.length()) {
                val assetObj = assetsArray.optJSONObject(j) ?: continue
                val assetId = assetObj.optString("id").takeIf { it.isNotEmpty() } ?: continue
                val name = assetObj.optString("name").takeIf { it.isNotBlank() } ?: continue
                val size = if (assetObj.has("size") && !assetObj.isNull("size")) assetObj.optLong("size").coerceAtLeast(0L) else null
                val digest = assetObj.optString("digest", "").removePrefix("sha256:").takeIf { it.isNotBlank() }
                try {
                    assets +=
                        ReleaseAsset(
                            id = ReleaseAssetId(assetId),
                            name = name,
                            sizeBytes = size,
                            sha256 = digest,
                        )
                } catch (_: InvalidReleaseAssetException) {
                    // Skip malformed release asset metadata without failing the entire listing.
                }
            }
            results +=
                Release(
                    releaseId = ReleaseId(id),
                    tag = tag,
                    title = title,
                    notes = notes,
                    isPrerelease = isPrerelease,
                    publishedAt = publishedAt,
                    assets = assets,
                )
        }
        return results
    }
}
