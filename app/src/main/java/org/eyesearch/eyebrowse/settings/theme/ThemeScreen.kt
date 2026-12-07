/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.settings.theme

import androidx.compose.runtime.Composable
import org.eyesearch.eyebrowse.menu.AppPageChrome

@Composable
fun ThemeScreen() = AppPageChrome(
    title = "Theme",
    body = "Light, dark, or the phone's choice.",
)
