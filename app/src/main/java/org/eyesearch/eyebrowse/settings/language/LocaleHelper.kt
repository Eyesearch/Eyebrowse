/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.settings.language

import android.content.Context

/** The interface language, stored as a tag so it can be applied on the next start. */
class LocaleHelper(context: Context) {
    private val prefs = context.getSharedPreferences("language", Context.MODE_PRIVATE)

    var tag: String
        get() = prefs.getString("tag", "") ?: ""
        set(value) = prefs.edit().putString("tag", value).apply()
}
