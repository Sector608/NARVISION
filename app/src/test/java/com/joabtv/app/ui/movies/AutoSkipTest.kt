// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.movies

import com.joabtv.app.data.remote.SkipSegment
import com.joabtv.app.data.remote.SkipSegments
import org.junit.Assert.*
import org.junit.Test

class AutoSkipTest {
    private val segments = SkipSegments(SkipSegment(0, 5000), SkipSegment(10000, 30000), SkipSegment(80000, 100000), SkipSegment(90000, 95000))
    private val tracker = AutoSkipTracker()
    private fun next(p: Long, intro: Boolean = false, outro: Boolean = false, eligible: Boolean = true, key: String = "1:1") =
        tracker.next(key, segments, null, p, 100000, eligible, intro, outro)
    @Test fun defaultsDoNotSkipAnything() {
        assertNull(next(12000)); assertNull(next(82000))
    }
    @Test fun independentOptionsDoNotSkipOtherSegmentKinds() {
        assertNull(next(12000, outro = true)); assertNull(next(82000, intro = true))
        assertNull(next(1000, intro = true, outro = true))
        assertNull(next(92000, intro = true, outro = true))
    }
    @Test fun waitsForActualIntroStartInsteadOfManualButtonEarlyWindow() {
        assertNull(next(9000, intro = true))
        assertEquals(30000L, next(10000, intro = true)?.targetMs)
    }
    @Test fun pausedOrUnavailablePlayerDoesNotConsumeSegment() {
        assertNull(next(12000, intro = true, eligible = false))
        assertNotNull(next(12000, intro = true))
    }
    @Test fun rewindAndSourceRetryDoNotRepeatButNextEpisodeCanSkip() {
        assertNotNull(next(12000, intro = true))
        assertNull(next(12000, intro = true))
        assertNotNull(next(12000, intro = true, key = "1:2"))
        assertNotNull(next(12000, intro = true, key = "2:1"))
    }
    @Test fun outroPreservesPostCreditsAndDoesNotRepeatAfterRewind() {
        assertEquals(90000L, next(82000, outro = true)?.targetMs)
        assertNull(next(82000, outro = true))
        assertNull(next(92000, outro = true, key = "other"))
        assertNull(next(97000, outro = true, key = "other"))
    }
    @Test fun missingSegmentsAndInvalidBoundsDoNotSeek() {
        assertNull(tracker.next("a", null, null, 10000, 100000, true, true, true))
        for (range in listOf(-1L to 30000L, 30000L to 10000L, 10000L to 120000L)) {
            assertNull(tracker.next("a", null, range, 15000, 100000, true, true, true))
        }
        assertNull(tracker.next("a", segments, null, 12000, 0, true, true, true))
    }
    @Test fun learnedIntroAndOutroWithoutPostCreditsUseKnownEnd() {
        assertEquals(30000L, tracker.next("a", null, 10000L to 30000L, 12000, 100000, true, true)?.targetMs)
        val noPost = segments.copy(postCredits = null)
        assertEquals(100000L, tracker.next("b", noPost, null, 82000, 100000, true, skipOutro = true)?.targetMs)
    }
}
