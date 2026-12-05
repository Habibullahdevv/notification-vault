package com.habibullah.notificationvault.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habibullah.notificationvault.data.AppCount
import com.habibullah.notificationvault.data.AppDatabase
import com.habibullah.notificationvault.data.NotificationExporter
import com.habibullah.notificationvault.data.NotificationRecord
import com.habibullah.notificationvault.update.UpdateChecker
import com.habibullah.notificationvault.util.MutedApps
import com.habibullah.notificationvault.util.NotificationAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

data class UpdateUiState(
    val info: UpdateChecker.UpdateInfo? = null,
    val checking: Boolean = false,
    val downloading: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application = application
    private val dao = AppDatabase.get(application).notificationDao()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedPackage = MutableStateFlow<String?>(null)
    val selectedPackage: StateFlow<String?> = _selectedPackage.asStateFlow()

    private val _hasAccess = MutableStateFlow(NotificationAccess.isGranted(application))
    val hasAccess: StateFlow<Boolean> = _hasAccess.asStateFlow()

    private val _mutedApps = MutableStateFlow(MutedApps.entries(application))
    val mutedApps: StateFlow<List<MutedApps.Entry>> = _mutedApps.asStateFlow()

    private val _update = MutableStateFlow(UpdateUiState())
    val update: StateFlow<UpdateUiState> = _update.asStateFlow()

    private var hasCheckedAccess = false
    private var updateJob: Job? = null

    val records: StateFlow<List<NotificationRecord>> = combine(
        _query.debounce(250),
        _selectedPackage
    ) { query, packageName ->
        query to packageName
    }.flatMapLatest { (query, packageName) ->
        dao.observeRecords(query = query, packageName = packageName)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val apps: StateFlow<List<AppCount>> = dao.observeApps().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val todayCount: StateFlow<Int> = dao.observeCountSince(startOfToday()).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0
    )

    init {
        checkForUpdates(force = false)
    }

    fun setQuery(value: String) {
        _query.value = value
    }

    fun selectPackage(packageName: String?) {
        _selectedPackage.value = packageName
    }

    fun refreshAccess() {
        val granted = NotificationAccess.isGranted(app)
        val wasGranted = _hasAccess.value
        _hasAccess.value = granted
        if (granted && (!wasGranted || !hasCheckedAccess)) {
            // Helps some devices bind immediately after the user returns from special access or
            // after the app process was restarted.
            NotificationAccess.requestRebind(app)
        }
        hasCheckedAccess = true
    }

    fun delete(record: NotificationRecord) {
        viewModelScope.launch {
            dao.deleteById(record.id)
        }
    }

    fun deleteMany(ids: Collection<Long>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            dao.deleteByIds(ids.toList())
        }
    }

    fun clearAll(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            dao.deleteAll()
            onComplete()
        }
    }

    fun muteApp(packageName: String, label: String) {
        MutedApps.mute(app, packageName, label)
        _mutedApps.value = MutedApps.entries(app)
    }

    fun unmuteApp(packageName: String) {
        MutedApps.unmute(app, packageName)
        _mutedApps.value = MutedApps.entries(app)
    }

    fun checkForUpdates(force: Boolean) {
        if (updateJob?.isActive == true) return
        val prefs = app.getSharedPreferences("update_check", Context.MODE_PRIVATE)
        val lastCheck = prefs.getLong("lastCheck", 0L)
        if (!force && System.currentTimeMillis() - lastCheck < UPDATE_CHECK_INTERVAL_MS) return

        updateJob = viewModelScope.launch {
            _update.update { it.copy(checking = true, error = null) }
            val info = UpdateChecker.latest()
            prefs.edit().putLong("lastCheck", System.currentTimeMillis()).apply()
            val newer = info?.takeIf { UpdateChecker.isNewer(it.versionName) }
            _update.update { it.copy(checking = false, info = newer) }
        }
    }

    fun downloadUpdate() {
        val info = _update.value.info ?: return
        if (_update.value.downloading) return
        viewModelScope.launch {
            _update.update { it.copy(downloading = true, error = null) }
            val result = runCatching {
                val file = UpdateChecker.download(app, info.apkUrl)
                install(file)
            }
            _update.update { it.copy(downloading = false, error = result.exceptionOrNull()?.message) }
        }
    }

    fun dismissUpdate() {
        _update.update { it.copy(info = null, error = null) }
    }

    fun exportJson(uri: Uri, onComplete: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val all = dao.getAll()
                    NotificationExporter.writeJson(app, all, uri)
                }
            }
            onComplete(result)
        }
    }

    private fun install(file: File) {
        val uri = FileProvider.getUriForFile(app, "${app.packageName}.updates", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        app.startActivity(intent)
    }

    private fun startOfToday(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private companion object {
        const val UPDATE_CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L
    }
}
