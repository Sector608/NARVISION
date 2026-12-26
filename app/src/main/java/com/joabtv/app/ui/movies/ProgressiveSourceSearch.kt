// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.movies

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/** Owned by the detail ViewModel; call from its main-thread scope, including callbacks. */
internal class ProgressiveSourceSearch<T>(private val scope: CoroutineScope) {
    private var job: Job? = null
    private var generation = 0L

    fun cancel() {
        generation++
        job?.cancel()
        job = null
    }

    fun start(
        providers: List<String>,
        fetch: suspend (String) -> List<T>,
        update: (groups: List<List<T>?>) -> Unit,
    ) {
        cancel()
        val request = generation
        job = scope.launch {
            val slots = MutableList<List<T>?>(providers.size) { null }
            if (request == generation) update(slots.toList())
            coroutineScope {
                providers.forEachIndexed { index, provider ->
                    launch {
                        val result = try { fetch(provider) }
                        catch (_: CancellationException) {
                            currentCoroutineContext().ensureActive()
                            emptyList()
                        }
                        catch (_: Exception) { emptyList() }
                        // Legacy providers may swallow cancellation internally. Never publish their late result.
                        currentCoroutineContext().ensureActive()
                        if (request == generation) {
                            slots[index] = result
                            update(slots.toList())
                        }
                    }
                }
            }
        }
    }
}

internal fun sourceSearchMessage(loading: Boolean, providers: Int, results: Int): String? = when {
    loading -> "Buscando fontes nos addons…"
    providers == 0 -> "Nenhum addon de reprodução configurado neste perfil."
    results == 0 -> "Nenhuma fonte recebida. Verifique a conexão e os addons ou tente novamente. O título também pode não estar disponível."
    else -> null
}
