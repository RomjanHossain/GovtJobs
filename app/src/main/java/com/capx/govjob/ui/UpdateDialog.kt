package com.capx.govjob.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.capx.govjob.data.Updater
import com.capx.govjob.ui.theme.NeoGreen
import com.capx.govjob.ui.theme.NeoMuted
import com.capx.govjob.ui.theme.NeoWhite

/**
 * Neobrutalist "update available" prompt.
 * "Update now" opens the release APK (or the release page when no APK asset exists).
 */
@Composable
fun UpdateDialog(
    info: Updater.UpdateInfo,
    currentVersion: String?,
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    Dialog(onDismissRequest = onDismiss) {
        NeoCard(color = NeoWhite) {
            Text(
                "UPDATE AVAILABLE",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Version ${info.version} is out. You have ${currentVersion ?: "an older build"}.",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text("Update now to get the latest fixes and features.", fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Row {
                NeoButton("Update now", color = NeoGreen) {
                    runCatching { uriHandler.openUri(info.apkUrl ?: info.releaseUrl) }
                    onDismiss()
                }
                Spacer(Modifier.width(8.dp))
                NeoButton("Later", color = NeoMuted) { onDismiss() }
            }
        }
    }
}
