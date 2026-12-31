package com.lebrit.wdttpanel.model

import kotlinx.serialization.Serializable

@Serializable
data class ServerProfile(
    val id: String,
    val name: String,
    val baseUrl: String,
    val username: String = "",
    val password: String = "",
    val token: String = "",
    val allowInsecureTls: Boolean = false,
    val alertsEnabled: Boolean = true,
    val version: String = "",
    val deploymentMode: String = "",
    val lastStatus: ConnectionStatus = ConnectionStatus.Unknown,
    val lastCheckedAt: Long = 0L,
    val lastLatencyMs: Long = 0L,
) {
    override fun toString(): String = "ServerProfile(credentials=redacted)"
}

@Serializable
data class StoredState(
    val activeServerId: String? = null,
    val servers: List<ServerProfile> = emptyList(),
    val themeMode: AppThemeMode = AppThemeMode.System,
    val favoriteUsers: Map<String, List<String>> = emptyMap(),
    val userHistory: Map<String, List<UserHistoryPoint>> = emptyMap(),
)

@Serializable
enum class AppThemeMode {
    System,
    Light,
    Dark,
}

@Serializable
enum class ConnectionStatus {
    Unknown,
    Online,
    Offline,
    AuthRequired,
}

data class OverviewSummary(
    val active: Int? = null,
    val total: Int? = null,
    val users: Int? = null,
    val devices: Int? = null,
    val onlineDevices: Int? = null,
    val uploadGb: String? = null,
    val downloadGb: String? = null,
    val nat: String = "",
    val uptime: String = "",
    val cpuPercent: String = "-",
    val memoryPercent: String = "-",
    val diskPercent: String = "-",
    val serviceActive: Boolean? = null,
    val serviceExists: Boolean? = null,
    val binaryExists: Boolean? = null,
    val ipForward: String = "",
    val publicHost: String = "",
    val tlsMode: String = "",
    val httpsPort: Int = 443,
)

data class UserSummary(
    val password: String,
    val label: String,
    val deviceId: String,
    val deviceIp: String,
    val expiresAt: Long,
    val downBytes: Long,
    val upBytes: Long,
    val vkHash: String,
    val ports: String,
    val deactivated: Boolean,
    val expired: Boolean,
    val connected: Boolean = false,
    val recentlyActive: Boolean = false,
    val connectionState: String = "",
    val lastHandshake: Long = 0L,
    val lastUploadAt: Long = 0L,
    val lastDownloadAt: Long = 0L,
    val lastSeenAt: Long = 0L,
    val trafficCurrentDownBytes: Long = downBytes,
    val trafficCurrentUpBytes: Long = upBytes,
    val trafficTodayDownBytes: Long = 0L,
    val trafficTodayUpBytes: Long = 0L,
    val trafficTotalDownBytes: Long = downBytes,
    val trafficTotalUpBytes: Long = upBytes,
    val trafficManaged: Boolean = false,
    val trafficUnlimited: Boolean = true,
    val trafficQuotaUsedBytes: Long = 0L,
    val trafficRemainingBytes: Long = 0L,
    val trafficLimitBytes: Long = 0L,
    val trafficPrimaryRemainingBytes: Long = 0L,
    val trafficExtraRemainingBytes: Long = 0L,
    val quotaExhausted: Boolean = false,
    val personalUrl: String = "",
    val rawPort: Int? = null,
    val directPort: Int? = null,
) {
    override fun toString(): String = "UserSummary(credentials=redacted)"
    val displayName: String
        get() = label.ifBlank { "Без имени" }

    val bound: Boolean
        get() = deviceId.isNotBlank()

    val activeNow: Boolean
        get() = connected || recentlyActive || connectionState == "online" || connectionState == "active"

    val currentBytes: Long
        get() = trafficCurrentDownBytes + trafficCurrentUpBytes

    val todayBytes: Long
        get() = trafficTodayDownBytes + trafficTodayUpBytes

    val totalBytes: Long
        get() = trafficTotalDownBytes + trafficTotalUpBytes

    val lastActivityAt: Long
        get() = maxOf(lastSeenAt, lastHandshake, lastUploadAt, lastDownloadAt)

    val quotaPercent: Int
        get() = if (trafficLimitBytes <= 0L) 0 else ((trafficQuotaUsedBytes * 100L) / trafficLimitBytes).coerceIn(0L, 100L).toInt()
}

@Serializable
data class UserHistoryPoint(
    val password: String,
    val checkedAt: Long,
    val active: Boolean,
    val connected: Boolean,
    val recentlyActive: Boolean,
    val bound: Boolean,
    val deactivated: Boolean,
    val expired: Boolean,
    val totalBytes: Long,
    val todayBytes: Long,
    val lastActivityAt: Long,
)

data class QwdttProfile(
    val name: String,
    val peer: String,
    val hashes: String,
    val workers: Int,
    val port: Int,
    val password: String,
    val source: String = "local",
    val rawPort: Int? = null,
    val directPort: Int? = null,
    val wgPort: Int = 56001,
    val diagnosticsKey: String = "",
) {
    override fun toString(): String = "QwdttProfile(credentials=redacted)"
}

data class QwdttSubscription(
    val name: String = "WDTT",
    val description: String = "",
    val updatedAt: String = "",
    val trafficUsedMb: Double = 0.0,
    val profiles: List<QwdttProfile> = emptyList(),
)

data class VkHashLibrary(
    val hashes: List<String> = emptyList(),
)

data class TelegramSettings(
    val enabled: Boolean = false,
    val adminId: String = "",
    val botTokenSet: Boolean = false,
    val botTokenHint: String = "",
    val serviceActive: Boolean = false,
)

data class CleanupFile(
    val name: String,
    val path: String,
    val bytes: Long,
    val beforeBytes: Long = bytes,
    val afterBytes: Long = bytes,
    val exists: Boolean,
    val cleared: Boolean = false,
    val skipped: Boolean = false,
    val error: String = "",
    val warning: String = "",
)

data class CleanupItem(
    val target: String,
    val beforeBytes: Long = 0L,
    val freedBytes: Long = 0L,
    val remainingBytes: Long = -1L,
    val available: Boolean = true,
    val detail: String = "",
    val error: String = "",
    val command: String = "",
    val files: List<CleanupFile> = emptyList(),
)

data class CleanupResult(
    val applied: Boolean = false,
    val keepDays: Int = 14,
    val estimatedFreedBytes: Long = 0L,
    val items: List<CleanupItem> = emptyList(),
)

data class ServiceUnitStatus(
    val unit: String,
    val active: Boolean,
)

data class LogsMeta(
    val source: String = "wdtt",
    val title: String = "Журнал WDTT",
    val units: List<ServiceUnitStatus> = emptyList(),
)

data class GeneratedLinks(
    val title: String,
    val links: String,
) {
    override fun toString(): String = "GeneratedLinks(credentials=redacted)"
}

enum class UserBulkAction {
    Activate,
    Deactivate,
    SetExpiration,
    ResetTraffic,
    Unbind,
    Delete,
}

enum class HashMode {
    Shared,
    Rotate,
}

enum class CreateUserMode {
    Manual,
    Auto,
    Bulk,
}

enum class AppTab {
    Dashboard,
    Users,
    Profiles,
    Settings,
    Logs,
    Servers,
}

data class AppUiState(
    val loading: Boolean = false,
    val servers: List<ServerProfile> = emptyList(),
    val activeServerId: String? = null,
    val themeMode: AppThemeMode = AppThemeMode.System,
    val selectedTab: AppTab = AppTab.Servers,
    val overview: OverviewSummary? = null,
    val attachedOverview: AttachedOverview? = null,
    val attachedCapabilities: AttachedCapabilities? = null,
    val attachedUsers: List<AttachedUser>? = null,
    val attachedUserFilter: AttachedUserFilter = AttachedUserFilter.All,
    val attachedProfile: QwdttProfile? = null,
    // Valid only in this process, after a completed attached API read. Never persist as wall time.
    val attachedCheckedElapsedMs: Long? = null,
    val users: List<UserSummary> = emptyList(),
    val favoriteUsers: Set<String> = emptySet(),
    val userHistory: Map<String, List<UserHistoryPoint>> = emptyMap(),
    val logs: List<String> = emptyList(),
    val logsMeta: LogsMeta = LogsMeta(),
    val vkHashes: List<String> = emptyList(),
    val telegram: TelegramSettings = TelegramSettings(),
    val cleanup: CleanupResult? = null,
    val qwdttSubscription: QwdttSubscription? = null,
    val importedProfiles: List<QwdttProfile> = emptyList(),
    val generatedLinks: GeneratedLinks? = null,
    val message: String? = null,
    val error: String? = null,
) {
    val activeServer: ServerProfile?
        get() = servers.firstOrNull { it.id == activeServerId }
    val attached: Boolean get() = activeServer?.deploymentMode == "attached"
    val deploymentKnown: Boolean get() = activeServer?.deploymentMode?.let { it == "legacy" || it == "attached" } == true

    fun attachedFresh(nowElapsedMs: Long): Boolean = attached &&
        activeServer?.lastStatus == ConnectionStatus.Online && attachedOverview != null && attachedCapabilities != null &&
        attachedCheckedElapsedMs?.let { checked -> nowElapsedMs >= checked && nowElapsedMs - checked <= 120_000L } == true

    /** Stale snapshots may be browsed, not mutated. Unknown aggregates are not navigation promises. */
    fun canOpenAttachedFilter(filter: AttachedUserFilter): Boolean =
        attached && attachedCapabilities?.permits("list") == true && attachedUsers != null &&
        when (filter) {
            AttachedUserFilter.All -> attachedOverview?.users != null
            AttachedUserFilter.Bound -> attachedOverview?.devices != null
            AttachedUserFilter.Active -> attachedOverview?.activeDevices != null
        }

    fun attachedRefreshDue(nowElapsedMs: Long, lastAttemptElapsedMs: Long?): Boolean =
        attached && !loading && activeServer?.lastStatus != ConnectionStatus.AuthRequired &&
        (lastAttemptElapsedMs == null || nowElapsedMs - lastAttemptElapsedMs >= 45_000L)

    fun canManageAttached(action: String, nowElapsedMs: Long): Boolean = !loading && attachedFresh(nowElapsedMs) &&
        attachedOverview?.adminApiReachable == true && attachedCapabilities?.permits(action) == true &&
        (attachedCapabilities?.permits("list") != true || attachedUsers != null)
}
