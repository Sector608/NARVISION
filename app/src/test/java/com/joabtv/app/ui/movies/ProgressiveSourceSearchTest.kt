// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.movies

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class ProgressiveSourceSearchTest {
    @Test(timeout = 5000) fun fastProviderAppearsBeforeSlowOneAndOrderIsPreserved() = runBlocking {
        val slow = CompletableDeferred<List<String>>()
        val search = ProgressiveSourceSearch<String>(this)
        var state = emptyList<List<String>?>()
        val first = CompletableDeferred<Unit>()
        val done = CompletableDeferred<Unit>()
        search.start(listOf("slow", "fast"), { if (it == "slow") slow.await() else listOf("fast") }) {
            state = it
            if (it.getOrNull(1) != null) first.complete(Unit)
            if (it.none { group -> group == null }) done.complete(Unit)
        }
        first.await()
        assertEquals(listOf(null, listOf("fast")), state)
        slow.complete(listOf("slow"))
        done.await()
        assertEquals(listOf(listOf("slow"), listOf("fast")), state)
    }

    @Test(timeout = 5000) fun failedProviderDoesNotEraseHealthyResultOrLeaveLoading() = runBlocking {
        val done = CompletableDeferred<List<List<String>?>>()
        ProgressiveSourceSearch<String>(this).start(listOf("bad", "good"), {
            if (it == "bad") throw IOException("external response must stay private")
            listOf("usable")
        }) { if (it.none { group -> group == null }) done.complete(it) }
        assertEquals(listOf(emptyList<String>(), listOf("usable")), done.await())
    }

    @Test(timeout = 5000) fun providerTimeoutSettlesWithoutCancellingOthers() = runBlocking {
        val done = CompletableDeferred<List<List<String>?>>()
        ProgressiveSourceSearch<String>(this).start(listOf("timeout", "good"), {
            if (it == "timeout") withTimeout(1) { awaitCancellation() }
            listOf("usable")
        }) { if (it.none { group -> group == null }) done.complete(it) }
        assertEquals(listOf(emptyList<String>(), listOf("usable")), done.await())
    }

    @Test(timeout = 5000) fun replacementRejectsLateResultEvenForSameEpisode() = runBlocking {
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        val done = CompletableDeferred<Unit>()
        val search = ProgressiveSourceSearch<String>(this)
        val published = mutableListOf<String>()
        search.start(listOf("same"), {
            entered.complete(Unit)
            try {
                withContext(NonCancellable) { release.await() }
                listOf("stale")
            } finally { finished.complete(Unit) }
        }) { published.addAll(it.filterNotNull().flatten()) }
        entered.await()
        search.start(listOf("same"), { listOf("fresh") }) {
            published.addAll(it.filterNotNull().flatten())
            if (it.none { group -> group == null }) done.complete(Unit)
        }
        done.await()
        release.complete(Unit)
        finished.await()
        yield()
        assertEquals(listOf("fresh"), published)
    }

    @Test(timeout = 5000) fun closingPanelStopsCooperativeRequestAndPublishesNoResult() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val cancelled = CompletableDeferred<Unit>()
        val search = ProgressiveSourceSearch<String>(this)
        var updates = 0
        search.start(listOf("provider"), {
            started.complete(Unit)
            try { awaitCancellation() } finally { cancelled.complete(Unit) }
        }) { updates++ }
        started.await()
        search.cancel()
        cancelled.await()
        yield()
        assertEquals(1, updates) // Initial loading only.
    }

    @Test(timeout = 5000) fun emptyConfigurationSettlesImmediatelyWithoutRequests() = runBlocking {
        val result = CompletableDeferred<List<List<String>?>>()
        ProgressiveSourceSearch<String>(this).start(emptyList(), { error("must not fetch") }) { result.complete(it) }
        assertTrue(result.await().isEmpty())
    }

    @Test(timeout = 5000) fun retryCanRecoverFromPreviousEmptyResponse() = runBlocking {
        val search = ProgressiveSourceSearch<String>(this)
        suspend fun attempt(value: List<String>): List<List<String>?> {
            val done = CompletableDeferred<List<List<String>?>>()
            search.start(listOf("provider"), { value }) { if (it.none { group -> group == null }) done.complete(it) }
            return done.await()
        }
        assertEquals(listOf(emptyList<String>()), attempt(emptyList()))
        assertEquals(listOf(listOf("recovered")), attempt(listOf("recovered")))
    }

    @Test fun feedbackDoesNotClaimEmptyResponseProvesTitleIsUnavailable() {
        assertTrue(sourceSearchMessage(false, 1, 0)!!.contains("conexão"))
        assertTrue(sourceSearchMessage(false, 0, 0)!!.contains("configurado"))
        assertTrue(sourceSearchMessage(true, 0, 0)!!.startsWith("Buscando"))
        assertNull(sourceSearchMessage(false, 1, 1))
    }
}
