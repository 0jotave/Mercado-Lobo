package br.com.mercadolobo.database

import br.com.mercadolobo.security.Senha
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertAndGetId
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.roundToInt

/**
 * Script de seed: popula o banco com dados iniciais.
 * Roda automaticamente na primeira vez que a API sobe (quando o banco está vazio).
 * Para "resetar" os dados, basta apagar o arquivo backend/mercadolobo.db e subir a API de novo.
 */
object Seed {

    // Usuário de teste (aparece no README)
    const val EMAIL_TESTE = "teste@mercadolobo.com"
    const val SENHA_TESTE = "123456"

    private data class P(val nome: String, val desc: String, val preco: Double, val emoji: String, val unidade: String)

    fun executar() {
        // ---------- Usuário de teste ----------
        Usuarios.insert {
            it[nome] = "Cliente Teste"
            it[email] = EMAIL_TESTE
            it[senhaHash] = Senha.hash(SENHA_TESTE)
            it[criadoEm] = LocalDateTime.now().toString()
        }

        // ---------- Categorias e produtos ----------
        val catalogo: List<Triple<String, String, List<P>>> = listOf(
            Triple("Alimentos", "alimentos", listOf(
                P("Arroz Tio João Tipo 1", "Arroz branco agulhinha tipo 1, grãos soltinhos.", 29.90, "🍚", "Pacote 5kg"),
                P("Feijão Carioca Camil", "Feijão carioca tipo 1, cozimento rápido.", 8.49, "🫘", "Pacote 1kg"),
                P("Macarrão Espaguete Barilla", "Massa de sêmola de trigo grano duro nº 5.", 7.99, "🍝", "Pacote 500g"),
                P("Açúcar Refinado União", "Açúcar refinado especial.", 5.49, "🍬", "Pacote 1kg"),
                P("Café Pilão Tradicional", "Café torrado e moído, sabor forte.", 19.90, "☕", "Pacote 500g"),
                P("Óleo de Soja Soya", "Óleo de soja refinado.", 7.49, "🫒", "Garrafa 900ml"),
                P("Leite Integral Italac", "Leite UHT integral.", 5.29, "🥛", "Caixa 1L"),
            )),
            Triple("Bebidas", "bebidas", listOf(
                P("Coca-Cola Original", "Refrigerante de cola.", 10.99, "🥤", "Garrafa 2L"),
                P("Guaraná Antarctica", "Refrigerante de guaraná.", 8.49, "🥤", "Garrafa 2L"),
                P("Suco Del Valle Uva", "Néctar de uva.", 8.99, "🧃", "Caixa 1L"),
                P("Água Mineral Crystal", "Água mineral sem gás.", 3.29, "💧", "Garrafa 1,5L"),
                P("Cerveja Heineken", "Cerveja puro malte long neck.", 6.99, "🍺", "Long neck 330ml"),
            )),
            Triple("Higiene e Beleza", "higiene", listOf(
                P("Sabonete Dove Original", "Sabonete em barra com 1/4 de creme hidratante.", 3.99, "🧼", "Barra 90g"),
                P("Creme Dental Colgate Total 12", "Proteção completa por 12 horas.", 8.99, "🪥", "Tubo 90g"),
                P("Shampoo Seda Ceramidas", "Shampoo para cabelos danificados.", 14.90, "🧴", "Frasco 325ml"),
                P("Desodorante Rexona Aerosol", "Proteção antitranspirante 72h.", 15.99, "🧴", "Aerosol 150ml"),
                P("Papel Higiênico Neve", "Folha dupla, toque macio.", 21.90, "🧻", "Pacote 12 rolos"),
            )),
            Triple("Limpeza", "limpeza", listOf(
                P("Detergente Ypê Neutro", "Detergente líquido para louças.", 2.79, "🧽", "Frasco 500ml"),
                P("Sabão em Pó Omo Lavagem Perfeita", "Remove manchas difíceis.", 32.90, "🧺", "Caixa 1,6kg"),
                P("Amaciante Comfort Original", "Perfume prolongado para as roupas.", 14.90, "🫧", "Frasco 1L"),
                P("Água Sanitária Qboa", "Alvejante e desinfetante.", 4.99, "🧴", "Frasco 1L"),
                P("Desinfetante Veja Lavanda", "Limpa e perfuma pisos e superfícies.", 8.49, "🧹", "Frasco 500ml"),
            )),
            Triple("Frutas e Verduras", "frutas", listOf(
                P("Banana Prata", "Banana prata fresquinha.", 6.99, "🍌", "Kg"),
                P("Maçã Gala", "Maçã gala nacional.", 9.99, "🍎", "Kg"),
                P("Tomate Italiano", "Tomate italiano selecionado.", 7.49, "🍅", "Kg"),
                P("Batata Inglesa", "Batata lavada.", 5.99, "🥔", "Kg"),
                P("Alface Crespa", "Alface crespa hidropônica.", 3.49, "🥬", "Unidade"),
                P("Laranja Pera", "Ótima para suco.", 4.99, "🍊", "Kg"),
            )),
            Triple("Congelados", "congelados", listOf(
                P("Pizza Sadia Mussarela", "Pizza congelada sabor mussarela.", 18.90, "🍕", "Caixa 460g"),
                P("Lasanha Seara Bolonhesa", "Lasanha congelada à bolonhesa.", 19.90, "🍲", "Caixa 600g"),
                P("Hambúrguer Sadia", "Hambúrguer bovino, 12 unidades.", 24.90, "🍔", "Caixa 672g"),
                P("Sorvete Kibon Napolitano", "Sorvete sabores chocolate, creme e morango.", 29.90, "🍨", "Pote 1,5L"),
                P("Batata Pré-Frita McCain", "Batata palito congelada.", 26.90, "🍟", "Pacote 1,05kg"),
            )),
            Triple("Outros", "outros", listOf(
                P("Chocolate Lacta Ao Leite", "Barra de chocolate ao leite.", 7.49, "🍫", "Barra 80g"),
                P("Biscoito Oreo Original", "Biscoito recheado sabor baunilha.", 4.49, "🍪", "Pacote 90g"),
                P("Pão de Forma Pullman", "Pão de forma tradicional.", 9.99, "🍞", "Pacote 480g"),
                P("Pilhas Duracell AA", "Pilhas alcalinas, 4 unidades.", 24.90, "🔋", "Cartela 4un"),
            )),
        )

        // Guarda os ids por nome para criar as promoções depois
        val idsProdutos = mutableMapOf<String, Pair<EntityID<Int>, Double>>()

        catalogo.forEach { (nomeCat, iconeCat, produtos) ->
            val catId = Categorias.insertAndGetId {
                it[nome] = nomeCat
                it[icone] = iconeCat
            }
            produtos.forEach { p ->
                val id = Produtos.insertAndGetId {
                    it[nome] = p.nome
                    it[descricao] = p.desc
                    it[preco] = p.preco
                    it[imagem] = p.emoji
                    it[unidade] = p.unidade
                    it[categoria] = catId
                }
                idsProdutos[p.nome] = id to p.preco
            }
        }

        // ---------- Promoções (validade calculada a partir de hoje, para nunca vencer na apresentação) ----------
        val hoje = LocalDate.now()
        // nome do produto -> (preço promocional, dias de validade, destaque na home)
        val promocoes = listOf(
            Triple("Arroz Tio João Tipo 1", 24.90, 10 to true),
            Triple("Café Pilão Tradicional", 15.90, 7 to true),
            Triple("Coca-Cola Original", 8.99, 5 to true),
            Triple("Sabão em Pó Omo Lavagem Perfeita", 26.90, 14 to true),
            Triple("Cerveja Heineken", 5.49, 3 to false),
            Triple("Banana Prata", 4.99, 4 to false),
            Triple("Pizza Sadia Mussarela", 14.90, 12 to true),
            Triple("Chocolate Lacta Ao Leite", 5.49, 9 to false),
            Triple("Papel Higiênico Neve", 17.90, 15 to false),
            Triple("Sorvete Kibon Napolitano", 22.90, 20 to false),
            Triple("Feijão Carioca Camil", 6.99, 6 to false),
            Triple("Detergente Ypê Neutro", 1.99, 8 to false),
            Triple("Maçã Gala", 7.99, 5 to false),
            Triple("Shampoo Seda Ceramidas", 10.90, 11 to false),
        )

        promocoes.forEach { (nomeProduto, precoPromo, extra) ->
            val (dias, emDestaque) = extra
            val (prodId, precoOriginal) = idsProdutos[nomeProduto] ?: return@forEach
            Promocoes.insert {
                it[produto] = prodId
                it[precoPromocional] = precoPromo
                it[percentualDesconto] = ((1 - precoPromo / precoOriginal) * 100).roundToInt()
                it[validade] = hoje.plusDays(dias.toLong()).toString()
                it[destaque] = emDestaque
            }
        }
    }
}
