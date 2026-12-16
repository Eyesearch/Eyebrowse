/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.history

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
