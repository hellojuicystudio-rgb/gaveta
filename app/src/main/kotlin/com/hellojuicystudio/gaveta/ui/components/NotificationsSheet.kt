// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.data.AppNotification
import com.hellojuicystudio.gaveta.data.NotificationGroup
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnZipContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryOnZipContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZip
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipContainerDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipContainerLight
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipDark
import com.hellojuicystudio.gaveta.ui.theme.GavetaCategoryZipOnPrimaryDark
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import com.hellojuicystudio.gaveta.ui.theme.tabularBold
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SheetTopShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val NotificationCardShape = RoundedCornerShape(24.dp)
private const val DISMISS_DURATION_MS = 200

private val NotificationGroupOrder =
    listOf(
        NotificationGroup.STORAGE,
        NotificationGroup.CLEANUP,
        NotificationGroup.IMPORT,
        NotificationGroup.ORIGINS,
        NotificationGroup.UPDATE,
    )

private data class NotificationVisual(
    val containerColor: Color,
    val onContainerColor: Color,
    val badgeColor: Color,
    val onBadgeColor: Color,
    val shape: Shape,
    @DrawableRes val iconRes: Int,
)

@Composable
private fun notificationVisual(
    notification: AppNotification,
    isDark: Boolean,
): NotificationVisual {
    val scheme = MaterialTheme.colorScheme
    return when (notification.group) {
        NotificationGroup.STORAGE -> {
            NotificationVisual(
                containerColor = if (isDark) GavetaCategoryZipContainerDark else GavetaCategoryZipContainerLight,
                onContainerColor = if (isDark) GavetaCategoryOnZipContainerDark else GavetaCategoryOnZipContainerLight,
                badgeColor = if (isDark) GavetaCategoryZipDark else GavetaCategoryZip,
                onBadgeColor = if (isDark) GavetaCategoryZipOnPrimaryDark else com.hellojuicystudio.gaveta.ui.theme.GavetaSoftWhite,
                shape = Cookie8Shape,
                iconRes = R.drawable.solar_storage_outline,
            )
        }

        NotificationGroup.CLEANUP -> {
            NotificationVisual(
                containerColor = scheme.tertiaryContainer,
                onContainerColor = scheme.onTertiaryContainer,
                badgeColor = scheme.tertiary,
                onBadgeColor = scheme.onTertiary,
                shape = Cookie12Shape,
                iconRes = R.drawable.solar_trash_outline,
            )
        }

        NotificationGroup.IMPORT -> {
            if (notification.isWarning) {
                NotificationVisual(
                    containerColor = scheme.errorContainer,
                    onContainerColor = scheme.onErrorContainer,
                    badgeColor = scheme.error,
                    onBadgeColor = scheme.onError,
                    shape = Clover4Shape,
                    iconRes = R.drawable.solar_warning_outline,
                )
            } else {
                NotificationVisual(
                    containerColor = scheme.secondaryContainer,
                    onContainerColor = scheme.onSecondaryContainer,
                    badgeColor = scheme.secondary,
                    onBadgeColor = scheme.onSecondary,
                    shape = Flower6Shape,
                    iconRes = R.drawable.solar_check_circle_outline,
                )
            }
        }

        NotificationGroup.ORIGINS -> {
            NotificationVisual(
                containerColor = scheme.errorContainer,
                onContainerColor = scheme.onErrorContainer,
                badgeColor = scheme.error,
                onBadgeColor = scheme.onError,
                shape = SquircleShape,
                iconRes = R.drawable.solar_warning_outline,
            )
        }

        NotificationGroup.UPDATE -> {
            NotificationVisual(
                containerColor = scheme.primaryContainer,
                onContainerColor = scheme.onPrimaryContainer,
                badgeColor = scheme.primary,
                onBadgeColor = scheme.onPrimary,
                shape = Cookie12Shape,
                iconRes = R.drawable.solar_update_outline,
            )
        }
    }
}

@Composable
private fun groupLabel(group: NotificationGroup): String =
    when (group) {
        NotificationGroup.STORAGE -> stringResource(R.string.notifications_group_storage)
        NotificationGroup.CLEANUP -> stringResource(R.string.notifications_group_cleanup)
        NotificationGroup.IMPORT -> stringResource(R.string.notifications_group_import)
        NotificationGroup.ORIGINS -> stringResource(R.string.notifications_group_origins)
        NotificationGroup.UPDATE -> stringResource(R.string.notifications_group_update)
    }

private fun formatNotificationTime(timestamp: Instant): String {
    val zone = ZoneId.systemDefault()
    val local = timestamp.atZone(zone)
    val today = LocalDate.now(zone)
    val locale = Locale.forLanguageTag("pt-BR")
    return if (local.toLocalDate() == today) {
        DateTimeFormatter.ofPattern("HH:mm", locale).format(local)
    } else {
        DateTimeFormatter.ofPattern("d MMM, HH:mm", locale).format(local)
    }
}

/**
 * Material 3 Expressive ModalBottomSheet for real local Gaveta notifications.
 * Uses charcoal `surfaceContainerHigh`, 28.dp top corners, drag handle, zero blur/glass/colored shadow,
 * spring entry, swipe/button dismiss with 200ms slide+collapse (fade-only on reduced motion),
 * and stays completely independent of the pure-black dock.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<AppNotification>,
    unreadCount: Int,
    onDismissSheet: () -> Unit,
    onMarkAllRead: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onActionClick: (AppNotification) -> Unit,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val entryProgress = remember { Animatable(if (animationsEnabled) 0f else 1f) }

    LaunchedEffect(animationsEnabled) {
        if (animationsEnabled) {
            entryProgress.animateTo(1f, animationSpec = expressiveSpring())
        } else {
            entryProgress.animateTo(1f, animationSpec = snap())
        }
    }

    val grouped =
        remember(notifications) {
            val byGroup = notifications.groupBy { it.group }
            NotificationGroupOrder.mapNotNull { group ->
                val list = byGroup[group].orEmpty()
                if (list.isNotEmpty()) group to list else null
            }
        }

    val hasOverlayHost = LocalOverlayBlurController.current != null
    RegisterOverlayBlur(active = true)

    ModalBottomSheet(
        onDismissRequest = onDismissSheet,
        sheetState = sheetState,
        shape = SheetTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = if (hasOverlayHost) Color.Transparent else Color.Black.copy(alpha = 0.32f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            )
        },
        modifier = Modifier.testTag("notifications_sheet"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val p = entryProgress.value.coerceIn(0f, 1.05f)
                        alpha = p.coerceIn(0f, 1f)
                        if (animationsEnabled) {
                            translationY = (1f - p) * 28f
                        }
                    }.padding(bottom = 24.dp),
        ) {
            // Sheet header: "Notificações" + unread badge + "Marcar todas como lidas"
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(R.string.home_notifications),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (unreadCount > 0) {
                        Box(
                            modifier =
                                Modifier
                                    .heightIn(min = 24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                                    .testTag("notifications_unread_badge"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unreadCount.toString(),
                                style = MaterialTheme.typography.labelLarge.tabularBold(),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                            )
                        }
                    }
                }
                TextButton(
                    onClick = onMarkAllRead,
                    enabled = unreadCount > 0,
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .testTag("notifications_mark_all_read"),
                ) {
                    Text(
                        text = stringResource(R.string.notifications_mark_all_read),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }

            if (grouped.isEmpty()) {
                NotificationsEmptyState(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 40.dp),
                )
            } else {
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 520.dp),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    grouped.forEach { (group, groupItems) ->
                        item(key = "group_header_${group.name}") {
                            Text(
                                text = groupLabel(group),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier =
                                    Modifier
                                        .padding(horizontal = 4.dp)
                                        .padding(top = 6.dp, bottom = 2.dp),
                            )
                        }
                        items(
                            items = groupItems,
                            key = { it.id },
                        ) { notification ->
                            DismissibleNotificationCard(
                                notification = notification,
                                animationsEnabled = animationsEnabled,
                                onDismiss = { onDismissNotification(notification.id) },
                                onActionClick = { onActionClick(notification) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DismissibleNotificationCard(
    notification: AppNotification,
    animationsEnabled: Boolean,
    onDismiss: () -> Unit,
    onActionClick: () -> Unit,
) {
    var visible by remember(notification.id) { mutableStateOf(true) }
    var dismissDirection by remember(notification.id) { mutableStateOf(1) }

    LaunchedEffect(visible) {
        if (!visible) {
            delay(DISMISS_DURATION_MS.toLong())
            onDismiss()
        }
    }

    val exitSpec =
        if (animationsEnabled) {
            slideOutHorizontally(tween(DISMISS_DURATION_MS)) { fullWidth ->
                dismissDirection * fullWidth
            } + shrinkVertically(tween(DISMISS_DURATION_MS)) + fadeOut(tween(DISMISS_DURATION_MS))
        } else {
            fadeOut(tween(DISMISS_DURATION_MS))
        }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(if (animationsEnabled) expressiveSpring() else snap()),
        exit = exitSpec,
    ) {
        val dismissState =
            rememberSwipeToDismissBoxState(
                confirmValueChange = { value ->
                    if (value != SwipeToDismissBoxValue.Settled) {
                        dismissDirection =
                            if (value == SwipeToDismissBoxValue.StartToEnd) 1 else -1
                        visible = false
                        true
                    } else {
                        false
                    }
                },
            )

        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {},
            enableDismissFromStartToEnd = true,
            enableDismissFromEndToStart = true,
        ) {
            NotificationCard(
                notification = notification,
                onActionClick = onActionClick,
                onDismissClick = {
                    dismissDirection = 1
                    visible = false
                },
            )
        }
    }
}

@Composable
private fun NotificationCard(
    notification: AppNotification,
    onActionClick: () -> Unit,
    onDismissClick: () -> Unit,
) {
    val extended = LocalGavetaColors.current
    val visual = notificationVisual(notification, extended.isDark)
    val timeText = remember(notification.timestamp) { formatNotificationTime(notification.timestamp) }

    ElevatedCard(
        shape = NotificationCardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = visual.containerColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("notification_card_${notification.id}"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OrganicIconBadge(
                    iconRes = visual.iconRes,
                    shape = visual.shape,
                    containerColor = visual.badgeColor,
                    iconTint = visual.onBadgeColor,
                    sizeDp = 44,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (notification.isUnread) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .testTag("notification_unread_dot_${notification.id}"),
                            )
                        }
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = visual.onContainerColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = notification.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = visual.onContainerColor.copy(alpha = 0.88f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = visual.onContainerColor.copy(alpha = 0.74f),
                        maxLines = 1,
                    )
                }
                IconButton(
                    onClick = onDismissClick,
                    modifier =
                        Modifier
                            .size(48.dp)
                            .testTag("notification_dismiss_${notification.id}"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.solar_close_outline),
                        contentDescription = stringResource(R.string.notifications_dismiss),
                        tint = visual.onContainerColor.copy(alpha = 0.82f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 56.dp, end = 8.dp),
                horizontalArrangement = Arrangement.Start,
            ) {
                FilledTonalButton(
                    onClick = onActionClick,
                    shape = CircleShape,
                    colors =
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = visual.badgeColor.copy(alpha = 0.22f),
                            contentColor = visual.onContainerColor,
                        ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier =
                        Modifier
                            .height(48.dp)
                            .testTag("notification_action_${notification.id}"),
                ) {
                    Text(
                        text = notification.actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationsEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.testTag("notifications_empty_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OrganicIconBadge(
            iconRes = R.drawable.solar_check_circle_outline,
            shape = Cookie12Shape,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
            sizeDp = 80,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.notifications_empty_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.notifications_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
