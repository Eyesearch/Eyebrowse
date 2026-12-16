/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.settings.searchengine

import android.content.Context

/** The chosen engine, kept on the phone and remembered across restarts. */
class SearchEngineStore(context: Context) {
    private val prefs = context.getSharedPreferences("search", Context.MODE_PRIVATE)

    var engineId: String
        get() = prefs.getString("engine", DEFAULT) ?: DEFAULT
        set(value) = prefs.edit().putString("engine", value).apply()

    private companion object {
        const val DEFAULT = "ddg"
    }
}
