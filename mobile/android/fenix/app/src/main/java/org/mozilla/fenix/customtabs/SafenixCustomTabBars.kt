/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.customtabs

import android.content.Intent
import android.view.View
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mozilla.components.browser.state.selector.findCustomTab
import mozilla.components.browser.state.state.CustomTabSessionState
import mozilla.components.concept.engine.permission.SitePermissions
import mozilla.components.concept.engine.prompt.ShareData
import mozilla.components.lib.state.ext.observeAsComposableState
import mozilla.components.support.ktx.kotlin.getOrigin
import org.mozilla.fenix.NavGraphDirections
import org.mozilla.fenix.R
import org.mozilla.fenix.components.appstate.AppAction
import org.mozilla.fenix.components.menu.MenuAccessPoint
import org.mozilla.fenix.ext.nav
import org.mozilla.fenix.ext.requireComponents
import org.mozilla.fenix.theme.FirefoxTheme
import mozilla.components.ui.icons.R as iconsR

private const val PROGRESS_DONE = 100

/**
 * The bars of Safari's in-app browser: "Done", the address and reload on top; back, forward, share,
 * open in browser and the menu at the bottom.
 */
internal class SafenixCustomTabBars(
    private val fragment: ExternalAppBrowserFragment,
    private val tabId: String,
    private val isSandbox: Boolean,
) {
    private val components get() = fragment.requireComponents

    /** Adds the two bars to [parent] and fits the page between them. */
    fun install(parent: ConstraintLayout) {
        val page = fragment.binding.browserLayout
        val top = ComposeView(parent.context).apply { id = View.generateViewId() }
        val bottom = ComposeView(parent.context).apply { id = View.generateViewId() }

        parent.addView(
            top,
            ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
            },
        )
        parent.addView(
            bottom,
            ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
            },
        )
        page.layoutParams =
            (page.layoutParams as ConstraintLayout.LayoutParams).apply {
                topToTop = ConstraintLayout.LayoutParams.UNSET
                bottomToBottom = ConstraintLayout.LayoutParams.UNSET
                topToBottom = top.id
                bottomToTop = bottom.id
            }

        top.setContent { Bar { TopBar(it) } }
        bottom.setContent { Bar { BottomBar(it) } }
    }

    /** Draws [content] for the current tab, and nothing while a page is full screen. */
    @Composable
    private fun Bar(content: @Composable (CustomTabSessionState) -> Unit) {
        val tab = components.core.store.observeAsComposableState { it.findCustomTab(tabId) }.value ?: return
        if (tab.content.fullScreen) return

        FirefoxTheme { Surface { content(tab) } }
    }

    @Composable
    private fun TopBar(tab: CustomTabSessionState) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 4.dp)) {
                TextButton(onClick = ::close, modifier = Modifier.align(Alignment.CenterStart)) {
                    Text(
                        text = stringResource(R.string.safenix_done),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(
                    modifier =
                        Modifier.align(Alignment.Center)
                            .padding(horizontal = 88.dp)
                            .height(48.dp)
                            .clickable { showSiteInfo() },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (tab.content.securityInfo.isSecure) {
                        Icon(
                            painter = painterResource(iconsR.drawable.mozac_ic_lock_16),
                            contentDescription = null,
                            modifier = Modifier.padding(end = 4.dp).size(14.dp),
                        )
                    }
                    Text(
                        text = tab.content.url.toUri().host?.removePrefix("www.") ?: tab.content.url,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                val loading = tab.content.loading
                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                    BarButton(
                        icon =
                            if (loading) {
                                iconsR.drawable.mozac_ic_cross_24
                            } else {
                                iconsR.drawable.mozac_ic_arrow_clockwise_24
                            },
                        label = if (loading) "Stop" else "Reload",
                    ) {
                        if (loading) {
                            components.useCases.sessionUseCases.stopLoading.invoke(tabId)
                        } else {
                            components.useCases.sessionUseCases.reload.invoke(tabId)
                        }
                    }
                }
            }

            if (tab.content.loading && tab.content.progress < PROGRESS_DONE) {
                LinearProgressIndicator(
                    progress = { tab.content.progress / PROGRESS_DONE.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                )
            } else {
                HorizontalDivider()
            }
        }
    }

    @Composable
    private fun BottomBar(tab: CustomTabSessionState) {
        Column {
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BarButton(iconsR.drawable.mozac_ic_back_24, "Back", tab.content.canGoBack) {
                    components.useCases.sessionUseCases.goBack.invoke(tabId)
                }
                BarButton(iconsR.drawable.mozac_ic_forward_24, "Forward", tab.content.canGoForward) {
                    components.useCases.sessionUseCases.goForward.invoke(tabId)
                }
                BarButton(iconsR.drawable.mozac_ic_share_ios_20, "Share") { share(tab) }
                AppButton(tab)
                if (!isSandbox) {
                    BarButton(iconsR.drawable.mozac_ic_external_link_24, "Open in browser") {
                        components.appStore.dispatch(AppAction.OpenInFirefoxStarted)
                    }
                }
                BarButton(iconsR.drawable.mozac_ic_more_horizontal_round_24, "Menu") { showMenu() }
            }
        }
    }

    /** The button the app that opened the link asked for. */
    @Composable
    private fun AppButton(tab: CustomTabSessionState) {
        val button = tab.config.actionButtonConfig ?: return

        IconButton(
            onClick = {
                button.pendingIntent.send(fragment.requireContext(), 0, Intent(null, tab.content.url.toUri()))
            }
        ) {
            Image(
                bitmap = button.icon.asImageBitmap(),
                contentDescription = button.description,
                modifier = Modifier.size(24.dp),
            )
        }
    }

    @Composable
    private fun BarButton(@DrawableRes icon: Int, label: String, enabled: Boolean = true, onClick: () -> Unit) {
        IconButton(onClick = onClick, enabled = enabled) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                modifier = Modifier.size(24.dp),
                tint =
                    if (enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    },
            )
        }
    }

    private fun close() {
        components.useCases.customTabsUseCases.remove(tabId)
        fragment.activity?.finishAndRemoveTask()
    }

    private fun share(tab: CustomTabSessionState) {
        fragment
            .findNavController()
            .navigate(
                NavGraphDirections.actionGlobalShareFragment(
                    sessionId = tabId,
                    data =
                        arrayOf(
                            ShareData(url = tab.content.url, title = tab.content.title, private = tab.content.private)
                        ),
                    showPage = true,
                )
            )
    }

    private fun showMenu() {
        fragment
            .findNavController()
            .nav(
                R.id.externalAppBrowserFragment,
                ExternalAppBrowserFragmentDirections.actionExternalAppBrowserFragmentToMenuFragment(
                    accessPoint = MenuAccessPoint.External,
                    customTabSessionId = tabId,
                    isSandboxCustomTab = isSandbox,
                ),
            )
    }

    private fun showSiteInfo() {
        val tab = components.core.store.state.findCustomTab(tabId) ?: return

        fragment.viewLifecycleOwner.lifecycleScope.launch {
            val permissions: SitePermissions? =
                withContext(Dispatchers.IO) {
                    tab.content.url.getOrigin()?.let { origin ->
                        components.core.permissionStorage.findSitePermissionsBy(origin, private = tab.content.private)
                    }
                }
            fragment.showSiteInfo(tab, permissions)
        }
    }
}
