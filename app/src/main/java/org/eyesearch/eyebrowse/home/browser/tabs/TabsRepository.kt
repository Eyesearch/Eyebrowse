/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.browser.tabs

/** Who owns the list of tabs: this, and nobody else. */
class TabsRepository {

    private val tabs = mutableListOf(TabRecord())

    fun all(): List<TabRecord> = tabs.toList()

    fun current(): TabRecord = tabs.last()

    fun open(): TabRecord {
        val tab = TabRecord()
        tabs.add(tab)
        return tab
    }

    fun close(id: String) {
        tabs.removeAll { it.id == id }
        if (tabs.isEmpty()) {
            tabs.add(TabRecord())
        }
    }

    fun rename(id: String, title: String, url: String) {
        val index = tabs.indexOfFirst { it.id == id }
        if (index >= 0) {
            tabs[index] = tabs[index].copy(title = title, url = url)
        }
    }
}
