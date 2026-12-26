// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.update

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class UpdateProtocolTest {
    private fun release(version: String = "1.0.19"): JSONObject {
        val name = "NARVISION-v$version.apk"
        return JSONObject().put("tag_name", "lote-multiplataforma").put("body", "Correções")
            .put("assets", JSONArray().put(JSONObject().put("name", name).put("state", "uploaded").put("id", 123)
                .put("size", 100).put("digest", "sha256:" + "a".repeat(64))
                .put("browser_download_url", "https://github.com/example/NARVISION/releases/download/lote-multiplataforma/$name")))
    }
    private fun select(vararg releases: JSONObject) = selectAndroidRelease(JSONArray(releases.toList()), "1.0.18", "example/NARVISION")

    @Test fun versoesSaoComparadasNumericamente() {
        assertTrue(compareAppVersions("1.0.10", "1.0.9") > 0)
        assertEquals(0, compareAppVersions("1.0.19", "1.0.19"))
        assertTrue(compareAppVersions("1.0.19", "2.0.0") < 0)
    }
    @Test fun versaoEstavelPodeAtualizarBuildPrivadaSemErroDeComparacao() {
        assertTrue(compareAppVersions("0.2.0", "0.2.0-dev.4") > 0)
        assertTrue(compareAppVersions("0.2.0-dev.10", "0.2.0-dev.4") > 0)
        assertTrue(compareAppVersions("0.2.0-beta", "0.2.0-alpha.2") > 0)
        assertEquals(0, compareAppVersions("0.2.0+build.8", "0.2.0"))
        assertEquals("0.2.0", selectAndroidRelease(JSONArray().put(release("0.2.0")), "0.2.0-dev.4", "example/NARVISION")?.version)
    }
    @Test fun versoesInvalidasNaoPassamPeloComparador() {
        for (bad in listOf("", "1.0", "01.2.3", "1.2.3-dev.01", "1.2.3-", "1.2.3+", "1.2.3/evil")) {
            assertThrows(IllegalArgumentException::class.java) { compareAppVersions(bad, "1.2.3") }
        }
    }
    @Test fun nomesDeOutrasPlataformasUpstreamOuBuildsDeTesteNaoSaoOferecidos() {
        for (name in listOf("JOTV-v1.0.20.apk", "NARVISION-v1.0.20.exe", "NARVISION-Windows-v1.0.20.apk",
            "NARVISION-1.0.20-private-test.apk", "NARVISION-v1.0.20-debug.apk", "NARVISION-v1.0.20-dev.1.apk")) {
            val value = release("1.0.20")
            value.getJSONArray("assets").getJSONObject(0).put("name", name)
                .put("browser_download_url", "https://github.com/example/NARVISION/releases/download/lote-multiplataforma/$name")
            assertNull(select(value))
        }
    }
    @Test fun listaVaziaEReleaseSemApkMantemVersaoInstalada() {
        assertNull(select())
        assertNull(select(JSONObject().put("tag_name", "v2.0.0").put("assets", JSONArray())))
        val upstream = release().getJSONArray("assets").getJSONObject(0)
            .put("browser_download_url", "https://github.com/LucasR0cha/JOTV-Android/releases/download/v1/NARVISION-v1.0.19.apk")
        assertNull(select(JSONObject().put("tag_name", "v1").put("assets", JSONArray().put(upstream))))
    }
    @Test fun usaVersaoDoApkSemDependerDaTagDoLote() {
        assertEquals("1.0.20", select(release(), release("1.0.20"))?.version)
        assertEquals("a".repeat(64), select(release())?.sha256)
        assertNull(select(release("1.0.18")))
        val other = release(); other.getJSONArray("assets").getJSONObject(0).put("name", "NARVISION-Tizen-v9.9.9.wgt")
        assertNull(select(other))
    }
    @Test fun previaRascunhoTamanhoEOrigemInvalidosNaoViraramAtualizacao() {
        for (flag in listOf("prerelease", "draft")) assertNull(select(release().put(flag, true)))
        val huge = release(); huge.getJSONArray("assets").getJSONObject(0).put("size", 301L * 1024 * 1024)
        assertNull(select(huge))
        val external = release(); external.getJSONArray("assets").getJSONObject(0).put("browser_download_url", "https://evil.example/update.apk")
        assertNull(select(external))
    }
    @Test fun semHashSoOfereceAPaginaPublica() {
        val value = release(); value.getJSONArray("assets").getJSONObject(0).remove("digest")
        assertEquals("", select(value)?.sha256)
    }
    @Test fun consultaAutomaticaVenceEmQuinzeMinutosENaoEmUmDia() {
        val now = 1_000_000_000_000L
        assertTrue(autoCheckDue(0, now))
        assertFalse(autoCheckDue(now - 5 * 60_000L, now))
        assertTrue(autoCheckDue(now - AUTO_CHECK_INTERVAL_MS, now))
        assertTrue(autoCheckDue(now - 3 * 3_600_000L, now))
        // Relógio que voltou para trás não prende a consulta por horas.
        assertTrue(autoCheckDue(now + 60_000L, now))
        assertEquals(15 * 60_000L, AUTO_CHECK_INTERVAL_MS)
    }
    @Test fun downloadInterrompidoContinuaDoParcialSoQuandoOParcialServe() {
        assertEquals(0L, resumeOffset(0, 1000))
        assertEquals(400L, resumeOffset(400, 1000))
        assertEquals(999L, resumeOffset(999, 1000))
        // Parcial do tamanho do arquivo ou maior não serve de ponto de partida.
        assertEquals(0L, resumeOffset(1000, 1000))
        assertEquals(0L, resumeOffset(5000, 1000))
    }
    @Test fun notasLongasDaReleaseSaemCurtasEPelaQuebraDeFrase() {
        assertEquals("Correções", releaseNotesPreview("  Correções\r\n"))
        val long = "Primeira frase do aviso. ".repeat(80)
        val preview = releaseNotesPreview(long, 200)
        assertTrue(preview.length <= 201)
        assertTrue(preview.endsWith("."  + "…") || preview.endsWith("…"))
        assertFalse(preview.contains("\r"))
        // Texto sem pontos nem quebras ainda é cortado, por espaço.
        val words = releaseNotesPreview("palavra ".repeat(200), 100)
        assertTrue(words.length <= 101)
        assertTrue(words.endsWith("…"))
        // Sem espaço nenhum, corta seco no limite.
        assertEquals("a".repeat(50) + "…", releaseNotesPreview("a".repeat(500), 50))
    }
    @Test fun cacheValidoMantemAvisoECacheAlteradoNaoAbreOutroSite() {
        val original = select(release())!!
        assertEquals(original, cachedAppRelease(original.toJson().toString(), "1.0.18", "example/NARVISION"))
        assertNull(cachedAppRelease(original.toJson().put("url", "https://evil.example/NARVISION-v1.0.19.apk").toString(), "1.0.18", "example/NARVISION"))
        assertNull(cachedAppRelease(original.toJson().toString(), "1.0.19", "example/NARVISION"))
    }
}
