// SPDX-License-Identifier: GPL-3.0-only

package com.hellojuicystudio.gaveta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class CategoryPreview(
    val name: String,
    val icon: Int,
)

private data class HomeTab(
    val lineIcon: Int,
    val filledIcon: Int,
    val contentDescription: String,
)

private val categoryPreviews =
    listOf(
        CategoryPreview("Recentes", R.drawable.solar_clock_circle_linear),
        CategoryPreview("Documentos", R.drawable.solar_document_text_linear),
        CategoryPreview("Imagens", R.drawable.solar_gallery_linear),
        CategoryPreview("Vídeos", R.drawable.solar_video_frame_play_horizontal_linear),
        CategoryPreview("Músicas", R.drawable.solar_music_note_linear),
        CategoryPreview("Compactados", R.drawable.solar_archive_linear),
        CategoryPreview("APKs", R.drawable.solar_smartphone_linear),
        CategoryPreview("Mais", R.drawable.solar_menu_dots_linear),
    )

private val homeTabs =
    listOf(
        HomeTab(
            lineIcon = R.drawable.solar_clock_circle_linear,
            filledIcon = R.drawable.solar_clock_circle_bold,
            contentDescription = "Recentes",
        ),
        HomeTab(
            lineIcon = R.drawable.solar_folder_open_linear,
            filledIcon = R.drawable.solar_folder_open_bold,
            contentDescription = "Armazenamento",
        ),
        HomeTab(
            lineIcon = R.drawable.solar_settings_linear,
            filledIcon = R.drawable.solar_settings_bold,
            contentDescription = "Configurações",
        ),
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(44.dp),
                                    shape = CircleShape,
                                    color = colors.primaryContainer,
                                ) {
                                    BoxedGlyph(
                                        glyph = "G",
                                        color = colors.onPrimaryContainer,
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                    Text(
                                        text = "Solar Icons: 480 Design · CC BY 4.0",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = CircleShape,
                                color = colors.surfaceVariant,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.solar_bell_linear),
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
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
                            Icon(
                                painter = painterResource(R.drawable.solar_info_circle_linear),
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp),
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
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val darkTheme = isSystemInDarkTheme()
    val selectedColor = if (darkTheme) MaterialTheme.colorScheme.primary else Color.White
    val unselectedColor = Color(0xFFB9C4D3)

    // The surface extends behind the system navigation area, as in the reference.
    Surface(color = dockDarkBackground) {
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(76.dp)
                    .selectableGroup(),
        ) {
            // Three existing tabs and the existing non-functional add placeholder only.
            val slotWidth = maxWidth / 5
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                homeTabs.take(2).forEachIndexed { index, tab ->
                    DockTab(
                        tab = tab,
                        selected = selectedTabIndex == index,
                        selectedColor = selectedColor,
                        unselectedColor = unselectedColor,
                        onClick = { selectedTabIndex = index },
                        modifier = Modifier.width(slotWidth),
                    )
                }
                Spacer(modifier = Modifier.width(slotWidth))
                DockTab(
                    tab = homeTabs[2],
                    selected = selectedTabIndex == 2,
                    selectedColor = selectedColor,
                    unselectedColor = unselectedColor,
                    onClick = { selectedTabIndex = 2 },
                    modifier = Modifier.width(slotWidth),
                )
                Spacer(modifier = Modifier.width(slotWidth))
            }
            // TODO: The plus button is a placeholder and currently has no action.
            Surface(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .width(slotWidth * 1.25f)
                        .height(48.dp)
                        .semantics {
                            role = Role.Button
                            contentDescription = "Adicionar, indisponível"
                            disabled()
                        },
                shape = CircleShape,
                color = Color.White,
            ) {
                BoxedGlyph(glyph = "+", color = dockDarkBackground)
            }
        }
    }
}

@Composable
private fun DockTab(
    tab: HomeTab,
    selected: Boolean,
    selectedColor: Color,
    unselectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .height(64.dp)
                .selectable(selected = selected, role = Role.Tab, onClick = onClick)
                .semantics(mergeDescendants = true) {
                    contentDescription = tab.contentDescription
                },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(if (selected) tab.filledIcon else tab.lineIcon),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            colorFilter = if (selected) null else ColorFilter.tint(unselectedColor),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier =
                Modifier
                    .size(4.dp)
                    .background(if (selected) selectedColor else Color.Transparent, CircleShape),
        )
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
                Icon(
                    painter = painterResource(category.icon),
                    contentDescription = null,
                    tint = categoryAccents[accentIndex],
                    modifier = Modifier.size(20.dp),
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
