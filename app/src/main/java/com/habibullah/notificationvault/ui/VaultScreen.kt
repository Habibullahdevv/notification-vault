package com.habibullah.notificationvault.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habibullah.notificationvault.data.AppCount
import com.habibullah.notificationvault.data.NotificationRecord
import com.habibullah.notificationvault.ui.theme.Gold
import com.habibullah.notificationvault.ui.theme.Navy
import com.habibullah.notificationvault.ui.theme.PlusJakartaSans
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultScreen(
    records: List<NotificationRecord>,
    apps: List<AppCount>,
    todayCount: Int,
    query: String,
    selectedPackage: String?,
    hasAccess: Boolean,
    selection: Set<Long>,
    snackbarHostState: SnackbarHostState,
    updateState: UpdateUiState,
    onQueryChange: (String) -> Unit,
    onPackageSelected: (String?) -> Unit,
    onOpenRecord: (NotificationRecord) -> Unit,
    onToggleSelect: (Long) -> Unit,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onDeleteSelected: () -> Unit,
    onOpenAccessSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onExport: () -> Unit,
    onClearAllRequest: () -> Unit,
    onOpenMutedApps: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onUpdateClick: () -> Unit,
    onDismissUpdate: () -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var menuExpanded by remember { mutableStateOf(false) }
    val totalCount = apps.sumOf { it.count }
    val selectionMode = selection.isNotEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (selectionMode) {
                SelectionBar(
                    count = selection.size,
                    onDelete = onDeleteSelected,
                    onCancel = onClearSelection
                )
            } else {
                VaultBottomBar(
                    menuExpanded = menuExpanded,
                    onDismissMenu = { menuExpanded = false },
                    onHome = {
                        focusManager.clearFocus()
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    onSearch = {
                        focusRequester.requestFocus()
                        keyboard?.show()
                    },
                    onExport = onExport,
                    onAccess = onOpenAccessSettings,
                    onMore = { menuExpanded = true },
                    onMutedApps = onOpenMutedApps,
                    onCheckForUpdates = onCheckForUpdates,
                    onClearAllRequest = onClearAllRequest,
                    hasRecords = totalCount > 0
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectionMode) {
                SelectionHeader(
                    count = selection.size,
                    allSelected = records.isNotEmpty() && selection.size >= records.size,
                    onSelectAll = onSelectAll,
                    onClear = onClearSelection
                )
            } else {
                Header(
                    hasAccess = hasAccess,
                    onAccessClick = onOpenAccessSettings
                )
                Spacer(Modifier.height(18.dp))
                InsightCard(
                    total = totalCount,
                    apps = apps.size,
                    today = todayCount,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                if (!hasAccess) {
                    Spacer(Modifier.height(12.dp))
                    PermissionCard(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        onOpenSettings = onOpenAccessSettings,
                        onOpenAppInfo = onOpenAppInfo,
                        onOpenBatterySettings = onOpenBatterySettings
                    )
                }
                if (updateState.info != null || updateState.checking || updateState.error != null) {
                    Spacer(Modifier.height(12.dp))
                    UpdateCard(
                        state = updateState,
                        modifier = Modifier.padding(horizontal = 24.dp),
                        onUpdateClick = onUpdateClick,
                        onDismiss = onDismissUpdate
                    )
                }
                Spacer(Modifier.height(16.dp))
                SearchBar(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .focusRequester(focusRequester),
                    onSearchAction = { focusManager.clearFocus() }
                )
                Spacer(Modifier.height(16.dp))
                if (apps.isNotEmpty()) {
                    AppFilterRow(
                        apps = apps,
                        totalCount = totalCount,
                        selectedPackage = selectedPackage,
                        onPackageSelected = onPackageSelected
                    )
                    Spacer(Modifier.height(14.dp))
                }
                StatusRow(hasAccess = hasAccess, shown = records.size)
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = 24.dp,
                    top = 6.dp,
                    bottom = 24.dp
                )
            ) {
                if (records.isEmpty()) {
                    item {
                        EmptyState(
                            hasAccess = hasAccess,
                            isFiltered = query.isNotEmpty() || selectedPackage != null
                        )
                    }
                } else {
                    items(records, key = { it.id }) { record ->
                        FeedItem(
                            record = record,
                            selected = record.id in selection,
                            selectionMode = selectionMode,
                            onClick = {
                                if (selectionMode) onToggleSelect(record.id) else onOpenRecord(record)
                            },
                            onLongClick = { onToggleSelect(record.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(
    hasAccess: Boolean,
    onAccessClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "WELCOME BACK",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Notification Vault",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(
                    if (hasAccess) Gold else MaterialTheme.colorScheme.error
                )
        )
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    CircleShape
                )
                .clickable(onClick = onAccessClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.NotificationsActive,
                contentDescription = "Notification access",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun InsightCard(
    total: Int,
    apps: Int,
    today: Int,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        MaterialTheme.colorScheme.background.copy(alpha = 0.3f)
                    )
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), shape)
            .padding(24.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "Vault Insight",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TODAY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    Text(
                        text = SimpleDateFormat("MMM d", Locale.US).format(Date()),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(26.dp))
            Row {
                InsightStat("PRESERVED", total.toString(), Modifier.weight(1f))
                InsightStat("APPS", apps.toString(), Modifier.weight(1f))
                InsightStat("TODAY", today.toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun InsightStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Gold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Light
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PermissionCard(
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = Gold
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Enable notification access",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Android only shares other apps' notifications after you grant this special " +
                    "access. Everything is stored locally on this phone.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Navy
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Open access settings")
                }
                OutlinedButton(
                    onClick = onOpenAppInfo,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text("App info")
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "If the toggle is greyed out:\n" +
                    "1. Tap it once and dismiss the denial message.\n" +
                    "2. Open App info → ⋮ → Allow restricted settings.\n" +
                    "3. Try the toggle again.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onOpenBatterySettings,
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
            ) {
                Text(
                    text = "Keep it running: battery settings",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun UpdateCard(
    state: UpdateUiState,
    modifier: Modifier = Modifier,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val info = state.info
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.SystemUpdate, contentDescription = null, tint = Gold)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UPDATE AVAILABLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold
                    )
                    Text(
                        text = if (info != null) "Version ${info.versionName}" else if (state.checking) {
                            "Checking for updates..."
                        } else {
                            "Update check failed"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Dismiss update")
                }
            }
            if (info != null) {
                val preview = info.notes.lineSequence().firstOrNull { it.isNotBlank() }
                if (!preview.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(12.dp))
                if (state.downloading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Gold
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Downloading update...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Button(
                        onClick = onUpdateClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Navy
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Update now")
                    }
                }
            }
            if (state.error != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = state.error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSearchAction: () -> Unit
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "Search messages, senders, apps...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                Icons.Outlined.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            null
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Gold
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchAction() })
    )
}

@Composable
private fun AppFilterRow(
    apps: List<AppCount>,
    totalCount: Int,
    selectedPackage: String?,
    onPackageSelected: (String?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        item {
            FilterSquare(
                label = "All",
                selected = selectedPackage == null,
                onClick = { onPackageSelected(null) }
            ) {
                Text(
                    text = totalCount.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        items(apps, key = { it.packageName }) { app ->
            FilterSquare(
                label = app.appName,
                selected = selectedPackage == app.packageName,
                onClick = { onPackageSelected(app.packageName) }
            ) {
                AppAvatar(
                    appName = app.appName,
                    packageName = app.packageName,
                    size = 34.dp
                )
            }
        }
    }
}

@Composable
private fun FilterSquare(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier.width(64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(shape)
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (selected) {
                        Gold.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    },
                    shape = shape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            content()
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Gold)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatusRow(hasAccess: Boolean, shown: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (hasAccess) Gold else MaterialTheme.colorScheme.error)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = if (hasAccess) "LISTENING IN BACKGROUND" else "ACCESS IS OFF",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = if (shown == 1) "1 SHOWN" else "$shown SHOWN",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeedItem(
    record: NotificationRecord,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) Gold.copy(alpha = 0.07f) else Color.Transparent)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppAvatar(
                appName = record.appName,
                packageName = record.packageName,
                size = 46.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = record.title?.takeIf { it.isNotBlank() } ?: record.appName,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = relativeTime(record.postedAt),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = record.body.ifBlank { record.appName },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectionMode) {
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (selected) Gold else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) Gold else MaterialTheme.colorScheme.outline,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            tint = Navy,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(
            modifier = Modifier.padding(start = 58.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        )
    }
}

@Composable
private fun SelectionHeader(
    count: Int,
    allSelected: Boolean,
    onSelectAll: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$count SELECTED",
                style = MaterialTheme.typography.labelSmall,
                color = Gold
            )
            Text(
                text = "Choose what to keep",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        TextButton(onClick = onSelectAll) {
            Text(if (allSelected) "Clear all" else "Select all")
        }
        IconButton(onClick = onClear) {
            Icon(Icons.Outlined.Close, contentDescription = "Cancel selection")
        }
    }
}

@Composable
private fun SelectionBar(
    count: Int,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.primary),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCancel) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "Cancel selection",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Text(
                text = if (count == 1) "1 selected" else "$count selected",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            TextButton(onClick = onDelete) {
                Text(
                    text = "DELETE",
                    style = MaterialTheme.typography.labelLarge,
                    color = Gold
                )
            }
        }
    }
}

@Composable
private fun VaultBottomBar(
    menuExpanded: Boolean,
    onDismissMenu: () -> Unit,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onExport: () -> Unit,
    onAccess: () -> Unit,
    onMore: () -> Unit,
    onMutedApps: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onClearAllRequest: () -> Unit,
    hasRecords: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primary),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavIcon(
                icon = Icons.Outlined.Home,
                description = "Home",
                onClick = onHome,
                active = true
            )
            NavIcon(
                icon = Icons.Outlined.Search,
                description = "Search",
                onClick = onSearch
            )
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Gold)
                    .clickable(onClick = onExport),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Download,
                    contentDescription = "Export",
                    tint = Navy,
                    modifier = Modifier.size(24.dp)
                )
            }
            NavIcon(
                icon = Icons.Outlined.NotificationsActive,
                description = "Notification access",
                onClick = onAccess
            )
            Box {
                NavIcon(
                    icon = Icons.Outlined.MoreHoriz,
                    description = "More options",
                    onClick = onMore
                )
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = onDismissMenu
                ) {
                    DropdownMenuItem(
                        text = { Text("Muted apps") },
                        onClick = {
                            onDismissMenu()
                            onMutedApps()
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Block, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Check for updates") },
                        onClick = {
                            onDismissMenu()
                            onCheckForUpdates()
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.SystemUpdate, contentDescription = null)
                        }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Delete all",
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            onDismissMenu()
                            onClearAllRequest()
                        },
                        enabled = hasRecords,
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NavIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
    active: Boolean = false
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onPrimary.copy(
                alpha = if (active) 1f else 0.4f
            )
        )
    }
}

@Composable
private fun EmptyState(
    hasAccess: Boolean,
    isFiltered: Boolean
) {
    val title = when {
        !hasAccess -> "Waiting for access"
        isFiltered -> "No matching notifications"
        else -> "Waiting for your first notification"
    }
    val message = when {
        !hasAccess -> "Grant notification access above to start saving notifications."
        isFiltered -> "Try a different search or app filter."
        else -> "New notifications will appear here automatically. Only notifications received " +
            "after access was granted can be captured."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.NotificationsNone,
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
