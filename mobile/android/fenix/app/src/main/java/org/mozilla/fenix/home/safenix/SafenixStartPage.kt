/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.home.safenix

import org.mozilla.fenix.ext.components
import android.os.StrictMode
import androidx.core.content.edit
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mozilla.components.feature.top.sites.TopSite
import org.mozilla.fenix.R
import org.mozilla.fenix.compose.Favicon
import org.mozilla.fenix.home.topsites.interactor.TopSiteInteractor
import mozilla.components.ui.icons.R as iconsR

private const val COLUMNS = 4
private const val MAX_SITES = 12
private const val PREFS = "safenix_start_page"
private const val KEY_FAVORITES = "show_favorites"
private const val KEY_FREQUENT = "show_frequent"

/** The Safenix start page: a grid of favorites and a grid of frequently visited sites. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SafenixStartPage(
    topSites: List<TopSite>,
    interactor: TopSiteInteractor,
    onShown: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (TopSite) -> Unit,
) {
    LaunchedEffect(Unit) { onShown() }

    val sites = topSites.filterNot { it is TopSite.Provided }
    val frequent = sites.filterIsInstance<TopSite.Frecent>().take(MAX_SITES)
    val favorites: List<TopSite?> = sites.filterNot { it is TopSite.Frecent } + listOf(null)

    val context = LocalContext.current
    val prefs = remember {
        // The debug build kills the app on unapproved disk reads, so this first load must be allowed.
        context.components.strictMode.allowViolation(StrictMode::allowThreadDiskReads) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).also { it.getBoolean(KEY_FAVORITES, true) }
        }
    }
    var showFavorites by remember { mutableStateOf(prefs.getBoolean(KEY_FAVORITES, true)) }
    var showFrequent by remember { mutableStateOf(prefs.getBoolean(KEY_FREQUENT, true)) }
    var editing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 16.dp),
    ) {
        if (showFavorites) {
            SiteSection(R.string.safenix_favorites, favorites, topSites, interactor, onAdd, onEdit)
        }

        if (showFrequent && frequent.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            SiteSection(R.string.safenix_frequent, frequent, topSites, interactor, onAdd, onEdit)
        }

        Box(
            modifier =
                Modifier.align(Alignment.CenterHorizontally)
                    .padding(top = 28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .clickable { editing = true }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.safenix_edit_page),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
            )
        }
    }

    if (editing) {
        ModalBottomSheet(
            onDismissRequest = { editing = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 32.dp)) {
                Text(
                    text = stringResource(R.string.safenix_customize),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Column(
                    modifier =
                        Modifier.clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceBright)
                ) {
                    ToggleRow(R.string.safenix_favorites, showFavorites) {
                        showFavorites = it
                        prefs.edit { putBoolean(KEY_FAVORITES, it) }
                    }
                    HorizontalDivider(thickness = 0.5.dp)
                    ToggleRow(R.string.safenix_frequent, showFrequent) {
                        showFrequent = it
                        prefs.edit { putBoolean(KEY_FREQUENT, it) }
                    }
                    HorizontalDivider(thickness = 0.5.dp)
                    Text(
                        text = stringResource(R.string.safenix_background),
                        color = MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier.fillMaxWidth()
                                .clickable {
                                    editing = false
                                    interactor.onSettingsClicked()
                                }
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: Int,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(title),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF30D158), checkedThumbColor = Color.White),
        )
    }
}

@Composable
private fun SiteSection(
    title: Int,
    sites: List<TopSite?>,
    allSites: List<TopSite>,
    interactor: TopSiteInteractor,
    onAdd: () -> Unit,
    onEdit: (TopSite) -> Unit,
) {
    Text(
        text = stringResource(title),
        modifier = Modifier.padding(start = 4.dp, bottom = 14.dp),
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        sites.chunked(COLUMNS).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { site ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                        if (site == null) {
                            AddTile(onAdd)
                        } else {
                            SiteTile(site, allSites.indexOf(site), interactor, onEdit)
                        }
                    }
                }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SiteTile(
    site: TopSite,
    position: Int,
    interactor: TopSiteInteractor,
    onEdit: (TopSite) -> Unit,
) {
    var menuShown by remember { mutableStateOf(false) }
    val label = site.title?.takeIf { it.isNotBlank() } ?: site.url

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TileSurface(
            modifier = Modifier.combinedClickable(
                onClick = { interactor.onSelectTopSite(site, position) },
                onLongClick = { menuShown = true },
            ),
        ) {
            Favicon(url = site.url, size = 36.dp)
        }
        TileLabel(label)

        DropdownMenu(expanded = menuShown, onDismissRequest = { menuShown = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.safenix_open_private)) },
                onClick = {
                    menuShown = false
                    interactor.onOpenInPrivateTabClicked(site)
                },
            )
            if (site !is TopSite.Frecent) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.safenix_edit)) },
                    onClick = {
                        menuShown = false
                        onEdit(site)
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.safenix_remove)) },
                onClick = {
                    menuShown = false
                    interactor.onRemoveTopSiteClicked(site)
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AddTile(onAdd: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TileSurface(modifier = Modifier.combinedClickable(onClick = onAdd)) {
            Icon(
                painter = painterResource(iconsR.drawable.mozac_ic_plus_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        TileLabel(stringResource(R.string.safenix_add))
    }
}

@Composable
private fun TileSurface(modifier: Modifier, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(15.dp)
    Box(
        modifier = Modifier
            .size(62.dp)
            .shadow(2.dp, shape)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .then(modifier),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun TileLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp),
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 12.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
    )
}
