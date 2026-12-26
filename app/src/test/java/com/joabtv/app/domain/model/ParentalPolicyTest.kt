// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.domain.model

import org.junit.Assert.*
import org.junit.Test

class ParentalPolicyTest {
    @Test fun brazilPreferredAndConflictingRatingsUseMostRestrictive() {
        assertEquals("16", ParentalPolicy.certificate(listOf("12", "16"), listOf("G")))
        assertEquals("L", ParentalPolicy.certificate(listOf("L"), listOf("R")))
        assertEquals("TV-14", ParentalPolicy.certificate(emptyList(), listOf("TV-14")))
        assertEquals("", ParentalPolicy.certificate(listOf("UNKNOWN"), listOf("G")))
    }
    @Test fun allBrazilianBoundaries() {
        for (limit in ParentalPolicy.limits) for (age in ParentalPolicy.limits) {
            assertEquals(age > limit, ParentalPolicy.blocked(if (age == 0) "L" else "$age", limit))
        }
    }
    @Test fun unknownAndMalformedFailClosed() {
        for (cert in listOf("", "NR", "999", "-1", "Livre?", "13"))
            for (limit in ParentalPolicy.limits) assertTrue(ParentalPolicy.blocked(cert, limit))
        assertTrue(ParentalPolicy.blocked("L", 999))
    }
    @Test fun adultFlagAlwaysBlocks() {
        for (limit in ParentalPolicy.limits) assertTrue(ParentalPolicy.blocked("L", limit, true))
    }
    @Test fun conservativeForeignMapping() {
        assertEquals(14, ParentalPolicy.age("PG-13"))
        assertEquals(18, ParentalPolicy.age("R"))
        assertEquals(10, ParentalPolicy.age("TV-Y7"))
        assertFalse(ParentalPolicy.blocked(" PG-13 ", 14))
        assertTrue(ParentalPolicy.blocked("PG-13", 12))
    }
}
