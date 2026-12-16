/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.settings.theme

import android.content.Context

/** Light, dark, or whatever the phone says. */
class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("theme", Context.MODE_PRIVATE)

    var mode: String
        get() = prefs.getString("mode", "system") ?: "system"
        set(value) = prefs.edit().putString("mode", value).apply()
}
