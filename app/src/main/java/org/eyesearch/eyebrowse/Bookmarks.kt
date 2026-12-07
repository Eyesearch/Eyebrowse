/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Bookmarks, kept on the phone.
 *
 * A small JSON list in the app's own storage. No account, no network, nothing leaves the device
 * unless the person later turns on sync. Reading and writing the whole list is fine at this size
 * and removes a whole class of bugs that a database would introduce at this stage.
 */
class Bookmarks(context: Context) {

    private val prefs = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE)

    data class Item(val title: String, val url: String)

    fun all(): List<Item> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                Item(item.optString("title"), item.optString("url"))
            }
        }.getOrDefault(emptyList())
    }

    fun contains(url: String): Boolean = all().any { it.url == url }

    /** Adds the page, or removes it if it was already saved. Returns true when it is now saved. */
    fun toggle(title: String, url: String): Boolean {
        val items = all().toMutableList()
        val existing = items.indexOfFirst { it.url == url }
        val saved = if (existing >= 0) {
            items.removeAt(existing)
            false
        } else {
            items.add(0, Item(title.ifBlank { url }, url))
            true
        }
        save(items)
        return saved
    }

    fun remove(url: String) {
        save(all().filterNot { it.url == url })
    }

    private fun save(items: List<Item>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().put("title", item.title).put("url", item.url))
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private companion object {
        const val KEY = "list"
    }
}
