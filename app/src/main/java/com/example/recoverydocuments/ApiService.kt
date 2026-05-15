package com.example.recoverydocuments

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    // --- RUTAS DE AUTENTICACIÓN (AHORA SÍ COINCIDEN CON SU APP.JS) ---
    @POST("api/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("api/auth/register")
    fun registro(@Body request: RegisterRequest): Call<Void>

    @POST("api/auth/forgot-password")
    fun solicitarCodigoRecuperacion(@Body request: RecuperarRequest): Call<Void>

    @POST("api/auth/reset-password")
    fun restablecerPassword(@Body request: ResetPasswordRequest): Call<Void>

    @GET("api/usuarios/saldo")
    fun getSaldo(@Header("Authorization") token: String): Call<SaldoResponse>

    @POST("api/usuarios/retiro")
    fun solicitarRetiro(@Header("Authorization") token: String, @Body request: RetiroRequest): Call<Void>


    // --- RUTAS DE DOCUMENTOS ---
    @POST("api/documentos")
    fun registrarHallazgo(@Header("Authorization") token: String, @Body request: DocumentoRequest): Call<Void>

    @POST("api/documentos/buscar")
    fun buscarMiDocumento(@Header("Authorization") token: String, @Body request: BuscarRequest): Call<BuscarResponse>

    @GET("api/documentos/historial")
    fun getHistorial(@Header("Authorization") token: String): Call<HistorialResponse>

    // Ruta de fotos
    @GET("api/documentos/{id}/fotos")
    fun obtenerFotosDocumento(@Header("Authorization") token: String, @Path("id") id: Int): Call<FotosResponse>
}