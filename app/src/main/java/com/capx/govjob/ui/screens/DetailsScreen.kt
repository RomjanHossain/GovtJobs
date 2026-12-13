package com.capx.govjob.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.capx.govjob.data.AllJobsApi
import com.capx.govjob.data.Bookmarks
import com.capx.govjob.data.CachedPdf
import com.capx.govjob.data.Dates
import com.capx.govjob.data.Job
import com.capx.govjob.data.JobPageCache
import com.capx.govjob.data.PdfCache
import com.capx.govjob.data.PdfLink
import com.capx.govjob.data.findString
import com.capx.govjob.data.pdfLinksFrom
import com.capx.govjob.data.stripHtml
import com.capx.govjob.ui.NeoButton
import com.capx.govjob.ui.NeoCard
import com.capx.govjob.ui.NeoTag
import com.capx.govjob.ui.theme.NeoCyan
import com.capx.govjob.ui.theme.NeoGreen
import com.capx.govjob.ui.theme.NeoMuted
import com.capx.govjob.ui.theme.NeoPink
import com.capx.govjob.ui.theme.NeoYellow
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun DetailsScreen(
    job: Job,
    pageCache: JobPageCache,
    pdfCache: PdfCache,
    bookmarks: Bookmarks,
    onOpenPdf: (CachedPdf) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var details by remember { mutableStateOf<JSONObject?>(null) }
    var fromCache by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var busyUrl by remember { mutableStateOf<String?>(null) }
    var downloadProgress by remember { mutableStateOf(-1) }
    var saved by remember(job.id) { mutableStateOf(bookmarks.isBookmarked(job.id)) }
    var reload by remember { mutableStateOf(0) }

    LaunchedEffect(job.id, reload) {
        val cached = pageCache.read(job.id)
        if (cached != null && reload == 0) {
            details = cached
            fromCache = true
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            val fresh = AllJobsApi.publicDetails(job.id)
            details = fresh
            fromCache = false
            val deadline = Dates.parse(findString(fresh, setOf("deadline_date"))).takeIf { it > 0 } ?: job.deadline
            pageCache.save(job.id, deadline, fresh)
        } catch (e: Exception) {
            error = e.message
            if (cached == null) details = null
        } finally {
            loading = false
        }
    }

    val detailObj = details?.optJSONObject("details") ?: details
    val pdfs: List<PdfLink> = detailObj?.let { pdfLinksFrom(it) } ?: emptyList()
    val htmlTexts = detailObj?.let {
        listOfNotNull(
            findString(it, setOf("admit_card_text"))?.let(::stripHtml)?.takeIf { t -> t.isNotBlank() },
            findString(it, setOf("notice_text"))?.let(::stripHtml)?.takeIf { t -> t.isNotBlank() }
        )
    } ?: emptyList()
    val orgDetails = detailObj?.optJSONObject("job_utilities_govtorganization")
        ?.optString("details")?.takeIf { it.isNotBlank() }
    val downloadUrls = detailObj?.let {
        listOfNotNull(
            findString(it, setOf("download_url"))?.let { u -> "DOWNLOAD" to u },
            findString(it, setOf("notice_download_url"))?.let { u -> "NOTICE DOWNLOAD" to u }
        )
    } ?: emptyList()
    val advertisementNo = detailObj?.let { findString(it, setOf("advertisement_no")) }
    val packages = detailObj?.optJSONArray("package_wise_govt_jobs")

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NeoCard(color = NeoYellow) {
                Text(job.title.ifBlank { job.titleBn }, fontWeight = FontWeight.Black, fontSize = 18.sp)
                if (job.titleBn.isNotBlank()) Text(job.titleBn, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Row {
                    NeoTag(job.jobId.ifBlank { "#${job.id}" }, NeoCyan)
                    Spacer(Modifier.width(6.dp))
                    NeoTag(job.orgShort.ifBlank { "GOVT" }, NeoGreen)
                    if (fromCache) {
                        Spacer(Modifier.width(6.dp))
                        NeoTag("CACHED", NeoPink)
                    }
                }
            }
        }

        item {
            NeoCard {
                InfoRow("ORGANIZATION", job.orgName)
                InfoRow("VACANCY", job.vacancy.ifBlank { "-" })
                InfoRow("PUBLISHED", Dates.short(job.publishedDate))
                InfoRow("DEADLINE", Dates.short(job.deadlineDate))
                InfoRow("VIEWS", job.viewCount.toString())
                if (advertisementNo != null) InfoRow("ADV NO", advertisementNo)
            }
        }

        item {
            Row {
                if (job.applicationSite.isNotBlank()) {
                    NeoButton("Apply online", color = NeoGreen) {
                        runCatching { uriHandler.openUri(job.applicationSite) }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                NeoButton(if (saved) "Saved" else "Save", color = if (saved) NeoGreen else NeoYellow) {
                    saved = bookmarks.toggle(job)
                }
                Spacer(Modifier.width(8.dp))
                NeoButton(if (loading) "Loading..." else "Refresh", color = NeoCyan, enabled = !loading) {
                    reload++
                }
            }
        }

        if (loading || error != null) {
            item {
                when {
                    loading -> Text("LOADING DETAILS...", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    error != null -> NeoCard(color = NeoPink) {
                        Text("DETAILS ERROR", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Text(error ?: "", fontSize = 12.sp)
                    }
                }
            }
        }

        if (pdfs.isNotEmpty()) {
            item { Text("DOCUMENTS", fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 1.sp) }
            items(pdfs, key = { it.url }) { pdf ->
                NeoCard {
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(pdf.label, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Text(
                                if (pdfCache.isCached(pdf.url)) "CACHED LOCALLY" else "NOT DOWNLOADED",
                                fontSize = 10.sp,
                                color = NeoMuted,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        NeoButton(
                            if (busyUrl == pdf.url) "..." else "Open",
                            color = NeoYellow,
                            enabled = busyUrl == null
                        ) {
                            busyUrl = pdf.url
                            downloadProgress = -1
                            scope.launch {
                                try {
                                    val entry = pdfCache.get(
                                        pdf.url,
                                        "${job.title} - ${pdf.label}",
                                        job.id.toString(),
                                        job.deadline
                                    ) { percent -> downloadProgress = percent }
                                    onOpenPdf(entry)
                                } catch (e: Exception) {
                                    error = e.message
                                } finally {
                                    busyUrl = null
                                }
                            }
                        }
                    }
                }
            }
        }

        if (busyUrl != null) {
            item {
                NeoCard(color = NeoCyan) {
                    Text("DOWNLOADING PDF...", fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (downloadProgress >= 0) "$downloadProgress%" else "Please wait",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                }
            }
        }

        downloadUrls.forEach { (label, url) ->
            item {
                NeoButton(label, color = NeoCyan) { runCatching { uriHandler.openUri(url) } }
            }
        }

        if (packages != null && packages.length() > 0) {
            item {
                NeoCard(color = NeoCyan) {
                    Text("JOB PACKAGE", fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
                    for (i in 0 until packages.length()) {
                        val p = packages.optJSONObject(i) ?: continue
                        val name = p.optJSONObject("govt_job_package")?.optString("name").orEmpty()
                        Text(
                            "$name · ${Dates.short(p.optString("start_date"))} → ${Dates.short(p.optString("end_date"))}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        htmlTexts.forEach { text ->
            item {
                NeoCard {
                    Text("NOTICE TEXT", fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(text, fontSize = 13.sp)
                }
            }
        }

        if (orgDetails != null) {
            item {
                NeoCard {
                    Text("ABOUT THE ORGANIZATION", fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(orgDetails, fontSize = 12.sp)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(110.dp))
        Text(value, fontSize = 13.sp, modifier = Modifier.weight(1f))
    }
}
