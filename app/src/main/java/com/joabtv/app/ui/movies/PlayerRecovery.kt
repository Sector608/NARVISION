// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.movies

/** Sem frames ainda, preserva a retomada. Após tocar, respeita inclusive um retrocesso manual. */
internal fun sourceResumePosition(positionMs: Long, pendingMs: Long): Long =
    if (positionMs > 0) positionMs else pendingMs.coerceAtLeast(0L)
