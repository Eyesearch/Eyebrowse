package org.eyesearch.eyebrowse.home.settings.httpsonly

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun HttpsOnlyScreen() = AppPageChrome(
    title = "HTTPS only",
    body = "Pages are opened over HTTPS whenever the site offers it.",
)
