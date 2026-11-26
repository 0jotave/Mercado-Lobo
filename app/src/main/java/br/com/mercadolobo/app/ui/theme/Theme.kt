package br.com.mercadolobo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Paleta tirada do mockup do Mercado Lobo. */
val Laranja = Color(0xFFF97316)
val LaranjaEscuro = Color(0xFFEA580C)
val LaranjaClaro = Color(0xFFFFEDD5)
val Preto = Color(0xFF15191C)
val CinzaFundo = Color(0xFFF4F4F5)
val CinzaBorda = Color(0xFFE7E7EA)
val CinzaTexto = Color(0xFF6B7280)
val Branco = Color.White
val VerdeOk = Color(0xFF16A34A)

private val CoresMercadoLobo = lightColorScheme(
    primary = Laranja,
    onPrimary = Branco,
    secondary = Preto,
    onSecondary = Branco,
    background = Branco,
    onBackground = Preto,
    surface = Branco,
    onSurface = Preto,
    surfaceVariant = CinzaFundo,
    onSurfaceVariant = CinzaTexto,
    error = Color(0xFFDC2626),
)

@Composable
fun MercadoLoboTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CoresMercadoLobo, content = content)
}
