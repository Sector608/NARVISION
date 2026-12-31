// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

// Paleta do webOS (webos/src/css/app.css), a mesma que o usuário aprovou na TV.
// Camadas de fundo
val Background: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF050A12) else Color(0xFF0D0D0D)
val BackgroundElevated: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF07131E) else Color(0xFF191919)
val BackgroundCard: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF0B1928) else Color(0xFF222222)
val BackgroundCard2: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF07131E) else Color(0xFF1A1A1A)
val Surface2: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF102C40) else Color(0xFF2B2B2B)

// Destaques do tema escolhido no perfil.
val Accent: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.accent
val AccentFill: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.fill
val AccentDark: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.dark
val AccentSoft: Color @Composable @ReadOnlyComposable get() = LocalAppPalette.current.soft

// Estado
val LiveRed: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFFFF657B) else Color(0xFFE5484D) // --danger
val Danger: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFFFF657B) else Color(0xFFE5484D)
val DangerText: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFFFF657B) else Color(0xFFFF8C8F)
val Gold: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFFFFD54A) else Color(0xFFF4CC75)
val Ok: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF49E3A4) else Color(0xFF3DDC84)
val GreenMatch: Color @Composable @ReadOnlyComposable get() = Ok

// Texto. O terciário é 999999 e não 808080 para passar de 4.5 para 1 também sobre o cartão.
val TextPrimary: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFFF5F7FF) else Color(0xFFF5F7F8)
val TextSecondary: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFFA0B0C5) else Color(0xFFC3C5C9)
val TextTertiary: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFFA0B0C5) else Color(0xFFA0A3AA)
val TextOnLight   = Color(0xFF0A0A0A) // texto em fundo branco (foco e botão principal)

// Bordas
val Border: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF16465C) else Color(0xFF373737)
val BorderSubtle: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF16465C) else Color(0x0FFFFFFF) // branco 6 por cento, divisória do resumo

// Vidro e sobreposições
val GlassBg: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xE60B1928) else Color(0xB80D0D0D)
val OverlayScrim: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0x99050A12) else Color(0x99000000)
val HintChipBackground: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xCC07131E) else Color(0x88000000)
val HintChipText: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFFF5F7FF) else Color(0xAAFFFFFF)
val PanelBackground: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xF7050A12) else Color(0xF7101010) // painel lateral, rgba(16,16,16,.97)

// Nomes antigos que as telas ainda usam
val BackgroundDark: Color @Composable @ReadOnlyComposable get() = Background
val SurfaceDark: Color @Composable @ReadOnlyComposable get() = BackgroundCard
val SurfaceVariantDark: Color @Composable @ReadOnlyComposable get() = BackgroundCard2
val CardDark: Color @Composable @ReadOnlyComposable get() = BackgroundCard
val Primary: Color @Composable @ReadOnlyComposable get() = Accent
val PrimaryVariant: Color @Composable @ReadOnlyComposable get() = AccentDark
val PrimaryContainer: Color @Composable @ReadOnlyComposable get() = AccentSoft
val BorderAccent: Color @Composable @ReadOnlyComposable get() = Accent.copy(alpha = .35f)
val Surface: Color @Composable @ReadOnlyComposable get() = BackgroundCard
val SurfaceVariant: Color @Composable @ReadOnlyComposable get() = BackgroundCard2
val ErrorCol: Color @Composable @ReadOnlyComposable get() = Danger
val Success: Color @Composable @ReadOnlyComposable get() = Ok
val TextMuted: Color @Composable @ReadOnlyComposable get() = TextTertiary
val FocusRing: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) NeonSecondary else TextPrimary
val FocusBackground: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF102C40) else Color(0xFF303030)
val AccentFocus: Color @Composable @ReadOnlyComposable get() = Accent

val IsCyberpunk: Boolean @Composable @ReadOnlyComposable get() = LocalAppPalette.current.neon
val NeonSecondary = Color(0xFF00E5FF)
val FocusSurface: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Surface2 else Color.White
val FocusText: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) TextPrimary else TextOnLight
val SelectionFill: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) AccentFill else Color.White
val SelectionText: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) TextPrimary else TextOnLight
val DangerButtonFill: Color @Composable @ReadOnlyComposable get() = if (IsCyberpunk) Color(0xFF8F1D39) else Danger.copy(alpha = .9f)
