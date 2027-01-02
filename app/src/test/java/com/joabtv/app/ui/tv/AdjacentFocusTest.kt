// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.tv
import org.junit.Test
import org.junit.Assert.*
class AdjacentFocusTest {
    @Test fun firstAndMiddleKeepNextChannel() {
        assertEquals("b",AdjacentFocus.afterRemoval(listOf("a","b","c"),"a"))
        assertEquals("c",AdjacentFocus.afterRemoval(listOf("a","b","c"),"b"))
    }
    @Test fun lastKeepsPreviousChannel() {
        assertEquals("b",AdjacentFocus.afterRemoval(listOf("a","b","c"),"c"))
    }
    @Test fun onlyEmptyListNeedsOutsideFallback() {
        assertNull(AdjacentFocus.afterRemoval(listOf("a"),"a"))
        assertNull(AdjacentFocus.afterRemoval(emptyList(),"a"))
        assertNull(AdjacentFocus.afterRemoval(listOf("a","b"),"missing"))
    }
}
