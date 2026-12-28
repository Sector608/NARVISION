// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

/** Resposta vazia permite outro ID. Falha de transporte encerra apenas este addon. */
internal fun <T> queryStreamCandidates(
    candidates: List<String>,
    fetch: (String) -> String?,
    parse: (String) -> List<T>,
): List<T> {
    for (id in candidates) {
        val body = try { fetch(id) } catch (_: IOException) { break } ?: continue
        val streams = runCatching { parse(body) }.getOrDefault(emptyList())
        if (streams.isNotEmpty()) return streams
    }
    return emptyList()
}

/** Mantém a repetição limitada de cold start; timeout/rede não reinicia a espera com outro ID. */
internal fun fetchStreamBody(
    client: OkHttpClient,
    url: String,
    pause: () -> Unit = { Thread.sleep(2_500) },
): String? {
    repeat(2) { attempt ->
        val (body, code) = client.newCall(Request.Builder().url(url).build()).execute().use {
            (if (it.isSuccessful) it.body?.string() else null) to it.code
        }
        if (body != null) return body
        if (code !in listOf(502, 503, 504) || attempt == 1) return null
        pause()
    }
    return null
}
