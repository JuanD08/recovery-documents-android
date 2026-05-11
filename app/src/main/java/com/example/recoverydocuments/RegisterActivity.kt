package com.example.recoverydocuments

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etNombre = findViewById<EditText>(R.id.etNombreReg)
        val etEmail = findViewById<EditText>(R.id.etEmailReg)
        val etPassword = findViewById<EditText>(R.id.etPasswordReg)
        val etTelefono = findViewById<EditText>(R.id.etTelefonoReg)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val tvIrLogin = findViewById<TextView>(R.id.tvIrLogin)

        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()

            // 1. VALIDACIÓN: Campos obligatorios
            if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || telefono.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // 2. VALIDACIÓN: Teléfono exacto de 10 dígitos (Colombia)
            if (telefono.length != 10) {
                etTelefono.error = "El número debe tener exactamente 10 dígitos"
                etTelefono.requestFocus()
                return@setOnClickListener
            }

            // Si pasa los filtros, se arma la petición
            val request = RegisterRequest(nombre, email, password, telefono)

            Toast.makeText(this, "Registrando usuario...", Toast.LENGTH_SHORT).show()

            RetrofitClient.instance.registro(request).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@RegisterActivity, "Registro exitoso", Toast.LENGTH_LONG).show()
                        finish() // Vuelve al login
                    } else {
                        Toast.makeText(this@RegisterActivity, "Error: El correo podría ya estar registrado", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@RegisterActivity, "Error de red: Revise su conexión", Toast.LENGTH_LONG).show()
                }
            })
        }

        tvIrLogin.setOnClickListener {
            finish()
        }
    }
}