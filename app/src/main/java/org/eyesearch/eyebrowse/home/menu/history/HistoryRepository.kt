package org.eyesearch.eyebrowse.home.menu.history

import android.content.Context
import org.eyesearch.eyebrowse.core.storage.HistoryStore

/**
 * Who owns history. The screen asks this, this asks the store, and nothing else does.
 *
 * Recording is deliberately quiet: a visit that cannot be written must never stop a page from
 * loading, so a failure here is swallowed and the browser carries on.
 */
class HistoryRepository(context: Context) {

    private val store = HistoryStore(context.applicationContext)

    fun all(): List<HistoryStore.Visit> = store.all()

    fun record(title: String, url: String) {
        if (url.isBlank() || url.startsWith("about:")) {
            return
        }
        runCatching { store.record(title, url) }
    }

    fun clear() = store.clear()
}
