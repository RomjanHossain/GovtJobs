package com.capx.govjob.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.capx.govjob.data.CachedPdf
import com.capx.govjob.data.PdfCache
import com.capx.govjob.ui.theme.NeoCream
import com.capx.govjob.ui.theme.NeoInk
import com.capx.govjob.ui.theme.NeoWhite
import com.capx.govjob.ui.theme.NeoYellow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Renders a cached PDF with the platform PdfRenderer.
 * Opening and rendering happen off the main thread; the UI shows a loading state meanwhile.
 */
@Composable
fun PdfViewerScreen(entry: CachedPdf, cache: PdfCache) {
    val file = cache.file(entry)
    var pfd by remember { mutableStateOf<ParcelFileDescriptor?>(null) }
    var renderer by remember { mutableStateOf<PdfRenderer?>(null) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(file) {
        withContext(Dispatchers.IO) {
            runCatching {
                val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                try {
                    val r = PdfRenderer(fd)
                    pfd = fd
                    renderer = r
                } catch (e: Exception) {
                    fd.close()
                    throw e
                }
            }.onFailure { failed = true }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
        }
    }

    when {
        failed -> Box(Modifier.fillMaxSize().padding(16.dp)) {
            Text("COULD NOT OPEN PDF", fontWeight = FontWeight.Black)
        }
        renderer == null -> LoadingState("OPENING PDF...")
        else -> {
            val r = renderer!!
            val renderMutex = remember { Mutex() }
            val pxWidth = LocalContext.current.resources.displayMetrics.widthPixels
            LazyColumn(Modifier.fillMaxSize().background(NeoWhite)) {
                items(r.pageCount) { index ->
                    PdfPage(r, index, renderMutex, pxWidth)
                }
            }
        }
    }
}

@Composable
private fun PdfPage(renderer: PdfRenderer, index: Int, mutex: Mutex, targetWidth: Int) {
    var bitmap by remember(index) { mutableStateOf<Bitmap?>(null) }
    var failure by remember(index) { mutableStateOf<String?>(null) }

    LaunchedEffect(index) {
        val result = withContext(Dispatchers.Default) {
            // PdfRenderer is not thread-safe - serialize page rendering.
            mutex.withLock {
                runCatching {
                    val page = renderer.openPage(index)
                    try {
                        // Render at screen width (max 2x supersampling). PdfRenderer only
                        // supports ARGB_8888, so keep the pixel count modest.
                        val scale = minOf(2f, targetWidth.toFloat() / page.width)
                        val w = (page.width * scale).toInt().coerceAtLeast(1)
                        val h = (page.height * scale).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    } finally {
                        page.close()
                    }
                }
            }
        }
        result.onSuccess { bitmap = it }
            .onFailure { failure = it.message ?: it.javaClass.simpleName }
    }

    val bmp = bitmap
    if (bmp == null) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (failure != null) 80.dp else 340.dp)
                .padding(8.dp)
                .background(NeoCream)
                .border(3.dp, NeoInk),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (failure != null) "PAGE ${index + 1} · FAILED: $failure" else "PAGE ${index + 1} · LOADING...",
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
        }
    } else {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "Page ${index + 1}",
            modifier = Modifier.fillMaxWidth().padding(6.dp)
        )
    }
}

@Composable
private fun LoadingState(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .background(NeoYellow)
                    .border(3.dp, NeoInk)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(text, fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text("Large documents can take a few seconds.", fontSize = 11.sp)
        }
    }
}
