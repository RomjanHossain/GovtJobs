package com.capx.govjob.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.capx.govjob.data.CachedPdf
import com.capx.govjob.data.JobPageCache
import com.capx.govjob.data.JobWatcher
import com.capx.govjob.data.PdfCache
import com.capx.govjob.data.Session
import com.capx.govjob.ui.NeoButton
import com.capx.govjob.ui.NeoCard
import com.capx.govjob.ui.NeoTag
import com.capx.govjob.ui.theme.NeoCyan
import com.capx.govjob.ui.theme.NeoGreen
import com.capx.govjob.ui.theme.NeoMuted
import com.capx.govjob.ui.theme.NeoPink
import com.capx.govjob.ui.theme.NeoYellow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(
    cache: PdfCache,
    pageCache: JobPageCache,
    session: Session,
    versionName: String?,
    onCheckUpdate: () -> Unit,
    onOpen: (CachedPdf) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf(cache.entries()) }
    var pages by remember { mutableStateOf(pageCache.count()) }
    var retention by remember { mutableStateOf(session.retentionDays) }
    var watcherOn by remember { mutableStateOf(session.watcherEnabled) }

    fun refresh() {
        cache.evict(retention)
        pageCache.evict(retention)
        entries = cache.entries()
        pages = pageCache.count()
    }

    fun enableWatcher(on: Boolean) {
        session.watcherEnabled = on
        watcherOn = on
        if (on) {
            JobWatcher.schedule(context)
        } else {
            JobWatcher.cancel(context)
        }
        scope.launch(Dispatchers.IO) { JobWatcher.checkAndNotify(context) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> enableWatcher(granted) }

    fun toggleWatcher() {
        if (watcherOn) {
            enableWatcher(false)
            return
        }
        val needsPermission = Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else enableWatcher(true)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(Modifier.padding(top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("LIBRARY", fontWeight = FontWeight.Black, fontSize = 18.sp, modifier = Modifier.weight(1f))
            NeoTag("${entries.size} PDF · $pages PAGE" + if (pages == 1) "" else "S", NeoYellow)
        }

        NeoCard(color = NeoCyan) {
            Text("KEEP CACHE FOR", fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Row {
                listOf(30, 60, 90).forEach { days ->
                    NeoButton(
                        "${days / 30} month" + (if (days > 30) "s" else ""),
                        color = if (retention == days) NeoYellow else NeoMuted
                    ) {
                        retention = days
                        session.retentionDays = days
                        refresh()
                    }
                    Spacer(Modifier.width(6.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "PDFs and job pages are deleted when their job expires or the retention window passes.",
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        NeoCard(color = if (watcherOn) NeoGreen else NeoYellow) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("NEW JOB ALERTS", fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(
                        if (watcherOn) "Checking every 3 hours - you will be notified of new postings."
                        else "Off - turn on to get a notification when new govt jobs are posted.",
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.width(6.dp))
                NeoButton(if (watcherOn) "On" else "Off", color = if (watcherOn) NeoGreen else NeoPink) {
                    toggleWatcher()
                }
            }
            if (watcherOn) {
                Spacer(Modifier.height(6.dp))
                NeoButton("Check now", color = NeoCyan) {
                    scope.launch(Dispatchers.IO) { JobWatcher.checkAndNotify(context) }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row {
            NeoButton("Clear all", color = NeoPink, enabled = entries.isNotEmpty() || pages > 0) {
                cache.clear()
                pageCache.clear()
                entries = cache.entries()
                pages = 0
            }
        }

        Spacer(Modifier.height(10.dp))

        NeoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("APP VERSION", fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(versionName ?: "unknown", fontSize = 12.sp)
                }
                Spacer(Modifier.width(6.dp))
                NeoButton("Check updates", color = NeoYellow) { onCheckUpdate() }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(entries, key = { it.key }) { entry ->
                NeoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.title, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 2)
                            Text(
                                "Saved " + SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(entry.downloadedAt)) +
                                    if (entry.deadline > 0) "  ·  Job ends " + SimpleDateFormat(
                                        "dd MMM yyyy",
                                        Locale.US
                                    ).format(Date(entry.deadline)) else "",
                                fontSize = 10.sp,
                                color = NeoMuted
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        NeoButton("Open", color = NeoYellow) { onOpen(entry) }
                        NeoButton("Del", color = NeoPink) {
                            cache.remove(entry)
                            entries = cache.entries()
                        }
                    }
                }
            }
            if (entries.isEmpty()) {
                item {
                    NeoCard {
                        Text("NO CACHED PDFS", fontWeight = FontWeight.Black, fontSize = 13.sp)
                        Text("Open a document from a job to cache it here.", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
