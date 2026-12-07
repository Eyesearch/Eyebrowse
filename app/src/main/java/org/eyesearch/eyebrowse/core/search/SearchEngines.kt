/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.core.search

/**
 * The engines we offer, each one a name and a search address. Names only: no logo of anybody's,
 * no partnership implied, and one line to remove if a company ever asks.
 */
object SearchEngines {

    data class Engine(val id: String, val name: String, val template: String)

    val ALL = listOf(
        Engine("ddg", "DuckDuckGo", "https://duckduckgo.com/?q=%s"),
        Engine("bing", "Bing", "https://www.bing.com/search?q=%s"),
        Engine("ecosia", "Ecosia", "https://www.ecosia.org/search?q=%s"),
        Engine("qwant", "Qwant", "https://www.qwant.com/?q=%s"),
        Engine("google", "Google", "https://www.google.com/search?q=%s"),
    )

    val DEFAULT = ALL.first()

    fun byId(id: String): Engine = ALL.firstOrNull { it.id == id } ?: DEFAULT
}
