/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.bookmarks

import android.content.Context
import org.eyesearch.eyebrowse.core.storage.BookmarksStore

/**
 * Who owns bookmarks. The screen asks this, this asks the store.
 *
 * Same shape as history on purpose: one way of doing things, so the next feature is boring to add.
 */
class BookmarksRepository(context: Context) {

    private val store = BookmarksStore(context.applicationContext)

    fun all(): List<BookmarksStore.Item> = store.all()

    fun isBookmarked(url: String): Boolean = store.all().any { it.url == url }

    /** Returns true when the page is now saved. */
    fun toggle(title: String, url: String): Boolean = store.toggle(title, url)
}
