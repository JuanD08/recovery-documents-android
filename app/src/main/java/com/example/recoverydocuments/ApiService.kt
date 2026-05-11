package com.example.recoverydocuments

import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("api/auth/register")
    fun registro(@Body request: RegisterRequest): Call<Void>

    @GET("api/documentos/historial")
    fun getHistorial(@Header("Authorization") token: String): Call<HistorialResponse>

    @POST("api/documentos")
    fun registrarHallazgo(@Header("Authorization") token: String, @Body request: DocumentoRequest): Call<Void>

    @POST("api/documentos/buscar")
    fun buscarMiDocumento(@Header("Authorization") token: String, @Body request: BuscarRequest): Call<BuscarResponse>

    @POST("api/usuarios/retiro")
    fun solicitarRetiro(@Header("Authorization") token: String, @Body request: RetiroRequest): Call<Void>

    // NUEVO: Ruta para consultar el saldo real
    @GET("api/usuarios/saldo")
    fun getSaldo(@Header("Authorization") token: String): Call<SaldoResponse>
}