/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.menu.favorites

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.menu.AppPageChrome

@Composable
fun FavoritesScreen() = AppPageChrome(
    title = "Favorites",
    body = "Bookmarked pages, in the order you saved them.",
)
