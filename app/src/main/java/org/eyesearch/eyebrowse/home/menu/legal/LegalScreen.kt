/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.menu.legal

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.home.menu.AppPageChrome

@Composable
fun LegalScreen() = AppPageChrome(
    title = "Legal",
    body = "This app is built on open source. The engine is Android's WebView, licensed by Google. Parts of the codebase this project began from are used under the Mozilla Public License 2.0, and that licence notice is kept in every file it applies to. The full list of licences ships with the app.",
) {

}
