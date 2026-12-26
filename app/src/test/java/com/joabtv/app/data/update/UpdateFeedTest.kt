// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.update

import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.TimeUnit

/** Exercita o cliente HTTP real contra respostas locais, sem consultar ou publicar no GitHub. */
class UpdateFeedTest {
    private lateinit var server: ServerSocket
    private lateinit var base: String
    @Volatile private var code = 200
    @Volatile private var body = "[]"
    private val paths = java.util.Collections.synchronizedList(mutableListOf<String>())
    private val client = OkHttpClient.Builder().followRedirects(false).callTimeout(5, TimeUnit.SECONDS).build()

    @Before fun start() {
        server = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
        base = "http://127.0.0.1:${server.localPort}/"
        Thread {
            while (!server.isClosed) {
                val socket = try { server.accept() } catch (_: IOException) { break }
                try { socket.use {
                    socket.soTimeout = 5000
                    val input = socket.getInputStream().bufferedReader()
                    paths.add(input.readLine().split(' ')[1])
                    while (!input.readLine().isNullOrEmpty()) { }
                    val bytes = body.toByteArray(Charsets.UTF_8)
                    socket.getOutputStream().apply {
                        write("HTTP/1.1 $code Test\r\nContent-Type: application/json\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n".toByteArray())
                        write(bytes)
                        flush()
                    }
                } } catch (_: IOException) { }
            }
        }.apply { isDaemon = true }.start()
    }
    @After fun stop() { server.close(); client.dispatcher.executorService.shutdown(); client.connectionPool.evictAll() }
    private fun query() = runBlocking { queryUpdateFeed(client, "Sector608/NARVISION", "0.2.0-dev.4", base) }

    @Test fun semReleasePublicadaNaoOfereceDownload() {
        assertNull(query())
        assertEquals(listOf("/repos/Sector608/NARVISION/releases?per_page=100&page=1"), paths.toList())
    }
    @Test fun releaseEstavelDoForkEhEncontradaPeloHttp() {
        val name = "NARVISION-v0.2.0.apk"
        body = JSONArray().put(JSONObject().put("tag_name", "v0.2.0").put("assets", JSONArray().put(
            JSONObject().put("name", name).put("state", "uploaded").put("id", 7).put("size", 100)
                .put("digest", "sha256:" + "a".repeat(64))
                .put("browser_download_url", "https://github.com/Sector608/NARVISION/releases/download/v0.2.0/$name")
        ))).toString()
        assertEquals("0.2.0", query()?.version)
    }
    @Test fun limiteDeConsultaEhExplicadoSemRepetirRespostaDoServidor() {
        for (status in listOf(403, 429)) {
            code = status; body = "resposta externa que não deve aparecer"
            val error = assertThrows(IllegalStateException::class.java) { query() }
            assertTrue(error.message.orEmpty().contains("limitou"))
            assertFalse(error.message.orEmpty().contains(body))
        }
    }
    @Test fun publicacaoIndisponivelEJsonInvalidoGeramFalhaClara() {
        code = 404
        assertTrue(assertThrows(IllegalStateException::class.java) { query() }.message.orEmpty().contains("acessíveis"))
        code = 200; body = "{não é uma lista}"
        assertTrue(assertThrows(IllegalStateException::class.java) { query() }.message.orEmpty().contains("inválida"))
    }
    @Test fun respostaExcessivaEhInterrompida() {
        body = " ".repeat(3 * 1024 * 1024 + 1)
        assertTrue(assertThrows(IllegalStateException::class.java) { query() }.message.orEmpty().contains("limite"))
    }
}
