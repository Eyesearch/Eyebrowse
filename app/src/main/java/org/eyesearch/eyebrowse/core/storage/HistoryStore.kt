/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.core.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Visits, newest first, capped so the file cannot grow without end. */
class HistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences("history", Context.MODE_PRIVATE)

    data class Visit(val title: String, val url: String, val at: Long)

    fun all(): List<Visit> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map {
                val item = array.getJSONObject(it)
                Visit(item.optString("title"), item.optString("url"), item.optLong("at"))
            }
        }.getOrDefault(emptyList())
    }

    fun record(title: String, url: String, at: Long = System.currentTimeMillis()) {
        val items = all().filterNot { it.url == url }.toMutableList()
        items.add(0, Visit(title.ifBlank { url }, url, at))
        val array = JSONArray()
        items.take(LIMIT).forEach {
            array.put(JSONObject().put("title", it.title).put("url", it.url).put("at", it.at))
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    fun clear() = prefs.edit().remove(KEY).apply()

    private companion object {
        const val KEY = "list"
        const val LIMIT = 500
    }
}
