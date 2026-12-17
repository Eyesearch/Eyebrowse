package org.eyesearch.eyebrowse.home.menu.externals

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * The lists this app knows about, read from assets/externals/index.json, and the copy on the phone.
 *
 * A list is fetched once and kept as plain host names, because that is all a browser needs to refuse
 * a request. Nothing here decides anything about the person using it.
 */
class ExternalsRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("externals", Context.MODE_PRIVATE)

    fun all(): List<ExternalRecord> = runCatching {
        val text = context.assets.open("externals/index.json").bufferedReader().use { it.readText() }
        val array = JSONObject(text).getJSONArray("externals")
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            ExternalRecord(
                id = item.getString("id"),
                name = item.getString("name"),
                kind = item.getString("kind"),
                url = item.getString("url"),
                home = item.getString("home"),
                description = item.getString("description"),
            )
        }
    }.getOrDefault(emptyList())

    /** When the list was last fetched, or zero if it never was. */
    fun downloadedAt(id: String): Long = prefs.getLong("at_$id", 0L)

    /** Fetches the list and keeps the hosts it names. Returns how many were kept. */
    fun download(record: ExternalRecord): Int {
        val text = runCatching {
            val connection = URL(record.url).openConnection() as HttpURLConnection
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            try {
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }.getOrNull() ?: return 0

        val hosts = parseHosts(text)
        if (hosts.isEmpty()) {
            return 0
        }
        File(context.filesDir, "externals-${record.id}.txt").writeText(hosts.joinToString("\n"))
        prefs.edit().putLong("at_${record.id}", System.currentTimeMillis()).apply()
        return hosts.size
    }

    /**
     * The hosts to refuse.
     *
     * AdGuard's format is a host per line, with comments after an exclamation mark and the domain
     * rules marked with pipes. This reads the plain and the domain forms and ignores the rest, which
     * is honest: a rule this app cannot read is a rule it does not pretend to enforce.
     */
    private fun parseHosts(text: String): Set<String> = text.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("!") && !it.startsWith("[") }
        .mapNotNull { line ->
            when {
                line.startsWith("||") -> line.removePrefix("||").substringBefore('^').substringBefore('$')
                line.startsWith("0.0.0.0 ") -> line.removePrefix("0.0.0.0 ").trim()
                line.startsWith("127.0.0.1 ") -> line.removePrefix("127.0.0.1 ").trim()
                else -> null
            }
        }
        .filter { it.contains('.') && !it.contains('/') && !it.contains('*') }
        .toSet()

    /** Every host every downloaded list refuses. */
    fun blockedHosts(): Set<String> = runCatching {
        context.filesDir.listFiles { file -> file.name.startsWith("externals-") }
            ?.flatMap { file -> file.readLines() }
            ?.filter { it.isNotBlank() }
            ?.toSet()
            .orEmpty()
    }.getOrDefault(emptySet())
}
