/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home

/** One tile on the home screen: a name and where it goes. */
data class PinnedApp(
    val name: String,
    val url: String,
)
