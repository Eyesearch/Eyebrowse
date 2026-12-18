package org.eyesearch.eyebrowse.home.settings.tracking

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun TrackingProtectionScreen() = AppPageChrome(
    title = "Tracking protection",
    body = "Trackers are refused using the lists you downloaded in Externals.",
)
