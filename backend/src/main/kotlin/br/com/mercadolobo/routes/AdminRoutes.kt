package br.com.mercadolobo.routes

import br.com.mercadolobo.database.Categorias
import br.com.mercadolobo.database.Papel
import br.com.mercadolobo.database.Produtos
import br.com.mercadolobo.database.Promocoes
import br.com.mercadolobo.database.Usuarios
import br.com.mercadolobo.models.CategoriaDto
import br.com.mercadolobo.models.CategoriaForm
import br.com.mercadolobo.models.ErroResponse
import br.com.mercadolobo.models.OkResponse
import br.com.mercadolobo.models.ProdutoForm
import br.com.mercadolobo.models.PromocaoForm
import br.com.mercadolobo.models.ResumoDto
import br.com.mercadolobo.models.UsuarioDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.LocalDate
import kotlin.math.roundToInt

/** Só deixa passar quem tem papel ADMIN no token. Responde 403 para os demais. */
private suspend fun ApplicationCall.ehAdmin(): Boolean {
    val papel = principal<JWTPrincipal>()?.payload?.getClaim("papel")?.asString()
    if (papel != Papel.ADMIN) {
        respond(HttpStatusCode.Forbidden, ErroResponse("Acesso restrito ao administrador do mercado."))
        return false
    }
    return true
}

private fun validarProduto(f: ProdutoForm): String? = when {
    f.nome.isBlank() -> "Informe o nome do produto."
    f.preco <= 0 -> "O preço deve ser maior que zero."
    f.imagemUrl.isNotBlank() && !f.imagemUrl.startsWith("http") -> "O link da imagem deve começar com http:// ou https://"
    transaction { Categorias.selectAll().where { Categorias.id eq f.categoriaId }.count() } == 0L -> "Categoria inválida."
    else -> null
}

/** Rotas do painel do dono do mercado. Todas exigem token de ADMIN. */
fun Route.adminRoutes() {
    authenticate("auth-jwt") {
        route("/admin") {

            // ---------------- Resumo (dashboard) ----------------
            get("/resumo") {
                if (!call.ehAdmin()) return@get
                val hoje = LocalDate.now().toString()
                val resumo = transaction {
                    ResumoDto(
                        produtos = Produtos.selectAll().count().toInt(),
                        categorias = Categorias.selectAll().count().toInt(),
                        promocoesAtivas = Promocoes.selectAll().count { it[Promocoes.validade] >= hoje },
                        clientes = Usuarios.selectAll().count { it[Usuarios.papel] == Papel.CLIENTE },
                        produtosSemFoto = Produtos.selectAll().count { it[Produtos.imagemUrl].isBlank() },
                    )
                }
                call.respond(resumo)
            }

            // ---------------- Produtos ----------------
            get("/produtos") {
                if (!call.ehAdmin()) return@get
                call.respond(CatalogoRepository.listarProdutos(incluirVencidas = true))
            }

            post("/produtos") {
                if (!call.ehAdmin()) return@post
                val f = call.receive<ProdutoForm>()
                validarProduto(f)?.let { return@post call.respond(HttpStatusCode.BadRequest, ErroResponse(it)) }
                val id = transaction {
                    Produtos.insertAndGetId {
                        it[nome] = f.nome.trim()
                        it[descricao] = f.descricao.trim()
                        it[preco] = f.preco
                        it[imagem] = f.imagem.ifBlank { "🛒" }
                        it[imagemUrl] = f.imagemUrl.trim()
                        it[unidade] = f.unidade.ifBlank { "Unidade" }
                        it[categoria] = f.categoriaId
                    }.value
                }
                call.respond(HttpStatusCode.Created, CatalogoRepository.listarProdutos(true).first { it.id == id })
            }

            put("/produtos/{id}") {
                if (!call.ehAdmin()) return@put
                val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respond(HttpStatusCode.BadRequest, ErroResponse("Id inválido."))
                val f = call.receive<ProdutoForm>()
                validarProduto(f)?.let { return@put call.respond(HttpStatusCode.BadRequest, ErroResponse(it)) }
                val alterados = transaction {
                    Produtos.update({ Produtos.id eq id }) {
                        it[nome] = f.nome.trim()
                        it[descricao] = f.descricao.trim()
                        it[preco] = f.preco
                        it[imagem] = f.imagem.ifBlank { "🛒" }
                        it[imagemUrl] = f.imagemUrl.trim()
                        it[unidade] = f.unidade.ifBlank { "Unidade" }
                        it[categoria] = f.categoriaId
                    }
                }
                if (alterados == 0) return@put call.respond(HttpStatusCode.NotFound, ErroResponse("Produto não encontrado."))
                call.respond(CatalogoRepository.listarProdutos(true).first { it.id == id })
            }

            delete("/produtos/{id}") {
                if (!call.ehAdmin()) return@delete
                val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest, ErroResponse("Id inválido."))
                transaction {
                    Promocoes.deleteWhere { Promocoes.produto eq id }
                    Produtos.deleteWhere { Produtos.id eq id }
                }
                call.respond(OkResponse("Produto excluído."))
            }

            // ---------------- Promoção de um produto (cria ou atualiza) ----------------
            put("/produtos/{id}/promocao") {
                if (!call.ehAdmin()) return@put
                val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respond(HttpStatusCode.BadRequest, ErroResponse("Id inválido."))
                val f = call.receive<PromocaoForm>()
                val produto = CatalogoRepository.listarProdutos(true).firstOrNull { it.id == id }
                    ?: return@put call.respond(HttpStatusCode.NotFound, ErroResponse("Produto não encontrado."))

                val dataValida = runCatching { LocalDate.parse(f.validade) }.getOrNull()
                when {
                    f.precoPromocional <= 0 || f.precoPromocional >= produto.preco ->
                        return@put call.respond(HttpStatusCode.BadRequest, ErroResponse("O preço promocional deve ser menor que o preço normal (R$ ${"%.2f".format(produto.preco)})."))
                    dataValida == null || dataValida.isBefore(LocalDate.now()) ->
                        return@put call.respond(HttpStatusCode.BadRequest, ErroResponse("Informe uma validade a partir de hoje."))
                }

                val percentual = ((1 - f.precoPromocional / produto.preco) * 100).roundToInt()
                transaction {
                    Promocoes.deleteWhere { Promocoes.produto eq id } // um produto tem no máximo 1 promoção
                    Promocoes.insert {
                        it[Promocoes.produto] = id
                        it[precoPromocional] = f.precoPromocional
                        it[percentualDesconto] = percentual
                        it[validade] = f.validade
                        it[destaque] = f.destaque
                    }
                }
                call.respond(CatalogoRepository.listarProdutos(true).first { it.id == id })
            }

            delete("/produtos/{id}/promocao") {
                if (!call.ehAdmin()) return@delete
                val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest, ErroResponse("Id inválido."))
                transaction { Promocoes.deleteWhere { Promocoes.produto eq id } }
                call.respond(OkResponse("Promoção encerrada."))
            }

            // ---------------- Categorias ----------------
            post("/categorias") {
                if (!call.ehAdmin()) return@post
                val f = call.receive<CategoriaForm>()
                if (f.nome.isBlank()) return@post call.respond(HttpStatusCode.BadRequest, ErroResponse("Informe o nome da categoria."))
                val id = transaction {
                    Categorias.insertAndGetId {
                        it[nome] = f.nome.trim()
                        it[icone] = f.icone.ifBlank { "outros" }
                    }.value
                }
                call.respond(HttpStatusCode.Created, CategoriaDto(id, f.nome.trim(), f.icone, 0))
            }

            put("/categorias/{id}") {
                if (!call.ehAdmin()) return@put
                val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respond(HttpStatusCode.BadRequest, ErroResponse("Id inválido."))
                val f = call.receive<CategoriaForm>()
                if (f.nome.isBlank()) return@put call.respond(HttpStatusCode.BadRequest, ErroResponse("Informe o nome da categoria."))
                transaction {
                    Categorias.update({ Categorias.id eq id }) {
                        it[nome] = f.nome.trim()
                        it[icone] = f.icone.ifBlank { "outros" }
                    }
                }
                call.respond(OkResponse("Categoria atualizada."))
            }

            delete("/categorias/{id}") {
                if (!call.ehAdmin()) return@delete
                val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest, ErroResponse("Id inválido."))
                val temProdutos = transaction { Produtos.selectAll().where { Produtos.categoria eq id }.count() > 0 }
                if (temProdutos) {
                    return@delete call.respond(HttpStatusCode.Conflict, ErroResponse("Não é possível excluir: a categoria ainda tem produtos."))
                }
                transaction { Categorias.deleteWhere { Categorias.id eq id } }
                call.respond(OkResponse("Categoria excluída."))
            }

            // ---------------- Clientes cadastrados (somente leitura) ----------------
            get("/usuarios") {
                if (!call.ehAdmin()) return@get
                val lista = transaction {
                    Usuarios.selectAll().orderBy(Usuarios.id).map {
                        UsuarioDto(it[Usuarios.id].value, it[Usuarios.nome], it[Usuarios.email], it[Usuarios.papel], it[Usuarios.criadoEm])
                    }
                }
                call.respond(lista)
            }
        }
    }
}
