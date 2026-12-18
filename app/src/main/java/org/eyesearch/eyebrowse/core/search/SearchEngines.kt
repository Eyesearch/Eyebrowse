package org.eyesearch.eyebrowse.core.search

import java.net.URI

/**
 * The engines we offer, each one a name and a search address. Names only: no logo of anybody's,
 * no partnership implied, and one line to remove if a company ever asks.
 */
object SearchEngines {

    data class Engine(val id: String, val name: String, val template: String) {
        /** The search engine's own front page, derived from its template host. */
        val homeUrl: String
            get() = runCatching {
                val uri = URI(template.replace("%s", "query"))
                "${uri.scheme}://${uri.host}/"
            }.getOrDefault("https://duckduckgo.com/")
    }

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
