package com.example.recoverydocuments

import android.os.Bundle
import android.transition.TransitionManager
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordActivity : AppCompatActivity() {

    private var emailGuardado = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val root = findViewById<ViewGroup>(android.R.id.content)
        val llFaseCorreo = findViewById<LinearLayout>(R.id.llFaseCorreo)
        val llFaseCodigo = findViewById<LinearLayout>(R.id.llFaseCodigo)

        val etEmail = findViewById<EditText>(R.id.etEmailRecuperar)
        val btnPedirCodigo = findViewById<Button>(R.id.btnPedirCodigo)

        val etCodigoOtp = findViewById<EditText>(R.id.etCodigoOtp)
        val etNuevaPassword = findViewById<EditText>(R.id.etNuevaPassword)
        val btnCambiarPassword = findViewById<Button>(R.id.btnCambiarPassword)

        // BOTÓN 1: Pide el código al servidor
        btnPedirCodigo.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Por favor ingresa tu correo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = RecuperarRequest(email)
            Toast.makeText(this, "Buscando usuario...", Toast.LENGTH_SHORT).show()

            RetrofitClient.instance.solicitarCodigoRecuperacion(request).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        emailGuardado = email // Guardamos el correo para el paso 2
                        Toast.makeText(this@ForgotPasswordActivity, "Código generado en el servidor", Toast.LENGTH_LONG).show()

                        // Ocultar paso 1, mostrar paso 2 con animación
                        TransitionManager.beginDelayedTransition(root)
                        llFaseCorreo.visibility = View.GONE
                        llFaseCodigo.visibility = View.VISIBLE
                    } else {
                        Toast.makeText(this@ForgotPasswordActivity, "Error: Correo no encontrado", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@ForgotPasswordActivity, "Error de red", Toast.LENGTH_SHORT).show()
                }
            })
        }

        // BOTÓN 2: Envía el código y la nueva clave
        btnCambiarPassword.setOnClickListener {
            val codigo = etCodigoOtp.text.toString().trim()
            val nuevaClave = etNuevaPassword.text.toString().trim()

            if (codigo.length != 6 || nuevaClave.isEmpty()) {
                Toast.makeText(this, "Ingresa el código de 6 dígitos y la nueva clave", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = ResetPasswordRequest(emailGuardado, codigo, nuevaClave)
            Toast.makeText(this, "Actualizando contraseña...", Toast.LENGTH_SHORT).show()

            RetrofitClient.instance.restablecerPassword(request).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@ForgotPasswordActivity, "¡Contraseña actualizada exitosamente!", Toast.LENGTH_LONG).show()
                        finish() // Cierra esta pantalla y vuelve al login
                    } else {
                        Toast.makeText(this@ForgotPasswordActivity, "Código incorrecto o expirado", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@ForgotPasswordActivity, "Error de red", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}