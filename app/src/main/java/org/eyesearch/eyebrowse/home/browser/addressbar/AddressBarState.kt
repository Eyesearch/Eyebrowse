/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser.addressbar

/** What the address bar shows, and whether it is being edited. */
data class AddressBarState(
    val text: String = "",
    val editing: Boolean = false,
)
