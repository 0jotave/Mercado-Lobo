@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.mercadolobo.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import br.com.mercadolobo.app.ui.components.BarraLaranja
import br.com.mercadolobo.app.ui.components.IconeQuadrado
import br.com.mercadolobo.app.ui.components.dataBr
import br.com.mercadolobo.app.ui.theme.Branco
import br.com.mercadolobo.app.ui.theme.CinzaFundo
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.Preto

// =============================================================== PERFIL

@Composable
fun PerfilScreen(onOfertas: () -> Unit, onSobre: () -> Unit, onSair: () -> Unit) {
    val usuario = Sessao.usuario
    var confirmarSaida by remember { mutableStateOf(false) }
    val navegador = LocalUriHandler.current

    Column(Modifier.fillMaxSize().background(Branco).verticalScroll(rememberScrollState())) {
        // Cabeçalho laranja com avatar
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(Laranja)
                .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Avatar(usuario?.nome ?: "?", tamanho = 88)
            Spacer(Modifier.height(12.dp))
            Text(usuario?.nome ?: "Visitante", color = Branco, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text(usuario?.email ?: "", color = Branco.copy(alpha = 0.9f), fontSize = 14.sp)
            usuario?.criadoEm?.let {
                Text("Cliente desde ${dataBr(it)}", color = Preto, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }

        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Só o dono do mercado (ADMIN) vê o atalho para o painel web
            if (usuario?.papel == "ADMIN") {
                OpcaoPerfil(Icons.Filled.AdminPanelSettings, "Painel do dono", "Gerenciar produtos e promoções no navegador") {
                    navegador.openUri(BuildConfig.API_URL + "painel/")
                }
            }
            OpcaoPerfil(Icons.Filled.LocalOffer, "Minhas ofertas", "Veja as promoções da semana", onOfertas)
            OpcaoPerfil(Icons.Filled.Info, "Sobre nós", "Conheça o Mercado Lobo", onSobre)
            OpcaoPerfil(Icons.AutoMirrored.Filled.Logout, "Sair", "Encerrar a sessão neste aparelho") { confirmarSaida = true }
        }
    }

    if (confirmarSaida) {
        AlertDialog(
            onDismissRequest = { confirmarSaida = false },
            title = { Text("Sair da conta?") },
            text = { Text("Você precisará fazer login novamente para ver as ofertas.") },
            confirmButton = { TextButton(onClick = { confirmarSaida = false; onSair() }) { Text("Sair", color = Laranja) } },
            dismissButton = { TextButton(onClick = { confirmarSaida = false }) { Text("Cancelar", color = CinzaTexto) } },
        )
    }
}

@Composable
private fun OpcaoPerfil(icone: ImageVector, titulo: String, subtitulo: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CinzaFundo)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconeQuadrado(icone, tamanho = 46)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Preto)
            Text(subtitulo, fontSize = 13.sp, color = CinzaTexto)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CinzaTexto)
    }
}

// =============================================================== SOBRE NÓS

@Composable
fun SobreScreen(onVoltar: () -> Unit) {
    Scaffold(topBar = { BarraLaranja("Sobre nós", onVoltar = onVoltar) }, containerColor = Branco) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.logo_lobo), contentDescription = "Logo", modifier = Modifier.size(120.dp))
            Text("MERCADO", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Preto, letterSpacing = 2.sp)
            Text("LOBO", fontWeight = FontWeight.Black, fontSize = 40.sp, color = Laranja, lineHeight = 40.sp)
            Text("O seu mercado, sempre por perto!", color = CinzaTexto, fontSize = 15.sp)
            Spacer(Modifier.height(20.dp))

            Bloco(
                "Nossa história",
                "O Mercado Lobo nasceu como um mercado de bairro, com a ideia de oferecer produtos de qualidade, " +
                    "preço justo e atendimento próximo. Como o lobo, valorizamos a força da matilha: " +
                    "clientes, colaboradores e fornecedores caminhando juntos.",
            )
            Bloco(
                "Nossa missão",
                "Facilitar o dia a dia das famílias, mostrando de forma clara os preços e as promoções da loja " +
                    "para que você planeje suas compras antes de sair de casa.",
            )
            Bloco(
                "Este aplicativo",
                "Funciona como uma vitrine digital: catálogo de produtos, preços e promoções atualizados. " +
                    "As compras continuam sendo feitas presencialmente na loja.",
            )

            Spacer(Modifier.height(8.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CinzaFundo).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Contato(Icons.Filled.LocationOn, "Rua dos Lobos, 123 — São Paulo/SP")
                Contato(Icons.Filled.AccessTime, "Seg a Sáb: 7h às 22h • Dom: 8h às 14h")
                Contato(Icons.Filled.Phone, "(11) 4002-8922")
                Contato(Icons.Filled.Email, "contato@mercadolobo.com.br")
            }

            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Preto).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.School, contentDescription = null, tint = Laranja, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Projeto acadêmico", color = Branco, fontWeight = FontWeight.Bold)
                    Text(
                        "Sistemas de Informação — Centro Universitário Senac\nDesenvolvido por João Vitor Freire do Nascimento",
                        color = Branco.copy(alpha = 0.85f), fontSize = 13.sp,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Feito com ", color = CinzaTexto, fontSize = 12.sp)
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = Laranja, modifier = Modifier.size(14.dp))
                Text(" em Kotlin • Versão 1.0", color = CinzaTexto, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun Bloco(titulo: String, texto: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(titulo, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Preto)
        Spacer(Modifier.height(4.dp))
        Text(texto, color = CinzaTexto, fontSize = 15.sp, lineHeight = 22.sp)
    }
}

@Composable
private fun Contato(icone: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icone, contentDescription = null, tint = Laranja)
        Spacer(Modifier.width(12.dp))
        Text(texto, color = Preto, fontSize = 14.sp)
    }
}
