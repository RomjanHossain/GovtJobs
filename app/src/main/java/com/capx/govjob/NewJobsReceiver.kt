package com.capx.govjob

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.capx.govjob.data.JobWatcher
import com.capx.govjob.data.Session

/**
 * Periodic alarm target (and boot hook) for new-job notifications.
 * Network runs on a background thread via goAsync so the receiver gets its full window.
 */
class NewJobsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val session = Session(context)
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (session.watcherEnabled) JobWatcher.schedule(context)
            return
        }
        if (!session.watcherEnabled) return
        val result = goAsync()
        val appContext = context.applicationContext
        Thread {
            try {
                JobWatcher.checkAndNotify(appContext)
                com.capx.govjob.data.Bookmarks(appContext).evictExpired()
            } finally {
                result.finish()
            }
        }.start()
    }

    companion object {
        const val ACTION_CHECK = "com.capx.govjob.action.CHECK_JOBS"
    }
}
