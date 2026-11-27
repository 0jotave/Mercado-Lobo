package br.com.mercadolobo.app

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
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
import br.com.mercadolobo.app.ui.theme.CinzaBorda
import br.com.mercadolobo.app.ui.theme.FundoApp
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.LaranjaClaro
import br.com.mercadolobo.app.ui.theme.LaranjaEscuro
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

/** Aba da barra inferior: ícone preenchido quando selecionada, contornado quando não. */
private data class Aba(val rota: String, val rotulo: String, val icone: ImageVector, val iconeInativo: ImageVector)

private val abas = listOf(
    Aba(Rotas.HOME, "Início", Icons.Filled.Home, Icons.Outlined.Home),
    Aba(Rotas.CATEGORIAS, "Categorias", Icons.Filled.GridView, Icons.Outlined.GridView),
    Aba(Rotas.OFERTAS, "Ofertas", Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer),
    Aba(Rotas.PERFIL, "Perfil", Icons.Filled.Person, Icons.Outlined.Person),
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

    // Barra de status: laranja na abertura (identidade) e branca com ícones escuros no resto do app
    val view = LocalView.current
    if (!view.isInEditMode) {
        val naAbertura = rotaAtual == null || rotaAtual == Rotas.INICIO
        SideEffect {
            val janela = (view.context as Activity).window
            janela.statusBarColor = (if (naAbertura) Laranja else Branco).toArgb()
            WindowCompat.getInsetsController(janela, view).isAppearanceLightStatusBars = !naAbertura
        }
    }

    Scaffold(
        containerColor = FundoApp,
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
    Column {
        HorizontalDivider(color = CinzaBorda, thickness = 1.dp)
        NavigationBar(containerColor = Branco, tonalElevation = 0.dp) {
            abas.forEach { aba ->
                val selecionada = rotaAtual == aba.rota
                NavigationBarItem(
                    selected = selecionada,
                    onClick = { onClick(aba.rota) },
                    icon = { Icon(if (selecionada) aba.icone else aba.iconeInativo, contentDescription = aba.rotulo) },
                    label = {
                        Text(
                            aba.rotulo,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selecionada) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = LaranjaEscuro,
                        selectedTextColor = LaranjaEscuro,
                        unselectedIconColor = CinzaTexto,
                        unselectedTextColor = CinzaTexto,
                        indicatorColor = LaranjaClaro,
                    ),
                )
            }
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
