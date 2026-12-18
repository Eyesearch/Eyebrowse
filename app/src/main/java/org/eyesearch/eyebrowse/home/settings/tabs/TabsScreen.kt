package org.eyesearch.eyebrowse.home.settings.tabs

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun TabsScreen() = AppPageChrome(
    title = "Tabs",
    body = "How tabs behave: open new tabs at the end, and whether they come back after a restart.",
)
