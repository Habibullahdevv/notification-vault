package com.habibullah.notificationvault.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One immutable snapshot of a notification.
 *
 * A notification with the same [notificationKey] can produce several rows over time. That is
 * intentional: if WhatsApp first posts "Ali: hello" and later replaces it with "This message was
 * deleted", both snapshots remain in the vault.
 */
@Entity(
    tableName = "notification_records",
    indices = [
        Index(value = ["capturedAt"]),
        Index(value = ["packageName"]),
        Index(value = ["notificationKey", "fingerprint"], unique = true)
    ]
)
data class NotificationRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val notificationKey: String,
    val packageName: String,
    val appName: String,
    val title: String?,
    val body: String,
    val transcript: String?,
    val subText: String?,
    val category: String?,
    val channelId: String?,
    val postedAt: Long,
    val capturedAt: Long,
    val isOngoing: Boolean,
    val isClearable: Boolean,
    val isGroupSummary: Boolean,
    val fingerprint: String
)

data class AppCount(
    val packageName: String,
    val appName: String,
    val count: Int
)
