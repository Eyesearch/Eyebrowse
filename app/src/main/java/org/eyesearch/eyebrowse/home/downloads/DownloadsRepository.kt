/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home.downloads

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import org.eyesearch.eyebrowse.core.storage.DownloadsStore

/**
 * Who owns downloads: this.
 *
 * The phone's own download manager does the work, because it survives the app being closed and it
 * puts the file where the person can find it. We only remember what was asked for.
 */
class DownloadsRepository(context: Context) {

    private val app = context.applicationContext
    private val store = DownloadsStore(app)

    fun all(): List<DownloadsStore.Item> = store.all()

    /** Starts a download and remembers it. Returns false when the phone refused it. */
    fun start(url: String, name: String): Boolean {
        if (url.isBlank()) {
            return false
        }
        val wanted = name.ifBlank { url.substringAfterLast('/').ifBlank { "download" } }
        // two files with the same name made the second download fail silently in DownloadManager
        val safeName = uniqueName(wanted)
        return runCatching {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(safeName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
            }
            val manager = app.getSystemService(DownloadManager::class.java)
            val id = manager.enqueue(request)
            store.add(
                DownloadsStore.Item(
                    name = safeName,
                    url = url,
                    path = "downloads/$safeName",
                    at = System.currentTimeMillis(),
                ),
            )
            id != -1L
        }.getOrDefault(false)
    }

    /**
     * A name the phone does not already have.
     *
     * DownloadManager refuses a destination that exists, and the person sees nothing happen. Two
     * files called invoice.pdf is normal, so the second becomes invoice (1).pdf.
     */
    private fun uniqueName(wanted: String): String {
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        var candidate = wanted
        var count = 1
        while (java.io.File(dir, candidate).exists()) {
            val dot = wanted.lastIndexOf('.')
            candidate = if (dot > 0) {
                wanted.substring(0, dot) + " (" + count + ")" + wanted.substring(dot)
            } else {
                wanted + " (" + count + ")"
            }
            count += 1
        }
        return candidate
    }
}
