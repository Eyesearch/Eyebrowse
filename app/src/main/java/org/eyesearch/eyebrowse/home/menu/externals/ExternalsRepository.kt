/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.menu.externals

import android.content.Context
import org.json.JSONObject

/**
 * The lists this app knows about, read from assets/externals/index.json.
 *
 * One file, in the assets folder where a bundled file belongs. Adding a list is one entry there,
 * not a new screen.
 */
class ExternalsRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("externals", Context.MODE_PRIVATE)

    fun all(): List<ExternalRecord> = runCatching {
        val text = context.assets.open("externals/index.json").bufferedReader().use { it.readText() }
        val array = JSONObject(text).getJSONArray("externals")
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            ExternalRecord(
                id = item.getString("id"),
                name = item.getString("name"),
                kind = item.getString("kind"),
                url = item.getString("url"),
                home = item.getString("home"),
                description = item.getString("description"),
            )
        }
    }.getOrDefault(emptyList())

    fun enabled(): Set<String> = prefs.getStringSet("enabled", emptySet()) ?: emptySet()

    fun setEnabled(id: String, on: Boolean) {
        val now = enabled().toMutableSet()
        if (on) now.add(id) else now.remove(id)
        prefs.edit().putStringSet("enabled", now).apply()
    }
}
