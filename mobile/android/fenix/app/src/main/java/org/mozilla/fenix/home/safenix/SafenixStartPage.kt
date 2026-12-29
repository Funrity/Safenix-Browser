/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.home.safenix

import org.mozilla.fenix.ext.components
import android.os.StrictMode
import androidx.core.content.edit
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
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
import mozilla.components.browser.state.selector.selectedTab
import org.mozilla.fenix.ext.openToBrowser
import org.mozilla.fenix.components.ReadingList
import mozilla.components.lib.state.ext.observeAsComposableState
import mozilla.components.concept.storage.BookmarkNode
import mozilla.components.browser.state.state.recover.TabState
import mozilla.components.browser.state.action.RecentlyClosedAction
import kotlinx.coroutines.launch
import androidx.navigation.Navigation
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import org.mozilla.fenix.compose.Favicon
import org.mozilla.fenix.home.topsites.interactor.TopSiteInteractor
import mozilla.components.ui.icons.R as iconsR

private const val COLUMNS = 4
private const val MAX_SITES = 12
private const val PREFS = "safenix_start_page"
private const val KEY_FAVORITES = "show_favorites"
private const val KEY_FREQUENT = "show_frequent"
private const val KEY_CLOSED = "show_closed"
private const val KEY_READING = "show_reading"
private const val KEY_ORDER = "section_order"
private const val MAX_ROWS = 5

/** The sections of the start page, in their default order. */
private enum class Section(val title: Int, val key: String) {
    FAVORITES(R.string.safenix_favorites, KEY_FAVORITES),
    FREQUENT(R.string.safenix_frequent, KEY_FREQUENT),
    CLOSED(R.string.safenix_recently_closed, KEY_CLOSED),
    READING(R.string.safenix_reading_list, KEY_READING),
}

private fun savedOrder(saved: String?): List<Section> {
    val names = saved.orEmpty().split(",")
    val known = names.mapNotNull { name -> Section.entries.firstOrNull { it.name == name } }.distinct()
    return known + Section.entries.filterNot { it in known }
}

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
    var order by remember { mutableStateOf(savedOrder(prefs.getString(KEY_ORDER, null))) }
    var hidden by remember { mutableStateOf(Section.entries.filterNot { prefs.getBoolean(it.key, true) }.toSet()) }
    var editing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        order.filterNot { it in hidden }.forEach { section ->
            when (section) {
                Section.FAVORITES ->
                    Column { SiteSection(section.title, favorites, topSites, interactor, onAdd, onEdit) }
                Section.FREQUENT ->
                    Column {
                        if (frequent.isEmpty()) {
                            SectionTitle(section.title)
                            Hint(R.string.safenix_frequent_empty)
                        } else {
                            SiteSection(section.title, frequent, topSites, interactor, onAdd, onEdit)
                        }
                    }
                Section.CLOSED -> RecentlyClosedSection()
                Section.READING -> ReadingListSection()
            }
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
                    order.forEachIndexed { index, section ->
                        SectionRow(
                            section = section,
                            checked = section !in hidden,
                            canMoveUp = index > 0,
                            canMoveDown = index < order.lastIndex,
                            onMove = { by ->
                                order =
                                    order.toMutableList().apply { add(index + by, removeAt(index)) }
                                prefs.edit { putString(KEY_ORDER, order.joinToString(",") { it.name }) }
                            },
                            onChange = { shown ->
                                hidden = if (shown) hidden - section else hidden + section
                                prefs.edit { putBoolean(section.key, shown) }
                            },
                        )
                        HorizontalDivider(thickness = 0.5.dp)
                    }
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
private fun SectionRow(
    section: Section,
    checked: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMove: (Int) -> Unit,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(section.title),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        MoveButton(iconsR.drawable.mozac_ic_chevron_up_20, R.string.safenix_move_up, canMoveUp) { onMove(-1) }
        MoveButton(iconsR.drawable.mozac_ic_chevron_down_20, R.string.safenix_move_down, canMoveDown) { onMove(1) }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF30D158), checkedThumbColor = Color.White),
        )
    }
}

@Composable
private fun MoveButton(icon: Int, label: Int, enabled: Boolean, onClick: () -> Unit) {
    Icon(
        painter = painterResource(icon),
        contentDescription = stringResource(label),
        tint = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 1f else 0.3f),
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick).padding(8.dp).size(20.dp),
    )
}

@Composable
private fun RecentlyClosedSection() {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = LocalLifecycleOwner.current.lifecycleScope
    val closed = context.components.core.store.observeAsComposableState { it.closedTabs }.value
    val isPrivate = context.components.appStore.observeAsComposableState { it.mode.isPrivate }.value

    // Pages closed in normal browsing are not listed while browsing privately.
    if (isPrivate) return

    fun restore(tab: TabState) {
        val navController = Navigation.findNavController(view)
        val components = context.components
        scope.launch {
            components.useCases.tabsUseCases.restore(
                tab,
                components.core.recentlyClosedTabsStorage.value.engineStateStorage(),
            )
            components.core.store.dispatch(RecentlyClosedAction.RemoveClosedTabAction(tab))
            navController.openToBrowser()
        }
    }

    Column {
        SectionTitle(R.string.safenix_recently_closed)
        if (closed.isEmpty()) {
            Hint(R.string.safenix_closed_empty)
        } else {
            RowList(closed.sortedByDescending { it.lastAccess }.take(MAX_ROWS)) { tab ->
                SiteRow(tab.title, tab.url, onClick = { restore(tab) })
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReadingListSection() {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var version by remember { mutableIntStateOf(0) }
    var pages by remember { mutableStateOf<List<BookmarkNode>?>(null) }
    var menuFor by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(version) {
        pages = ReadingList.pages(context, context.components.core.bookmarksStorage)
    }

    fun open(url: String) {
        val components = context.components
        components.useCases.fenixBrowserUseCases.loadUrlOrSearch(
            searchTermOrURL = url,
            newTab = components.core.store.state.selectedTab?.content?.url != "about:home",
        )
        Navigation.findNavController(view).openToBrowser()
    }

    Column {
        SectionTitle(R.string.safenix_reading_list)
        val shown = pages ?: return@Column
        if (shown.isEmpty()) {
            Hint(R.string.safenix_reading_empty)
        } else {
            RowList(shown) { page ->
                val url = page.url ?: return@RowList
                Box {
                    SiteRow(page.title.orEmpty(), url, onClick = { open(url) }, onLongClick = { menuFor = page.guid })
                    DropdownMenu(expanded = menuFor == page.guid, onDismissRequest = { menuFor = null }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.safenix_remove)) },
                            onClick = {
                                menuFor = null
                                scope.launch {
                                    context.components.core.bookmarksStorage.deleteNode(page.guid)
                                    version++
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> RowList(items: List<T>, row: @Composable (T) -> Unit) {
    Column(
        modifier =
            Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        items.forEachIndexed { index, item ->
            row(item)
            if (index < items.lastIndex) HorizontalDivider(thickness = 0.5.dp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SiteRow(title: String, url: String, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Favicon(url = url, size = 28.dp)
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = title.ifBlank { url },
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = url.substringAfter("://").removePrefix("www.").substringBefore("/"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SectionTitle(title: Int) {
    Text(
        text = stringResource(title),
        modifier = Modifier.padding(start = 4.dp, bottom = 14.dp),
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun Hint(text: Int) {
    Text(
        text = stringResource(text),
        modifier = Modifier.padding(horizontal = 4.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 14.sp,
    )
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
    SectionTitle(title)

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
    val label = (site.title?.takeIf { it.isNotBlank() } ?: site.url).replace("Github", "GitHub")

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
