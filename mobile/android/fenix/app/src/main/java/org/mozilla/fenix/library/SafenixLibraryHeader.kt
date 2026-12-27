/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mozilla.components.ui.icons.R as iconsR
import org.mozilla.fenix.R

/** Which half of the Safari-like library sheet is open. */
internal enum class SafenixLibraryTab {
    BOOKMARKS,
    HISTORY,
}

/** Centered title with "Done" on the right, and the bookmarks / history switch underneath. */
@Composable
internal fun SafenixSheetHeader(
    title: String,
    selected: SafenixLibraryTab,
    onSelect: (SafenixLibraryTab) -> Unit,
    onDone: () -> Unit,
) {
    Box(Modifier.fillMaxWidth().height(52.dp)) {
        Text(
            text = title,
            modifier = Modifier.align(Alignment.Center),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(onClick = onDone, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)) {
            Text(text = stringResource(R.string.safenix_done), fontWeight = FontWeight.SemiBold)
        }
    }
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(2.dp),
    ) {
        SafenixLibraryTab.entries.forEach { tab ->
            val (icon, label) =
                when (tab) {
                    SafenixLibraryTab.BOOKMARKS -> R.drawable.safenix_ic_book_24 to R.string.library_bookmarks
                    SafenixLibraryTab.HISTORY -> iconsR.drawable.mozac_ic_history_24 to R.string.library_history
                }
            Box(
                modifier =
                    Modifier.weight(1f)
                        .height(30.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            if (tab == selected) {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        )
                        .clickable { if (tab != selected) onSelect(tab) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = stringResource(label),
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/** The grey search field that opens the existing search. */
@Composable
internal fun SafenixLibrarySearchField(
    hint: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconsR.drawable.mozac_ic_search_24),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Bottom bar with a text button at each end. */
@Composable
internal fun SafenixLibraryBottomBar(content: @Composable () -> Unit) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp)
                .height(52.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}
