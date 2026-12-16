/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.menu.privacy

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun PrivacyScreen() = AppPageChrome(
    title = "Privacy",
    body = "Nothing leaves this phone unless you ask it to. History and bookmarks are kept on the device. There is no telemetry, no analytics and no advertising identifier. If you sign in with an Indo Account, only what you switch on is sent, and it is sent to our own service.",
) {

}
