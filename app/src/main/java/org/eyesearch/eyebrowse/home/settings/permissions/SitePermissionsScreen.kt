package org.eyesearch.eyebrowse.home.settings.permissions

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun SitePermissionsScreen() = AppPageChrome(
    title = "Site permissions",
    body = "What a site may ask for, and what you have already allowed.",
)
