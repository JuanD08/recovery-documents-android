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

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etEmail = findViewById<EditText>(R.id.etLoginEmail)
        val etPassword = findViewById<EditText>(R.id.etLoginPassword)
        val btnIngresar = findViewById<Button>(R.id.btnLoginIngresar)
        val tvIrRegistro = findViewById<TextView>(R.id.tvLoginIrRegistro)

        btnIngresar.setOnClickListener {
            val emailStr = etEmail.text.toString().trim()
            val passStr = etPassword.text.toString().trim()

            if (emailStr.isEmpty() || passStr.isEmpty()) {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Usamos password_hash porque así lo definimos en Models.kt mapeando tu BD
            val request = LoginRequest(email = emailStr, password_hash = passStr)
            Toast.makeText(this, "Conectando al servidor...", Toast.LENGTH_SHORT).show()

            RetrofitClient.instance.login(request).enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val respuesta = response.body()!!

                        // Guardamos los datos de la sesión para toda la app
                        SessionManager.token = respuesta.token
                        SessionManager.nombreUsuario = respuesta.usuario?.nombre
                        SessionManager.saldo = respuesta.usuario?.saldo ?: 0.0

                        Toast.makeText(this@MainActivity, "¡Bienvenido ${SessionManager.nombreUsuario}!", Toast.LENGTH_SHORT).show()

                        // Redirigir al Home (Esta pantalla la crearemos en el siguiente paso)
                        val intent = Intent(this@MainActivity, HomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@MainActivity, "Credenciales incorrectas", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    Toast.makeText(this@MainActivity, "Error de conexión con el servidor (Docker)", Toast.LENGTH_LONG).show()
                }
            })
        }

        tvIrRegistro.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}