@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.mercadolobo.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.mercadolobo.app.data.Produto
import br.com.mercadolobo.app.data.UiState
import br.com.mercadolobo.app.ui.theme.Branco
import br.com.mercadolobo.app.ui.theme.CinzaBorda
import br.com.mercadolobo.app.ui.theme.CinzaClaroTexto
import br.com.mercadolobo.app.ui.theme.CinzaFundo
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Espaco
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.LaranjaClaro
import br.com.mercadolobo.app.ui.theme.LaranjaEscuro
import br.com.mercadolobo.app.ui.theme.Preto
import br.com.mercadolobo.app.ui.theme.Raio
import coil.compose.SubcomposeAsyncImage
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ================================================================ Formatação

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

// ================================================================ Barra superior

/** Barra superior padrão: fundo branco, título centralizado à esquerda e divisória sutil. */
@Composable
fun BarraTopo(titulo: String, onVoltar: (() -> Unit)? = null, acoes: @Composable () -> Unit = {}) {
    Column(Modifier.background(Branco)) {
        TopAppBar(
            title = { Text(titulo, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                if (onVoltar != null) {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Preto)
                    }
                }
            },
            actions = { acoes() },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Branco,
                titleContentColor = Preto,
                actionIconContentColor = Preto,
                navigationIconContentColor = Preto,
            ),
        )
        HorizontalDivider(color = CinzaBorda, thickness = 1.dp)
    }
}

// ================================================================ Busca

@Composable
fun CampoBusca(
    valor: String,
    onValor: (String) -> Unit,
    onBuscar: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Buscar produtos, marcas...",
) {
    TextField(
        value = valor,
        onValueChange = onValor,
        placeholder = { Text(placeholder, color = CinzaClaroTexto, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CinzaTexto) },
        trailingIcon = if (valor.isNotEmpty()) {
            { IconButton(onClick = { onValor("") }) { Icon(Icons.Filled.Close, contentDescription = "Limpar busca", tint = CinzaTexto) } }
        } else null,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium,
        shape = RoundedCornerShape(Raio.medio),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onBuscar() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Branco,
            unfocusedContainerColor = CinzaFundo,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Laranja,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .border(1.dp, CinzaBorda, RoundedCornerShape(Raio.medio)),
    )
}

// ================================================================ Imagem do produto

/** Foto do produto (link) com o emoji como reserva enquanto carrega ou se o link falhar. */
@Composable
fun ImagemProduto(produto: Produto, tamanho: Int, modifier: Modifier = Modifier, fundo: Color = CinzaFundo) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(Raio.medio)).background(fundo),
        contentAlignment = Alignment.Center,
    ) {
        val url = produto.imagemUrl.orEmpty()
        if (url.isBlank()) {
            Text(produto.imagem, fontSize = tamanho.sp)
        } else {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = produto.nome,
                contentScale = ContentScale.Fit,
                loading = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(produto.imagem, fontSize = tamanho.sp) } },
                error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(produto.imagem, fontSize = tamanho.sp) } },
                modifier = Modifier.fillMaxSize().padding(10.dp),
            )
        }
    }
}

// ================================================================ Preço e desconto

/** Selo "-20%" usado em todos os cards de oferta. */
@Composable
fun SeloDesconto(percentual: Int, modifier: Modifier = Modifier) {
    Text(
        "-$percentual%",
        color = Branco,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Laranja)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    )
}

/** Bloco de preço: original riscado (se houver oferta) + preço atual. */
@Composable
fun Precos(produto: Produto, grande: Boolean = false) {
    val promo = produto.promocao
    Column {
        if (promo != null) {
            Text(
                produto.preco.emReais(),
                color = CinzaClaroTexto,
                style = if (grande) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodySmall,
                textDecoration = TextDecoration.LineThrough,
            )
        }
        Text(
            produto.precoAtual.emReais(),
            color = if (promo != null) LaranjaEscuro else Preto,
            fontWeight = FontWeight.Bold,
            fontSize = if (grande) 32.sp else 17.sp,
            letterSpacing = (-0.3).sp,
        )
    }
}

// ================================================================ Card de produto

@Composable
fun CardProduto(produto: Produto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Raio.grande))
            .background(Branco)
            .border(1.dp, CinzaBorda, RoundedCornerShape(Raio.grande))
            .clickable(onClick = onClick)
            .padding(Espaco.sm),
    ) {
        Box {
            ImagemProduto(produto, tamanho = 46, modifier = Modifier.fillMaxWidth().aspectRatio(1f))
            produto.promocao?.let { SeloDesconto(it.percentualDesconto, Modifier.align(Alignment.TopStart).padding(Espaco.sm)) }
        }
        Column(Modifier.padding(horizontal = Espaco.xs, vertical = Espaco.sm)) {
            Text(
                produto.nome,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Preto,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(produto.unidade, style = MaterialTheme.typography.bodySmall, color = CinzaTexto, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(Espaco.sm))
            Precos(produto)
        }
    }
}

/** Versão "carregando" do card (esqueleto), com o mesmo tamanho do card real. */
@Composable
fun CardProdutoEsqueleto(modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(Raio.grande))
            .background(Branco)
            .border(1.dp, CinzaBorda, RoundedCornerShape(Raio.grande))
            .padding(Espaco.sm),
    ) {
        BlocoEsqueleto(Modifier.fillMaxWidth().aspectRatio(1f))
        Spacer(Modifier.height(Espaco.md))
        BlocoEsqueleto(Modifier.fillMaxWidth(0.9f).height(12.dp), RoundedCornerShape(6.dp))
        Spacer(Modifier.height(6.dp))
        BlocoEsqueleto(Modifier.fillMaxWidth(0.6f).height(12.dp), RoundedCornerShape(6.dp))
        Spacer(Modifier.height(Espaco.md))
        BlocoEsqueleto(Modifier.fillMaxWidth(0.45f).height(16.dp), RoundedCornerShape(6.dp))
        Spacer(Modifier.height(Espaco.xs))
    }
}

/** Retângulo cinza "pulsando" usado nos estados de carregamento. */
@Composable
fun BlocoEsqueleto(modifier: Modifier = Modifier, forma: Shape = RoundedCornerShape(Raio.medio)) {
    val transicao = rememberInfiniteTransition(label = "esqueleto")
    val alpha by transicao.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "alpha",
    )
    Box(modifier.clip(forma).background(CinzaBorda.copy(alpha = alpha)))
}

// ================================================================ Seções

/** Título de seção com ação opcional "Ver tudo". */
@Composable
fun TituloSecao(titulo: String, modifier: Modifier = Modifier, acao: String? = null, onAcao: () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = Preto, modifier = Modifier.weight(1f))
        if (acao != null) {
            Row(
                Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAcao).padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(acao, color = LaranjaEscuro, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LaranjaEscuro, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Cartão branco com borda sutil: base de listas e blocos de informação. */
@Composable
fun CartaoBranco(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Raio.grande))
            .background(Branco)
            .border(1.dp, CinzaBorda, RoundedCornerShape(Raio.grande)),
        content = conteudo,
    )
}

// ================================================================ Estados: carregando / erro / vazio

@Composable
fun <T> ConteudoEstado(
    estado: UiState<T>,
    onTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
    carregando: (@Composable () -> Unit)? = null,
    conteudo: @Composable (T) -> Unit,
) {
    when (estado) {
        is UiState.Carregando -> {
            if (carregando != null) {
                Box(modifier) { carregando() }
            } else {
                Box(modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Laranja, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
                }
            }
        }
        is UiState.Erro -> EstadoVazio(
            icone = Icons.Filled.CloudOff,
            titulo = "Não foi possível carregar",
            mensagem = estado.mensagem,
            modifier = modifier,
            textoAcao = "Tentar novamente",
            onAcao = onTentarNovamente,
        )
        is UiState.Sucesso -> conteudo(estado.dados)
    }
}

/** Estado vazio/erro padronizado: ícone em círculo, título, mensagem e ação opcional. */
@Composable
fun EstadoVazio(
    icone: ImageVector,
    titulo: String,
    mensagem: String,
    modifier: Modifier = Modifier,
    textoAcao: String? = null,
    onAcao: () -> Unit = {},
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(LaranjaClaro), contentAlignment = Alignment.Center) {
            Icon(icone, contentDescription = null, tint = Laranja, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(Espaco.lg))
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = Preto, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(mensagem, style = MaterialTheme.typography.bodyMedium, color = CinzaTexto, textAlign = TextAlign.Center)
        if (textoAcao != null) {
            Spacer(Modifier.height(Espaco.xl))
            BotaoSecundario(textoAcao, onClick = onAcao, icone = Icons.Filled.Refresh)
        }
    }
}

@Composable
fun MensagemVazia(texto: String) {
    EstadoVazio(icone = Icons.Filled.Search, titulo = "Nada por aqui", mensagem = texto)
}

// ================================================================ Botões

/** Botão principal (ação mais importante da tela). */
@Composable
fun BotaoLaranja(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    carregando: Boolean = false,
    icone: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = !carregando,
        shape = RoundedCornerShape(Raio.medio),
        colors = ButtonDefaults.buttonColors(
            containerColor = Laranja,
            contentColor = Branco,
            disabledContainerColor = Laranja.copy(alpha = 0.6f),
            disabledContentColor = Branco,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        modifier = modifier.height(54.dp),
    ) {
        if (carregando) {
            CircularProgressIndicator(color = Branco, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        } else {
            Text(texto, style = MaterialTheme.typography.labelLarge)
            if (icone != null) {
                Spacer(Modifier.width(Espaco.sm))
                Icon(icone, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** Botão secundário (contornado). */
@Composable
fun BotaoSecundario(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, icone: ImageVector? = null) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(Raio.medio),
        border = BorderStroke(1.dp, CinzaBorda),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Branco, contentColor = Preto),
        modifier = modifier.height(48.dp),
    ) {
        if (icone != null) {
            Icon(icone, contentDescription = null, modifier = Modifier.size(18.dp), tint = Laranja)
            Spacer(Modifier.width(Espaco.sm))
        }
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

// ================================================================ Ícones, avatar e linhas

/** Ícone dentro de um quadrado arredondado. Padrão: fundo laranja suave + ícone laranja. */
@Composable
fun IconeQuadrado(
    icone: ImageVector,
    tamanho: Int = 48,
    fundo: Color = LaranjaClaro,
    cor: Color = Laranja,
) {
    Box(
        Modifier.size(tamanho.dp).clip(RoundedCornerShape(Raio.medio)).background(fundo),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size((tamanho * 0.5).dp))
    }
}

/** Círculo com a inicial do nome (avatar). */
@Composable
fun Avatar(nome: String, tamanho: Int = 72) {
    Box(
        Modifier.size(tamanho.dp).clip(CircleShape).background(Laranja),
        contentAlignment = Alignment.Center,
    ) {
        Text(nome.trim().take(1).uppercase(), color = Branco, fontWeight = FontWeight.Bold, fontSize = (tamanho / 2.4).sp)
    }
}

/** Linha "rótulo ........ valor" usada em fichas de informação. */
@Composable
fun LinhaInfo(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(rotulo, style = MaterialTheme.typography.bodyMedium, color = CinzaTexto, modifier = Modifier.weight(1f))
        Text(valor, style = MaterialTheme.typography.bodyMedium, color = Preto, fontWeight = FontWeight.Medium)
    }
}

/** Linha de menu: ícone, título, subtítulo e seta. */
@Composable
fun LinhaMenu(
    icone: ImageVector,
    titulo: String,
    subtitulo: String? = null,
    corIcone: Color = Laranja,
    fundoIcone: Color = LaranjaClaro,
    corTitulo: Color = Preto,
    mostrarSeta: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Espaco.lg, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconeQuadrado(icone, tamanho = 40, fundo = fundoIcone, cor = corIcone)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall, color = corTitulo)
            if (subtitulo != null) Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = CinzaTexto)
        }
        if (mostrarSeta) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CinzaClaroTexto)
    }
}

/** Divisória interna de cartões (recuada para alinhar com o texto). */
@Composable
fun DivisoriaInterna(inicio: Dp = 70.dp) {
    HorizontalDivider(color = CinzaBorda, thickness = 1.dp, modifier = Modifier.padding(start = inicio))
}
