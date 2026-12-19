package org.eyesearch.eyebrowse.home.menu.settings.sync

import android.content.Context
import org.eyesearch.eyebrowse.home.bookmarks.BookmarksRepository
import org.eyesearch.eyebrowse.profile.auth.AuthSessionStore
import org.eyesearch.eyebrowse.profile.auth.HttpIndoAccountClient
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Bookmarks travelling between this phone and the Indo Account.
 *
 * The phone's list is the truth: what is here is sent, what comes back is added. Nothing is deleted
 * by a sync, because a sync that can delete is a sync that can lose a person's pages.
 */
class SyncRepository(private val context: Context) {

    private val bookmarks = BookmarksRepository(context)
    private val history = org.eyesearch.eyebrowse.home.menu.history.HistoryRepository(context)
    private val session = AuthSessionStore(context)

    data class Report(val sent: Int, val received: Int, val note: String)

    fun syncBookmarks(): Report {
        val token = session.token ?: return Report(0, 0, "Not signed in")
        val mine = bookmarks.all()
        val payload = JSONArray()
        mine.forEach { payload.put(JSONObject().put("title", it.title).put("url", it.url)) }

        val (code, body) = request(
            path = "/api/v1/app/sync/bookmarks",
            method = "POST",
            token = token,
            body = JSONObject().put("bookmarks", payload).toString(),
        )
        if (code !in 200..299) {
            return Report(0, 0, if (code == 401) "Session ended" else "The service answered $code")
        }

        val received = runCatching {
            JSONObject(body).optJSONArray("bookmarks") ?: JSONArray()
        }.getOrDefault(JSONArray())

        var added = 0
        for (index in 0 until received.length()) {
            val item = received.getJSONObject(index)
            val url = item.optString("url")
            if (url.isNotBlank() && !bookmarks.isBookmarked(url)) {
                bookmarks.toggle(item.optString("title"), url)
                added += 1
            }
        }
        return Report(mine.size, added, "Synced")
    }

    /** The visits, sent the same way. Additions only, for the same reason. */
    fun syncHistory(): Report {
        val token = session.token ?: return Report(0, 0, "Not signed in")
        val mine = history.all()
        val payload = JSONArray()
        mine.forEach { payload.put(JSONObject().put("title", it.title).put("url", it.url).put("at", it.at)) }

        val (code, body) = request(
            path = "/api/v1/app/sync/history",
            method = "POST",
            token = token,
            body = JSONObject().put("visits", payload).toString(),
        )
        if (code !in 200..299) {
            return Report(0, 0, if (code == 401) "Session ended" else "The service answered $code")
        }

        val received = runCatching {
            JSONObject(body).optJSONArray("visits") ?: JSONArray()
        }.getOrDefault(JSONArray())

        var added = 0
        for (index in 0 until received.length()) {
            val item = received.getJSONObject(index)
            val url = item.optString("url")
            if (url.isNotBlank()) {
                history.record(item.optString("title"), url)
                added += 1
            }
        }
        return Report(mine.size, added, "History synced")
    }

    private fun request(path: String, method: String, token: String, body: String): Pair<Int, String> {
        val connection = URL(HttpIndoAccountClient.BASE_URL + path).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = method
            connection.doOutput = true
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.outputStream.use { it.write(body.toByteArray()) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            code to stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        } finally {
            connection.disconnect()
        }
    }
}
