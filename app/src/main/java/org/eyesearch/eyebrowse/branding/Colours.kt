package org.eyesearch.eyebrowse.branding

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * White, black, and two small accents.
 *
 * Text is black on white, always. Colour is for the small buttons only: a light green for going
 * forward and a sky blue for the quiet actions. No orange anywhere.
 */
object Colours {

    val Paper = Color(0xFFFFFFFF)
    val PaperDim = Color(0xFFF2F2F2)
    val Ink = Color(0xFF000000)
    val InkSoft = Color(0xFF3A3A3A)

    /** Accents, for small buttons only. */
    val Green = Color(0xFFB7E4C7)
    val GreenInk = Color(0xFF1B4332)
    val Sky = Color(0xFFBDE0FE)
    val SkyInk = Color(0xFF0B3C5D)

    /** Kept so older screens compile; it is now the sky blue, not orange. */
    val Rust = Sky
    val RustSoft = Sky

    val Light = lightColorScheme(
        primary = Green,
        onPrimary = GreenInk,
        secondary = Sky,
        onSecondary = SkyInk,
        background = Paper,
        onBackground = Ink,
        surface = Paper,
        onSurface = Ink,
        surfaceVariant = PaperDim,
        onSurfaceVariant = InkSoft,
    )

    val Dark = darkColorScheme(
        primary = Green,
        onPrimary = GreenInk,
        secondary = Sky,
        onSecondary = SkyInk,
        background = Ink,
        onBackground = Paper,
        surface = Color(0xFF121212),
        onSurface = Paper,
        surfaceVariant = Color(0xFF1E1E1E),
        onSurfaceVariant = PaperDim,
    )
}
