package com.capx.govjob.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.capx.govjob.data.AllJobsApi
import com.capx.govjob.data.Dates
import com.capx.govjob.data.Job
import com.capx.govjob.ui.NeoButton
import com.capx.govjob.ui.NeoCard
import com.capx.govjob.ui.NeoTag
import com.capx.govjob.ui.theme.NeoCyan
import com.capx.govjob.ui.theme.NeoPink
import com.capx.govjob.ui.theme.NeoYellow

@Composable
fun AdmitCardsScreen(onOpenJob: (Job) -> Unit) {
    var jobs by remember { mutableStateOf<List<Job>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableStateOf(0) }

    LaunchedEffect(reload) {
        loading = true
        error = null
        try {
            jobs = AllJobsApi.admitCards()
        } catch (e: Exception) {
            error = e.message
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(Modifier.padding(top = 12.dp, bottom = 8.dp)) {
            Text("ADMIT CARDS", fontWeight = FontWeight.Black, fontSize = 18.sp, modifier = Modifier.weight(1f))
            NeoTag("${jobs.size}", NeoYellow)
        }
        when {
            loading -> Text("LOADING...", fontWeight = FontWeight.Black)
            error != null -> NeoCard(color = NeoPink) {
                Text("ERROR", fontWeight = FontWeight.Black)
                Text(error ?: "", fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                NeoButton("Retry", color = NeoCyan) { reload++ }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(jobs, key = { it.id }) { job ->
                NeoCard(onClick = { onOpenJob(job) }) {
                    Text(job.title.ifBlank { job.titleBn }, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    if (job.titleBn.isNotBlank()) Text(job.titleBn, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Row {
                        NeoTag(job.jobId.ifBlank { "#${job.id}" }, NeoCyan)
                        Spacer(Modifier.height(0.dp))
                        Text(
                            "  ${job.orgName}",
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    Text("DEADLINE ${Dates.short(job.deadlineDate)}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (!loading && jobs.isEmpty() && error == null) {
                item {
                    NeoCard {
                        Text("NO ADMIT CARDS PUBLISHED YET", fontWeight = FontWeight.Black, fontSize = 13.sp)
                        Text("Check back later.", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
