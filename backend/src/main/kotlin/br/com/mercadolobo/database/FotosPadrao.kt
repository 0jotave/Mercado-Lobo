package br.com.mercadolobo.database

import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.update

/**
 * Fotos reais dos produtos (fonte: Open Food Facts / Open Beauty Facts / Open Products Facts,
 * bases abertas e colaborativas de produtos).
 *
 * Roda a cada inicialização da API, mas SÓ preenche produtos que ainda estão sem foto.
 * Assim, qualquer foto trocada pelo dono no painel nunca é sobrescrita.
 * Produtos sem foto continuam mostrando o emoji no app.
 */
object FotosPadrao {
    private const val OFF = "https://images.openfoodfacts.org/images/products"

    val fotos: Map<String, String> = mapOf(
        // Alimentos
        "Arroz Tio João Tipo 1" to "$OFF/789/350/002/0158/front_pt.3.400.jpg",
        "Feijão Carioca Camil" to "$OFF/789/600/674/4115/front_pt.26.400.jpg",
        "Macarrão Espaguete Barilla" to "$OFF/807/680/019/5057/front_en.3881.400.jpg",
        "Açúcar Refinado União" to "$OFF/789/191/000/0197/front_pt.6.400.jpg",
        "Café Pilão Tradicional" to "$OFF/789/608/901/2019/front_pt.7.400.jpg",
        "Óleo de Soja Soya" to "$OFF/789/110/710/1621/front_pt.31.400.jpg",
        "Leite Integral Italac" to "$OFF/789/808/064/0611/front_en.19.400.jpg",
        // Bebidas
        "Coca-Cola Original" to "$OFF/789/490/002/7013/front_pt.60.400.jpg",
        "Guaraná Antarctica" to "$OFF/789/199/100/1342/front_pt.11.400.jpg",
        "Suco Del Valle Uva" to "$OFF/789/834/143/0098/front_pt.18.400.jpg",
        "Água Mineral Crystal" to "$OFF/789/490/053/0032/front_pt.21.400.jpg",
        "Cerveja Heineken" to "$OFF/000/007/893/6683/front_pt.28.400.jpg",
        // Higiene e Limpeza
        "Sabonete Dove Original" to "https://images.openbeautyfacts.org/images/products/789/842/274/6759/front_en.3.400.jpg",
        "Detergente Ypê Neutro" to "$OFF/789/609/890/2042/front_pt.3.400.jpg",
        "Sabão em Pó Omo Lavagem Perfeita" to "https://images.openproductsfacts.org/images/products/789/115/006/5284/front_en.6.400.jpg",
        // Congelados
        "Pizza Sadia Mussarela" to "$OFF/789/300/063/2233/front_pt.17.400.jpg",
        "Lasanha Seara Bolonhesa" to "$OFF/789/490/408/2704/front_pt.19.400.jpg",
        "Hambúrguer Sadia" to "$OFF/789/300/038/7096/front_pt.10.400.jpg",
        "Sorvete Kibon Napolitano" to "$OFF/789/115/005/5858/front_pt.15.400.jpg",
        "Batata Pré-Frita McCain" to "$OFF/779/790/600/0892/front_pt.3.400.jpg",
        // Outros
        "Chocolate Lacta Ao Leite" to "$OFF/762/230/099/1456/front_pt.19.400.jpg",
        "Biscoito Oreo Original" to "$OFF/762/230/083/0151/front_en.15.400.jpg",
        "Pão de Forma Pullman" to "$OFF/789/600/236/0326/front_pt.44.400.jpg",
    )

    /** Deve ser chamado dentro de uma transaction. Retorna quantos produtos receberam foto. */
    fun aplicar(): Int {
        var total = 0
        fotos.forEach { (nome, url) ->
            total += Produtos.update({ (Produtos.nome eq nome) and (Produtos.imagemUrl eq "") }) {
                it[imagemUrl] = url
            }
        }
        return total
    }
}
