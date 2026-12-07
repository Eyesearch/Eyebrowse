/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.history

import android.content.Context
import androidx.lifecycle.ViewModel

/** The history list, as the screen needs it. */
class HistoryViewModel(private val repository: HistoryRepository) : ViewModel() {

    constructor(context: Context) : this(HistoryRepository(context))

    var items: List<String> = repository.all().map { "${it.title}\n${it.url}" }
        private set

    fun reload() {
        items = repository.all().map { "${it.title}\n${it.url}" }
    }

    fun clear() {
        repository.clear()
        items = emptyList()
    }
}
