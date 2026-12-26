// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.domain.model

/** Política pura, independente de interface, gênero e filtros manuais. */
object ParentalPolicy {
    val limits = listOf(0, 10, 12, 14, 16, 18)
    fun certificate(br: List<String>, us: List<String>): String {
        val values = br.filter { it.isNotBlank() }.ifEmpty { us.filter { it.isNotBlank() } }
        if (values.any { age(it) == null }) return ""
        return values.maxByOrNull { age(it) ?: 99 }.orEmpty()
    }
    fun age(cert: String): Int? = when (cert.trim().uppercase(java.util.Locale.ROOT)) {
        "L", "AL", "G", "TV-Y", "TV-G" -> 0
        "10", "PG", "TV-PG", "TV-Y7" -> 10
        "12" -> 12
        "14", "PG-13", "TV-14" -> 14
        "16" -> 16
        "18", "R", "NC-17", "TV-MA" -> 18
        else -> null
    }
    fun blocked(cert: String, maximum: Int, adult: Boolean = false): Boolean =
        adult || maximum !in limits || age(cert)?.let { it > maximum } != false
}
