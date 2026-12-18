package org.eyesearch.eyebrowse.home

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.eyesearch.eyebrowse.core.storage.HistoryStore
import org.eyesearch.eyebrowse.home.history.HistoryRepository

/**
 * What home needs to draw itself, and nothing else.
 */
class HomeViewModel(context: Context) : ViewModel() {

    private val pinned = PinnedAppsRepository(context)
    private val history = HistoryRepository(context)

    var tiles by mutableStateOf(pinned.all())
        private set

    var recent by mutableStateOf<List<HistoryStore.Visit>>(history.all().take(5))
        private set

    /** Read again when home is shown, so a page just visited is there. */
    fun reload() {
        tiles = pinned.all()
        recent = history.all().take(5)
    }

    fun removeTile(url: String) {
        pinned.remove(url)
        reload()
    }

    fun addTile(app: PinnedApp) {
        pinned.add(app)
        reload()
    }
}
