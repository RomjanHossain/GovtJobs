package com.capx.govjob.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.capx.govjob.NewJobsReceiver
import kotlinx.coroutines.runBlocking

/**
 * Polls the public job list and posts a local notification when new postings appear.
 * Uses AlarmManager (no WorkManager/FCM) to stay dependency-free.
 */
object JobWatcher {
    private const val INTERVAL_MS = 3 * 60 * 60 * 1000L // every 3 hours

    private fun pending(context: Context): PendingIntent {
        val intent = Intent(context, NewJobsReceiver::class.java)
            .setAction(NewJobsReceiver.ACTION_CHECK)
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + INTERVAL_MS,
            INTERVAL_MS,
            pending(context)
        )
    }

    fun cancel(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.cancel(pending(context))
    }

    /**
     * Fetches the open job ids, diffs them against the stored snapshot and notifies.
     * The very first check only seeds the snapshot. Blocking - call off the main thread.
     */
    fun checkAndNotify(context: Context) {
        val session = Session(context)
        val ids = runCatching { runBlocking { AllJobsApi.openJobIds() } }.getOrNull() ?: return
        if (ids.isEmpty()) return
        val previous = session.jobSnapshot
        val fresh = ids - previous
        if (previous.isNotEmpty() && fresh.isNotEmpty()) {
            Notifier.notifyNewJobs(context, fresh.size)
        }
        session.jobSnapshot = ids
    }
}
