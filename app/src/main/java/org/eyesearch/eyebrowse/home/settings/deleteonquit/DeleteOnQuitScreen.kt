package org.eyesearch.eyebrowse.home.settings.deleteonquit

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun DeleteOnQuitScreen() = AppPageChrome(
    title = "Delete on quit",
    body = "History, cookies and cache are removed when the app closes.",
)
