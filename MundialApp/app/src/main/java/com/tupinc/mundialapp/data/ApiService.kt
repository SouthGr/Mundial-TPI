package com.tupinc.mundialapp.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {

    @GET("api/matches")
    suspend fun getPartidos(): List<Partido>

    @GET("api/matches/{id}")
    suspend fun getPartido(@Path("id") id: Int): Partido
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
