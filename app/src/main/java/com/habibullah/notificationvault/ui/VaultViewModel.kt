package com.habibullah.notificationvault.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habibullah.notificationvault.data.AppDatabase
import com.habibullah.notificationvault.data.AppCount
import com.habibullah.notificationvault.data.NotificationExporter
import com.habibullah.notificationvault.data.NotificationRecord
import com.habibullah.notificationvault.util.NotificationAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.get(application).notificationDao()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedPackage = MutableStateFlow<String?>(null)
    val selectedPackage: StateFlow<String?> = _selectedPackage.asStateFlow()

    private val _hasAccess = MutableStateFlow(NotificationAccess.isGranted(application))
    val hasAccess: StateFlow<Boolean> = _hasAccess.asStateFlow()

    private var hasCheckedAccess = false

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

    fun setQuery(value: String) {
        _query.value = value
    }

    fun selectPackage(packageName: String?) {
        _selectedPackage.value = packageName
    }

    fun refreshAccess() {
        val app = getApplication<Application>()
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

    fun clearAll(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            dao.deleteAll()
            onComplete()
        }
    }

    fun exportJson(uri: Uri, onComplete: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val all = dao.getAll()
                    NotificationExporter.writeJson(getApplication<Application>(), all, uri)
                }
            }
            onComplete(result)
        }
    }
}
