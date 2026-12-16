/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.menu.about

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun AboutScreen() = AppPageChrome(
    title = "About",
    body = "Eyebrowse is a browser built by Indo Workspace, in India, for Indian users. It is our own app: our name, our mark, our screens. The engine that draws pages is Android's own WebView.",
) {

}
