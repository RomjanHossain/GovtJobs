package com.capx.govjob.data

import android.content.Context

class Session(context: Context) {
    private val prefs = context.getSharedPreferences("govjob", Context.MODE_PRIVATE)

    var retentionDays: Int
        get() = prefs.getInt("retention_days", 90)
        set(value) {
            prefs.edit().putInt("retention_days", value).apply()
        }

    var watcherEnabled: Boolean
        get() = prefs.getBoolean("watcher_enabled", false)
        set(value) {
            prefs.edit().putBoolean("watcher_enabled", value).apply()
        }

    /** Ids of the open jobs seen at the last check - used to detect new postings. */
    var jobSnapshot: Set<String>
        get() = prefs.getStringSet("job_snapshot", emptySet()) ?: emptySet()
        set(value) {
            prefs.edit().putStringSet("job_snapshot", value).apply()
        }

    /** Version whose update prompt the user dismissed - not asked again for that version. */
    var dismissedUpdate: String?
        get() = prefs.getString("dismissed_update", null)
        set(value) {
            prefs.edit().putString("dismissed_update", value).apply()
        }
}
