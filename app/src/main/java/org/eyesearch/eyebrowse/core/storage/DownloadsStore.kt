/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.core.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** What was downloaded, and where it went. */
class DownloadsStore(context: Context) {

    private val prefs = context.getSharedPreferences("downloads", Context.MODE_PRIVATE)

    data class Item(val name: String, val url: String, val path: String, val at: Long)

    fun all(): List<Item> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map {
                val item = array.getJSONObject(it)
                Item(
                    item.optString("name"),
                    item.optString("url"),
                    item.optString("path"),
                    item.optLong("at"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun add(item: Item) {
        val items = all().toMutableList()
        items.add(0, item)
        val array = JSONArray()
        items.forEach {
            array.put(
                JSONObject().put("name", it.name).put("url", it.url)
                    .put("path", it.path).put("at", it.at),
            )
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private companion object {
        const val KEY = "list"
    }
}
