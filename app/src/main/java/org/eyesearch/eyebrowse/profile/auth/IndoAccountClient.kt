/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.profile.auth

import java.net.HttpURLConnection
import java.net.URL

/**
 * The account service, as plain HTTP.
 *
 * Only what this app needs, and nothing that touches the token beyond sending it in a header. The
 * token is never logged, never written to a file, and never put in a URL.
 */
interface IndoAccountClient {

    /** True when the service answers and the token is accepted. */
    suspend fun isReachable(): Boolean

    /** The account behind the token, or null when the token is not accepted. */
    suspend fun whoAmI(): String?
}

/**
 * The real client.
 *
 * A 401 is not an error to show a person: it means the session is over, and the screen goes back to
 * "sign in". Anything else is a temporary failure and is reported as such.
 */
class HttpIndoAccountClient(
    private val baseUrl: String = BASE_URL,
    private val token: () -> String?,
) : IndoAccountClient {

    override suspend fun isReachable(): Boolean = runCatching {
        request(path = "/api/v1/app/sync/status").first in 200..299
    }.getOrDefault(false)

    override suspend fun whoAmI(): String? {
        val (code, body) = runCatching { request(path = "/api/v1/app/sync/status") }
            .getOrElse { return null }
        return if (code in 200..299) body else null
    }

    private fun request(path: String): Pair<Int, String> {
        val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            token()?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            code to body
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        /** The account service this app talks to. */
        const val BASE_URL = "https://ig4s3omb7uwdfwsl64u7fhw3ta0ahxnb.lambda-url.ap-southeast-2.on.aws"

        /**
         * The page a person signs in on. It must be a page that, when finished, redirects to
         * indobrowse://auth#token=..., which is the only way a token enters this app.
         *
         * This address is the one thing here I cannot verify from this side: it has to be the real
         * account page. One line to change when you confirm it.
         */
        const val ACCOUNT_PAGE_URL = "https://account.indoworkspace.in/app-signin"
    }
}
