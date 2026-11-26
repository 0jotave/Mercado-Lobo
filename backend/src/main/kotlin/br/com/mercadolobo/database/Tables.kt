package br.com.mercadolobo.database

import org.jetbrains.exposed.dao.id.IntIdTable

/** Tabelas do banco SQLite (mapeadas com Exposed). */

object Usuarios : IntIdTable("usuarios") {
    val nome = varchar("nome", 100)
    val email = varchar("email", 150).uniqueIndex()
    val senhaHash = varchar("senha_hash", 100)
    val papel = varchar("papel", 20).default(Papel.CLIENTE) // CLIENTE ou ADMIN (dono do mercado)
    val criadoEm = varchar("criado_em", 30)
}

object Papel {
    const val CLIENTE = "CLIENTE"
    const val ADMIN = "ADMIN"
}

object Categorias : IntIdTable("categorias") {
    val nome = varchar("nome", 60)
    val icone = varchar("icone", 30) // chave do ícone usado no app (ex: "alimentos")
}

object Produtos : IntIdTable("produtos") {
    val nome = varchar("nome", 120)
    val descricao = text("descricao")
    val preco = double("preco")
    val imagem = varchar("imagem", 20)                  // emoji (usado quando não há foto)
    val imagemUrl = varchar("imagem_url", 600).default("") // link da foto real (cadastrado no painel)
    val unidade = varchar("unidade", 30)
    val categoria = reference("categoria_id", Categorias)
}

object Promocoes : IntIdTable("promocoes") {
    val produto = reference("produto_id", Produtos)
    val precoPromocional = double("preco_promocional")
    val percentualDesconto = integer("percentual_desconto")
    val validade = varchar("validade", 10) // data ISO "AAAA-MM-DD"
    val destaque = bool("destaque").default(false) // aparece primeiro na home
}
