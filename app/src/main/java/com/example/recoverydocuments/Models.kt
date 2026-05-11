package com.example.recoverydocuments

data class LoginRequest(val email: String, val password_hash: String)
data class RegisterRequest(val nombre: String, val email: String, val password_hash: String, val telefono: String?)
data class LoginResponse(val message: String, val token: String, val usuario: Usuario?)
data class Usuario(val id: Int, val nombre: String, val email: String, val saldo: Double, val cuenta_billetera: String?)

data class DocumentoRequest(val tipo_documento: String, val numero_documento: String, val fecha_expedicion: String, val fecha_nacimiento: String, val ubicacion_entrega: String, val imagen_frontal: String?, val imagen_trasera: String?, val ofrece_recompensa: Boolean)

// EL SEGURO ANTI-CRASH: Ahora sí incluye la ubicación para que Kotlin no llore
data class DocumentoResponse(
    val id: Int?,
    val tipo_documento: String?,
    val numero_documento: String?,
    val fecha_hallazgo: String?,
    val ofrece_recompensa: Int?,
    val ubicacion_entrega: String? // <-- ESTA ERA LA FICHA QUE FALTABA
)

data class BuscarRequest(val tipo_documento: String, val numero_documento: String, val fecha_expedicion: String, val fecha_nacimiento: String)
data class BuscarResponse(val message: String, val documento: DocumentoResponse?)
data class HistorialResponse(val message: String, val historial: List<DocumentoResponse>)
data class RetiroRequest(val monto: Double, val descripcion: String)
data class SaldoResponse(val saldo: Double)