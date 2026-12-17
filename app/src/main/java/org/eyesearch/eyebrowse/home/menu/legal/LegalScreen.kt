package org.eyesearch.eyebrowse.home.menu.legal

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun LegalScreen() = AppPageChrome(
    title = "Legal",
    body = "Eyebrowse is our own code, written for this app. The page engine is Android's WebView, " +
        "which ships with the phone and is licensed by Google. No other application's source is used " +
        "in this build.",
)
