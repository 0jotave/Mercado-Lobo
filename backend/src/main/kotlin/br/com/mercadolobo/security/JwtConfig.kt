package br.com.mercadolobo.security

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import org.mindrot.jbcrypt.BCrypt
import java.util.Date

/** Configuração do JWT (token de acesso). */
object JwtConfig {
    // No deploy, defina a variável JWT_SECRET. Localmente usa o valor padrão.
    private val SECRET = System.getenv("JWT_SECRET") ?: "mercado-lobo-segredo-academico-2026"
    private const val ISSUER = "mercado-lobo-api"
    const val REALM = "mercado-lobo"
    private const val VALIDADE_MS = 24L * 60 * 60 * 1000 // 24 horas

    private val algoritmo = Algorithm.HMAC256(SECRET)

    val verifier: JWTVerifier = JWT.require(algoritmo).withIssuer(ISSUER).build()

    /** Gera um token com id, e-mail e papel (CLIENTE/ADMIN) do usuário. */
    fun gerarToken(userId: Int, email: String, papel: String): String =
        JWT.create()
            .withIssuer(ISSUER)
            .withClaim("userId", userId)
            .withClaim("email", email)
            .withClaim("papel", papel)
            .withExpiresAt(Date(System.currentTimeMillis() + VALIDADE_MS))
            .sign(algoritmo)
}

/** Senhas nunca são salvas em texto puro: guardamos só o hash BCrypt. */
object Senha {
    fun hash(senha: String): String = BCrypt.hashpw(senha, BCrypt.gensalt(10))
    fun confere(senha: String, hash: String): Boolean = BCrypt.checkpw(senha, hash)
}
