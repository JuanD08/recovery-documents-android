package com.example.recoverydocuments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class IntroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro)

        val btnComenzar = findViewById<Button>(R.id.btnComenzar)
        val btnVerPitch = findViewById<Button>(R.id.btnVerPitch)

        // LÓGICA DEL ENLACE AL PITCH
        btnVerPitch.setOnClickListener {
            // Reemplace este enlace con la URL real de su video en YouTube o Google Drive
            val urlPitch = "https://youtu.be/BZb1GsfpYkA?si=7oWlnzFWMw0Qgu8x"

            // Esto le dice a Android: "Abre esta URL con la app que corresponda (ej. YouTube)"
            val intentPitch = Intent(Intent.ACTION_VIEW, Uri.parse(urlPitch))
            startActivity(intentPitch)
        }

        // LÓGICA PARA ENTRAR A LA APP
        btnComenzar.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Cierra la intro para que no se pueda volver atrás con el botón de retroceso
        }
    }
}