package org.eyesearch.eyebrowse.home.menu.settings.accessibility

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/**
 * Text size, told truthfully.
 *
 * This app follows the phone's own text size, which is the setting Android already gives everybody.
 * A switch here that changed nothing would be worse than saying so.
 */
@Composable
fun AccessibilityScreen() = AppPageChrome(
    title = "Accessibility",
    body = "Text in this app follows your phone's own text size. Change it in the phone's settings " +
        "and the buttons and menus here change with it.",
)
