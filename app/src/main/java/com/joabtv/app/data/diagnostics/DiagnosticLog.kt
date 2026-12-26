// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.diagnostics

import android.util.Log
import com.joabtv.app.BuildConfig

/** Apenas eventos fixos: nunca recebe URLs, identificadores, mensagens ou Throwable externos. */
internal enum class DiagnosticEvent {
    TRAILER_EXTRACTION_FAILED,
    TRAILER_PLAYBACK_FAILED,
    EXTERNAL_AUDIO_FAILED,
    SOURCE_PROBE_FINISHED,
    SUBTITLE_FIT_FINISHED,
}

internal object DiagnosticLog {
    fun warn(event: DiagnosticEvent) {
        if (BuildConfig.DEBUG) Log.w("NARVISION", event.name)
    }
}
