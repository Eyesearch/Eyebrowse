/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.core.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Bookmarks on the phone, as a small list. No account, no network. */
class BookmarksStore(context: Context) {

    private val prefs = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE)

    data class Item(val title: String, val url: String)

    fun all(): List<Item> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map {
                val item = array.getJSONObject(it)
                Item(item.optString("title"), item.optString("url"))
            }
        }.getOrDefault(emptyList())
    }

    fun toggle(title: String, url: String): Boolean {
        val items = all().toMutableList()
        val index = items.indexOfFirst { it.url == url }
        val saved = if (index >= 0) {
            items.removeAt(index)
            false
        } else {
            items.add(0, Item(title.ifBlank { url }, url))
            true
        }
        val array = JSONArray()
        items.forEach { array.put(JSONObject().put("title", it.title).put("url", it.url)) }
        prefs.edit().putString(KEY, array.toString()).apply()
        return saved
    }

    private companion object {
        const val KEY = "list"
    }
}
