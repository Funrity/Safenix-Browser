/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.tabstray.ui.fab

import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.clickable
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.annotation.DrawableRes
import androidx.annotation.VisibleForTesting
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButtonDefaults as M3FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.background
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import mozilla.components.compose.base.button.FloatingActionButton
import mozilla.components.compose.base.button.FloatingActionButtonDefaults
import mozilla.components.compose.base.button.IconButton
import mozilla.components.compose.base.button.TextButton
import mozilla.components.compose.base.menu.DropdownMenu
import mozilla.components.compose.base.menu.MenuItem
import mozilla.components.compose.base.modifier.animateRotation
import mozilla.components.compose.base.text.Text
import mozilla.components.ui.icons.R as iconsR
import org.mozilla.fenix.R
import org.mozilla.fenix.tabstray.TabsTrayTestTag
import org.mozilla.fenix.tabstray.data.createTab
import org.mozilla.fenix.tabstray.redux.action.TabGroupAction
import org.mozilla.fenix.tabstray.redux.action.TabsTrayAction
import org.mozilla.fenix.tabstray.redux.state.Page
import org.mozilla.fenix.tabstray.redux.state.TabsTrayState
import org.mozilla.fenix.tabstray.redux.store.TabsTrayStore
import org.mozilla.fenix.tabstray.syncedtabs.SyncedTabsListItem
import org.mozilla.fenix.theme.FirefoxTheme

/**
 * Floating Toolbar for the Tab Manager.
 *
 * @param state The current snapshot of [TabsTrayState].
 * @param modifier The [Modifier] to be applied to this FAB.
 * @param onAction Invoked to pass upwards a [TabsTrayAction] in response to a UI event.
 * @param onOpenNewNormalTabClicked Invoked when the fab is clicked in [Page.NormalTabs].
 * @param onOpenNewPrivateTabClicked Invoked when the fab is clicked in [Page.PrivateTabs].
 * @param onSyncedTabsFabClicked Invoked when the fab is clicked in [Page.SyncedTabs].
 * @param onTabSettingsClick Invoked when the user clicks on the tab settings banner menu item.
 * @param onRecentlyClosedClick Invoked when the user clicks on the recently closed banner menu item.
 * @param onAccountSettingsClick Invoked when the user clicks on the account settings banner menu item.
 * @param onDeleteAllTabsClick Invoked when the user clicks on the close all tabs banner menu item.
 */
@Suppress("LongParameterList")
@Composable
internal fun TabManagerFloatingToolbar(
    state: TabsTrayState,
    modifier: Modifier = Modifier,
    onAction: (TabsTrayAction) -> Unit,
    onPageSelected: (Page) -> Unit = {},
    onOpenNewNormalTabClicked: () -> Unit,
    onOpenNewPrivateTabClicked: () -> Unit,
    onSyncedTabsFabClicked: () -> Unit,
    onTabSettingsClick: () -> Unit,
    onRecentlyClosedClick: () -> Unit,
    onAccountSettingsClick: () -> Unit,
    onDeleteAllTabsClick: () -> Unit,
) {
    AnimatedVisibility(
        visible = state.isFloatingToolbarVisible,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column {
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(52.dp).padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FloatingToolbarFAB(
                        state = state,
                        onOpenNewNormalTabClicked = onOpenNewNormalTabClicked,
                        onOpenNewPrivateTabClicked = onOpenNewPrivateTabClicked,
                        onSyncedTabsFabClicked = onSyncedTabsFabClicked,
                        onTabGroupsFabClicked = {
                            onAction(TabGroupAction.NewTabGroupFabClicked)
                        },
                    )
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        PageSwitcher(state = state, onPageSelected = onPageSelected)
                    }
                    if (state.selectedPage != Page.TabGroups) {
                        FloatingToolbarActions(
                            state = state,
                            onMenuShown = {
                                onAction(TabsTrayAction.ThreeDotMenuShown)
                            },
                            onEnterMultiselectModeClick = {
                                onAction(TabsTrayAction.EnterSelectMode)
                            },
                            onSelectAllTabsClick = {
                                onAction(TabsTrayAction.SelectAllNormalTabs)
                            },
                            onTabSettingsClick = onTabSettingsClick,
                            onRecentlyClosedClick = onRecentlyClosedClick,
                            onNewTabGroupClick = {
                                onAction(TabGroupAction.NewTabGroupMenuClicked)
                            },
                            onAccountSettingsClick = onAccountSettingsClick,
                            onDeleteAllTabsClick = onDeleteAllTabsClick,
                        )
                    }
                    TextButton(
                        text = stringResource(R.string.safenix_done),
                        onClick = { backDispatcher?.onBackPressed() },
                    )
                }
            }
        }
    }
}

/**
 * The switcher in the middle of the bar: "Private" and "N Tabs" side by side, one tap apart. Tab groups and
 * tabs from other devices are behind the arrow.
 */
@Composable
private fun PageSwitcher(
    state: TabsTrayState,
    onPageSelected: (Page) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val privateTitle = stringResource(R.string.safenix_page_private)
    val groupsTitle = stringResource(R.string.safenix_page_groups)
    val syncedTitle = stringResource(R.string.safenix_page_synced)
    val normalTitle = stringResource(R.string.safenix_tab_count, state.normalTabsState.tabCount)
    val morePages =
        listOfNotNull(
            (Page.TabGroups to groupsTitle).takeIf { state.config.tabGroupsEnabled },
            Page.SyncedTabs to syncedTitle,
        )
    val otherTitle = morePages.firstOrNull { it.first == state.selectedPage }?.second

    Row(
        modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Segment(privateTitle, state.selectedPage == Page.PrivateTabs) { onPageSelected(Page.PrivateTabs) }
        if (otherTitle == null) {
            Segment(normalTitle, state.selectedPage == Page.NormalTabs) { onPageSelected(Page.NormalTabs) }
        } else {
            Segment(otherTitle, true) { expanded = true }
        }
        Box {
            Icon(
                painter = painterResource(iconsR.drawable.mozac_ic_chevron_down_20),
                contentDescription = stringResource(R.string.safenix_more_pages),
                modifier = Modifier.clickable { expanded = true }.padding(horizontal = 6.dp, vertical = 8.dp).size(16.dp),
                tint = MaterialTheme.colorScheme.onSurface,
            )
            androidx.compose.material3.DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                (listOf(Page.NormalTabs to normalTitle) + morePages).forEach { (page, name) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            expanded = false
                            onPageSelected(page)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun Segment(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = title,
        style = FirefoxTheme.typography.headline8.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
            Modifier.widthIn(max = 112.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) MaterialTheme.colorScheme.surfaceBright else Color.Transparent)
                .selectable(selected = selected, role = Role.Tab, onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Suppress("LongParameterList")
@Composable
private fun FloatingToolbarActions(
    state: TabsTrayState,
    onMenuShown: () -> Unit,
    onEnterMultiselectModeClick: () -> Unit,
    onSelectAllTabsClick: () -> Unit,
    onTabSettingsClick: () -> Unit,
    onRecentlyClosedClick: () -> Unit,
    onNewTabGroupClick: () -> Unit,
    onAccountSettingsClick: () -> Unit,
    onDeleteAllTabsClick: () -> Unit,
) {
    var showBottomAppBarMenu by remember { mutableStateOf(false) }
    var showCloseAllTabsDialog by remember { mutableStateOf(false) }

    val menuItems =
        generateMenuItems(
            selectedPage = state.selectedPage,
            normalTabCount = state.normalTabsState.items.size,
            privateTabCount = state.privateBrowsing.tabs.size,
            homepageAsNewTabEnabled = state.config.homepageAsNewTabEnabled,
            onAccountSettingsClick = onAccountSettingsClick,
            onTabSettingsClick = onTabSettingsClick,
            onRecentlyClosedClick = onRecentlyClosedClick,
            onNewTabGroupClick = onNewTabGroupClick,
            onEnterMultiselectModeClick = onEnterMultiselectModeClick,
            onSelectAllTabsClick = onSelectAllTabsClick,
            onDeleteAllTabsClick = { showCloseAllTabsDialog = true },
        )

    Box {
        Row {
            IconButton(
                onClick = {
                    onMenuShown()
                    showBottomAppBarMenu = true
                },
                contentDescription = stringResource(id = R.string.open_tabs_menu),
                modifier = Modifier.testTag(TabsTrayTestTag.THREE_DOT_BUTTON),
            ) {
                Icon(
                    painter = painterResource(iconsR.drawable.mozac_ic_more_vertical_round_24),
                    contentDescription = null,
                )

                DropdownMenu(
                    menuItems = menuItems,
                    expanded = showBottomAppBarMenu,
                    onDismissRequest = { showBottomAppBarMenu = false },
                )
            }
        }
    }

    if (showCloseAllTabsDialog) {
        CloseAllTabsConfirmationDialog(
            onConfirm = {
                showCloseAllTabsDialog = false
                onDeleteAllTabsClick()
            },
            onDismiss = { showCloseAllTabsDialog = false },
        )
    }
}

@VisibleForTesting
@Composable
internal fun FloatingToolbarFAB(
    state: TabsTrayState,
    onOpenNewNormalTabClicked: () -> Unit,
    onOpenNewPrivateTabClicked: () -> Unit,
    onSyncedTabsFabClicked: () -> Unit,
    onTabGroupsFabClicked: () -> Unit,
) {
    val isSyncDisabled =
        !state.sync.isSignedIn ||
            state.sync.syncedTabs.any {
                it is SyncedTabsListItem.Error && it.errorText == stringResource(id = R.string.synced_tabs_reauth)
            }

    @DrawableRes val icon: Int
    val contentDescription: String
    val onClick: () -> Unit
    var iconModifier: Modifier = Modifier

    when (state.selectedPage) {
        Page.NormalTabs -> {
            icon = iconsR.drawable.mozac_ic_plus_24
            contentDescription = stringResource(id = R.string.add_tab)
            onClick = onOpenNewNormalTabClicked
        }

        Page.PrivateTabs -> {
            icon = iconsR.drawable.mozac_ic_plus_24
            contentDescription = stringResource(id = R.string.add_private_tab)
            onClick = onOpenNewPrivateTabClicked
        }

        Page.TabGroups -> {
            icon = iconsR.drawable.mozac_ic_plus_24
            contentDescription = stringResource(id = R.string.create_tab_group_content_description)
            onClick = onTabGroupsFabClicked
        }

        Page.SyncedTabs -> {
            icon = iconsR.drawable.mozac_ic_sync_24
            contentDescription = stringResource(id = R.string.resync_button_content_description)
            onClick = {
                if (!isSyncDisabled) {
                    onSyncedTabsFabClicked()
                }
            }
            iconModifier = Modifier.animateRotation(animate = state.sync.isSyncing)
        }
    }

    IconButton(
        onClick = onClick,
        contentDescription = contentDescription,
        modifier = Modifier.testTag(TabsTrayTestTag.FAB),
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = iconModifier,
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

/**
 * Confirmation dialog shown when the user selects the "Close all tabs" action from the tab manager.
 *
 * @param onConfirm Invoked when the user confirms in closing all open tabs.
 * @param onDismiss Invoked when the dialog is dismissed without confirming.
 */
@Composable
private fun CloseAllTabsConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.tab_manager_close_all_tabs_dialog_title),
                style = FirefoxTheme.typography.headline5,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.tab_manager_close_all_tabs_dialog_body),
                style = FirefoxTheme.typography.body2,
            )
        },
        confirmButton = {
            TextButton(
                text = stringResource(R.string.tab_manager_close_all_tabs_dialog_confirm),
                onClick = onConfirm,
            )
        },
        dismissButton = {
            TextButton(
                text = stringResource(R.string.tab_manager_close_all_tabs_dialog_cancel),
                onClick = onDismiss,
            )
        },
    )
}

@Suppress("LongParameterList")
private fun generateMenuItems(
    selectedPage: Page,
    normalTabCount: Int,
    privateTabCount: Int,
    homepageAsNewTabEnabled: Boolean,
    onTabSettingsClick: () -> Unit,
    onRecentlyClosedClick: () -> Unit,
    onNewTabGroupClick: () -> Unit,
    onEnterMultiselectModeClick: () -> Unit,
    onSelectAllTabsClick: () -> Unit,
    onDeleteAllTabsClick: () -> Unit,
    onAccountSettingsClick: () -> Unit,
): List<MenuItem> {
    val enterSelectModeItem =
        MenuItem.IconItem(
            text = Text.Resource(R.string.tabs_tray_select_tabs),
            drawableRes = iconsR.drawable.mozac_ic_checkmark_24,
            testTag = TabsTrayTestTag.SELECT_TABS,
            onClick = onEnterMultiselectModeClick,
        )
    val selectAllTabsItem =
        MenuItem.IconItem(
            text = Text.Resource(R.string.tab_tray_menu_select_all_tabs),
            drawableRes = iconsR.drawable.mozac_ic_select_all_24,
            testTag = TabsTrayTestTag.SELECT_ALL_TABS,
            onClick = onSelectAllTabsClick,
        )
    val recentlyClosedTabsItem =
        MenuItem.IconItem(
            text = Text.Resource(R.string.tab_tray_menu_recently_closed),
            drawableRes = iconsR.drawable.mozac_ic_history_24,
            testTag = TabsTrayTestTag.RECENTLY_CLOSED_TABS,
            onClick = onRecentlyClosedClick,
        )
    val newTabGroupItem =
        MenuItem.IconItem(
            text = Text.Resource(R.string.add_to_new_tab_group_title),
            drawableRes = iconsR.drawable.mozac_ic_tab_group_24,
            testTag = TabsTrayTestTag.NEW_TAB_GROUP,
            onClick = onNewTabGroupClick,
        )
    val tabSettingsItem =
        MenuItem.IconItem(
            text = Text.Resource(R.string.tab_tray_menu_tab_settings),
            drawableRes = iconsR.drawable.mozac_ic_settings_24,
            testTag = TabsTrayTestTag.TAB_SETTINGS,
            onClick = onTabSettingsClick,
        )
    val deleteAllTabsItem =
        MenuItem.IconItem(
            text = Text.Resource(R.string.tab_tray_menu_item_close),
            drawableRes = iconsR.drawable.mozac_ic_delete_24,
            testTag = TabsTrayTestTag.CLOSE_ALL_TABS,
            onClick = onDeleteAllTabsClick,
            level = MenuItem.FixedItem.Level.Critical,
        )
    val accountSettingsItem =
        MenuItem.IconItem(
            text = Text.Resource(R.string.tab_tray_menu_account_settings),
            drawableRes = iconsR.drawable.mozac_ic_avatar_circle_24,
            testTag = TabsTrayTestTag.ACCOUNT_SETTINGS,
            onClick = onAccountSettingsClick,
        )
    return when {
        selectedPage == Page.NormalTabs && normalTabCount == 0 ->
            listOfNotNull(
                recentlyClosedTabsItem,
                newTabGroupItem.takeIf { homepageAsNewTabEnabled },
                tabSettingsItem,
            )

        selectedPage == Page.PrivateTabs && privateTabCount == 0 ->
            listOf(
                recentlyClosedTabsItem,
                tabSettingsItem,
            )

        selectedPage == Page.NormalTabs ->
            listOfNotNull(
                enterSelectModeItem,
                selectAllTabsItem,
                recentlyClosedTabsItem,
                newTabGroupItem.takeIf { homepageAsNewTabEnabled },
                tabSettingsItem,
                deleteAllTabsItem,
            )

        selectedPage == Page.PrivateTabs ->
            listOf(
                recentlyClosedTabsItem,
                tabSettingsItem,
                deleteAllTabsItem,
            )

        selectedPage == Page.SyncedTabs ->
            listOf(
                accountSettingsItem,
                recentlyClosedTabsItem,
            )

        else -> emptyList()
    }
}

private class TabManagerFloatingToolbarParameterProvider : PreviewParameterProvider<TabsTrayState> {
    val data =
        listOf(
            Pair(
                "Normal tabs page with at least one tab",
                TabsTrayState(
                    selectedPage = Page.NormalTabs,
                    normalTabsState = TabsTrayState.NormalTabsState(items = listOf(createTab(url = "url"))),
                ),
            ),
            Pair(
                "Private tabs page with no tabs",
                TabsTrayState(
                    selectedPage = Page.NormalTabs,
                    normalTabsState = TabsTrayState.NormalTabsState(items = emptyList()),
                ),
            ),
            Pair(
                "Private tabs page with tabs",
                TabsTrayState(
                    selectedPage = Page.PrivateTabs,
                    privateBrowsing = TabsTrayState.PrivateBrowsingState(tabs = listOf(createTab(url = "url"))),
                ),
            ),
            Pair(
                "Private tabs page with no tabs",
                TabsTrayState(
                    selectedPage = Page.PrivateTabs,
                    privateBrowsing = TabsTrayState.PrivateBrowsingState(tabs = emptyList()),
                ),
            ),
            Pair(
                "Synced page while signed in",
                TabsTrayState(
                    selectedPage = Page.SyncedTabs,
                    sync = TabsTrayState.SyncState(isSignedIn = true),
                ),
            ),
            Pair(
                "Synced page while syncing",
                TabsTrayState(
                    selectedPage = Page.SyncedTabs,
                    sync =
                        TabsTrayState.SyncState(
                            isSignedIn = true,
                            isSyncing = true,
                        ),
                ),
            ),
            Pair(
                "Synced page while signed out",
                TabsTrayState(
                    selectedPage = Page.SyncedTabs,
                    sync = TabsTrayState.SyncState(isSignedIn = false),
                ),
            ),
        )

    override val values: Sequence<TabsTrayState>
        get() = data.map { it.second }.asSequence()

    override fun getDisplayName(index: Int): String {
        return data[index].first
    }
}

@PreviewLightDark
@Composable
private fun TabManagerFloatingToolbarPreview(
    @PreviewParameter(TabManagerFloatingToolbarParameterProvider::class) previewState: TabsTrayState
) {
    val store = remember { TabsTrayStore(initialState = previewState) }
    val state by store.stateFlow.collectAsState(initial = store.state)

    FirefoxTheme {
        Surface {
            TabManagerFloatingToolbar(
                state = state,
                modifier = Modifier.padding(all = 16.dp),
                onAction = store::dispatch,
                onOpenNewNormalTabClicked = {},
                onOpenNewPrivateTabClicked = {},
                onSyncedTabsFabClicked = {},
                onTabSettingsClick = {},
                onAccountSettingsClick = {},
                onDeleteAllTabsClick = {},
                onRecentlyClosedClick = {},
            )
        }
    }
}
