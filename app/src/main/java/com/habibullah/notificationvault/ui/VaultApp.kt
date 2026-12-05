package com.habibullah.notificationvault.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habibullah.notificationvault.data.NotificationRecord
import com.habibullah.notificationvault.util.NotificationAccess
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultApp(viewModel: VaultViewModel = viewModel()) {
    val records by viewModel.records.collectAsStateWithLifecycle()
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val selectedPackage by viewModel.selectedPackage.collectAsStateWithLifecycle()
    val hasAccess by viewModel.hasAccess.collectAsStateWithLifecycle()
    val todayCount by viewModel.todayCount.collectAsStateWithLifecycle()
    val mutedApps by viewModel.mutedApps.collectAsStateWithLifecycle()
    val updateState by viewModel.update.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedRecord by remember { mutableStateOf<NotificationRecord?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showMutedDialog by remember { mutableStateOf(false) }
    var selection by remember { mutableStateOf<Set<Long>>(emptySet()) }

    LaunchedEffect(apps, selectedPackage) {
        if (selectedPackage != null && apps.none { it.packageName == selectedPackage }) {
            viewModel.selectPackage(null)
        }
    }

    // Drop selected ids that no longer exist in the visible list.
    LaunchedEffect(records) {
        if (selection.isNotEmpty()) {
            selection = selection.intersect(records.map { it.id }.toSet())
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshAccess()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.exportJson(uri) { result ->
            result.onSuccess { count ->
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (count == 1) "Exported 1 notification" else "Exported $count notifications"
                    )
                }
            }.onFailure { error ->
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Export failed: ${error.message ?: "unknown error"}"
                    )
                }
            }
        }
    }

    val updateClick = {
        if (updateState.info != null) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                NotificationAccess.openUnknownSourcesSettings(context)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Allow installs from Notification Vault, then tap Update again"
                    )
                }
            } else {
                viewModel.downloadUpdate()
            }
        }
    }

    BackHandler(enabled = selectedRecord != null || selection.isNotEmpty()) {
        if (selection.isNotEmpty()) {
            selection = emptySet()
        } else {
            selectedRecord = null
        }
    }

    if (selectedRecord == null) {
        VaultScreen(
            records = records,
            apps = apps,
            todayCount = todayCount,
            query = query,
            selectedPackage = selectedPackage,
            hasAccess = hasAccess,
            selection = selection,
            snackbarHostState = snackbarHostState,
            updateState = updateState,
            onQueryChange = viewModel::setQuery,
            onPackageSelected = viewModel::selectPackage,
            onOpenRecord = { selectedRecord = it },
            onToggleSelect = { id ->
                selection = if (id in selection) selection - id else selection + id
            },
            onClearSelection = { selection = emptySet() },
            onSelectAll = {
                selection = if (records.isNotEmpty() && selection.size >= records.size) {
                    emptySet()
                } else {
                    records.map { it.id }.toSet()
                }
            },
            onDeleteSelected = {
                val ids = selection
                viewModel.deleteMany(ids)
                selection = emptySet()
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (ids.size == 1) "Deleted 1 snapshot" else "Deleted ${ids.size} snapshots"
                    )
                }
            },
            onOpenAccessSettings = { NotificationAccess.openSettings(context) },
            onOpenAppInfo = { NotificationAccess.openAppInfo(context) },
            onOpenBatterySettings = { NotificationAccess.openBatterySettings(context) },
            onExport = { exportLauncher.launch(exportFileName()) },
            onClearAllRequest = { showClearDialog = true },
            onOpenMutedApps = { showMutedDialog = true },
            onCheckForUpdates = { viewModel.checkForUpdates(force = true) },
            onUpdateClick = updateClick,
            onDismissUpdate = viewModel::dismissUpdate
        )
    } else {
        NotificationDetailScreen(
            record = selectedRecord!!,
            onBack = { selectedRecord = null },
            onDelete = { record ->
                viewModel.delete(record)
                selectedRecord = null
                scope.launch {
                    snackbarHostState.showSnackbar("Snapshot deleted")
                }
            },
            onMuteApp = { packageName, label ->
                viewModel.muteApp(packageName, label)
                selectedRecord = null
                scope.launch {
                    snackbarHostState.showSnackbar("Stopped saving from $label")
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Delete every saved notification?") },
            text = {
                Text(
                    "This permanently removes all ${apps.sumOf { it.count }} saved snapshots from " +
                        "this phone. Export a copy first if you may need them later."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        viewModel.clearAll {
                            viewModel.selectPackage(null)
                            scope.launch {
                                snackbarHostState.showSnackbar("All snapshots deleted")
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Delete all",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showMutedDialog) {
        AlertDialog(
            onDismissRequest = { showMutedDialog = false },
            title = { Text("Muted apps") },
            text = {
                if (mutedApps.isEmpty()) {
                    Text(
                        "No apps are muted. Open a saved notification and choose " +
                            "\"Stop saving from app\" to mute it."
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "New notifications from these apps are not saved. " +
                                "They still appear normally on your phone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        mutedApps.forEach { entry ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.label,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = entry.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                TextButton(onClick = { viewModel.unmuteApp(entry.packageName) }) {
                                    Text("Unmute")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMutedDialog = false }) {
                    Text("Done")
                }
            }
        )
    }
}

private fun exportFileName(): String {
    val stamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date())
    return "notification-vault-$stamp.json"
}
