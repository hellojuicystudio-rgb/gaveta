// SPDX-License-Identifier: GPL-3.0-only

package com.hellojuicystudio.gaveta

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class CategoryPreview(
    val name: String,
    val glyph: String,
)

private data class HomeTab(
    val name: String,
    val glyph: String,
)

private val categoryPreviews =
    listOf(
        CategoryPreview("Recentes", "◷"),
        CategoryPreview("Documentos", "▤"),
        CategoryPreview("Imagens", "▧"),
        CategoryPreview("Vídeos", "▶"),
        CategoryPreview("Músicas", "♫"),
        CategoryPreview("Compactados", "▣"),
        CategoryPreview("APKs", "APK"),
        CategoryPreview("Mais", "•••"),
    )

private val homeTabs =
    listOf(
        HomeTab("Início", "⌂"),
        HomeTab("Categorias", "▤"),
    )

@Composable
fun GavetaHomeScreen() {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.background),
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = colors.primary,
                            ) {
                                BoxedGlyph(
                                    glyph = "G",
                                    color = colors.onPrimary,
                                )
                            }
                            Column {
                                Text(
                                    text = "Gaveta",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "BUILD INTERNO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Olá!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Vamos deixar tudo em ordem?",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurface,
                            )
                        }
                    }
                }
            }

            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.primaryContainer,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surface,
                        ) {
                            BoxedGlyph(
                                glyph = "i",
                                color = colors.primary,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Primeira versão interna",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text =
                                    "Esta tela é o começo do Gaveta. O acesso e as operações " +
                                        "com arquivos ainda não estão habilitados.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurface,
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Categorias",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Atalhos visuais previstos para a navegação de arquivos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface,
                        )
                    }
                    CategoryPreviewGrid()
                }
            }
        }

        HomeBottomBar()
    }
}

@Composable
private fun HomeBottomBar() {
    val colors = MaterialTheme.colorScheme
    val barColor = if (isSystemInDarkTheme()) Color(0xFF1A2230) else colors.primaryContainer
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = barColor,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                homeTabs.forEachIndexed { index, tab ->
                    val isSelected = selectedTabIndex == index
                    val selectionProgress by
                        animateFloatAsState(
                            targetValue = if (isSelected) 1f else 0f,
                            animationSpec = tween(durationMillis = 220),
                            label = "homeTabSelection",
                        )

                    Row(
                        modifier =
                            Modifier
                                .width(52.dp + 88.dp * selectionProgress)
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) colors.primary else Color.Transparent,
                                )
                                .clickable { selectedTabIndex = index }
                                .padding(horizontal = 12.dp)
                                .clipToBounds(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = tab.glyph,
                            color = if (isSelected) colors.onPrimary else colors.primary,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = tab.name,
                            modifier =
                                Modifier
                                    .width(88.dp * selectionProgress)
                                    .alpha(selectionProgress),
                            color = if (isSelected) colors.onPrimary else colors.onSurface,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = colors.secondaryContainer,
                ) {
                    BoxedGlyph(
                        glyph = "+",
                        color = colors.onSecondaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryPreviewGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        categoryPreviews.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { category ->
                    CategoryCard(
                        category = category,
                        accentIndex = categoryPreviews.indexOf(category),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: CategoryPreview,
    accentIndex: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val categoryAccents =
        listOf(
            colors.primary,
            colors.secondary,
            colors.primary.copy(alpha = 0.9f),
            colors.secondary.copy(alpha = 0.9f),
            colors.onPrimaryContainer,
            colors.onSecondaryContainer,
            colors.primary.copy(alpha = 0.72f),
            colors.secondary.copy(alpha = 0.72f),
        )

    Surface(
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(11.dp),
                color = colors.secondaryContainer,
            ) {
                BoxedGlyph(
                    glyph = category.glyph,
                    color = categoryAccents[accentIndex],
                )
            }
            Spacer(modifier = Modifier.width(9.dp))
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun BoxedGlyph(
    glyph: String,
    color: Color,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = glyph,
            color = color,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
