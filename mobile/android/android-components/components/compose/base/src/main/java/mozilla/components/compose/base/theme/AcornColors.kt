/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

@file:Suppress("MagicNumber")

package mozilla.components.compose.base.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import mozilla.components.ui.colors.NovaColors

/** A custom Color Palette for Mozilla Firefox for Android (Fenix). */
@Suppress("LongParameterList")
@Stable
class AcornColors(
    information: Color,
    onInformation: Color,
    informationContainer: Color,
    onInformationContainer: Color,
    success: Color,
    onSuccess: Color,
    successContainer: Color,
    onSuccessContainer: Color,
    warning: Color,
    onWarning: Color,
    warningContainer: Color,
    onWarningContainer: Color,
    surfaceDimVariant: Color,
    surfaceContainerSelected: Color,
    autofillText: Color,
    selectedText: Color,
    iconPrivate: Color,
    sheetOutline: Color,
) {
    /*
     * M3 color scheme extensions that do not have a mapped value from Acorn
     */

    /** Attention-grabbing color against surface for fills, icons, and text, indicating neutral information. */
    internal var information by mutableStateOf(information)
        private set

    /** Text and icons against information. */
    internal var onInformation by mutableStateOf(onInformation)
        private set

    /** Less prominent fill color against surface, for neutral information. */
    internal var informationContainer by mutableStateOf(informationContainer)
        private set

    /** Text and icons against information container. */
    internal var onInformationContainer by mutableStateOf(onInformationContainer)
        private set

    /** Attention-grabbing color against surface for fills, icons, and text, indicating successful information */
    internal var success by mutableStateOf(success)
        private set

    /** Text and icons against success. */
    internal var onSuccess by mutableStateOf(onSuccess)
        private set

    /** Less prominent fill color against surface, for success information. */
    internal var successContainer by mutableStateOf(successContainer)
        private set

    /** Text and icons against success container. */
    internal var onSuccessContainer by mutableStateOf(onSuccessContainer)
        private set

    /** Attention-grabbing color against surface for fills, icons, and text, indicating warning information. */
    internal var warning by mutableStateOf(warning)
        private set

    /** Text and icons against warning. */
    internal var onWarning by mutableStateOf(onWarning)
        private set

    /** Less prominent fill color against surface, for warning information. */
    internal var warningContainer by mutableStateOf(warningContainer)
        private set

    /** Text and icons against warning container. */
    internal var onWarningContainer by mutableStateOf(onWarningContainer)
        private set

    /** Slightly dimmer surface color in light theme. */
    internal var surfaceDimVariant by mutableStateOf(surfaceDimVariant)
        private set

    /** Neutral selected container color. */
    internal var surfaceContainerSelected by mutableStateOf(surfaceContainerSelected)
        private set

    /** Highlighted autofill text color. */
    internal var autofillText by mutableStateOf(autofillText)
        private set

    /** Highlighted selected text color. */
    internal var selectedText by mutableStateOf(selectedText)
        private set

    /** Private mode icon. */
    internal var iconPrivate by mutableStateOf(iconPrivate)
        private set

    /** Matches the surface color, except in OLED mode where it provides hierarchy. */
    internal var sheetOutline by mutableStateOf(sheetOutline)
        private set

    /** Updates the existing colors with the provided [AcornColors]. */
    fun update(other: AcornColors) {
        information = other.information
        onInformation = other.onInformation
        informationContainer = other.informationContainer
        onInformationContainer = other.onInformationContainer
        success = other.success
        onSuccess = other.onSuccess
        successContainer = other.successContainer
        onSuccessContainer = other.onSuccessContainer
        warning = other.warning
        onWarning = other.onWarning
        warningContainer = other.warningContainer
        onWarningContainer = other.onWarningContainer
        surfaceDimVariant = other.surfaceDimVariant
        surfaceContainerSelected = other.surfaceContainerSelected
        autofillText = other.autofillText
        selectedText = other.selectedText
        iconPrivate = other.iconPrivate
        sheetOutline = other.sheetOutline
    }

    /** Return a copy of this [AcornColors] and optionally overriding any of the provided values. */
    fun copy(
        information: Color = this.information,
        onInformation: Color = this.onInformation,
        informationContainer: Color = this.informationContainer,
        onInformationContainer: Color = this.onInformationContainer,
        success: Color = this.success,
        onSuccess: Color = this.onSuccess,
        successContainer: Color = this.successContainer,
        onSuccessContainer: Color = this.onSuccessContainer,
        warning: Color = this.warning,
        onWarning: Color = this.onWarning,
        warningContainer: Color = this.warningContainer,
        onWarningContainer: Color = this.onWarningContainer,
        surfaceDimVariant: Color = this.surfaceDimVariant,
        surfaceContainerSelected: Color = this.surfaceContainerSelected,
        autofillText: Color = this.autofillText,
        selectedText: Color = this.selectedText,
        iconPrivate: Color = this.iconPrivate,
        sheetOutline: Color = this.sheetOutline,
    ): AcornColors =
        AcornColors(
            information = information,
            onInformation = onInformation,
            informationContainer = informationContainer,
            onInformationContainer = onInformationContainer,
            success = success,
            onSuccess = onSuccess,
            successContainer = successContainer,
            onSuccessContainer = onSuccessContainer,
            warning = warning,
            onWarning = onWarning,
            warningContainer = warningContainer,
            onWarningContainer = onWarningContainer,
            surfaceDimVariant = surfaceDimVariant,
            surfaceContainerSelected = surfaceContainerSelected,
            autofillText = autofillText,
            selectedText = selectedText,
            iconPrivate = iconPrivate,
            sheetOutline = sheetOutline,
        )
}

val darkColorPalette =
    AcornColors(
        information = NovaColors.Blue30,
        onInformation = NovaColors.Gray80,
        informationContainer = NovaColors.Blue70,
        onInformationContainer = NovaColors.VioletDesaturated0,
        success = NovaColors.Green30,
        onSuccess = NovaColors.Gray80,
        successContainer = NovaColors.Green70,
        onSuccessContainer = NovaColors.VioletDesaturated0,
        warning = NovaColors.Yellow30,
        onWarning = NovaColors.Gray80,
        warningContainer = NovaColors.Yellow70,
        onWarningContainer = NovaColors.VioletDesaturated0,
        surfaceDimVariant = NovaColors.Gray80,
        surfaceContainerSelected = NovaColors.Gray55,
        autofillText = NovaColors.VioletDesaturated30A55,
        selectedText = NovaColors.Gray45A80,
        iconPrivate = NovaColors.Violet50,
        sheetOutline = NovaColors.Gray75,
    )

val lightColorPalette =
    AcornColors(
        information = NovaColors.Blue50,
        onInformation = NovaColors.White,
        informationContainer = NovaColors.Blue10,
        onInformationContainer = NovaColors.VioletDesaturated90,
        success = NovaColors.Green50,
        onSuccess = NovaColors.White,
        successContainer = NovaColors.Green10,
        onSuccessContainer = NovaColors.VioletDesaturated90,
        warning = NovaColors.Yellow50,
        onWarning = NovaColors.White,
        warningContainer = NovaColors.Yellow10,
        onWarningContainer = NovaColors.VioletDesaturated90,
        surfaceDimVariant = NovaColors.Gray10,
        surfaceContainerSelected = NovaColors.Gray25,
        autofillText = NovaColors.VioletDesaturated30,
        selectedText = NovaColors.Gray35,
        iconPrivate = NovaColors.Violet50,
        sheetOutline = NovaColors.Gray5,
    )

val privateColorPalette =
    darkColorPalette.copy(
        surfaceDimVariant = Color(0xFF11042B),
        surfaceContainerSelected = NovaColors.VioletDesaturated60,
        selectedText = NovaColors.Gray45A81,
        sheetOutline = NovaColors.VioletDesaturated90,
    )

val oledColorPalette =
    darkColorPalette.copy(
        informationContainer = NovaColors.Blue80,
        onInformationContainer = NovaColors.Gray20,
        successContainer = NovaColors.Green80,
        onSuccessContainer = NovaColors.Gray20,
        warningContainer = NovaColors.Yellow80,
        onWarningContainer = NovaColors.Gray20,
        surfaceDimVariant = NovaColors.Gray90,
        surfaceContainerSelected = NovaColors.Gray65,
        autofillText = NovaColors.VioletDesaturated60,
        selectedText = NovaColors.Gray60,
        sheetOutline = NovaColors.Gray65,
    )

/** Returns a dark Material color scheme mapped from Acorn. */
fun acornDarkColorScheme(): ColorScheme =
    darkColorScheme(
        primary = Color(0xFF0A84FF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF0A3A66),
        onPrimaryContainer = Color(0xFFD6E9FF),
        inversePrimary = Color(0xFF007AFF),
        secondary = Color(0xFF98989F),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF3A3A3C),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFF409CFF),
        onTertiary = Color(0xFF000000),
        tertiaryContainer = Color(0xFF12283F),
        onTertiaryContainer = Color(0xFFD6E9FF),
        background = Color(0xFF1C1C1E),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF1C1C1E),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF3A3A3C),
        onSurfaceVariant = Color(0xFFAEAEB2),
        surfaceTint = Color(0xFF636366),
        inverseSurface = Color(0xFFE5E5EA),
        inverseOnSurface = Color(0xFF1C1C1E),
        error = Color(0xFFFF453A),
        onError = Color(0xFF000000),
        errorContainer = Color(0xFF5C1410),
        onErrorContainer = Color(0xFFFFE5E3),
        outline = Color(0xFF636366),
        outlineVariant = Color(0xFF38383A),
        scrim = NovaColors.BlackA50,
        surfaceBright = Color(0xFF2C2C2E),
        surfaceDim = Color(0xFF000000),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        surfaceContainerLow = Color(0xFF2C2C2E),
        surfaceContainerLowest = Color(0xFF000000),
    )

/** Returns a light Material color scheme mapped from Acorn. */
fun acornLightColorScheme(): ColorScheme =
    lightColorScheme(
        primary = Color(0xFF007AFF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD6E9FF),
        onPrimaryContainer = Color(0xFF00325C),
        inversePrimary = Color(0xFF0A84FF),
        secondary = Color(0xFF8E8E93),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE5E5EA),
        onSecondaryContainer = Color(0xFF1C1C1E),
        tertiary = Color(0xFF007AFF),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE3F0FF),
        onTertiaryContainer = Color(0xFF00325C),
        background = Color(0xFFF2F2F7),
        onBackground = Color(0xFF000000),
        surface = Color(0xFFF2F2F7),
        onSurface = Color(0xFF000000),
        surfaceVariant = Color(0xFFE5E5EA),
        onSurfaceVariant = Color(0xFF6C6C70),
        surfaceTint = Color(0xFF8E8E93),
        inverseSurface = Color(0xFF2C2C2E),
        inverseOnSurface = Color(0xFFFFFFFF),
        error = Color(0xFFD70015),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFE5E3),
        onErrorContainer = Color(0xFF410006),
        outline = Color(0xFFAEAEB2),
        outlineVariant = Color(0xFFD1D1D6),
        scrim = NovaColors.BlackA50,
        surfaceBright = Color(0xFFFFFFFF),
        surfaceDim = Color(0xFFE5E5EA),
        surfaceContainer = Color(0xFFF2F2F7),
        surfaceContainerHigh = Color(0xFFF9F9FB),
        surfaceContainerHighest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
    )

/** Returns a private Material color scheme mapped from Acorn. */
fun acornPrivateColorScheme(): ColorScheme =
    darkColorScheme(
        primary = Color(0xFF0A84FF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF0A3A66),
        onPrimaryContainer = Color(0xFFD6E9FF),
        inversePrimary = Color(0xFF007AFF),
        secondary = Color(0xFF98989F),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF3A3A3C),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFF409CFF),
        onTertiary = Color(0xFF000000),
        tertiaryContainer = Color(0xFF12283F),
        onTertiaryContainer = Color(0xFFD6E9FF),
        background = Color(0xFF1C1C1E),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF1C1C1E),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF3A3A3C),
        onSurfaceVariant = Color(0xFFAEAEB2),
        surfaceTint = Color(0xFF636366),
        inverseSurface = Color(0xFFE5E5EA),
        inverseOnSurface = Color(0xFF1C1C1E),
        error = Color(0xFFFF453A),
        onError = Color(0xFF000000),
        errorContainer = Color(0xFF5C1410),
        onErrorContainer = Color(0xFFFFE5E3),
        outline = Color(0xFF636366),
        outlineVariant = Color(0xFF38383A),
        scrim = NovaColors.BlackA50,
        surfaceBright = Color(0xFF3A3A3C),
        surfaceDim = Color(0xFF000000),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        surfaceContainerLow = Color(0xFF242426),
        surfaceContainerLowest = Color(0xFF0C0C0D),
    )

/** Returns an OLED dark Material color scheme mapped from Acorn. */
fun acornOledColorScheme(): ColorScheme =
    acornDarkColorScheme()
        .copy(
            primaryContainer = NovaColors.Violet70,
            onPrimaryContainer = NovaColors.Gray20,
            secondaryContainer = NovaColors.VioletDesaturated80,
            onSecondaryContainer = NovaColors.Gray20,
            tertiaryContainer = NovaColors.Gray90,
            onTertiaryContainer = NovaColors.Gray20,
            background = NovaColors.Black,
            onBackground = NovaColors.Gray20,
            surface = NovaColors.Black,
            onSurface = NovaColors.Gray20,
            onSurfaceVariant = NovaColors.Gray40,
            errorContainer = NovaColors.Red80,
            onErrorContainer = NovaColors.Gray20,
            outline = NovaColors.Gray50,
            outlineVariant = NovaColors.Gray65,
            surfaceBright = NovaColors.Gray80,
            surfaceDim = NovaColors.Black,
            surfaceContainer = NovaColors.Black,
            surfaceContainerHigh = NovaColors.Gray90,
            surfaceContainerHighest = NovaColors.Gray80,
            surfaceContainerLow = NovaColors.Gray90,
            surfaceContainerLowest = NovaColors.Black,
        )

// M3 color scheme extensions

/** @see AcornColors.information */
val ColorScheme.information: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.information

/** @see AcornColors.onInformation */
val ColorScheme.onInformation: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.onInformation

/** @see AcornColors.informationContainer */
val ColorScheme.informationContainer: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.informationContainer

/** @see AcornColors.onInformationContainer */
val ColorScheme.onInformationContainer: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.onInformationContainer

/** @see AcornColors.success */
val ColorScheme.success: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.success

/** @see AcornColors.onSuccess */
val ColorScheme.onSuccess: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.onSuccess

/** @see AcornColors.successContainer */
val ColorScheme.successContainer: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.successContainer

/** @see AcornColors.onSuccessContainer */
val ColorScheme.onSuccessContainer: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.onSuccessContainer

/** @see AcornColors.warning */
val ColorScheme.warning: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.warning

/** @see AcornColors.onWarning */
val ColorScheme.onWarning: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.onWarning

/** @see AcornColors.warningContainer */
val ColorScheme.warningContainer: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.warningContainer

/** @see AcornColors.onWarningContainer */
val ColorScheme.onWarningContainer: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.onWarningContainer

/** @see AcornColors.surfaceDimVariant */
val ColorScheme.surfaceDimVariant: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.surfaceDimVariant

/** @see AcornColors.surfaceContainerSelected */
val ColorScheme.surfaceContainerSelected: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.surfaceContainerSelected

/** @see AcornColors.sheetOutline */
val ColorScheme.sheetOutline: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.sheetOutline

/** @see AcornColors.autofillText */
val ColorScheme.autofillText: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.autofillText

/** @see AcornColors.selectedText */
val ColorScheme.selectedText: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.selectedText

/** @see AcornColors.iconPrivate */
val ColorScheme.iconPrivate: Color
    @Composable @ReadOnlyComposable get() = AcornTheme.colors.iconPrivate
