package com.lebrit.wdttpanel.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lebrit.wdttpanel.data.ApiException
import com.lebrit.wdttpanel.data.PanelApiClient
import com.lebrit.wdttpanel.data.ProfileTools
import com.lebrit.wdttpanel.data.SecureServerStore
import com.lebrit.wdttpanel.model.AppTab
import com.lebrit.wdttpanel.model.AppThemeMode
import com.lebrit.wdttpanel.model.AppUiState
import com.lebrit.wdttpanel.model.AttachedUser
import com.lebrit.wdttpanel.model.AttachedUserFilter
import com.lebrit.wdttpanel.model.AttachedUserInput
import com.lebrit.wdttpanel.model.CleanupFile
import com.lebrit.wdttpanel.model.CleanupItem
import com.lebrit.wdttpanel.model.CleanupResult
import com.lebrit.wdttpanel.model.ConnectionStatus
import com.lebrit.wdttpanel.model.GeneratedLinks
import com.lebrit.wdttpanel.model.HashMode
import com.lebrit.wdttpanel.model.LogsMeta
import com.lebrit.wdttpanel.model.OverviewSummary
import com.lebrit.wdttpanel.model.QwdttProfile
import com.lebrit.wdttpanel.model.QwdttSubscription
import com.lebrit.wdttpanel.model.ServerProfile
import com.lebrit.wdttpanel.model.ServiceUnitStatus
import com.lebrit.wdttpanel.model.StoredState
import com.lebrit.wdttpanel.model.TelegramSettings
import com.lebrit.wdttpanel.model.UserBulkAction
import com.lebrit.wdttpanel.model.UserHistoryPoint
import com.lebrit.wdttpanel.model.UserSummary
import java.net.URI
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

class WdttViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SecureServerStore(application)
    private val api = PanelApiClient()
    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state.asStateFlow()
    private var favoriteUsersByServer: Map<String, Set<String>> = emptyMap()
    private var userHistoryByServer: Map<String, List<UserHistoryPoint>> = emptyMap()
    private var lastAttachedAttempt: Pair<String, Long>? = null

    init {
        viewModelScope.launch {
            val stored = store.load()
            favoriteUsersByServer = stored.favoriteUsers.mapValues { it.value.toSet() }
            userHistoryByServer = stored.userHistory
            val activeId = stored.activeServerId ?: stored.servers.firstOrNull()?.id
            _state.update {
                it.copy(
                    servers = stored.servers,
                    activeServerId = activeId,
                    themeMode = stored.themeMode,
                    selectedTab = if (stored.servers.isEmpty()) AppTab.Servers else AppTab.Dashboard,
                    favoriteUsers = favoritesFor(activeId),
                    userHistory = historyFor(activeId),
                )
            }
            refresh()
        }
    }

    fun selectTab(tab: AppTab) {
        _state.update {
            if (it.attached && tab in setOf(AppTab.Profiles, AppTab.Logs)) it
            else it.copy(selectedTab = tab, message = null, error = null)
        }
    }

    fun openAttachedUsers(filter: AttachedUserFilter) {
        _state.update {
            if (!it.attached || (filter != AttachedUserFilter.All && !it.canOpenAttachedFilter(filter))) it
            else it.copy(selectedTab = AppTab.Users, attachedUserFilter = filter, error = null, message = null)
        }
    }

    fun clearMessages() {
        _state.update { it.copy(message = null, error = null) }
    }

    fun clearGeneratedLinks() {
        _state.update { it.copy(generatedLinks = null) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            _state.update { it.copy(themeMode = mode, message = null, error = null) }
            persist(_state.value.servers, _state.value.activeServerId)
        }
    }

    fun refreshAttachedIfDue() {
        val snapshot = _state.value
        val profile = snapshot.activeServer ?: return
        val elapsed = SystemClock.elapsedRealtime()
        val previous = lastAttachedAttempt?.takeIf { it.first == profile.id }?.second
        if (snapshot.attachedRefreshDue(elapsed, previous)) refresh()
    }

    fun refresh() {
        val snapshot = _state.value
        val profile = snapshot.activeServer ?: return
        if (snapshot.loading) return
        if (snapshot.attached) lastAttachedAttempt = profile.id to SystemClock.elapsedRealtime()
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = runCatching {
                val startedAt = now()
                val mode = deploymentMode(api.info(profile))
                val authed = ensureAuthenticated(profile.copy(deploymentMode = mode))
                if (mode != profile.deploymentMode) replaceAndPersist(authed)
                if (mode == "attached") {
                    lastAttachedAttempt = authed.id to SystemClock.elapsedRealtime()
                    readAttached(authed, startedAt)
                    return@runCatching
                }
                val overview = parseOverview(api.overview(authed))
                val users = parseUsers(api.users(authed))
                recordUserHistory(authed.id, users)
                val logsRoot = api.logs(authed, source = _state.value.logsMeta.source)
                val logs = parseLogs(logsRoot)
                val logsMeta = parseLogsMeta(logsRoot)
                val subscription = runCatching { parseSubscription(api.qwdttSubscription(authed)) }
                    .getOrElse { localSubscription(authed, users) }
                val hashes = runCatching { parseVkHashes(api.vkHashes(authed)) }.getOrDefault(_state.value.vkHashes)
                val telegram = runCatching { parseTelegramSettings(api.telegram(authed)) }.getOrDefault(_state.value.telegram)
                val latency = now() - startedAt
                val checked = authed.copy(lastStatus = ConnectionStatus.Online, lastCheckedAt = now(), lastLatencyMs = latency)
                replaceAndPersist(checked)
                _state.update {
                    if (it.activeServerId != checked.id) it else it.copy(
                        loading = false,
                        overview = overview,
                        attachedOverview = null,
                        attachedCheckedElapsedMs = null,
                        attachedCapabilities = null,
                        attachedUsers = null,
                        attachedProfile = null,
                        users = users,
                        favoriteUsers = favoritesFor(checked.id),
                        userHistory = historyFor(checked.id),
                        logs = logs,
                        logsMeta = logsMeta,
                        qwdttSubscription = subscription,
                        vkHashes = hashes,
                        telegram = telegram,
                        error = null,
                    )
                }
            }
            val error = result.exceptionOrNull()
            if (error != null) {
                val status = if (error is ApiException && error.httpStatus in setOf(401, 403)) ConnectionStatus.AuthRequired else ConnectionStatus.Offline
                runCatching { markServer(profile.id, status) }
                _state.update {
                    if (it.activeServerId != profile.id) it else it.copy(
                        loading = false,
                        attachedOverview = null,
                        attachedCheckedElapsedMs = null,
                        attachedCapabilities = null,
                        attachedUsers = null,
                        attachedProfile = null,
                        error = if (it.attached && status == ConnectionStatus.AuthRequired) "Авторизация отклонена; проверьте учётные данные сервера"
                                else if (it.attached) "Не удалось получить статус attached" else error.message ?: "Не удалось обновить сервер",
                    )
                }
            }
        }
    }

    private fun busyServerMessage() {
        _state.update { it.copy(error = "Дождитесь текущей проверки сервера и повторите действие") }
    }

    private fun deploymentMode(info: JsonObject): String =
        when (val mode = info.text("mode")) {
            "", "legacy" -> "legacy"
            "attached" -> mode
            else -> throw ApiException("Неизвестный режим сервера")
        }

    private suspend fun readAttached(profile: ServerProfile, startedAt: Long) {
        val snapshot = api.readAttachedSnapshot(profile)
        val checkedElapsed = SystemClock.elapsedRealtime()
        val checked = profile.copy(lastStatus = ConnectionStatus.Online, lastCheckedAt = now(), lastLatencyMs = now() - startedAt)
        replaceAndPersist(checked)
        _state.update {
            if (it.activeServerId != checked.id) it else it.copy(
                loading = false,
                overview = null,
                attachedOverview = snapshot.overview,
                attachedCapabilities = snapshot.capabilities,
                attachedUsers = snapshot.users,
                attachedCheckedElapsedMs = checkedElapsed,
                users = emptyList(),
                qwdttSubscription = null,
                vkHashes = emptyList(),
                logs = emptyList(),
                logsMeta = LogsMeta(),
                telegram = TelegramSettings(),
                cleanup = null,
                selectedTab = if (it.selectedTab in setOf(AppTab.Profiles, AppTab.Logs)) AppTab.Dashboard else it.selectedTab,
                error = null,
            )
        }
    }

    /** Attached routes are selected only after explicit, verified capabilities. No fallback to legacy mutation. */
    fun attachedUserAction(action: String, user: AttachedUser? = null, input: AttachedUserInput? = null, device: String? = null) {
        val snapshot = _state.value
        val profile = snapshot.activeServer ?: return
        val capability = when (action) {
            "profile" -> "export_profile"
            "unbind-device" -> "unbind_device"
            else -> action
        }
        if (!snapshot.canManageAttached(capability, SystemClock.elapsedRealtime())) {
            _state.update { it.copy(error = "Команда не отправлена: обновите статус и проверьте доступность действия") }
            if (snapshot.attached && !snapshot.loading && !snapshot.attachedFresh(SystemClock.elapsedRealtime())) refresh()
            return
        }
        if (action !in setOf("create", "update", "activate", "deactivate", "delete", "unbind-device", "profile")) return
        if (action != "create" && (user == null || snapshot.attachedUsers?.any { it.id == user.id } != true)) return
        if (action == "unbind-device" && (device == null || user?.deviceIds?.contains(device) != true)) return
        if (action in setOf("create", "update") && input == null) return
        val payload = input?.payload(user?.id) ?: buildJsonObject {
            user?.id?.let { put("id", it) }
            device?.let { put("device_id", it) }
        }
        _state.update { it.copy(loading = true, error = null, attachedProfile = null) }
        viewModelScope.launch {
            runCatching {
                val authed = ensureAuthenticated(profile)
                api.attachedUserAction(authed, action, payload)
            }.onSuccess { result ->
                if (_state.value.activeServerId != profile.id) return@onSuccess
                if (action == "profile") {
                    val exported = runCatching { ProfileTools.attachedProfile(result, user?.id) }.getOrNull()
                    _state.update { it.copy(loading = false, attachedProfile = exported, error = if (exported == null) "Не удалось прочитать профиль" else null) }
                } else {
                    _state.update { it.copy(loading = false, message = "Изменения сохранены") }
                    refresh()
                }
            }.onFailure {
                if (_state.value.activeServerId == profile.id) {
                    _state.update { current -> current.copy(loading = false, attachedCheckedElapsedMs = null, error = "Результат команды не подтверждён; обновите статус и проверьте список перед повтором") }
                }
            }
        }
    }

    fun clearAttachedProfile() {
        _state.update { it.copy(attachedProfile = null) }
    }

    fun refreshUsers() {
        val profile = _state.value.activeServer ?: return
        if (profile.deploymentMode != "legacy") return
        viewModelScope.launch {
            val result = runCatching {
                val startedAt = now()
                val authed = ensureAuthenticated(profile)
                val overview = parseOverview(api.overview(authed))
                val users = parseUsers(api.users(authed))
                recordUserHistory(authed.id, users)
                val checked = authed.copy(lastStatus = ConnectionStatus.Online, lastCheckedAt = now(), lastLatencyMs = now() - startedAt)
                replaceAndPersist(checked)
                _state.update {
                    if (it.activeServerId != checked.id) it else it.copy(
                        overview = overview,
                        users = users,
                        favoriteUsers = favoritesFor(checked.id),
                        userHistory = historyFor(checked.id),
                        error = null,
                    )
                }
            }
            if (result.isFailure) {
                markServer(profile.id, ConnectionStatus.Offline)
            }
        }
    }

    fun loadLogs(source: String, limit: Int) {
        val profile = _state.value.activeServer ?: return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val authed = ensureAuthenticated(profile)
                val root = api.logs(authed, source = source, limit = limit)
                _state.update {
                    it.copy(
                        loading = false,
                        logs = parseLogs(root),
                        logsMeta = parseLogsMeta(root),
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.message ?: "Не удалось загрузить журнал",
                    )
                }
            }
        }
    }

    fun loadVkHashes() {
        val profile = _state.value.activeServer ?: return
        viewModelScope.launch {
            runCatching {
                val authed = ensureAuthenticated(profile)
                parseVkHashes(api.vkHashes(authed))
            }.onSuccess { hashes ->
                _state.update { it.copy(vkHashes = hashes) }
            }.onFailure { error ->
                _state.update { it.copy(error = error.message ?: "Не удалось загрузить VK-хеши") }
            }
        }
    }

    fun addVkHashes(value: String) {
        val payload = buildJsonObject { put("hashes", value) }
        postAction("vk-hashes", payload, "VK-хеши добавлены") { result, _ ->
            val root = result as? JsonObject ?: return@postAction
            _state.update { it.copy(vkHashes = parseVkHashes(root)) }
        }
    }

    fun deleteVkHash(value: String) {
        val payload = buildJsonObject { put("hash", value) }
        postAction("vk-hashes/delete", payload, "VK-хеш удалён") { result, _ ->
            val root = result as? JsonObject ?: return@postAction
            _state.update { it.copy(vkHashes = parseVkHashes(root)) }
        }
    }

    fun exportVkHashes() {
        val profile = _state.value.activeServer ?: return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val authed = ensureAuthenticated(profile)
                val root = api.vkHashesExport(authed)
                val title = root.text("name", "wdtt-vk-hashes.json")
                val content = root.text("content")
                val count = root.int("count")
                _state.update {
                    it.copy(
                        loading = false,
                        generatedLinks = GeneratedLinks(title, content),
                        message = "Экспортировано VK-хешей: $count",
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.message ?: "Не удалось экспортировать VK-хеши",
                    )
                }
            }
        }
    }

    fun importVkHashes(content: String) {
        val value = content.trim()
        if (value.isBlank()) {
            _state.update { it.copy(error = "Вставьте JSON библиотеки VK-хешей") }
            return
        }
        val profile = _state.value.activeServer ?: return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val authed = ensureAuthenticated(profile)
                val root = api.vkHashesImport(authed, value)
                val imported = root.int("imported")
                _state.update {
                    it.copy(
                        loading = false,
                        vkHashes = parseVkHashes(root),
                        message = "Импортировано новых VK-хешей: $imported",
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.message ?: "Не удалось импортировать VK-хеши",
                    )
                }
            }
        }
    }

    fun loadTelegramSettings() {
        val profile = _state.value.activeServer ?: return
        viewModelScope.launch {
            runCatching {
                val authed = ensureAuthenticated(profile)
                parseTelegramSettings(api.telegram(authed))
            }.onSuccess { settings ->
                _state.update { it.copy(telegram = settings) }
            }.onFailure { error ->
                _state.update { it.copy(error = error.message ?: "Не удалось загрузить Telegram") }
            }
        }
    }

    fun saveTelegramSettings(enabled: Boolean, adminId: String, botToken: String) {
        val payload = buildJsonObject {
            put("enabled", enabled)
            put("admin_id", adminId)
            put("bot_token", botToken)
        }
        postAction("telegram/save", payload, "Настройки Telegram сохранены") { result, _ ->
            val root = result as? JsonObject ?: return@postAction
            _state.update { it.copy(telegram = parseTelegramSettings(root)) }
        }
    }

    fun testTelegramSettings() {
        postAction("telegram/test", JsonObject(emptyMap()), "Тестовое сообщение отправлено")
    }

    fun previewCleanup(keepDays: String, targets: List<String>) {
        cleanupAction("cleanup/preview", keepDays, targets, "Оценка очистки готова")
    }

    fun applyCleanup(keepDays: String, targets: List<String>) {
        cleanupAction("cleanup/apply", keepDays, targets, "Очистка завершена")
    }

    private fun cleanupAction(route: String, keepDays: String, targets: List<String>, success: String) {
        if (targets.isEmpty()) {
            _state.update { it.copy(error = "Выберите хотя бы один раздел очистки") }
            return
        }
        val payload = buildJsonObject {
            put("keep_days", keepDays.toIntOrNull()?.coerceIn(1, 365) ?: 14)
            put("targets", JsonArray(targets.distinct().map { JsonPrimitive(it) }))
        }
        val profile = _state.value.activeServer ?: return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val authed = ensureAuthenticated(profile)
                parseCleanupResult(api.post(authed, route, payload) as? JsonObject ?: JsonObject(emptyMap()))
            }.onSuccess { cleanup ->
                _state.update { it.copy(loading = false, cleanup = cleanup, message = success) }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.message ?: "Очистка не выполнена",
                    )
                }
            }
        }
    }

    fun importProfiles(raw: String) {
        runCatching { ProfileTools.parseMany(raw) }
            .onSuccess { profiles ->
                if (profiles.isEmpty()) {
                    _state.update { it.copy(error = "Профили не найдены") }
                } else {
                    _state.update {
                        it.copy(
                            importedProfiles = (it.importedProfiles + profiles).distinctBy { profile -> profile.qwdttKey() },
                            message = "Импортировано профилей: ${profiles.size}",
                        )
                    }
                }
            }
            .onFailure { error ->
                _state.update { it.copy(error = "Не удалось импортировать профиль") }
            }
    }

    fun deleteImportedProfile(profile: QwdttProfile) {
        _state.update { state ->
            state.copy(
                importedProfiles = state.importedProfiles.filterNot { it.qwdttKey() == profile.qwdttKey() },
                message = "Импортированный профиль удалён",
            )
        }
    }

    fun exportProfile(profile: QwdttProfile, format: String) {
        val value = when (format) {
            "wdtt" -> ProfileTools.wdttLink(profile)
            "json" -> ProfileTools.profileJson(profile)
            "file" -> ProfileTools.qwdttFile(profile)
            else -> ProfileTools.qwdttLink(profile)
        }
        _state.update { it.copy(generatedLinks = GeneratedLinks(exportTitle(format), value)) }
    }

    fun exportSubscription() {
        val subscription = _state.value.qwdttSubscription ?: localSubscription(
            _state.value.activeServer ?: return,
            _state.value.users,
        )
        _state.update {
            it.copy(generatedLinks = GeneratedLinks("qWDTT JSON-подписка", ProfileTools.subscriptionJson(subscription)))
        }
    }

    fun saveServer(
        editingId: String?,
        name: String,
        rawUrl: String,
        username: String,
        password: String,
        allowInsecureTls: Boolean,
        alertsEnabled: Boolean,
    ) {
        if (_state.value.loading) return busyServerMessage()
        viewModelScope.launch {
            val current = _state.value.servers.firstOrNull { it.id == editingId }
            val savedPassword = password.ifBlank { current?.password.orEmpty() }
            if (name.isBlank() || rawUrl.isBlank() || savedPassword.isBlank()) {
                _state.update { it.copy(error = "Заполните имя, URL и пароль") }
                return@launch
            }
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val baseUrl = api.normalizeBaseUrl(rawUrl)
                val candidate = ServerProfile(
                    id = current?.id ?: UUID.randomUUID().toString(),
                    name = name.trim(),
                    baseUrl = baseUrl,
                    username = username.trim(),
                    password = savedPassword,
                    allowInsecureTls = allowInsecureTls,
                    alertsEnabled = alertsEnabled,
                )
                val info = api.info(candidate)
                val login = api.login(candidate, savedPassword)
                val version = login.version.ifBlank { info.text("panel_version") }
                val checked = candidate.copy(
                    token = login.token,
                    version = version,
                    deploymentMode = deploymentMode(info),
                    lastStatus = ConnectionStatus.Online,
                    lastCheckedAt = now(),
                )
                val nextServers = _state.value.servers
                    .filterNot { it.id == checked.id }
                    .plus(checked)
                    .sortedBy { it.name.lowercase() }
                persist(nextServers, checked.id)
                _state.update {
                    it.copy(
                        loading = false,
                        servers = nextServers,
                        activeServerId = checked.id,
                        selectedTab = AppTab.Dashboard,
                        attachedUserFilter = AttachedUserFilter.All,
                        overview = null,
                        attachedOverview = null,
                        attachedCheckedElapsedMs = null,
                        attachedCapabilities = null,
                        attachedUsers = null,
                        attachedProfile = null,
                        users = emptyList(),
                        qwdttSubscription = null,
                        vkHashes = emptyList(),
                        logs = emptyList(),
                        message = "Сервер подключён",
                    )
                }
                refresh()
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.message ?: "Не удалось подключить сервер",
                    )
                }
            }
        }
    }

    fun switchServer(id: String) {
        if (_state.value.loading) return busyServerMessage()
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            if (runCatching { persist(_state.value.servers, id) }.isFailure) {
                _state.update { it.copy(loading = false, error = "Не удалось сохранить выбор сервера") }
                return@launch
            }
            _state.update {
                it.copy(
                    loading = false,
                    activeServerId = id,
                    selectedTab = AppTab.Dashboard,
                    attachedUserFilter = AttachedUserFilter.All,
                    overview = null,
                    attachedOverview = null,
                    attachedCheckedElapsedMs = null,
                    attachedCapabilities = null,
                    attachedUsers = null,
                    attachedProfile = null,
                    users = emptyList(),
                    qwdttSubscription = null,
                    vkHashes = emptyList(),
                    telegram = TelegramSettings(),
                    cleanup = null,
                    generatedLinks = null,
                    favoriteUsers = favoritesFor(id),
                    userHistory = historyFor(id),
                    logs = emptyList(),
                )
            }
            refresh()
        }
    }

    fun deleteServer(id: String) {
        if (_state.value.loading) return busyServerMessage()
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            val next = _state.value.servers.filterNot { it.id == id }
            val active = when {
                _state.value.activeServerId != id -> _state.value.activeServerId
                else -> next.firstOrNull()?.id
            }
            favoriteUsersByServer = favoriteUsersByServer - id
            userHistoryByServer = userHistoryByServer - id
            if (runCatching { persist(next, active) }.isFailure) {
                _state.update { it.copy(loading = false, error = "Не удалось сохранить список серверов") }
                return@launch
            }
            _state.update {
                it.copy(
                    loading = false,
                    servers = next,
                    activeServerId = active,
                    selectedTab = if (next.isEmpty()) AppTab.Servers else it.selectedTab,
                    attachedUserFilter = AttachedUserFilter.All,
                    overview = null,
                    attachedOverview = null,
                    attachedCheckedElapsedMs = null,
                    attachedCapabilities = null,
                    attachedUsers = null,
                    attachedProfile = null,
                    users = emptyList(),
                    qwdttSubscription = null,
                    generatedLinks = null,
                    vkHashes = emptyList(),
                    telegram = TelegramSettings(),
                    cleanup = null,
                    favoriteUsers = favoritesFor(active),
                    userHistory = historyFor(active),
                    logs = if (active == null) emptyList() else it.logs,
                    message = "Сервер удалён",
                )
            }
            if (active != null) refresh()
        }
    }

    fun toggleFavoriteUser(user: UserSummary) {
        val serverId = _state.value.activeServerId ?: return
        viewModelScope.launch {
            val current = favoritesFor(serverId)
            val next = if (user.password in current) current - user.password else current + user.password
            favoriteUsersByServer = favoriteUsersByServer + (serverId to next)
            persist(_state.value.servers, _state.value.activeServerId)
            _state.update {
                it.copy(
                    favoriteUsers = next,
                    message = if (user.password in next) "Пользователь добавлен в избранное" else "Пользователь убран из избранного",
                    error = null,
                )
            }
        }
    }

    fun setServerAlertsEnabled(id: String, enabled: Boolean) {
        if (_state.value.loading) return busyServerMessage()
        viewModelScope.launch {
            val next = _state.value.servers.map { server ->
                if (server.id == id) server.copy(alertsEnabled = enabled) else server
            }
            persist(next, _state.value.activeServerId)
            _state.update {
                it.copy(
                    servers = next,
                    message = if (enabled) "Уведомления сервера включены" else "Уведомления сервера отключены",
                    error = null,
                )
            }
        }
    }

    fun createUser(
        label: String,
        password: String,
        vkHash: String,
        ports: String,
        months: Int?,
        expiresAt: Long,
        unlimited: Boolean,
        trafficGib: String,
        trafficUnlimited: Boolean,
        disabled: Boolean,
    ) {
        val payload = buildJsonObject {
            put("label", label)
            if (password.isNotBlank()) {
                put("password", password)
            }
            put("vk_hash", vkHash)
            put("ports", ports.ifBlank { "56000,56001,9000" })
            put("is_deactivated", disabled)
            if (unlimited) {
                put("unlimited", true)
            } else if (months != null) {
                put("months", months)
            } else {
                put("expires_at", expiresAt)
            }
            put("traffic_primary_gib", trafficGib.toIntOrNull() ?: 35)
            put("traffic_unlimited", trafficUnlimited)
        }
        postAction("users/create", payload, "Пользователь создан") { result, profile ->
            val user = result as? JsonObject ?: return@postAction
            _state.update {
                it.copy(generatedLinks = GeneratedLinks("Ссылка пользователя", quickLinks(listOf(user), profile)))
            }
        }
    }

    fun createAutoUser(label: String) {
        val payload = buildJsonObject { put("label", label) }
        postAction("users/create-auto", payload, "Пользователь создан автоматически") { result, profile ->
            val user = result as? JsonObject ?: return@postAction
            _state.update {
                it.copy(generatedLinks = GeneratedLinks("Ссылка пользователя", quickLinks(listOf(user), profile)))
            }
        }
    }

    fun createUsersBulk(
        count: Int,
        vkHash: String,
        hashMode: HashMode,
        labelPrefix: String,
        ports: String,
        months: Int?,
        expiresAt: Long,
        unlimited: Boolean,
        trafficGib: String,
        trafficUnlimited: Boolean,
        disabled: Boolean,
    ) {
        val payload = buildJsonObject {
            put("count", count.coerceIn(1, 10))
            put("vk_hash", vkHash)
            put("hash_mode", if (hashMode == HashMode.Rotate) "rotate" else "shared")
            put("label_prefix", labelPrefix)
            put("ports", ports.ifBlank { "56000,56001,9000" })
            put("is_deactivated", disabled)
            if (unlimited) {
                put("unlimited", true)
            } else if (months != null) {
                put("months", months)
            } else {
                put("expires_at", expiresAt)
            }
            put("traffic_primary_gib", trafficGib.toIntOrNull() ?: 35)
            put("traffic_unlimited", trafficUnlimited)
        }
        postAction("users/create-bulk", payload, "Пользователи созданы") { result, profile ->
            val root = result as? JsonObject ?: return@postAction
            val users = root.array("users").mapNotNull { it as? JsonObject }
            if (users.isNotEmpty()) {
                _state.update {
                    it.copy(generatedLinks = GeneratedLinks("Ссылки пользователей", quickLinks(users, profile)))
                }
            }
        }
    }

    fun updateUser(
        user: UserSummary,
        label: String,
        password: String,
        vkHash: String,
        ports: String,
        disabled: Boolean,
    ) {
        val payload = buildJsonObject {
            put("current_password", user.password)
            put("password", password.ifBlank { user.password })
            put("label", label)
            put("vk_hash", vkHash)
            put("ports", ports.ifBlank { "56000,56001,9000" })
            put("is_deactivated", disabled)
        }
        postUserAction("users/update", payload, "Пользователь обновлён")
    }

    fun adjustUserPlan(
        user: UserSummary,
        expirationMode: String,
        daysDelta: String,
        expiresAt: Long,
        trafficMode: String,
        trafficGib: String,
        comment: String,
    ) {
        val payload = buildJsonObject {
            put("password", user.password)
            put("operation_id", UUID.randomUUID().toString())
            put("expiration_mode", expirationMode)
            put("traffic_mode", trafficMode)
            if (expirationMode == "adjust_days") put("days_delta", daysDelta.toIntOrNull() ?: 0)
            if (expirationMode == "set_date") put("expires_at", expiresAt)
            if (trafficMode in setOf("add", "subtract", "set")) put("traffic_gib", trafficGib.toIntOrNull() ?: 0)
            put("comment", comment)
        }
        postUserAction("users/adjust-plan", payload, "Срок и трафик обновлены")
    }

    fun updateUsersBulk(
        users: List<UserSummary>,
        vkHash: String,
        ports: String,
        days: String,
        changeExpiration: Boolean,
        unlimited: Boolean,
    ) {
        val targets = users.distinctBy { it.password }
        if (targets.isEmpty()) {
            _state.update { it.copy(error = "Выберите пользователей") }
            return
        }
        if (vkHash.isBlank() && ports.isBlank() && !changeExpiration) {
            _state.update { it.copy(error = "Укажите, что изменить") }
            return
        }
        val profile = _state.value.activeServer ?: return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val authed = ensureAuthenticated(profile)
                targets.forEach { user ->
                    val payload = buildJsonObject {
                        put("current_password", user.password)
                        put("password", user.password)
                        if (vkHash.isNotBlank()) {
                            put("vk_hash", vkHash)
                        }
                        if (ports.isNotBlank()) {
                            put("ports", ports)
                        }
                        if (changeExpiration) {
                            if (unlimited) {
                                put("unlimited", true)
                            } else {
                                put("days", days.toIntOrNull() ?: 30)
                            }
                        }
                    }
                    api.post(authed, "users/update", payload)
                }
                targets.size
            }.onSuccess { count ->
                _state.update { it.copy(loading = false, message = "Обновлено пользователей: $count") }
                refresh()
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.message ?: "Не удалось обновить пользователей",
                    )
                }
            }
        }
    }

    fun deleteUser(user: UserSummary) {
        postUserAction("users/delete", passwordPayload(user.password), "Пользователь удалён")
    }

    fun unbindUser(user: UserSummary) {
        postUserAction("users/unbind", passwordPayload(user.password), "Устройство отвязано")
    }

    fun resetTraffic(user: UserSummary) {
        postUserAction("users/reset-traffic", passwordPayload(user.password), "Трафик сброшен")
    }

    fun setUserEnabled(user: UserSummary, enabled: Boolean) {
        val payload = buildJsonObject {
            put("current_password", user.password)
            put("password", user.password)
            put("is_deactivated", !enabled)
        }
        postUserAction("users/update", payload, if (enabled) "Пользователь активирован" else "Пользователь отключён")
    }

    fun bulkUserAction(action: UserBulkAction, passwords: List<String>, days: String) {
        if (passwords.isEmpty()) {
            _state.update { it.copy(error = "Выберите пользователей") }
            return
        }
        val actionValue = when (action) {
            UserBulkAction.Activate -> "activate"
            UserBulkAction.Deactivate -> "deactivate"
            UserBulkAction.SetExpiration -> "set_expiration"
            UserBulkAction.ResetTraffic -> "reset_traffic"
            UserBulkAction.Unbind -> "unbind"
            UserBulkAction.Delete -> "delete"
        }
        val payload = buildJsonObject {
            put("action", actionValue)
            put("passwords", JsonArray(passwords.distinct().map { JsonPrimitive(it) }))
            if (action == UserBulkAction.SetExpiration) {
                put("days", days.toIntOrNull() ?: 30)
            }
        }
        postUserAction("users/bulk-action", payload, "Массовое действие выполнено")
    }

    fun serviceAction(action: String) {
        val payload = buildJsonObject { put("service_action", action) }
        postUserAction("service", payload, "Команда отправлена")
    }

    private fun postUserAction(route: String, payload: JsonObject, success: String) {
        postAction(route, payload, success)
    }

    private fun postAction(
        route: String,
        payload: JsonObject,
        success: String,
        onResult: (JsonElement, ServerProfile) -> Unit = { _, _ -> },
    ) {
        val profile = _state.value.activeServer ?: return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val authed = ensureAuthenticated(profile)
                val result = api.post(authed, route, payload)
                onResult(result, authed)
                _state.update { it.copy(message = success) }
                refresh()
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        loading = false,
                        error = error.message ?: "Команда не выполнена",
                    )
                }
            }
        }
    }

    private suspend fun ensureAuthenticated(profile: ServerProfile): ServerProfile {
        if (profile.token.isNotBlank()) {
            val session = runCatching { api.session(profile) }
            if (session.isSuccess) return profile
            val failure = session.exceptionOrNull()!!
            // Only a rejected token permits re-login; connectivity, TLS and other HTTP failures do not.
            if (profile.deploymentMode == "attached" && (failure !is ApiException || failure.httpStatus != 401)) throw failure
        }
        if (profile.password.isBlank()) {
            markServer(profile.id, ConnectionStatus.AuthRequired)
            throw ApiException("Нужно заново ввести пароль")
        }
        val login = api.login(profile, profile.password)
        val updated = profile.copy(
            token = login.token,
            version = login.version.ifBlank { profile.version },
            lastStatus = ConnectionStatus.Online,
            lastCheckedAt = now(),
        )
        replaceAndPersist(updated)
        return updated
    }

    private suspend fun replaceAndPersist(profile: ServerProfile) {
        val next = _state.value.servers.map { if (it.id == profile.id) profile else it }
        persist(next, _state.value.activeServerId ?: profile.id)
        _state.update { it.copy(servers = next) }
    }

    private suspend fun markServer(id: String, status: ConnectionStatus) {
        val next = _state.value.servers.map {
            if (it.id == id) it.copy(lastStatus = status, lastCheckedAt = now()) else it
        }
        persist(next, _state.value.activeServerId)
        _state.update { it.copy(servers = next) }
    }

    private fun recordUserHistory(serverId: String, users: List<UserSummary>) {
        val timestamp = now()
        val currentPasswords = users.map { it.password }.toSet()
        favoriteUsersByServer = favoriteUsersByServer + (serverId to favoritesFor(serverId).filter { it in currentPasswords }.toSet())
        val previous = userHistoryByServer[serverId].orEmpty().filter { it.password in currentPasswords }
        val next = users.flatMap { user ->
            val history = previous.filter { it.password == user.password }
            val snapshot = UserHistoryPoint(
                password = user.password,
                checkedAt = timestamp,
                active = user.activeNow,
                connected = user.connected,
                recentlyActive = user.recentlyActive,
                bound = user.bound,
                deactivated = user.deactivated,
                expired = user.expired,
                totalBytes = user.totalBytes,
                todayBytes = user.todayBytes,
                lastActivityAt = user.lastActivityAt,
            )
            val last = history.lastOrNull()
            val merged = if (last != null && timestamp - last.checkedAt < HISTORY_MIN_INTERVAL_MS) {
                history.dropLast(1) + snapshot
            } else {
                history + snapshot
            }
            merged.takeLast(HISTORY_POINTS_PER_USER)
        }
        userHistoryByServer = userHistoryByServer + (serverId to next)
    }

    private fun favoritesFor(serverId: String?): Set<String> =
        serverId?.let { favoriteUsersByServer[it] }.orEmpty()

    private fun historyFor(serverId: String?): Map<String, List<UserHistoryPoint>> =
        serverId
            ?.let { userHistoryByServer[it] }
            .orEmpty()
            .groupBy { it.password }

    private suspend fun persist(servers: List<ServerProfile>, activeId: String?) {
        store.save(
            StoredState(
                activeServerId = activeId,
                servers = servers,
                themeMode = _state.value.themeMode,
                favoriteUsers = favoriteUsersByServer.mapValues { it.value.sorted() },
                userHistory = userHistoryByServer,
            ),
        )
    }

    private fun passwordPayload(password: String): JsonObject =
        buildJsonObject { put("password", password) }

    private fun parseOverview(root: JsonObject): OverviewSummary {
        val stats = root.obj("stats")
        val system = root.obj("system")
        return OverviewSummary(
            active = stats.nullableInt("active"),
            total = stats.nullableInt("total"),
            users = root.nullableInt("users"),
            devices = root.nullableInt("devices"),
            onlineDevices = root.nullableInt("online_devices"),
            uploadGb = stats["up_gb"].asTextOrNull()?.takeIf { it.isNotBlank() },
            downloadGb = stats["down_gb"].asTextOrNull()?.takeIf { it.isNotBlank() },
            nat = stats.text("nat"),
            uptime = stats.text("uptime"),
            cpuPercent = system.text("cpu_percent", "-"),
            memoryPercent = system.obj("memory").text("percent", "-"),
            diskPercent = root.obj("disk").text("percent", "-"),
            serviceActive = root.obj("service").nullableBool("active"),
            serviceExists = root.obj("service").nullableBool("exists"),
            binaryExists = root.obj("service").nullableBool("binary"),
            ipForward = root.obj("service").text("ip_forward"),
            publicHost = root.text("public_host"),
            tlsMode = root.text("tls_mode"),
            httpsPort = root.int("https_port", 443),
        )
    }

    private fun parseUsers(root: JsonObject): List<UserSummary> =
        root.array("users").mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val device = obj.objOrNull("device")
            UserSummary(
                password = obj.text("password"),
                label = obj.text("label"),
                deviceId = obj.text("device_id"),
                deviceIp = device?.text("ip").orEmpty(),
                expiresAt = obj.long("expires_at"),
                downBytes = obj.long("down_bytes"),
                upBytes = obj.long("up_bytes"),
                vkHash = obj.text("vk_hash"),
                ports = obj.text("ports", "56000,56001,9000"),
                deactivated = obj.bool("is_deactivated"),
                expired = obj.bool("expired"),
                connected = obj.bool("connected"),
                recentlyActive = obj.bool("recently_active"),
                connectionState = obj.text("connection_state"),
                lastHandshake = obj.long("last_handshake"),
                lastUploadAt = obj.long("last_upload_at"),
                lastDownloadAt = obj.long("last_download_at"),
                lastSeenAt = obj.long("last_seen_at"),
                trafficCurrentDownBytes = obj.long("traffic_current_down_bytes", obj.long("down_bytes")),
                trafficCurrentUpBytes = obj.long("traffic_current_up_bytes", obj.long("up_bytes")),
                trafficTodayDownBytes = obj.long("traffic_today_down_bytes"),
                trafficTodayUpBytes = obj.long("traffic_today_up_bytes"),
                trafficTotalDownBytes = obj.long("traffic_total_down_bytes", obj.long("down_bytes")),
                trafficTotalUpBytes = obj.long("traffic_total_up_bytes", obj.long("up_bytes")),
                trafficManaged = obj.bool("traffic_managed"),
                trafficUnlimited = obj.bool("traffic_unlimited", true),
                trafficQuotaUsedBytes = obj.long("traffic_quota_used_bytes"),
                trafficRemainingBytes = obj.long("traffic_remaining_bytes"),
                trafficLimitBytes = obj.long("traffic_limit_bytes"),
                trafficPrimaryRemainingBytes = obj.long("traffic_primary_remaining_bytes"),
                trafficExtraRemainingBytes = obj.long("traffic_extra_remaining_bytes"),
                quotaExhausted = obj.bool("quota_exhausted"),
                personalUrl = obj.text("personal_url"),
                rawPort = obj.int("raw_port").takeIf { it in 1..65535 },
                directPort = obj.int("direct_port").takeIf { it in 1..65535 },
            )
        }

    private fun parseLogs(root: JsonObject): List<String> =
        root.array("lines").mapNotNull { it.asTextOrNull() }

    private fun parseLogsMeta(root: JsonObject): LogsMeta =
        LogsMeta(
            source = root.text("source", _state.value.logsMeta.source),
            title = root.text("title", "Журнал WDTT"),
            units = root.array("units").mapNotNull { item ->
                val obj = item as? JsonObject ?: return@mapNotNull null
                ServiceUnitStatus(
                    unit = obj.text("unit"),
                    active = obj.bool("active"),
                )
            },
        )

    private fun quickLinks(users: List<JsonObject>, profile: ServerProfile): String =
        users.joinToString("\n") { user ->
            val ports = user.text("ports", "56000,56001,9000")
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
            val host = runCatching { URI(profile.baseUrl).host }
                .getOrNull()
                .orEmpty()
                .ifBlank { profile.baseUrl.removePrefix("https://").removePrefix("http://").trimEnd('/') }
            listOf(
                "wdtt://$host",
                ports.getOrElse(0) { "56000" },
                ports.getOrElse(1) { "56001" },
                ports.getOrElse(2) { "9000" },
                user.text("password"),
                user.text("vk_hash"),
            ).joinToString(":")
        }

    private fun parseVkHashes(root: JsonObject): List<String> =
        root.array("hashes").mapNotNull { it.asTextOrNull() }.distinct()

    private fun parseTelegramSettings(root: JsonObject): TelegramSettings =
        TelegramSettings(
            enabled = root.bool("enabled"),
            adminId = root.text("admin_id"),
            botTokenSet = root.bool("bot_token_set"),
            botTokenHint = root.text("bot_token_hint"),
            serviceActive = root.bool("service_active"),
        )

    private fun parseCleanupResult(root: JsonObject): CleanupResult =
        CleanupResult(
            applied = root.bool("applied"),
            keepDays = root.int("keep_days", 14),
            estimatedFreedBytes = root.long("estimated_freed_bytes"),
            items = root.array("items").mapNotNull { item ->
                val obj = item as? JsonObject ?: return@mapNotNull null
                CleanupItem(
                    target = obj.text("target"),
                    beforeBytes = obj.long("before_bytes"),
                    freedBytes = obj.long("freed_bytes"),
                    remainingBytes = obj.long("remaining_bytes", -1L),
                    available = obj.bool("available", true),
                    detail = obj.text("detail"),
                    error = obj.text("error"),
                    command = obj.text("command"),
                    files = obj.array("files").mapNotNull { file ->
                        val fileObj = file as? JsonObject ?: return@mapNotNull null
                        CleanupFile(
                            name = fileObj.text("name"),
                            path = fileObj.text("path"),
                            bytes = fileObj.long("bytes"),
                            beforeBytes = fileObj.long("before_bytes", fileObj.long("bytes")),
                            afterBytes = fileObj.long("after_bytes", fileObj.long("bytes")),
                            exists = fileObj.bool("exists"),
                            cleared = fileObj.bool("cleared"),
                            skipped = fileObj.bool("skipped"),
                            error = fileObj.text("error"),
                            warning = fileObj.text("warning"),
                        )
                    },
                )
            },
        )

    private fun parseSubscription(root: JsonObject): QwdttSubscription =
        QwdttSubscription(
            name = root.text("subscriptionName", "WDTT"),
            description = root.text("description"),
            updatedAt = root.text("updatedAt"),
            trafficUsedMb = root.double("trafficUsedMb"),
            profiles = root.array("profiles").mapNotNull { item ->
                ProfileTools.subscriptionProfile(item, root.text("subscriptionName", "server"))
            },
        )

    private fun localSubscription(server: ServerProfile, users: List<UserSummary>): QwdttSubscription =
        QwdttSubscription(
            name = "WDTT ${server.name}",
            description = server.baseUrl,
            updatedAt = java.time.Instant.now().toString(),
            trafficUsedMb = users.sumOf { it.totalBytes }.toDouble() / 1024.0 / 1024.0,
            profiles = users.map { ProfileTools.userProfile(server, it) },
        )

    private fun exportTitle(format: String): String =
        when (format) {
            "wdtt" -> "WDTT-ссылка"
            "json" -> "qWDTT JSON"
            "file" -> ".qwdtt"
            else -> "qWDTT-ссылка"
        }

    private fun now(): Long = System.currentTimeMillis()

    private companion object {
        const val HISTORY_MIN_INTERVAL_MS = 60_000L
        const val HISTORY_POINTS_PER_USER = 24
    }
}

private fun QwdttProfile.qwdttKey(): String = "$peer|$password|$hashes|$rawPort|$directPort|$wgPort"

private fun JsonObject.obj(key: String): JsonObject = objOrNull(key) ?: JsonObject(emptyMap())

private fun JsonObject.objOrNull(key: String): JsonObject? = this[key] as? JsonObject

private fun JsonObject.array(key: String): JsonArray = this[key] as? JsonArray ?: JsonArray(emptyList())

private fun JsonObject.text(key: String, default: String = ""): String =
    this[key].asTextOrNull() ?: default

private fun JsonObject.nullableInt(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull
private fun JsonObject.nullableBool(key: String): Boolean? = (this[key] as? JsonPrimitive)?.booleanOrNull

private fun JsonObject.int(key: String, default: Int = 0): Int =
    this[key]?.jsonPrimitive?.intOrNull ?: default

private fun JsonObject.long(key: String, default: Long = 0): Long =
    this[key]?.jsonPrimitive?.longOrNull ?: default

private fun JsonObject.bool(key: String, default: Boolean = false): Boolean =
    this[key]?.jsonPrimitive?.booleanOrNull ?: default

private fun JsonObject.double(key: String, default: Double = 0.0): Double =
    this[key]?.jsonPrimitive?.content?.toDoubleOrNull() ?: default

private fun JsonElement?.asTextOrNull(): String? =
    when (this) {
        null, JsonNull -> null
        is JsonPrimitive -> content
        else -> null
    }
