// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.update

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray

/** Leitura pública das releases, sem token GitHub. apiBase só é injetada pelos testes locais. */
internal suspend fun queryUpdateFeed(
    client: OkHttpClient,
    repository: String,
    currentVersion: String,
    apiBase: String = "https://api.github.com/",
): AppRelease? {
    require(repository.matches(Regex("[A-Za-z0-9][A-Za-z0-9-]{0,38}/[A-Za-z0-9_.-]{1,100}")))
    val all = JSONArray()
    for (page in 1..3) {
        currentCoroutineContext().ensureActive()
        val request = Request.Builder().url("${apiBase}repos/$repository/releases?per_page=100&page=$page")
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "NARVISION/$currentVersion").build()
        val data = client.newCall(request).execute().use { response ->
            check(response.isSuccessful) {
                when (response.code) {
                    403, 429 -> "O GitHub limitou as consultas. Aguarde e tente novamente."
                    404 -> "As publicações do NARVISION ainda não estão acessíveis no GitHub. Tente mais tarde."
                    else -> "Não foi possível consultar as atualizações. Tente novamente."
                }
            }
            val bytes = response.body?.byteStream()?.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val count = input.read(buffer)
                    if (count < 0) break
                    check(output.size() + count <= 3 * 1024 * 1024) { "A resposta das atualizações excedeu o limite permitido." }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            } ?: error("O GitHub devolveu uma resposta vazia.")
            try { JSONArray(String(bytes, Charsets.UTF_8)) }
            catch (_: org.json.JSONException) { error("O GitHub devolveu uma lista de atualizações inválida.") }
        }
        for (i in 0 until data.length()) all.put(data.get(i))
        if (data.length() < 100) break
    }
    return selectAndroidRelease(all, currentVersion, repository)
}
