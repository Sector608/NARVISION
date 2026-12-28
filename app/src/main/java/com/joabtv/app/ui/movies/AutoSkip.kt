// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.movies

import com.joabtv.app.data.remote.SkipSegment
import com.joabtv.app.data.remote.SkipSegments

internal data class AutoSkipAction(val targetMs: Long, val intro: Boolean)

/** Uma execução por tipo de trecho/episódio durante esta sessão, inclusive após retroceder/trocar fonte. */
internal class AutoSkipTracker {
    private val used = mutableSetOf<String>()
    fun next(
        episodeKey: String, segments: SkipSegments?, learnedIntro: Pair<Long, Long>?,
        position: Long, duration: Long, eligible: Boolean,
        skipIntro: Boolean = false, skipOutro: Boolean = false,
    ): AutoSkipAction? {
        if (!eligible || duration <= 0 || position < 0) return null
        fun valid(s: SkipSegment?) = s != null && s.start >= 0 && s.end > s.start && s.end <= duration
        val intro = segments?.intro ?: learnedIntro?.let { SkipSegment(it.first, it.second) }
        if (skipIntro && valid(intro) && position >= intro!!.start && position < intro.end - 1000 &&
            used.add("$episodeKey:intro")) return AutoSkipAction(intro.end, true)
        val outro = segments?.outro
        if (!skipOutro || !valid(outro) || position < outro!!.start || position >= outro.end) return null
        val post = segments?.postCredits
        // Nunca saltar uma cena pós-créditos conhecida ou a parte posterior dela automaticamente.
        if (post != null && (!valid(post) || position >= post.start)) return null
        val target = post?.start?.takeIf { it in (position + 1)..outro.end } ?: outro.end
        if (target <= position || !used.add("$episodeKey:outro")) return null
        return AutoSkipAction(target, false)
    }
}
