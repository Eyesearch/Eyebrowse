package org.eyesearch.eyebrowse.home.menu.settings.security

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun SecurityScreen() = AppPageChrome(
    title = "Security",
    body = "Pages are drawn in a sandbox that Android enforces, and the app asks for no permission it does not use. Your account token, if you have one, is encrypted with a key held by the phone itself. Signing out removes the token from the device.",
) {

}
