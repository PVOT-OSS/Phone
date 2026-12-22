/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.prauga.pvot.designsystem.theme.PvotTypography
import org.prauga.phone.ui.R

@OptIn(ExperimentalTextApi::class)
private fun googleSans(weight: FontWeight) =
    Font(
        resId = R.font.google_sans_variable,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
    )

private val GoogleSans =
    FontFamily(
        googleSans(FontWeight.Normal),
        googleSans(FontWeight.Medium),
        googleSans(FontWeight.SemiBold),
        googleSans(FontWeight.Bold),
    )

/** The Pvot type scale in Google Sans. */
internal val PhoneTypography: Typography =
    with(PvotTypography) {
        copy(
            displayLarge = displayLarge.copy(fontFamily = GoogleSans),
            displayMedium = displayMedium.copy(fontFamily = GoogleSans),
            displaySmall = displaySmall.copy(fontFamily = GoogleSans),
            headlineLarge = headlineLarge.copy(fontFamily = GoogleSans),
            headlineMedium = headlineMedium.copy(fontFamily = GoogleSans),
            headlineSmall = headlineSmall.copy(fontFamily = GoogleSans),
            titleLarge = titleLarge.copy(fontFamily = GoogleSans),
            titleMedium = titleMedium.copy(fontFamily = GoogleSans),
            titleSmall = titleSmall.copy(fontFamily = GoogleSans),
            bodyLarge = bodyLarge.copy(fontFamily = GoogleSans),
            bodyMedium = bodyMedium.copy(fontFamily = GoogleSans),
            bodySmall = bodySmall.copy(fontFamily = GoogleSans),
            labelLarge = labelLarge.copy(fontFamily = GoogleSans),
            labelMedium = labelMedium.copy(fontFamily = GoogleSans),
            labelSmall = labelSmall.copy(fontFamily = GoogleSans),
        )
    }
