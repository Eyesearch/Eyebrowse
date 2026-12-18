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
    fun toggle(title: String, url: String, folder: String = "Bookmarks"): Boolean =
        store.toggle(title, url, folder)

    /** Rename a folder: every page in it moves with the name. */
    fun renameFolder(old: String, new: String) {
        if (old.isBlank() || new.isBlank() || old == new) return
        store.renameFolder(old, new)
    }

    /** Delete a folder and the pages in it. */
    fun deleteFolder(name: String) = store.deleteFolder(name)

    /** The folders in use, so a person can pick one instead of typing it again. */
    fun folders(): List<String> = store.all().map { it.folder }.distinct().sorted()
}
