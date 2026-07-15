package com.tupinc.mundialapp.data

import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET("api/matches")
    suspend fun getPartidos(): List<Partido>

    @GET("api/matches/{id}")
    suspend fun getPartido(@Path("id") id: Int): Partido

    // ---- Autenticación ----

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun registrar(@Body request: RegistroRequest): AuthResponse

    // ---- Tickets (requieren token JWT, lo agrega el interceptor) ----

    @POST("api/tickets")
    suspend fun comprarTicket(@Body request: CompraTicketRequest): TicketDto

    @GET("api/tickets/user/{usuarioId}")
    suspend fun getTicketsDeUsuario(@Path("usuarioId") usuarioId: Int): List<TicketDto>
}

// Extrae el "mensaje" del JSON de error de la API (ej: credenciales inválidas)
fun mensajeDeError(e: Exception): String {
    if (e is HttpException) {
        try {
            val cuerpo = e.response()?.errorBody()?.string()
            val error = Gson().fromJson(cuerpo, ErrorResponse::class.java)
            if (!error?.mensaje.isNullOrBlank()) return error!!.mensaje!!
        } catch (_: Exception) {
        }
        return "Error del servidor (HTTP ${e.code()})."
    }
    return "No se pudo conectar con el servidor."
}

object ApiClient {

    // 10.0.2.2 es la IP con la que el EMULADOR ve al localhost de tu PC.
    // Para probar en un celular físico: correr "ngrok http 5046" y reemplazar
    // esta URL por la HTTPS que genera ngrok (ej: "https://xxxx.ngrok-free.app/").
    private const val BASE_URL = "http://10.0.2.2:5046/"

    private var sesion: SesionManager? = null

    // Debe llamarse una vez al iniciar la app (MainActivity.onCreate)
    fun inicializar(sesionManager: SesionManager) {
        sesion = sesionManager
    }

    val api: ApiService by lazy {
        // Interceptor: si hay sesión iniciada, adjunta el token JWT
        // en la cabecera Authorization de todas las peticiones.
        val cliente = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = sesion?.token
                val request = if (token != null) {
                    chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer $token")
                        .build()
                } else {
                    chain.request()
                }
                chain.proceed(request)
            }
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
