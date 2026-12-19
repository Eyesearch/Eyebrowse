package org.eyesearch.eyebrowse.core.storage

import android.content.Context
import org.eyesearch.eyebrowse.core.util.Constants
import org.json.JSONArray
import org.json.JSONObject

/** Bookmarks on the phone, with normalized URLs so trailing slashes and blank pages never duplicate. */
class BookmarksStore(context: Context) {

    private val prefs = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE)

    data class Item(val title: String, val url: String, val folder: String = DEFAULT_FOLDER)

    private fun normalize(rawUrl: String): String =
        rawUrl.trim().trimEnd('/')

    private fun isValidUrl(rawUrl: String): Boolean {
        val clean = normalize(rawUrl)
        return clean.isNotBlank() &&
            clean != "about:blank" &&
            clean != normalize(Constants.HOME)
    }

    fun all(): List<Item> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull {
                val item = array.getJSONObject(it)
                val url = item.optString("url")
                if (url.isBlank()) null
                else Item(
                    item.optString("title").ifBlank { url },
                    url,
                    item.optString("folder").ifBlank { DEFAULT_FOLDER },
                )
            }
        }.getOrDefault(emptyList())
    }

    fun isBookmarked(url: String): Boolean {
        if (!isValidUrl(url)) return false
        val target = normalize(url)
        return all().any { normalize(it.url) == target }
    }

    fun toggle(title: String, url: String, folder: String = DEFAULT_FOLDER): Boolean {
        if (!isValidUrl(url)) return false
        val target = normalize(url)
        val cleanUrl = url.trim()
        val items = all().toMutableList()
        val index = items.indexOfFirst { normalize(it.url) == target }
        val saved = if (index >= 0) {
            items.removeAt(index)
            false
        } else {
            items.add(0, Item(title.ifBlank { cleanUrl }, cleanUrl, folder.ifBlank { DEFAULT_FOLDER }))
            true
        }
        write(items)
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
