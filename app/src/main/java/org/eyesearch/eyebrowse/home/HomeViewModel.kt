package org.eyesearch.eyebrowse.home

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * What home needs to draw itself, and nothing else.
 */
class HomeViewModel(context: Context) : ViewModel() {

    private val pinned = PinnedAppsRepository(context)

    var tiles by mutableStateOf(pinned.all())
        private set

    /** Read again when home is shown, so a page just visited is there. */
    fun reload() {
        tiles = pinned.all()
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
