/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package mozilla.components.compose.base.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import mozilla.components.compose.base.R

@OptIn(ExperimentalTextApi::class)
private fun inter(weight: FontWeight) =
    Font(
        resId = R.font.safenix_inter,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
    )

/**
 * Inter (SIL Open Font License), the typeface of Safenix. The variable font file is fetched by the build;
 * characters it lacks fall back to the system fonts.
 */
val SafenixFontFamily =
    FontFamily(
        inter(FontWeight.Normal),
        inter(FontWeight.Medium),
        inter(FontWeight.SemiBold),
        inter(FontWeight.Bold),
    )

/** The Material text styles set in [SafenixFontFamily], without Material's extra letter spacing. */
internal val SafenixMaterialTypography: Typography =
    Typography().run {
        fun androidx.compose.ui.text.TextStyle.safenix() =
            copy(fontFamily = SafenixFontFamily, letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified)

        Typography(
            displayLarge = displayLarge.safenix(),
            displayMedium = displayMedium.safenix(),
            displaySmall = displaySmall.safenix(),
            headlineLarge = headlineLarge.safenix(),
            headlineMedium = headlineMedium.safenix(),
            headlineSmall = headlineSmall.safenix(),
            titleLarge = titleLarge.safenix(),
            titleMedium = titleMedium.safenix(),
            titleSmall = titleSmall.safenix(),
            bodyLarge = bodyLarge.safenix(),
            bodyMedium = bodyMedium.safenix(),
            bodySmall = bodySmall.safenix(),
            labelLarge = labelLarge.safenix(),
            labelMedium = labelMedium.safenix(),
            labelSmall = labelSmall.safenix(),
        )
    }
