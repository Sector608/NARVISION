// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import com.joabtv.app.ui.theme.*
import androidx.compose.ui.unit.dp

/** TV has one action and focus target per switch row. Touch remains on the switch. */
@Composable
fun TvRowSwitch(checked:Boolean,onCheckedChange:((Boolean)->Unit)?,modifier:Modifier=Modifier,
    enabled:Boolean=true,thumbContent:(@Composable ()->Unit)?=null,
    colors:SwitchColors=SwitchDefaults.colors(),interactionSource:MutableInteractionSource?=null) {
    val tv=LocalIsTv.current
    Switch(checked,if(tv)null else onCheckedChange,
        modifier.then(if(tv) Modifier.focusProperties {canFocus=false} else Modifier),
        thumbContent=thumbContent,enabled=enabled,colors=colors,interactionSource=interactionSource)
}

fun Modifier.tvToggleRow(onToggle:()->Unit):Modifier = composed {
    if(!LocalIsTv.current) return@composed this
    var focused by remember {mutableStateOf(false)}
    val shape=RoundedCornerShape(14.dp)
    this.then(if(focused) Modifier.background(AccentSoft,shape).themeFocusBorder(2.dp,shape) else Modifier)
        .onFocusChanged {focused=it.isFocused}
        .clickable(remember {MutableInteractionSource()},null,role=androidx.compose.ui.semantics.Role.Switch,onClick=onToggle)
}
