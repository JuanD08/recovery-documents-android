package com.example.recoverydocuments

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class RegistrarHallazgoActivity : BaseProtectedActivity() {

    private var imagenFrontalBase64: String? = null
    private var imagenTraseraBase64: String? = null
    private var esFrontal = true
    private var fotoUri: Uri? = null

    private lateinit var btnFrontal: Button
    private lateinit var btnTrasera: Button
    private lateinit var switchRec: Switch

    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) abrirCamara() else Toast.makeText(this, "Se requiere permiso de cámara", Toast.LENGTH_LONG).show()
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) fotoUri?.let { procesarImagenSeleccionada(it) }
    }

    private val pickFromGalleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) result.data?.data?.let { procesarImagenSeleccionada(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registrar_hallazgo)

        val spinnerTipo = findViewById<Spinner>(R.id.spinnerTipoReg)
        val etNumero = findViewById<EditText>(R.id.etNumReg)
        val etExp = findViewById<EditText>(R.id.etExpReg)
        val etNac = findViewById<EditText>(R.id.etNacReg)
        val etUbicacion = findViewById<EditText>(R.id.etUbicacionReg)
        switchRec = findViewById(R.id.switchRecompensa)

        btnFrontal = findViewById(R.id.btnFotoFrontal)
        btnTrasera = findViewById(R.id.btnFotoTrasera)
        val btnOtro = findViewById<Button>(R.id.btnSubirOtro)
        val btnFinalizar = findViewById<Button>(R.id.btnSubirFinalizar)

        spinnerTipo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, arrayOf("Cédula de Ciudadanía", "Tarjeta de Identidad", "Pasaporte", "Licencia de Conducción"))

        etExp.apply { isFocusable = false; isClickable = true; setOnClickListener { mostrarCalendario(this) } }
        etNac.apply { isFocusable = false; isClickable = true; setOnClickListener { mostrarCalendario(this) } }

        btnFrontal.setOnClickListener { esFrontal = true; mostrarDialogoSeleccionImagen() }
        btnTrasera.setOnClickListener { esFrontal = false; mostrarDialogoSeleccionImagen() }

        // AQUÍ ESTÁ LA MAGIA: Lo convertimos en una función local para poder usar "return" limpio
        fun enviarDatos(finalizar: Boolean) {
            val num = etNumero.text.toString().trim()
            val exp = etExp.text.toString().trim()
            val nac = etNac.text.toString().trim()
            val ubi = etUbicacion.text.toString().trim()
            val tipo = spinnerTipo.selectedItem.toString()

            // 1. VALIDACIÓN: Campos de texto llenos
            if (num.isEmpty() || exp.isEmpty() || nac.isEmpty() || ubi.isEmpty()) {
                Toast.makeText(this@RegistrarHallazgoActivity, "Debe llenar todos los campos de texto", Toast.LENGTH_LONG).show()
                return // Sale de la función sin error
            }

            // 2. VALIDACIÓN INTELIGENTE: Longitud del documento
            if (!validarDocumento(tipo, num)) {
                etNumero.error = "Longitud no válida para $tipo"
                etNumero.requestFocus()
                return // Sale de la función sin error
            }

            // 3. VALIDACIÓN: Fotos Obligatorias
            if (imagenFrontalBase64 == null || imagenTraseraBase64 == null) {
                Toast.makeText(this@RegistrarHallazgoActivity, "Es obligatorio subir las dos fotografías del documento", Toast.LENGTH_LONG).show()
                return // Sale de la función sin error
            }

            Toast.makeText(this@RegistrarHallazgoActivity, "Subiendo documento seguro...", Toast.LENGTH_SHORT).show()
            val request = DocumentoRequest(tipo, num, exp, nac, ubi, imagenFrontalBase64, imagenTraseraBase64, switchRec.isChecked)

            RetrofitClient.instance.registrarHallazgo("Bearer ${SessionManager.token}", request).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@RegistrarHallazgoActivity, "Guardado exitosamente", Toast.LENGTH_SHORT).show()
                        if (finalizar) finish() else limpiarFormulario(etNumero, etExp, etNac, etUbicacion)
                    } else {
                        Toast.makeText(this@RegistrarHallazgoActivity, "Error en el servidor: " + response.code(), Toast.LENGTH_LONG).show()
                    }
                }
                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@RegistrarHallazgoActivity, "Error de red", Toast.LENGTH_SHORT).show()
                }
            })
        }

        btnOtro.setOnClickListener { enviarDatos(false) }
        btnFinalizar.setOnClickListener { enviarDatos(true) }
    }

    private fun validarDocumento(tipo: String, numero: String): Boolean {
        return when (tipo) {
            "Cédula de Ciudadanía", "Tarjeta de Identidad", "Licencia de Conducción" -> numero.length in 8..10
            "Pasaporte" -> numero.length in 6..15
            else -> numero.isNotEmpty()
        }
    }

    private fun mostrarCalendario(editText: EditText) {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            val mes = if (m + 1 < 10) "0${m + 1}" else "${m + 1}"
            val dia = if (d < 10) "0$d" else "$d"
            editText.setText("$y-$mes-$dia")
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun mostrarDialogoSeleccionImagen() {
        AlertDialog.Builder(this).setTitle("Seleccionar Imagen")
            .setItems(arrayOf("Tomar Foto (Cámara)", "Elegir de Galería")) { _, which ->
                if (which == 0) verificarPermisoCamaraYAbir() else pickFromGalleryLauncher.launch(Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" })
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun verificarPermisoCamaraYAbir() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) abrirCamara()
        else requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun abrirCamara() {
        val file = File.createTempFile("JPEG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}_", ".jpg", cacheDir)
        fotoUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        takePictureLauncher.launch(fotoUri)
    }

    private fun procesarImagenSeleccionada(uri: Uri) {
        try {
            val base64 = convertirUriABase64Optimizado(uri)
            if (esFrontal) {
                imagenFrontalBase64 = base64; btnFrontal.text = "Frontal ✓"; btnFrontal.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            } else {
                imagenTraseraBase64 = base64; btnTrasera.text = "Trasera ✓"; btnTrasera.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            }
        } catch (e: Exception) {}
    }

    private fun convertirUriABase64Optimizado(uri: Uri): String {
        var scale = 1
        BitmapFactory.Options().apply {
            inJustDecodeBounds = true; BitmapFactory.decodeStream(contentResolver.openInputStream(uri), null, this)
        }.also {
            while (it.outWidth / scale / 2 >= 500 && it.outHeight / scale / 2 >= 500) scale *= 2
        }
        val out = ByteArrayOutputStream()
        BitmapFactory.decodeStream(contentResolver.openInputStream(uri), null, BitmapFactory.Options().apply { inSampleSize = scale })?.compress(Bitmap.CompressFormat.JPEG, 30, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    private fun limpiarFormulario(etNumero: EditText, etExp: EditText, etNac: EditText, etUbi: EditText) {
        etNumero.text.clear(); etExp.text.clear(); etNac.text.clear(); etUbi.text.clear()
        switchRec.isChecked = false
        imagenFrontalBase64 = null; imagenTraseraBase64 = null
        btnFrontal.text = "Foto Frontal"; btnFrontal.setBackgroundColor(ContextCompat.getColor(this, R.color.grayOxford))
        btnTrasera.text = "Foto Trasera"; btnTrasera.setBackgroundColor(ContextCompat.getColor(this, R.color.grayOxford))
    }
}