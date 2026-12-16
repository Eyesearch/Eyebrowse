/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.menu.security

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun SecurityScreen() = AppPageChrome(
    title = "Security",
    body = "Pages are drawn in a sandbox that Android enforces, and the app asks for no permission it does not use. Your account token, if you have one, is encrypted with a key held by the phone itself. Signing out removes the token from the device.",
) {

}
