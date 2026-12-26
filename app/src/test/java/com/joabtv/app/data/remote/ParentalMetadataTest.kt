// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.remote

import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Protocol
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import java.net.ServerSocket
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicInteger

class ParentalMetadataTest {
    @Test fun unavailableOrUnknownMetadataNeverAuthorizes() {
        val request = Request.Builder().url("http://127.0.0.1/3/discover/movie?api_key=fixture").build()
        val item = JsonParser.parseString("""{"id":77,"title":"Fixture","genre_ids":[16,10751]}""").asJsonObject
        for ((status, body) in listOf(503 to "{}", 200 to "not json", 200 to """{"release_dates":{"results":[]}}""", 200 to """{"adult":true}""")) {
            val raw = OkHttpClient.Builder().addInterceptor { chain ->
                Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(status).message("fixture").body(body.toResponseBody()).build()
            }.build()
            val cert = ParentalMetadata(raw).certificate(item, request)
            assertTrue(com.joabtv.app.domain.model.ParentalPolicy.blocked(cert, 18))
        }
    }

    @Test fun networkFailureNeverAuthorizes() {
        val request = Request.Builder().url("http://127.0.0.1/3/discover/movie?api_key=fixture").build()
        val item = JsonParser.parseString("""{"id":77,"title":"Fixture","genre_ids":[16,10751]}""").asJsonObject
        val raw = OkHttpClient.Builder().addInterceptor { throw java.io.IOException("simulated offline") }.build()
        assertTrue(com.joabtv.app.domain.model.ParentalPolicy.blocked(ParentalMetadata(raw).certificate(item, request), 18))
    }
    @Test fun discoverCannotOverrideLimitAndCacheDoesNotCacheAuthorization() {
        val detailCalls = AtomicInteger()
        val server = ServerSocket(0, 20, InetAddress.getByName("127.0.0.1"))
        val worker = Thread {
          while (!server.isClosed) runCatching { server.accept().use { socket ->
            val reader = socket.getInputStream().bufferedReader()
            val target = reader.readLine().split(' ')[1].substringBefore('?')
            while (reader.readLine()?.isNotEmpty() == true) { }
            val body = if (target == "/3/movie/22") {
                detailCalls.incrementAndGet()
                """{"adult":false,"release_dates":{"results":[{"iso_3166_1":"BR","release_dates":[{"certification":"18"}]}]}}"""
            } else """{"results":[{"id":22,"title":"Fixture","genre_ids":[16,10751],"adult":false}]}"""
            val bytes = body.toByteArray()
            socket.getOutputStream().apply {
                write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n".toByteArray())
                write(bytes); flush()
            }
          } }
        }.apply { isDaemon = true; start() }
        try {
            var limit = 12
            val raw = OkHttpClient()
            val client = raw.newBuilder().addInterceptor(KidsFilterInterceptor({ true }, { limit }, ParentalMetadata(raw))).build()
            val request = Request.Builder().url("http://127.0.0.1:${server.localPort}/3/discover/movie?certification=18&api_key=fixture").build()
            fun size() = client.newCall(request).execute().use {
                JsonParser.parseString(it.body!!.string()).asJsonObject.getAsJsonArray("results").size()
            }
            assertEquals(0, size())
            limit = 18
            assertEquals(1, size())
            limit = 0
            assertEquals(0, size())
            assertEquals(1, detailCalls.get())
        } finally { server.close(); worker.join(2000) }
    }

    @Test fun genreNeverAuthorizesUnknownClassification() {
        val input = """{"results":[{"id":1,"genre_ids":[16,10751]}]}"""
        assertEquals(0, JsonParser.parseString(filterKidsJson(input)).asJsonObject.getAsJsonArray("results").size())
        assertFalse(kidsBlocked(listOf(27), "L"))
    }
}
