/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package mozilla.components.compose.browser.toolbar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import mozilla.components.compose.base.progressbar.AnimatedProgressBar
import mozilla.components.compose.base.theme.AcornTheme
import mozilla.components.compose.base.theme.acornPrivateColorScheme
import mozilla.components.compose.base.theme.privateColorPalette
import mozilla.components.compose.browser.toolbar.ActionContainer
import mozilla.components.compose.browser.toolbar.R
import mozilla.components.compose.browser.toolbar.concept.Action
import mozilla.components.compose.browser.toolbar.concept.BrowserToolbarTestTags.ADDRESSBAR_HORIZONTAL_DIVIDER
import mozilla.components.compose.browser.toolbar.concept.BrowserToolbarTestTags.ADDRESSBAR_PROGRESSBAR
import mozilla.components.compose.browser.toolbar.concept.BrowserToolbarTestTags.ADDRESSBAR_URL_BOX
import mozilla.components.compose.browser.toolbar.concept.PageOrigin
import mozilla.components.compose.browser.toolbar.store.BrowserToolbarInteraction.BrowserToolbarEvent
import mozilla.components.compose.browser.toolbar.store.ProgressBarConfig
import mozilla.components.compose.browser.toolbar.store.ToolbarGravity
import mozilla.components.compose.browser.toolbar.store.ToolbarGravity.Bottom
import mozilla.components.compose.browser.toolbar.store.ToolbarGravity.Top
import mozilla.components.compose.browser.toolbar.utils.DisplayToolbarDataProvider
import mozilla.components.compose.browser.toolbar.utils.DisplayToolbarPreviewModel

private const val NO_TOOLBAR_PADDING_DP = 0
private const val TOOLBAR_PADDING_DP = 8
private const val LARGE_TOOLBAR_PADDING_DP = 24

@Suppress("LongMethod", "LongParameterList", "CyclomaticComplexMethod", "CognitiveComplexMethod")
@Composable
internal fun FullDisplayToolbar(
    pageOrigin: PageOrigin,
    gravity: ToolbarGravity,
    progressBarConfig: ProgressBarConfig?,
    browserActionsStart: List<Action>,
    pageActionsStart: List<Action>,
    pageActionsEnd: List<Action>,
    browserActionsEnd: List<Action>,
    onInteraction: (BrowserToolbarEvent) -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    outlineColor: Color = DividerDefaults.color,
    showDivider: Boolean = true,
    browserActionsColor: Color? = null,
    browserActionsStartModifier: Modifier = Modifier,
    pageActionsStartModifier: Modifier = Modifier,
    originModifier: Modifier = Modifier,
    pageActionsEndModifier: Modifier = Modifier,
    browserActionsEndModifier: Modifier = Modifier,
) {
    Surface(color = backgroundColor) {
        Box(modifier = modifier.semantics { testTagsAsResourceId = true }) {
            Row(
                modifier = Modifier.adaptiveHorizontalPadding(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (browserActionsStart.isNotEmpty()) {
                    BrowserActionsColorScheme(browserActionsColor) {
                        ActionContainer(
                            actions = browserActionsStart,
                            onInteraction = onInteraction,
                            modifier = browserActionsStartModifier,
                        )
                    }
                }

                Row(
                    modifier =
                        Modifier.padding(
                                start =
                                    when (browserActionsStart.isEmpty()) {
                                        true -> TOOLBAR_PADDING_DP.dp
                                        false -> NO_TOOLBAR_PADDING_DP.dp
                                    },
                                top = TOOLBAR_PADDING_DP.dp,
                                end =
                                    when (browserActionsEnd.isEmpty()) {
                                        true -> TOOLBAR_PADDING_DP.dp
                                        false -> NO_TOOLBAR_PADDING_DP.dp
                                    },
                                bottom =
                                    when (gravity) {
                                        Top -> TOOLBAR_PADDING_DP
                                        Bottom ->
                                            if (browserActionsEnd.isEmpty()) NO_TOOLBAR_PADDING_DP
                                            else TOOLBAR_PADDING_DP
                                    }.dp,
                            )
                            .height(50.dp)
                            .shadow(elevation = 8.dp, shape = RoundedCornerShape(12.dp))
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.96f),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .border(
                                width = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .padding(
                                start =
                                    when (pageActionsStart.isEmpty()) {
                                        true -> TOOLBAR_PADDING_DP.dp
                                        false -> NO_TOOLBAR_PADDING_DP.dp
                                    },
                                top = NO_TOOLBAR_PADDING_DP.dp,
                                end =
                                    when (pageActionsEnd.isEmpty()) {
                                        true -> TOOLBAR_PADDING_DP.dp
                                        false -> NO_TOOLBAR_PADDING_DP.dp
                                    },
                                bottom = NO_TOOLBAR_PADDING_DP.dp,
                            )
                            .weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (pageActionsStart.isNotEmpty()) {
                        ActionContainer(
                            actions = pageActionsStart.take(1),
                            onInteraction = onInteraction,
                            modifier = pageActionsStartModifier,
                        )
                    }

                    // The remaining start actions (the site security lock) sit right next to the address.
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val addressActions = pageActionsStart.drop(1)
                        if (addressActions.isNotEmpty()) {
                            // The lock takes only the room of its glyph, so lock and address are
                            // centred together. The button itself keeps its full size.
                            Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                                ActionContainer(
                                    actions = addressActions,
                                    onInteraction = onInteraction,
                                    modifier = Modifier.requiredWidth(48.dp),
                                )
                            }
                        }

                        Origin(
                            hint = pageOrigin.hint,
                            modifier =
                                Modifier.height(56.dp)
                                    .weight(1f, fill = addressActions.isEmpty())
                                    .testTag(ADDRESSBAR_URL_BOX)
                                    .then(originModifier),
                            url = pageOrigin.url,
                            title = pageOrigin.title,
                            textGravity = pageOrigin.textGravity,
                            contextualMenuOptions = pageOrigin.contextualMenuOptions,
                            onClick = pageOrigin.onClick,
                            onLongClick = pageOrigin.onLongClick,
                            onInteraction = onInteraction,
                        )
                    }

                    if (pageActionsEnd.isNotEmpty()) {
                        ActionContainer(
                            actions = pageActionsEnd,
                            onInteraction = onInteraction,
                            modifier = pageActionsEndModifier,
                        )
                    }
                }

                if (browserActionsEnd.isNotEmpty()) {
                    BrowserActionsColorScheme(browserActionsColor) {
                        ActionContainer(
                            actions = browserActionsEnd,
                            onInteraction = onInteraction,
                            modifier = browserActionsEndModifier,
                        )
                    }
                }
            }

            if (showDivider && gravity == ToolbarGravity.Top) {
                HorizontalDivider(
                    modifier =
                        Modifier.testTag(ADDRESSBAR_HORIZONTAL_DIVIDER)
                            .align(
                                when (gravity) {
                                    Top -> Alignment.BottomCenter
                                    Bottom -> Alignment.TopCenter
                                }
                            ),
                    color = outlineColor,
                )
            }

            if (progressBarConfig != null) {
                AnimatedProgressBar(
                    progress = progressBarConfig.progress,
                    color = progressBarConfig.color,
                    trackColor = Color.Transparent,
                    modifier =
                        Modifier.semantics {
                                testTag = ADDRESSBAR_PROGRESSBAR
                            }
                            .align(
                                when (gravity) {
                                    Top -> Alignment.BottomCenter
                                    Bottom -> Alignment.TopCenter
                                }
                            ),
                )
            }
        }
    }
}

/**
 * Overrides `onSurface` for [content] with [color] so browser action icons (and the tab counter) can be tinted
 * independently of the page actions inside the address bar. A `null` [color] leaves the ambient color scheme untouched.
 */
@Composable
private fun BrowserActionsColorScheme(
    color: Color?,
    content: @Composable () -> Unit,
) {
    if (color == null) {
        content()
    } else {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme.copy(onSurface = color),
            content = content,
        )
    }
}

/**
 * Applies the toolbar's adaptive horizontal padding, depending on the width of the current screen.
 *
 * This is an interim fix for https://issuetracker.google.com/issues/515098186.
 */
private fun Modifier.adaptiveHorizontalPadding() = layout { measurable, constraints ->
    val isSmallWidthScreen = constraints.maxWidth < WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND.dp.roundToPx()
    val padding =
        when (isSmallWidthScreen) {
                true -> NO_TOOLBAR_PADDING_DP
                else -> LARGE_TOOLBAR_PADDING_DP
            }
            .dp
            .roundToPx()

    val horizontal = padding * 2
    val placeable =
        measurable.measure(
            constraints.copy(
                minWidth = (constraints.minWidth - horizontal).coerceAtLeast(0),
                maxWidth =
                    when (constraints.maxWidth) {
                        Constraints.Infinity -> Constraints.Infinity
                        else -> (constraints.maxWidth - horizontal).coerceAtLeast(0)
                    },
            )
        )

    layout((placeable.width + horizontal).coerceAtMost(constraints.maxWidth), placeable.height) {
        placeable.place(padding, 0)
    }
}

@PreviewLightDark
@Composable
private fun FullDisplayToolbarPreview(
    @PreviewParameter(DisplayToolbarDataProvider::class) config: DisplayToolbarPreviewModel
) {
    AcornTheme {
        FullDisplayToolbar(
            gravity = config.gravity,
            progressBarConfig = ProgressBarConfig(progress = 66),
            browserActionsStart = config.browserStartActions,
            pageActionsStart = config.pageActionsStart,
            pageOrigin =
                PageOrigin(
                    hint = R.string.mozac_browser_toolbar_search_hint,
                    title = config.title,
                    url = config.url,
                    onClick = object : BrowserToolbarEvent {},
                ),
            pageActionsEnd = config.pageActionsEnd,
            browserActionsEnd = config.browserEndActions,
            onInteraction = {},
        )
    }
}

@Preview
@Composable
private fun FullDisplayToolbarPrivatePreview(
    @PreviewParameter(DisplayToolbarDataProvider::class) config: DisplayToolbarPreviewModel
) {
    AcornTheme(
        colors = privateColorPalette,
        colorScheme = acornPrivateColorScheme(),
    ) {
        FullDisplayToolbar(
            gravity = config.gravity,
            progressBarConfig = ProgressBarConfig(progress = 66),
            browserActionsStart = config.browserStartActions,
            pageActionsStart = config.pageActionsStart,
            pageOrigin =
                PageOrigin(
                    hint = R.string.mozac_browser_toolbar_search_hint,
                    title = config.title,
                    url = config.url,
                    onClick = object : BrowserToolbarEvent {},
                ),
            pageActionsEnd = config.pageActionsEnd,
            browserActionsEnd = config.browserEndActions,
            onInteraction = {},
        )
    }
}
