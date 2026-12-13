package com.capx.govjob.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * All Jobs (Teletalk) endpoints used by the app. See docs/ALLJOBS_API.md for the full inventory.
 */
object AllJobsApi {
    suspend fun orgList(): List<Org> {
        val json = ApiClient.get("/govt-jobs/org-list?page=1&limit=100")
        val arr = json.optJSONArray("govtOrgJobs") ?: JSONArray()
        return (0 until arr.length()).map { orgFrom(arr.getJSONObject(it)) }
    }

    suspend fun jobsByOrg(orgId: Int): List<Job> {
        val json = ApiClient.get("/govt-jobs/list?orgId=$orgId&skipLimit=YES")
        val arr = json.optJSONArray("govtJobs") ?: JSONArray()
        return (0 until arr.length()).map { jobFrom(arr.getJSONObject(it)) }
    }

    /** Ids of every open job, used by the new-job watcher. */
    suspend fun openJobIds(): Set<String> {
        val json = ApiClient.get("/govt-jobs/org-list?page=1&limit=100")
        val arr = json.optJSONArray("govtOrgJobs") ?: JSONArray()
        val ids = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            val jobs = arr.optJSONObject(i)?.optJSONArray("govt_jobs") ?: continue
            for (j in 0 until jobs.length()) {
                ids += jobs.optJSONObject(j)?.optInt("id")?.toString() ?: continue
            }
        }
        return ids
    }

    /** Public - no token needed (verified). Returns the whole detail JSON. */
    suspend fun publicDetails(jobId: Int): JSONObject =
        ApiClient.get("/govt-jobs/public-details?id=$jobId")

    suspend fun admitCards(): List<Job> {
        val json = ApiClient.get("/govt-jobs/admit-card-list?page=1&limit=50")
        val arr = json.optJSONArray("govtJobs") ?: JSONArray()
        return (0 until arr.length()).map { jobFrom(arr.getJSONObject(it)) }
    }

    suspend fun urgentNotices(): List<String> {
        val json = ApiClient.get("/notices/urgent-list")
        val arr = json.optJSONArray("notices") ?: JSONArray()
        return (0 until arr.length()).mapNotNull { i ->
            findString(arr.opt(i), setOf("title", "notice_title", "subject", "heading"))
        }
    }
}
