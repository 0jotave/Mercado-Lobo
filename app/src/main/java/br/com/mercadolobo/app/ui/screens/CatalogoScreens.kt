@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.mercadolobo.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.mercadolobo.app.R
import br.com.mercadolobo.app.data.CatalogoViewModel
import br.com.mercadolobo.app.data.Categoria
import br.com.mercadolobo.app.data.Produto
import br.com.mercadolobo.app.data.Sessao
import br.com.mercadolobo.app.data.UiState
import br.com.mercadolobo.app.ui.components.BarraTopo
import br.com.mercadolobo.app.ui.components.BlocoEsqueleto
import br.com.mercadolobo.app.ui.components.CampoBusca
import br.com.mercadolobo.app.ui.components.CardProduto
import br.com.mercadolobo.app.ui.components.CardProdutoEsqueleto
import br.com.mercadolobo.app.ui.components.CartaoBranco
import br.com.mercadolobo.app.ui.components.ConteudoEstado
import br.com.mercadolobo.app.ui.components.EstadoVazio
import br.com.mercadolobo.app.ui.components.IconeQuadrado
import br.com.mercadolobo.app.ui.components.ImagemProduto
import br.com.mercadolobo.app.ui.components.LinhaInfo
import br.com.mercadolobo.app.ui.components.Precos
import br.com.mercadolobo.app.ui.components.SeloDesconto
import br.com.mercadolobo.app.ui.components.TituloSecao
import br.com.mercadolobo.app.ui.components.dataBr
import br.com.mercadolobo.app.ui.components.emReais
import br.com.mercadolobo.app.ui.components.iconeCategoria
import br.com.mercadolobo.app.ui.theme.Branco
import br.com.mercadolobo.app.ui.theme.CinzaBorda
import br.com.mercadolobo.app.ui.theme.CinzaClaroTexto
import br.com.mercadolobo.app.ui.theme.CinzaFundo
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Espaco
import br.com.mercadolobo.app.ui.theme.FundoApp
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.LaranjaClaro
import br.com.mercadolobo.app.ui.theme.LaranjaEscuro
import br.com.mercadolobo.app.ui.theme.Preto
import br.com.mercadolobo.app.ui.theme.Raio
import br.com.mercadolobo.app.ui.theme.VerdeClaro
import br.com.mercadolobo.app.ui.theme.VerdeOk

// =============================================================== HOME

@Composable
fun HomeScreen(
    vm: CatalogoViewModel,
    onBuscar: (String) -> Unit,
    onVerPromocoes: () -> Unit,
    onVerCategorias: () -> Unit,
    onCategoria: (Categoria) -> Unit,
    onProduto: (Int) -> Unit,
    onSobre: () -> Unit,
) {
    LaunchedEffect(Unit) { vm.carregarVitrine() }
    val categorias by vm.categorias.collectAsState()
    val promocoes by vm.promocoes.collectAsState()
    var busca by rememberSaveable { mutableStateOf("") }
    val primeiroNome = Sessao.usuario?.nome?.trim()?.substringBefore(" ").orEmpty()
    val maiorDesconto = (promocoes as? UiState.Sucesso<List<Produto>>)?.dados
        ?.mapNotNull { it.promocao?.percentualDesconto }?.maxOrNull()

    Column(Modifier.fillMaxSize().background(FundoApp).verticalScroll(rememberScrollState())) {

        // ----- Cabeçalho branco: marca, saudação e busca
        Column(Modifier.fillMaxWidth().background(Branco).padding(start = Espaco.tela, end = Espaco.tela, top = Espaco.md, bottom = Espaco.xl)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.logo_lobo), contentDescription = "Mercado Lobo", modifier = Modifier.size(42.dp))
                Spacer(Modifier.width(Espaco.sm))
                Column(Modifier.weight(1f)) {
                    Text("MERCADO", fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, color = Preto, letterSpacing = 2.sp)
                    Text("LOBO", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Laranja, lineHeight = 22.sp)
                }
                IconButton(
                    onClick = onSobre,
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(CinzaFundo),
                ) { Icon(Icons.Outlined.Info, contentDescription = "Sobre nós", tint = Preto) }
            }
            Spacer(Modifier.height(Espaco.xl))
            Text(
                if (primeiroNome.isNotEmpty()) "Olá, $primeiroNome!" else "Olá!",
                style = MaterialTheme.typography.headlineSmall,
                color = Preto,
            )
            Text("O que você procura hoje?", style = MaterialTheme.typography.bodyLarge, color = CinzaTexto)
            Spacer(Modifier.height(Espaco.lg))
            CampoBusca(busca, { busca = it }, onBuscar = { onBuscar(busca) })
        }

        // ----- Banner de ofertas
        BannerOfertas(maiorDesconto, onVerPromocoes, Modifier.padding(start = Espaco.tela, end = Espaco.tela, top = Espaco.xl))

        // ----- Categorias
        TituloSecao(
            "Categorias",
            acao = "Ver todas",
            onAcao = onVerCategorias,
            modifier = Modifier.padding(start = Espaco.tela, end = Espaco.md, top = 28.dp, bottom = Espaco.md),
        )
        ConteudoEstado(
            categorias,
            onTentarNovamente = { vm.carregarVitrine(forcar = true) },
            carregando = {
                Row(Modifier.padding(horizontal = Espaco.tela), horizontalArrangement = Arrangement.spacedBy(Espaco.md)) {
                    repeat(5) { BlocoEsqueleto(Modifier.size(72.dp), RoundedCornerShape(Raio.grande)) }
                }
            },
        ) { lista ->
            LazyRow(contentPadding = PaddingValues(horizontal = Espaco.tela), horizontalArrangement = Arrangement.spacedBy(Espaco.md)) {
                items(lista) { cat -> AtalhoCategoria(cat) { onCategoria(cat) } }
            }
        }

        // ----- Ofertas em destaque
        TituloSecao(
            "Ofertas em destaque",
            acao = "Ver tudo",
            onAcao = onVerPromocoes,
            modifier = Modifier.padding(start = Espaco.tela, end = Espaco.md, top = 28.dp, bottom = Espaco.md),
        )
        ConteudoEstado(
            promocoes,
            onTentarNovamente = { vm.carregarVitrine(forcar = true) },
            carregando = {
                Row(Modifier.padding(horizontal = Espaco.tela), horizontalArrangement = Arrangement.spacedBy(Espaco.md)) {
                    repeat(3) { CardProdutoEsqueleto(Modifier.width(164.dp)) }
                }
            },
        ) { lista ->
            if (lista.isEmpty()) {
                Text(
                    "Nenhuma oferta ativa no momento.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinzaTexto,
                    modifier = Modifier.padding(horizontal = Espaco.tela),
                )
            } else {
                val destaques = lista.sortedByDescending { it.promocao?.destaque == true }
                LazyRow(contentPadding = PaddingValues(horizontal = Espaco.tela), horizontalArrangement = Arrangement.spacedBy(Espaco.md)) {
                    items(destaques) { p -> CardProduto(p, onClick = { onProduto(p.id) }, modifier = Modifier.width(164.dp)) }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

/** Banner principal da Home (gradiente da marca + lobo translúcido). */
@Composable
private fun BannerOfertas(maiorDesconto: Int?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Raio.grande))
            .background(Brush.linearGradient(listOf(Laranja, LaranjaEscuro)))
            .clickable(onClick = onClick),
    ) {
        Image(
            painterResource(R.drawable.logo_lobo),
            contentDescription = null,
            modifier = Modifier.size(170.dp).align(Alignment.CenterEnd).offset(x = 36.dp).alpha(0.18f),
        )
        Column(Modifier.padding(Espaco.xl)) {
            Text(
                "OFERTAS DA SEMANA",
                color = Branco,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Branco.copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 4.dp),
            )
            Spacer(Modifier.height(Espaco.md))
            Text(
                if (maiorDesconto != null) "Até $maiorDesconto% de desconto" else "Preços especiais",
                color = Branco,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(4.dp))
            Text("Em produtos selecionados de todas as categorias", color = Branco.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(Espaco.lg))
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(Branco).padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Ver ofertas", color = LaranjaEscuro, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = LaranjaEscuro, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** Atalho circular de categoria (Home). */
@Composable
private fun AtalhoCategoria(cat: Categoria, onClick: () -> Unit) {
    Column(
        Modifier.width(76.dp).clip(RoundedCornerShape(Raio.medio)).clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(64.dp).clip(RoundedCornerShape(Raio.grande)).background(Branco).border(1.dp, CinzaBorda, RoundedCornerShape(Raio.grande)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(iconeCategoria(cat.icone), contentDescription = null, tint = Laranja, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(Espaco.sm))
        Text(
            cat.nome.substringBefore(" e "), // "Higiene e Beleza" -> "Higiene"
            style = MaterialTheme.typography.labelMedium,
            color = Preto,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

// =============================================================== CATEGORIAS (aba)

@Composable
fun CategoriasScreen(vm: CatalogoViewModel, onVoltar: () -> Unit, onCategoria: (Categoria) -> Unit, onSobre: () -> Unit) {
    LaunchedEffect(Unit) { vm.carregarVitrine() }
    val categorias by vm.categorias.collectAsState()

    Scaffold(
        topBar = {
            BarraTopo("Categorias", onVoltar = onVoltar) {
                IconButton(onClick = onSobre) { Icon(Icons.Outlined.Info, contentDescription = "Sobre nós") }
            }
        },
        containerColor = FundoApp,
    ) { padding ->
        ConteudoEstado(
            categorias,
            onTentarNovamente = { vm.carregarVitrine(forcar = true) },
            modifier = Modifier.padding(padding),
            carregando = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(Espaco.tela),
                    horizontalArrangement = Arrangement.spacedBy(Espaco.md),
                    verticalArrangement = Arrangement.spacedBy(Espaco.md),
                    userScrollEnabled = false,
                ) { items(6) { BlocoEsqueleto(Modifier.fillMaxWidth().height(132.dp), RoundedCornerShape(Raio.grande)) } }
            },
        ) { lista ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(Espaco.tela),
                horizontalArrangement = Arrangement.spacedBy(Espaco.md),
                verticalArrangement = Arrangement.spacedBy(Espaco.md),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "Escolha uma categoria para ver os produtos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinzaTexto,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                items(lista) { cat -> CardCategoria(cat) { onCategoria(cat) } }
            }
        }
    }
}

@Composable
private fun CardCategoria(cat: Categoria, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Raio.grande))
            .background(Branco)
            .border(1.dp, CinzaBorda, RoundedCornerShape(Raio.grande))
            .clickable(onClick = onClick)
            .padding(Espaco.lg),
    ) {
        IconeQuadrado(iconeCategoria(cat.icone), tamanho = 48)
        Spacer(Modifier.height(Espaco.lg))
        Text(cat.nome, style = MaterialTheme.typography.titleSmall, color = Preto, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (cat.totalProdutos == 1) "1 produto" else "${cat.totalProdutos} produtos",
                style = MaterialTheme.typography.bodySmall,
                color = CinzaTexto,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CinzaClaroTexto, modifier = Modifier.size(18.dp))
        }
    }
}

// =============================================================== LISTA DE PRODUTOS (busca + filtro por categoria)

@Composable
fun ProdutosScreen(
    vm: CatalogoViewModel,
    buscaInicial: String,
    categoriaInicial: Int?,
    onVoltar: () -> Unit,
    onProduto: (Int) -> Unit,
) {
    var busca by rememberSaveable { mutableStateOf(buscaInicial) }
    var categoriaId by rememberSaveable { mutableStateOf(categoriaInicial) }
    val categorias by vm.categorias.collectAsState()
    val produtos by vm.produtos.collectAsState()

    LaunchedEffect(Unit) { vm.carregarVitrine() }
    // Sempre que o filtro de categoria muda, busca de novo na API
    LaunchedEffect(categoriaId) { vm.buscarProdutos(busca, categoriaId) }

    val listaCategorias = (categorias as? UiState.Sucesso<List<Categoria>>)?.dados
    val titulo = listaCategorias?.firstOrNull { it.id == categoriaId }?.nome
        ?: if (buscaInicial.isNotBlank()) "Resultados da busca" else "Produtos"

    Scaffold(topBar = { BarraTopo(titulo, onVoltar = onVoltar) }, containerColor = FundoApp) { padding ->
        Column(Modifier.padding(padding)) {
            // ----- Busca + filtros (bloco branco fixo no topo)
            Column(Modifier.fillMaxWidth().background(Branco)) {
                CampoBusca(
                    busca, { busca = it },
                    onBuscar = { vm.buscarProdutos(busca, categoriaId) },
                    modifier = Modifier.padding(start = Espaco.lg, end = Espaco.lg, top = Espaco.md),
                )
                if (listaCategorias != null) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = Espaco.lg, vertical = Espaco.md),
                        horizontalArrangement = Arrangement.spacedBy(Espaco.sm),
                    ) {
                        item { ChipFiltro("Todas", categoriaId == null) { categoriaId = null } }
                        items(listaCategorias) { c -> ChipFiltro(c.nome, categoriaId == c.id) { categoriaId = c.id } }
                    }
                } else {
                    Spacer(Modifier.height(Espaco.md))
                }
                HorizontalDivider(color = CinzaBorda, thickness = 1.dp)
            }

            // ----- Resultados
            ConteudoEstado(
                produtos,
                onTentarNovamente = { vm.buscarProdutos(busca, categoriaId) },
                carregando = {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        contentPadding = PaddingValues(Espaco.lg),
                        horizontalArrangement = Arrangement.spacedBy(Espaco.md),
                        verticalArrangement = Arrangement.spacedBy(Espaco.md),
                        userScrollEnabled = false,
                    ) { items(6) { CardProdutoEsqueleto() } }
                },
            ) { lista ->
                if (lista.isEmpty()) {
                    EstadoVazio(
                        icone = Icons.Filled.Search,
                        titulo = "Nenhum produto encontrado",
                        mensagem = if (busca.isNotBlank()) "Não encontramos resultados para \"$busca\". Tente outro termo ou outra categoria."
                        else "Não há produtos nesta categoria no momento.",
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        contentPadding = PaddingValues(Espaco.lg),
                        horizontalArrangement = Arrangement.spacedBy(Espaco.md),
                        verticalArrangement = Arrangement.spacedBy(Espaco.md),
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                if (lista.size == 1) "1 produto encontrado" else "${lista.size} produtos encontrados",
                                style = MaterialTheme.typography.labelMedium,
                                color = CinzaTexto,
                            )
                        }
                        items(lista) { p -> CardProduto(p, onClick = { onProduto(p.id) }) }
                    }
                }
            }
        }
    }
}

/** Chip de filtro: preenchido em laranja quando selecionado. */
@Composable
private fun ChipFiltro(texto: String, selecionado: Boolean, onClick: () -> Unit) {
    Text(
        texto,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Medium,
        color = if (selecionado) Branco else Preto,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selecionado) Laranja else Branco)
            .border(1.dp, if (selecionado) Laranja else CinzaBorda, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    )
}

// =============================================================== DETALHE DO PRODUTO

@Composable
fun DetalheProdutoScreen(vm: CatalogoViewModel, produtoId: Int, onVoltar: () -> Unit) {
    LaunchedEffect(produtoId) { vm.carregarProduto(produtoId) }
    val estado by vm.produto.collectAsState()

    Scaffold(topBar = { BarraTopo("Detalhes do produto", onVoltar = onVoltar) }, containerColor = FundoApp) { padding ->
        ConteudoEstado(estado, onTentarNovamente = { vm.carregarProduto(produtoId) }, modifier = Modifier.padding(padding)) { p ->
            Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {

                // ----- Bloco principal: foto, nome e preço
                Column(Modifier.fillMaxWidth().background(Branco).padding(Espaco.tela)) {
                    Box {
                        ImagemProduto(p, tamanho = 120, modifier = Modifier.fillMaxWidth().height(260.dp))
                        p.promocao?.let { SeloDesconto(it.percentualDesconto, Modifier.align(Alignment.TopStart).padding(Espaco.md)) }
                    }
                    Spacer(Modifier.height(Espaco.xl))
                    Text(
                        p.categoriaNome.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = LaranjaEscuro,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(p.nome, style = MaterialTheme.typography.headlineSmall, color = Preto)
                    Spacer(Modifier.height(2.dp))
                    Text(p.unidade, style = MaterialTheme.typography.bodyLarge, color = CinzaTexto)
                    Spacer(Modifier.height(Espaco.lg))
                    Precos(p, grande = true)

                    p.promocao?.let { promo ->
                        Spacer(Modifier.height(Espaco.md))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Economize ${(p.preco - promo.precoPromocional).emReais()}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = VerdeOk,
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(VerdeClaro).padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                            Spacer(Modifier.width(Espaco.md))
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = CinzaTexto, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Válido até ${dataBr(promo.validade)}", style = MaterialTheme.typography.bodySmall, color = CinzaTexto)
                        }
                    }
                }

                // ----- Descrição
                CartaoBranco(Modifier.padding(start = Espaco.lg, end = Espaco.lg, top = Espaco.lg)) {
                    Column(Modifier.padding(Espaco.lg)) {
                        Text("Descrição", style = MaterialTheme.typography.titleSmall, color = Preto)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            p.descricao.ifBlank { "Sem descrição cadastrada." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinzaTexto,
                        )
                    }
                }

                // ----- Ficha do produto
                CartaoBranco(Modifier.padding(start = Espaco.lg, end = Espaco.lg, top = Espaco.md)) {
                    Column(Modifier.padding(horizontal = Espaco.lg, vertical = 6.dp)) {
                        LinhaInfo("Código", "#${p.id.toString().padStart(4, '0')}")
                        HorizontalDivider(color = CinzaBorda)
                        LinhaInfo("Categoria", p.categoriaNome)
                        HorizontalDivider(color = CinzaBorda)
                        LinhaInfo("Embalagem", p.unidade)
                    }
                }

                Text(
                    "Preços e disponibilidade sujeitos a alteração. Consulte na loja.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CinzaClaroTexto,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Espaco.tela, vertical = Espaco.xl),
                )
            }
        }
    }
}

// =============================================================== OFERTAS (aba de promoções)

@Composable
fun OfertasScreen(vm: CatalogoViewModel, onVoltar: () -> Unit, onProduto: (Int) -> Unit) {
    LaunchedEffect(Unit) { vm.carregarVitrine() }
    val promocoes by vm.promocoes.collectAsState()

    Scaffold(topBar = { BarraTopo("Ofertas", onVoltar = onVoltar) }, containerColor = FundoApp) { padding ->
        ConteudoEstado(
            promocoes,
            onTentarNovamente = { vm.carregarVitrine(forcar = true) },
            modifier = Modifier.padding(padding),
            carregando = {
                Column(Modifier.padding(Espaco.lg), verticalArrangement = Arrangement.spacedBy(Espaco.md)) {
                    BlocoEsqueleto(Modifier.fillMaxWidth().height(88.dp), RoundedCornerShape(Raio.grande))
                    repeat(4) { BlocoEsqueleto(Modifier.fillMaxWidth().height(108.dp), RoundedCornerShape(Raio.grande)) }
                }
            },
        ) { lista ->
            if (lista.isEmpty()) {
                EstadoVazio(
                    icone = Icons.Filled.LocalOffer,
                    titulo = "Nenhuma oferta no momento",
                    mensagem = "Volte em breve para conferir novas promoções.",
                    modifier = Modifier.padding(padding),
                )
            } else {
                LazyColumn(
                    Modifier.padding(padding),
                    contentPadding = PaddingValues(Espaco.lg),
                    verticalArrangement = Arrangement.spacedBy(Espaco.md),
                ) {
                    item { ResumoOfertas(lista.size) }
                    item {
                        Text(
                            "Maiores descontos primeiro",
                            style = MaterialTheme.typography.labelMedium,
                            color = CinzaTexto,
                            modifier = Modifier.padding(top = Espaco.sm),
                        )
                    }
                    items(lista) { p -> LinhaOferta(p, onClick = { onProduto(p.id) }) }
                }
            }
        }
    }
}

@Composable
private fun ResumoOfertas(total: Int) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Raio.grande)).background(Preto).padding(Espaco.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconeQuadrado(Icons.Filled.LocalOffer, tamanho = 48, fundo = Laranja, cor = Branco)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                if (total == 1) "1 oferta ativa" else "$total ofertas ativas",
                color = Branco,
                style = MaterialTheme.typography.titleMedium,
            )
            Text("Preços especiais por tempo limitado", color = Branco.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun LinhaOferta(p: Produto, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Raio.grande))
            .background(Branco)
            .border(1.dp, CinzaBorda, RoundedCornerShape(Raio.grande))
            .clickable(onClick = onClick)
            .padding(Espaco.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            ImagemProduto(p, tamanho = 38, modifier = Modifier.size(84.dp))
            p.promocao?.let { SeloDesconto(it.percentualDesconto, Modifier.align(Alignment.TopStart).padding(4.dp)) }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(p.nome, style = MaterialTheme.typography.titleSmall, color = Preto, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(p.unidade, style = MaterialTheme.typography.bodySmall, color = CinzaTexto, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Box(Modifier.weight(1f)) { Precos(p) }
                p.promocao?.let {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = CinzaClaroTexto, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("até ${dataBr(it.validade).take(5)}", style = MaterialTheme.typography.bodySmall, color = CinzaTexto)
                    }
                }
            }
        }
    }
}
