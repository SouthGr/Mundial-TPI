package com.tupinc.mundialapp.data

import com.google.gson.Gson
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

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
