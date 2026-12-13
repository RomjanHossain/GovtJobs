package com.capx.govjob.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class CachedPdf(
    val key: String,
    val url: String,
    val title: String,
    val jobId: String,
    val downloadedAt: Long,
    val deadline: Long
)

/**
 * PDF cache. An entry is kept while the job has not expired AND it is younger than the
 * retention window (1/2/3 months). Everything else is deleted on the next eviction pass.
 */
class PdfCache(context: Context) {
    private val dir = File(context.filesDir, "pdf_cache").apply { mkdirs() }
    private val indexFile = File(dir, "index.json")

    @Synchronized
    fun entries(): List<CachedPdf> {
        if (!indexFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(indexFile.readText())
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val e = CachedPdf(
                    key = o.optString("key"),
                    url = o.optString("url"),
                    title = o.optString("title"),
                    jobId = o.optString("jobId"),
                    downloadedAt = o.optLong("downloadedAt"),
                    deadline = o.optLong("deadline")
                )
                e.takeIf { e.key.isNotBlank() && file(e).exists() }
            }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    private fun save(list: List<CachedPdf>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject()
                    .put("key", e.key)
                    .put("url", e.url)
                    .put("title", e.title)
                    .put("jobId", e.jobId)
                    .put("downloadedAt", e.downloadedAt)
                    .put("deadline", e.deadline)
            )
        }
        indexFile.writeText(arr.toString())
    }

    fun file(entry: CachedPdf): File = File(dir, entry.key + ".pdf")

    /** URL without query/fragment/trailing slash - identifies the same PDF resource. */
    private fun canonical(url: String): String =
        url.trim().substringBefore('#').substringBefore('?').trimEnd('/')

    fun isCached(url: String): Boolean = find(url) != null

    /**
     * Looks up a cached PDF by URL first, then by file name - the same document can be
     * linked from several job posts (possibly with slightly different URLs), and must
     * be reused instead of downloaded again.
     */
    fun find(url: String): CachedPdf? {
        val target = canonical(url)
        val list = entries()
        list.firstOrNull { canonical(it.url) == target }?.let { return it }
        val name = target.substringAfterLast('/')
        if (name.contains(".pdf", true)) {
            list.firstOrNull { canonical(it.url).substringAfterLast('/') == name }?.let { return it }
        }
        return null
    }

    /** Deletes entries whose job expired or which are older than [retentionDays]. */
    @Synchronized
    fun evict(retentionDays: Int) {
        val now = System.currentTimeMillis()
        val cutoff = now - retentionDays * 86_400_000L
        val keep = entries().filter { e ->
            val expired = (e.deadline > 0 && now > e.deadline) || e.downloadedAt < cutoff
            if (expired) file(e).delete()
            !expired
        }
        save(keep)
    }

    suspend fun get(
        url: String,
        title: String,
        jobId: String,
        deadline: Long,
        onProgress: ((Int) -> Unit)? = null
    ): CachedPdf {
        find(url)?.let { return it }
        val key = Integer.toHexString(url.hashCode())
        val dest = File(dir, "$key.pdf")
        // File already on disk (e.g. index lost) - register it instead of downloading again.
        if (dest.exists() && dest.length() > 0) {
            val entry = CachedPdf(key, url, title, jobId, System.currentTimeMillis(), deadline)
            synchronized(this) {
                save(entries().filter { it.key != key } + entry)
            }
            return entry
        }
        ApiClient.download(url, dest, onProgress)
        val entry = CachedPdf(key, url, title, jobId, System.currentTimeMillis(), deadline)
        synchronized(this) {
            save(entries().filter { it.key != key } + entry)
        }
        return entry
    }

    @Synchronized
    fun remove(entry: CachedPdf) {
        file(entry).delete()
        save(entries().filter { it.key != entry.key })
    }

    @Synchronized
    fun clear() {
        dir.listFiles()?.forEach { it.delete() }
        dir.mkdirs()
    }
}
