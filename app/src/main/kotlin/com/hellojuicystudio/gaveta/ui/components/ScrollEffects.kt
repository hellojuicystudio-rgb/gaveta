// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Reports true when the user scrolls downward into the list (shrinking the dock search bar to an
 * icon-only button) and false when scrolling back up or reaching the top.
 */
@Composable
fun ObserveScrollDirection(
    listState: LazyListState,
    onShrinkChange: (Boolean) -> Unit,
) {
    LaunchedEffect(listState) {
        var prevIndex = listState.firstVisibleItemIndex
        var prevOffset = listState.firstVisibleItemScrollOffset
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .collect { (index, offset) ->
                when {
                    index == 0 && offset <= 16 -> onShrinkChange(false)
                    index > prevIndex || (index == prevIndex && offset - prevOffset > 12) -> onShrinkChange(true)
                    index < prevIndex || (index == prevIndex && prevOffset - offset > 12) -> onShrinkChange(false)
                }
                prevIndex = index
                prevOffset = offset
            }
    }
}
