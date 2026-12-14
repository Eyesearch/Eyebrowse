/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.branding

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Our palette, taken from our own site: warm paper, ink, and the rust accent the mark is drawn with.
 *
 * Not a borrowed design system: three colours and the tones between them, chosen so a page of text
 * reads well on a phone in daylight.
 */
object Colours {

    val Paper = Color(0xFFF7F4EC)
    val PaperDim = Color(0xFFEFEADE)
    val Ink = Color(0xFF17170F)
    val InkSoft = Color(0xFF4A473E)
    val Rust = Color(0xFFB3400F)
    val RustSoft = Color(0xFFD9601F)

    val Light = lightColorScheme(
        primary = Rust,
        onPrimary = Paper,
        secondary = InkSoft,
        onSecondary = Paper,
        background = Paper,
        onBackground = Ink,
        surface = Paper,
        onSurface = Ink,
        surfaceVariant = PaperDim,
        onSurfaceVariant = InkSoft,
    )

    val Dark = darkColorScheme(
        primary = RustSoft,
        onPrimary = Ink,
        secondary = PaperDim,
        onSecondary = Ink,
        background = Ink,
        onBackground = Paper,
        surface = Color(0xFF23231A),
        onSurface = Paper,
        surfaceVariant = Color(0xFF2E2E22),
        onSurfaceVariant = PaperDim,
    )
}
