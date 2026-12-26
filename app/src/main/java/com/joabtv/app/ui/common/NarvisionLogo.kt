// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.common

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.joabtv.app.R

/** Recurso derivado do SVG NARVISION fornecido pelo proprietário. Não aplicar tint à marca. */
@Composable
fun NARVISIONLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.narvision_logo),
        contentDescription = "NARVISION",
        modifier = modifier,
    )
}
