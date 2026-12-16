/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser.tabs

import java.util.UUID

/** One tab's data. The page itself lives in the page host, not here. */
data class TabRecord(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "",
    val title: String = "",
)
