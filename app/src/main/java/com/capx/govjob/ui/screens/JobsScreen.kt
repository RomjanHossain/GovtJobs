package com.capx.govjob.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.capx.govjob.data.AllJobsApi
import com.capx.govjob.data.Job
import com.capx.govjob.data.Org
import com.capx.govjob.data.Dates
import com.capx.govjob.ui.NeoButton
import com.capx.govjob.ui.NeoCard
import com.capx.govjob.ui.NeoTag
import com.capx.govjob.ui.theme.NeoCyan
import com.capx.govjob.ui.theme.NeoGreen
import com.capx.govjob.ui.theme.NeoInk
import com.capx.govjob.ui.theme.NeoMuted
import com.capx.govjob.ui.theme.NeoPink
import com.capx.govjob.ui.theme.NeoYellow

@Composable
fun JobsScreen(
    selectedOrg: Org?,
    onSelectOrg: (Org?) -> Unit,
    onOpenJob: (Job) -> Unit
) {
    var orgs by remember { mutableStateOf<List<Org>>(emptyList()) }
    var jobs by remember { mutableStateOf<List<Job>>(emptyList()) }
    var notices by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        loading = true
        try {
            orgs = AllJobsApi.orgList()
            notices = runCatching { AllJobsApi.urgentNotices() }.getOrDefault(emptyList())
        } catch (e: Exception) {
            error = e.message
        } finally {
            loading = false
        }
    }

    LaunchedEffect(selectedOrg) {
        val org = selectedOrg ?: return@LaunchedEffect
        loading = true
        error = null
        jobs = emptyList()
        try {
            jobs = AllJobsApi.jobsByOrg(org.id)
        } catch (e: Exception) {
            error = e.message
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        if (notices.isNotEmpty()) {
            NeoCard(color = NeoPink, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                Text("URGENT", fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
                notices.take(3).forEach {
                    Text(it, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, end = 5.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedOrg != null) {
                NeoButton("Back", color = NeoCyan) { onSelectOrg(null) }
                Spacer(Modifier.width(8.dp))
            }
            Text(
                (selectedOrg?.shortName ?: "Govt organizations").uppercase(),
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            NeoTag("${if (selectedOrg == null) orgs.size else jobs.size}", NeoYellow)
        }

        when {
            loading -> Text("LOADING...", fontWeight = FontWeight.Black, modifier = Modifier.padding(12.dp))
            error != null -> {
                NeoCard(color = NeoPink) {
                    Text("ERROR", fontWeight = FontWeight.Black)
                    Text(error ?: "", fontSize = 13.sp)
                }
            }
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedOrg == null) {
                items(orgs, key = { it.id }) { org ->
                    NeoCard(onClick = { onSelectOrg(org) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .background(NeoYellow)
                                    .border(2.dp, NeoInk)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    org.shortName.trim().take(3).uppercase(),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(org.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, maxLines = 2)
                                if (!org.website.isNullOrBlank()) {
                                    Text(org.website, fontSize = 11.sp, color = NeoMuted, maxLines = 1)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            NeoTag("${org.jobCount} JOBS", NeoGreen)
                        }
                    }
                }
            } else {
                items(jobs, key = { it.id }) { job ->
                    NeoCard(onClick = { onOpenJob(job) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(job.title.ifBlank { job.titleBn }, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                if (job.titleBn.isNotBlank()) {
                                    Text(job.titleBn, fontSize = 13.sp)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("DEADLINE ${Dates.short(job.deadlineDate)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                NeoTag(job.jobId.ifBlank { "#${job.id}" }, NeoCyan)
                                Spacer(Modifier.height(4.dp))
                                Text("${job.viewCount} views", fontSize = 10.sp, color = NeoMuted)
                            }
                        }
                    }
                }
                if (!loading && jobs.isEmpty() && error == null) {
                    item {
                        NeoCard {
                            Text("NO OPEN JOBS FOR THIS ORGANIZATION", fontWeight = FontWeight.Black, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
