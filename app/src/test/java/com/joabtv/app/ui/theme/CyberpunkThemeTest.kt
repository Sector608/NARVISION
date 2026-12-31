// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.joabtv.app.data.local.AppTheme
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.pow

class CyberpunkThemeTest {
    @Test fun themeIsOptionalAndKeyRoundTripsWithoutChangingLegacyDefaults() {
        assertEquals(AppTheme.GRAPHITE, AppTheme.fromKey(null))
        assertEquals(AppTheme.GRAPHITE, AppTheme.fromKey("unknown"))
        AppTheme.entries.forEach { assertEquals(it, AppTheme.fromKey(it.key)) }
        assertEquals("cyberpunk_neon", AppTheme.CYBERPUNK_NEON.key)
        assertEquals("Cyberpunk Neon", AppTheme.CYBERPUNK_NEON.label)
    }
    @Test fun oldPalettesKeepTheirActionAndAccentColors() {
        assertEquals(Color(0xFFF5F5F5), paletteFor(AppTheme.GRAPHITE).primary)
        assertEquals(Color(0xFF296EBC), paletteFor(AppTheme.OCEAN).primary)
        assertEquals(Color(0xFF287C5E), paletteFor(AppTheme.JADE).primary)
        assertEquals(Color(0xFFA7CAFF), paletteFor(AppTheme.GRAPHITE).accent)
        assertEquals(Color(0xFF9DE0BF), paletteFor(AppTheme.JADE).accent)
        assertTrue(AppTheme.entries.filter { it != AppTheme.CYBERPUNK_NEON }.none { paletteFor(it).neon })
    }
    @Test fun selectionAndFocusAreDistinctAndActionTextHasContrast() {
        val p = paletteFor(AppTheme.CYBERPUNK_NEON)
        assertTrue(p.neon);assertEquals(Color(0xFFFF0090),p.accent)
        assertEquals(Color(0xFFB80068),p.primary);assertEquals(Color.White,p.onPrimary)
        assertEquals(Color(0xFF00E5FF),NeonSecondary);assertNotEquals(p.accent,NeonSecondary)
        fun luminance(c:Color):Double {
            fun channel(v:Float) = if(v<=.04045f)v.toDouble()/12.92 else ((v+.055)/1.055).pow(2.4)
            return .2126*channel(c.red)+.7152*channel(c.green)+.0722*channel(c.blue)
        }
        assertTrue((luminance(p.onPrimary)+.05)/(luminance(p.primary)+.05)>=4.5)
        assertTrue((luminance(NeonSecondary)+.05)/(luminance(Color(0xFF102C40))+.05)>=3.0)
    }
}
