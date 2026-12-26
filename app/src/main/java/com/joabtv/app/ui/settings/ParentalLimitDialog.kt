// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.joabtv.app.domain.model.ParentalPolicy
import com.joabtv.app.ui.theme.*

@Composable
internal fun ParentalLimitDialog(initial: Int, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    var limit by remember { mutableIntStateOf(initial) }
    AlertDialog(onDismissRequest = onDismiss, containerColor = BackgroundCard,
        title = { Text("Classificação máxima", color = TextPrimary) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) {
            Text("Perfil infantil: títulos sem classificação confiável serão ocultados. Animação não determina idade.", color = TextSecondary)
            ParentalPolicy.limits.forEach { age ->
                TextButton(onClick = { limit = age }, modifier = Modifier.fillMaxWidth()) {
                    Text((if (age == 0) "Livre" else "$age anos") + if (limit == age) " ✓" else "")
                }
            }
        } },
        confirmButton = { TextButton(onClick = { onSave(limit) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
