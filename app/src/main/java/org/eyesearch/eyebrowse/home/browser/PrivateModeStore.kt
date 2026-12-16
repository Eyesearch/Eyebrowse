/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser

import android.content.Context

/**
 * Private mode: nothing kept.
 *
 * One flag, read by the places that would otherwise keep something, so there is a single answer to
 * "am I private right now" instead of each screen guessing.
 */
class PrivateModeStore(context: Context) {

    private val prefs = context.getSharedPreferences("private", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) = prefs.edit().putBoolean("enabled", value).apply()
}
