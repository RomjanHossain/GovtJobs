package com.capx.govjob.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class ApiException(val statusCode: Int, message: String) : Exception(message)

/**
 * Tiny HTTP client on top of HttpURLConnection - no third-party networking library,
 * so the APK stays minimal.
 */
object ApiClient {
    const val BASE = "https://alljobs.teletalk.com.bd/api/v1"
    const val MEDIA = "https://alljobs.teletalk.com.bd/media"

    suspend fun get(path: String, token: String? = null): JSONObject = withContext(Dispatchers.IO) {
        request("GET", path, null, token)
    }

    suspend fun post(path: String, body: JSONObject): JSONObject = withContext(Dispatchers.IO) {
        request("POST", path, body.toString(), null)
    }

    private fun request(method: String, path: String, body: String?, token: String?): JSONObject {
        val conn = (URL(BASE + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 20_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
            if (!token.isNullOrBlank()) setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
        try {
            if (body != null) conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = runCatching { JSONObject(text) }
                .getOrElse { JSONObject().put("statusCode", code).put("message", "HTTP $code") }
            val message = json.optJSONObject("message")?.optString("en").orEmpty()
                .ifBlank { json.optString("message").ifBlank { "HTTP $code" } }
            if (code !in 200..299 || json.optString("status") == "error") {
                throw ApiException(code, message)
            }
            return json
        } finally {
            conn.disconnect()
        }
    }

    /** Streams a media file (PDF, image) to [dest], reporting 0-100 progress (-1 if unknown). */
    suspend fun download(url: String, dest: File, onProgress: ((Int) -> Unit)? = null): File =
        withContext(Dispatchers.IO) {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 60_000
            }
            try {
                if (conn.responseCode !in 200..299) throw ApiException(conn.responseCode, "Download failed")
                val total = conn.contentLengthLong
                dest.parentFile?.mkdirs()
                conn.inputStream.use { input ->
                    dest.outputStream().use { out ->
                        val buffer = ByteArray(16 * 1024)
                        var read = 0L
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            out.write(buffer, 0, n)
                            read += n
                            onProgress?.invoke(if (total > 0) ((read * 100) / total).toInt() else -1)
                        }
                    }
                }
                dest
            } finally {
                conn.disconnect()
            }
        }
}
