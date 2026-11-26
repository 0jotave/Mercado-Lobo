package br.com.mercadolobo.routes

import br.com.mercadolobo.database.Usuarios
import br.com.mercadolobo.models.AuthResponse
import br.com.mercadolobo.models.CadastroRequest
import br.com.mercadolobo.models.ErroResponse
import br.com.mercadolobo.models.LoginRequest
import br.com.mercadolobo.models.UsuarioDto
import br.com.mercadolobo.security.JwtConfig
import br.com.mercadolobo.security.Senha
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

private fun ResultRow.toUsuarioDto() = UsuarioDto(
    id = this[Usuarios.id].value,
    nome = this[Usuarios.nome],
    email = this[Usuarios.email],
    papel = this[Usuarios.papel],
    criadoEm = this[Usuarios.criadoEm],
)

private val REGEX_EMAIL = Regex("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$")

fun Route.authRoutes() {
    route("/auth") {

        // POST /auth/register -> cria a conta e já devolve o token
        post("/register") {
            val req = call.receive<CadastroRequest>()
            val email = req.email.trim().lowercase()

            when {
                req.nome.isBlank() -> return@post call.respond(HttpStatusCode.BadRequest, ErroResponse("Informe seu nome."))
                !REGEX_EMAIL.matches(email) -> return@post call.respond(HttpStatusCode.BadRequest, ErroResponse("E-mail inválido."))
                req.senha.length < 6 -> return@post call.respond(HttpStatusCode.BadRequest, ErroResponse("A senha precisa ter pelo menos 6 caracteres."))
            }

            val jaExiste = transaction { Usuarios.selectAll().where { Usuarios.email eq email }.count() > 0 }
            if (jaExiste) {
                return@post call.respond(HttpStatusCode.Conflict, ErroResponse("Já existe uma conta com esse e-mail."))
            }

            val usuario = transaction {
                val id = Usuarios.insertAndGetId {
                    it[nome] = req.nome.trim()
                    it[Usuarios.email] = email
                    it[senhaHash] = Senha.hash(req.senha) // senha criptografada com BCrypt
                    it[criadoEm] = LocalDateTime.now().toString()
                }
                Usuarios.selectAll().where { Usuarios.id eq id }.single().toUsuarioDto()
            }
            call.respond(HttpStatusCode.Created, AuthResponse(JwtConfig.gerarToken(usuario.id, usuario.email, usuario.papel), usuario))
        }

        // POST /auth/login -> confere e-mail/senha e devolve o token
        post("/login") {
            val req = call.receive<LoginRequest>()
            val email = req.email.trim().lowercase()

            val linha = transaction { Usuarios.selectAll().where { Usuarios.email eq email }.singleOrNull() }
            if (linha == null || !Senha.confere(req.senha, linha[Usuarios.senhaHash])) {
                return@post call.respond(HttpStatusCode.Unauthorized, ErroResponse("E-mail ou senha incorretos."))
            }
            val usuario = linha.toUsuarioDto()
            call.respond(AuthResponse(JwtConfig.gerarToken(usuario.id, usuario.email, usuario.papel), usuario))
        }
    }

    // GET /me -> dados do usuário logado (precisa de token)
    authenticate("auth-jwt") {
        get("/me") {
            val userId = call.principal<JWTPrincipal>()!!.payload.getClaim("userId").asInt()
            val usuario = transaction {
                Usuarios.selectAll().where { Usuarios.id eq userId }.singleOrNull()?.toUsuarioDto()
            }
            if (usuario == null) call.respond(HttpStatusCode.NotFound, ErroResponse("Usuário não encontrado."))
            else call.respond(usuario)
        }
    }
}
