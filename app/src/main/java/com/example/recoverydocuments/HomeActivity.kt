package com.example.recoverydocuments

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeActivity : BaseProtectedActivity() {

    private lateinit var tvSaldo: TextView
    private lateinit var rvHistorial: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val tvUserName = findViewById<TextView>(R.id.tvHomeUserName)
        tvSaldo = findViewById<TextView>(R.id.tvHomeSaldo)
        rvHistorial = findViewById<RecyclerView>(R.id.rvHistorial)
        rvHistorial.layoutManager = LinearLayoutManager(this)

        val btnIrRegistrar = findViewById<Button>(R.id.btnIrRegistrar)
        val btnIrBuscar = findViewById<Button>(R.id.btnIrBuscar)
        val btnRetirarSaldo = findViewById<Button>(R.id.btnRetirarSaldo)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        tvUserName.text = SessionManager.nombreUsuario ?: "Usuario"
        tvSaldo.text = "$ ${SessionManager.saldo}"

        btnIrRegistrar.setOnClickListener { startActivity(Intent(this, RegistrarHallazgoActivity::class.java)) }
        btnIrBuscar.setOnClickListener { startActivity(Intent(this, BuscarDocumentoActivity::class.java)) }
        btnRetirarSaldo.setOnClickListener { mostrarDialogoRetiro() }

        btnCerrarSesion.setOnClickListener {
            SessionManager.token = null
            startActivity(Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }
    }

    // MAGIA: Esto se ejecuta cada vez que usted vuelve a esta pantalla (ej. tras registrar un documento)
    override fun onResume() {
        super.onResume()
        actualizarDatosUsuario()
        cargarHistorial()
    }

    private fun actualizarDatosUsuario() {
        val token = "Bearer ${SessionManager.token}"
        RetrofitClient.instance.getSaldo(token).enqueue(object : Callback<SaldoResponse> {
            override fun onResponse(call: Call<SaldoResponse>, response: Response<SaldoResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val nuevoSaldo = response.body()!!.saldo
                    SessionManager.saldo = nuevoSaldo
                    tvSaldo.text = "$ $nuevoSaldo"
                }
            }
            override fun onFailure(call: Call<SaldoResponse>, t: Throwable) {}
        })
    }

    private fun cargarHistorial() {
        val token = "Bearer ${SessionManager.token}"
        RetrofitClient.instance.getHistorial(token).enqueue(object : Callback<HistorialResponse> {
            override fun onResponse(call: Call<HistorialResponse>, response: Response<HistorialResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val adapter = HistorialAdapter(response.body()!!.historial)
                    rvHistorial.adapter = adapter
                }
            }
            override fun onFailure(call: Call<HistorialResponse>, t: Throwable) {}
        })
    }

    private fun mostrarDialogoRetiro() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Retirar Fondos")

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        val inputMonto = EditText(this).apply { hint = "Monto a retirar (Ej. 20000)"; inputType = InputType.TYPE_CLASS_NUMBER }
        val spinnerEntidad = Spinner(this).apply { adapter = ArrayAdapter(this@HomeActivity, android.R.layout.simple_spinner_dropdown_item, arrayOf("Nequi", "Daviplata")); setPadding(0, 30, 0, 30) }
        val inputCuenta = EditText(this).apply { hint = "Número de cuenta celular"; inputType = InputType.TYPE_CLASS_PHONE }

        layout.addView(inputMonto)
        layout.addView(spinnerEntidad)
        layout.addView(inputCuenta)
        builder.setView(layout)

        builder.setPositiveButton("Confirmar Retiro") { _, _ ->
            val montoStr = inputMonto.text.toString()
            val cuenta = inputCuenta.text.toString()
            if (montoStr.isNotEmpty() && cuenta.isNotEmpty()) procesarRetiro(montoStr.toDouble(), spinnerEntidad.selectedItem.toString(), cuenta)
            else Toast.makeText(this, "Llene todos los campos", Toast.LENGTH_SHORT).show()
        }
        builder.setNegativeButton("Cancelar", null)
        builder.show()
    }

    private fun procesarRetiro(monto: Double, entidad: String, cuenta: String) {
        val token = "Bearer ${SessionManager.token}"
        RetrofitClient.instance.solicitarRetiro(token, RetiroRequest(monto, "Retiro hacia $entidad: $cuenta")).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@HomeActivity, "Retiro solicitado exitosamente", Toast.LENGTH_LONG).show()
                    actualizarDatosUsuario() // Refresca saldo tras retirar
                } else Toast.makeText(this@HomeActivity, "Saldo insuficiente", Toast.LENGTH_LONG).show()
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {}
        })
    }
}