package br.com.mercadolobo

import br.com.mercadolobo.database.DatabaseFactory
import br.com.mercadolobo.models.ErroResponse
import br.com.mercadolobo.routes.adminRoutes
import br.com.mercadolobo.routes.authRoutes
import br.com.mercadolobo.routes.catalogoRoutes
import br.com.mercadolobo.security.JwtConfig
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticResources
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

/** Porta da API: 8080 no computador; no Railway vem da variável PORT. */
val PORTA = System.getenv("PORT")?.toIntOrNull() ?: 8080

fun main() {
    embeddedServer(Netty, port = PORTA, host = "0.0.0.0", module = Application::module).start(wait = true)
}

fun Application.module() {
    // 1) Banco: cria as tabelas e roda o seed (só na primeira vez)
    DatabaseFactory.init()

    // 2) JSON
    install(ContentNegotiation) {
        json(Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true })
    }

    // 3) Log de cada requisição no terminal (bom para mostrar na apresentação)
    install(CallLogging)

    // 4) Libera chamadas de qualquer origem (útil para testar no navegador)
    install(CORS) {
        anyHost()
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowHeader("Authorization")
        allowHeader("Content-Type")
    }

    // 5) Autenticação JWT: rotas dentro de authenticate("auth-jwt") exigem token
    install(Authentication) {
        jwt("auth-jwt") {
            realm = JwtConfig.REALM
            verifier(JwtConfig.verifier)
            validate { cred ->
                if (cred.payload.getClaim("userId").asInt() != null) JWTPrincipal(cred.payload) else null
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, ErroResponse("Token inválido ou expirado. Faça login novamente."))
            }
        }
    }

    // 6) Erros inesperados viram JSON amigável
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            cause.printStackTrace()
            call.respond(HttpStatusCode.InternalServerError, ErroResponse("Erro interno: ${cause.message}"))
        }
    }

    // 7) Rotas
    routing {
        get("/") { call.respondText("API Mercado Lobo no ar! 🐺  Painel do dono: /painel") }
        authRoutes()
        catalogoRoutes()
        adminRoutes()
        // Painel web do dono do mercado (arquivos em src/main/resources/painel)
        staticResources("/painel", "painel")
    }
}
