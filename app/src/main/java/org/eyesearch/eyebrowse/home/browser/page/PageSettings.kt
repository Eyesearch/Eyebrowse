/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser.page

/** The settings a page is drawn with. One place, so every tab behaves the same. */
data class PageSettings(
    val javaScript: Boolean = true,
    val domStorage: Boolean = true,
    val wideViewport: Boolean = true,
)
