package com.capx.govjob.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Bookmarked jobs, stored locally as JSON. A bookmark is removed automatically
 * once the job's deadline has passed.
 */
class Bookmarks(context: Context) {
    private val file = File(context.filesDir, "bookmarks.json")

    @Synchronized
    fun all(): List<Job> {
        if (!file.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let(::jobFromStored) }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    private fun save(list: List<Job>) {
        val arr = JSONArray()
        list.forEach { arr.put(storedJson(it)) }
        file.writeText(arr.toString())
    }

    @Synchronized
    fun isBookmarked(jobId: Int): Boolean = all().any { it.id == jobId }

    /** Adds or removes [job]; returns true when it is now bookmarked. */
    @Synchronized
    fun toggle(job: Job): Boolean {
        val list = all()
        return if (list.any { it.id == job.id }) {
            save(list.filter { it.id != job.id })
            false
        } else {
            save(list.filter { it.id != job.id } + job)
            true
        }
    }

    @Synchronized
    fun remove(jobId: Int) {
        save(all().filter { it.id != jobId })
    }

    /** Drops bookmarks whose job deadline has passed. */
    @Synchronized
    fun evictExpired() {
        val now = System.currentTimeMillis()
        val list = all()
        val keep = list.filter { it.deadline == 0L || it.deadline > now }
        if (keep.size != list.size) save(keep)
    }

    private fun storedJson(job: Job): JSONObject = JSONObject()
        .put("id", job.id)
        .put("title", job.title)
        .put("titleBn", job.titleBn)
        .put("jobId", job.jobId)
        .put("orgName", job.orgName)
        .put("orgShort", job.orgShort)
        .put("logo", job.logo)
        .put("applicationSite", job.applicationSite)
        .put("vacancy", job.vacancy)
        .put("publishedDate", job.publishedDate)
        .put("deadlineDate", job.deadlineDate)
        .put("viewCount", job.viewCount)

    private fun jobFromStored(o: JSONObject): Job = Job(
        id = o.optInt("id"),
        title = o.optString("title"),
        titleBn = o.optString("titleBn"),
        jobId = o.optString("jobId"),
        orgName = o.optString("orgName"),
        orgShort = o.optString("orgShort"),
        logo = o.optString("logo"),
        applicationSite = o.optString("applicationSite"),
        vacancy = o.optString("vacancy"),
        publishedDate = o.optString("publishedDate"),
        deadlineDate = o.optString("deadlineDate"),
        viewCount = o.optInt("viewCount")
    )
}
