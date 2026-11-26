@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.mercadolobo.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.mercadolobo.app.R
import br.com.mercadolobo.app.data.Categoria
import br.com.mercadolobo.app.data.CatalogoViewModel
import br.com.mercadolobo.app.data.Produto
import br.com.mercadolobo.app.data.UiState
import br.com.mercadolobo.app.ui.components.BarraLaranja
import br.com.mercadolobo.app.ui.components.CampoBusca
import br.com.mercadolobo.app.ui.components.CardProduto
import br.com.mercadolobo.app.ui.components.ConteudoEstado
import br.com.mercadolobo.app.ui.components.IconeQuadrado
import br.com.mercadolobo.app.ui.components.ImagemProduto
import br.com.mercadolobo.app.ui.components.LinhaInfo
import br.com.mercadolobo.app.ui.components.MensagemVazia
import br.com.mercadolobo.app.ui.components.Precos
import br.com.mercadolobo.app.ui.components.SeloDesconto
import br.com.mercadolobo.app.ui.components.dataBr
import br.com.mercadolobo.app.ui.components.emReais
import br.com.mercadolobo.app.ui.components.iconeCategoria
import br.com.mercadolobo.app.ui.theme.Branco
import br.com.mercadolobo.app.ui.theme.CinzaFundo
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.LaranjaClaro
import br.com.mercadolobo.app.ui.theme.Preto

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

    Column(Modifier.fillMaxSize().background(Branco).verticalScroll(rememberScrollState())) {
        // ----- Cabeçalho com logo
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.logo_lobo), contentDescription = "Logo", modifier = Modifier.size(58.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("MERCADO", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Preto, letterSpacing = 1.sp)
                Text("LOBO", fontWeight = FontWeight.Black, fontSize = 34.sp, color = Laranja, lineHeight = 34.sp)
            }
            IconButton(onClick = onSobre) { Icon(Icons.Filled.Info, contentDescription = "Sobre nós", tint = Preto) }
        }

        // ----- Busca
        CampoBusca(busca, { busca = it }, onBuscar = { onBuscar(busca) }, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))

        // ----- Banner de promoções
        Row(
            Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Laranja)
                .clickable(onClick = onVerPromocoes)
                .padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Campaign, contentDescription = null, tint = Preto, modifier = Modifier.size(72.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Promoções", color = Branco, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                Text("Ofertas especiais\ntodo dia!", color = Branco, fontSize = 15.sp)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Branco)
        }

        // ----- Categorias
        TituloSecao("Categorias", acao = "Ver todas", onAcao = onVerCategorias)
        ConteudoEstado(categorias, onTentarNovamente = { vm.carregarVitrine(forcar = true) }) { lista ->
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(lista) { cat ->
                    Column(
                        Modifier
                            .width(92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CinzaFundo)
                            .clickable { onCategoria(cat) }
                            .padding(vertical = 14.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(iconeCategoria(cat.icone), contentDescription = null, tint = Laranja, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            cat.nome.substringBefore(" e "), // "Higiene e Beleza" -> "Higiene" (igual ao mockup)
                            fontSize = 13.sp, color = Preto, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // ----- Promoções em destaque
        TituloSecao("Promoções", acao = "Ver todas", onAcao = onVerPromocoes)
        ConteudoEstado(promocoes, onTentarNovamente = { vm.carregarVitrine(forcar = true) }) { lista ->
            val destaques = lista.sortedByDescending { it.promocao?.destaque == true }
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(destaques) { p -> CardProduto(p, onClick = { onProduto(p.id) }, modifier = Modifier.width(150.dp)) }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TituloSecao(titulo: String, acao: String? = null, onAcao: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(titulo, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Preto, modifier = Modifier.weight(1f))
        if (acao != null) {
            Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAcao).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(acao, color = Laranja, fontSize = 14.sp)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Laranja, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// =============================================================== CATEGORIAS (aba)

@Composable
fun CategoriasScreen(vm: CatalogoViewModel, onVoltar: () -> Unit, onCategoria: (Categoria) -> Unit, onSobre: () -> Unit) {
    LaunchedEffect(Unit) { vm.carregarVitrine() }
    val categorias by vm.categorias.collectAsState()

    Scaffold(
        topBar = {
            BarraLaranja("Categorias", onVoltar = onVoltar) {
                IconButton(onClick = onSobre) { Icon(Icons.Filled.Info, contentDescription = "Sobre nós") }
            }
        },
        containerColor = Branco,
    ) { padding ->
        ConteudoEstado(categorias, onTentarNovamente = { vm.carregarVitrine(forcar = true) }, modifier = Modifier.padding(padding)) { lista ->
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(lista) { cat ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CinzaFundo)
                            .clickable { onCategoria(cat) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconeQuadrado(iconeCategoria(cat.icone))
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(cat.nome, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = Preto)
                            Text("${cat.totalProdutos} produtos", fontSize = 13.sp, color = CinzaTexto)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CinzaTexto)
                    }
                }
            }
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

    val titulo = (categorias as? UiState.Sucesso<List<Categoria>>)?.dados?.firstOrNull { it.id == categoriaId }?.nome ?: "Produtos"

    Scaffold(topBar = { BarraLaranja(titulo, onVoltar = onVoltar) }, containerColor = Branco) { padding ->
        Column(Modifier.padding(padding)) {
            CampoBusca(
                busca, { busca = it },
                onBuscar = { vm.buscarProdutos(busca, categoriaId) },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
            )

            // Chips de filtro por categoria
            (categorias as? UiState.Sucesso<List<Categoria>>)?.dados?.let { lista ->
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item { ChipCategoria("Todas", categoriaId == null) { categoriaId = null } }
                    items(lista) { c -> ChipCategoria(c.nome, categoriaId == c.id) { categoriaId = c.id } }
                }
            }

            ConteudoEstado(produtos, onTentarNovamente = { vm.buscarProdutos(busca, categoriaId) }) { lista ->
                if (lista.isEmpty()) {
                    MensagemVazia("Nenhum produto encontrado para \"$busca\".")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(lista) { p -> CardProduto(p, onClick = { onProduto(p.id) }) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipCategoria(texto: String, selecionado: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selecionado,
        onClick = onClick,
        label = { Text(texto) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Laranja,
            selectedLabelColor = Branco,
        ),
    )
}

// =============================================================== DETALHE DO PRODUTO

@Composable
fun DetalheProdutoScreen(vm: CatalogoViewModel, produtoId: Int, onVoltar: () -> Unit) {
    LaunchedEffect(produtoId) { vm.carregarProduto(produtoId) }
    val estado by vm.produto.collectAsState()

    Scaffold(topBar = { BarraLaranja("Detalhes", onVoltar = onVoltar) }, containerColor = Branco) { padding ->
        ConteudoEstado(estado, onTentarNovamente = { vm.carregarProduto(produtoId) }, modifier = Modifier.padding(padding)) { p ->
            Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(20.dp)) {
                Box {
                    ImagemProduto(p, tamanho = 110, modifier = Modifier.fillMaxWidth().height(240.dp))
                    p.promocao?.let { SeloDesconto(it.percentualDesconto, Modifier.align(Alignment.TopStart).padding(12.dp)) }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    p.categoriaNome, color = Laranja, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(LaranjaClaro).padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(p.nome, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Preto)
                Text(p.unidade, color = CinzaTexto, fontSize = 15.sp)
                Spacer(Modifier.height(14.dp))
                Precos(p, grande = true)

                p.promocao?.let { promo ->
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(LaranjaClaro).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = Laranja)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Economize ${(p.preco - promo.precoPromocional).emReais()} • válido até ${dataBr(promo.validade)}",
                            color = Preto, fontSize = 14.sp,
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text("Descrição", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Preto)
                Spacer(Modifier.height(6.dp))
                Text(p.descricao, color = CinzaTexto, fontSize = 15.sp)
                Spacer(Modifier.height(16.dp))
                LinhaInfo("Código", "#${p.id.toString().padStart(4, '0')}")
                LinhaInfo("Categoria", p.categoriaNome)
                LinhaInfo("Embalagem", p.unidade)
                Spacer(Modifier.height(20.dp))
                Text(
                    "Preços e disponibilidade sujeitos a alteração. Consulte na loja.",
                    color = CinzaTexto, fontSize = 12.sp,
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

    Scaffold(topBar = { BarraLaranja("Ofertas", onVoltar = onVoltar) }, containerColor = Branco) { padding ->
        ConteudoEstado(promocoes, onTentarNovamente = { vm.carregarVitrine(forcar = true) }, modifier = Modifier.padding(padding)) { lista ->
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Preto).padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = Laranja, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("${lista.size} ofertas ativas", color = Branco, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Preços especiais por tempo limitado", color = Branco.copy(alpha = 0.8f), fontSize = 13.sp)
                        }
                    }
                }
                items(lista) { p -> LinhaOferta(p, onClick = { onProduto(p.id) }) }
            }
        }
    }
}

@Composable
private fun LinhaOferta(p: Produto, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CinzaFundo)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ImagemProduto(p, tamanho = 36, modifier = Modifier.size(76.dp), fundo = Branco)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(p.nome, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Preto, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("Até ${dataBr(p.promocao?.validade ?: "")}", fontSize = 12.sp, color = CinzaTexto)
            Spacer(Modifier.height(4.dp))
            Precos(p)
        }
        p.promocao?.let { SeloDesconto(it.percentualDesconto) }
    }
}
