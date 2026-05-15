package com.example.recoverydocuments

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // IMPORTANTE: Asegúrese de que tenga http:// al inicio, el puerto :3000 y el / al final.
    // Ejemplo: "http://192.168.43.55:3000/"
    private const val BASE_URL = "http://172.20.10.2:3000/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}