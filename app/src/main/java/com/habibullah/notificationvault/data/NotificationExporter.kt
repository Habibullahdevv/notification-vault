package com.habibullah.notificationvault.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

object NotificationExporter {

    fun writeJson(context: Context, records: List<NotificationRecord>, uri: Uri): Int {
        val notifications = JSONArray()
        records.forEach { record ->
            notifications.put(
                JSONObject().apply {
                    put("id", record.id)
                    put("notificationKey", record.notificationKey)
                    put("packageName", record.packageName)
                    put("appName", record.appName)
                    put("title", record.title ?: JSONObject.NULL)
                    put("body", record.body)
                    put("transcript", record.transcript ?: JSONObject.NULL)
                    put("subText", record.subText ?: JSONObject.NULL)
                    put("category", record.category ?: JSONObject.NULL)
                    put("channelId", record.channelId ?: JSONObject.NULL)
                    put("postedAt", isoTime(record.postedAt))
                    put("capturedAt", isoTime(record.capturedAt))
                    put("isOngoing", record.isOngoing)
                    put("isClearable", record.isClearable)
                    put("isGroupSummary", record.isGroupSummary)
                    put("fingerprint", record.fingerprint)
                }
            )
        }

        val root = JSONObject().apply {
            put("app", "Notification Vault")
            put("schemaVersion", 1)
            put("exportedAt", Instant.now().toString())
            put("count", records.size)
            put("notifications", notifications)
        }

        val output = context.contentResolver.openOutputStream(uri, "wt")
            ?: error("Could not open the selected file for writing.")
        output.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(root.toString(2))
        }
        return records.size
    }

    private fun isoTime(time: Long): String = Instant.ofEpochMilli(time).toString()
}
