package com.example.recoverydocuments

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ForgotPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val etEmail = findViewById<EditText>(R.id.etForgotEmail)
        val btnEnviar = findViewById<Button>(R.id.btnForgotEnviar)
        val btnVolver = findViewById<Button>(R.id.btnForgotVolver)

        btnEnviar.setOnClickListener {
            val emailStr = etEmail.text.toString().trim()

            if (emailStr.isEmpty()) {
                Toast.makeText(this, "Por favor, ingresa tu correo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Aquí luego conectaremos con el endpoint de OTP de su backend
            Toast.makeText(this, "Instrucciones enviadas a $emailStr", Toast.LENGTH_LONG).show()
            finish()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
}