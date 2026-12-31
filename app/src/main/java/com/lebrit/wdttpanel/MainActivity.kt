package com.lebrit.wdttpanel

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lebrit.wdttpanel.data.NotificationHelper
import com.lebrit.wdttpanel.data.PanelSyncWorker
import com.lebrit.wdttpanel.data.ProfileTools
import com.lebrit.wdttpanel.model.AppTab
import com.lebrit.wdttpanel.model.AppThemeMode
import com.lebrit.wdttpanel.model.AppUiState
import com.lebrit.wdttpanel.model.CleanupResult
import com.lebrit.wdttpanel.model.ConnectionStatus
import com.lebrit.wdttpanel.model.CreateUserMode
import com.lebrit.wdttpanel.model.GeneratedLinks
import com.lebrit.wdttpanel.model.HashMode
import com.lebrit.wdttpanel.model.LogsMeta
import com.lebrit.wdttpanel.model.OverviewSummary
import com.lebrit.wdttpanel.model.QwdttProfile
import com.lebrit.wdttpanel.model.ServerProfile
import com.lebrit.wdttpanel.model.UserBulkAction
import com.lebrit.wdttpanel.model.UserHistoryPoint
import com.lebrit.wdttpanel.model.UserSummary
import com.lebrit.wdttpanel.ui.WdttViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private data class AccessPlanInput(
    val months: Int? = 1,
    val expiresAt: Long = calendarMonthsFrom(1),
    val unlimited: Boolean = false,
    val trafficGib: String = "35",
    val trafficUnlimited: Boolean = false,
)

private enum class ExpirationChange(val apiValue: String, val label: String) {
    Keep("keep", "Не менять"),
    AdjustDays("adjust_days", "+/− дни"),
    SetDate("set_date", "Дата"),
    Unlimited("unlimited", "Без срока"),
}

private enum class TrafficChange(val apiValue: String, val label: String) {
    Keep("keep", "Не менять"),
    Add("add", "Добавить"),
    Subtract("subtract", "Убавить"),
    SetBalance("set", "Задать остаток"),
    Unlimited("unlimited", "Безлимит"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannel(this)
        PanelSyncWorker.schedule(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
        val launchImport = importTextFromIntent(intent)
        setContent {
            val viewModel: WdttViewModel = viewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            WdttTheme(themeMode = state.themeMode) {
                LaunchedEffect(launchImport) {
                    if (!launchImport.isNullOrBlank()) viewModel.importProfiles(launchImport)
                }
                LaunchedEffect(state.selectedTab, state.activeServerId, state.activeServer?.deploymentMode) {
                    if (state.selectedTab == AppTab.Users && state.activeServer?.deploymentMode == "legacy") {
                        viewModel.refreshUsers()
                        while (true) {
                            delay(10_000)
                            viewModel.refreshUsers()
                        }
                    }
                }
                LaunchedEffect(state.selectedTab, state.activeServerId, state.activeServer?.deploymentMode) {
                    if (state.attached && state.selectedTab in setOf(AppTab.Dashboard, AppTab.Users)) {
                        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                            while (true) {
                                viewModel.refreshAttachedIfDue()
                                delay(15_000)
                            }
                        }
                    }
                }
                WdttApp(state = state, viewModel = viewModel)
            }
        }
    }

    private fun importTextFromIntent(intent: Intent?): String? =
        when (intent?.action) {
            Intent.ACTION_VIEW -> intent.dataString
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            else -> null
        }
}

@Composable
private fun WdttTheme(themeMode: AppThemeMode, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) {
        AppThemeMode.System -> systemDark
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFF9AC6FF),
            onPrimary = Color(0xFF06325D),
            primaryContainer = Color(0xFF183D66),
            onPrimaryContainer = Color(0xFFD8E9FF),
            secondary = Color(0xFF69DCC9),
            secondaryContainer = Color(0xFF164C47),
            onSecondaryContainer = Color(0xFFCBFAF2),
            tertiary = Color(0xFFFFCD82),
            background = Color(0xFF091624),
            surface = Color(0xFF122235),
            surfaceVariant = Color(0xFF20344A),
            onSurface = Color(0xFFE7F0F8),
            onSurfaceVariant = Color(0xFFB8CADA),
            outlineVariant = Color(0xFF32475D),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF195B9B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD9EBFF),
            onPrimaryContainer = Color(0xFF153652),
            secondary = Color(0xFF14786B),
            secondaryContainer = Color(0xFFD5F5EC),
            onSecondaryContainer = Color(0xFF184D46),
            tertiary = Color(0xFF8F511D),
            background = Color(0xFFF2F6FB),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFE5EDF5),
            onSurface = Color(0xFF142B3E),
            onSurfaceVariant = Color(0xFF435E72),
            outlineVariant = Color(0xFFD0DCE7),
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WdttApp(state: AppUiState, viewModel: WdttViewModel) {
    var showServerDialog by remember { mutableStateOf(false) }
    var editingServer by remember { mutableStateOf<ServerProfile?>(null) }
    var showCreateUser by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserSummary?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message, state.error) {
        val text = state.error ?: state.message
        if (!text.isNullOrBlank()) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = {
                    Column {
                        Text("WDTT Panel", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = state.activeServer?.let { if (state.attached) "${it.name} · attached" else it.name } ?: "Нет активного сервера",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    ServerSwitcher(state = state, onSwitch = viewModel::switchServer)
                    IconButton(
                        onClick = viewModel::refresh,
                        enabled = state.activeServer != null && !state.loading,
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(
                        onClick = {
                            editingServer = null
                            showServerDialog = true
                        },
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить сервер")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val visibleTabs = tabItems().filter {
                    when {
                        state.attached -> it.tab in setOf(AppTab.Dashboard, AppTab.Users, AppTab.Settings, AppTab.Servers)
                        !state.deploymentKnown -> it.tab in setOf(AppTab.Dashboard, AppTab.Servers)
                        else -> true
                    }
                }
                visibleTabs.forEach { item ->
                    NavigationBarItem(
                        selected = state.selectedTab == item.tab,
                        alwaysShowLabel = visibleTabs.size <= 4,
                        colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer),
                        onClick = { viewModel.selectTab(item.tab) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, maxLines = 1) },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.servers.isEmpty() -> EmptyServers(
                    onAdd = {
                        editingServer = null
                        showServerDialog = true
                    },
                )
                state.attached && state.selectedTab == AppTab.Dashboard -> AttachedDashboard(state, viewModel::refresh, viewModel::openAttachedUsers)
                state.attached && state.selectedTab == AppTab.Users -> AttachedUsersScreen(state, viewModel::refresh, viewModel::openAttachedUsers, viewModel::attachedUserAction)
                state.attached && state.selectedTab == AppTab.Settings -> LazyColumn(
                    modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { AppearanceCard(state.themeMode, viewModel::setThemeMode) }
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Подключённый режим", style = MaterialTheme.typography.titleLarge)
                                Text("Системные команды, Telegram, журналы и очистка не предоставляются native API этого сервера. Настройки оформления остаются локальными.")
                            }
                        }
                    }
                }
                !state.deploymentKnown && state.selectedTab != AppTab.Servers -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Режим сервера пока не подтверждён", style = MaterialTheme.typography.titleLarge)
                        Text("Обновите подключение; системные действия скрыты до проверки.")
                        OutlinedButton(onClick = viewModel::refresh, enabled = !state.loading) { Text("Обновить") }
                    }
                }
                state.attached && state.selectedTab !in setOf(AppTab.Dashboard, AppTab.Users, AppTab.Settings, AppTab.Servers) -> AttachedDashboard(state, viewModel::refresh, viewModel::openAttachedUsers)
                state.selectedTab == AppTab.Dashboard -> DashboardScreen(
                    state = state,
                    onSwitch = viewModel::switchServer,
                    onService = viewModel::serviceAction,
                    onAddServer = {
                        editingServer = null
                        showServerDialog = true
                    },
                    onOpenTab = viewModel::selectTab,
                )
                state.selectedTab == AppTab.Users -> UsersScreen(
                    users = state.users,
                    savedHashes = state.vkHashes,
                    activeServer = state.activeServer,
                    favoriteUsers = state.favoriteUsers,
                    userHistory = state.userHistory,
                    onCreate = { showCreateUser = true },
                    onDelete = viewModel::deleteUser,
                    onUnbind = viewModel::unbindUser,
                    onResetTraffic = viewModel::resetTraffic,
                    onAdjustPlan = viewModel::adjustUserPlan,
                    onSetEnabled = viewModel::setUserEnabled,
                    onToggleFavorite = viewModel::toggleFavoriteUser,
                    onBulk = viewModel::bulkUserAction,
                    onBulkEdit = viewModel::updateUsersBulk,
                    onEdit = { editingUser = it },
                    onOpenProfiles = { viewModel.selectTab(AppTab.Profiles) },
                )
                state.selectedTab == AppTab.Profiles -> ProfilesScreen(
                    state = state,
                    onExportProfile = viewModel::exportProfile,
                    onExportSubscription = viewModel::exportSubscription,
                    onImport = viewModel::importProfiles,
                    onLoadHashes = viewModel::loadVkHashes,
                    onAddHashes = viewModel::addVkHashes,
                    onDeleteHash = viewModel::deleteVkHash,
                    onExportHashes = viewModel::exportVkHashes,
                    onImportHashes = viewModel::importVkHashes,
                    onEditUser = { editingUser = it },
                    onDeleteUser = viewModel::deleteUser,
                    onDeleteImportedProfile = viewModel::deleteImportedProfile,
                )
                state.selectedTab == AppTab.Settings -> SettingsScreen(
                    state = state,
                    onThemeMode = viewModel::setThemeMode,
                    onLoadTelegram = viewModel::loadTelegramSettings,
                    onSaveTelegram = viewModel::saveTelegramSettings,
                    onTestTelegram = viewModel::testTelegramSettings,
                    onExportHashes = viewModel::exportVkHashes,
                    onImportHashes = viewModel::importVkHashes,
                    onPreviewCleanup = viewModel::previewCleanup,
                    onApplyCleanup = viewModel::applyCleanup,
                )
                state.selectedTab == AppTab.Logs -> LogsScreen(
                    lines = state.logs,
                    meta = state.logsMeta,
                    onLoad = viewModel::loadLogs,
                )
                state.selectedTab == AppTab.Servers -> ServersScreen(
                    state = state,
                    onAdd = {
                        editingServer = null
                        showServerDialog = true
                    },
                    onEdit = {
                        editingServer = it
                        showServerDialog = true
                    },
                    onDelete = viewModel::deleteServer,
                    onSwitch = viewModel::switchServer,
                    onAlertsChange = viewModel::setServerAlertsEnabled,
                )
            }

            if (state.loading) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    tonalElevation = 3.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Синхронизация", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    state.attachedProfile?.let { profile ->
        if (state.attached) QrDialog(profile, viewModel::clearAttachedProfile)
    }

    if (showServerDialog) {
        ServerDialog(
            server = editingServer,
            onDismiss = { showServerDialog = false },
            onSave = { id, name, url, username, password, insecure, alerts ->
                showServerDialog = false
                viewModel.saveServer(id, name, url, username, password, insecure, alerts)
            },
        )
    }
    if (showCreateUser) {
        CreateUserDialog(
            savedHashes = state.vkHashes,
            onDismiss = { showCreateUser = false },
            onCreateManual = { label, password, hash, ports, plan, disabled ->
                showCreateUser = false
                viewModel.createUser(label, password, hash, ports, plan.months, plan.expiresAt, plan.unlimited, plan.trafficGib, plan.trafficUnlimited, disabled)
            },
            onCreateAuto = { label ->
                showCreateUser = false
                viewModel.createAutoUser(label)
            },
            onCreateBulk = { count, hash, hashMode, labelPrefix, ports, plan, disabled ->
                showCreateUser = false
                viewModel.createUsersBulk(count, hash, hashMode, labelPrefix, ports, plan.months, plan.expiresAt, plan.unlimited, plan.trafficGib, plan.trafficUnlimited, disabled)
            },
        )
    }
    editingUser?.let { user ->
        EditUserDialog(
            user = user,
            savedHashes = state.vkHashes,
            onDismiss = { editingUser = null },
            onSave = { label, password, hash, ports, disabled ->
                editingUser = null
                viewModel.updateUser(user, label, password, hash, ports, disabled)
            },
        )
    }
    state.generatedLinks?.let { links ->
        GeneratedLinksDialog(links = links, onDismiss = viewModel::clearGeneratedLinks)
    }
}

@Composable
private fun ServerSwitcher(state: AppUiState, onSwitch: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    if (state.servers.size < 2) return
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Выбрать сервер")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.servers.forEach { server ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(server.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                server.baseUrl,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSwitch(server.id)
                    },
                    leadingIcon = {
                        Icon(
                            if (server.id == state.activeServerId) Icons.Default.CheckCircle else Icons.Default.Storage,
                            contentDescription = null,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun EmptyServers(onAdd: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        ) {
            Icon(
                Icons.Default.Storage,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(18.dp)
                    .size(38.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text("Серверы не добавлены", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Добавьте панель WDTT, чтобы видеть состояние сервиса, пользователей и журналы.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        Button(onClick = onAdd) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Добавить сервер")
        }
    }
}

@Composable
private fun DashboardScreen(
    state: AppUiState,
    onSwitch: (String) -> Unit,
    onService: (String) -> Unit,
    onAddServer: () -> Unit,
    onOpenTab: (AppTab) -> Unit,
) {
    val overview = state.overview.takeIf { state.activeServer?.lastStatus == ConnectionStatus.Online }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ServerHero(
                activeServer = state.activeServer,
                servers = state.servers,
                overview = overview,
                onSwitch = onSwitch,
                onAddServer = onAddServer,
            )
        }
        item { CommandCenterPanel(state = state, onOpenTab = onOpenTab) }
        item { MetricGrid(overview = overview) }
        item { ResourcePanel(overview = overview) }
        item { ServicePanel(overview = overview, onService = onService) }
        item { HealthPanel(overview = overview) }
    }
}

@Composable
private fun ServerHero(
    activeServer: ServerProfile?,
    servers: List<ServerProfile>,
    overview: OverviewSummary?,
    onSwitch: (String) -> Unit,
    onAddServer: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape,
                    color = if (overview?.serviceActive == true) Color(0xFF16A34A) else MaterialTheme.colorScheme.tertiary,
                ) {
                    Icon(
                        if (overview?.serviceActive == true) Icons.Default.Wifi else Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .padding(14.dp)
                            .size(28.dp),
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        activeServer?.name ?: "WDTT Panel",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        activeServer?.baseUrl ?: "Сервер не выбран",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ConnectionStatusChip(activeServer?.lastStatus ?: ConnectionStatus.Unknown)
            }

            FlowStatusRow {
                if (!activeServer?.version.isNullOrBlank()) {
                    StatusPill(Icons.Default.Security, "v${activeServer?.version}")
                }
                if (!overview?.publicHost.isNullOrBlank()) {
                    StatusPill(Icons.Default.Dns, overview?.publicHost.orEmpty())
                }
                if (!overview?.nat.isNullOrBlank()) {
                    StatusPill(Icons.Default.Tune, overview?.nat.orEmpty())
                }
                if (!overview?.uptime.isNullOrBlank()) {
                    StatusPill(Icons.Default.History, overview?.uptime.orEmpty())
                }
                if ((activeServer?.lastCheckedAt ?: 0L) > 0) {
                    StatusPill(Icons.Default.Refresh, timeLabel(activeServer?.lastCheckedAt ?: 0L))
                }
                if ((activeServer?.lastLatencyMs ?: 0L) > 0) {
                    StatusPill(Icons.Default.Speed, "${activeServer?.lastLatencyMs} ms")
                }
            }

            if (servers.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(servers, key = { it.id }) { server ->
                        FilterChip(
                            selected = server.id == activeServer?.id,
                            onClick = { onSwitch(server.id) },
                            label = { Text(server.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = {
                                Icon(
                                    if (server.id == activeServer?.id) Icons.Default.CheckCircle else Icons.Default.Storage,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )
                    }
                    item {
                        OutlinedButton(onClick = onAddServer) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Сервер")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CommandCenterPanel(state: AppUiState, onOpenTab: (AppTab) -> Unit) {
    val nowSec = System.currentTimeMillis() / 1000L
    val users = state.users
    val attentionCount = users.count { it.needsAttention() }
    val expiringCount = users.count { it.expiresAt in 1..(nowSec + 7L * 86400L) }
    val unboundCount = users.count { !it.bound }
    val offlineServers = state.servers.count { it.lastStatus == ConnectionStatus.Offline }
    val insights = buildList {
        if (state.activeServer?.lastStatus == ConnectionStatus.Online && state.overview?.serviceActive == false) {
            add(DashboardInsight("WDTT", "остановлен", Icons.Default.Warning, InsightTone.Warning))
        }
        if (attentionCount > 0) {
            add(DashboardInsight("Внимание", attentionCount.toString(), Icons.Default.Warning, InsightTone.Warning))
        }
        if (expiringCount > 0) {
            add(DashboardInsight("Истекают", expiringCount.toString(), Icons.Default.History, InsightTone.Warning))
        }
        if (unboundCount > 0) {
            add(DashboardInsight("Без устройства", unboundCount.toString(), Icons.Default.LinkOff, InsightTone.Normal))
        }
        if (offlineServers > 0) {
            add(DashboardInsight("Серверы", "$offlineServers офлайн", Icons.Default.Storage, InsightTone.Warning))
        }
        if (isEmpty()) {
            if (state.activeServer?.lastStatus == ConnectionStatus.Online && state.overview?.serviceActive == true)
                add(DashboardInsight("Состояние", "сервис отвечает", Icons.Default.CheckCircle, InsightTone.Good))
            else add(DashboardInsight("Состояние", "не проверено", Icons.Default.Warning, InsightTone.Normal))
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(Icons.Default.Dashboard, "Центр действий")
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                insights.forEach { insight -> DashboardInsightPill(insight) }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickRouteButton(Icons.Default.Groups, "Люди", "статусы", onClick = { onOpenTab(AppTab.Users) })
                QuickRouteButton(Icons.Default.Key, "Профили", "ссылки", onClick = { onOpenTab(AppTab.Profiles) })
                QuickRouteButton(Icons.Default.Tune, "Очистка", "система", onClick = { onOpenTab(AppTab.Settings) })
                QuickRouteButton(Icons.Default.Terminal, "Логи", "журналы", onClick = { onOpenTab(AppTab.Logs) })
            }
        }
    }
}

@Composable
private fun DashboardInsightPill(insight: DashboardInsight) {
    val color = when (insight.tone) {
        InsightTone.Good -> Color(0xFF16A34A).copy(alpha = 0.12f)
        InsightTone.Warning -> MaterialTheme.colorScheme.tertiaryContainer
        InsightTone.Normal -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val contentColor = when (insight.tone) {
        InsightTone.Good -> Color(0xFF15803D)
        InsightTone.Warning -> MaterialTheme.colorScheme.onTertiaryContainer
        InsightTone.Normal -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(insight.icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(insight.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            Text(insight.value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun QuickRouteButton(icon: ImageVector, label: String, detail: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            Text(detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun MetricGrid(overview: OverviewSummary?) {
    val metrics = listOf(
        Metric("Активные", overview?.let { countPair(it.active,it.total) } ?: "—", Icons.Default.Wifi),
        Metric("Пользователи", overview?.users?.toString() ?: "—", Icons.Default.Groups),
        Metric("Устройства", overview?.let { countPair(it.onlineDevices,it.devices) } ?: "—", Icons.Default.Devices),
        Metric("TX", overview?.uploadGb?.let { "$it GB" } ?: "—", Icons.Default.ArrowUpward),
        Metric("RX", overview?.downloadGb?.let { "$it GB" } ?: "—", Icons.Default.ArrowDownward),
        Metric("NAT", overview?.nat?.ifBlank { "-" } ?: "-", Icons.Default.Dns),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        metrics.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { metric ->
                    MetricTile(metric = metric, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MetricTile(metric: Metric, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
            ) {
                Icon(
                    metric.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(metric.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(metric.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ResourcePanel(overview: OverviewSummary?) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle(Icons.Default.Speed, "Ресурсы")
            ResourceMeter("CPU", overview?.cpuPercent ?: "-", Icons.Default.Speed)
            ResourceMeter("RAM", overview?.memoryPercent ?: "-", Icons.Default.Memory)
            ResourceMeter("Диск", overview?.diskPercent ?: "-", Icons.Default.Storage)
        }
    }
}

@Composable
private fun ResourceMeter(label: String, rawPercent: String, icon: ImageVector) {
    val fraction = percentFraction(rawPercent)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Text(percentLabel(rawPercent), style = MaterialTheme.typography.labelMedium)
        }
        if (rawPercent.replace("%", "").replace(",", ".").trim().toFloatOrNull() != null) {
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
        } else Text("Данные не получены", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ServicePanel(overview: OverviewSummary?, onService: (String) -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(Icons.Default.PowerSettingsNew, "Сервис")
                Spacer(Modifier.weight(1f))
                AssistChip(
                    onClick = {},
                    label = { Text(when(overview?.serviceActive) { true -> "Работает"; false -> "Остановлен"; null -> "Неизвестно" }) },
                    leadingIcon = {
                        Icon(
                            if (overview?.serviceActive == true) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
            FlowStatusRow {
                FilledTonalButton(onClick = { onService("start") }, enabled = overview?.serviceExists == true) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Запуск")
                }
                FilledTonalButton(onClick = { onService("restart") }, enabled = overview?.serviceExists == true) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Рестарт")
                }
                OutlinedButton(onClick = { onService("stop") }, enabled = overview?.serviceExists == true) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Стоп")
                }
            }
        }
    }
}

@Composable
private fun HealthPanel(overview: OverviewSummary?) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(Icons.Default.Security, "Проверки")
            FlowStatusRow {
                HealthPill("systemd", overview?.serviceExists)
                HealthPill("wdtt-server", overview?.binaryExists)
                HealthPill("IPv4 forwarding", overview?.ipForward?.takeIf { it.isNotBlank() }?.let { it == "1" })
                if (!overview?.tlsMode.isNullOrBlank()) StatusPill(Icons.Default.Key, overview?.tlsMode.orEmpty())
                if ((overview?.httpsPort ?: 443) != 443) StatusPill(Icons.Default.Security, "HTTPS ${overview?.httpsPort}")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UsersScreen(
    users: List<UserSummary>,
    savedHashes: List<String>,
    activeServer: ServerProfile?,
    favoriteUsers: Set<String>,
    userHistory: Map<String, List<UserHistoryPoint>>,
    onCreate: () -> Unit,
    onDelete: (UserSummary) -> Unit,
    onUnbind: (UserSummary) -> Unit,
    onResetTraffic: (UserSummary) -> Unit,
    onAdjustPlan: (UserSummary, String, String, Long, String, String, String) -> Unit,
    onSetEnabled: (UserSummary, Boolean) -> Unit,
    onToggleFavorite: (UserSummary) -> Unit,
    onBulk: (UserBulkAction, List<String>, String) -> Unit,
    onBulkEdit: (List<UserSummary>, String, String, String, Boolean, Boolean) -> Unit,
    onEdit: (UserSummary) -> Unit,
    onOpenProfiles: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(UserFilter.All) }
    var sort by remember { mutableStateOf(UserSort.Name) }
    var selectedPasswords by remember { mutableStateOf<Set<String>>(emptySet()) }
    var expandedPasswords by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingDelete by remember { mutableStateOf<UserSummary?>(null) }
    var pendingBulk by remember { mutableStateOf<UserBulkAction?>(null) }
    var qrProfile by remember { mutableStateOf<QwdttProfile?>(null) }
    var showBulkEdit by remember { mutableStateOf(false) }
    var planRequest by remember { mutableStateOf<UserSummary?>(null) }
    var bulkDays by remember { mutableStateOf("30") }

    LaunchedEffect(users) {
        val existing = users.map { it.password }.toSet()
        selectedPasswords = selectedPasswords.filter { it in existing }.toSet()
        expandedPasswords = expandedPasswords.filter { it in existing }.toSet()
    }

    val filteredUsers = remember(users, search, filter, sort, favoriteUsers) {
        users
            .filter { it.matches(search) }
            .filter { user ->
                when (filter) {
                    UserFilter.All -> true
                    UserFilter.Favorites -> user.password in favoriteUsers
                    UserFilter.Attention -> user.needsAttention()
                    UserFilter.Online -> user.activeNow
                    UserFilter.Bound -> user.bound
                    UserFilter.Unbound -> !user.bound
                    UserFilter.Disabled -> user.deactivated
                    UserFilter.Expired -> user.expired
                    UserFilter.Expiring -> user.expiresAt in 1..(System.currentTimeMillis() / 1000 + 7 * 86400)
                    UserFilter.Inactive -> user.lastActivityAt == 0L || user.lastActivityAt < (System.currentTimeMillis() / 1000 - 7 * 86400)
                    UserFilter.HeavyTraffic -> user.totalBytes >= 1024L * 1024L * 1024L
                }
            }
            .let { list ->
                val sorted = when (sort) {
                    UserSort.Name -> list.sortedBy { it.displayName.lowercase() }
                    UserSort.Traffic -> list.sortedByDescending { it.totalBytes }
                    UserSort.Status -> list.sortedWith(compareBy<UserSummary> { !it.activeNow }.thenBy { it.deactivated }.thenBy { it.displayName.lowercase() })
                    UserSort.Activity -> list.sortedWith(compareByDescending<UserSummary> { it.lastActivityAt }.thenBy { it.displayName.lowercase() })
                }
                sorted.sortedWith(
                    compareByDescending<UserSummary> { it.password in favoriteUsers }
                        .thenByDescending { it.needsAttention() },
                )
            }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Пользователи", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${users.count { it.activeNow }} активны · ${users.count { it.needsAttention() }} внимание · ${favoriteUsers.size} избранных",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = onCreate) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Создать")
                }
            }
        }
        item {
            UserQuickSlices(
                users = users,
                favoriteUsers = favoriteUsers,
                filter = filter,
                onFilter = { item ->
                    filter = if (filter == item) UserFilter.All else item
                },
            )
        }
        item {
            UserControls(
                search = search,
                onSearch = { search = it },
                filter = filter,
                onFilter = { filter = it },
                sort = sort,
                onSort = { sort = it },
                shownCount = filteredUsers.size,
                totalCount = users.size,
            )
        }
        if (selectedPasswords.isNotEmpty()) {
            item {
                BulkActionPanel(
                    count = selectedPasswords.size,
                    days = bulkDays,
                    onDays = { bulkDays = it },
                    onAction = { pendingBulk = it },
                    onEdit = { showBulkEdit = true },
                    onClear = { selectedPasswords = emptySet() },
                )
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { selectedPasswords = filteredUsers.map { it.password }.toSet() },
                    enabled = filteredUsers.isNotEmpty(),
                ) {
                    Icon(Icons.Default.SelectAll, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Выбрать")
                }
                OutlinedButton(
                    onClick = { selectedPasswords = emptySet() },
                    enabled = selectedPasswords.isNotEmpty(),
                ) {
                    Icon(Icons.Default.ClearAll, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Снять")
                }
                OutlinedButton(
                    onClick = { expandedPasswords = filteredUsers.map { it.password }.toSet() },
                    enabled = filteredUsers.isNotEmpty(),
                ) {
                    Icon(Icons.Default.ExpandMore, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Развернуть")
                }
                OutlinedButton(
                    onClick = { expandedPasswords = emptySet() },
                    enabled = expandedPasswords.isNotEmpty(),
                ) {
                    Icon(Icons.Default.ExpandLess, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Свернуть")
                }
            }
        }
        if (filteredUsers.isEmpty()) {
            item { EmptyCard("Пользователей по выбранным условиям нет") }
        }
        items(filteredUsers, key = { it.password }) { user ->
            UserCard(
                user = user,
                selected = user.password in selectedPasswords,
                expanded = user.password in expandedPasswords,
                favorite = user.password in favoriteUsers,
                history = userHistory[user.password].orEmpty(),
                connectionProfile = activeServer?.let { ProfileTools.userProfile(it, user) },
                onSelected = { selected ->
                    selectedPasswords = if (selected) {
                        selectedPasswords + user.password
                    } else {
                        selectedPasswords - user.password
                    }
                },
                onToggleExpanded = {
                    expandedPasswords = if (user.password in expandedPasswords) {
                        expandedPasswords - user.password
                    } else {
                        expandedPasswords + user.password
                    }
                },
                onToggleFavorite = { onToggleFavorite(user) },
                onDelete = { pendingDelete = user },
                onUnbind = { onUnbind(user) },
                onResetTraffic = { onResetTraffic(user) },
                onManagePlan = { planRequest = user },
                onSetEnabled = { enabled -> onSetEnabled(user, enabled) },
                onEdit = { onEdit(user) },
                onQr = { qrProfile = it },
                onOpenProfiles = onOpenProfiles,
            )
        }
    }

    pendingDelete?.let { user ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить пользователя") },
            text = { Text("Будут удалены ${user.displayName}, его профиль подключения и привязка устройства. Это действие нельзя отменить.") },
            confirmButton = {
                Button(onClick = {
                    pendingDelete = null
                    onDelete(user)
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Отмена") }
            },
        )
    }
    pendingBulk?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingBulk = null },
            title = { Text(bulkActionTitle(action)) },
            text = { Text("Пользователей: ${selectedPasswords.size}") },
            confirmButton = {
                Button(onClick = {
                    pendingBulk = null
                    val passwords = selectedPasswords.toList()
                    selectedPasswords = emptySet()
                    onBulk(action, passwords, bulkDays)
                }) { Text("Выполнить") }
            },
            dismissButton = {
                TextButton(onClick = { pendingBulk = null }) { Text("Отмена") }
            },
        )
    }
    qrProfile?.let { profile ->
        QrDialog(
            profile = profile,
            onDismiss = { qrProfile = null },
        )
    }
    if (showBulkEdit) {
        val selectedUsers = users.filter { it.password in selectedPasswords }
        BulkEditUsersDialog(
            users = selectedUsers,
            savedHashes = savedHashes,
            onDismiss = { showBulkEdit = false },
            onSave = { vkHash, ports, days, changeExpiration, unlimited ->
                showBulkEdit = false
                selectedPasswords = emptySet()
                onBulkEdit(selectedUsers, vkHash, ports, days, changeExpiration, unlimited)
            },
        )
    }
    planRequest?.let { user ->
        AccessManagementDialog(
            user = user,
            onDismiss = { planRequest = null },
            onSave = { expirationMode, daysDelta, expiresAt, trafficMode, trafficGib, comment ->
                planRequest = null
                onAdjustPlan(user, expirationMode, daysDelta, expiresAt, trafficMode, trafficGib, comment)
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserQuickSlices(
    users: List<UserSummary>,
    favoriteUsers: Set<String>,
    filter: UserFilter,
    onFilter: (UserFilter) -> Unit,
) {
    val nowSec = System.currentTimeMillis() / 1000L
    val slices = listOf(
        UserQuickSlice(UserFilter.Attention, "Внимание", users.count { it.needsAttention() }, Icons.Default.Warning),
        UserQuickSlice(UserFilter.Online, "Онлайн", users.count { it.activeNow }, Icons.Default.Wifi),
        UserQuickSlice(UserFilter.Favorites, "Избранные", users.count { it.password in favoriteUsers }, Icons.Default.Star),
        UserQuickSlice(UserFilter.Expiring, "Истекают", users.count { it.expiresAt in 1..(nowSec + 7 * 86400L) }, Icons.Default.History),
        UserQuickSlice(UserFilter.HeavyTraffic, "Трафик", users.count { it.totalBytes >= 1024L * 1024L * 1024L }, Icons.Default.Speed),
        UserQuickSlice(UserFilter.Unbound, "Без устройства", users.count { !it.bound }, Icons.Default.LinkOff),
    )
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Text("Быстрый обзор", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                slices.forEach { slice ->
                    UserQuickSliceCard(
                        slice = slice,
                        selected = filter == slice.filter,
                        onClick = { onFilter(slice.filter) },
                    )
                }
            }
        }
    }
}

@Composable
private fun UserQuickSliceCard(
    slice: UserQuickSlice,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val content = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = Modifier
            .width(126.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = container,
        contentColor = content,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)) else null,
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(slice.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(slice.label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(slice.count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserControls(
    search: String,
    onSearch: (String) -> Unit,
    filter: UserFilter,
    onFilter: (UserFilter) -> Unit,
    sort: UserSort,
    onSort: (UserSort) -> Unit,
    shownCount: Int,
    totalCount: Int,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = search,
                onValueChange = onSearch,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Поиск") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
            )
            Text(
                "Показано $shownCount из $totalCount",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UserFilter.entries.forEach { item ->
                    FilterChip(
                        selected = filter == item,
                        onClick = { onFilter(item) },
                        label = { Text(item.label) },
                    )
                }
                DropdownSelector(
                    selected = sort,
                    options = UserSort.entries.toList(),
                    optionLabel = { it.label },
                    leadingIcon = Icons.Default.FilterList,
                    onSelected = onSort,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BulkActionPanel(
    count: Int,
    days: String,
    onDays: (String) -> Unit,
    onAction: (UserBulkAction) -> Unit,
    onEdit: () -> Unit,
    onClear: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Выбрано: $count", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onClear) { Text("Снять") }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = days,
                    onValueChange = onDays,
                    modifier = Modifier.width(108.dp),
                    label = { Text("Дней") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                FilledTonalButton(onClick = { onAction(UserBulkAction.SetExpiration) }) {
                    Icon(Icons.Default.History, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Срок")
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Редакт.")
                }
                BulkButton(Icons.Default.CheckCircle, "Вкл", UserBulkAction.Activate, onAction)
                BulkButton(Icons.Default.PowerSettingsNew, "Выкл", UserBulkAction.Deactivate, onAction)
                BulkButton(Icons.Default.RestartAlt, "Трафик", UserBulkAction.ResetTraffic, onAction)
                BulkButton(Icons.Default.LinkOff, "Отвязать", UserBulkAction.Unbind, onAction)
                BulkButton(Icons.Default.Delete, "Удалить", UserBulkAction.Delete, onAction)
            }
        }
    }
}

@Composable
private fun BulkButton(icon: ImageVector, label: String, action: UserBulkAction, onAction: (UserBulkAction) -> Unit) {
    OutlinedButton(onClick = { onAction(action) }) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserCard(
    user: UserSummary,
    selected: Boolean,
    expanded: Boolean,
    favorite: Boolean,
    history: List<UserHistoryPoint>,
    connectionProfile: QwdttProfile?,
    onSelected: (Boolean) -> Unit,
    onToggleExpanded: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onUnbind: () -> Unit,
    onResetTraffic: () -> Unit,
    onManagePlan: () -> Unit,
    onSetEnabled: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onQr: (QwdttProfile) -> Unit,
    onOpenProfiles: () -> Unit,
) {
    val context = LocalContext.current
    var showPassword by remember(user.password) { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpanded),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Checkbox(checked = selected, onCheckedChange = onSelected)
                Column(Modifier.weight(1f)) {
                    Text(user.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    UserMiniIndicators(user = user, favorite = favorite)
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (favorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = if (favorite) "Убрать из избранного" else "В избранное",
                        tint = if (favorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onToggleExpanded) {
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Свернуть" else "Развернуть",
                    )
                }
            }

            if (expanded) {
                HorizontalDivider()

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Пароль", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "••••••••",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        TextButton(onClick = { showPassword = true }) { Text("Показать") }
                        FilledIconButton(onClick = {
                            copySensitiveText(context, user.password)
                            Toast.makeText(context, "Пароль скопирован", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Скопировать пароль")
                        }
                    }
                }

                FlowStatusRow {
                    UserStatusPill(user)
                    if (favorite) StatusPill(Icons.Default.Star, "Избранный")
                    if (user.bound) StatusPill(Icons.Default.Devices, "Привязан")
                    if (user.deviceIp.isNotBlank()) StatusPill(Icons.Default.Dns, user.deviceIp)
                    if (user.expired) StatusPill(Icons.Default.Warning, "Истёк")
                    if (user.deactivated) StatusPill(Icons.Default.PowerSettingsNew, "Отключён")
                    user.attentionReason()?.let { StatusPill(Icons.Default.Warning, it) }
                }

                connectionProfile?.let { profile ->
                    UserConnectionPanel(
                        profile = profile,
                        onQr = { onQr(profile) },
                        onOpenProfiles = onOpenProfiles,
                    )
                }

                StatusExplanationCard(user = user, history = history)

                UserTrafficBreakdown(user)

                if (user.trafficManaged && !user.trafficUnlimited) {
                    LinearProgressIndicator(
                        progress = { user.quotaPercent / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (user.quotaPercent >= 100) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "Осталось ${formatBytes(user.trafficRemainingBytes)} из ${formatBytes(user.trafficLimitBytes)} · ${user.quotaPercent}% использовано",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (user.quotaPercent >= 80) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(Icons.Default.History, "Срок ${expirationLabel(user.expiresAt)}")
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (user.ports.isNotBlank()) CopyablePill(Icons.Default.Tune, user.ports)
                    if (user.vkHash.isNotBlank()) AssistChip(onClick = { copySensitiveText(context, user.vkHash); Toast.makeText(context, "VK-хеш скопирован", Toast.LENGTH_SHORT).show() }, label = { Text("Копировать VK-хеш") }, leadingIcon = { Icon(Icons.Default.Key, null, modifier = Modifier.size(18.dp)) })
                    StatusPill(Icons.Default.History, activityLabel(user.lastActivityAt))
                    if (user.lastHandshake > 0 && user.lastHandshake != user.lastActivityAt) {
                        StatusPill(Icons.Default.Refresh, handshakeLabel(user.lastHandshake))
                    }
                }

                UserHistoryPanel(history)

                HorizontalDivider()

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onManagePlan) {
                        Icon(Icons.Default.Tune, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Срок и трафик")
                    }
                    OutlinedButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Данные пользователя")
                    }
                    if (user.personalUrl.isNotBlank()) {
                        TextButton(onClick = {
                            copySensitiveText(context, user.personalUrl)
                            Toast.makeText(context, "Личная ссылка скопирована", Toast.LENGTH_SHORT).show()
                        }) { Text("Личная ссылка") }
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { onSetEnabled(user.deactivated) }) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (user.deactivated) "Включить" else "Отключить")
                    }
                    TextButton(onClick = onUnbind, enabled = user.bound) {
                        Icon(Icons.Default.LinkOff, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Отвязать")
                    }
                    TextButton(onClick = onResetTraffic) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Сбросить счётчики")
                    }
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(6.dp))
                        Text("Удалить", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
    if (showPassword) GeneratedLinksDialog(GeneratedLinks("Пароль пользователя", user.password)) { showPassword = false }
}

@Composable
private fun ProfilesScreen(
    state: AppUiState,
    onExportProfile: (QwdttProfile, String) -> Unit,
    onExportSubscription: () -> Unit,
    onImport: (String) -> Unit,
    onLoadHashes: () -> Unit,
    onAddHashes: (String) -> Unit,
    onDeleteHash: (String) -> Unit,
    onExportHashes: () -> Unit,
    onImportHashes: (String) -> Unit,
    onEditUser: (UserSummary) -> Unit,
    onDeleteUser: (UserSummary) -> Unit,
    onDeleteImportedProfile: (QwdttProfile) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var showImport by remember { mutableStateOf(false) }
    var qrProfile by remember { mutableStateOf<QwdttProfile?>(null) }
    var hashInput by remember { mutableStateOf("") }
    var profileSearch by remember { mutableStateOf("") }
    var expandedProfiles by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingDelete by remember { mutableStateOf<QwdttProfile?>(null) }
    LaunchedEffect(state.activeServerId) {
        if (state.activeServer != null) onLoadHashes()
    }
    val localProfiles = state.activeServer?.let { server ->
        state.users.map { ProfileTools.userProfile(server, it) }
    }.orEmpty()
    val subscription = state.qwdttSubscription
    val profiles = (subscription?.profiles ?: localProfiles) + state.importedProfiles
    val userByPassword = state.users.associateBy { it.password }
    val filteredProfiles = remember(profiles, profileSearch, userByPassword) {
        profiles.filter { profile -> profile.matchesProfileSearch(profileSearch, userByPassword[profile.password]) }
    }
    LaunchedEffect(profiles) {
        val existing = profiles.map { it.profileKey() }.toSet()
        expandedProfiles = expandedProfiles.filter { it in existing }.toSet()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("qWDTT профили", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${profiles.size} профилей · ${state.vkHashes.size} VK-хешей",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { showImport = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Импорт")
                }
            }
        }
        item {
            SubscriptionCard(
                subscription = subscription,
                profileCount = profiles.size,
                endpoint = state.activeServer?.let { "${it.baseUrl.trimEnd('/')}/api/v1/qwdtt/subscription" }.orEmpty(),
                onExport = onExportSubscription,
                onCopyEndpoint = { endpoint ->
                    clipboard.setText(AnnotatedString(endpoint))
                },
            )
        }
        item {
            VkHashPanel(
                hashes = state.vkHashes,
                users = state.users,
                value = hashInput,
                onValue = { hashInput = it },
                onAdd = {
                    onAddHashes(hashInput)
                    hashInput = ""
                },
                onDelete = onDeleteHash,
                onExport = onExportHashes,
                onImport = onImportHashes,
            )
        }
        if (profiles.isNotEmpty()) {
            item {
                ProfileListControls(
                    search = profileSearch,
                    onSearch = { profileSearch = it },
                    shown = filteredProfiles.size,
                    total = profiles.size,
                    canCollapse = expandedProfiles.isNotEmpty(),
                    onExpand = { expandedProfiles = filteredProfiles.map { it.profileKey() }.toSet() },
                    onCollapse = { expandedProfiles = emptySet() },
                )
            }
        }
        if (profiles.isEmpty()) {
            item { EmptyCard("Профилей пока нет") }
        } else if (filteredProfiles.isEmpty()) {
            item { EmptyCard("По такому поиску профилей нет") }
        }
        items(filteredProfiles, key = { it.profileKey() }) { profile ->
            val key = profile.profileKey()
            QwdttProfileCard(
                profile = profile,
                user = userByPassword[profile.password],
                expanded = key in expandedProfiles,
                onToggleExpanded = {
                    expandedProfiles = if (key in expandedProfiles) {
                        expandedProfiles - key
                    } else {
                        expandedProfiles + key
                    }
                },
                onExport = { format -> onExportProfile(profile, format) },
                onQr = { qrProfile = profile },
                onEditUser = onEditUser,
                onDelete = if (userByPassword[profile.password] != null || profile.source == "import") {
                    { pendingDelete = profile }
                } else {
                    null
                },
            )
        }
    }

    if (showImport) {
        ImportProfilesDialog(
            clipboardText = clipboard.getText()?.text.orEmpty(),
            onDismiss = { showImport = false },
            onImport = {
                showImport = false
                onImport(it)
            },
        )
    }
    qrProfile?.let { profile ->
        QrDialog(
            profile = profile,
            onDismiss = { qrProfile = null },
        )
    }
    pendingDelete?.let { profile ->
        val user = userByPassword[profile.password]
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(if (user != null) "Удалить профиль и пользователя?" else "Удалить импортированный профиль?") },
            text = {
                Text(
                    if (user != null) {
                        "Профиль ${profile.name} создаётся из пользователя ${user.displayName}. Будут удалены пользователь, его профиль и привязка устройства."
                    } else {
                        "Профиль ${profile.name} будет удалён только из приложения."
                    },
                )
            },
            confirmButton = {
                Button(onClick = {
                    pendingDelete = null
                    if (user != null) onDeleteUser(user) else onDeleteImportedProfile(profile)
                }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Отмена") } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileListControls(
    search: String,
    onSearch: (String) -> Unit,
    shown: Int,
    total: Int,
    canCollapse: Boolean,
    onExpand: () -> Unit,
    onCollapse: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = search,
                onValueChange = onSearch,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Поиск профиля") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Показано $shown из $total",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onExpand, enabled = shown > 0) {
                    Icon(Icons.Default.ExpandMore, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Развернуть найденные")
                }
                OutlinedButton(onClick = onCollapse, enabled = canCollapse) {
                    Icon(Icons.Default.ExpandLess, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Свернуть")
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: AppUiState,
    onThemeMode: (AppThemeMode) -> Unit,
    onLoadTelegram: () -> Unit,
    onSaveTelegram: (Boolean, String, String) -> Unit,
    onTestTelegram: () -> Unit,
    onExportHashes: () -> Unit,
    onImportHashes: (String) -> Unit,
    onPreviewCleanup: (String, List<String>) -> Unit,
    onApplyCleanup: (String, List<String>) -> Unit,
) {
    LaunchedEffect(state.activeServerId) {
        if (state.activeServer != null) onLoadTelegram()
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("Настройки", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    state.activeServer?.name ?: "Нет активного сервера",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            AppearanceCard(
                themeMode = state.themeMode,
                onThemeMode = onThemeMode,
            )
        }
        item {
            TelegramSettingsCard(
                settings = state.telegram,
                onRefresh = onLoadTelegram,
                onSave = onSaveTelegram,
                onTest = onTestTelegram,
            )
        }
        item {
            VkHashTransferCard(
                count = state.vkHashes.size,
                onExport = onExportHashes,
                onImport = onImportHashes,
            )
        }
        item {
            CleanupCard(
                result = state.cleanup,
                onPreview = onPreviewCleanup,
                onApply = onApplyCleanup,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceCard(
    themeMode: AppThemeMode,
    onThemeMode: (AppThemeMode) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(Icons.Default.Tune, "Внешний вид")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onThemeMode(mode) },
                        label = { Text(mode.label) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TelegramSettingsCard(
    settings: com.lebrit.wdttpanel.model.TelegramSettings,
    onRefresh: () -> Unit,
    onSave: (Boolean, String, String) -> Unit,
    onTest: () -> Unit,
) {
    var enabled by remember(settings.enabled) { mutableStateOf(settings.enabled) }
    var adminId by remember(settings.adminId) { mutableStateOf(settings.adminId) }
    var botToken by remember(settings.botTokenSet, settings.botTokenHint) { mutableStateOf("") }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionTitle(Icons.Default.Tune, "Telegram-бот WDTT")
                    Text(
                        if (settings.enabled) "Бот включён для Admin ID ${settings.adminId}" else "Бот выключен",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                }
            }
            ToggleRow(label = "Включить Telegram-бота", checked = enabled, onChecked = { enabled = it })
            OutlinedTextField(
                value = adminId,
                onValueChange = { adminId = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Admin ID") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            OutlinedTextField(
                value = botToken,
                onValueChange = { botToken = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Bot Token") },
                placeholder = {
                    Text(if (settings.botTokenSet) "Сохранён: ${settings.botTokenHint}" else "123456:ABC...")
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
            )
            FlowStatusRow {
                HealthPill("Token", settings.botTokenSet)
                HealthPill("WDTT", settings.serviceActive)
                HealthPill("Бот", settings.enabled)
            }
            FlowStatusRow {
                Button(onClick = { onSave(enabled, adminId.trim(), botToken.trim()) }) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Сохранить")
                }
                OutlinedButton(
                    onClick = onTest,
                    enabled = settings.enabled && settings.botTokenSet && settings.adminId.isNotBlank(),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Тест")
                }
            }
        }
    }
}

@Composable
private fun VkHashTransferCard(
    count: Int,
    onExport: () -> Unit,
    onImport: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var showImport by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(Icons.Default.Key, "Перенос VK-хешей")
            Text(
                "$count хешей в библиотеке активного сервера",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowStatusRow {
                FilledTonalButton(onClick = onExport) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Экспорт")
                }
                OutlinedButton(onClick = { showImport = true }) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Импорт")
                }
            }
        }
    }
    if (showImport) {
        ImportTextDialog(
            title = "Импорт VK-хешей",
            label = "JSON из другой WDTT Panel",
            clipboardText = clipboard.getText()?.text.orEmpty(),
            onDismiss = { showImport = false },
            onImport = {
                showImport = false
                onImport(it)
            },
        )
    }
}

@Composable
private fun CleanupCard(
    result: CleanupResult?,
    onPreview: (String, List<String>) -> Unit,
    onApply: (String, List<String>) -> Unit,
) {
    var keepDays by remember { mutableStateOf("14") }
    var serviceLogs by remember { mutableStateOf(true) }
    var journal by remember { mutableStateOf(true) }
    var packageCache by remember { mutableStateOf(true) }
    var failedUnits by remember { mutableStateOf(false) }
    var confirmApply by remember { mutableStateOf(false) }
    fun targets(): List<String> = buildList {
        if (serviceLogs) add("service_logs")
        if (journal) add("journal")
        if (packageCache) add("package_cache")
        if (failedUnits) add("failed_units")
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(Icons.Default.Delete, "Безопасная очистка")
            Text(
                "Журналы, systemd journal, кэш пакетов Ubuntu/Linux и failed-units. Пользователи, backup, сертификаты и настройки не затрагиваются.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = keepDays,
                onValueChange = { keepDays = it.filter(Char::isDigit).take(3) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Хранить systemd journal, дней") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            ToggleRow("Журналы служб панели", serviceLogs) { serviceLogs = it }
            ToggleRow("Systemd journal", journal) { journal = it }
            ToggleRow("Кэш пакетов Ubuntu/Linux", packageCache) { packageCache = it }
            ToggleRow("Сбросить failed-units", failedUnits) { failedUnits = it }
            FlowStatusRow {
                OutlinedButton(onClick = { onPreview(keepDays, targets()) }) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Оценить")
                }
                Button(onClick = { confirmApply = true }) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Очистить")
                }
            }
            CleanupResultView(result)
        }
    }
    if (confirmApply) {
        AlertDialog(
            onDismissRequest = { confirmApply = false },
            title = { Text("Очистить сервер") },
            text = { Text("Будут очищены только выбранные безопасные разделы. Пользователи, резервные копии, сертификаты и настройки останутся.") },
            confirmButton = {
                Button(onClick = {
                    confirmApply = false
                    onApply(keepDays, targets())
                }) { Text("Очистить") }
            },
            dismissButton = {
                TextButton(onClick = { confirmApply = false }) { Text("Отмена") }
            },
        )
    }
}

@Composable
private fun CleanupResultView(result: CleanupResult?) {
    if (result == null) {
        Text(
            "Сначала выполните оценку очистки.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowStatusRow {
            StatusPill(
                Icons.Default.Storage,
                if (result.applied) "Освобождено ${formatBytes(result.estimatedFreedBytes)}" else "Можно очистить ${formatBytes(result.estimatedFreedBytes)}",
            )
            StatusPill(Icons.Default.History, "${result.keepDays} дней journal")
            StatusPill(Icons.Default.CheckCircle, if (result.applied) "Очищено" else "Оценка")
        }
        result.items.forEach { item ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(cleanupTargetLabel(item.target), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        cleanupItemSummary(item, result.applied),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun cleanupTargetLabel(value: String): String =
    when (value) {
        "service_logs" -> "Журналы служб"
        "journal" -> "Systemd journal"
        "package_cache" -> "Кэш пакетов"
        "failed_units" -> "Failed-units"
        else -> value
    }

private fun cleanupItemSummary(item: com.lebrit.wdttpanel.model.CleanupItem, applied: Boolean): String =
    when (item.target) {
        "service_logs" -> {
            val existing = item.files.count { it.exists }
            val cleared = item.files.count { it.cleared }
            val skipped = item.files.count { it.skipped || it.error.isNotBlank() }
            val problem = item.files.firstOrNull { it.skipped || it.error.isNotBlank() }
            buildList {
                add(if (applied) "освобождено ${formatBytes(item.freedBytes)}" else "можно очистить ${formatBytes(item.freedBytes)}")
                if (applied && item.remainingBytes >= 0) add("осталось ${formatBytes(item.remainingBytes)}")
                add("файлов: $existing")
                if (cleared > 0) add("очищено: $cleared")
                if (skipped > 0) add("пропущено: $skipped")
                if (item.error.isNotBlank()) add(item.error)
                problem?.let {
                    add("${it.name}: ${(it.error.ifBlank { it.warning }).ifBlank { "нет доступа" }}")
                }
            }.joinToString(" · ")
        }
        "package_cache" -> item.error.ifBlank {
            buildList {
                add(if (applied) "освобождено ${formatBytes(item.freedBytes)}" else "можно очистить ${formatBytes(item.freedBytes)}")
                if (applied && item.remainingBytes >= 0) add("осталось ${formatBytes(item.remainingBytes)}")
                if (item.command.isNotBlank()) add(item.command)
            }.joinToString(" · ")
        }
        "journal" -> item.error.ifBlank {
            if (!item.available) {
                item.detail.ifBlank { "Недоступно" }
            } else {
                buildList {
                    add(if (applied) "освобождено ${formatBytes(item.freedBytes)}" else "можно очистить ${formatBytes(item.freedBytes)}")
                    if (applied && item.remainingBytes >= 0) add("осталось ${formatBytes(item.remainingBytes)}")
                    if (item.detail.isNotBlank()) add(item.detail)
                }.joinToString(" · ").ifBlank { "Готово" }
            }
        }
        "failed_units" -> item.error.ifBlank { if (item.available) "Готово" else "Недоступно" }
        else -> formatBytes(item.freedBytes)
    }

@Composable
private fun SubscriptionCard(
    subscription: com.lebrit.wdttpanel.model.QwdttSubscription?,
    profileCount: Int,
    endpoint: String,
    onExport: () -> Unit,
    onCopyEndpoint: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(Icons.Default.Article, "JSON-подписка")
            Text(
                subscription?.name ?: "Локальная подписка",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            FlowStatusRow {
                StatusPill(Icons.Default.Groups, "$profileCount профилей")
                if ((subscription?.trafficUsedMb ?: 0.0) > 0) StatusPill(Icons.Default.Speed, "%.1f MB".format(Locale.US, subscription?.trafficUsedMb))
                if (!subscription?.updatedAt.isNullOrBlank()) StatusPill(Icons.Default.History, subscription?.updatedAt.orEmpty())
            }
            if (endpoint.isNotBlank()) {
                Text(endpoint, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onExport) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("JSON")
                }
                OutlinedButton(onClick = { onCopyEndpoint(endpoint) }, enabled = endpoint.isNotBlank()) {
                    Icon(Icons.Default.LinkOff, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("URL")
                }
            }
        }
    }
}

@Composable
private fun VkHashPanel(
    hashes: List<String>,
    users: List<UserSummary>,
    value: String,
    onValue: (String) -> Unit,
    onAdd: () -> Unit,
    onDelete: (String) -> Unit,
    onExport: () -> Unit,
    onImport: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showImport by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<String?>(null) }
    var hashFilter by remember { mutableStateOf("") }
    val usageByHash = remember(hashes, users) {
        hashes.associateWith { hash ->
            users.count { user -> splitHashes(user.vkHash).contains(hash) }
        }
    }
    val filteredHashes = remember(hashes, hashFilter) {
        if (hashFilter.isBlank()) hashes else hashes.filter { it.contains(hashFilter.trim(), ignoreCase = true) }
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(Icons.Default.Key, "VK-хеши")
            OutlinedTextField(
                value = value,
                onValueChange = onValue,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Хеши или vk.com/call/join/...") },
                singleLine = false,
                minLines = 2,
            )
            FlowStatusRow {
                Button(onClick = onAdd, enabled = value.isNotBlank()) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Добавить")
                }
                FilledTonalButton(onClick = onExport) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Экспорт")
                }
                OutlinedButton(onClick = { showImport = true }) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Импорт")
                }
            }
            if (hashes.isEmpty()) {
                Text(
                    "Библиотека пока пуста",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                OutlinedTextField(
                    value = hashFilter,
                    onValueChange = { hashFilter = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Поиск в библиотеке") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                )
                Text(
                    "Показано ${filteredHashes.size} из ${hashes.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = {
                    clipboard.setText(AnnotatedString(filteredHashes.joinToString("\n")))
                    Toast.makeText(context, "Список скопирован", Toast.LENGTH_SHORT).show()
                }, enabled = filteredHashes.isNotEmpty()) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Копировать список")
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredHashes.forEach { hash ->
                        HashLibraryRow(
                            hash = hash,
                            usageCount = usageByHash[hash] ?: 0,
                            onCopy = {
                                clipboard.setText(AnnotatedString(hash))
                                Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
                            },
                            onDelete = { pendingDelete = hash },
                        )
                    }
                }
                if (filteredHashes.isEmpty()) {
                    Text(
                        "По такому фильтру хешей нет",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
    if (showImport) {
        ImportTextDialog(
            title = "Импорт VK-хешей",
            label = "JSON из экспорта WDTT Panel",
            clipboardText = clipboard.getText()?.text.orEmpty(),
            onDismiss = { showImport = false },
            onImport = {
                showImport = false
                onImport(it)
            },
        )
    }
    pendingDelete?.let { hash ->
        val usageCount = usageByHash[hash] ?: 0
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить VK-хеш") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(hash, fontFamily = FontFamily.Monospace)
                    if (usageCount > 0) {
                        Text(
                            "Этот хеш назначен пользователям: $usageCount. Удаление уберёт его только из библиотеки, у пользователей он останется до редактирования.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    pendingDelete = null
                    onDelete(hash)
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Отмена") }
            },
        )
    }
}

@Composable
private fun HashLibraryRow(
    hash: String,
    usageCount: Int,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 6.dp, end = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    hash,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (usageCount > 0) "Используется у пользователей: $usageCount" else "Не используется",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (usageCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onCopy, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Скопировать VK-хеш")
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить VK-хеш", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun QwdttProfileCard(
    profile: QwdttProfile,
    user: UserSummary?,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onExport: (String) -> Unit,
    onQr: () -> Unit,
    onEditUser: (UserSummary) -> Unit,
    onDelete: (() -> Unit)?,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpanded),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(profile.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                user?.let { UserStatusPill(it) }
                IconButton(onClick = onToggleExpanded) {
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Свернуть" else "Развернуть",
                    )
                }
            }
            if (expanded) {
                HorizontalDivider()
                FlowStatusRow {
                    CopyablePill(Icons.Default.Dns, profile.peer)
                    StatusPill(Icons.Default.Tune, "${profile.workers} потоков")
                    StatusPill(Icons.Default.Storage, "Локальный ${profile.port}")
                    profile.rawPort?.let { StatusPill(Icons.Default.Tune, "Raw $it") }
                    profile.directPort?.let { StatusPill(Icons.Default.Tune, "Direct $it") }
                    if (profile.hashes.isNotBlank()) StatusPill(Icons.Default.Key, "VK-хеш задан")
                    if (user != null) StatusPill(Icons.Default.Speed, formatBytes(user.totalBytes))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { onExport("qwdtt") }) { Text("qwdtt://") }
                    OutlinedButton(onClick = { onExport("wdtt") }) { Text("wdtt://") }
                    IconButton(onClick = { onExport("json") }) { Icon(Icons.Default.Article, contentDescription = "JSON") }
                    IconButton(onClick = onQr) { Icon(Icons.Default.Security, contentDescription = "QR") }
                    if (user != null) {
                        OutlinedButton(onClick = { onEditUser(user) }) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Пользователь")
                        }
                    }
                    if (onDelete != null) {
                        TextButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text("Удалить профиль", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportProfilesDialog(
    clipboardText: String,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    var text by remember { mutableStateOf(clipboardText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Импорт профилей") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 320.dp),
                label = { Text("wdtt://, qwdtt://, JSON, Base64 или QR-текст") },
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            )
        },
        confirmButton = {
            Button(onClick = { onImport(text) }, enabled = text.isNotBlank()) { Text("Импорт") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
private fun ImportTextDialog(
    title: String,
    label: String,
    clipboardText: String,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    var text by remember { mutableStateOf(clipboardText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 320.dp),
                label = { Text(label) },
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            )
        },
        confirmButton = {
            Button(onClick = { onImport(text) }, enabled = text.isNotBlank()) {
                Icon(Icons.Default.ArrowDownward, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Импорт")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
private fun QrDialog(profile: QwdttProfile, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val link = remember(profile) { ProfileTools.qwdttLink(profile) }
    val bitmap = remember(link) { runCatching { ProfileTools.qrBitmap(link) }.getOrNull() }
    AlertDialog(
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        onDismissRequest = onDismiss,
        title = { Text(profile.name) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (bitmap != null) Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "QR подключения",
                    modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                ) else Text("QR не помещается. Скопируйте ссылку.")
                Text(profile.peer, style = MaterialTheme.typography.bodyMedium)
                profile.rawPort?.let { Text("Raw: $it. В qWDTT выберите Raw; для нестандартного порта включите ручные порты.", style = MaterialTheme.typography.bodySmall) }
                profile.directPort?.let { Text("Direct: $it", style = MaterialTheme.typography.bodySmall) }
                Text("QR и ссылка содержат личные данные подключения. Передавайте только владельцу профиля.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FilledTonalButton(onClick = { copySensitiveText(context, link); Toast.makeText(context, "Ссылка скопирована", Toast.LENGTH_SHORT).show() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ContentCopy, null); Spacer(Modifier.width(8.dp)); Text("Копировать qWDTT")
                }
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage("net.qwdtt.client")) }
                        .onFailure { copySensitiveText(context, link); Toast.makeText(context, "Клиент не найден, ссылка скопирована", Toast.LENGTH_SHORT).show() }
                }, modifier = Modifier.fillMaxWidth()) { Text("Открыть в qWDTT") }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogsScreen(lines: List<String>, meta: LogsMeta, onLoad: (String, Int) -> Unit) {
    var source by remember(meta.source) { mutableStateOf(meta.source) }
    var limit by remember { mutableStateOf(500) }
    var filter by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val filtered = remember(lines, filter) {
        if (filter.isBlank()) lines else lines.filter { it.contains(filter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Журналы", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${meta.title}: ${filtered.size}/${lines.size} строк",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { onLoad(source, limit) }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Загрузить")
                }
                IconButton(onClick = { clipboard.setText(AnnotatedString(filtered.joinToString("\n"))) }, enabled = filtered.isNotEmpty()) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Скопировать")
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownSelector(
                            selected = source,
                            options = logSources.map { it.value },
                            optionLabel = { value -> logSources.first { it.value == value }.label },
                            leadingIcon = Icons.Default.Article,
                            onSelected = {
                                source = it
                                onLoad(it, limit)
                            },
                        )
                        DropdownSelector(
                            selected = limit,
                            options = listOf(300, 500, 1000, 2000),
                            optionLabel = { "$it строк" },
                            leadingIcon = Icons.Default.FilterList,
                            onSelected = {
                                limit = it
                                onLoad(source, it)
                            },
                        )
                    }
                    OutlinedTextField(
                        value = filter,
                        onValueChange = { filter = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Фильтр") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                    )
                    if (meta.units.isNotEmpty()) {
                        FlowStatusRow {
                            meta.units.forEach { unit ->
                                HealthPill(unit.unit, unit.active)
                            }
                        }
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item { EmptyCard("Нет строк журнала") }
        }
        items(filtered) { line ->
            LogLine(line)
        }
    }
}

@Composable
private fun LogLine(line: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = line,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
private fun ServersScreen(
    state: AppUiState,
    onAdd: () -> Unit,
    onEdit: (ServerProfile) -> Unit,
    onDelete: (String) -> Unit,
    onSwitch: (String) -> Unit,
    onAlertsChange: (String, Boolean) -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<ServerProfile?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Серверы", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${state.servers.count { it.lastStatus == ConnectionStatus.Online }} онлайн · ${state.servers.size} всего",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = onAdd) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Добавить")
                }
            }
        }
        items(state.servers, key = { it.id }) { server ->
            ServerCard(
                server = server,
                active = server.id == state.activeServerId,
                onEdit = { onEdit(server) },
                onDelete = { pendingDelete = server },
                onSwitch = { onSwitch(server.id) },
                onAlertsChange = { enabled -> onAlertsChange(server.id, enabled) },
            )
        }
    }

    pendingDelete?.let { server ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить сервер") },
            text = { Text(server.name) },
            confirmButton = {
                Button(onClick = {
                    pendingDelete = null
                    onDelete(server.id)
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Отмена") }
            },
        )
    }
}

@Composable
private fun ServerCard(
    server: ServerProfile,
    active: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSwitch: () -> Unit,
    onAlertsChange: (Boolean) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    if (server.lastStatus == ConnectionStatus.Online) Icons.Default.Wifi else Icons.Default.Storage,
                    contentDescription = null,
                    tint = if (server.lastStatus == ConnectionStatus.Online) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary,
                )
                Column(Modifier.weight(1f)) {
                    Text(server.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(server.baseUrl, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (active) Icon(Icons.Default.CheckCircle, contentDescription = "Активный")
            }
            FlowStatusRow {
                ConnectionStatusChip(server.lastStatus)
                if (server.version.isNotBlank()) StatusPill(Icons.Default.Security, "v${server.version}")
                if (server.allowInsecureTls) StatusPill(Icons.Default.Warning, "Self-signed TLS")
                if (!server.alertsEnabled) StatusPill(Icons.Default.NotificationsOff, "Уведомления выкл.")
                if (server.lastCheckedAt > 0) StatusPill(Icons.Default.History, timeLabel(server.lastCheckedAt))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Уведомления о проблемах", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Сервер недоступен или WDTT остановлен",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = server.alertsEnabled, onCheckedChange = onAlertsChange)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledTonalButton(onClick = onSwitch, enabled = !active) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Активировать")
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Изменить") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Удалить") }
            }
        }
    }
}

@Composable
private fun ServerDialog(
    server: ServerProfile?,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, String, String, Boolean, Boolean) -> Unit,
) {
    var name by remember(server?.id) { mutableStateOf(server?.name.orEmpty()) }
    var url by remember(server?.id) { mutableStateOf(server?.baseUrl.orEmpty()) }
    var username by remember(server?.id) { mutableStateOf(server?.username.orEmpty()) }
    var password by remember(server?.id) { mutableStateOf("") }
    var insecure by remember(server?.id) { mutableStateOf(server?.allowInsecureTls ?: false) }
    var alerts by remember(server?.id) { mutableStateOf(server?.alertsEnabled ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (server == null) "Новый сервер" else "Сервер") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя") }, singleLine = true)
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL панели") }, singleLine = true)
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Логин") }, singleLine = true)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if (server == null) "Пароль" else "Новый пароль") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Self-signed TLS", modifier = Modifier.weight(1f))
                    Switch(checked = insecure, onCheckedChange = { insecure = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Уведомления о проблемах")
                        Text(
                            "Недоступен сервер или остановлен WDTT",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = alerts, onCheckedChange = { alerts = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(server?.id, name, url, username, password, insecure, alerts) }) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateUserDialog(
    savedHashes: List<String>,
    onDismiss: () -> Unit,
    onCreateManual: (String, String, String, String, AccessPlanInput, Boolean) -> Unit,
    onCreateAuto: (String) -> Unit,
    onCreateBulk: (Int, String, HashMode, String, String, AccessPlanInput, Boolean) -> Unit,
) {
    var mode by remember { mutableStateOf(CreateUserMode.Manual) }
    var label by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var vkHash by remember { mutableStateOf("") }
    var ports by remember { mutableStateOf("56000,56001,9000") }
    var plan by remember { mutableStateOf(AccessPlanInput()) }
    var disabled by remember { mutableStateOf(false) }
    var count by remember { mutableStateOf("2") }
    var hashMode by remember { mutableStateOf(HashMode.Shared) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Пользователи") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CreateUserMode.entries.forEach { item ->
                        FilterChip(
                            selected = mode == item,
                            onClick = { mode = item },
                            label = { Text(item.label) },
                        )
                    }
                }

                when (mode) {
                    CreateUserMode.Manual -> {
                        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Метка") }, singleLine = true)
                        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль") }, singleLine = true)
                        SharedUserFields(
                            vkHash = vkHash,
                            onVkHash = { vkHash = it },
                            savedHashes = savedHashes,
                            ports = ports,
                            onPorts = { ports = it },
                            disabled = disabled,
                            onDisabled = { disabled = it },
                        )
                        AccessPlanFields(plan = plan, onPlan = { plan = it })
                    }
                    CreateUserMode.Auto -> {
                        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Метка") }, singleLine = true)
                    }
                    CreateUserMode.Bulk -> {
                        OutlinedTextField(
                            value = count,
                            onValueChange = { count = it },
                            label = { Text("Количество") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Префикс метки") }, singleLine = true)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HashMode.entries.forEach { item ->
                                FilterChip(
                                    selected = hashMode == item,
                                    onClick = { hashMode = item },
                                    label = { Text(item.label) },
                                )
                            }
                        }
                        SharedUserFields(
                            vkHash = vkHash,
                            onVkHash = { vkHash = it },
                            savedHashes = savedHashes,
                            ports = ports,
                            onPorts = { ports = it },
                            disabled = disabled,
                            onDisabled = { disabled = it },
                        )
                        AccessPlanFields(plan = plan, onPlan = { plan = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (mode) {
                        CreateUserMode.Manual -> onCreateManual(label, password, vkHash, ports, plan, disabled)
                        CreateUserMode.Auto -> onCreateAuto(label)
                        CreateUserMode.Bulk -> onCreateBulk(
                            count.toIntOrNull() ?: 1,
                            vkHash,
                            hashMode,
                            label,
                            ports,
                            plan,
                            disabled,
                        )
                    }
                },
            ) { Text(if (mode == CreateUserMode.Bulk) "Создать пакет" else "Создать") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditUserDialog(
    user: UserSummary,
    savedHashes: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Boolean) -> Unit,
) {
    var label by remember(user.password) { mutableStateOf(user.label) }
    var password by remember(user.password) { mutableStateOf(user.password) }
    var vkHash by remember(user.password) { mutableStateOf(user.vkHash) }
    var ports by remember(user.password) { mutableStateOf(user.ports.ifBlank { "56000,56001,9000" }) }
    var disabled by remember(user.password) { mutableStateOf(user.deactivated) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактировать пользователя") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Метка") }, singleLine = true)
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль") }, singleLine = true)
                SharedUserFields(
                    vkHash = vkHash,
                    onVkHash = { vkHash = it },
                    savedHashes = savedHashes,
                    ports = ports,
                    onPorts = { ports = it },
                    disabled = disabled,
                    onDisabled = { disabled = it },
                    disabledLabel = "Отключён",
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(label, password, vkHash, ports, disabled) }) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BulkEditUsersDialog(
    users: List<UserSummary>,
    savedHashes: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean, Boolean) -> Unit,
) {
    var vkHash by remember { mutableStateOf("") }
    var ports by remember { mutableStateOf("") }
    var changeExpiration by remember { mutableStateOf(false) }
    var days by remember { mutableStateOf("30") }
    var unlimited by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактировать выбранных") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "Пользователей: ${users.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(value = vkHash, onValueChange = { vkHash = it }, label = { Text("VK-хеш") }, singleLine = true)
                if (savedHashes.isNotEmpty()) {
                    FlowStatusRow {
                        savedHashes.forEach { hash ->
                            FilterChip(
                                selected = splitHashes(vkHash).contains(hash),
                                onClick = { vkHash = toggleHash(vkHash, hash) },
                                label = { Text(hash, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            )
                        }
                    }
                }
                OutlinedTextField(value = ports, onValueChange = { ports = it }, label = { Text("Порты") }, singleLine = true)
                ToggleRow(label = "Изменить срок", checked = changeExpiration, onChecked = { changeExpiration = it })
                OutlinedTextField(
                    value = days,
                    onValueChange = { days = it },
                    label = { Text("Дней") },
                    singleLine = true,
                    enabled = changeExpiration && !unlimited,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                ToggleRow(label = "Бессрочно", checked = unlimited, onChecked = { unlimited = it })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(vkHash, ports, days, changeExpiration, unlimited) },
                enabled = users.isNotEmpty() && (vkHash.isNotBlank() || ports.isNotBlank() || changeExpiration),
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccessPlanFields(
    plan: AccessPlanInput,
    onPlan: (AccessPlanInput) -> Unit,
    baseEpoch: Long = System.currentTimeMillis() / 1000L,
    allowUnlimited: Boolean = true,
    allowTrafficUnlimited: Boolean = true,
) {
    val context = LocalContext.current
    Text("Срок и трафик", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(1, 2, 3, 6, 12).forEach { months ->
            FilterChip(
                selected = plan.months == months,
                onClick = {
                    onPlan(
                        plan.copy(
                            months = months,
                            expiresAt = calendarMonthsFrom(months, baseEpoch),
                            unlimited = false,
                            trafficGib = (35 * months).toString(),
                        ),
                    )
                },
                label = { Text("$months мес.") },
            )
        }
    }
    OutlinedButton(
        onClick = {
            val initial = Calendar.getInstance().apply { timeInMillis = plan.expiresAt.coerceAtLeast(baseEpoch) * 1000L }
            DatePickerDialog(
                context,
                { _, year, month, day ->
                    val selected = Calendar.getInstance().apply {
                        set(year, month, day, 23, 59, 59)
                        set(Calendar.MILLISECOND, 0)
                    }
                    onPlan(plan.copy(months = null, expiresAt = selected.timeInMillis / 1000L, unlimited = false))
                },
                initial.get(Calendar.YEAR),
                initial.get(Calendar.MONTH),
                initial.get(Calendar.DAY_OF_MONTH),
            ).apply { datePicker.minDate = System.currentTimeMillis() }.show()
        },
        enabled = !plan.unlimited,
    ) {
        Icon(Icons.Default.History, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("До ${formatDateOnly(plan.expiresAt)}")
    }
    if (allowUnlimited) ToggleRow("Без срока", plan.unlimited) { onPlan(plan.copy(unlimited = it)) }
    OutlinedTextField(
        value = plan.trafficGib,
        onValueChange = { onPlan(plan.copy(trafficGib = it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Основной трафик, ГиБ") },
        enabled = !plan.trafficUnlimited,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    if (allowTrafficUnlimited) ToggleRow("Без ограничения трафика", plan.trafficUnlimited) { onPlan(plan.copy(trafficUnlimited = it)) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccessManagementDialog(
    user: UserSummary,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, String, String, String) -> Unit,
) {
    val context = LocalContext.current
    val now = System.currentTimeMillis() / 1000L
    var expirationMode by remember(user.password) { mutableStateOf(ExpirationChange.Keep) }
    var daysDelta by remember(user.password) { mutableStateOf("7") }
    var expiresAt by remember(user.password) { mutableStateOf(maxOf(now, user.expiresAt)) }
    var trafficMode by remember(user.password) { mutableStateOf(TrafficChange.Keep) }
    var trafficGib by remember(user.password) { mutableStateOf("10") }
    var comment by remember(user.password) { mutableStateOf("") }
    val parsedDays = daysDelta.toIntOrNull()
    val parsedTraffic = trafficGib.toIntOrNull()
    val trafficNeedsValue = trafficMode in setOf(TrafficChange.Add, TrafficChange.Subtract, TrafficChange.SetBalance)
    val canSave = (expirationMode != ExpirationChange.Keep || trafficMode != TrafficChange.Keep) &&
        (expirationMode != ExpirationChange.AdjustDays || parsedDays != null && parsedDays != 0 && parsedDays in -3650..3650) &&
        (expirationMode != ExpirationChange.SetDate || expiresAt > now) &&
        (!trafficNeedsValue || parsedTraffic != null && parsedTraffic in 0..10240) &&
        (trafficMode !in setOf(TrafficChange.Add, TrafficChange.Subtract) || (parsedTraffic ?: 0) > 0) &&
        (trafficMode != TrafficChange.Subtract || (parsedTraffic ?: 0) * 1024L * 1024L * 1024L <= user.trafficRemainingBytes)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Срок и трафик: ${user.displayName}") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 620.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Сейчас", fontWeight = FontWeight.SemiBold)
                        Text("Срок: ${expirationLabel(user.expiresAt)}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Остаток: ${if (user.trafficUnlimited) "безлимит" else formatBytes(user.trafficRemainingBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                Text("Изменить срок", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    ExpirationChange.entries.forEach { option ->
                        FilterChip(
                            selected = expirationMode == option,
                            onClick = { expirationMode = option },
                            label = { Text(option.label) },
                        )
                    }
                }
                if (expirationMode == ExpirationChange.AdjustDays) {
                    OutlinedTextField(
                        value = daysDelta,
                        onValueChange = { daysDelta = it.filter { ch -> ch.isDigit() || ch == '-' || ch == '+' } },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Дней: плюс или минус") },
                        supportingText = { Text("Например: 30 добавит дни, −7 уменьшит срок") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf(-30, -7, 7, 30, 90).forEach { days ->
                            AssistChip(onClick = { daysDelta = days.toString() }, label = { Text(if (days > 0) "+$days" else "$days") })
                        }
                    }
                }
                if (expirationMode == ExpirationChange.SetDate) {
                    OutlinedButton(
                        onClick = {
                            val initial = Calendar.getInstance().apply { timeInMillis = expiresAt * 1000L }
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    expiresAt = Calendar.getInstance().apply {
                                        set(year, month, day, 23, 59, 59)
                                        set(Calendar.MILLISECOND, 0)
                                    }.timeInMillis / 1000L
                                },
                                initial.get(Calendar.YEAR),
                                initial.get(Calendar.MONTH),
                                initial.get(Calendar.DAY_OF_MONTH),
                            ).apply { datePicker.minDate = System.currentTimeMillis() }.show()
                        },
                    ) {
                        Icon(Icons.Default.History, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Дата окончания: ${formatDateOnly(expiresAt)}")
                    }
                }

                HorizontalDivider()
                Text("Изменить остаток трафика", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    TrafficChange.entries.forEach { option ->
                        FilterChip(
                            selected = trafficMode == option,
                            onClick = { trafficMode = option },
                            label = { Text(option.label) },
                        )
                    }
                }
                if (trafficNeedsValue) {
                    OutlinedTextField(
                        value = trafficGib,
                        onValueChange = { trafficGib = it.filter(Char::isDigit) },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(if (trafficMode == TrafficChange.SetBalance) "Новый остаток, ГиБ" else "Объём, ГиБ")
                        },
                        supportingText = {
                            if (trafficMode == TrafficChange.Subtract) Text("Нельзя убрать больше текущего остатка")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf(5, 10, 35, 100).forEach { gib ->
                            AssistChip(onClick = { trafficGib = gib.toString() }, label = { Text("$gib ГиБ") })
                        }
                    }
                }
                if (trafficMode == TrafficChange.SetBalance) {
                    Text(
                        "Задаётся именно новый оставшийся объём, без изменения уже учтённой статистики.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (trafficMode == TrafficChange.Subtract || expirationMode == ExpirationChange.AdjustDays && (parsedDays ?: 0) < 0) {
                    Text(
                        "Проверьте уменьшение перед сохранением — действие сразу применится к пользователю.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it.take(200) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Комментарий, необязательно") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        expirationMode.apiValue,
                        daysDelta,
                        expiresAt,
                        trafficMode.apiValue,
                        trafficGib,
                        comment,
                    )
                },
                enabled = canSave,
            ) { Text("Применить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun SharedUserFields(
    vkHash: String,
    onVkHash: (String) -> Unit,
    savedHashes: List<String> = emptyList(),
    ports: String,
    onPorts: (String) -> Unit,
    disabled: Boolean,
    onDisabled: (Boolean) -> Unit,
    disabledLabel: String = "Создать отключённым",
) {
    OutlinedTextField(value = vkHash, onValueChange = onVkHash, label = { Text("VK-хеш") }, singleLine = true)
    if (savedHashes.isNotEmpty()) {
        FlowStatusRow {
            savedHashes.forEach { hash ->
                FilterChip(
                    selected = splitHashes(vkHash).contains(hash),
                    onClick = { onVkHash(toggleHash(vkHash, hash)) },
                    label = { Text(hash, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp)) },
                )
            }
        }
    }
    OutlinedTextField(value = ports, onValueChange = onPorts, label = { Text("Порты") }, singleLine = true)
    ToggleRow(label = disabledLabel, checked = disabled, onChecked = onDisabled)
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun GeneratedLinksDialog(links: GeneratedLinks, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var reveal by remember(links) { mutableStateOf(false) }
    AlertDialog(
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        onDismissRequest = onDismiss,
        title = { Text(links.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Экспорт может содержать личные данные подключения. Копируйте только для доверенного получателя.")
                TextButton(onClick = { reveal = !reveal }) { Text(if (reveal) "Скрыть содержимое" else "Показать содержимое") }
                if (reveal) OutlinedTextField(
                    value = links.links, onValueChange = {}, readOnly = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 260.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                )
            }
        },
        confirmButton = {
            Button(onClick = { copySensitiveText(context, links.links); Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show() }) {
                Icon(Icons.Default.ContentCopy, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Копировать")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } },
    )
}

@Composable
private fun EmptyCard(text: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(text, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowStatusRow(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        content()
    }
}

@Composable
private fun StatusPill(icon: ImageVector, text: String) {
    AssistChip(
        onClick = {},
        label = { Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
    )
}

@Composable
private fun CopyablePill(icon: ImageVector, text: String) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    AssistChip(
        onClick = {
            clipboard.setText(AnnotatedString(text))
            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
        },
        label = { Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
        trailingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserMiniIndicators(user: UserSummary, favorite: Boolean) {
    val statusTint = when {
        user.connected -> Color(0xFF16A34A)
        user.recentlyActive -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MiniIndicator(
            icon = if (user.activeNow) Icons.Default.Wifi else Icons.Default.WifiOff,
            tint = statusTint,
            contentDescription = if (user.activeNow) "Активен" else "Не активен",
        )
        if (favorite) MiniIndicator(Icons.Default.Star, MaterialTheme.colorScheme.tertiary, "Избранный")
        if (user.bound) MiniIndicator(Icons.Default.Devices, MaterialTheme.colorScheme.primary, "Устройство привязано")
        if (user.vkHash.isNotBlank()) MiniIndicator(Icons.Default.Key, MaterialTheme.colorScheme.primary, "VK-хеш")
        if (user.deactivated) MiniIndicator(Icons.Default.PowerSettingsNew, MaterialTheme.colorScheme.error, "Отключён")
        if (user.expired || user.needsAttention()) MiniIndicator(Icons.Default.Warning, MaterialTheme.colorScheme.error, "Требует внимания")
        MiniMetric(Icons.Default.Speed, formatBytes(user.totalBytes))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserConnectionPanel(
    profile: QwdttProfile,
    onQr: () -> Unit,
    onOpenProfiles: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val qwdttLink = remember(profile) { ProfileTools.qwdttLink(profile) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Подключение", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(qwdttLink)).setPackage("net.qwdtt.client"))
                        }.onFailure {
                            copySensitiveText(context, qwdttLink)
                            Toast.makeText(context, "Клиент не найден, ссылка скопирована", Toast.LENGTH_SHORT).show()
                        }
                    },
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Открыть")
                }
                OutlinedButton(
                    onClick = {
                        copySensitiveText(context, qwdttLink)
                        Toast.makeText(context, "qwdtt:// скопирована", Toast.LENGTH_SHORT).show()
                    },
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ссылка")
                }
                IconButton(onClick = onQr) {
                    Icon(Icons.Default.Security, contentDescription = "QR")
                }
                TextButton(onClick = onOpenProfiles) { Text("Профили") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserTrafficBreakdown(user: UserSummary) {
    val showWdttCounter = user.trafficCurrentDownBytes != user.trafficTotalDownBytes ||
        user.trafficCurrentUpBytes != user.trafficTotalUpBytes
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TrafficPair(
                title = "Сегодня",
                icon = Icons.Default.History,
                downBytes = user.trafficTodayDownBytes,
                upBytes = user.trafficTodayUpBytes,
            )
            TrafficPair(
                title = "Всего",
                icon = Icons.Default.Speed,
                downBytes = user.trafficTotalDownBytes,
                upBytes = user.trafficTotalUpBytes,
            )
            if (showWdttCounter) {
                TrafficPair(
                    title = "Счётчик WDTT",
                    icon = Icons.Default.Storage,
                    downBytes = user.trafficCurrentDownBytes,
                    upBytes = user.trafficCurrentUpBytes,
                )
            }
        }
    }
}

@Composable
private fun TrafficPair(title: String, icon: ImageVector, downBytes: Long, upBytes: Long) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TrafficValue(Icons.Default.ArrowDownward, formatBytes(downBytes), "Входящий")
                TrafficValue(Icons.Default.ArrowUpward, formatBytes(upBytes), "Исходящий")
            }
        }
    }
}

@Composable
private fun TrafficValue(icon: ImageVector, value: String, contentDescription: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(
            icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(15.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MiniIndicator(icon: ImageVector, tint: Color, contentDescription: String) {
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.14f),
        contentColor = tint,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            modifier = Modifier
                .padding(4.dp)
                .size(14.dp),
        )
    }
}

@Composable
private fun MiniMetric(icon: ImageVector, value: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(13.dp))
            Text(value, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusExplanationCard(user: UserSummary, history: List<UserHistoryPoint>) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                statusExplanation(user, history),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                history.asReversed().firstOrNull { it.active }?.let {
                    StatusPill(Icons.Default.Wifi, "Последний онлайн ${timeLabel(it.checkedAt)}")
                }
                val delta = historyTrafficDelta(history)
                if (delta > 0L) {
                    StatusPill(Icons.Default.Speed, "+${formatBytes(delta)} за историю")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserHistoryPanel(history: List<UserHistoryPoint>) {
    if (history.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(Icons.Default.History, "История")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            history.takeLast(6).asReversed().forEach { point ->
                StatusPill(
                    icon = if (point.active) Icons.Default.Wifi else Icons.Default.WifiOff,
                    text = "${timeLabel(point.checkedAt)} · ${historyStatusLabel(point)} · ${formatBytes(point.totalBytes)}",
                )
            }
        }
    }
}

@Composable
private fun HealthPill(label: String, ok: Boolean?) {
    AssistChip(
        onClick = {},
        label = { Text(if (ok == null) "$label · ?" else label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = {
            Icon(
                if (ok == true) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (ok == true) Color(0xFF16A34A) else MaterialTheme.colorScheme.tertiary,
            )
        },
    )
}

@Composable
private fun ConnectionStatusChip(status: ConnectionStatus) {
    val (text, icon, tint) = when (status) {
        ConnectionStatus.Unknown -> Triple("Не проверен", Icons.Default.Warning, MaterialTheme.colorScheme.tertiary)
        ConnectionStatus.Online -> Triple("Онлайн", Icons.Default.CheckCircle, Color(0xFF16A34A))
        ConnectionStatus.Offline -> Triple("Оффлайн", Icons.Default.WifiOff, MaterialTheme.colorScheme.error)
        ConnectionStatus.AuthRequired -> Triple("Пароль", Icons.Default.Key, MaterialTheme.colorScheme.tertiary)
    }
    AssistChip(
        onClick = {},
        label = { Text(text) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = tint) },
    )
}

@Composable
private fun UserStatusPill(user: UserSummary) {
    val text = when {
        user.connected -> "Онлайн"
        user.recentlyActive -> "Активен недавно"
        user.bound -> "Неактивен"
        else -> "Свободен"
    }
    val icon = if (user.activeNow) Icons.Default.Wifi else Icons.Default.WifiOff
    val tint = when {
        user.connected -> Color(0xFF16A34A)
        user.recentlyActive -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    AssistChip(
        onClick = {},
        label = { Text(text) },
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = tint,
            )
        },
    )
}

@Composable
private fun InlineMetric(icon: ImageVector, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun <T> DropdownSelector(
    selected: T,
    options: List<T>,
    optionLabel: (T) -> String,
    leadingIcon: ImageVector,
    onSelected: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Icon(leadingIcon, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(optionLabel(selected), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(optionLabel(item)) },
                    onClick = {
                        expanded = false
                        onSelected(item)
                    },
                )
            }
        }
    }
}

private data class Metric(val label: String, val value: String, val icon: ImageVector)

private data class DashboardInsight(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val tone: InsightTone,
)

private enum class InsightTone {
    Good,
    Normal,
    Warning,
}

private data class UserQuickSlice(
    val filter: UserFilter,
    val label: String,
    val count: Int,
    val icon: ImageVector,
)

private data class LogSource(val value: String, val label: String)

private fun QwdttProfile.profileKey(): String = "$peer|$password|$hashes|$source|$rawPort|$directPort|$wgPort"

private fun QwdttProfile.matchesProfileSearch(query: String, user: UserSummary?): Boolean {
    val normalized = query.trim().lowercase(Locale.getDefault())
    if (normalized.isBlank()) return true
    return listOf(
        name,
        peer,
        hashes,
        password,
        source,
        user?.label.orEmpty(),
        user?.deviceIp.orEmpty(),
        user?.ports.orEmpty(),
        user?.vkHash.orEmpty(),
    ).any { it.lowercase(Locale.getDefault()).contains(normalized) }
}

private enum class UserFilter(val label: String) {
    All("Все"),
    Favorites("Избранные"),
    Attention("Внимание"),
    Online("Онлайн"),
    Bound("Привязанные"),
    Unbound("Без устройства"),
    Disabled("Отключённые"),
    Expired("Истёкшие"),
    Expiring("Истекают"),
    Inactive("Без активности"),
    HeavyTraffic("Много трафика"),
}

private enum class UserSort(val label: String) {
    Name("Имя"),
    Traffic("Трафик"),
    Status("Статус"),
    Activity("Активность"),
}

private data class TabItem(
    val tab: AppTab,
    val label: String,
    val icon: ImageVector,
)

private val logSources = listOf(
    LogSource("wdtt", "WDTT"),
    LogSource("panel", "Панель"),
    LogSource("nginx", "Nginx"),
    LogSource("installer", "Установщик"),
)

private val CreateUserMode.label: String
    get() = when (this) {
        CreateUserMode.Manual -> "Один"
        CreateUserMode.Auto -> "Авто"
        CreateUserMode.Bulk -> "Пакет"
    }

private val HashMode.label: String
    get() = when (this) {
        HashMode.Shared -> "Общий хеш"
        HashMode.Rotate -> "По очереди"
    }

private val AppThemeMode.label: String
    get() = when (this) {
        AppThemeMode.System -> "Системная"
        AppThemeMode.Light -> "Светлая"
        AppThemeMode.Dark -> "Тёмная"
    }

private fun tabItems(): List<TabItem> = listOf(
    TabItem(AppTab.Dashboard, "Обзор", Icons.Default.Dashboard),
    TabItem(AppTab.Users, "Люди", Icons.Default.Groups),
    TabItem(AppTab.Profiles, "Профили", Icons.Default.Key),
    TabItem(AppTab.Settings, "Настр.", Icons.Default.Tune),
    TabItem(AppTab.Logs, "Логи", Icons.Default.Terminal),
    TabItem(AppTab.Servers, "Серверы", Icons.Default.Storage),
)

private fun UserSummary.needsAttention(): Boolean =
    attentionReason() != null

private fun UserSummary.attentionReason(): String? {
    val nowSec = System.currentTimeMillis() / 1000L
    return when {
        deactivated -> "Отключён"
        expired -> "Срок истёк"
        expiresAt in 1..(nowSec + 3L * 86400L) -> "Срок скоро"
        bound && !activeNow && lastActivityAt == 0L -> "Нет активности"
        bound && !activeNow && lastActivityAt < nowSec - 86400L -> "Давно не активен"
        else -> null
    }
}

private fun statusExplanation(user: UserSummary, history: List<UserHistoryPoint>): String {
    val lastActive = history.asReversed().firstOrNull { it.active }
    val lastActiveSuffix = lastActive?.let { " Последний онлайн: ${timeLabel(it.checkedAt)}." }.orEmpty()
    return when {
        user.deactivated -> "Пользователь отключён в панели, поэтому подключение не должно работать.$lastActiveSuffix"
        user.expired -> "Срок действия истёк, подключение может быть заблокировано.$lastActiveSuffix"
        user.connected -> "Панель сейчас видит активное подключение пользователя."
        user.recentlyActive -> "Пользователь был активен недавно; статус может обновляться с небольшой задержкой."
        user.bound && user.lastActivityAt > 0L -> "Устройство привязано, но свежего сигнала сейчас нет. Последняя активность: ${dateLabel(user.lastActivityAt)}.$lastActiveSuffix"
        user.bound -> "Устройство привязано, но приложение пока не видит свежей активности.$lastActiveSuffix"
        else -> "Устройство ещё не привязано к этому пользователю."
    }
}

private fun historyStatusLabel(point: UserHistoryPoint): String =
    when {
        point.connected -> "онлайн"
        point.recentlyActive -> "недавно"
        point.deactivated -> "отключён"
        point.expired -> "истёк"
        point.bound -> "офлайн"
        else -> "свободен"
    }

private fun historyTrafficDelta(history: List<UserHistoryPoint>): Long {
    if (history.size < 2) return 0L
    val first = history.first()
    val last = history.last()
    return (last.totalBytes - first.totalBytes).coerceAtLeast(0L)
}

private fun UserSummary.matches(query: String): Boolean {
    val normalized = query.trim()
    if (normalized.isBlank()) return true
    return listOf(displayName, password, deviceIp, vkHash, ports)
        .any { it.contains(normalized, ignoreCase = true) }
}

private fun splitHashes(value: String): List<String> =
    value
        .replace(",", " ")
        .split(Regex("\\s+"))
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()

private fun toggleHash(current: String, hash: String): String {
    val hashes = splitHashes(current).toMutableList()
    if (hashes.remove(hash)) {
        return hashes.joinToString(",")
    }
    if (hashes.size < 4) {
        hashes.add(hash)
    }
    return hashes.joinToString(",")
}

private fun bulkActionTitle(action: UserBulkAction): String =
    when (action) {
        UserBulkAction.Activate -> "Включить пользователей"
        UserBulkAction.Deactivate -> "Отключить пользователей"
        UserBulkAction.SetExpiration -> "Изменить срок"
        UserBulkAction.ResetTraffic -> "Сбросить трафик"
        UserBulkAction.Unbind -> "Отвязать устройства"
        UserBulkAction.Delete -> "Удалить пользователей"
    }

private fun formatBytes(value: Long): String {
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var amount = value.toDouble()
    var index = 0
    while (amount >= 1024 && index < units.lastIndex) {
        amount /= 1024
        index += 1
    }
    return if (index == 0) "${value} ${units[index]}" else "%.1f %s".format(Locale.US, amount, units[index])
}

private fun calendarMonthsFrom(months: Int, baseEpoch: Long = System.currentTimeMillis() / 1000L): Long =
    Calendar.getInstance().apply {
        timeInMillis = baseEpoch * 1000L
        add(Calendar.MONTH, months)
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis / 1000L

private fun formatDateOnly(timestamp: Long): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(timestamp * 1000L))

private fun expirationLabel(timestamp: Long): String {
    if (timestamp <= 0L) return "Бессрочно"
    return dateLabel(timestamp)
}

private fun daysUntilExpiration(timestamp: Long): String {
    if (timestamp <= 0L) return "30"
    val secondsLeft = timestamp - System.currentTimeMillis() / 1000L
    return maxOf(1L, (secondsLeft + 86399L) / 86400L).toString()
}

private fun handshakeLabel(timestamp: Long): String =
    "HS ${dateLabel(timestamp)}"

private fun activityLabel(timestamp: Long): String =
    if (timestamp > 0L) "Активность ${dateLabel(timestamp)}" else "Без активности"

private fun dateLabel(timestamp: Long): String {
    val millis = if (timestamp < 10_000_000_000L) timestamp * 1000 else timestamp
    return SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(millis))
}

private fun timeLabel(timestamp: Long): String =
    SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(timestamp))

private fun percentFraction(value: String): Float =
    value
        .replace("%", "")
        .replace(",", ".")
        .trim()
        .toFloatOrNull()
        ?.div(100f)
        ?.coerceIn(0f, 1f)
        ?: 0f

private fun countPair(first: Int?, second: Int?): String = "${first ?: "—"}/${second ?: "—"}"

private fun percentLabel(value: String): String {
    val clean = value.trim()
    if (clean.isBlank() || clean == "-") return "-"
    return if (clean.endsWith("%")) clean else "$clean%"
}
