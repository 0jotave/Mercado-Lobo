<p align="center">
  <img src="app/src/main/res/drawable/logo_mercado_lobo.png" width="200" alt="Mercado Lobo"/>
</p>

# 🐺 Mercado Lobo

**O seu mercado, sempre por perto!**

Aplicativo Android de **vitrine digital** para um supermercado: o cliente cria a conta, faz login e consulta o **catálogo de produtos, preços e promoções**. O projeto é acadêmico e **não tem carrinho, venda nem pagamento**. Os dados vêm de um **seed** pré-carregado no banco.

> Projeto acadêmico — Sistemas de Informação, Centro Universitário Senac.

---

## 🧰 Tecnologias

| Camada | Tecnologias |
|---|---|
| **App Android** (`app/`) | Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel (MVVM), Retrofit + Gson, OkHttp |
| **API** (`backend/`) | Kotlin, Ktor 2 (Netty), kotlinx.serialization, JWT (`ktor-server-auth-jwt`), BCrypt (`jbcrypt`) |
| **Banco de dados** | SQLite (arquivo único `backend/mercadolobo.db`) acessado com Exposed |

## 📁 Estrutura

```
Mercado-Lobo/
├── backend/                         API Ktor
│   ├── build.gradle.kts
│   ├── requests.http                testes prontos dos endpoints
│   └── src/main/kotlin/br/com/mercadolobo/
│       ├── Application.kt           sobe o servidor (porta 8080) e instala plugins
│       ├── database/                Tables.kt, DatabaseFactory.kt, Seed.kt
│       ├── models/Dtos.kt           objetos JSON
│       ├── routes/                  AuthRoutes.kt, CatalogoRoutes.kt
│       └── security/JwtConfig.kt    JWT + BCrypt
├── app/                             App Android (abrir esta pasta no Android Studio)
│   ├── build.gradle.kts
│   └── src/main/java/br/com/mercadolobo/app/
│       ├── MainActivity.kt          navegação e barra inferior
│       ├── data/                    Api.kt (Retrofit + sessão), Models.kt, ViewModels.kt
│       └── ui/                      theme/, components/, screens/
└── README.md
```

## 🗄️ Modelo de dados

- **usuarios**: id, nome, email (único), senha_hash (BCrypt), criado_em
- **categorias**: id, nome, icone
- **produtos**: id, nome, descricao, preco, imagem (emoji), unidade, categoria_id
- **promocoes**: id, produto_id, preco_promocional, percentual_desconto, validade, destaque

O seed cria **7 categorias**, **37 produtos** reais de mercado, **14 promoções** (com validade calculada a partir do dia em que o banco é criado) e o usuário de teste.

---

## ▶️ Como rodar o backend

Pré-requisito: **JDK 17 ou mais novo** (o do Android Studio serve).

```bash
cd backend
# Windows
gradlew.bat run
# Mac / Linux
./gradlew run
```

- A primeira execução baixa as dependências, o que leva alguns minutos.
- Quando aparecer `Responding at http://0.0.0.0:8080`, abra **http://localhost:8080** no navegador. A página deve mostrar *"API Mercado Lobo no ar! 🐺"*.
- O arquivo `backend/mercadolobo.db` é criado na primeira execução. Para **resetar os dados**, pare a API, apague esse arquivo e rode de novo.

> Alternativa: abra a pasta `backend/` no IntelliJ ou no Android Studio e rode a função `main` de `Application.kt`.

## 📱 Como rodar o app

1. Deixe o **backend rodando** (passo anterior).
2. No Android Studio: **File → Open** → selecione a pasta **`app/`** e aguarde o *Gradle Sync*.
3. Crie ou inicie um emulador (**Device Manager**, API 24 ou mais nova).
4. Clique em **Run ▶**.

O app acessa a API em `http://127.0.0.1:8080/`. Para o celular (ou emulador) enxergar a API do computador, rode **uma vez a cada conexão do aparelho**:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

### Rodando em celular físico (USB)
1. No celular: **Configurações → Sobre o telefone** → toque 7x em **Número da versão** (ativa o modo desenvolvedor).
2. **Configurações → Opções do desenvolvedor** → ative **Depuração USB**.
3. Conecte o cabo, aceite "Permitir depuração USB" no celular.
4. Rode o comando `adb reverse` acima e clique em **Run ▶** com o celular selecionado.

## 👤 Usuário de teste

| E-mail | Senha |
|---|---|
| `teste@mercadolobo.com` | `123456` |

Na tela de login, o botão **"Usar conta de teste"** preenche esses dados automaticamente.

---

## 🔌 Endpoints da API

Base: `http://localhost:8080` (no emulador: `http://10.0.2.2:8080`)

| Método | Rota | Auth | Descrição |
|---|---|---|---|
| GET | `/` | — | Status da API |
| POST | `/auth/register` | — | Cria conta `{ nome, email, senha }` e devolve `{ token, usuario }` |
| POST | `/auth/login` | — | Login `{ email, senha }` e devolve `{ token, usuario }` |
| GET | `/me` | 🔒 JWT | Dados do usuário logado |
| GET | `/categorias` | 🔒 JWT | Lista as categorias, com a quantidade de produtos de cada uma |
| GET | `/produtos?busca=&categoriaId=&somentePromocao=` | 🔒 JWT | Lista produtos com busca (ignora acentos) e filtro por categoria |
| GET | `/produtos/{id}` | 🔒 JWT | Detalhe de um produto |
| GET | `/promocoes` | 🔒 JWT | Produtos com promoção válida, do maior para o menor desconto |

Rotas 🔒 exigem o header `Authorization: Bearer <token>`. O token vale 24h.

**Segurança:**
- As senhas são salvas só como **hash BCrypt**, nunca em texto puro.
- O login devolve um **JWT** assinado com HMAC256.

Exemplo com `curl`:
```bash
curl -X POST http://localhost:8080/auth/login -H "Content-Type: application/json" \
     -d '{"email":"teste@mercadolobo.com","senha":"123456"}'
curl http://localhost:8080/promocoes -H "Authorization: Bearer SEU_TOKEN"
```

## 🖼️ Telas do app

1. **Início**: tela de abertura laranja com o logo e o botão *Começar*
2. **Login** e **Cadastro**: autenticação com JWT
3. **Home**: busca, banner de promoções, carrossel de categorias e de ofertas em destaque
4. **Categorias**: lista das categorias, cada uma com a quantidade de produtos
5. **Produtos**: grade com busca e filtro por categoria (chips)
6. **Detalhe do produto**: preço, preço promocional, % de desconto e validade
7. **Ofertas**: todas as promoções ativas
8. **Perfil**: dados do usuário e opção de sair
9. **Sobre nós**: história, missão e contato do mercado

## 🛠️ Problemas comuns

| Problema | Solução |
|---|---|
| App mostra "Não foi possível conectar à API" | Confirme que o backend está rodando e que http://localhost:8080 abre no navegador |
| `Address already in use` ao subir a API | Já existe outra API rodando na porta 8080. Feche o outro terminal |
| Gradle reclama da versão do Java | Em Android Studio → Settings → Build Tools → Gradle → Gradle JDK, escolha 17 ou 21 |
| `Permission denied: ./gradlew` (Mac/Linux) | `chmod +x gradlew` |
