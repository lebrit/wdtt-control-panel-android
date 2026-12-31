package com.lebrit.wdttpanel

import com.lebrit.wdttpanel.data.PanelApiClient
import com.lebrit.wdttpanel.data.ProfileTools
import com.lebrit.wdttpanel.model.*
import com.sun.net.httpserver.HttpServer
import com.sun.net.httpserver.HttpsServer
import com.sun.net.httpserver.HttpsConfigurator
import okhttp3.OkHttpClient
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class AttachedAndProfileTest {
    private val id = "a".repeat(64)
    private fun obj(text: String): JsonObject = Json.parseToJsonElement(text).jsonObject

    @Test fun freshAttachedSnapshotUsesMonotonicAgeAndFailsClosed() {
        val server = ServerProfile("fake", "Demo", "https://example.test", deploymentMode = "attached",
            lastStatus = ConnectionStatus.Online, lastCheckedAt = Long.MAX_VALUE)
        val snapshot = AppUiState(servers = listOf(server), activeServerId = server.id,
            attachedOverview = AttachedOverview(true, 1, 1, 1),
            attachedCapabilities = AttachedCapabilities(setOf("list", "create")),
            attachedUsers = emptyList(), attachedCheckedElapsedMs = 10_000L)
        assertTrue(snapshot.attachedFresh(10_000L)) // immediate recomposition before the next timer tick
        assertTrue(snapshot.canManageAttached("create", 10_000L))
        assertTrue(snapshot.canManageAttached("create", 130_000L))
        assertFalse(snapshot.canManageAttached("create", 130_001L))
        assertFalse(snapshot.attachedFresh(9_999L))
        assertFalse(snapshot.copy(attachedCheckedElapsedMs = null).canManageAttached("create", 10_000L))
        assertFalse(snapshot.copy(loading = true).canManageAttached("create", 10_000L))
        assertFalse(snapshot.copy(attachedUsers = null).canManageAttached("create", 10_000L))
        assertFalse(snapshot.copy(attachedOverview = AttachedOverview(false, null, null, null)).canManageAttached("create", 10_000L))
        assertFalse(snapshot.copy(attachedCapabilities = AttachedCapabilities(setOf("list"))).canManageAttached("create", 10_000L))
        assertFalse(snapshot.copy(servers = listOf(server.copy(lastStatus = ConnectionStatus.Offline))).canManageAttached("create", 10_000L))
        assertTrue(snapshot.copy(servers = listOf(server.copy(lastCheckedAt = 0))).canManageAttached("create", 10_000L))
        assertTrue(snapshot.canOpenAttachedFilter(AttachedUserFilter.Bound)) // may browse stale snapshot
        assertFalse(snapshot.copy(attachedOverview = AttachedOverview(true, 1, null, 1)).canOpenAttachedFilter(AttachedUserFilter.Bound))
    }

    @Test fun autoRefreshIsThrottledAndNeverRetriesRejectedLogin() {
        val profile = ServerProfile("fake", "Demo", "https://example.test", deploymentMode = "attached", lastStatus = ConnectionStatus.Online)
        val state = AppUiState(servers = listOf(profile), activeServerId = profile.id)
        assertTrue(state.attachedRefreshDue(100L, null))
        assertFalse(state.attachedRefreshDue(45_099L, 100L))
        assertTrue(state.attachedRefreshDue(45_100L, 100L))
        assertFalse(state.copy(loading = true).attachedRefreshDue(90_000L, 100L))
        assertFalse(state.copy(servers = listOf(profile.copy(lastStatus = ConnectionStatus.AuthRequired))).attachedRefreshDue(90_000L, 100L))
        assertFalse(state.copy(servers = listOf(profile.copy(deploymentMode = "legacy"))).attachedRefreshDue(90_000L, 100L))
    }

    @Test fun responsiveMetricsRespectLargeFontAndNarrowViewport() {
        assertEquals(3, attachedMetricColumns(600f, 1f))
        assertEquals(2, attachedMetricColumns(330f, 1f))
        assertEquals(1, attachedMetricColumns(330f, 1.5f))
        assertEquals(1, attachedMetricColumns(250f, 2f))
        assertEquals(2, attachedMetricColumns(640f, 2f))
    }

    @Test fun filtersAndSortingKeepUnknownSeparateFromZero() {
        val rows = AttachedUser.parseList(obj("""{"users":[
            {"id":"${"a".repeat(64)}","label":"Z","device_ids":["${"f".repeat(64)}"],"active_devices":1,"down_bytes":10,"up_bytes":20,"expires_at":100,"is_deactivated":false},
            {"id":"${"b".repeat(64)}","label":"B","device_ids":[],"active_devices":0,"down_bytes":0,"up_bytes":0,"expires_at":200,"is_deactivated":true},
            {"id":"${"c".repeat(64)}","label":"A","device_ids":null,"active_devices":null,"down_bytes":null,"up_bytes":null,"expires_at":null,"is_deactivated":null},
            {"id":"${"d".repeat(64)}","label":"D","device_ids":["${"e".repeat(64)}"],"active_devices":0,"down_bytes":1,"up_bytes":null,"expires_at":50,"is_deactivated":false}
        ]}"""))
        assertEquals(listOf("Z","D"), rows.filter(AttachedUserFilter.Bound::matches).map { it.label })
        assertEquals(listOf("Z"), rows.filter(AttachedUserFilter.Active::matches).map { it.label })
        assertEquals(listOf("A"), rows.filter(AttachedUserFilter.Active::unknown).map { it.label })
        assertEquals(listOf("A","B","D","Z"), AttachedUserSort.Name.sort(rows).map { it.label })
        assertEquals(listOf("Z","B","A","D"), AttachedUserSort.TrafficTotal.sort(rows).map { it.label })
        assertEquals(listOf("Z","D","B","A"), AttachedUserSort.TrafficRx.sort(rows).map { it.label })
        assertEquals(listOf("Z","B","A","D"), AttachedUserSort.TrafficTx.sort(rows).map { it.label })
        assertEquals(listOf("D","Z","B","A"), AttachedUserSort.Bound.sort(rows).map { it.label })
        assertEquals(listOf("Z","B","D","A"), AttachedUserSort.Active.sort(rows).map { it.label })
        assertEquals(listOf("D","Z","B","A"), AttachedUserSort.Expiry.sort(rows).map { it.label })
        assertEquals(listOf("D","Z","B","A"), AttachedUserSort.Status.sort(rows).map { it.label })
        assertFalse(AttachedUserSort.TrafficRx.available(rows, false))
        assertTrue(AttachedUserSort.TrafficRx.available(rows, true))
        assertFalse(AttachedUserSort.Active.available(listOf(rows[2]), true))
    }

    @Test fun realReadPathAcceptsNativeShapeAndRejectsPartialSnapshot() = runBlocking {
        val fixture = secureFixture()
        var failed = false
        var reachable = true
        val routes = CopyOnWriteArrayList<String>()
        val capability = """{"users":{"list":true,"create":true,"update":true,"activate":true,"deactivate":true,"delete":true,"unbind_device":true,"export_profile":true},"metrics":{"host":false,"route_health":false,"relay_health":false,"traffic_counters":true,"quotas":false,"speed":false},"system_actions":false}"""
        fixture.server.createContext("/api/v1/") { e ->
            val route = e.requestURI.path.removePrefix("/api/v1/")
            val bearer = e.requestHeaders.getFirst("Authorization")
            routes.add(route)
            e.requestBody.close()
            val payload = when (route) {
                "info" -> { assertNull(bearer); """{"mode":"attached"}""" }
                "auth/login" -> """{"token":"synthetic-token","server":{"panel_version":"test"}}"""
                "auth/session" -> { assertEquals("Bearer synthetic-token", bearer); "{}" }
                "attached/capabilities" -> """{"mode":"attached","capabilities":$capability,"metrics_available":false,"generated_password_limit":10,"native_get_may_cleanup_expired":true}"""
                "attached/overview" -> """{"mode":"attached","capabilities":$capability,"metrics_available":false,"generated_password_limit":10,"deployment":{"mode":"attached","capabilities":$capability,"metrics_available":false},"admin_api_reachable":$reachable,"users":1,"devices":1,"active_devices":1,"stats":null,"host_metrics":null,"tunnel_health":null,"quota":null}"""
                "attached/users" -> """{"mode":"attached","users":[{"id":"$id","label":"Demo","vk_hash":null,"vk_hash_present":false,"ports":null,"legacy_ports_present":false,"max_devices":1,"device_ids":["${"b".repeat(64)}"],"expires_at":2000000000,"is_deactivated":false,"down_bytes":0,"up_bytes":4,"active_devices":1,"raw_port":56003,"direct_port":null,"native_raw_supported":true,"native_direct_supported":false}],"password_limit":10}"""
                else -> "{}"
            }
            if (route.startsWith("attached/")) assertEquals("Bearer synthetic-token", bearer)
            if (route == "attached/users" && failed) e.reply(503, """{"ok":false,"error":"temporary"}""")
            else e.reply(200, """{"ok":true,"result":$payload}""")
        }
        fixture.server.start()
        try {
            val api = fixture.api
            val initial = fixture.profile.copy(token = "")
            val profile = initial.copy(token = api.login(initial, "synthetic").token)
            api.session(profile)
            val snapshot = api.readAttachedSnapshot(profile)
            assertTrue(snapshot.capabilities.permits("create"))
            assertEquals(1, snapshot.overview.users)
            assertEquals(1, snapshot.users?.size)
            assertEquals(1, snapshot.users?.first()?.activeDevices)
            assertEquals(0L, snapshot.users?.first()?.downBytes)
            failed = true
            val error = runCatching { api.readAttachedSnapshot(profile) }.exceptionOrNull()
            assertTrue(error is com.lebrit.wdttpanel.data.ApiException && error.httpStatus == 503)
            failed = false
            reachable = false
            val countBefore = routes.count { it == "attached/users" }
            val unavailable = api.readAttachedSnapshot(profile)
            assertEquals(false, unavailable.overview.adminApiReachable)
            assertNull(unavailable.users)
            assertEquals(countBefore, routes.count { it == "attached/users" })
            reachable = true
            assertEquals(1, api.readAttachedSnapshot(profile).users?.size)
            assertEquals(1, routes.count { it == "auth/login" })
        } finally { fixture.server.stop(0) }
    }

    @Test fun capabilitiesDefaultDeny() {
        val missing = AttachedCapabilities.parse(obj("{}"))
        assertFalse(missing.permits("delete"))
        assertFalse(missing.trafficCounters)
        val enabled = AttachedCapabilities.parse(obj("""{"mode":"attached","capabilities":{"users":{"list":true,"delete":false,"export_profile":true,"unknown":true},"metrics":{"traffic_counters":true}},"generated_password_limit":10}"""))
        assertTrue(enabled.permits("list")); assertTrue(enabled.permits("export_profile"))
        assertFalse(enabled.permits("delete")); assertFalse(enabled.permits("unknown"))
        assertEquals(10, enabled.generatedPasswordLimit)
    }

    @Test fun unknownMetricsAreNotZeros() {
        val noData = AttachedOverview.parse(obj("""{"admin_api_reachable":false,"users":null,"devices":null,"active_devices":null}"""))
        assertEquals(false, noData.adminApiReachable)
        assertNull(noData.users); assertNull(noData.devices); assertNull(noData.activeDevices)
        val zero = AttachedOverview.parse(obj("""{"admin_api_reachable":true,"users":0,"devices":0,"active_devices":0}"""))
        assertEquals(0, zero.users); assertEquals(0, zero.activeDevices)
    }

    @Test fun opaqueUserListAndNullableCounters() {
        val rows = AttachedUser.parseList(obj("""{"users":[{"id":"$id","label":"Demo","password":"ignored","vk_hash":null,"vk_hash_present":true,"device_ids":["${"b".repeat(64)}"],"max_devices":2,"active_devices":null,"up_bytes":0,"down_bytes":null,"raw_port":56003,"direct_port":null}]}"""))
        assertEquals(1, rows.size); assertEquals(id, rows[0].id); assertEquals(1, rows[0].deviceIds?.size)
        assertEquals(true, rows[0].vkHashPresent); assertNull(rows[0].activeDevices); assertNull(rows[0].downBytes)
        assertEquals(0L, rows[0].upBytes); assertEquals(56003, rows[0].rawPort)
        assertFalse(rows[0].toString().contains("ignored"))
        assertThrows(IllegalArgumentException::class.java) { AttachedUser.parseList(obj("{}")) }
        assertThrows(IllegalArgumentException::class.java) { AttachedUser.parseList(obj("""{"users":[{"id":"invalid"}]}""")) }
    }

    @Test fun updateOmitsUnchangedFieldsAndNoPorts() {
        val create = AttachedUserInput("Demo", "", 30, 2, "56000,56001,9000").payload()
        assertTrue(create.containsKey("ports")); assertEquals("", create["vk_hash"]?.jsonPrimitive?.content)
        val edit = AttachedUserInput("Demo", null, null, null, "56000,56001,9000").payload(id)
        assertEquals(setOf("id","label"), edit.keys)
    }

    @Test fun qwdttRawJsonAndUrlRoundTrip() {
        val link = "qwdtt://config?name=Demo&peer=example.test%3A56000&hashes=&workers=9&port=9000&pass=fake%2Btest&raw=56003&direct=56002"
        val profile = ProfileTools.parseMany(link).single()
        assertEquals(56003, profile.rawPort); assertEquals(56002, profile.directPort)
        assertEquals("fake+test", profile.password); assertEquals("example.test:56000", profile.peer)
        val exported = ProfileTools.qwdttLink(profile)
        assertTrue(exported.contains("raw=56003")); assertTrue(exported.contains("direct=56002"))
        assertEquals(profile.password, ProfileTools.parseMany(exported).single().password)
        assertEquals(56003, ProfileTools.parseMany(ProfileTools.profileJson(profile)).single().rawPort)
        assertFalse(profile.toString().contains("fake+test"))
    }

    @Test fun legacyLinkPreservesWgPortAndDoesNotInventRaw() {
        val old = "wdtt://example.test:56000:56101:9000:fake-test:hash"
        val profile = ProfileTools.parseMany(old).single()
        assertEquals(56101, profile.wgPort)
        assertEquals(old, ProfileTools.wdttLink(profile))
        assertNull(profile.rawPort); assertFalse(ProfileTools.qwdttLink(profile).contains("raw="))
        assertEquals(56101, ProfileTools.parseMany(ProfileTools.profileJson(profile)).single().wgPort)
    }

    @Test fun attachedExportOmitSharedDiagnosticsCredential() {
        val profile = ProfileTools.attachedProfile(obj("""{"qwdtt_url":"qwdtt://config?name=Demo&peer=example.test%3A56000&pass=fake&dk=shared&raw=56003","rawPort":56003}"""))
        assertEquals(56003, profile.rawPort); assertEquals("", profile.diagnosticsKey)
        assertFalse(ProfileTools.qwdttLink(profile).contains("dk="))
        assertThrows(IllegalArgumentException::class.java) { ProfileTools.attachedProfile(obj("""{"qwdtt_url":"https://example.test"}""")) }
    }

    @Test fun explicitAttachedV1RoutesAndBearer() = runBlocking {
        val observed = CopyOnWriteArrayList<Triple<String,String,String?>>()
        val fixture = secureFixture()
        val server = fixture.server
        server.createContext("/api/v1/") { exchange ->
            val route = exchange.requestURI.path.removePrefix("/api/v1/")
            val body = exchange.requestBody.bufferedReader().use { it.readText() }
            observed.add(Triple(route, body, exchange.requestHeaders.getFirst("Authorization")))
            val result = when (route) {
                "info" -> """{"mode":"attached"}"""
                "attached/capabilities" -> """{"mode":"attached","capabilities":{"users":{"list":true}}}"""
                "attached/overview" -> """{"admin_api_reachable":true,"users":0}"""
                "attached/users" -> """{"users":[]}"""
                "attached/users/profile" -> """{"id":"$id","qwdtt_url":"qwdtt://config?peer=example.test%3A56000&pass=fake"}"""
                else -> "{}"
            }
            val response = """{"ok":true,"result":$result}""".toByteArray()
            exchange.responseHeaders.add("Content-Type","application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        try {
            val p = fixture.profile
            val api = fixture.api
            assertEquals("attached", api.info(p)["mode"]?.jsonPrimitive?.content)
            assertTrue(AttachedCapabilities.parse(api.attachedCapabilities(p)).permits("list"))
            assertEquals(0, AttachedOverview.parse(api.attachedOverview(p)).users)
            assertTrue(AttachedUser.parseList(api.attachedUsers(p)).isEmpty())
            val export = api.attachedUserAction(p,"profile",buildJsonObject { put("id",id) })
            assertEquals("fake",ProfileTools.attachedProfile(export,id).password)
            assertThrows(IllegalArgumentException::class.java) { ProfileTools.attachedProfile(export, "b".repeat(64)) }
            assertEquals(listOf("info","info","attached/capabilities","info","attached/overview","info","attached/users","info","attached/users/profile"), observed.map { it.first })
            assertTrue(observed.filter { it.first == "info" }.all { it.third == null && it.second.isEmpty() })
            assertTrue(observed.filter { it.first != "info" }.all { it.third == "Bearer synthetic" })
            assertEquals(id, obj(observed.last().second)["id"]?.jsonPrimitive?.content)
        } finally { server.stop(0) }
    }

    private data class TlsFixture(val server: HttpsServer, val profile: ServerProfile, val api: PanelApiClient)
    private fun secureFixture(): TlsFixture {
        // Trusted, purpose-built fixture CA/server cert. Production client never uses these certificates.
        val cert = HeldCertificate.Builder().commonName("WDTT fixture")
            .addSubjectAlternativeName("127.0.0.1").build()
        val serverCerts = HandshakeCertificates.Builder().heldCertificate(cert).build()
        val clientCerts = HandshakeCertificates.Builder().addTrustedCertificate(cert.certificate).build()
        val server = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.httpsConfigurator = HttpsConfigurator(serverCerts.sslContext())
        val client = OkHttpClient.Builder().sslSocketFactory(clientCerts.sslSocketFactory(), clientCerts.trustManager).build()
        return TlsFixture(server, ServerProfile("fake", "Mock", "https://127.0.0.1:${server.address.port}", token="synthetic", deploymentMode="attached"), PanelApiClient(client))
    }

    private fun com.sun.net.httpserver.HttpExchange.reply(code: Int, result: String, headers: Map<String,String> = emptyMap()) {
        val response = result.toByteArray()
        responseHeaders.add("Content-Type","application/json")
        headers.forEach { (k,v) -> responseHeaders.add(k,v) }
        sendResponseHeaders(code,response.size.toLong())
        responseBody.use { it.write(response) }
    }

    @Test fun attachedHttpOrExplicitTrustAllBlockedBeforeAnyRequest(): Unit = runBlocking {
        val calls = CopyOnWriteArrayList<String>()
        val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        http.createContext("/") { exchange ->
            calls.add(exchange.requestURI.path)
            exchange.reply(200,"""{"ok":true,"result":{"mode":"attached"}}""")
        }
        http.start()
        try {
            val api = PanelApiClient()
            val p = ServerProfile("fake","Mock","http://127.0.0.1:${http.address.port}",token="synthetic",deploymentMode="attached")
            assertTrue(runCatching { api.info(p) }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertTrue(runCatching { api.login(p,"synthetic") }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertTrue(runCatching { api.attachedOverview(p.copy(deploymentMode = "")) }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertTrue(runCatching { api.attachedOverview(p.copy(baseUrl = "https://127.0.0.1:${http.address.port}",allowInsecureTls=true)) }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertTrue(calls.isEmpty())
        } finally { http.stop(0) }
    }

    @Test fun unknownInsecureCandidateDiscoverAttachedWithoutCredentials(): Unit = runBlocking {
        val calls = CopyOnWriteArrayList<Triple<String,String,String?>>()
        val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        http.createContext("/") { exchange ->
            calls.add(Triple(exchange.requestURI.path,exchange.requestBody.bufferedReader().use { it.readText() },exchange.requestHeaders.getFirst("Authorization")))
            exchange.reply(200,"""{"ok":true,"result":{"mode":"attached"}}""")
        }
        http.start()
        try {
            val api=PanelApiClient()
            val p=ServerProfile("fake","Mock","http://127.0.0.1:${http.address.port}",token="synthetic")
            assertTrue(runCatching { api.info(p) }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertTrue(runCatching { api.login(p,"synthetic") }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertTrue(runCatching { api.session(p) }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertTrue(runCatching { api.post(p,"service/restart") }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertEquals(4,calls.size)
            assertTrue(calls.all { it.first == "/api/v1/info" && it.second.isEmpty() && it.third == null })
        } finally { http.stop(0) }
    }

    @Test fun trustedAttachedNeverFollowsRedirectOrReplaysPost(): Unit = runBlocking {
        val fixture = secureFixture()
        val requests = CopyOnWriteArrayList<String>()
        val sinkCalls = CopyOnWriteArrayList<String>()
        val sink = HttpServer.create(InetSocketAddress("127.0.0.1",0),0)
        sink.createContext("/") { e -> sinkCalls.add(e.requestURI.path); e.reply(200,"{}") }
        sink.start()
        fixture.server.createContext("/api/v1/") { e ->
            val route=e.requestURI.path.removePrefix("/api/v1/")
            requests.add(route)
            e.requestBody.close()
            when (route) {
                "info" -> e.reply(200,"""{"ok":true,"result":{"mode":"attached"}}""")
                "attached/overview" -> e.reply(302,"{}",mapOf("Location" to "http://127.0.0.1:${sink.address.port}/target"))
                "attached/users/profile" -> e.reply(307,"{}",mapOf("Location" to "/api/v1/target"))
                "attached/users/create" -> e.reply(503,"{}",mapOf("Retry-After" to "0"))
                else -> e.reply(200,"{}")
            }
        }
        fixture.server.start()
        try {
            val api=fixture.api
            assertTrue(runCatching { api.attachedOverview(fixture.profile) }.isFailure)
            assertTrue(runCatching { api.attachedUserAction(fixture.profile,"profile",buildJsonObject { put("id",id) }) }.isFailure)
            assertTrue(runCatching { api.attachedUserAction(fixture.profile,"create",buildJsonObject { put("label","synthetic") }) }.isFailure)
            assertEquals(1,requests.count { it == "attached/overview" })
            assertEquals(1,requests.count { it == "attached/users/profile" })
            assertEquals(1,requests.count { it == "attached/users/create" })
            assertFalse(requests.contains("target")); assertTrue(sinkCalls.isEmpty())
        } finally { fixture.server.stop(0); sink.stop(0) }
    }

    @Test fun knownAttachedCannotBeDowngradedByInfo(): Unit = runBlocking {
        val fixture = secureFixture()
        val paths = CopyOnWriteArrayList<String>()
        fixture.server.createContext("/") { e ->
            paths.add(e.requestURI.path)
            e.reply(200,"""{"ok":true,"result":{"mode":"legacy"}}""")
        }
        fixture.server.start()
        try {
            assertTrue(runCatching { fixture.api.attachedUserAction(fixture.profile,"create",buildJsonObject { put("label","synthetic") }) }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertEquals(listOf("/api/v1/info"),paths)
        } finally { fixture.server.stop(0) }
    }

    @Test fun explicitLegacyHttpCompatibility(): Unit = runBlocking {
        val http=HttpServer.create(InetSocketAddress("127.0.0.1",0),0)
        val paths=CopyOnWriteArrayList<String>()
        http.createContext("/") { e ->
            val route=e.requestURI.path.removePrefix("/api/v1/")
            paths.add(route)
            val body=e.requestBody.bufferedReader().use { it.readText() }
            when(route) {
                "info" -> { assertNull(e.requestHeaders.getFirst("Authorization"));assertTrue(body.isEmpty());e.reply(200,"""{"ok":true,"result":{"panel_version":"legacy"}}""") }
                "auth/login" -> { assertTrue(body.contains("synthetic"));e.reply(200,"""{"ok":true,"result":{"token":"synthetic-token"}}""") }
                "auth/session" -> { assertEquals("Bearer synthetic-token",e.requestHeaders.getFirst("Authorization"));e.reply(200,"""{"ok":true,"result":{}}""") }
                else -> e.reply(404,"{}")
            }
        }
        http.start()
        try {
            val api=PanelApiClient()
            val p=ServerProfile("fake","Mock","http://127.0.0.1:${http.address.port}",deploymentMode="legacy",allowInsecureTls=true)
            val token=api.login(p,"synthetic").token
            api.session(p.copy(token=token))
            assertEquals(listOf("info","auth/login","info","auth/session"),paths)
        } finally { http.stop(0) }
    }

    @Test fun productionTrustRejectsUntrustedTlsAndConfiguredTrustAll(): Unit = runBlocking {
        val fixture = secureFixture()
        val requests = CopyOnWriteArrayList<Triple<String,String,String?>>()
        fixture.server.createContext("/") { exchange ->
            requests.add(Triple(exchange.requestURI.path,exchange.requestBody.bufferedReader().use { it.readText() },exchange.requestHeaders.getFirst("Authorization")))
            exchange.reply(200,"""{"ok":true,"result":{"mode":"attached"}}""")
        }
        fixture.server.start()
        try {
            // The production client does not trust the fixture CA; no HTTP request completes TLS.
            assertTrue(runCatching { PanelApiClient().attachedOverview(fixture.profile) }.isFailure)
            assertTrue(requests.isEmpty())
            // Even the trusted fixture is rejected if the user explicitly sets trust-all in attached mode.
            assertTrue(runCatching { fixture.api.attachedOverview(fixture.profile.copy(allowInsecureTls=true)) }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertTrue(requests.isEmpty())
            // Unclassified legacy candidate may discover mode unauthenticated, but never send a secret.
            val candidate=fixture.profile.copy(deploymentMode="",allowInsecureTls=true)
            assertTrue(runCatching { PanelApiClient().login(candidate,"synthetic") }.exceptionOrNull() is com.lebrit.wdttpanel.data.AttachedTransportException)
            assertEquals(1,requests.size)
            assertTrue(requests.all { it.first == "/api/v1/info" && it.second.isEmpty() && it.third == null })
        } finally { fixture.server.stop(0) }
    }
}
