// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.theme

import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.runtime.Composable

/** Anel de baixo custo, com separação escura em artes claras; não muda foco, escala ou hitbox. */
fun Modifier.themeFocusBorder(width: Dp, shape: Shape): Modifier = composed {
    // Border draws after its child: the cyan must be the outer modifier.
    if (IsCyberpunk) this.border(width, NeonSecondary, shape)
        .border(width + 2.dp, Color(0xFF050A12), shape)
        .border(width + 4.dp, NeonSecondary.copy(alpha = .12f), shape)
    else this.border(width, Color.White, shape)
}

@Composable
fun cyberShape(fallback: Shape, cut: Dp = 8.dp): Shape =
    if (IsCyberpunk) CutCornerShape(topStart = cut, bottomEnd = cut) else fallback

/** Static panel accents only; no texture on video, posters or captions. */
fun Modifier.cyberPanel(): Modifier = composed {
    if (!IsCyberpunk) this else drawBehind {
        val step = 40.dp.toPx()
        val grid = NeonSecondary.copy(alpha = .035f)
        var x = step
        while (x < size.width) {
            drawLine(grid, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(grid, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            y += step
        }
        drawLine(NeonSecondary.copy(alpha = .55f), Offset(16.dp.toPx(), 1.dp.toPx()),
            Offset(minOf(size.width / 3, 72.dp.toPx()), 1.dp.toPx()), 2.dp.toPx())
    }
}
