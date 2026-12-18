package org.eyesearch.eyebrowse.home.browser.menu

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Ask the site for its wide version. */
@Composable
fun DesktopSiteActionScreen() = AppPageChrome(
    title = "Desktop site",
    body = "Ask the site for its wide version.",
)
