package com.example.recoverydocuments

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeActivity : BaseProtectedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val tvUserName = findViewById<TextView>(R.id.tvUserName)
        val tvSaldo = findViewById<TextView>(R.id.tvSaldo)
        val btnIrRegistrar = findViewById<Button>(R.id.btnIrRegistrar)
        val btnIrBuscar = findViewById<Button>(R.id.btnIrBuscar)
        val btnRetirarSaldo = findViewById<Button>(R.id.btnRetirarSaldo)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        // Mostrar los datos guardados
        tvUserName.text = SessionManager.nombreUsuario ?: "Usuario"
        tvSaldo.text = "$ ${SessionManager.saldo}"

        btnIrRegistrar.setOnClickListener {
            startActivity(Intent(this, RegistrarHallazgoActivity::class.java))
        }

        btnIrBuscar.setOnClickListener {
            startActivity(Intent(this, BuscarDocumentoActivity::class.java))
        }

        btnRetirarSaldo.setOnClickListener {
            mostrarDialogoRetiro()
        }

        btnCerrarSesion.setOnClickListener {
            SessionManager.token = null
            SessionManager.userId = null
            SessionManager.nombreUsuario = null
            SessionManager.saldo = 0.0
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        actualizarDatosUsuario()
    }

    private fun actualizarDatosUsuario() {
        val token = "Bearer ${SessionManager.token}"
        RetrofitClient.instance.getSaldo(token).enqueue(object : Callback<SaldoResponse> {
            override fun onResponse(call: Call<SaldoResponse>, response: Response<SaldoResponse>) {
                if (response.isSuccessful) {
                    val nuevoSaldo = response.body()?.saldo ?: 0.0
                    SessionManager.saldo = nuevoSaldo
                    findViewById<TextView>(R.id.tvSaldo).text = "$ $nuevoSaldo"
                }
            }
            override fun onFailure(call: Call<SaldoResponse>, t: Throwable) {
                Toast.makeText(this@HomeActivity, "Error actualizando saldo", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun mostrarDialogoRetiro() {
        Toast.makeText(this, "Módulo de retiro en construcción", Toast.LENGTH_SHORT).show()
    }
}