package br.com.mercadolobo.database

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.TransactionManager
import org.jetbrains.exposed.sql.transactions.transaction
import java.sql.Connection

/** Conecta no arquivo SQLite, cria as tabelas e roda o seed. */
object DatabaseFactory {
    private const val ARQUIVO = "mercadolobo.db"

    fun init() {
        Database.connect("jdbc:sqlite:$ARQUIVO", driver = "org.sqlite.JDBC")
        // SQLite só aceita esse nível de isolamento
        TransactionManager.manager.defaultIsolationLevel = Connection.TRANSACTION_SERIALIZABLE

        transaction {
            SchemaUtils.create(Usuarios, Categorias, Produtos, Promocoes)
            if (Categorias.selectAll().count() == 0L) {
                Seed.executar()
                println("✅ Seed executado: banco populado com categorias, produtos e promoções.")
            }
        }
        println("🐺 Banco pronto em: ${java.io.File(ARQUIVO).absolutePath}")
    }
}
