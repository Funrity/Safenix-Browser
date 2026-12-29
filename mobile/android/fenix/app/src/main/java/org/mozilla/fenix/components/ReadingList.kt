/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.components

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mozilla.appservices.places.BookmarkRoot
import mozilla.components.browser.state.selector.selectedTab
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.compose.base.text.Text
import mozilla.components.compose.menu.data.MenuItem
import mozilla.components.compose.menu.data.MenuItemTitle
import mozilla.components.compose.menu.data.StandardMenuItem
import mozilla.components.compose.menu.store.MenuEvent
import mozilla.components.compose.menu.ui.MenuItemIconRes
import mozilla.components.concept.storage.BookmarkNode
import mozilla.components.concept.storage.BookmarkNodeType
import mozilla.components.concept.storage.BookmarksStorage
import org.mozilla.fenix.R
import org.mozilla.fenix.components.menu.MenuHost
import org.mozilla.fenix.components.menu.MenuItemProvider
import org.mozilla.fenix.components.menu.MenuTarget
import mozilla.components.ui.icons.R as iconsR

/**
 * The reading list is a bookmarks folder, so it is saved, synced and editable like any other bookmarks.
 */
internal object ReadingList {
    // Both names are recognised, so changing the phone's language keeps the same folder.
    private val names = setOf("Reading List", "Список чтения")

    private suspend fun folder(context: Context, storage: BookmarksStorage): BookmarkNode? {
        val current = context.getString(R.string.safenix_reading_list)

        return storage.getTree(BookmarkRoot.Mobile.id).getOrNull()?.children?.firstOrNull {
            it.type == BookmarkNodeType.FOLDER && (it.title == current || it.title in names)
        }
    }

    /** The saved pages, newest first. */
    suspend fun pages(context: Context, storage: BookmarksStorage): List<BookmarkNode> {
        val guid = folder(context, storage)?.guid ?: return emptyList()

        return storage.getTree(guid)
            .getOrNull()
            ?.children
            .orEmpty()
            .filter { it.type == BookmarkNodeType.ITEM }
            .reversed()
    }

    /** Saves a page unless it is already there, and returns whether the list now holds it. */
    suspend fun add(context: Context, storage: BookmarksStorage, url: String, title: String): Boolean {
        if (pages(context, storage).any { it.url == url }) return true

        val guid =
            folder(context, storage)?.guid
                ?: storage
                    .addFolder(BookmarkRoot.Mobile.id, context.getString(R.string.safenix_reading_list))
                    .getOrNull()
                ?: return false

        return storage.addItem(guid, url, title, null).isSuccess
    }
}

private data object AddToReadingList : MenuEvent

/** [MenuItemProvider] for the menu item saving the current page to the reading list. */
internal class ReadingListMenuItemProvider(
    private val context: Context,
    private val browserStore: BrowserStore,
    private val target: MenuTarget,
    private val storage: BookmarksStorage,
    private val applicationScope: CoroutineScope,
) : MenuItemProvider {
    private val item =
        StandardMenuItem(
            title = MenuItemTitle(Text.Resource(R.string.safenix_add_to_reading_list)),
            icon = MenuItemIconRes(iconsR.drawable.mozac_ic_reading_list_24),
        )

    override val itemsFlow: StateFlow<List<MenuItem>> =
        if (target == MenuTarget.CustomizeMenu) {
            MutableStateFlow(listOf(item))
        } else {
            MutableStateFlow(listOf(item.copy(onClickEvent = AddToReadingList)))
        }

    override fun handles(event: MenuEvent) = target != MenuTarget.Preview && event == AddToReadingList

    override fun onEvent(event: MenuEvent, menu: MenuHost) {
        val content = browserStore.state.selectedTab?.content
        menu.dismiss()
        if (content == null) return

        applicationScope.launch {
            val saved = add(content.url, content.title)
            withContext(Dispatchers.Main) {
                val message = if (saved) R.string.safenix_reading_added else R.string.safenix_reading_failed
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun add(url: String, title: String) = ReadingList.add(context, storage, url, title)
}
