package org.eyesearch.eyebrowse.home.browser.menu

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Load the page again. */
@Composable
fun RefreshActionScreen() = AppPageChrome(
    title = "Refresh",
    body = "Load the page again.",
)
