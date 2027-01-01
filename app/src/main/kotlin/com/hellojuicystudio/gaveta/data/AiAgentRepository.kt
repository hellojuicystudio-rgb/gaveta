// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.data

import java.time.Instant
import java.util.UUID

sealed interface AiProposedAction {
    data class OpenCategory(
        val category: FileCategory,
        val label: String,
    ) : AiProposedAction

    data class CreateFolder(
        val folderName: String,
        val label: String,
    ) : AiProposedAction

    data class OpenSuggestion(
        val kind: SuggestionKind,
        val label: String,
    ) : AiProposedAction
}

data class AiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: Instant = Instant.now(),
    val isPlaceholder: Boolean = false,
    val suggestedActions: List<AiProposedAction> = emptyList(),
)

data class AiWorkspaceSnapshot(
    val categoryCounts: List<CategoryCount>,
    val recentFiles: List<IndexedFileItem>,
    val suggestions: List<HomeSuggestion>,
    val emptyFolderCount: Int,
)

interface AiAgentRepository {
    val isPlaceholderMode: Boolean

    suspend fun respond(
        prompt: String,
        snapshot: AiWorkspaceSnapshot,
    ): AiChatMessage
}

/**
 * Local placeholder implementation used when Firebase AI Logic is not configured.
 * It generates clearly labeled preview responses derived from the user's real file
 * counts, recent files, and cleanup suggestions — never makes network calls or
 * hardcodes API keys.
 */
class PlaceholderAiAgentRepository : AiAgentRepository {
    override val isPlaceholderMode: Boolean = true

    override suspend fun respond(
        prompt: String,
        snapshot: AiWorkspaceSnapshot,
    ): AiChatMessage {
        val lower = prompt.lowercase()
        val totalFiles = snapshot.categoryCounts.sumOf { it.count }
        val topCategory = snapshot.categoryCounts.maxByOrNull { it.count }
        val docCount = snapshot.categoryCounts.find { it.category == FileCategory.DOCUMENTS }?.count ?: 0
        val imgCount = snapshot.categoryCounts.find { it.category == FileCategory.IMAGES }?.count ?: 0
        val vidCount = snapshot.categoryCounts.find { it.category == FileCategory.VIDEOS }?.count ?: 0
        val largestSuggestion = snapshot.suggestions.firstOrNull()

        val responseText: String
        val actions = mutableListOf<AiProposedAction>()

        when {
            lower.contains("limp") || lower.contains("espaç") || lower.contains("espac") || lower.contains("grande") -> {
                responseText =
                    if (largestSuggestion != null) {
                        "Prévia local (modo demonstração): encontrei \"${largestSuggestion.title}\" (${largestSuggestion.metricText}) " +
                            "e ${snapshot.emptyFolderCount} pasta(s) vazia(s). Revise a sugestão abaixo antes de aplicar qualquer mudança."
                    } else {
                        "Prévia local (modo demonstração): não há sugestões críticas de limpeza agora. " +
                            "Você tem $totalFiles arquivo(s) catalogados e ${snapshot.emptyFolderCount} pasta(s) vazia(s)."
                    }
                if (largestSuggestion != null) {
                    actions.add(
                        AiProposedAction.OpenSuggestion(
                            kind = largestSuggestion.kind,
                            label = "Revisar: ${largestSuggestion.title}",
                        ),
                    )
                }
            }

            lower.contains("doc") || lower.contains("nota") || lower.contains("texto") || lower.contains("pdf") -> {
                responseText =
                    "Prévia local (modo demonstração): existem $docCount documento(s) em suas origens (incluindo .txt, .md e .html). " +
                    "Você pode abrir Documentos para revisar ou criar uma pasta dedicada."
                actions.add(AiProposedAction.OpenCategory(FileCategory.DOCUMENTS, "Abrir Documentos"))
                actions.add(AiProposedAction.CreateFolder("Documentos Organizados", "Criar pasta \"Documentos Organizados\""))
            }

            lower.contains("foto") || lower.contains("imag") || lower.contains("vídeo") || lower.contains("video") -> {
                responseText =
                    "Prévia local (modo demonstração): há $imgCount imagem(ns) e $vidCount vídeo(s) catalogados. " +
                    "Deseja revisar uma dessas categorias ou criar uma pasta para agrupar mídias?"
                actions.add(AiProposedAction.OpenCategory(FileCategory.IMAGES, "Abrir Imagens"))
                actions.add(AiProposedAction.OpenCategory(FileCategory.VIDEOS, "Abrir Vídeos"))
            }

            else -> {
                val recentSummary =
                    if (snapshot.recentFiles.isNotEmpty()) {
                        " Os mais recentes incluem ${snapshot.recentFiles.take(3).joinToString(", ") { it.item.name }}."
                    } else {
                        ""
                    }
                val topLabel =
                    topCategory?.let { "${it.count} em ${categoryNamePt(it.category)}" } ?: "nenhuma categoria com itens"
                responseText =
                    "Prévia local (modo demonstração): hoje você tem $totalFiles arquivo(s) " +
                    "catalogados, com destaque para $topLabel.$recentSummary " +
                    "Para respostas reais do Gemini neste módulo, conecte o Firebase AI Logic."
                if (topCategory != null && topCategory.count > 0) {
                    actions.add(
                        AiProposedAction.OpenCategory(
                            category = topCategory.category,
                            label = "Ver ${categoryNamePt(topCategory.category)}",
                        ),
                    )
                }
                if (largestSuggestion != null) {
                    actions.add(
                        AiProposedAction.OpenSuggestion(
                            kind = largestSuggestion.kind,
                            label = "Revisar: ${largestSuggestion.title}",
                        ),
                    )
                }
            }
        }

        return AiChatMessage(
            isUser = false,
            text = responseText,
            isPlaceholder = true,
            suggestedActions = actions,
        )
    }

    private fun categoryNamePt(category: FileCategory): String =
        when (category) {
            FileCategory.RECENT -> "Recentes"
            FileCategory.DOCUMENTS -> "Documentos"
            FileCategory.IMAGES -> "Imagens"
            FileCategory.VIDEOS -> "Vídeos"
            FileCategory.AUDIO -> "Músicas"
            FileCategory.ARCHIVES -> "Compactados"
            FileCategory.APKS -> "APKs"
            FileCategory.MORE -> "Mais"
        }
}
