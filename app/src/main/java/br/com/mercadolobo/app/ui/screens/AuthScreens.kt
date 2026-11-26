package br.com.mercadolobo.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import br.com.mercadolobo.app.ui.theme.CinzaTexto
import br.com.mercadolobo.app.ui.theme.Laranja
import br.com.mercadolobo.app.ui.theme.LaranjaClaro
import br.com.mercadolobo.app.ui.theme.Preto

// =============================================================== TELA DE INÍCIO (splash com logo)

@Composable
fun InicioScreen(onComecar: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Laranja)) {
        // Lobo gigante e transparente no fundo (efeito decorativo do mockup)
        Image(
            painter = painterResource(R.drawable.logo_lobo),
            contentDescription = null,
            modifier = Modifier.size(420.dp).align(Alignment.BottomStart).offset(x = (-120).dp, y = 120.dp).alpha(0.08f),
        )

        Column(
            Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Image(
                painter = painterResource(R.drawable.logo_mercado_lobo),
                contentDescription = "Logo Mercado Lobo",
                modifier = Modifier.fillMaxWidth(0.75f),
            )
            Spacer(Modifier.height(20.dp))
            Text(
                "O seu mercado,\nsempre por perto!",
                color = Preto,
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp,
            )
            Spacer(Modifier.weight(1.2f))
            Button(
                onClick = onComecar,
                shape = RoundedCornerShape(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Preto, contentColor = Branco),
                modifier = Modifier.fillMaxWidth().height(62.dp),
            ) {
                Text("Começar", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(12.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// =============================================================== Cabeçalho laranja das telas de login/cadastro

@Composable
private fun CabecalhoAuth(titulo: String, subtitulo: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(Laranja)
            .padding(top = 28.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(R.drawable.logo_lobo), contentDescription = "Logo", modifier = Modifier.size(96.dp))
        Spacer(Modifier.height(8.dp))
        Text("MERCADO LOBO", color = Preto, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(16.dp))
        Text(titulo, color = Branco, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        Text(subtitulo, color = Branco.copy(alpha = 0.9f), fontSize = 14.sp)
    }
}

@Composable
private fun Campo(
    valor: String,
    onValor: (String) -> Unit,
    rotulo: String,
    icone: ImageVector,
    senha: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
) {
    var mostrar by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(rotulo) },
        leadingIcon = { Icon(icone, contentDescription = null) },
        trailingIcon = if (senha) {
            {
                IconButton(onClick = { mostrar = !mostrar }) {
                    Icon(if (mostrar) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Mostrar senha")
                }
            }
        } else null,
        visualTransformation = if (senha && !mostrar) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (senha) KeyboardType.Password else teclado),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Laranja,
            unfocusedBorderColor = CinzaBorda,
            focusedLabelColor = Laranja,
            focusedLeadingIconColor = Laranja,
            cursorColor = Laranja,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CaixaErro(mensagem: String?) {
    if (mensagem != null) {
        Text(
            mensagem,
            color = Preto,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(LaranjaClaro).padding(12.dp),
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

    Column(Modifier.fillMaxSize().background(Branco).verticalScroll(rememberScrollState()).imePadding()) {
        CabecalhoAuth("Entrar", "Acesse as ofertas do seu mercado")

        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Campo(email, { email = it }, "E-mail", Icons.Filled.Email, teclado = KeyboardType.Email)
            Campo(senha, { senha = it }, "Senha", Icons.Filled.Lock, senha = true)
            CaixaErro(erro)
            BotaoLaranja("Entrar", onClick = { vm.login(email, senha, onLogado) }, carregando = carregando, modifier = Modifier.fillMaxWidth())

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Não tem conta?", color = CinzaTexto)
                TextButton(onClick = { vm.limparErro(); onCriarConta() }) {
                    Text("Criar conta", color = Laranja, fontWeight = FontWeight.Bold)
                }
            }

            // Atalho para a apresentação: preenche o usuário de teste do seed
            TextButton(
                onClick = { email = "teste@mercadolobo.com"; senha = "123456" },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("Usar conta de teste", color = CinzaTexto, fontSize = 13.sp)
            }
        }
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

    Column(Modifier.fillMaxSize().background(Branco).verticalScroll(rememberScrollState()).imePadding()) {
        CabecalhoAuth("Criar conta", "Cadastre-se para ver preços e promoções")

        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Campo(nome, { nome = it }, "Nome completo", Icons.Filled.Person)
            Campo(email, { email = it }, "E-mail", Icons.Filled.Email, teclado = KeyboardType.Email)
            Campo(senha, { senha = it }, "Senha (mín. 6 caracteres)", Icons.Filled.Lock, senha = true)
            Campo(confirmar, { confirmar = it }, "Confirmar senha", Icons.Filled.Lock, senha = true)
            CaixaErro(erro)
            BotaoLaranja(
                "Criar conta",
                onClick = { vm.cadastrar(nome, email, senha, confirmar, onCadastrado) },
                carregando = carregando,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Já tem conta?", color = CinzaTexto)
                TextButton(onClick = { vm.limparErro(); onVoltarLogin() }) {
                    Text("Entrar", color = Laranja, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
