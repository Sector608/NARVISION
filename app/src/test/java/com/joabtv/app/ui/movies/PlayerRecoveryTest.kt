// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.movies

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerRecoveryTest {
    @Test fun failedSourceBeforeFirstFramePreservesSavedResumeAcrossRetries() {
        val saved = 1_800_000L
        val fallback = sourceResumePosition(0, saved)
        assertEquals(saved, sourceResumePosition(0, fallback))
    }
    @Test fun retryRespectsUserRewindInsteadOfOldResumePoint() {
        assertEquals(300_000L, sourceResumePosition(300_000, 1_800_000))
    }
    @Test fun laterFailureContinuesFromCurrentPosition() {
        assertEquals(2_000_000L, sourceResumePosition(2_000_000, 1_800_000))
    }
    @Test fun freshEpisodeDoesNotInventResumePosition() {
        assertEquals(0L, sourceResumePosition(0, 0))
        assertEquals(0L, sourceResumePosition(0, -1))
    }
}
