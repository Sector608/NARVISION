// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.tv
import org.junit.Test
import org.junit.Assert.*
class LongPressReleaseTest {
    @Test fun originalFocusedChannelReceivesItsReleaseNormally() {
        val origin=Any();LongPressRelease.arm(origin)
        LongPressRelease.focusLost(Any())
        assertFalse(LongPressRelease.consume(false,0))
    }
    @Test fun removedChannelCannotActivateTheReplacementFocus() {
        val origin=Any();LongPressRelease.arm(origin);LongPressRelease.focusLost(origin)
        assertTrue(LongPressRelease.consume(true,5));assertTrue(LongPressRelease.consume(false,0))
        assertFalse(LongPressRelease.consume(true,0))
    }
    @Test fun repeatedOkAndReleaseCannotActivateNewFocus() {
        LongPressRelease.arm();assertTrue(LongPressRelease.consume(true,4));assertTrue(LongPressRelease.consume(false,0))
        assertFalse(LongPressRelease.consume(true,0));assertFalse(LongPressRelease.consume(false,0))
    }
    @Test fun freshPressRecoversIfWindowConsumedOldRelease() {
        LongPressRelease.consume(false,0)
        LongPressRelease.consume(true,0,100)
        LongPressRelease.arm()
        assertTrue(LongPressRelease.consume(true,0,100))
        assertFalse(LongPressRelease.consume(true,0,200))
        assertFalse(LongPressRelease.consume(false,0,200))
    }
    @Test fun dialogRepeatCountResetStillBelongsToHeldPress() {
        LongPressRelease.consume(false,0)
        LongPressRelease.consume(true,0,300)
        LongPressRelease.arm()
        assertTrue(LongPressRelease.consume(true,0,300))
        assertTrue(LongPressRelease.consume(true,0,300))
        assertTrue(LongPressRelease.consume(false,0,300))
        assertFalse(LongPressRelease.consume(true,0,400))
        assertFalse(LongPressRelease.consume(false,0,400))
    }
    @Test fun releaseWithoutAnyRepeatInNewWindowIsSwallowed() {
        LongPressRelease.arm()
        assertTrue(LongPressRelease.consume(false,0))
        assertFalse(LongPressRelease.consume(false,0))
    }
    @Test fun dialogTransferDoesNotRequireUnderlyingWindowToLoseFocus() {
        val origin=Any()
        LongPressRelease.arm(origin)
        LongPressRelease.focusTransferred()
        assertTrue(LongPressRelease.consume(true,0))
        assertTrue(LongPressRelease.consume(false,0))
        assertFalse(LongPressRelease.consume(true,0))
        assertFalse(LongPressRelease.consume(false,0))
    }
}
