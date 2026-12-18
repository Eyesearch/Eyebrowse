package org.eyesearch.eyebrowse.home.browser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.eyesearch.eyebrowse.home.history.HistoryRepository
import org.eyesearch.eyebrowse.home.browser.tabs.TabsRepository
import org.eyesearch.eyebrowse.core.address.AddressParser
import org.eyesearch.eyebrowse.core.util.Constants

/** Holds the browser state and the tab list. Screens read this, never a store. */
class BrowserViewModel(
    private val tabs: TabsRepository = TabsRepository(),
    private val history: HistoryRepository? = null,
    private val searchTemplate: () -> String = { Constants.SEARCH_TEMPLATE },
) : ViewModel() {

    // observable, so a screen that reads it redraws when it changes
    var state by androidx.compose.runtime.mutableStateOf(BrowserState())
        private set

    fun onTextChanged(text: String) {
        state = state.copy(address = text)
    }

    fun onNavigated(url: String, title: String) {
        tabs.rename(tabs.current().id, title, url)
        // the tab decides: an incognito tab writes nothing, a normal one writes as usual
        if (!tabs.current().incognito) {
            history?.record(title, url)
        }
        state = state.copy(
            address = url,
            title = title,
            tabCount = tabs.all().size,
        )
    }

    /** The engine chosen in settings answers here, not a constant. */
    fun resolve(input: String): String? = AddressParser.toUrl(input, searchTemplate())

    fun newTab(incognito: Boolean = false): Int {
        tabs.open(incognito)
        state = state.copy(tabCount = tabs.all().size, address = Constants.HOME)
        return tabs.all().size
    }

    fun closeTab(id: String): Int {
        tabs.close(id)
        state = state.copy(tabCount = tabs.all().size)
        return tabs.all().size
    }

    data class TabItem(val id: String, val title: String)

    fun normalItems(): List<TabItem> = tabs.normal().map {
        TabItem(it.id, it.title.ifBlank { it.url.ifBlank { "New tab" } })
    }

    fun incognitoItems(): List<TabItem> = tabs.incognito().map {
        TabItem(it.id, it.title.ifBlank { it.url.ifBlank { "Incognito" } })
    }

    fun tabIds(): List<String> = tabs.all().map { it.id }

    fun normalIds(): List<String> = tabs.normal().map { it.id }

    fun incognitoIds(): List<String> = tabs.incognito().map { it.id }

    fun normalTitles(): List<String> = tabs.normal().map { it.title.ifBlank { it.url.ifBlank { "New tab" } } }

    fun incognitoTitles(): List<String> =
        tabs.incognito().map { it.title.ifBlank { it.url.ifBlank { "Incognito" } } }

    fun tabTitles(): List<String> = tabs.all().map { it.title.ifBlank { it.url.ifBlank { "New tab" } } }
}
