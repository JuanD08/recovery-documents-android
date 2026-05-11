package com.example.recoverydocuments

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etNombre = findViewById<EditText>(R.id.etRegNombre)
        val etEmail = findViewById<EditText>(R.id.etRegEmail)
        val etTelefono = findViewById<EditText>(R.id.etRegTelefono)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val btnGuardar = findViewById<Button>(R.id.btnRegGuardar)
        val btnVolver = findViewById<Button>(R.id.btnRegVolver)

        btnGuardar.setOnClickListener {
            val nombreStr = etNombre.text.toString().trim()
            val emailStr = etEmail.text.toString().trim()
            val telefonoStr = etTelefono.text.toString().trim()
            val passStr = etPassword.text.toString().trim()

            if (nombreStr.isEmpty() || emailStr.isEmpty() || passStr.isEmpty()) {
                Toast.makeText(this, "Nombre, correo y contraseña son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = RegisterRequest(
                nombre = nombreStr,
                email = emailStr,
                password_hash = passStr,
                telefono = telefonoStr.ifEmpty { null }
            )

            RetrofitClient.instance.registro(request).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@RegisterActivity, "Registro exitoso. Ya puedes iniciar sesión.", Toast.LENGTH_LONG).show()
                        finish() // Cierra la pantalla y vuelve al login
                    } else {
                        Toast.makeText(this@RegisterActivity, "Error: Es posible que el correo ya exista", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@RegisterActivity, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                }
            })
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
}