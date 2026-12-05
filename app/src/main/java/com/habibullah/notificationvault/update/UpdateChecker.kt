package com.habibullah.notificationvault.update

import android.content.Context
import com.habibullah.notificationvault.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Small, dependency-free update client for the public GitHub releases of this app.
 * The only network traffic the app ever produces is these two requests, and only
 * when the user (or a throttled startup check) asks for them.
 */
object UpdateChecker {

    private const val REPO = "Habibullahdevv/notification-vault"
    private const val RELEASES_API = "https://api.github.com/repos/$REPO/releases/latest"
    private const val ASSET_NAME = "NotificationVault.apk"
    private const val USER_AGENT = "NotificationVault-Android"

    data class UpdateInfo(
        val versionName: String,
        val apkUrl: String,
        val releaseUrl: String,
        val notes: String
    )

    suspend fun latest(): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 20_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            try {
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                val tag = json.optString("tag_name").removePrefix("v").removePrefix("V")
                if (tag.isBlank()) return@runCatching null

                val assets = json.optJSONArray("assets")
                var apkUrl: String? = null
                if (assets != null) {
                    for (index in 0 until assets.length()) {
                        val asset = assets.getJSONObject(index)
                        if (asset.optString("name") == ASSET_NAME) {
                            apkUrl = asset.optString("browser_download_url")
                            break
                        }
                    }
                }
                if (apkUrl.isNullOrBlank()) return@runCatching null

                UpdateInfo(
                    versionName = tag,
                    apkUrl = apkUrl,
                    releaseUrl = json.optString("html_url"),
                    notes = json.optString("body").take(4_000)
                )
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    suspend fun download(context: Context, apkUrl: String): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(directory, "NotificationVault.apk")
        val temp = File(directory, "NotificationVault.apk.part")

        val connection = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            if (connection.responseCode !in 200..299) {
                error("Download failed (HTTP ${connection.responseCode})")
            }
            connection.inputStream.use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
        } finally {
            connection.disconnect()
        }

        if (temp.length() < 100_000) {
            temp.delete()
            error("The downloaded file is not a valid APK.")
        }
        if (target.exists()) target.delete()
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
        target
    }

    /** True when [candidate] is a strictly newer dotted version than the installed one. */
    fun isNewer(candidate: String, current: String = BuildConfig.VERSION_NAME): Boolean {
        fun parts(value: String) = value
            .trim()
            .removePrefix("v")
            .removePrefix("V")
            .split('.', '-', '+')
            .mapNotNull { it.takeWhile(Char::isDigit).toIntOrNull() }

        val a = parts(candidate)
        val b = parts(current)
        if (a.isEmpty()) return false
        for (index in 0 until maxOf(a.size, b.size)) {
            val left = a.getOrElse(index) { 0 }
            val right = b.getOrElse(index) { 0 }
            if (left != right) return left > right
        }
        return false
    }
}
