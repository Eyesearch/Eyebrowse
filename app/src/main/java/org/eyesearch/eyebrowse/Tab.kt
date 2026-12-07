/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import java.util.UUID

/**
 * One tab: its own page, its own history.
 *
 * Each tab keeps its own WebView so that switching back restores the page exactly as it was left,
 * scroll position and form entries included. Sharing one WebView and reloading the address would
 * look the same in a screenshot and feel wrong in the hand.
 */
class Tab(context: Context) {

    val id: String = UUID.randomUUID().toString()

    var title: String = ""
    var url: String = ""

    @SuppressLint("SetJavaScriptEnabled")
    val webView: WebView = WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        webViewClient = WebViewClient()
    }

    fun load(address: String) {
        url = address
        webView.loadUrl(address)
    }

    fun destroy() {
        webView.stopLoading()
        webView.destroy()
    }
}
