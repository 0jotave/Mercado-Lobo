package br.com.mercadolobo.routes

import br.com.mercadolobo.database.Categorias
import br.com.mercadolobo.database.Produtos
import br.com.mercadolobo.database.Promocoes
import br.com.mercadolobo.models.CategoriaDto
import br.com.mercadolobo.models.ErroResponse
import br.com.mercadolobo.models.ProdutoDto
import br.com.mercadolobo.models.PromocaoInfoDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.text.Normalizer
import java.time.LocalDate

/** Rotas do catálogo (vitrine). Todas exigem login (token JWT). */
fun Route.catalogoRoutes() {
    authenticate("auth-jwt") {

        // GET /categorias
        get("/categorias") {
            val categorias = transaction {
                val contagem = Produtos.selectAll().groupBy { it[Produtos.categoria].value }.mapValues { it.value.size }
                Categorias.selectAll().orderBy(Categorias.id).map {
                    val id = it[Categorias.id].value
                    CategoriaDto(id, it[Categorias.nome], it[Categorias.icone], contagem[id] ?: 0)
                }
            }
            call.respond(categorias)
        }

        // GET /produtos?busca=arroz&categoriaId=1&somentePromocao=true
        get("/produtos") {
            val busca = call.request.queryParameters["busca"]?.trim().orEmpty()
            val categoriaId = call.request.queryParameters["categoriaId"]?.toIntOrNull()
            val somentePromocao = call.request.queryParameters["somentePromocao"] == "true"

            val produtos = CatalogoRepository.listarProdutos()
                .filter { categoriaId == null || it.categoriaId == categoriaId }
                .filter { busca.isEmpty() || normalizar(it.nome).contains(normalizar(busca)) || normalizar(it.categoriaNome).contains(normalizar(busca)) }
                .filter { !somentePromocao || it.promocao != null }
            call.respond(produtos)
        }

        // GET /produtos/{id}
        get("/produtos/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            val produto = CatalogoRepository.listarProdutos().firstOrNull { it.id == id }
            if (produto == null) call.respond(HttpStatusCode.NotFound, ErroResponse("Produto não encontrado."))
            else call.respond(produto)
        }

        // GET /promocoes -> produtos com promoção válida, maior desconto primeiro
        get("/promocoes") {
            val promocoes = CatalogoRepository.listarProdutos()
                .filter { it.promocao != null }
                .sortedByDescending { it.promocao!!.percentualDesconto }
            call.respond(promocoes)
        }
    }
}

/** Remove acentos e deixa minúsculo, para a busca "acucar" achar "Açúcar". */
private fun normalizar(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").lowercase()

/** Lê produtos + categoria + promoção ativa do banco. */
object CatalogoRepository {
    /** @param incluirVencidas true = painel do dono (mostra também promoções vencidas) */
    fun listarProdutos(incluirVencidas: Boolean = false): List<ProdutoDto> = transaction {
        val hoje = LocalDate.now().toString()

        // Promoções (data ISO pode ser comparada como texto)
        val promocoes = Promocoes.selectAll()
            .filter { incluirVencidas || it[Promocoes.validade] >= hoje }
            .associateBy { it[Promocoes.produto].value }

        val nomesCategorias = Categorias.selectAll().associate { it[Categorias.id].value to it[Categorias.nome] }

        Produtos.selectAll().orderBy(Produtos.nome).map { row ->
            val id = row[Produtos.id].value
            val catId = row[Produtos.categoria].value
            val promo = promocoes[id]
            ProdutoDto(
                id = id,
                nome = row[Produtos.nome],
                descricao = row[Produtos.descricao],
                preco = row[Produtos.preco],
                imagem = row[Produtos.imagem],
                imagemUrl = row[Produtos.imagemUrl],
                unidade = row[Produtos.unidade],
                categoriaId = catId,
                categoriaNome = nomesCategorias[catId] ?: "",
                promocao = promo?.let {
                    PromocaoInfoDto(
                        precoPromocional = it[Promocoes.precoPromocional],
                        percentualDesconto = it[Promocoes.percentualDesconto],
                        validade = it[Promocoes.validade],
                        destaque = it[Promocoes.destaque],
                        ativa = it[Promocoes.validade] >= hoje,
                    )
                },
            )
        }
    }
}
