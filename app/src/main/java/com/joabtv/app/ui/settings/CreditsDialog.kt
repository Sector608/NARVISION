// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.settings

import android.content.ActivityNotFoundException
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.joabtv.app.BuildConfig
import com.joabtv.app.R
import com.joabtv.app.ui.theme.*

@Composable
internal fun CreditsDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    var linkError by remember { mutableStateOf(false) }
    fun open(url: String) {
        try { uriHandler.openUri(url) }
        catch (_: ActivityNotFoundException) { linkError = true }
        catch (_: IllegalArgumentException) { linkError = true }
        catch (_: SecurityException) { linkError = true }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BackgroundCard,
        title = { Text("Sobre e créditos", color = TextPrimary) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(painterResource(R.drawable.narvision_wordmark_dark), "NARVISION",
                    Modifier.width(220.dp).height(55.dp), contentScale = ContentScale.Fit)
                Text("NARVISION ${BuildConfig.VERSION_NAME}", color = TextPrimary)
                Text("Projeto derivado do JOTV, de LucasR0cha e colaboradores. Licença Apache 2.0. Sem vínculo oficial ou endosso do projeto original.", color = TextSecondary)
                Text("Dados e imagens de filmes e séries", color = TextPrimary)
                Image(painterResource(R.drawable.tmdb_logo), "The Movie Database (TMDB)",
                    Modifier.width(96.dp).height(70.dp), contentScale = ContentScale.Fit)
                Text(stringResource(R.string.tmdb_attribution), color = TextPrimary)
                Text("Este produto usa a API do TMDB, mas não é endossado nem certificado pelo TMDB.", color = TextSecondary)
                TextButton(onClick = { open("https://www.themoviedb.org") }) { Text("Visitar TMDB") }
                Text("Logo TMDB: Travis Bell, CC BY-SA 4.0. Arte preservada, sem alteração de cores ou proporções.", color = TextSecondary)
                TextButton(onClick = { open("https://commons.wikimedia.org/wiki/File:Tmdb.new.logo.svg") }) { Text("Origem da logo e licença") }
                if (linkError) Text("Não foi possível abrir o link. Acesse o site em outro dispositivo.", color = TextSecondary)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
    )
}
