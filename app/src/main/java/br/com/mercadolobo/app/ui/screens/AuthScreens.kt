package br.com.mercadolobo.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.mercadolobo.app.R
import br.com.mercadolobo.app.data.AuthViewModel
import br.com.mercadolobo.app.ui.components.BotaoLaranja
import br.com.mercadolobo.app.ui.theme.Branco
import br.com.mercadolobo.app.ui.theme.CinzaBorda
import br.com.mercadolobo.app.ui.theme.CinzaClaroTexto
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Espaco
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.LaranjaEscuro
import br.com.mercadolobo.app.ui.theme.Preto
import br.com.mercadolobo.app.ui.theme.Raio
import br.com.mercadolobo.app.ui.theme.VermelhoClaro
import br.com.mercadolobo.app.ui.theme.VermelhoErro

// =============================================================== TELA DE INÍCIO (abertura com o logo)

@Composable
fun InicioScreen(onComecar: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Laranja)) {
        // Lobo grande e translúcido ao fundo (textura da marca)
        Image(
            painter = painterResource(R.drawable.logo_lobo),
            contentDescription = null,
            modifier = Modifier.size(440.dp).align(Alignment.BottomEnd).offset(x = 140.dp, y = 110.dp).alpha(0.07f),
        )

        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Image(
                painter = painterResource(R.drawable.logo_mercado_lobo),
                contentDescription = "Mercado Lobo",
                modifier = Modifier.fillMaxWidth(0.72f),
            )
            Spacer(Modifier.height(Espaco.xxl))
            Text(
                "O seu mercado,\nsempre por perto!",
                color = Preto,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1.3f))

            Button(
                onClick = onComecar,
                shape = RoundedCornerShape(Raio.grande),
                colors = ButtonDefaults.buttonColors(containerColor = Preto, contentColor = Branco),
                modifier = Modifier.fillMaxWidth().height(60.dp),
            ) {
                Text("Começar", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(Espaco.md))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
            Spacer(Modifier.height(Espaco.md))
            Text("Preços e ofertas na palma da sua mão", color = Preto.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(Espaco.sm))
        }
    }
}

// =============================================================== Peças compartilhadas de login/cadastro

/** Logo + nome da marca, usados no topo das telas de acesso. */
@Composable
private fun MarcaCompacta() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.logo_lobo), contentDescription = "Mercado Lobo", modifier = Modifier.size(52.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text("MERCADO", color = Preto, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, letterSpacing = 2.sp)
            Text("LOBO", color = Laranja, fontWeight = FontWeight.Black, fontSize = 26.sp, lineHeight = 26.sp)
        }
    }
}

@Composable
private fun Campo(
    valor: String,
    onValor: (String) -> Unit,
    rotulo: String,
    icone: ImageVector,
    placeholder: String,
    senha: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
    ajuda: String? = null,
) {
    var mostrar by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = Preto, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = valor,
            onValueChange = onValor,
            placeholder = { Text(placeholder, color = CinzaClaroTexto) },
            leadingIcon = { Icon(icone, contentDescription = null) },
            trailingIcon = if (senha) {
                {
                    IconButton(onClick = { mostrar = !mostrar }) {
                        Icon(
                            if (mostrar) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (mostrar) "Ocultar senha" else "Mostrar senha",
                        )
                    }
                }
            } else null,
            visualTransformation = if (senha && !mostrar) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (senha) KeyboardType.Password else teclado,
                imeAction = ImeAction.Next,
            ),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge,
            shape = RoundedCornerShape(Raio.medio),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Laranja,
                unfocusedBorderColor = CinzaBorda,
                focusedLeadingIconColor = Laranja,
                unfocusedLeadingIconColor = CinzaTexto,
                focusedTrailingIconColor = CinzaTexto,
                unfocusedTrailingIconColor = CinzaTexto,
                focusedContainerColor = Branco,
                unfocusedContainerColor = Branco,
                cursorColor = Laranja,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (ajuda != null) {
            Spacer(Modifier.height(4.dp))
            Text(ajuda, style = MaterialTheme.typography.bodySmall, color = CinzaTexto)
        }
    }
}

@Composable
private fun CaixaErro(mensagem: String?) {
    if (mensagem != null) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(Raio.medio)).background(VermelhoClaro).padding(Espaco.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = VermelhoErro, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(Espaco.sm))
            Text(mensagem, color = VermelhoErro, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Rodapé "Pergunta? Ação" das telas de acesso. */
@Composable
private fun RodapeAcesso(pergunta: String, acao: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(pergunta, color = CinzaTexto, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.width(4.dp))
        Text(
            acao,
            color = LaranjaEscuro,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 8.dp),
        )
    }
}

// =============================================================== LOGIN

@Composable
fun LoginScreen(vm: AuthViewModel, onLogado: () -> Unit, onCriarConta: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }
    val carregando by vm.carregando.collectAsState()
    val erro by vm.erro.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .background(Branco)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(40.dp))
        MarcaCompacta()
        Spacer(Modifier.height(36.dp))

        Text("Bem-vindo de volta", style = MaterialTheme.typography.headlineSmall, color = Preto)
        Spacer(Modifier.height(6.dp))
        Text("Entre para ver os preços e as ofertas da semana.", style = MaterialTheme.typography.bodyLarge, color = CinzaTexto)
        Spacer(Modifier.height(28.dp))

        Column(verticalArrangement = Arrangement.spacedBy(Espaco.lg)) {
            Campo(email, { email = it }, "E-mail", Icons.Outlined.Email, "seuemail@exemplo.com", teclado = KeyboardType.Email)
            Campo(senha, { senha = it }, "Senha", Icons.Outlined.Lock, "Digite sua senha", senha = true)
            CaixaErro(erro)
        }

        Spacer(Modifier.height(Espaco.xxl))
        BotaoLaranja("Entrar", onClick = { vm.login(email, senha, onLogado) }, carregando = carregando, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(Espaco.lg))
        RodapeAcesso("Ainda não tem conta?", "Criar conta") { vm.limparErro(); onCriarConta() }
        Spacer(Modifier.height(32.dp))
    }
}

// =============================================================== CADASTRO

@Composable
fun CadastroScreen(vm: AuthViewModel, onCadastrado: () -> Unit, onVoltarLogin: () -> Unit) {
    var nome by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }
    var confirmar by rememberSaveable { mutableStateOf("") }
    val carregando by vm.carregando.collectAsState()
    val erro by vm.erro.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .background(Branco)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(Espaco.md))
        IconButton(onClick = { vm.limparErro(); onVoltarLogin() }, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Preto)
        }
        Spacer(Modifier.height(Espaco.sm))
        MarcaCompacta()
        Spacer(Modifier.height(28.dp))

        Text("Criar sua conta", style = MaterialTheme.typography.headlineSmall, color = Preto)
        Spacer(Modifier.height(6.dp))
        Text("Leva menos de um minuto e é gratuito.", style = MaterialTheme.typography.bodyLarge, color = CinzaTexto)
        Spacer(Modifier.height(Espaco.xxl))

        Column(verticalArrangement = Arrangement.spacedBy(Espaco.lg)) {
            Campo(nome, { nome = it }, "Nome completo", Icons.Outlined.Person, "Como devemos te chamar?")
            Campo(email, { email = it }, "E-mail", Icons.Outlined.Email, "seuemail@exemplo.com", teclado = KeyboardType.Email)
            Campo(senha, { senha = it }, "Senha", Icons.Outlined.Lock, "Crie uma senha", senha = true, ajuda = "Mínimo de 6 caracteres")
            Campo(confirmar, { confirmar = it }, "Confirmar senha", Icons.Outlined.Lock, "Repita a senha", senha = true)
            CaixaErro(erro)
        }

        Spacer(Modifier.height(Espaco.xxl))
        BotaoLaranja(
            "Criar conta",
            onClick = { vm.cadastrar(nome, email, senha, confirmar, onCadastrado) },
            carregando = carregando,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Espaco.lg))
        RodapeAcesso("Já tem conta?", "Entrar") { vm.limparErro(); onVoltarLogin() }
        Spacer(Modifier.height(32.dp))
    }
}
