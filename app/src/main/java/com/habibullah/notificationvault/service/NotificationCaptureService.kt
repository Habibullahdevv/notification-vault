package com.habibullah.notificationvault.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.habibullah.notificationvault.data.AppDatabase
import com.habibullah.notificationvault.data.NotificationRecord
import com.habibullah.notificationvault.util.MutedApps
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Receives every notification the system shares with a notification listener and stores an
 * immutable snapshot in the local Room database.
 *
 * The listener cannot recover notifications that arrived before access was granted. It also cannot
 * recover text that the posting app never included in the notification payload.
 */
class NotificationCaptureService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appNameCache = ConcurrentHashMap<String, String>()

    override fun onListenerConnected() {
        super.onListenerConnected()
        // Backfill notifications that are currently in the shade. This makes a fresh install
        // immediately useful and is safe because inserts are de-duplicated by fingerprint.
        runCatching { activeNotifications }
            .getOrNull()
            ?.forEach(::capture)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        capture(sbn)
    }

    private fun capture(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val record = runCatching { buildRecord(sbn) }.getOrNull() ?: return
        scope.launch {
            runCatching {
                AppDatabase.get(applicationContext).notificationDao().insert(record)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun buildRecord(sbn: StatusBarNotification): NotificationRecord? {
        if (sbn.packageName == packageName) return null
        if (MutedApps.isMuted(applicationContext, sbn.packageName)) return null

        val notification = sbn.notification ?: return null
        val extras = notification.extras

        val messagingStyle = runCatching {
            NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)
        }.getOrNull()

        val messages = messagingStyle?.messages.orEmpty()
        val transcript = messages
            .mapNotNull { message ->
                // Modern messaging styles store the sender as a Person; older ones use a raw
                // CharSequence. Read the Person first and fall back to the legacy field.
                val sender = (message.person?.name ?: message.sender)
                    ?.toString()
                    ?.trim()
                    .orEmpty()
                val text = message.text?.toString()?.trim().orEmpty()
                when {
                    sender.isNotEmpty() && text.isNotEmpty() -> "$sender: $text"
                    text.isNotEmpty() -> text
                    sender.isNotEmpty() -> sender
                    else -> null
                }
            }
            .joinToString("\n")
            .trim()
            .take(100_000)
            .takeIf { it.isNotEmpty() }

        val lastMessage = messages
            .lastOrNull()
            ?.text
            ?.toString()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val bigText = extras
            .getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?.toString()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val text = extras
            .getCharSequence(Notification.EXTRA_TEXT)
            ?.toString()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val textLines = extras
            .getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.mapNotNull { line -> line?.toString()?.trim()?.takeIf { it.isNotEmpty() } }
            ?.joinToString("\n")
            ?.takeIf { it.isNotEmpty() }

        val body = (lastMessage ?: bigText ?: textLines ?: text ?: transcript)
            ?.take(30_000)
            .orEmpty()

        val title = listOfNotNull(
            extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
            extras.getCharSequence("android.conversationTitle")?.toString(),
            messagingStyle?.conversationTitle?.toString(),
            notification.tickerText?.toString()
        )
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
            ?.take(1_000)

        if (title == null && body.isEmpty()) return null

        val appName = appName(sbn.packageName)
        val subText = extras
            .getCharSequence(Notification.EXTRA_SUB_TEXT)
            ?.toString()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.take(2_000)

        val postedAt = sbn.postTime.takeIf { it > 0 } ?: System.currentTimeMillis()

        return NotificationRecord(
            notificationKey = sbn.key,
            packageName = sbn.packageName,
            appName = appName,
            title = title,
            body = body,
            transcript = transcript ?: textLines,
            subText = subText,
            category = notification.category,
            channelId = notification.channelId,
            postedAt = postedAt,
            capturedAt = System.currentTimeMillis(),
            isOngoing = notification.flags and Notification.FLAG_ONGOING_EVENT != 0,
            isClearable = sbn.isClearable,
            isGroupSummary = notification.flags and Notification.FLAG_GROUP_SUMMARY != 0,
            fingerprint = fingerprint(
                sbn.key,
                title,
                body,
                transcript,
                subText,
                sbn.postTime
            )
        )
    }

    private fun appName(packageName: String): String {
        return appNameCache.computeIfAbsent(packageName) {
            runCatching {
                val info = packageManager.getApplicationInfo(packageName, 0)
                packageManager.getApplicationLabel(info).toString()
            }.getOrDefault(packageName)
        }
    }

    private fun fingerprint(vararg values: Any?): String {
        val digest = MessageDigest.getInstance("SHA-256")
        values.forEach { value ->
            digest.update(value?.toString()?.toByteArray(Charsets.UTF_8) ?: byteArrayOf())
            digest.update(0.toByte())
        }
        val bytes = digest.digest()
        val hex = "0123456789abcdef"
        return buildString(bytes.size * 2) {
            bytes.forEach { byte ->
                val value = byte.toInt()
                append(hex[(value shr 4) and 0x0f])
                append(hex[value and 0x0f])
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
