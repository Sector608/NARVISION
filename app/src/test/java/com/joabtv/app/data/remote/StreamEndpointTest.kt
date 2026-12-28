// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.remote

import okhttp3.OkHttpClient
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/** Somente servidor local/timeout simulado; nenhuma fonte ou credencial real. */
class StreamEndpointTest {
    private lateinit var server: ServerSocket
    private lateinit var base: String
    private val replies = LinkedBlockingQueue<Pair<Int, String>>()
    private val paths = java.util.Collections.synchronizedList(mutableListOf<String>())
    private val client = OkHttpClient.Builder().retryOnConnectionFailure(false)
        .callTimeout(2, TimeUnit.SECONDS).build()
    private var pauses = 0

    @Before fun start() {
        server = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
        base = "http://127.0.0.1:${server.localPort}"
        Thread {
            while (!server.isClosed) {
                val socket = try { server.accept() } catch (_: IOException) { break }
                try { socket.use {
                    socket.soTimeout = 2000
                    val input = socket.getInputStream().bufferedReader()
                    paths.add(input.readLine().split(' ')[1])
                    while (!input.readLine().isNullOrEmpty()) { }
                    val (code, body) = replies.poll() ?: (500 to "")
                    val bytes = body.toByteArray(Charsets.UTF_8)
                    socket.getOutputStream().apply {
                        write("HTTP/1.1 $code Test\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n".toByteArray())
                        write(bytes); flush()
                    }
                } } catch (_: IOException) { }
            }
        }.apply { isDaemon = true }.start()
    }

    @After fun stop() {
        server.close()
        client.dispatcher.executorService.shutdown()
        client.connectionPool.evictAll()
    }

    private fun parse(body: String): List<String> {
        val streams = JSONObject(body).optJSONArray("streams") ?: return emptyList()
        return (0 until streams.length()).map { streams.getString(it) }
    }
    private fun query() = queryStreamCandidates(listOf("tt123", "tmdb:123"),
        fetch = { fetchStreamBody(client, "$base/$it") { pauses++ } }, parse = ::parse)
    private fun reply(code: Int = 200, body: String = "{\"streams\":[\"fixture\"]}") { replies.add(code to body) }

    @Test fun emptyImdbResponseStillFallsBackToTmdb() {
        reply(body = "{\"streams\":[]}"); reply()
        assertEquals(listOf("fixture"), query())
        assertEquals(listOf("/tt123", "/tmdb:123"), paths)
    }
    @Test fun healthyProviderDoesNotQueryAnotherId() {
        reply()
        assertEquals(listOf("fixture"), query())
        assertEquals(listOf("/tt123"), paths)
    }
    @Test fun http404StillAllowsAlternateIdWithoutColdStartRetry() {
        reply(404, ""); reply()
        assertEquals(listOf("fixture"), query())
        assertEquals(listOf("/tt123", "/tmdb:123"), paths)
        assertEquals(0, pauses)
    }
    @Test fun malformedResponseDoesNotDiscardAlternateId() {
        reply(body = "not json"); reply()
        assertEquals(listOf("fixture"), query())
        assertEquals(2, paths.size)
    }
    @Test fun coldStartRetriesOnceOnSameId() {
        reply(503, ""); reply()
        assertEquals(listOf("fixture"), query())
        assertEquals(listOf("/tt123", "/tt123"), paths)
        assertEquals(1, pauses)
    }
    @Test fun repeatedGatewayFailureIsBoundedAndAlternateIdStillWorks() {
        reply(502, ""); reply(504, ""); reply()
        assertEquals(listOf("fixture"), query())
        assertEquals(listOf("/tt123", "/tt123", "/tmdb:123"), paths)
        assertEquals(1, pauses)
    }
    @Test fun transportTimeoutDoesNotStartAnotherFullWaitForTmdb() {
        var calls = 0
        val offline = client.newBuilder().addInterceptor {
            calls++; throw SocketTimeoutException("simulated")
        }.build()
        val result = queryStreamCandidates(listOf("tt123", "tmdb:123"),
            fetch = { fetchStreamBody(offline, "$base/$it") { pauses++ } }, parse = ::parse)
        assertTrue(result.isEmpty())
        assertEquals(1, calls)
        assertEquals(0, pauses)
    }
}
