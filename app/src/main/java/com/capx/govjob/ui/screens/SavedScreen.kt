package com.capx.govjob.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import com.capx.govjob.data.Bookmarks
import com.capx.govjob.data.Dates
import com.capx.govjob.data.Job
import com.capx.govjob.ui.NeoButton
import com.capx.govjob.ui.NeoCard
import com.capx.govjob.ui.NeoTag
import com.capx.govjob.ui.theme.NeoCyan
import com.capx.govjob.ui.theme.NeoGreen
import com.capx.govjob.ui.theme.NeoMuted
import com.capx.govjob.ui.theme.NeoPink
import com.capx.govjob.ui.theme.NeoYellow

@Composable
fun SavedScreen(bookmarks: Bookmarks, onOpenJob: (Job) -> Unit) {
    var jobs by remember { mutableStateOf<List<Job>>(emptyList()) }

    fun reload() {
        bookmarks.evictExpired()
        jobs = bookmarks.all().sortedBy { it.deadline }
    }

    LaunchedEffect(Unit) { reload() }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(
            Modifier.padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SAVED JOBS", fontWeight = FontWeight.Black, fontSize = 18.sp, modifier = Modifier.weight(1f))
            NeoTag("${jobs.size}", NeoYellow)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(jobs, key = { it.id }) { job ->
                NeoCard(onClick = { onOpenJob(job) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(job.title.ifBlank { job.titleBn }, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            if (job.titleBn.isNotBlank()) Text(job.titleBn, fontSize = 13.sp)
                            Text(job.orgName, fontSize = 11.sp, color = NeoMuted, maxLines = 1)
                            Spacer(Modifier.height(2.dp))
                            Text("DEADLINE ${Dates.short(job.deadlineDate)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(6.dp))
                        NeoButton("Del", color = NeoPink) {
                            bookmarks.remove(job.id)
                            reload()
                        }
                    }
                }
            }
            if (jobs.isEmpty()) {
                item {
                    NeoCard {
                        Text("NO SAVED JOBS", fontWeight = FontWeight.Black, fontSize = 13.sp)
                        Text(
                            "Tap SAVE on a job to bookmark it. Bookmarks vanish when the job deadline passes.",
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        NeoTag("AUTO-CLEANED", NeoGreen)
                    }
                }
            }
        }
    }
}
