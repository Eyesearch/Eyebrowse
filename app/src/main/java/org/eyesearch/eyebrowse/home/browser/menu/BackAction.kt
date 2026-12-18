package org.eyesearch.eyebrowse.home.browser.menu

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Go back one page in this tab. */
@Composable
fun BackActionScreen() = AppPageChrome(
    title = "Back",
    body = "Go back one page in this tab.",
)
