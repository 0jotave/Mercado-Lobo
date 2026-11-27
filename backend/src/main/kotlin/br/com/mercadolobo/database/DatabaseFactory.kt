package br.com.mercadolobo.database

import br.com.mercadolobo.security.Senha
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.TransactionManager
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File
import java.sql.Connection
import java.time.LocalDateTime

/** Conecta no arquivo SQLite, cria/atualiza as tabelas e roda o seed. */
object DatabaseFactory {
    // No computador: backend/mercadolobo.db. No Railway: variável DB_PATH=/data/mercadolobo.db (volume)
    private val ARQUIVO = System.getenv("DB_PATH") ?: "mercadolobo.db"

    // Login do dono do mercado (pode ser trocado por variáveis de ambiente no deploy)
    val ADMIN_EMAIL = System.getenv("ADMIN_EMAIL") ?: "admin@mercadolobo.com"
    private val ADMIN_SENHA = System.getenv("ADMIN_SENHA") ?: "lobo@2026"

    fun init() {
        File(ARQUIVO).absoluteFile.parentFile?.mkdirs()
        Database.connect("jdbc:sqlite:$ARQUIVO", driver = "org.sqlite.JDBC")
        // SQLite só aceita esse nível de isolamento
        TransactionManager.manager.defaultIsolationLevel = Connection.TRANSACTION_SERIALIZABLE

        transaction {
            // Cria as tabelas e adiciona colunas novas em bancos antigos (ex: papel, imagem_url)
            @Suppress("DEPRECATION")
            SchemaUtils.createMissingTablesAndColumns(Usuarios, Categorias, Produtos, Promocoes)

            if (Categorias.selectAll().count() == 0L) {
                Seed.executar()
                println("✅ Seed executado: banco populado com categorias, produtos e promoções.")
            }
            garantirAdmin()
            val comFoto = FotosPadrao.aplicar()
            if (comFoto > 0) println("🖼️ Fotos adicionadas em $comFoto produtos.")
        }
        println("🐺 Banco pronto em: ${File(ARQUIVO).absolutePath}")
    }

    /** Cria o usuário administrador (dono do mercado) se ainda não existir. */
    private fun garantirAdmin() {
        val existe = Usuarios.selectAll().where { Usuarios.email eq ADMIN_EMAIL }.count() > 0
        if (!existe) {
            Usuarios.insert {
                it[nome] = "Dono do Mercado"
                it[email] = ADMIN_EMAIL
                it[senhaHash] = Senha.hash(ADMIN_SENHA)
                it[papel] = Papel.ADMIN
                it[criadoEm] = LocalDateTime.now().toString()
            }
            println("👑 Administrador criado: $ADMIN_EMAIL")
        }
    }
}
