/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.settings.language

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList

/**
 * The interface language.
 *
 * Stored for every phone. Applied immediately on Android 13 and later through the platform's own
 * per-app locale, and on older versions the choice is kept and takes effect the next time the app
 * starts, which is the honest limit of what the platform offers without another library.
 */
class LocaleHelper(private val context: Context) {

    private val prefs = context.getSharedPreferences("language", Context.MODE_PRIVATE)

    var tag: String
        get() = prefs.getString("tag", "en") ?: "en"
        set(value) {
            prefs.edit().putString("tag", value).apply()
            apply(value)
        }

    private fun apply(tag: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return
        }
        runCatching {
            val manager = context.getSystemService(LocaleManager::class.java)
            manager.applicationLocales = LocaleList.forLanguageTags(tag)
        }
    }
}
