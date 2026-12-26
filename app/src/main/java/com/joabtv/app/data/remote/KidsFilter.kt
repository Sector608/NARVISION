// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.remote

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

// Perfil infantil. Mesma regra do kidsOk do webOS. Passa o que é animação, família ou infantil
// e não é terror, suspense, crime ou guerra.
private val KIDS_IN = setOf(16, 10751, 10762)
private val KIDS_OUT = setOf(27, 53, 80, 10752)

fun kidsOk(genreIds: Collection<Int>): Boolean =
    genreIds.any { it in KIDS_IN } && genreIds.none { it in KIDS_OUT }

/** Classificações BR e correspondências estrangeiras conservadoras; desconhecido falha fechado. */
fun certAge(cert: String): Int? = com.joabtv.app.domain.model.ParentalPolicy.age(cert)

@Suppress("UNUSED_PARAMETER")
fun kidsBlocked(genreIds: Collection<Int>, cert: String, adult: Boolean = false, maximum: Int = 12): Boolean =
    com.joabtv.app.domain.model.ParentalPolicy.blocked(cert, maximum, adult)

// Listas do TMDB que levam título. "cast" e "crew" com gênero são a filmografia de uma pessoa
// (o elenco do filme não tem gênero e passa intacto, igual aos vídeos dentro de "results").
private val LIST_KEYS = setOf("results", "cast", "crew", "parts", "movie_results", "tv_results")

/**
 * Filtra listas TMDB por classificação conhecida e limite parental, sem autorização por gênero. Vale para qualquer tela (Início, busca,
 * Descobrir, filmografia, relacionados, coleção, modo TV) porque age na resposta. Item sem
 * gênero só sai quando é pessoa ou título, nunca vídeo ou elenco.
 */
fun filterKidsJson(body: String, maximum: Int = 12, certificate: (JsonObject) -> String = { it.get("certification")?.asString.orEmpty() }): String {
    val root = runCatching { JsonParser.parseString(body) }.getOrNull() ?: return body
    walk(root, maximum, certificate)
    return root.toString()
}

private fun walk(e: JsonElement, maximum: Int, certificate: (JsonObject) -> String) {
    when {
        e.isJsonObject -> e.asJsonObject.entrySet().forEach { (k, v) ->
            if (k in LIST_KEYS && v.isJsonArray) filterArray(v.asJsonArray, maximum, certificate)
            walk(v, maximum, certificate)
        }
        e.isJsonArray -> e.asJsonArray.forEach { walk(it, maximum, certificate) }
    }
}

private fun filterArray(arr: JsonArray, maximum: Int, certificate: (JsonObject) -> String) {
    val it = arr.iterator()
    while (it.hasNext()) {
        val o = it.next().takeIf { it.isJsonObject }?.asJsonObject ?: continue
        if (!isTitleOrPerson(o)) continue
        val adult = o.get("adult")?.takeIf { it.isJsonPrimitive }?.asBoolean == true
        if (adult || runCatching { kidsBlocked(emptyList(), certificate(o), maximum = maximum) }.getOrDefault(true)) it.remove()
    }
}

private fun isTitleOrPerson(o: JsonObject) =
    o.has("genre_ids") || o.has("title") || o.has("first_air_date") || o.get("media_type")?.takeIf { it.isJsonPrimitive }?.asString in setOf("person", "movie", "tv")

private fun genresOf(o: JsonObject): List<Int> =
    o.getAsJsonArray("genre_ids")?.mapNotNull { runCatching { it.asInt }.getOrNull() }.orEmpty()

/** Aplica o [filterKidsJson] nas respostas do TMDB enquanto o perfil ativo for infantil. */
class KidsFilterInterceptor(private val isKids: () -> Boolean, private val maximum: () -> Int = { 12 }, private val metadata: ParentalMetadata? = null) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val resp = chain.proceed(chain.request())
        if (!isKids() || !resp.isSuccessful) return resp
        val body = resp.body ?: return resp
        val type = body.contentType()
        val text = body.string()
        val limit = maximum()
        val request = chain.request()
        val deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(12)
        val filtered = filterKidsJson(text, limit) { item ->
            if (chain.call().isCanceled() || System.nanoTime() > deadline || item.get("media_type")?.asString == "person") ""
            else metadata?.certificate(item, request).orEmpty()
        }
        val safe = if (maximum() == limit) filtered else filterKidsJson(filtered, 0) { "" }
        return resp.newBuilder().body(safe.toResponseBody(type)).build()
    }
}
