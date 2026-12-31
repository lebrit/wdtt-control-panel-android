package com.lebrit.wdttpanel.data

import com.lebrit.wdttpanel.model.ServerProfile
import com.lebrit.wdttpanel.model.AttachedCapabilities
import com.lebrit.wdttpanel.model.AttachedOverview
import com.lebrit.wdttpanel.model.AttachedUser
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.RequestBody
import okio.BufferedSink
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class PanelApiClient internal constructor(trustClient: OkHttpClient) {
    constructor() : this(OkHttpClient.Builder().build())

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    // Production uses the platform trust store; the internal constructor permits a fixture CA in JVM tests only.
    private val normalClient = noFollowups(trustClient.newBuilder()).build()
    private val insecureClient by lazy { buildInsecureClient() }

    suspend fun info(profile: ServerProfile): JsonObject {
        // Public discovery never includes a bearer, password or userinfo; this is the only allowed pre-mode probe.
        val result = request(profile = profile, route = "info", auth = false).jsonObject
        verifiedMode(profile, result)
        return result
    }

    private fun verifiedMode(profile: ServerProfile, info: JsonObject): String {
        val mode = when (val advertised = info.text("mode")) {
            "", "legacy" -> "legacy"
            "attached" -> advertised
            else -> throw AttachedTransportException("Неизвестный режим сервера; подключение остановлено")
        }
        // A stored attached binding cannot be silently downgraded by a response.
        if (profile.deploymentMode == "attached" && mode != "attached") {
            throw AttachedTransportException("Режим attached изменился; проверьте адрес сервера")
        }
        if (mode == "attached") requireAttachedTransport(profile)
        return mode
    }

    private suspend fun revalidate(profile: ServerProfile): ServerProfile {
        val discovered = info(profile)
        return profile.copy(deploymentMode = verifiedMode(profile, discovered))
    }

    private fun safeBaseUrl(profile: ServerProfile): HttpUrl {
        val url = normalizeBaseUrl(profile.baseUrl).toHttpUrlOrNull()
            ?: throw AttachedTransportException("Некорректный адрес панели")
        // Disallow embedded credentials and URL query/fragment even for public discovery.
        if (url.username.isNotEmpty() || url.password.isNotEmpty() ||
            url.encodedQuery != null || url.encodedFragment != null) {
            throw AttachedTransportException("Адрес панели не должен содержать логин, пароль, параметры или фрагмент")
        }
        return url
    }

    private fun requireAttachedTransport(profile: ServerProfile) {
        if (profile.allowInsecureTls || !safeBaseUrl(profile).isHttps) {
            throw AttachedTransportException("Attached требует HTTPS с доверенным сертификатом; отключите Self-signed TLS")
        }
    }

    private fun noFollowups(builder: OkHttpClient.Builder): OkHttpClient.Builder = builder
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .retryOnConnectionFailure(false)
        .authenticator(okhttp3.Authenticator.NONE)
        .proxyAuthenticator(okhttp3.Authenticator.NONE)


    suspend fun login(profile: ServerProfile, password: String): LoginResult {
        val payload = buildJsonObject {
            if (profile.username.isNotBlank()) {
                put("username", profile.username)
            }
            put("password", password)
        }
        val result = request(
            profile = profile,
            route = "auth/login",
            method = "POST",
            payload = payload,
            auth = false,
        ).jsonObject
        val token = result.text("token")
        if (token.isBlank()) {
            throw ApiException("Сервер не вернул токен")
        }
        val server = result["server"]?.jsonObject ?: JsonObject(emptyMap())
        val version = server.text("panel_version")
        return LoginResult(token = token, version = version)
    }

    suspend fun session(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "auth/session").jsonObject

    suspend fun overview(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "overview").jsonObject

    suspend fun attachedCapabilities(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "attached/capabilities").jsonObject

    suspend fun attachedOverview(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "attached/overview").jsonObject

    suspend fun attachedUsers(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "attached/users").jsonObject

    internal suspend fun readAttachedSnapshot(profile: ServerProfile): AttachedRead {
        val capabilities = AttachedCapabilities.parse(attachedCapabilities(profile))
        val overview = AttachedOverview.parse(attachedOverview(profile))
        val users = if (overview.adminApiReachable == true && capabilities.permits("list")) {
            AttachedUser.parseList(attachedUsers(profile))
        } else null
        return AttachedRead(capabilities, overview, users)
    }

    suspend fun attachedUserAction(profile: ServerProfile, action: String, payload: JsonObject): JsonObject {
        require(action in setOf("create", "update", "activate", "deactivate", "delete", "unbind-device", "profile"))
        return request(profile, "attached/users/$action", "POST", payload).jsonObject
    }

    suspend fun users(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "users").jsonObject

    suspend fun logs(profile: ServerProfile, source: String = "wdtt", limit: Int = 300): JsonObject =
        request(profile = profile, route = "logs?source=$source&limit=$limit").jsonObject

    suspend fun vkHashes(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "vk-hashes").jsonObject

    suspend fun vkHashesExport(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "vk-hashes/export").jsonObject

    suspend fun vkHashesImport(profile: ServerProfile, content: String): JsonObject {
        val payload = buildJsonObject { put("content", content) }
        return request(profile = profile, route = "vk-hashes/import", method = "POST", payload = payload).jsonObject
    }

    suspend fun telegram(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "telegram").jsonObject

    suspend fun qwdttSubscription(profile: ServerProfile): JsonObject =
        request(profile = profile, route = "qwdtt/subscription").jsonObject

    suspend fun post(profile: ServerProfile, route: String, payload: JsonObject = JsonObject(emptyMap())): JsonElement =
        request(profile = profile, route = route, method = "POST", payload = payload)

    private suspend fun request(
        profile: ServerProfile,
        route: String,
        method: String = "GET",
        payload: JsonObject? = null,
        auth: Boolean = true,
    ): JsonElement = withContext(Dispatchers.IO) {
        val canonicalRoute = route.trimStart('/').substringBefore('?')
        val attachedRoute = canonicalRoute.startsWith("attached/")
        if (attachedRoute || profile.deploymentMode == "attached") requireAttachedTransport(profile)
        safeBaseUrl(profile)

        // Revalidate immediately before ANY authenticated request or write. In particular, an insecure
        // legacy candidate that advertises attached is refused before a login or bearer can be sent.
        val effective = if (canonicalRoute != "info" && (auth || method == "POST")) revalidate(profile) else profile
        if (attachedRoute && effective.deploymentMode != "attached") {
            throw AttachedTransportException("Сервер больше не подтверждает режим attached")
        }
        if (effective.deploymentMode == "attached") {
            requireAttachedTransport(effective)
            if (method == "POST" && canonicalRoute != "auth/login" && !attachedRoute) {
                throw AttachedTransportException("Системные команды недоступны в attached")
            }
        }

        val builder = Request.Builder()
            .url(apiUrl(effective.baseUrl, route))
            .header("Accept", "application/json")
        if (auth) {
            if (effective.token.isBlank()) {
                throw ApiException("Нужно войти на сервер")
            }
            builder.header("Authorization", "Bearer ${effective.token}")
        }
        if (method == "POST") {
            val encoded = (payload ?: JsonObject(emptyMap())).toString().toRequestBody(jsonMediaType)
            // OkHttp can perform HTTP follow-ups (e.g. 503 with Retry-After: 0) even if
            // retryOnConnectionFailure is false. A one-shot body prevents replay of this write.
            val body = object : RequestBody() {
                override fun contentType() = encoded.contentType()
                override fun contentLength() = encoded.contentLength()
                override fun isOneShot() = true
                override fun writeTo(sink: BufferedSink) = encoded.writeTo(sink)
            }
            builder.post(body)
        } else {
            builder.get()
        }

        // Attached is structurally unable to select the trust-all legacy client. Both transports
        // block redirects to prevent endpoint/origin changes and disallow connection replay.
        val selected = if (effective.deploymentMode == "attached" || attachedRoute) normalClient
            else client(effective.allowInsecureTls)
        val response = selected.newCall(builder.build()).execute()
        response.use {
            if (it.code in 300..399) throw AttachedTransportException("Перенаправление запрещено; укажите точный адрес панели")
            val text = it.body.string()
            val root = runCatching { json.parseToJsonElement(text).jsonObject }
                .getOrElse { throw ApiException("Сервер вернул не JSON: HTTP ${response.code}", response.code) }
            val ok = root["ok"]?.jsonPrimitive?.booleanOrNull ?: it.isSuccessful
            if (!it.isSuccessful || !ok) {
                val error = root.text("error").ifBlank { "HTTP ${it.code}" }
                throw ApiException(error, it.code)
            }
            root["result"] ?: root
        }
    }

    private fun apiUrl(baseUrl: String, route: String): String {
        val normalized = normalizeBaseUrl(baseUrl).trimEnd('/')
        return "$normalized/api/v1/${route.trimStart('/')}"
    }

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim()
        val withScheme = when {
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            else -> "https://$trimmed"
        }
        return withScheme.trimEnd('/') + "/"
    }

    private fun client(allowInsecureTls: Boolean): OkHttpClient =
        if (allowInsecureTls) insecureClient else normalClient

    private fun buildInsecureClient(): OkHttpClient {
        val trustManager = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, arrayOf<TrustManager>(trustManager), SecureRandom())
        return noFollowups(OkHttpClient.Builder()
            .sslSocketFactory(sslContext.socketFactory, trustManager)
            .hostnameVerifier { _, _ -> true })
            .build()
    }
}

data class LoginResult(
    val token: String,
    val version: String,
)

class ApiException(message: String, val httpStatus: Int? = null) : RuntimeException(message)

internal data class AttachedRead(val capabilities: AttachedCapabilities, val overview: AttachedOverview, val users: List<AttachedUser>?)

class AttachedTransportException(message: String) : RuntimeException(message)

private fun JsonObject.text(key: String): String =
    when (val value = this[key]) {
        null, JsonNull -> ""
        is JsonPrimitive -> value.content
        else -> ""
    }
