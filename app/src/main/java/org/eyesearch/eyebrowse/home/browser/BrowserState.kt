/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser

/** Everything the browser screen needs to draw itself. */
data class BrowserState(
    val address: String = "",
    val title: String = "",
    val canGoBack: Boolean = false,
    val tabCount: Int = 1,
    val isBookmarked: Boolean = false,
)
