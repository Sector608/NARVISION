// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.local

import com.joabtv.app.domain.model.MovieItem
import com.joabtv.app.domain.model.MediaType
import org.json.JSONArray
import org.json.JSONObject

data class TitleList(val id: String, val name: String, val items: List<MovieItem> = emptyList())
object TitleLists {
    fun confirmationsToDelete(list:TitleList) = if(list.items.isEmpty()) 1 else 2
    fun key(item: MovieItem) = item.type.name + ":" + if(item.tmdbId > 0) item.tmdbId.toString() else item.embedId
    fun add(list: TitleList, item: MovieItem) = list.copy(items = (list.items.filterNot { key(it)==key(item) } + item).take(1000))
    fun encode(lists: List<TitleList>): String = JSONArray().apply {
        lists.forEach { l -> put(JSONObject().put("id",l.id).put("name",l.name).put("items",JSONArray().apply {
            l.items.forEach { i -> put(JSONObject().put("id",i.tmdbId).put("embed",i.embedId).put("type",i.type.name)
                .put("title",i.title).put("poster",i.posterUrl).put("backdrop",i.backdropUrl).put("year",i.year)) }
        })) }
    }.toString()
    fun decode(raw: String): List<TitleList> = runCatching {
        val a=JSONArray(raw)
        (0 until minOf(a.length(),100)).mapNotNull { n -> a.optJSONObject(n)?.let { l ->
            val id=l.optString("id"); val name=l.optString("name").trim().take(60)
            if(id.isBlank() || name.isBlank()) return@let null
            val items=l.optJSONArray("items") ?: JSONArray()
            TitleList(id,name,(0 until minOf(items.length(),1000)).mapNotNull { x -> items.optJSONObject(x)?.let { i ->
                val type=runCatching { MediaType.valueOf(i.optString("type")) }.getOrNull() ?: return@let null
                MovieItem(i.optInt("id"),i.optString("embed"),i.optString("title"),"",i.optString("poster"),i.optString("backdrop"),i.optString("year"),0.0,type=type)
            } }.distinctBy(::key))
        } }.distinctBy { it.id }
    }.getOrDefault(emptyList())
}
