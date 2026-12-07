/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.bookmarks

import android.content.Context
import androidx.lifecycle.ViewModel

/** The bookmark list, and whether the current page is in it. */
class BookmarksViewModel(private val repository: BookmarksRepository) : ViewModel() {

    constructor(context: Context) : this(BookmarksRepository(context))

    var items: List<String> = repository.all().map { "${it.title}\n${it.url}" }
        private set

    fun reload() {
        items = repository.all().map { "${it.title}\n${it.url}" }
    }

    fun toggle(title: String, url: String): Boolean {
        val saved = repository.toggle(title, url)
        reload()
        return saved
    }
}
