package org.eyesearch.eyebrowse.home.browser.menu

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Look for words on the page you are reading. */
@Composable
fun FindInPageActionScreen() = AppPageChrome(
    title = "Find in page",
    body = "Look for words on the page you are reading.",
)
