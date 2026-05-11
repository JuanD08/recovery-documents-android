package com.example.recoverydocuments

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

open class BaseProtectedActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificamos si el usuario tiene una sesión activa (token)
        if (SessionManager.token.isNullOrEmpty()) {
            Toast.makeText(this, "Sesión expirada o inválida. Inicia sesión nuevamente.", Toast.LENGTH_LONG).show()

            // Lo devolvemos al Login y borramos el historial de navegación
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}