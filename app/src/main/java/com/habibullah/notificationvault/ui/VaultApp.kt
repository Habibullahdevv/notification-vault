package com.habibullah.notificationvault.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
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

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedRecord by remember { mutableStateOf<NotificationRecord?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(apps, selectedPackage) {
        if (selectedPackage != null && apps.none { it.packageName == selectedPackage }) {
            viewModel.selectPackage(null)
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

    BackHandler(enabled = selectedRecord != null) {
        selectedRecord = null
    }

    if (selectedRecord == null) {
        VaultScreen(
            records = records,
            apps = apps,
            query = query,
            selectedPackage = selectedPackage,
            hasAccess = hasAccess,
            snackbarHostState = snackbarHostState,
            onQueryChange = viewModel::setQuery,
            onPackageSelected = viewModel::selectPackage,
            onOpenRecord = { selectedRecord = it },
            onOpenAccessSettings = { NotificationAccess.openSettings(context) },
            onOpenAppInfo = { NotificationAccess.openAppInfo(context) },
            onOpenBatterySettings = { NotificationAccess.openBatterySettings(context) },
            onExport = {
                exportLauncher.launch(exportFileName())
            },
            onClearAllRequest = { showClearDialog = true }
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
}

private fun exportFileName(): String {
    val stamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date())
    return "notification-vault-$stamp.json"
}
