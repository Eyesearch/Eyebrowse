package org.eyesearch.eyebrowse.home.menu.downloads

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import android.webkit.URLUtil
import org.eyesearch.eyebrowse.core.storage.DownloadsStore

/**
 * Who owns downloads: this.
 *
 * Safely handles http/https links, strips query tokens from filenames, preserves extensions,
 * avoids DownloadManager collisions, and opens system Downloads cleanly on Android 10+.
 */
class DownloadsRepository(context: Context) {

    private val app = context.applicationContext
    private val store = DownloadsStore(app)

    fun all(): List<DownloadsStore.Item> = store.all()

    /** Starts a download and remembers it. Returns false when unsupported or refused. */
    fun start(url: String, name: String, mimeType: String? = null): Boolean {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("http://", ignoreCase = true) &&
            !cleanUrl.startsWith("https://", ignoreCase = true)
        ) {
            return false
        }

        val guessed = URLUtil.guessFileName(cleanUrl, null, mimeType)
        val rawWanted = name
            .substringBefore('?')
            .trim()
            .ifBlank { guessed }
            .let { candidate ->
                if (candidate.contains('.')) candidate
                else {
                    val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
                    if (!ext.isNullOrBlank()) "$candidate.$ext" else candidate
                }
            }
        val safeName = uniqueName(rawWanted)

        return runCatching {
            val request = DownloadManager.Request(Uri.parse(cleanUrl)).apply {
                setTitle(safeName)
                setDescription("Downloading via Eyebrowse")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
                if (!mimeType.isNullOrBlank()) {
                    setMimeType(mimeType)
                }
            }
            val manager = app.getSystemService(DownloadManager::class.java)
            val id = manager.enqueue(request)
            if (id != -1L) {
                store.add(
                    DownloadsStore.Item(
                        name = safeName,
                        url = cleanUrl,
                        path = "downloads/$safeName",
                        at = System.currentTimeMillis(),
                    ),
                )
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    fun openSystemDownloads() {
        val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { app.startActivity(intent) }
    }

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
