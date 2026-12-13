package com.capx.govjob.data

import android.content.Context
import org.json.JSONObject
import java.io.File

/**
 * Caches job detail JSON ("the job page") on disk.
 * An entry is kept while the job has not expired AND it is younger than the retention window -
 * the same policy as [PdfCache].
 */
class JobPageCache(context: Context) {
    private val dir = File(context.filesDir, "job_pages").apply { mkdirs() }

    private fun file(jobId: Int) = File(dir, "job_$jobId.json")

    /** Returns the cached page if it exists and the job has not expired, else null. */
    @Synchronized
    fun read(jobId: Int): JSONObject? {
        val f = file(jobId)
        if (!f.exists()) return null
        return runCatching {
            val wrapper = JSONObject(f.readText())
            val deadline = wrapper.optLong("deadline")
            if (deadline > 0 && System.currentTimeMillis() > deadline) {
                f.delete()
                null
            } else {
                wrapper.optJSONObject("data")
            }
        }.getOrNull()
    }

    @Synchronized
    fun save(jobId: Int, deadline: Long, data: JSONObject) {
        runCatching {
            file(jobId).writeText(
                JSONObject()
                    .put("savedAt", System.currentTimeMillis())
                    .put("deadline", deadline)
                    .put("data", data)
                    .toString()
            )
        }
    }

    @Synchronized
    fun evict(retentionDays: Int) {
        val now = System.currentTimeMillis()
        val cutoff = now - retentionDays * 86_400_000L
        dir.listFiles()?.forEach { f ->
            runCatching {
                val wrapper = JSONObject(f.readText())
                if ((wrapper.optLong("deadline").let { it > 0 && now > it }) || wrapper.optLong("savedAt") < cutoff) {
                    f.delete()
                }
            }.onFailure { f.delete() }
        }
    }

    fun count(): Int = dir.listFiles()?.count { it.name.endsWith(".json") } ?: 0

    @Synchronized
    fun clear() {
        dir.listFiles()?.forEach { it.delete() }
        dir.mkdirs()
    }
}
