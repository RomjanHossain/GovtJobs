package com.capx.govjob.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Checks GitHub Releases for a newer build of the app.
 * Failures (offline, rate limit, no release yet) are silent - the app just keeps working.
 */
object Updater {
    private const val OWNER = "RomjanHossain"
    private const val REPO = "GovtJobs"

    data class UpdateInfo(val version: String, val releaseUrl: String, val apkUrl: String?)

    suspend fun check(currentVersion: String?): UpdateInfo? = withContext(Dispatchers.IO) {
        if (currentVersion.isNullOrBlank()) return@withContext null
        runCatching {
            val conn = (URL("https://api.github.com/repos/$OWNER/$REPO/releases/latest")
                .openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "GovJob-Android")
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching null
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val version = json.optString("tag_name").trim().removePrefix("v").removePrefix("V")
                if (version.isBlank() || !isNewer(version, currentVersion)) return@runCatching null
                var apkUrl: String? = null
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url")
                            break
                        }
                    }
                }
                UpdateInfo(version, json.optString("html_url"), apkUrl)
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    /** True when [remote] is strictly newer than [current]; versions are dotted numbers like 1.2.0. */
    fun isNewer(remote: String, current: String): Boolean {
        fun parts(v: String) = v.trim()
            .removePrefix("v").removePrefix("V")
            .substringBefore('-')
            .split('.')
            .map { it.toIntOrNull() ?: 0 }
        val a = parts(remote)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
