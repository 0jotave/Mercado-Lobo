package br.com.mercadolobo.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * ============================================================
 *  SISTEMA VISUAL DO MERCADO LOBO
 *  Identidade da marca: laranja do logo + preto do lobo + branco.
 *  O laranja é usado com estratégia: ações principais, preços em
 *  oferta e itens selecionados. O restante da interface é neutro,
 *  para dar destaque ao que importa (produtos e preços).
 * ============================================================
 */

// ---------- Cores da marca ----------
val Laranja = Color(0xFFF97316)        // cor principal (logo)
val LaranjaEscuro = Color(0xFFEA580C)  // pressionado / gradientes
val LaranjaClaro = Color(0xFFFFF1E6)   // fundos suaves de destaque
val LaranjaMedio = Color(0xFFFED7AA)   // bordas de destaque
val Preto = Color(0xFF15191C)          // texto principal (preto do lobo)

// ---------- Neutros ----------
val Branco = Color.White
val FundoApp = Color(0xFFF7F7F8)       // fundo geral das telas
val CinzaFundo = Color(0xFFF2F3F5)     // fundo de imagens e campos
val CinzaBorda = Color(0xFFE8E9EC)     // bordas e divisórias
val CinzaTexto = Color(0xFF6B7280)     // texto secundário
val CinzaClaroTexto = Color(0xFF9CA3AF)// texto terciário / placeholders

// ---------- Estados ----------
val VerdeOk = Color(0xFF15803D)
val VerdeClaro = Color(0xFFDCFCE7)
val VermelhoErro = Color(0xFFDC2626)
val VermelhoClaro = Color(0xFFFEE2E2)

// ---------- Espaçamentos padrão ----------
object Espaco {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val tela = 20.dp // margem lateral das telas
}

// ---------- Raios ----------
object Raio {
    val pequeno = 10.dp
    val medio = 14.dp
    val grande = 20.dp
}

private val CoresMercadoLobo = lightColorScheme(
    primary = Laranja,
    onPrimary = Branco,
    primaryContainer = LaranjaClaro,
    onPrimaryContainer = LaranjaEscuro,
    secondary = Preto,
    onSecondary = Branco,
    background = FundoApp,
    onBackground = Preto,
    surface = Branco,
    onSurface = Preto,
    surfaceVariant = CinzaFundo,
    onSurfaceVariant = CinzaTexto,
    outline = CinzaBorda,
    outlineVariant = CinzaBorda,
    error = VermelhoErro,
)

/** Escala tipográfica única para todo o app. */
private val TipografiaMercadoLobo = Typography(
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
)

private val FormasMercadoLobo = Shapes(
    small = RoundedCornerShape(Raio.pequeno),
    medium = RoundedCornerShape(Raio.medio),
    large = RoundedCornerShape(Raio.grande),
)

@Composable
fun MercadoLoboTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CoresMercadoLobo,
        typography = TipografiaMercadoLobo,
        shapes = FormasMercadoLobo,
        content = content,
    )
}
