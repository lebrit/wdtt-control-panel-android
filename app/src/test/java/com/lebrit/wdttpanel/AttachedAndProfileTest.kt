package com.lebrit.wdttpanel

import com.lebrit.wdttpanel.data.PanelApiClient
import com.lebrit.wdttpanel.data.ProfileTools
import com.lebrit.wdttpanel.model.*
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class AttachedAndProfileTest {
    private val id = "a".repeat(64)
    private fun obj(text: String): JsonObject = Json.parseToJsonElement(text).jsonObject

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
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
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
            val p = ServerProfile("fake","Mock","http://127.0.0.1:${server.address.port}",token="synthetic")
            val api = PanelApiClient()
            assertEquals("attached", api.info(p)["mode"]?.jsonPrimitive?.content)
            assertTrue(AttachedCapabilities.parse(api.attachedCapabilities(p)).permits("list"))
            assertEquals(0, AttachedOverview.parse(api.attachedOverview(p)).users)
            assertTrue(AttachedUser.parseList(api.attachedUsers(p)).isEmpty())
            val export = api.attachedUserAction(p,"profile",buildJsonObject { put("id",id) })
            assertEquals("fake",ProfileTools.attachedProfile(export,id).password)
            assertThrows(IllegalArgumentException::class.java) { ProfileTools.attachedProfile(export, "b".repeat(64)) }
            assertEquals(listOf("info","attached/capabilities","attached/overview","attached/users","attached/users/profile"), observed.map { it.first })
            assertNull(observed.first().third); assertTrue(observed.drop(1).all { it.third == "Bearer synthetic" })
            assertEquals(id, obj(observed.last().second)["id"]?.jsonPrimitive?.content)
        } finally { server.stop(0) }
    }
}
