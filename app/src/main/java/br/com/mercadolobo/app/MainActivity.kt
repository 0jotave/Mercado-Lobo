package br.com.mercadolobo.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.mercadolobo.app.data.AuthViewModel
import br.com.mercadolobo.app.data.CatalogoViewModel
import br.com.mercadolobo.app.data.Sessao
import br.com.mercadolobo.app.ui.screens.CadastroScreen
import br.com.mercadolobo.app.ui.screens.CategoriasScreen
import br.com.mercadolobo.app.ui.screens.DetalheProdutoScreen
import br.com.mercadolobo.app.ui.screens.HomeScreen
import br.com.mercadolobo.app.ui.screens.InicioScreen
import br.com.mercadolobo.app.ui.screens.LoginScreen
import br.com.mercadolobo.app.ui.screens.OfertasScreen
import br.com.mercadolobo.app.ui.screens.PerfilScreen
import br.com.mercadolobo.app.ui.screens.ProdutosScreen
import br.com.mercadolobo.app.ui.screens.SobreScreen
import br.com.mercadolobo.app.ui.theme.Branco
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.MercadoLoboTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Sessao.init(this)
        setContent {
            MercadoLoboTheme { AppMercadoLobo() }
        }
    }
}

/** Nomes das rotas (telas) do app. */
object Rotas {
    const val INICIO = "inicio"          // tela de abertura com o logo
    const val LOGIN = "login"
    const val CADASTRO = "cadastro"
    const val HOME = "home"
    const val CATEGORIAS = "categorias"
    const val OFERTAS = "ofertas"
    const val PERFIL = "perfil"
    const val SOBRE = "sobre"
    const val PRODUTOS = "produtos?busca={busca}&categoriaId={categoriaId}"
    const val PRODUTO = "produto/{id}"

    fun produtos(busca: String = "", categoriaId: Int? = null) =
        "produtos?busca=${Uri.encode(busca)}&categoriaId=${categoriaId ?: -1}"

    fun produto(id: Int) = "produto/$id"
}

private data class Aba(val rota: String, val rotulo: String, val icone: ImageVector)

private val abas = listOf(
    Aba(Rotas.HOME, "Início", Icons.Filled.Home),
    Aba(Rotas.CATEGORIAS, "Categorias", Icons.Filled.GridView),
    Aba(Rotas.OFERTAS, "Ofertas", Icons.Filled.LocalOffer),
    Aba(Rotas.PERFIL, "Perfil", Icons.Filled.Person),
)

@Composable
fun AppMercadoLobo() {
    val nav = rememberNavController()
    // ViewModels criados aqui para serem compartilhados entre as telas
    val authVm: AuthViewModel = viewModel()
    val catalogoVm: CatalogoViewModel = viewModel()

    val entradaAtual by nav.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route
    val mostrarBarra = abas.any { it.rota == rotaAtual }

    Scaffold(
        containerColor = Branco,
        bottomBar = { if (mostrarBarra) BarraInferior(rotaAtual) { nav.irParaAba(it) } },
    ) { padding ->
        NavHost(nav, startDestination = Rotas.INICIO, modifier = Modifier.padding(padding)) {

            composable(Rotas.INICIO) {
                InicioScreen(onComecar = {
                    nav.navigate(if (Sessao.logado) Rotas.HOME else Rotas.LOGIN) {
                        popUpTo(Rotas.INICIO) { inclusive = true }
                    }
                })
            }

            composable(Rotas.LOGIN) {
                LoginScreen(authVm, onLogado = { nav.limparEIr(Rotas.HOME) }, onCriarConta = { nav.navigate(Rotas.CADASTRO) })
            }

            composable(Rotas.CADASTRO) {
                CadastroScreen(authVm, onCadastrado = { nav.limparEIr(Rotas.HOME) }, onVoltarLogin = { nav.popBackStack() })
            }

            composable(Rotas.HOME) {
                HomeScreen(
                    vm = catalogoVm,
                    onBuscar = { nav.navigate(Rotas.produtos(busca = it)) },
                    onVerPromocoes = { nav.irParaAba(Rotas.OFERTAS) },
                    onVerCategorias = { nav.irParaAba(Rotas.CATEGORIAS) },
                    onCategoria = { nav.navigate(Rotas.produtos(categoriaId = it.id)) },
                    onProduto = { nav.navigate(Rotas.produto(it)) },
                    onSobre = { nav.navigate(Rotas.SOBRE) },
                )
            }

            composable(Rotas.CATEGORIAS) {
                CategoriasScreen(
                    catalogoVm,
                    onVoltar = { nav.irParaAba(Rotas.HOME) },
                    onCategoria = { nav.navigate(Rotas.produtos(categoriaId = it.id)) },
                    onSobre = { nav.navigate(Rotas.SOBRE) },
                )
            }

            composable(Rotas.OFERTAS) {
                OfertasScreen(catalogoVm, onVoltar = { nav.irParaAba(Rotas.HOME) }, onProduto = { nav.navigate(Rotas.produto(it)) })
            }

            composable(Rotas.PERFIL) {
                PerfilScreen(
                    onOfertas = { nav.irParaAba(Rotas.OFERTAS) },
                    onSobre = { nav.navigate(Rotas.SOBRE) },
                    onSair = { authVm.sair(); nav.limparEIr(Rotas.LOGIN) },
                )
            }

            composable(Rotas.SOBRE) { SobreScreen(onVoltar = { nav.popBackStack() }) }

            composable(
                Rotas.PRODUTOS,
                arguments = listOf(
                    navArgument("busca") { type = NavType.StringType; defaultValue = "" },
                    navArgument("categoriaId") { type = NavType.IntType; defaultValue = -1 },
                ),
            ) { entrada ->
                val busca = entrada.arguments?.getString("busca").orEmpty()
                val categoriaId = entrada.arguments?.getInt("categoriaId")?.takeIf { it > 0 }
                ProdutosScreen(
                    catalogoVm, busca, categoriaId,
                    onVoltar = { nav.popBackStack() },
                    onProduto = { nav.navigate(Rotas.produto(it)) },
                )
            }

            composable(Rotas.PRODUTO, arguments = listOf(navArgument("id") { type = NavType.IntType })) { entrada ->
                DetalheProdutoScreen(catalogoVm, entrada.arguments?.getInt("id") ?: 0, onVoltar = { nav.popBackStack() })
            }
        }
    }
}

@Composable
private fun BarraInferior(rotaAtual: String?, onClick: (String) -> Unit) {
    NavigationBar(containerColor = Branco) {
        abas.forEach { aba ->
            NavigationBarItem(
                selected = rotaAtual == aba.rota,
                onClick = { onClick(aba.rota) },
                icon = { Icon(aba.icone, contentDescription = aba.rotulo) },
                label = { Text(aba.rotulo) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Laranja,
                    selectedTextColor = Laranja,
                    unselectedIconColor = CinzaTexto,
                    unselectedTextColor = CinzaTexto,
                    indicatorColor = Color.Transparent,
                ),
            )
        }
    }
}

/** Troca de aba sem empilhar telas repetidas. */
private fun NavHostController.irParaAba(rota: String) {
    navigate(rota) {
        popUpTo(Rotas.HOME) { saveState = true } // Home é a raiz depois do login
        launchSingleTop = true
        restoreState = true
    }
}

/** Limpa toda a pilha e abre a rota (usado após login/logout). */
private fun NavHostController.limparEIr(rota: String) {
    navigate(rota) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
