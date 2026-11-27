@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.mercadolobo.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.mercadolobo.app.BuildConfig
import br.com.mercadolobo.app.R
import br.com.mercadolobo.app.data.Sessao
import br.com.mercadolobo.app.ui.components.Avatar
import br.com.mercadolobo.app.ui.components.BarraTopo
import br.com.mercadolobo.app.ui.components.CartaoBranco
import br.com.mercadolobo.app.ui.components.DivisoriaInterna
import br.com.mercadolobo.app.ui.components.IconeQuadrado
import br.com.mercadolobo.app.ui.components.LinhaMenu
import br.com.mercadolobo.app.ui.components.dataBr
import br.com.mercadolobo.app.ui.theme.Branco
import br.com.mercadolobo.app.ui.theme.CinzaBorda
import br.com.mercadolobo.app.ui.theme.CinzaClaroTexto
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Espaco
import br.com.mercadolobo.app.ui.theme.FundoApp
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.LaranjaClaro
import br.com.mercadolobo.app.ui.theme.LaranjaEscuro
import br.com.mercadolobo.app.ui.theme.Preto
import br.com.mercadolobo.app.ui.theme.Raio
import br.com.mercadolobo.app.ui.theme.VermelhoClaro
import br.com.mercadolobo.app.ui.theme.VermelhoErro

// =============================================================== PERFIL

@Composable
fun PerfilScreen(onOfertas: () -> Unit, onSobre: () -> Unit, onSair: () -> Unit) {
    val usuario = Sessao.usuario
    var confirmarSaida by remember { mutableStateOf(false) }
    val navegador = LocalUriHandler.current

    Column(Modifier.fillMaxSize().background(FundoApp).verticalScroll(rememberScrollState())) {
        // ----- Cabeçalho com os dados da conta
        Column(Modifier.fillMaxWidth().background(Branco).padding(horizontal = Espaco.tela, vertical = Espaco.xxl)) {
            Text("Minha conta", style = MaterialTheme.typography.headlineSmall, color = Preto)
            Spacer(Modifier.height(Espaco.xl))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(usuario?.nome ?: "?", tamanho = 64)
                Spacer(Modifier.width(Espaco.lg))
                Column(Modifier.weight(1f)) {
                    Text(usuario?.nome ?: "Visitante", style = MaterialTheme.typography.titleMedium, color = Preto)
                    Text(usuario?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = CinzaTexto)
                    usuario?.criadoEm?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Cliente desde ${dataBr(it)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LaranjaEscuro,
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(LaranjaClaro).padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = CinzaBorda)

        // ----- Atalhos
        RotuloGrupo("Atalhos")
        CartaoBranco(Modifier.padding(horizontal = Espaco.lg)) {
            // Só o dono do mercado (ADMIN) vê o atalho para o painel web
            if (usuario?.papel == "ADMIN") {
                LinhaMenu(Icons.Outlined.AdminPanelSettings, "Painel do dono", "Gerenciar produtos e promoções") {
                    navegador.openUri(BuildConfig.API_URL + "painel/")
                }
                DivisoriaInterna()
            }
            LinhaMenu(Icons.Outlined.LocalOffer, "Ofertas da semana", "Veja as promoções ativas", onClick = onOfertas)
            DivisoriaInterna()
            LinhaMenu(Icons.Outlined.Info, "Sobre nós", "Conheça o Mercado Lobo", onClick = onSobre)
        }

        // ----- Sessão
        RotuloGrupo("Sessão")
        CartaoBranco(Modifier.padding(horizontal = Espaco.lg)) {
            LinhaMenu(
                Icons.AutoMirrored.Outlined.Logout,
                "Sair da conta",
                corIcone = VermelhoErro,
                fundoIcone = VermelhoClaro,
                corTitulo = VermelhoErro,
                mostrarSeta = false,
            ) { confirmarSaida = true }
        }

        Text(
            "Mercado Lobo · versão 1.0",
            style = MaterialTheme.typography.bodySmall,
            color = CinzaClaroTexto,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = Espaco.xxl),
        )
    }

    if (confirmarSaida) {
        AlertDialog(
            onDismissRequest = { confirmarSaida = false },
            containerColor = Branco,
            shape = RoundedCornerShape(Raio.grande),
            title = { Text("Sair da conta?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Você precisará entrar novamente para ver preços e ofertas.", style = MaterialTheme.typography.bodyMedium, color = CinzaTexto) },
            confirmButton = {
                TextButton(onClick = { confirmarSaida = false; onSair() }) {
                    Text("Sair", color = VermelhoErro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSaida = false }) { Text("Cancelar", color = Preto) }
            },
        )
    }
}

@Composable
private fun RotuloGrupo(texto: String) {
    Text(
        texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = CinzaTexto,
        modifier = Modifier.padding(start = Espaco.tela + 4.dp, top = Espaco.xxl, bottom = Espaco.sm),
    )
}

// =============================================================== SOBRE NÓS

@Composable
fun SobreScreen(onVoltar: () -> Unit) {
    Scaffold(topBar = { BarraTopo("Sobre nós", onVoltar = onVoltar) }, containerColor = FundoApp) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {

            // ----- Marca
            Column(
                Modifier.fillMaxWidth().background(Branco).padding(vertical = 32.dp, horizontal = Espaco.tela),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(painterResource(R.drawable.logo_lobo), contentDescription = "Mercado Lobo", modifier = Modifier.size(104.dp))
                Spacer(Modifier.height(Espaco.sm))
                Text("MERCADO", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Preto, letterSpacing = 3.sp)
                Text("LOBO", fontWeight = FontWeight.Black, fontSize = 38.sp, color = Laranja, lineHeight = 38.sp)
                Spacer(Modifier.height(Espaco.sm))
                Text("O seu mercado, sempre por perto!", style = MaterialTheme.typography.bodyLarge, color = CinzaTexto)
            }
            HorizontalDivider(color = CinzaBorda)

            Column(Modifier.padding(Espaco.lg), verticalArrangement = Arrangement.spacedBy(Espaco.md)) {
                BlocoTexto(
                    "Nossa história",
                    "O Mercado Lobo nasceu como um mercado de bairro, com a ideia de oferecer produtos de qualidade, " +
                        "preço justo e atendimento próximo. Como o lobo, valorizamos a força da matilha: " +
                        "clientes, colaboradores e fornecedores caminhando juntos.",
                )
                BlocoTexto(
                    "Nossa missão",
                    "Facilitar o dia a dia das famílias, mostrando de forma clara os preços e as promoções da loja " +
                        "para que você planeje suas compras antes de sair de casa.",
                )
                BlocoTexto(
                    "Este aplicativo",
                    "Funciona como uma vitrine digital: catálogo de produtos, preços e promoções atualizados. " +
                        "As compras continuam sendo feitas presencialmente na loja.",
                )

                // ----- Contato
                CartaoBranco {
                    Column(Modifier.padding(Espaco.lg)) {
                        Text("Visite a gente", style = MaterialTheme.typography.titleSmall, color = Preto)
                        Spacer(Modifier.height(Espaco.md))
                        Contato(Icons.Outlined.LocationOn, "Endereço", "Rua dos Lobos, 123 — São Paulo/SP")
                        Contato(Icons.Outlined.AccessTime, "Horário", "Seg a Sáb: 7h às 22h · Dom: 8h às 14h")
                        Contato(Icons.Outlined.Phone, "Telefone", "(11) 4002-8922")
                        Contato(Icons.Outlined.Email, "E-mail", "contato@mercadolobo.com.br")
                    }
                }

                // ----- Créditos do projeto
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(Raio.grande)).background(Preto).padding(Espaco.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconeQuadrado(Icons.Outlined.School, tamanho = 44, fundo = Laranja, cor = Branco)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Projeto acadêmico", color = Branco, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Sistemas de Informação — Centro Universitário Senac\nDesenvolvido por João Vitor Freire do Nascimento",
                            color = Branco.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            Text(
                "Feito em Kotlin · versão 1.0",
                style = MaterialTheme.typography.bodySmall,
                color = CinzaClaroTexto,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = Espaco.xxl),
            )
        }
    }
}

@Composable
private fun BlocoTexto(titulo: String, texto: String) {
    CartaoBranco {
        Column(Modifier.padding(Espaco.lg)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall, color = Preto)
            Spacer(Modifier.height(6.dp))
            Text(texto, style = MaterialTheme.typography.bodyMedium, color = CinzaTexto)
        }
    }
}

@Composable
private fun Contato(icone: ImageVector, rotulo: String, texto: String) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeQuadrado(icone, tamanho = 36)
        Spacer(Modifier.width(Espaco.md))
        Column {
            Text(rotulo, style = MaterialTheme.typography.bodySmall, color = CinzaTexto)
            Text(texto, style = MaterialTheme.typography.bodyMedium, color = Preto)
        }
    }
}
