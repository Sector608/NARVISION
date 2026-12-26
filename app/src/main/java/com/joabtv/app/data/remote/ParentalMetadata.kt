// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.remote

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.joabtv.app.domain.model.ParentalPolicy
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** Apenas metadados TMDB, nunca fontes de vídeo. Cache limitado, não contém credenciais. */
class ParentalMetadata(client: OkHttpClient) {
    private val client = client.newBuilder().callTimeout(5, TimeUnit.SECONDS).build()
    private val cache = object : LinkedHashMap<String, Pair<Long, String>>(128, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<Long, String>>?) = size > 512
    }
    fun certificate(item: JsonObject, request: Request): String {
        val id = runCatching { item.get("id").asInt }.getOrNull()?.takeIf { it > 0 } ?: return ""
        val type = item.get("media_type")?.asString ?: when {
            request.url.encodedPath.contains("/tv") -> "tv"
            item.has("title") -> "movie"
            item.has("name") -> "tv"
            else -> return ""
        }
        if (type !in listOf("movie", "tv")) return ""
        val key = "$type:$id"
        val now = TimeUnit.NANOSECONDS.toMillis(System.nanoTime())
        synchronized(cache) { cache[key]?.takeIf { now - it.first < 300_000 }?.let { return it.second } }
        val url = request.url.newBuilder().encodedPath("/3/$type/$id").query(null)
            .addQueryParameter("api_key", request.url.queryParameter("api_key"))
            .addQueryParameter("language", "pt-BR")
            .addQueryParameter("append_to_response", if (type == "movie") "release_dates" else "content_ratings").build()
        val cert = runCatching {
            client.newCall(request.newBuilder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) return@use ""
                val obj = JsonParser.parseString(response.body?.string().orEmpty()).asJsonObject
                if (obj.get("adult")?.asBoolean == true) return@use "ADULT"
                val ratings = obj.getAsJsonObject(if (type == "movie") "release_dates" else "content_ratings")
                    ?.getAsJsonArray("results") ?: return@use ""
                fun country(code: String): List<String> = ratings.mapNotNull { it.takeIf { it.isJsonObject }?.asJsonObject }
                    .filter { it.get("iso_3166_1")?.asString == code }.flatMap { rating ->
                        if (type == "movie") rating.getAsJsonArray("release_dates")?.mapNotNull { date ->
                            runCatching { date.asJsonObject.get("certification").asString }.getOrNull()
                        }.orEmpty() else listOfNotNull(rating.get("rating")?.asString)
                    }.filter { it.isNotBlank() }
                val br = country("BR")
                val values = br.ifEmpty { country("US") }
                if (values.any { ParentalPolicy.age(it) == null }) "" else values.maxByOrNull { ParentalPolicy.age(it) ?: 99 }.orEmpty()
            }
        }.getOrDefault("")
        synchronized(cache) { cache[key] = now to cert }
        return cert
    }
}
