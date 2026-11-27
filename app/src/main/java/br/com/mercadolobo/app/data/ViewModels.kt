package br.com.mercadolobo.app.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Login, cadastro e logout. */
class AuthViewModel : ViewModel() {
    private val _carregando = MutableStateFlow(false)
    val carregando: StateFlow<Boolean> = _carregando

    private val _erro = MutableStateFlow<String?>(null)
    val erro: StateFlow<String?> = _erro

    fun limparErro() { _erro.value = null }

    fun login(email: String, senha: String, onSucesso: () -> Unit) {
        if (email.isBlank() || senha.isBlank()) { _erro.value = "Preencha e-mail e senha."; return }
        executar(onSucesso) { ApiClient.api.login(LoginRequest(email.trim(), senha)) }
    }

    fun cadastrar(nome: String, email: String, senha: String, confirmar: String, onSucesso: () -> Unit) {
        when {
            nome.isBlank() || email.isBlank() || senha.isBlank() -> { _erro.value = "Preencha todos os campos."; return }
            senha.length < 6 -> { _erro.value = "A senha precisa ter pelo menos 6 caracteres."; return }
            senha != confirmar -> { _erro.value = "As senhas não conferem."; return }
        }
        executar(onSucesso) { ApiClient.api.cadastrar(CadastroRequest(nome.trim(), email.trim(), senha)) }
    }

    private fun executar(onSucesso: () -> Unit, chamada: suspend () -> AuthResponse) {
        viewModelScope.launch {
            _carregando.value = true
            _erro.value = null
            try {
                Sessao.salvar(chamada())
                onSucesso()
            } catch (e: Exception) {
                _erro.value = mensagemDeErro(e)
            } finally {
                _carregando.value = false
            }
        }
    }

    fun sair() = Sessao.sair()
}

/** Dados da vitrine: categorias, promoções, lista de produtos e detalhe. */
class CatalogoViewModel : ViewModel() {
    private val _categorias = MutableStateFlow<UiState<List<Categoria>>>(UiState.Carregando)
    val categorias: StateFlow<UiState<List<Categoria>>> = _categorias

    private val _promocoes = MutableStateFlow<UiState<List<Produto>>>(UiState.Carregando)
    val promocoes: StateFlow<UiState<List<Produto>>> = _promocoes

    private val _produtos = MutableStateFlow<UiState<List<Produto>>>(UiState.Carregando)
    val produtos: StateFlow<UiState<List<Produto>>> = _produtos

    private val _produto = MutableStateFlow<UiState<Produto>>(UiState.Carregando)
    val produto: StateFlow<UiState<Produto>> = _produto

    /**
     * Carrega categorias e promoções (Home, Categorias e Ofertas).
     * É chamado toda vez que essas telas abrem, então alterações feitas no
     * painel do dono aparecem ao voltar para a tela. Se já havia dados, eles
     * continuam visíveis enquanto a atualização acontece (sem "piscar").
     */
    fun carregarVitrine(forcar: Boolean = false) {
        carregar(_categorias, silencioso = !forcar) { ApiClient.api.categorias() }
        carregar(_promocoes, silencioso = !forcar) { ApiClient.api.promocoes() }
    }

    fun buscarProdutos(busca: String?, categoriaId: Int?) =
        carregar(_produtos) { ApiClient.api.produtos(busca?.takeIf { it.isNotBlank() }, categoriaId) }

    fun carregarProduto(id: Int) = carregar(_produto) { ApiClient.api.produto(id) }

    /**
     * Função genérica: chama a API e guarda sucesso ou erro.
     * silencioso = true: se já existem dados na tela, atualiza "por trás" sem mostrar carregando
     * e, se a atualização falhar, mantém os dados que já estavam visíveis.
     */
    private fun <T> carregar(estado: MutableStateFlow<UiState<T>>, silencioso: Boolean = false, chamada: suspend () -> T) {
        viewModelScope.launch {
            val jaTinhaDados = estado.value is UiState.Sucesso
            if (!(silencioso && jaTinhaDados)) estado.value = UiState.Carregando
            try {
                estado.value = UiState.Sucesso(chamada())
            } catch (e: Exception) {
                if (!(silencioso && jaTinhaDados)) estado.value = UiState.Erro(mensagemDeErro(e))
            }
        }
    }
}
