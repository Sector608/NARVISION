// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.local

import android.util.Log
import com.joabtv.app.BuildConfig

/** Diagnóstico local de desempenho: somente etapa fixa e duração, sem dados do PIN. */
internal enum class PinStage { PROOF, KEYSTORE, PERSISTENCE }

internal object PinTiming {
    fun <T> measure(stage: PinStage, operation: () -> T): T {
        if (!BuildConfig.DEBUG) return operation()
        val started = System.nanoTime()
        return try { operation() } finally {
            val elapsedMs = ((System.nanoTime() - started) / 1_000_000).coerceIn(0, 120_000)
            Log.d("NARVISION-PIN", "${stage.name} durationMs=$elapsedMs")
        }
    }
}
