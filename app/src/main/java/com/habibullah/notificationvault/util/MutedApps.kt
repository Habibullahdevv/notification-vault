package com.habibullah.notificationvault.util

import android.content.Context

/**
 * Apps the user asked Notification Vault to stop saving. Entries are stored as
 * "packageName|label" so the UI can show a friendly name even for apps that never
 * produced a saved notification.
 */
object MutedApps {

    private const val PREFS = "muted_apps"
    private const val KEY = "entries"

    data class Entry(val packageName: String, val label: String)

    fun entries(context: Context): List<Entry> {
        return prefs(context)
            .getStringSet(KEY, emptySet())
            .orEmpty()
            .mapNotNull { raw ->
                if (raw.isBlank()) return@mapNotNull null
                val separator = raw.indexOf('|')
                if (separator < 0) {
                    Entry(raw, raw)
                } else {
                    Entry(raw.substring(0, separator), raw.substring(separator + 1))
                }
            }
            .sortedBy { it.label.lowercase() }
    }

    fun packages(context: Context): Set<String> = entries(context).map { it.packageName }.toSet()

    fun isMuted(context: Context, packageName: String): Boolean {
        return prefs(context).getStringSet(KEY, emptySet()).orEmpty().any { raw ->
            raw.substringBefore('|') == packageName
        }
    }

    fun mute(context: Context, packageName: String, label: String) {
        val safeLabel = label.replace('|', ' ').trim().ifEmpty { packageName }
        val updated = prefs(context).getStringSet(KEY, emptySet()).orEmpty()
            .filterNot { it.substringBefore('|') == packageName }
            .toMutableSet()
            .apply { add("$packageName|$safeLabel") }
        prefs(context).edit().putStringSet(KEY, updated).apply()
    }

    fun unmute(context: Context, packageName: String) {
        val updated = prefs(context).getStringSet(KEY, emptySet()).orEmpty()
            .filterNot { it.substringBefore('|') == packageName }
            .toSet()
        prefs(context).edit().putStringSet(KEY, updated).apply()
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
