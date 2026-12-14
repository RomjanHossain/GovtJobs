package com.capx.govjob

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.capx.govjob.data.Bookmarks
import com.capx.govjob.data.CachedPdf
import com.capx.govjob.data.Job
import com.capx.govjob.data.JobPageCache
import com.capx.govjob.data.JobWatcher
import com.capx.govjob.data.Org
import com.capx.govjob.data.PdfCache
import com.capx.govjob.data.Session
import com.capx.govjob.data.Updater
import com.capx.govjob.ui.UpdateDialog
import com.capx.govjob.ui.screens.AdmitCardsScreen
import com.capx.govjob.ui.screens.DetailsScreen
import com.capx.govjob.ui.screens.JobsScreen
import com.capx.govjob.ui.screens.LibraryScreen
import com.capx.govjob.ui.screens.PdfViewerScreen
import com.capx.govjob.ui.screens.SavedScreen
import com.capx.govjob.ui.theme.MyApplicationTheme
import com.capx.govjob.ui.theme.NeoCream
import com.capx.govjob.ui.theme.NeoGreen
import com.capx.govjob.ui.theme.NeoInk
import com.capx.govjob.ui.theme.NeoYellow
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Jobs : Screen
    data class Details(val job: Job) : Screen
    data object AdmitCards : Screen
    data object Saved : Screen
    data object Library : Screen
    data class Viewer(val pdf: CachedPdf) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    val context = LocalContext.current
    val session = remember { Session(context) }
    val pdfCache = remember { PdfCache(context) }
    val pageCache = remember { JobPageCache(context) }
    val bookmarks = remember { Bookmarks(context) }
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf<Screen>(Screen.Jobs) }
    var detailsOrigin by remember { mutableStateOf<Screen>(Screen.Jobs) }
    var jobsOrg by remember { mutableStateOf<Org?>(null) }
    val versionName = remember {
        @Suppress("DEPRECATION")
        val info = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()
        info?.versionName
    }
    var update by remember { mutableStateOf<Updater.UpdateInfo?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }

    fun checkForUpdate(manual: Boolean) {
        if (checkingUpdate) return
        checkingUpdate = true
        scope.launch {
            val info = Updater.check(versionName)
            checkingUpdate = false
            when {
                info != null -> update = info
                manual -> Toast.makeText(context, "You're on the latest version", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        pdfCache.evict(session.retentionDays)
        pageCache.evict(session.retentionDays)
        bookmarks.evictExpired()
        if (session.watcherEnabled) JobWatcher.schedule(context)
        Updater.check(versionName)?.let { info ->
            if (info.version != session.dismissedUpdate) update = info
        }
    }

    BackHandler(enabled = screen != Screen.Jobs || jobsOrg != null) {
        when {
            screen is Screen.Details -> screen = detailsOrigin
            screen is Screen.Viewer -> screen = Screen.Library
            screen != Screen.Jobs -> screen = Screen.Jobs
            else -> jobsOrg = null
        }
    }

    Column(Modifier.fillMaxSize().background(NeoCream).systemBarsPadding()) {
        TopBar()
        Box(Modifier.weight(1f)) {
            when (val s = screen) {
                Screen.Jobs -> JobsScreen(
                    selectedOrg = jobsOrg,
                    onSelectOrg = { jobsOrg = it },
                    onOpenJob = { job ->
                        detailsOrigin = Screen.Jobs
                        screen = Screen.Details(job)
                    }
                )
                is Screen.Details -> DetailsScreen(
                    job = s.job,
                    pageCache = pageCache,
                    pdfCache = pdfCache,
                    bookmarks = bookmarks,
                    onOpenPdf = { pdf -> screen = Screen.Viewer(pdf) }
                )
                Screen.AdmitCards -> AdmitCardsScreen { job ->
                    detailsOrigin = Screen.AdmitCards
                    screen = Screen.Details(job)
                }
                Screen.Saved -> SavedScreen(bookmarks) { job ->
                    detailsOrigin = Screen.Saved
                    screen = Screen.Details(job)
                }
                Screen.Library -> LibraryScreen(
                    cache = pdfCache,
                    pageCache = pageCache,
                    session = session,
                    versionName = versionName,
                    onCheckUpdate = { checkForUpdate(manual = true) },
                    onOpen = { pdf -> screen = Screen.Viewer(pdf) }
                )
                is Screen.Viewer -> PdfViewerScreen(s.pdf, pdfCache)
            }
        }
        BottomBar(screen) { screen = it }
    }

    update?.let { info ->
        UpdateDialog(info = info, currentVersion = versionName) {
            session.dismissedUpdate = info.version
            update = null
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        Modifier
            .fillMaxWidth()
            .background(NeoYellow)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("GOV", fontWeight = FontWeight.Black, fontSize = 22.sp, color = NeoInk)
        Box(
            Modifier.background(NeoInk).padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text("JOB", fontWeight = FontWeight.Black, fontSize = 22.sp, color = NeoYellow)
        }
        Text(" BD", fontWeight = FontWeight.Black, fontSize = 22.sp, color = NeoInk)
        Spacer(Modifier.weight(1f))
        Box(
            Modifier
                .border(2.dp, NeoInk)
                .background(NeoGreen)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text("ALLJOBS · TELETALK", fontWeight = FontWeight.Black, fontSize = 10.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun BottomBar(current: Screen, onSelect: (Screen) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(NeoCream)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BottomTab("JOBS", current is Screen.Jobs || current is Screen.Details, Modifier.weight(1f)) {
            onSelect(Screen.Jobs)
        }
        BottomTab("ADMITS", current is Screen.AdmitCards, Modifier.weight(1f)) {
            onSelect(Screen.AdmitCards)
        }
        BottomTab("SAVED", current is Screen.Saved, Modifier.weight(1f)) {
            onSelect(Screen.Saved)
        }
        BottomTab("LIBRARY", current is Screen.Library || current is Screen.Viewer, Modifier.weight(1f)) {
            onSelect(Screen.Library)
        }
    }
}

@Composable
private fun BottomTab(label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .border(3.dp, NeoInk)
            .background(if (active) NeoYellow else NeoCream)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
    }
}
