@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.mercadolobo.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.mercadolobo.app.data.Produto
import br.com.mercadolobo.app.data.UiState
import br.com.mercadolobo.app.ui.theme.Branco
import br.com.mercadolobo.app.ui.theme.CinzaBorda
import br.com.mercadolobo.app.ui.theme.CinzaFundo
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.Preto
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ---------------------------------------------------------------- Formatação

private val formatoReal = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
fun Double.emReais(): String = formatoReal.format(this)

fun dataBr(iso: String): String = runCatching {
    LocalDate.parse(iso.take(10)).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
}.getOrDefault(iso)

/** Ícone de cada categoria (a API manda a chave em "icone"). */
fun iconeCategoria(chave: String): ImageVector = when (chave) {
    "alimentos" -> Icons.Filled.ShoppingBasket
    "bebidas" -> Icons.Filled.LocalDrink
    "higiene" -> Icons.Filled.Spa
    "limpeza" -> Icons.Filled.CleaningServices
    "frutas" -> Icons.Filled.Eco
    "congelados" -> Icons.Filled.AcUnit
    "outros" -> Icons.Filled.Cake
    else -> Icons.Filled.Storefront
}

// ---------------------------------------------------------------- Barra laranja do topo

@Composable
fun BarraLaranja(titulo: String, onVoltar: (() -> Unit)? = null, acoes: @Composable () -> Unit = {}) {
    CenterAlignedTopAppBar(
        title = { Text(titulo, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
        navigationIcon = {
            if (onVoltar != null) {
                IconButton(onClick = onVoltar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") }
            }
        },
        actions = { acoes() },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Laranja,
            titleContentColor = Branco,
            navigationIconContentColor = Branco,
            actionIconContentColor = Branco,
        ),
    )
}

// ---------------------------------------------------------------- Busca

@Composable
fun CampoBusca(valor: String, onValor: (String) -> Unit, onBuscar: () -> Unit, modifier: Modifier = Modifier) {
    TextField(
        value = valor,
        onValueChange = onValor,
        placeholder = { Text("Buscar produtos...", color = CinzaTexto) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CinzaTexto) },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onBuscar() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CinzaFundo,
            unfocusedContainerColor = CinzaFundo,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Laranja,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

// ---------------------------------------------------------------- Imagem do produto (emoji em caixa cinza)

@Composable
fun ImagemProduto(produto: Produto, tamanho: Int, modifier: Modifier = Modifier, fundo: Color = CinzaFundo) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(fundo),
        contentAlignment = Alignment.Center,
    ) {
        val url = produto.imagemUrl.orEmpty()
        if (url.isBlank()) {
            Text(produto.imagem, fontSize = tamanho.sp)
        } else {
            // Foto real por link. Enquanto carrega (ou se o link falhar) mostra o emoji.
            SubcomposeAsyncImage(
                model = url,
                contentDescription = produto.nome,
                contentScale = ContentScale.Fit,
                loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(produto.imagem, fontSize = tamanho.sp) } },
                error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(produto.imagem, fontSize = tamanho.sp) } },
                modifier = Modifier.fillMaxSize().padding(6.dp),
            )
        }
    }
}

/** Selo laranja "-20%". */
@Composable
fun SeloDesconto(percentual: Int, modifier: Modifier = Modifier) {
    Text(
        "-$percentual%",
        color = Branco,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        modifier = modifier.clip(RoundedCornerShape(50)).background(Laranja).padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/** Preço: mostra o original riscado quando há promoção. */
@Composable
fun Precos(produto: Produto, grande: Boolean = false) {
    val promo = produto.promocao
    Column {
        if (promo != null) {
            Text(
                produto.preco.emReais(),
                color = CinzaTexto,
                fontSize = if (grande) 16.sp else 12.sp,
                textDecoration = TextDecoration.LineThrough,
            )
        }
        Text(
            produto.precoAtual.emReais(),
            color = if (promo != null) Laranja else Preto,
            fontWeight = FontWeight.Bold,
            fontSize = if (grande) 30.sp else 16.sp,
        )
    }
}

// ---------------------------------------------------------------- Card de produto (grade/carrossel)

@Composable
fun CardProduto(produto: Produto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CinzaBorda, RoundedCornerShape(16.dp))
            .background(Branco)
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Box {
            ImagemProduto(produto, tamanho = 44, modifier = Modifier.fillMaxWidth().height(96.dp))
            produto.promocao?.let { SeloDesconto(it.percentualDesconto, Modifier.align(Alignment.TopStart).padding(6.dp)) }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            produto.nome,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = Preto,
        )
        Text(produto.unidade, fontSize = 12.sp, color = CinzaTexto, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Precos(produto)
    }
}

// ---------------------------------------------------------------- Estados de carregamento / erro

@Composable
fun <T> ConteudoEstado(
    estado: UiState<T>,
    onTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
    conteudo: @Composable (T) -> Unit,
) {
    when (estado) {
        is UiState.Carregando -> Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Laranja)
        }
        is UiState.Erro -> Column(
            modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("🐺", fontSize = 40.sp)
            Text(estado.mensagem, textAlign = TextAlign.Center, color = CinzaTexto)
            BotaoLaranja("Tentar novamente", onClick = onTentarNovamente)
        }
        is UiState.Sucesso -> conteudo(estado.dados)
    }
}

@Composable
fun MensagemVazia(texto: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(texto, color = CinzaTexto, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------- Botões

@Composable
fun BotaoLaranja(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, carregando: Boolean = false) {
    Button(
        onClick = onClick,
        enabled = !carregando,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Laranja, contentColor = Branco),
        modifier = modifier.height(52.dp),
    ) {
        if (carregando) CircularProgressIndicator(color = Branco, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        else Text(texto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/** Quadrado laranja com ícone branco (lista de categorias, perfil...). */
@Composable
fun IconeQuadrado(icone: ImageVector, tamanho: Int = 52) {
    Box(
        Modifier.size(tamanho.dp).clip(RoundedCornerShape(14.dp)).background(Laranja),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icone, contentDescription = null, tint = Branco, modifier = Modifier.size((tamanho * 0.55).dp))
    }
}

/** Círculo com a inicial do nome (avatar). */
@Composable
fun Avatar(nome: String, tamanho: Int = 72) {
    Box(
        Modifier.size(tamanho.dp).clip(CircleShape).background(Branco),
        contentAlignment = Alignment.Center,
    ) {
        Text(nome.trim().take(1).uppercase(), color = Laranja, fontWeight = FontWeight.Bold, fontSize = (tamanho / 2.4).sp)
    }
}

@Composable
fun LinhaInfo(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(rotulo, color = CinzaTexto, modifier = Modifier.width(110.dp))
        Text(valor, color = Preto, fontWeight = FontWeight.Medium)
    }
}
