package com.capx.govjob.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class Org(
    val id: Int,
    val name: String,
    val shortName: String,
    val logo: String,
    val website: String,
    val jobCount: Int
)

data class Job(
    val id: Int,
    val title: String,
    val titleBn: String,
    val jobId: String,
    val orgName: String,
    val orgShort: String,
    val logo: String,
    val applicationSite: String,
    val vacancy: String,
    val publishedDate: String,
    val deadlineDate: String,
    val viewCount: Int
) {
    val deadline: Long get() = Dates.parse(deadlineDate)
}

data class PdfLink(val label: String, val url: String)

object Dates {
    private val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
    private val isoShort = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
    private val dateOnly = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }

    fun parse(value: String?): Long {
        if (value.isNullOrBlank()) return 0
        return runCatching { iso.parse(value)?.time }.getOrNull()
            ?: runCatching { isoShort.parse(value)?.time }.getOrNull()
            ?: runCatching { dateOnly.parse(value)?.time }.getOrNull()
            ?: 0L
    }

    fun short(value: String?): String {
        val t = parse(value)
        if (t <= 0L) return "-"
        return SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(t))
    }
}

fun JSONObject.str(key: String): String {
    val v = optString(key, "")
    return if (v == "null") "" else v
}

fun orgFrom(o: JSONObject): Org = Org(
    id = o.optInt("id"),
    name = o.str("name"),
    shortName = o.str("short_name").ifBlank { o.str("name") },
    logo = o.str("logo"),
    website = o.str("website"),
    jobCount = o.optJSONArray("govt_jobs")?.length() ?: 0
)

fun jobFrom(o: JSONObject): Job {
    val org = o.optJSONObject("job_utilities_govtorganization") ?: JSONObject()
    return Job(
        id = o.optInt("id"),
        title = o.str("job_title"),
        titleBn = o.str("job_title_bn"),
        jobId = o.str("job_id"),
        orgName = org.str("name"),
        orgShort = org.str("short_name").ifBlank { org.str("name") },
        logo = org.str("logo"),
        applicationSite = o.str("application_site"),
        vacancy = o.str("vacancy"),
        publishedDate = o.str("published_date"),
        deadlineDate = o.str("deadline_date"),
        viewCount = o.optInt("view_count")
    )
}

/** Recursively finds the first non-blank string value under any of [keys]. */
fun findString(node: Any?, keys: Set<String>): String? = when (node) {
    is JSONObject -> {
        keys.firstNotNullOfOrNull { k ->
            node.optString(k, "").takeIf { it.isNotBlank() && it != "null" }
        } ?: node.keys().asSequence().mapNotNull { k -> findString(node.opt(k), keys) }.firstOrNull()
    }
    is org.json.JSONArray -> (0 until node.length()).asSequence()
        .mapNotNull { findString(node.opt(it), keys) }.firstOrNull()
    else -> null
}

/** Extracts every PDF upload field (advertisement, admit card, result, notice) from a detail JSON. */
fun pdfLinksFrom(root: JSONObject): List<PdfLink> {
    val out = mutableListOf<PdfLink>()
    fun walk(node: Any?, key: String) {
        when (node) {
            is JSONObject -> node.keys().forEach { k -> walk(node.opt(k), k) }
            is JSONArray -> (0 until node.length()).forEach { walk(node.opt(it), key) }
            is String -> {
                val v = node.trim()
                if (v.isEmpty() || v == "null") return
                if (!(v.endsWith(".pdf", true) || v.contains(".pdf?"))) return
                val label = when {
                    key.contains("advert", true) -> "ADVERTISEMENT"
                    key.contains("admit", true) -> "ADMIT CARD"
                    key.contains("result", true) -> "RESULT"
                    key.contains("notice", true) -> "NOTICE"
                    else -> return
                }
                val url = if (v.startsWith("http")) v else "${ApiClient.MEDIA}/$v"
                out += PdfLink(label, url)
            }
        }
    }
    walk(root, "")
    return out.distinctBy { it.url }
}

fun stripHtml(html: String): String = html
    .replace(Regex("<[^>]*>"), " ")
    .replace(Regex("\\s+"), " ")
    .trim()
