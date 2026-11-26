package br.com.mercadolobo.app.data

/** Modelos iguais ao JSON devolvido pela API. */

data class LoginRequest(val email: String, val senha: String)
data class CadastroRequest(val nome: String, val email: String, val senha: String)

data class Usuario(val id: Int, val nome: String, val email: String, val papel: String?, val criadoEm: String)
data class AuthResponse(val token: String, val usuario: Usuario)
data class ErroResponse(val mensagem: String)

data class Categoria(val id: Int, val nome: String, val icone: String, val totalProdutos: Int)

data class PromocaoInfo(
    val precoPromocional: Double,
    val percentualDesconto: Int,
    val validade: String,
    val destaque: Boolean,
)

data class Produto(
    val id: Int,
    val nome: String,
    val descricao: String,
    val preco: Double,
    val imagem: String,      // emoji (aparece quando não há foto)
    val imagemUrl: String?,  // link da foto real, cadastrado no painel do dono
    val unidade: String,
    val categoriaId: Int,
    val categoriaNome: String,
    val promocao: PromocaoInfo?,
) {
    /** Preço que o cliente paga hoje (promocional, se houver). */
    val precoAtual: Double get() = promocao?.precoPromocional ?: preco
}

/** Estado de uma tela que carrega dados da API. */
sealed class UiState<out T> {
    data object Carregando : UiState<Nothing>()
    data class Sucesso<T>(val dados: T) : UiState<T>()
    data class Erro(val mensagem: String) : UiState<Nothing>()
}
