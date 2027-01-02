// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.tv

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.*

fun Modifier.guardLongPressRelease():Modifier = onPreviewKeyEvent { event ->
    if(event.key in listOf(Key.DirectionCenter,Key.Enter,Key.NumPadEnter))
        LongPressRelease.consume(event.type==KeyEventType.KeyDown,event.nativeKeyEvent.repeatCount,event.nativeKeyEvent.downTime)
    else false
}

/** Shared across focus moves: a long press must finish before another target accepts OK. */
object LongPressRelease {
    private var held = false
    private var moved = false
    private var origin: Any? = null
    private var pressTime = 0L
    private var heldTime = 0L
    fun arm(token: Any? = null) { held = true; origin=token; moved=token==null; heldTime=pressTime }
    fun focusLost(token:Any) { if(held && origin===token) moved=true }
    fun focusTransferred() { if(held) moved=true }
    fun consume(down: Boolean, repeat: Int, downTime: Long = 0L): Boolean {
        if (down && downTime != 0L) pressTime = downTime
        if (!held) return false
        // Some remotes restart repeatCount when focus enters a Dialog. Only a
        // different physical press (downTime), never repeatCount alone, is new.
        if (down && downTime != 0L && heldTime != 0L && downTime != heldTime) { held=false; return false }
        if (!down) held = false
        return moved
    }
}
