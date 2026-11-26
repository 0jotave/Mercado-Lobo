package br.com.mercadolobo.app.data

import android.content.Context
import br.com.mercadolobo.app.BuildConfig
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Endpoints da API Ktor. */
interface MercadoLoboApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun cadastrar(@Body body: CadastroRequest): AuthResponse

    @GET("me")
    suspend fun me(): Usuario

    @GET("categorias")
    suspend fun categorias(): List<Categoria>

    @GET("produtos")
    suspend fun produtos(
        @Query("busca") busca: String? = null,
        @Query("categoriaId") categoriaId: Int? = null,
    ): List<Produto>

    @GET("produtos/{id}")
    suspend fun produto(@Path("id") id: Int): Produto

    @GET("promocoes")
    suspend fun promocoes(): List<Produto>
}

/** Guarda o token JWT e os dados do usuário no aparelho (SharedPreferences). */
object Sessao {
    private const val PREFS = "sessao_mercado_lobo"
    private lateinit var appContext: Context

    fun init(context: Context) { appContext = context.applicationContext }

    private val prefs get() = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    val token: String? get() = prefs.getString("token", null)
    val logado: Boolean get() = token != null

    val usuario: Usuario?
        get() = prefs.getString("usuario", null)?.let { Gson().fromJson(it, Usuario::class.java) }

    fun salvar(auth: AuthResponse) {
        prefs.edit().putString("token", auth.token).putString("usuario", Gson().toJson(auth.usuario)).apply()
    }

    fun sair() { prefs.edit().clear().apply() }
}

/** Cria o Retrofit uma única vez. Todo request leva o header "Authorization: Bearer <token>". */
object ApiClient {
    val api: MercadoLoboApi by lazy {
        val log = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                Sessao.token?.let { req.addHeader("Authorization", "Bearer $it") }
                chain.proceed(req.build())
            }
            .addInterceptor(log)
            .build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MercadoLoboApi::class.java)
    }
}

/** Transforma qualquer erro em uma mensagem amigável em português. */
fun mensagemDeErro(e: Throwable): String = when (e) {
    is HttpException -> {
        val corpo = e.response()?.errorBody()?.string()
        val msg = runCatching { Gson().fromJson(corpo, ErroResponse::class.java)?.mensagem }.getOrNull()
        msg ?: "Erro ${e.code()} na API."
    }
    is IOException -> "Não foi possível conectar à API. Verifique se o backend está rodando (porta 8080)."
    else -> e.message ?: "Erro inesperado."
}
