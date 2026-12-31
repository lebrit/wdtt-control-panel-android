package com.lebrit.wdttpanel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.os.SystemClock
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lebrit.wdttpanel.model.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AttachedDashboard(state: AppUiState, onRefresh: () -> Unit, onUsers: (AttachedUserFilter) -> Unit) {
    val overview = state.attachedOverview
    val cap = state.attachedCapabilities
    val currentTime = attachedClock()
    val fresh = state.attachedFresh(currentTime)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ПОДКЛЮЧЁННЫЙ СЕРВЕР", style = MaterialTheme.typography.labelLarge)
                    Text(state.activeServer?.name.orEmpty(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val reachable = overview?.adminApiReachable
                        Icon(if (fresh && reachable == true) Icons.Default.CheckCircle else Icons.Default.Warning, null, tint = if (fresh && reachable == true) Color(0xFF15803D) else MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(when {
                            state.loading -> "Обновляем статус Native Admin API"
                            state.activeServer?.lastStatus == ConnectionStatus.AuthRequired -> "Требуется авторизация"
                            !fresh && overview != null -> "Последняя проверка устарела"
                            reachable == true -> "Native Admin API ответил"
                            reachable == false -> "Native Admin API недоступен"
                            else -> "Статус Native Admin API неизвестен"
                        }, fontWeight = FontWeight.Medium)
                    }
                    Text("Последняя попытка: ${attachedCheckedAt(state.activeServer?.lastCheckedAt)}")
                    FilledTonalButton(onClick = onRefresh, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Refresh, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (state.loading) "Обновляем…" else "Обновить статус")
                    }
                    Text("Это проверка управления пользователями, не подтверждение связи через VPN, TURN или зарубежные маршруты.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Text(if (fresh) "Последний ответ API" else "Последний снимок · обновите сервер", style = MaterialTheme.typography.labelLarge)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = attachedMetricColumns(maxWidth.value, LocalDensity.current.fontScale)
                FlowRow(
                    maxItemsInEachRow = columns,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AttachedMetric("Пользователи", overview?.users?.toString(), Modifier.weight(1f), state.canOpenAttachedFilter(AttachedUserFilter.All)) { onUsers(AttachedUserFilter.All) }
                    AttachedMetric("Привязки", overview?.devices?.toString(), Modifier.weight(1f), state.canOpenAttachedFilter(AttachedUserFilter.Bound)) { onUsers(AttachedUserFilter.Bound) }
                    AttachedMetric("Активных устройств", overview?.activeDevices?.toString(), Modifier.weight(1f), state.canOpenAttachedFilter(AttachedUserFilter.Active)) { onUsers(AttachedUserFilter.Active) }
                }
            }
        }
        item {
            AttachedCard("Управление", "Доступно по подтверждённым возможностям") {
                if (cap?.generatedPasswordLimit != null) {
                    Text("Лимит нативных паролей: ${cap.generatedPasswordLimit} (${cap.limitSource.ifBlank { "источник не указан" }})", style = MaterialTheme.typography.bodySmall)
                }
                FilledTonalButton(onClick = { onUsers(AttachedUserFilter.All) }, enabled = state.activeServer != null, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Groups, null)
                    Spacer(Modifier.width(10.dp))
                    Text("Пользователи и профили")
                }
                Text("Ссылка или QR выдаются только для выбранного пользователя.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            AttachedCard("Телеметрия", "Нет данных от подключённого сервера") {
                for (line in listOf("Туннель и маршрутизация", "TURN / relay", "CPU, RAM, диск", "Скорость, лимиты и остаток квоты")) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(line, modifier = Modifier.weight(1f))
                        Text("—", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text("Прочерк означает, что native API не предоставляет этот показатель. Это не ошибка и не нулевое значение. Системные команды, очистка и глобальные настройки недоступны в этом режиме.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

internal fun attachedMetricColumns(widthDp: Float, fontScale: Float): Int {
    val minimum = 120f * fontScale.coerceAtLeast(1f) + 24f
    return (3 downTo 1).firstOrNull { widthDp >= it * minimum + (it - 1) * 10f } ?: 1
}

@Composable
private fun AttachedMetric(label: String, value: String?, modifier: Modifier, navigable: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, enabled = navigable, modifier = modifier, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(value ?: "—", modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                if (navigable) Icon(Icons.Default.ChevronRight, "Открыть список")
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AttachedCard(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            content()
        }
    }
}

private data class PendingAction(val action: String, val user: AttachedUser, val device: String? = null)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AttachedUsersScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onFilter: (AttachedUserFilter) -> Unit,
    onAction: (String, AttachedUser?, AttachedUserInput?, String?) -> Unit,
) {
    val cap = state.attachedCapabilities
    val loaded = state.attachedUsers
    val currentTime = attachedClock()
    val reachable = state.attachedFresh(currentTime) && state.attachedOverview?.adminApiReachable == true
    val enabled: (String) -> Boolean = { action -> state.canManageAttached(action, currentTime) }
    var query by remember(state.activeServerId) { mutableStateOf("") }
    var expandedId by remember(state.activeServerId) { mutableStateOf<String?>(null) }
    var create by remember(state.activeServerId) { mutableStateOf(false) }
    var edit by remember(state.activeServerId) { mutableStateOf<AttachedUser?>(null) }
    var pending by remember(state.activeServerId) { mutableStateOf<PendingAction?>(null) }
    val filter = state.attachedUserFilter
    var sorting by remember(state.activeServerId) { mutableStateOf(AttachedUserSort.Name) }
    var sortMenu by remember(state.activeServerId) { mutableStateOf(false) }
    val users = sorting.sort(loaded.orEmpty().filter { filter.matches(it) && it.label.contains(query.trim(), ignoreCase = true) })
    val unknown = loaded.orEmpty().count { filter.unknown(it) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Пользователи", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(if (loaded == null) "Список не получен" else "${users.size} из ${loaded.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(onClick = { create = true }, enabled = enabled("create")) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Добавить")
                }
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AttachedUserFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { onFilter(option) },
                        enabled = option == AttachedUserFilter.All || state.canOpenAttachedFilter(option),
                        label = { Text(when (option) {
                            AttachedUserFilter.All -> "Все"
                            AttachedUserFilter.Bound -> "С привязками"
                            AttachedUserFilter.Active -> "С активными устройствами"
                        }) },
                    )
                }
            }
            if (filter != AttachedUserFilter.All) {
                Text(if (filter == AttachedUserFilter.Bound) "Показаны пользователи с известными привязками. Раскройте карточку для списка устройств."
                    else "Показаны пользователи с активными устройствами по счётчику API. Конкретное активное устройство не определено.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (unknown > 0) Text("Нет данных для $unknown пользователей.", style = MaterialTheme.typography.bodySmall)
            }
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { sortMenu = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Sort, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Сортировка: ${attachedSortLabel(sorting)}", Modifier.weight(1f))
                    Icon(Icons.Default.ArrowDropDown, null)
                }
                DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                    AttachedUserSort.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(attachedSortLabel(option)) },
                            enabled = option.available(loaded.orEmpty(), cap?.trafficCounters == true),
                            onClick = { sorting = option; sortMenu = false },
                            trailingIcon = { if (sorting == option) Icon(Icons.Default.Check, null) },
                        )
                    }
                }
            }
            Text("Последний выход в сеть не предоставляется native API.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Поиск по имени") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
            )
            if (state.loading || !reachable || (cap?.permits("list") == true && loaded == null)) {
                Text(
                    when {
                        state.loading -> "Обновляем статус сервера…"
                        state.activeServer?.lastStatus == ConnectionStatus.AuthRequired -> "Требуется авторизация. Проверьте пароль сервера."
                        state.attachedOverview?.adminApiReachable == false && state.attachedFresh(currentTime) -> "Native Admin API недоступен. Команды приостановлены."
                        else -> "Управление приостановлено до успешной проверки API."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.loading) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                )
                OutlinedButton(onClick = onRefresh, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Обновить статус")
                }
            } else if (cap?.permits("create") != true) {
                Text("Сервер не разрешил создание пользователей.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (loaded == null) item { AttachedCard("Нет данных") { Text("Обновите сервер вручную. Нулевые значения не подставляются.") } }
        if (loaded != null && loaded.isEmpty()) item { AttachedCard("Список пуст") { Text("Подтверждённых записей нет.") } }
        if (loaded != null && loaded.isNotEmpty() && users.isEmpty()) item { Text("По этому имени пользователей нет.") }
        items(users, key = { it.id }) { user ->
            val expanded = expandedId == user.id
            AttachedCard(
                title = user.label,
                subtitle = if (user.deactivated == true) "Доступ отключён" else if (user.deactivated == false) "Доступ разрешён · не равно онлайн" else "Статус доступа неизвестен",
            ) {
                Row(Modifier.fillMaxWidth().clickable { expandedId = if (expanded) null else user.id }, verticalAlignment = Alignment.CenterVertically) {
                    Text("Устройства: ${user.deviceIds?.size ?: "—"}/${user.maxDevices ?: "—"} · активных: ${user.activeDevices ?: "—"}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = { expandedId = if (expanded) null else user.id }) {
                        Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, if (expanded) "Свернуть" else "Подробнее")
                    }
                }
                Text("Срок: ${attachedExpiry(user.expiresAt)}", style = MaterialTheme.typography.bodySmall)
                if (cap?.trafficCounters == true) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AssistChip(onClick = {}, label = { Text("RX ${attachedBytes(user.downBytes)}") }, enabled = false)
                        AssistChip(onClick = {}, label = { Text("TX ${attachedBytes(user.upBytes)}") }, enabled = false)
                    }
                }
                if (expanded) {
                    HorizontalDivider()
                    Text("VK-хеш: " + when (user.vkHashPresent) { true -> "задан"; false -> "не задан"; null -> "неизвестно" })
                    if (user.rawPort != null) Text("Raw: ${user.rawPort} · внешний порт настроен, связность не проверена")
                    if (user.directPort != null) Text("Direct: ${user.directPort} · связность не проверена")
                    user.deviceIds.orEmpty().forEach { device ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Устройство …${device.takeLast(6)}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { pending = PendingAction("unbind-device", user, device) }, enabled = enabled("unbind_device")) { Text("Отвязать") }
                        }
                    }
                    FilledTonalButton(onClick = { onAction("profile", user, null, null) }, enabled = enabled("export_profile"), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Key, null); Spacer(Modifier.width(8.dp)); Text("Получить ссылку или QR")
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = { edit = user }, enabled = enabled("update")) { Text("Изменить") }
                        if (user.deactivated != null) {
                            val action = if (user.deactivated) "activate" else "deactivate"
                            OutlinedButton(onClick = { pending = PendingAction(action, user) }, enabled = enabled(action)) {
                                Text(if (user.deactivated) "Включить" else "Отключить")
                            }
                        }
                        TextButton(onClick = { pending = PendingAction("delete", user) }, enabled = enabled("delete")) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
    }
    if (create) AttachedEditDialog(null, canSave = enabled("create"), onDismiss = { create = false }) {
        create = false
        onAction("create", null, it, null)
    }
    edit?.let { user -> AttachedEditDialog(user, canSave = enabled("update") && loaded?.any { it.id == user.id } == true, onDismiss = { edit = null }) {
        edit = null
        onAction("update", user, it, null)
    } }
    pending?.let { action ->
        val verb = when (action.action) {
            "delete" -> "Удалить пользователя"
            "activate" -> "Включить доступ"
            "deactivate" -> "Отключить доступ"
            else -> "Отвязать устройство …${action.device?.takeLast(6).orEmpty()}"
        }
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("$verb?") },
            text = { Text("Пользователь: ${action.user.label}. Изменение будет отправлено на выбранный сервер.") },
            confirmButton = {
                Button(enabled = enabled(if (action.action == "unbind-device") "unbind_device" else action.action) &&
                    loaded?.any { it.id == action.user.id && (action.action != "unbind-device" || action.device?.let { id -> it.deviceIds?.contains(id) == true } == true) } == true,
                    onClick = { pending = null; onAction(action.action, action.user, null, action.device) }) { Text("Подтвердить") }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Отмена") } },
        )
    }
}

private fun attachedSortLabel(sort: AttachedUserSort): String = when (sort) {
    AttachedUserSort.Name -> "Имя (А–Я)"
    AttachedUserSort.TrafficTotal -> "Трафик (всего)"
    AttachedUserSort.TrafficRx -> "Трафик RX"
    AttachedUserSort.TrafficTx -> "Трафик TX"
    AttachedUserSort.Bound -> "Число привязок"
    AttachedUserSort.Active -> "Активные устройства"
    AttachedUserSort.Expiry -> "Ближайшее окончание срока"
    AttachedUserSort.Status -> "Включённые сначала"
}

@Composable
private fun AttachedEditDialog(user: AttachedUser?, canSave: Boolean, onDismiss: () -> Unit, onSave: (AttachedUserInput) -> Unit) {
    var label by remember(user?.id) { mutableStateOf(user?.label.orEmpty()) }
    var changeHash by remember(user?.id) { mutableStateOf(user == null) }
    var hash by remember(user?.id) { mutableStateOf("") }
    var days by remember(user?.id) { mutableStateOf(if (user == null) "30" else "") }
    var devices by remember(user?.id) { mutableStateOf(if (user == null) "1" else user.maxDevices?.toString().orEmpty()) }
    var ports by remember(user?.id) { mutableStateOf("") }
    val dayValue = days.toIntOrNull()?.takeIf { it in 1..365 }
    val deviceValue = devices.toIntOrNull()?.takeIf { it in 1..65535 }
    val portsValid = ports.isBlank() || (ports.split(',').size == 3 && ports.split(',').all { it.trim().toIntOrNull()?.let { n -> n in 1..65535 } == true })
    val valid = label.isNotBlank() && (days.isBlank() && user != null || dayValue != null) && (devices.isBlank() && user != null || deviceValue != null) && portsValid
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (user == null) "Новый пользователь" else "Изменить пользователя") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Имя") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = changeHash, onCheckedChange = { changeHash = it })
                    Text(if (user == null) "Указать VK-хеш" else "Заменить / очистить VK-хеш")
                }
                if (changeHash) OutlinedTextField(value = hash, onValueChange = { hash = it }, label = { Text("VK-хеш (пусто — очистить)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Срок в днях (1–365)") }, supportingText = { Text(if (user == null) "С даты создания" else "Пусто — не менять; иначе с сегодняшнего дня") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(value = devices, onValueChange = { devices = it }, label = { Text("Макс. устройств (1–65535)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                if (user == null) OutlinedTextField(value = ports, onValueChange = { ports = it }, label = { Text("DTLS, WG, локальный порт") }, supportingText = { Text("Необязательно, пусто — значения сервера. Например 56000,56001,9000.") }, singleLine = true)
                Text("Квоты, бессрочный доступ и смена портов существующего пользователя не поддерживаются native API.", style = MaterialTheme.typography.bodySmall)
                if (!canSave) Text("Сохранение недоступно до успешной проверки API.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(enabled = valid && canSave, onClick = {
                onSave(AttachedUserInput(label.trim(), hash.trim().takeIf { changeHash }, dayValue, deviceValue, ports.takeIf { it.isNotBlank() }?.split(',')?.joinToString(",") { it.trim() }))
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun attachedClock(): Long {
    val sampled by produceState(SystemClock.elapsedRealtime()) {
        while (true) {
            kotlinx.coroutines.delay(5_000)
            value = SystemClock.elapsedRealtime()
        }
    }
    // A newly received check may be newer than the last UI tick. Sample again at recomposition.
    return maxOf(sampled, SystemClock.elapsedRealtime())
}

private fun attachedCheckedAt(epoch: Long?): String =
    epoch?.takeIf { it > 0L }?.let {
        runCatching { DateTimeFormatter.ofPattern("dd.MM HH:mm:ss", Locale.getDefault()).format(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())) }.getOrNull()
    } ?: "—"

private fun attachedExpiry(epoch: Long?): String =
    epoch?.takeIf { it > 0L }?.let {
        runCatching { DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault()).format(Instant.ofEpochSecond(it).atZone(ZoneId.systemDefault())) }.getOrNull()
    } ?: "—"

private fun attachedBytes(bytes: Long?): String = bytes?.let {
    if (it >= (1L shl 30)) String.format(Locale.getDefault(), "%.2f ГиБ", it.toDouble() / (1L shl 30))
    else String.format(Locale.getDefault(), "%.1f МиБ", it.toDouble() / (1L shl 20))
} ?: "—"
