// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation

internal val LocalFieldGateActive = staticCompositionLocalOf { false }
val LocalFinishTvEdit = staticCompositionLocalOf<() -> Unit> { {} }

/** Keeps the Material field and mobile behavior; TV adds a navigation stop before editing. */
@Composable
fun TvFormField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
) {
    val tv=LocalIsTv.current
    val draw: @Composable (Modifier) -> Unit = { fieldModifier ->
        val finish=LocalFinishTvEdit.current
        val actions=if(!tv) keyboardActions else KeyboardActions(
            onDone={finish();keyboardActions.onDone?.invoke(this)},
            onGo={finish();keyboardActions.onGo?.invoke(this)},
            onSearch={finish();keyboardActions.onSearch?.invoke(this)},
            onSend={finish();keyboardActions.onSend?.invoke(this)},
            onNext={finish();keyboardActions.onNext?.invoke(this)},
            onPrevious={finish();keyboardActions.onPrevious?.invoke(this)},
        )
        OutlinedTextField(value,onValueChange,modifier=fieldModifier,enabled=enabled,readOnly=readOnly,
            textStyle=textStyle,label=label,placeholder=placeholder,leadingIcon=leadingIcon,trailingIcon=trailingIcon,
            prefix=prefix,suffix=suffix,supportingText=supportingText,isError=isError,visualTransformation=visualTransformation,
            keyboardOptions=if(tv && singleLine && keyboardOptions.imeAction==ImeAction.Default) keyboardOptions.copy(imeAction=ImeAction.Done) else keyboardOptions,
            keyboardActions=actions,singleLine=singleLine,maxLines=maxLines,minLines=minLines,
            interactionSource=interactionSource,shape=shape,colors=colors)
    }
    if(!tv || LocalFieldGateActive.current || !enabled || readOnly) draw(modifier)
    else TvTextFieldGate(modifier,field=draw)
}
