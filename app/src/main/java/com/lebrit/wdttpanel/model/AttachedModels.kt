package com.lebrit.wdttpanel.model

import kotlinx.serialization.json.*
import java.math.BigInteger
import java.util.Locale

/** Separate, restricted API v1 model. Missing data remains unknown, not zero or offline. */
data class AttachedCapabilities(
    val userActions: Set<String> = emptySet(),
    val trafficCounters: Boolean = false,
    val generatedPasswordLimit: Int? = null,
    val limitSource: String = "",
) {
    fun permits(action: String): Boolean = action in userActions
    companion object {
        val knownUserActions = setOf("list", "create", "update", "activate", "deactivate", "delete", "unbind_device", "export_profile")
        fun parse(root: JsonObject): AttachedCapabilities {
            val cap = root.objectValue("capabilities") ?: root.objectValue("deployment")?.objectValue("capabilities")
            val users = cap?.objectValue("users")
            return AttachedCapabilities(
                userActions = knownUserActions.filter { users?.boolValue(it) == true }.toSet(),
                trafficCounters = cap?.objectValue("metrics")?.boolValue("traffic_counters") == true,
                generatedPasswordLimit = root.intValue("generated_password_limit"),
                limitSource = root.stringValue("limit_source").orEmpty(),
            )
        }
    }
}

data class AttachedOverview(
    val adminApiReachable: Boolean?,
    val users: Int?,
    val devices: Int?,
    val activeDevices: Int?,
) {
    companion object {
        fun parse(root: JsonObject) = AttachedOverview(
            adminApiReachable = root.boolValue("admin_api_reachable"),
            users = root.intValue("users"),
            devices = root.intValue("devices"),
            activeDevices = root.intValue("active_devices"),
        )
    }
}

enum class AttachedUserSort {
    Name, TrafficTotal, TrafficRx, TrafficTx, Bound, Active, Expiry, Status;

    private fun total(user: AttachedUser): BigInteger? =
        user.downBytes?.let { rx -> user.upBytes?.let { tx -> BigInteger.valueOf(rx).add(BigInteger.valueOf(tx)) } }

    fun available(users: List<AttachedUser>, trafficCounters: Boolean): Boolean = when (this) {
        Name -> true
        TrafficTotal -> trafficCounters && users.any { total(it) != null }
        TrafficRx -> trafficCounters && users.any { it.downBytes != null }
        TrafficTx -> trafficCounters && users.any { it.upBytes != null }
        Bound -> users.any { it.deviceIds != null }
        Active -> users.any { it.activeDevices != null }
        Expiry -> users.any { it.expiresAt != null }
        Status -> users.any { it.deactivated != null }
    }

    fun sort(users: List<AttachedUser>): List<AttachedUser> {
        val byName = compareBy<AttachedUser> { it.label.lowercase(Locale.ROOT) }.thenBy { it.id }
        val primary = when (this) {
            Name -> byName
            TrafficTotal -> compareByDescending<AttachedUser> { total(it) }
            TrafficRx -> compareByDescending<AttachedUser> { it.downBytes }
            TrafficTx -> compareByDescending<AttachedUser> { it.upBytes }
            Bound -> compareByDescending<AttachedUser> { it.deviceIds?.size }
            Active -> compareByDescending<AttachedUser> { it.activeDevices }
            Expiry -> compareBy<AttachedUser> { it.expiresAt == null }.thenBy { it.expiresAt }
            Status -> compareBy<AttachedUser> { it.deactivated == null }.thenBy { it.deactivated }
        }
        // Nullable descending comparisons keep nulls last; ascending comparisons explicitly do so.
        return users.sortedWith(primary.then(byName))
    }
}

enum class AttachedUserFilter {
    All, Bound, Active;

    fun matches(user: AttachedUser): Boolean = when (this) {
        All -> true
        Bound -> user.deviceIds?.isNotEmpty() == true
        Active -> user.activeDevices?.let { it > 0 } == true
    }

    fun unknown(user: AttachedUser): Boolean = when (this) {
        All -> false
        Bound -> user.deviceIds == null
        Active -> user.activeDevices == null
    }
}

data class AttachedUser(
    val id: String,
    val label: String,
    val vkHashPresent: Boolean?,
    val maxDevices: Int?,
    val deviceIds: List<String>?,
    val expiresAt: Long?,
    val deactivated: Boolean?,
    val downBytes: Long?,
    val upBytes: Long?,
    val activeDevices: Int?,
    val ports: String?,
    val rawPort: Int?,
    val directPort: Int?,
) {
    override fun toString(): String = "AttachedUser(identifiers=redacted)"
    companion object {
        // IDs are opaque and are never treated as credentials or rendered directly.
        private val opaqueId = Regex("^[a-fA-F0-9]{64}$")
        fun parseList(root: JsonObject): List<AttachedUser> =
            (root["users"] as? JsonArray ?: throw IllegalArgumentException("Invalid user list")).map { item ->
                val row = item as? JsonObject ?: throw IllegalArgumentException("Invalid user record")
                val id = row.stringValue("id")?.takeIf(opaqueId::matches) ?: throw IllegalArgumentException("Invalid user identifier")
                AttachedUser(
                    id = id,
                    label = row.stringValue("label").orEmpty().ifBlank { "Без имени" },
                    vkHashPresent = row.boolValue("vk_hash_present"),
                    maxDevices = row.intValue("max_devices"),
                    deviceIds = (row["device_ids"] as? JsonArray)?.map {
                        (it as? JsonPrimitive)?.contentOrNull?.takeIf(opaqueId::matches)
                            ?: throw IllegalArgumentException("Invalid device identifier")
                    }?.distinct(),
                    expiresAt = row.longValue("expires_at"),
                    deactivated = row.boolValue("is_deactivated"),
                    downBytes = row.longValue("down_bytes"),
                    upBytes = row.longValue("up_bytes"),
                    activeDevices = row.intValue("active_devices"),
                    ports = row.stringValue("ports"),
                    rawPort = row.intValue("raw_port")?.takeIf { it in 1..65535 },
                    directPort = row.intValue("direct_port")?.takeIf { it in 1..65535 },
                )
            }.distinctBy { it.id }
    }
}

data class AttachedUserInput(
    val label: String,
    val vkHash: String?,
    val days: Int?,
    val maxDevices: Int?,
    val ports: String? = null,
) {
    override fun toString(): String = "AttachedUserInput(credentials=redacted)"
    fun payload(id: String? = null): JsonObject = buildJsonObject {
        if (id != null) put("id", id)
        put("label", label)
        vkHash?.let { put("vk_hash", it) }
        days?.let { put("days", it) }
        maxDevices?.let { put("max_devices", it) }
        if (id == null) ports?.let { put("ports", it) }
    }
}

private fun JsonObject.objectValue(key: String) = this[key] as? JsonObject
private fun JsonObject.primitiveValue(key: String) = this[key] as? JsonPrimitive
private fun JsonObject.stringValue(key: String) = primitiveValue(key)?.contentOrNull
private fun JsonObject.boolValue(key: String) = primitiveValue(key)?.booleanOrNull
private fun JsonObject.intValue(key: String) = primitiveValue(key)?.intOrNull?.takeIf { it >= 0 }
private fun JsonObject.longValue(key: String) = primitiveValue(key)?.longOrNull?.takeIf { it >= 0 }
