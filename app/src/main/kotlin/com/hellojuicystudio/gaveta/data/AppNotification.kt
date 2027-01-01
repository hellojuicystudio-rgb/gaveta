// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import com.hellojuicystudio.gaveta.core.model.Release
import java.time.Instant

/**
 * Grouping buckets for local Gaveta notifications.
 */
enum class NotificationGroup {
    STORAGE,
    CLEANUP,
    IMPORT,
    ORIGINS,
    UPDATE,
}

/**
 * Action triggered by the primary button on a notification card.
 */
sealed interface NotificationAction {
    data object OpenStorage : NotificationAction

    data class ReviewSuggestion(
        val kind: SuggestionKind,
    ) : NotificationAction

    data object OpenImportDestination : NotificationAction

    data object ReconnectOrigin : NotificationAction

    data object OpenUpdates : NotificationAction
}

/**
 * Real local event notification rendered in both the Notifications sheet
 * and the Home rotating greeting (single source of truth).
 */
data class AppNotification(
    val id: String,
    val group: NotificationGroup,
    val title: String,
    val detail: String,
    val timestamp: Instant,
    val actionLabel: String,
    val action: NotificationAction,
    val isUnread: Boolean = true,
    val isWarning: Boolean = false,
    val greetingChipLabel: String? = null,
)

/**
 * Recorded outcome of a real document import batch, including SHA-256 verification status.
 */
data class ImportNotificationEvent(
    val id: String,
    val sourceLabel: String,
    val totalCount: Int,
    val verifiedCount: Int,
    val failedCount: Int,
    val failedReason: String?,
    val completedAt: Instant,
)

private const val HIGH_STORAGE_THRESHOLD_PERCENT = 90
private const val MAX_IMPORT_NOTIFICATIONS = 5

/**
 * Builds the ordered list of real local notifications solely from actual app state and events.
 * Returns an empty list when no qualifying local event exists.
 */
fun buildAppNotifications(
    sources: List<StorageSource>,
    overview: StorageOverview?,
    homeSuggestions: List<HomeSuggestion>,
    importEvents: List<ImportNotificationEvent>,
    latestRelease: Release?,
    lastScanAt: Instant?,
    updateCheckedAt: Instant?,
    readIds: Set<String>,
    dismissedIds: Set<String>,
): List<AppNotification> {
    val fallbackTime = lastScanAt ?: Instant.now()
    val raw = mutableListOf<AppNotification>()

    // 1. Armazenamento acima de 90%
    val primaryVolume = overview?.volumes?.firstOrNull()
    val capacity = primaryVolume?.capacity
    val totalBytes = capacity?.totalBytes?.takeIf { it > 0L }
    val availableBytes = capacity?.availableBytes ?: capacity?.freeBytes
    if (capacity != null && totalBytes != null && availableBytes != null) {
        val used = (totalBytes - availableBytes).coerceIn(0L, totalBytes)
        val usedPercent = ((used.toFloat() / totalBytes.toFloat()) * 100f).toInt().coerceIn(0, 100)
        if (usedPercent >= HIGH_STORAGE_THRESHOLD_PERCENT) {
            raw +=
                AppNotification(
                    id = "storage_high_$usedPercent",
                    group = NotificationGroup.STORAGE,
                    title = "Armazenamento em $usedPercent%",
                    detail =
                        "${Formatters.formatBytesPrecise(
                            used,
                        )} de ${Formatters.formatBytesPrecise(totalBytes)} usados. Revise arquivos para liberar espaço.",
                    timestamp = capacity.sampledAt,
                    actionLabel = "Revisar",
                    action = NotificationAction.OpenStorage,
                    isWarning = true,
                    greetingChipLabel = "$usedPercent% em uso",
                )
        }
    }

    // 2. Limpeza: arquivos acima de 100 MB ou duplicados na última varredura
    val largeSuggestion = homeSuggestions.find { it.kind == SuggestionKind.LARGE_FILES }
    if (largeSuggestion != null && largeSuggestion.items.isNotEmpty()) {
        val count = largeSuggestion.items.size
        val title = if (count == 1) "1 arquivo grande" else "$count arquivos grandes"
        raw +=
            AppNotification(
                id = "cleanup_large_${count}_${largeSuggestion.metricText}",
                group = NotificationGroup.CLEANUP,
                title = title,
                detail = "Acima de 100 MB na última varredura • ${largeSuggestion.metricText}.",
                timestamp = fallbackTime,
                actionLabel = "Revisar",
                action = NotificationAction.ReviewSuggestion(SuggestionKind.LARGE_FILES),
                isWarning = true,
                greetingChipLabel = largeSuggestion.metricText,
            )
    }

    val duplicateSuggestion = homeSuggestions.find { it.kind == SuggestionKind.DUPLICATES }
    if (duplicateSuggestion != null && duplicateSuggestion.items.isNotEmpty()) {
        val count = duplicateSuggestion.items.size
        val title = if (count == 1) "1 arquivo duplicado" else "$count duplicados"
        raw +=
            AppNotification(
                id = "cleanup_dup_${count}_${duplicateSuggestion.metricText}",
                group = NotificationGroup.CLEANUP,
                title = title,
                detail = "Mesmo nome e tamanho na última varredura • ${duplicateSuggestion.metricText}.",
                timestamp = fallbackTime,
                actionLabel = "Revisar",
                action = NotificationAction.ReviewSuggestion(SuggestionKind.DUPLICATES),
                isWarning = true,
                greetingChipLabel = duplicateSuggestion.metricText,
            )
    }

    // 3. Importação: resultado real com verificação SHA-256
    importEvents.take(MAX_IMPORT_NOTIFICATIONS).forEach { event ->
        val (title, detail, isWarning, chip) =
            when {
                event.failedCount == 0 -> {
                    Quad(
                        if (event.verifiedCount == 1) "Importação verificada" else "${event.verifiedCount} itens verificados",
                        "SHA-256 conferido em ${event.sourceLabel}.",
                        false,
                        "SHA-256 ok",
                    )
                }

                event.verifiedCount > 0 -> {
                    Quad(
                        "${event.verifiedCount} de ${event.totalCount} importados",
                        "Falha na verificação SHA-256 em ${event.failedCount} item(ns): ${event.failedReason.orEmpty().ifBlank {
                            "erro de leitura"
                        }}",
                        true,
                        "${event.failedCount} falha(s)",
                    )
                }

                else -> {
                    Quad(
                        "Falha na importação",
                        event.failedReason?.takeIf { it.isNotBlank() }
                            ?: "Não foi possível verificar o SHA-256 dos arquivos.",
                        true,
                        "Falha SHA-256",
                    )
                }
            }
        raw +=
            AppNotification(
                id = event.id,
                group = NotificationGroup.IMPORT,
                title = title,
                detail = detail,
                timestamp = event.completedAt,
                actionLabel = "Ver resultado",
                action = NotificationAction.OpenImportDestination,
                isWarning = isWarning,
                greetingChipLabel = chip,
            )
    }

    // 4. Origens: pasta SAF ou cartão SD desconectada
    sources
        .filter { !it.isAccessible }
        .forEach { source ->
            raw +=
                AppNotification(
                    id = "origin_disconnected_${source.sourceId.value}",
                    group = NotificationGroup.ORIGINS,
                    title = "${source.label} desconectada",
                    detail = "A permissão da pasta SAF ou cartão SD foi revogada ou não está acessível.",
                    timestamp = fallbackTime,
                    actionLabel = "Reconectar",
                    action = NotificationAction.ReconnectOrigin,
                    isWarning = true,
                    greetingChipLabel = "Reconectar",
                )
        }

    // 5. Atualização: nova versão nas GitHub Releases após verificação manual
    if (latestRelease != null) {
        val releaseTitle = latestRelease.title.orEmpty()
        val releaseDetail =
            if (releaseTitle.isNotBlank()) {
                "$releaseTitle disponível no GitHub Releases."
            } else {
                "Versão ${latestRelease.tag} encontrada após verificação manual."
            }
        raw +=
            AppNotification(
                id = "update_release_${latestRelease.tag}",
                group = NotificationGroup.UPDATE,
                title = "Nova versão ${latestRelease.tag}",
                detail = releaseDetail,
                timestamp = latestRelease.publishedAt ?: updateCheckedAt ?: fallbackTime,
                actionLabel = "Ver resultado",
                action = NotificationAction.OpenUpdates,
                isWarning = false,
                greetingChipLabel = latestRelease.tag,
            )
    }

    return raw
        .filterNot { it.id in dismissedIds }
        .map { it.copy(isUnread = it.id !in readIds) }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)
