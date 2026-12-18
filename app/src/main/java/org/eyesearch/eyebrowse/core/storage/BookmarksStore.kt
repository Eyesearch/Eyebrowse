package org.eyesearch.eyebrowse.core.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Bookmarks on the phone, as a small list. No account, no network. */
class BookmarksStore(context: Context) {

    private val prefs = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE)

    data class Item(val title: String, val url: String, val folder: String = DEFAULT_FOLDER)

    fun all(): List<Item> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map {
                val item = array.getJSONObject(it)
                Item(
                    item.optString("title"),
                    item.optString("url"),
                    item.optString("folder").ifBlank { DEFAULT_FOLDER },
                )
            }
        }.getOrDefault(emptyList())
    }

    fun toggle(title: String, url: String, folder: String = DEFAULT_FOLDER): Boolean {
        val items = all().toMutableList()
        val index = items.indexOfFirst { it.url == url }
        val saved = if (index >= 0) {
            items.removeAt(index)
            false
        } else {
            items.add(0, Item(title.ifBlank { url }, url, folder.ifBlank { DEFAULT_FOLDER }))
            true
        }
        val array = JSONArray()
        items.forEach {
            array.put(
                JSONObject().put("title", it.title).put("url", it.url).put("folder", it.folder),
            )
        }
        prefs.edit().putString(KEY, array.toString()).apply()
        return saved
    }

    fun renameFolder(old: String, new: String) {
        val items = all().map { if (it.folder == old) it.copy(folder = new) else it }
        write(items)
    }

    fun deleteFolder(name: String) {
        write(all().filterNot { it.folder == name })
    }

    private fun write(items: List<Item>) {
        val array = JSONArray()
        items.forEach {
            array.put(
                JSONObject().put("title", it.title).put("url", it.url).put("folder", it.folder),
            )
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private companion object {
        const val KEY = "list"
        const val DEFAULT_FOLDER = "Bookmarks"
    }
}
