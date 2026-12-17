package org.eyesearch.eyebrowse.core.util

object Constants {
    /**
     * What a new tab shows before anything is typed.
     *
     * Blank on purpose. Loading a search engine's own front page meant every new tab went to their
     * site first, and a search then went to the same site again. A browser should not begin by
     * advertising somebody's homepage.
     */
    const val HOME = "about:blank"

    /** Kept for the callers that still want a fallback template. */
    const val SEARCH_TEMPLATE = "https://duckduckgo.com/?q=%s"
}
