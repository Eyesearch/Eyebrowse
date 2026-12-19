package org.eyesearch.eyebrowse.home.menu.actions

/**
 * The bridge between a menu row and the page on screen.
 *
 * The menu is a separate screen, so it cannot reach the page directly. The browser registers what
 * it can do when it appears, and the rows call that. No row pretends to work when nothing is
 * registered: each returns false and the screen says so.
 */
object BrowserCommands {

    var back: () -> Boolean = { false }
    var forward: () -> Boolean = { false }
    var refresh: () -> Boolean = { false }
    var share: () -> Boolean = { false }
    var find: (String) -> Boolean = { false }
    var desktopSite: (Boolean) -> Boolean = { false }

    /** Current desktop-site mode of the active tab so menu toggles reflect real state. */
    var isDesktopSite: Boolean = false

    /** True when a page is on screen and can be told what to do. */
    var attached: Boolean = false
}
