package br.com.mercadolobo.models

import kotlinx.serialization.Serializable

/** Objetos que entram e saem da API em JSON. */

// ---------- Autenticação ----------
@Serializable
data class CadastroRequest(val nome: String, val email: String, val senha: String)

@Serializable
data class LoginRequest(val email: String, val senha: String)

@Serializable
data class UsuarioDto(val id: Int, val nome: String, val email: String, val papel: String, val criadoEm: String)

@Serializable
data class AuthResponse(val token: String, val usuario: UsuarioDto)

@Serializable
data class ErroResponse(val mensagem: String)

@Serializable
data class OkResponse(val mensagem: String)

// ---------- Catálogo ----------
@Serializable
data class CategoriaDto(val id: Int, val nome: String, val icone: String, val totalProdutos: Int)

@Serializable
data class PromocaoInfoDto(
    val precoPromocional: Double,
    val percentualDesconto: Int,
    val validade: String,
    val destaque: Boolean,
    val ativa: Boolean = true, // false = validade já passou (só aparece no painel)
)

@Serializable
data class ProdutoDto(
    val id: Int,
    val nome: String,
    val descricao: String,
    val preco: Double,
    val imagem: String,
    val imagemUrl: String,
    val unidade: String,
    val categoriaId: Int,
    val categoriaNome: String,
    val promocao: PromocaoInfoDto? = null, // null = produto sem promoção
)

// ---------- Painel administrativo ----------
@Serializable
data class ProdutoForm(
    val nome: String,
    val descricao: String = "",
    val preco: Double,
    val imagem: String = "🛒",
    val imagemUrl: String = "",
    val unidade: String = "Unidade",
    val categoriaId: Int,
)

@Serializable
data class PromocaoForm(val precoPromocional: Double, val validade: String, val destaque: Boolean = false)

@Serializable
data class CategoriaForm(val nome: String, val icone: String = "outros")

@Serializable
data class ResumoDto(
    val produtos: Int,
    val categorias: Int,
    val promocoesAtivas: Int,
    val clientes: Int,
    val produtosSemFoto: Int,
)
