// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joabtv.app.ui.theme.Accent
import com.joabtv.app.ui.theme.BackgroundCard
import com.joabtv.app.ui.theme.Border
import com.joabtv.app.ui.theme.DangerText
import com.joabtv.app.ui.theme.TextPrimary
import com.joabtv.app.ui.theme.TextSecondary
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException

/** Pede o PIN dos pais pra confirmar uma ação (sair do infantil, abrir Addons/TMDB/Aparelho). */
@Composable
fun VerifyPinDialog(verifyPin: (String) -> Boolean, onVerified: () -> Unit, onDismiss: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BackgroundCard,
        title = { Text("PIN dos pais", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Digite o PIN pra continuar.", color = TextSecondary, fontSize = 13.sp)
                com.joabtv.app.ui.common.TvTextFieldGate { gate ->
                    com.joabtv.app.ui.common.TvFormField(
                        value = pin,
                        onValueChange = { pin = it.filter(Char::isDigit).take(4); wrong = false },
                        label = { Text("PIN (4 dígitos)") },
                        singleLine = true,
                        enabled = !busy,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = wrong,
                        modifier = gate,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent, unfocusedBorderColor = Border,
                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Accent,
                        ),
                    )
                }
                if (wrong) Text("PIN incorreto ou tentativas temporariamente bloqueadas. Após 5 erros, aguarde 1 minuto.", color = DangerText, fontSize = 12.sp)
                if (busy) PinProgress("Verificando PIN… Aguarde.")
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (busy) return@TextButton
                val attempt = pin
                busy = true
                scope.launch {
                    val ok = try { withContext(Dispatchers.IO) { verifyPin(attempt) } }
                    catch (cancelled: CancellationException) { throw cancelled }
                    catch (_: Exception) { false }
                    busy = false
                    if (ok) { pin = ""; onVerified() } else wrong = true
                }
            }, enabled = pin.length == 4 && !busy) {
                Text(if (busy) "Verificando…" else "Confirmar", color = Accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) } },
    )
}

/** Define ou troca o PIN dos pais. Pede 2x pra confirmar que não foi erro de dedo. */
@Composable
fun SetPinDialog(title: String = "Definir PIN dos pais", persistPin: (String) -> Unit, onSet: (pin: String) -> Unit, onDismiss: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val mismatch = confirm.length == 4 && pin != confirm
    var busy by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BackgroundCard,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Esse PIN é pedido pra sair do perfil infantil e pra abrir Addons, a chave do TMDB e o Aparelho nas Configurações.",
                    color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp,
                )
                com.joabtv.app.ui.common.TvTextFieldGate { gate ->
                    com.joabtv.app.ui.common.TvFormField(
                        value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                        label = { Text("Novo PIN (4 dígitos)") }, singleLine = true,
                        enabled = !busy,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = gate,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent, unfocusedBorderColor = Border,
                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Accent,
                        ),
                    )
                }
                com.joabtv.app.ui.common.TvTextFieldGate { gate ->
                    com.joabtv.app.ui.common.TvFormField(
                        value = confirm, onValueChange = { confirm = it.filter(Char::isDigit).take(4) },
                        label = { Text("Confirme o PIN") }, singleLine = true,
                        enabled = !busy,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = mismatch,
                        modifier = gate,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent, unfocusedBorderColor = Border,
                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = Accent,
                        ),
                    )
                }
                if (mismatch) Text("Os PINs não batem.", color = DangerText, fontSize = 12.sp)
                if (saveError) Text("Não foi possível proteger o PIN neste aparelho. A configuração anterior foi mantida.", color = DangerText)
                if (busy) PinProgress("Protegendo PIN… Aguarde.")
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (busy) return@TextButton
                val value = pin
                busy = true; saveError = false
                scope.launch {
                    val ok = try { withContext(Dispatchers.IO) { persistPin(value) }; true }
                    catch (cancelled: CancellationException) { throw cancelled }
                    catch (_: Exception) { false }
                    busy = false
                    if (ok) { pin = ""; confirm = ""; onSet(value) } else saveError = true
                }
            }, enabled = pin.length == 4 && pin == confirm && !busy) {
                Text(if (busy) "Salvando…" else "Salvar", color = Accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Agora não", color = TextSecondary) } },
    )
}

@Composable
private fun PinProgress(label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Accent, strokeWidth = 2.dp)
        Text(label, color = TextSecondary, fontSize = 13.sp)
    }
}
