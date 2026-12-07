/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.eyesearch.eyebrowse.databinding.ActivityBrowserBinding

/**
 * The browser: a strip of tabs, one page showing, an address bar that answers both a URL and a
 * search, and the back key doing the obvious thing.
 */
class BrowserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBrowserBinding
    private val tabs = mutableListOf<Tab>()
    private lateinit var bookmarks: Bookmarks
    private var current: Tab? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookmarks = Bookmarks(this)
        binding = ActivityBrowserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.addressBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                go(binding.addressBar.text.toString())
                true
            } else {
                false
            }
        }

        binding.backButton.setOnClickListener { goBack() }
        binding.newTabButton.setOnClickListener { newTab() }
        binding.tabsButton.setOnClickListener { showTabs() }
        binding.bookmarkButton.setOnClickListener { toggleBookmark() }
        binding.bookmarksListButton.setOnClickListener { showBookmarks() }

        if (savedInstanceState == null) {
            newTab(load = intent?.data?.toString() ?: HOME)
        }
    }

    override fun onDestroy() {
        tabs.forEach { it.destroy() }
        tabs.clear()
        super.onDestroy()
    }

    @Deprecated("The platform back key is still what people reach for")
    override fun onBackPressed() {
        if (current?.webView?.canGoBack() == true) {
            goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    private fun newTab(load: String = HOME) {
        val tab = Tab(this)
        tab.webView.webChromeClient = object : android.webkit.WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
                tab.title = title.orEmpty()
            }
        }
        tab.webView.webViewClient = object : android.webkit.WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                tab.url = url.orEmpty()
                if (tab == current) {
                    binding.addressBar.setText(url.orEmpty())
                }
            }
        }
        tabs.add(tab)
        binding.pageHost.addView(
            tab.webView,
            android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )
        tab.load(load)
        select(tab)
    }

    private fun select(tab: Tab) {
        current = tab
        tabs.forEach { it.webView.visibility = if (it == tab) View.VISIBLE else View.GONE }
        binding.addressBar.setText(tab.url.ifEmpty { HOME })
        updateTabCount()
    }

    private fun closeTab(tab: Tab) {
        tabs.remove(tab)
        binding.pageHost.removeView(tab.webView)
        tab.destroy()
        if (tabs.isEmpty()) {
            newTab()
        } else if (tab == current) {
            select(tabs.last())
        } else {
            updateTabCount()
        }
    }

    private fun updateTabCount() {
        binding.tabsButton.text = tabs.size.toString()
    }

    private fun showTabs() {
        val labels = tabs.map { tab ->
            val name = tab.title.ifBlank { tab.url.ifBlank { getString(R.string.new_tab) } }
            "$name\n${tab.url}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.tabs))
            .setItems(labels) { _, which -> select(tabs[which]) }
            .setNegativeButton(getString(R.string.close_tab)) { _, _ ->
                current?.let { closeTab(it) }
            }
            .setPositiveButton(android.R.string.cancel, null)
            .show()
    }

    private fun toggleBookmark() {
        val tab = current ?: return
        val url = tab.webView.url ?: tab.url
        if (url.isBlank()) {
            return
        }
        val saved = bookmarks.toggle(tab.webView.title.orEmpty().ifBlank { tab.title }, url)
        binding.bookmarkButton.text = if (saved) "★" else "☆"
        Toast.makeText(
            this,
            getString(if (saved) R.string.bookmark_saved else R.string.bookmark_removed),
            Toast.LENGTH_SHORT,
        ).show()
    }

    private fun showBookmarks() {
        val items = bookmarks.all()
        if (items.isEmpty()) {
            Toast.makeText(this, R.string.no_bookmarks, Toast.LENGTH_SHORT).show()
            return
        }
        val labels = items.map { "${it.title}\n${it.url}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.bookmarks))
            .setItems(labels) { _, which -> go(items[which].url) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun goBack() {
        current?.webView?.let { if (it.canGoBack()) it.goBack() }
    }

    private fun go(input: String) {
        val text = input.trim()
        if (text.isEmpty()) {
            return
        }
        val url = when {
            text.startsWith("http://") || text.startsWith("https://") -> text
            text.contains('.') && !text.contains(' ') -> "https://$text"
            else -> getString(R.string.search_url, Uri.encode(text))
        }
        current?.load(url)
        binding.addressBar.setText(url)
    }

    private companion object {
        const val HOME = "https://duckduckgo.com/"
    }
}
