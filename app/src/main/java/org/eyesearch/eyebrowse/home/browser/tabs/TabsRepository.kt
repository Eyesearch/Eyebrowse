package org.eyesearch.eyebrowse.home.browser.tabs

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Who owns the list of tabs: this, and nobody else.
 *
 * Normal tabs are written to the phone so they come back after a restart. Incognito tabs are never
 * written, because a tab that says it keeps nothing and then reappears tomorrow is a lie.
 */
class TabsRepository(private val context: Context? = null) {

    private val tabs = mutableListOf<TabRecord>()

    init {
        val restored = load()
        if (restored.isEmpty()) {
            tabs.add(TabRecord())
        } else {
            tabs.addAll(restored)
        }
    }

    fun all(): List<TabRecord> = tabs.toList()

    fun normal(): List<TabRecord> = tabs.filterNot { it.incognito }

    fun incognito(): List<TabRecord> = tabs.filter { it.incognito }

    fun current(): TabRecord = tabs.last()

    fun open(incognito: Boolean = false): TabRecord {
        val tab = TabRecord(incognito = incognito)
        tabs.add(tab)
        save()
        return tab
    }

    fun close(id: String) {
        tabs.removeAll { it.id == id }
        if (tabs.isEmpty()) {
            tabs.add(TabRecord())
        }
        save()
    }

    fun rename(id: String, title: String, url: String) {
        val index = tabs.indexOfFirst { it.id == id }
        if (index >= 0) {
            tabs[index] = tabs[index].copy(title = title, url = url)
            save()
        }
    }

    private fun save() {
        val store = context ?: return
        // a person who asked for tabs not to be kept must not find them kept
        val keep = org.eyesearch.eyebrowse.home.settings.core.SettingsStore(store).keepTabs
        if (!keep) {
            store.getSharedPreferences("tabs", Context.MODE_PRIVATE).edit().remove("list").apply()
            return
        }
        val array = JSONArray()
        tabs.filterNot { it.incognito }.forEach {
            array.put(
                JSONObject().put("id", it.id).put("url", it.url).put("title", it.title),
            )
        }
        store.getSharedPreferences("tabs", Context.MODE_PRIVATE)
            .edit()
            .putString("list", array.toString())
            .apply()
    }

    private fun load(): List<TabRecord> {
        val store = context ?: return emptyList()
        val raw = store.getSharedPreferences("tabs", Context.MODE_PRIVATE)
            .getString("list", null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map {
                val item = array.getJSONObject(it)
                TabRecord(
                    id = item.optString("id"),
                    url = item.optString("url"),
                    title = item.optString("title"),
                )
            }
        }.getOrDefault(emptyList())
    }
}
