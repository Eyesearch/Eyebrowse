package org.eyesearch.eyebrowse.home.browser.menu

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

/** Send the address to another app. */
@Composable
fun ShareActionScreen() = AppPageChrome(
    title = "Share",
    body = "Send the address to another app.",
)
