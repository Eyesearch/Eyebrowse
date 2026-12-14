/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.eyesearch.eyebrowse.home

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * The tiles on the home screen.
 *
 * A short list on the phone, with our own defaults, because an empty home screen is a bad first
 * impression and a borrowed one is worse.
 */
class PinnedAppsRepository(context: Context) {

    private val prefs = context.getSharedPreferences("pinned", Context.MODE_PRIVATE)

    fun all(): List<PinnedApp> {
        val raw = prefs.getString(KEY, null) ?: return DEFAULTS
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map {
                val item = array.getJSONObject(it)
                PinnedApp(item.optString("name"), item.optString("url"), item.optString("icon").ifBlank { null })
            }
        }.getOrDefault(DEFAULTS)
    }

    fun remove(url: String) = save(all().filterNot { it.url == url })

    fun add(app: PinnedApp) {
        val items = all().toMutableList()
        if (items.none { it.url == app.url }) {
            items.add(app)
        }
        save(items)
    }

    private fun save(items: List<PinnedApp>) {
        val array = JSONArray()
        items.forEach {
            array.put(JSONObject().put("name", it.name).put("url", it.url).put("icon", it.icon.orEmpty()))
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private companion object {
        const val KEY = "list"

        val DEFAULTS = listOf(
            PinnedApp("Indo Workspace", "https://indoworkspace.in", "ic_indo_workspace"),
            PinnedApp("Sankalp", "https://sankalp.app", "ic_sankalp"),
            PinnedApp("Zoho", "https://www.zoho.com", "ic_zoho"),
            PinnedApp("IRCTC", "https://www.irctc.co.in", "ic_irctc"),
            PinnedApp("DigiLocker", "https://www.digilocker.gov.in", "ic_digilocker"),
            PinnedApp("Passport Seva", "https://www.passportindia.gov.in", "ic_passport_seva"),
        )
    }
}
