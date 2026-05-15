package com.example.recoverydocuments

import android.app.DatePickerDialog
import android.graphics.BitmapFactory
import android.os.Bundle
import android.transition.TransitionManager
import android.util.Base64
import android.view.View
import android.view.ViewGroup
import android.widget.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar

class BuscarDocumentoActivity : BaseProtectedActivity() {

    private var documentoIdEncontrado: Int? = null
    private var ubicacionEntrega: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buscar_documento)

        val llContenedor = findViewById<ViewGroup>(R.id.llContenedorPrincipal)
        val llFormulario = findViewById<LinearLayout>(R.id.llFormularioBusqueda)
        val llResultados = findViewById<LinearLayout>(R.id.llResultadosDinamicos)
        val llPlanes = findViewById<LinearLayout>(R.id.llSelectorPlanes)

        val spinnerTipo = findViewById<Spinner>(R.id.spinnerTipoDocBuscar)
        val etNumero = findViewById<EditText>(R.id.etNumDocBuscar)
        val etExpedicion = findViewById<EditText>(R.id.etFechaExpBuscar)
        val etNacimiento = findViewById<EditText>(R.id.etFechaNacBuscar)
        val btnBuscar = findViewById<Button>(R.id.btnBuscarDoc)

        val secUbicacion = findViewById<LinearLayout>(R.id.sectionUbicacion)
        val secFotos = findViewById<LinearLayout>(R.id.sectionFotos)
        val secEnvio = findViewById<LinearLayout>(R.id.sectionEnvio)
        val tvUbi = findViewById<TextView>(R.id.tvUbicacionResultado)
        val ivFrontal = findViewById<ImageView>(R.id.ivFotoFrontalResult)
        val ivTrasera = findViewById<ImageView>(R.id.ivFotoTraseraResult)
        val btnFinalizar = findViewById<Button>(R.id.btnFinalizarProceso)

        val tipos = arrayOf("Cédula de Ciudadanía", "Tarjeta de Identidad", "Pasaporte", "Licencia de Conducción")
        spinnerTipo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, tipos)

        etExpedicion.setOnClickListener { mostrarCalendario(etExpedicion) }
        etNacimiento.setOnClickListener { mostrarCalendario(etNacimiento) }

        btnBuscar.setOnClickListener {
            val num = etNumero.text.toString().trim()
            val exp = etExpedicion.text.toString().trim()
            val nac = etNacimiento.text.toString().trim()
            val tipo = spinnerTipo.selectedItem.toString()

            if (num.isEmpty() || exp.isEmpty() || nac.isEmpty()) {
                Toast.makeText(this, "Por seguridad, debe llenar todos los datos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!validarDocumento(tipo, num)) {
                etNumero.error = "Longitud no válida para $tipo"
                etNumero.requestFocus()
                return@setOnClickListener
            }

            val request = BuscarRequest(tipo, num, exp, nac)
            val token = "Bearer ${SessionManager.token}"

            Toast.makeText(this, "Validando datos en el servidor...", Toast.LENGTH_SHORT).show()

            RetrofitClient.instance.buscarMiDocumento(token, request).enqueue(object : Callback<BuscarResponse> {
                override fun onResponse(call: Call<BuscarResponse>, response: Response<BuscarResponse>) {
                    if (response.isSuccessful) {
                        val doc = response.body()?.documento
                        documentoIdEncontrado = doc?.id
                        ubicacionEntrega = doc?.ubicacion_entrega ?: "Punto de recolección central"

                        TransitionManager.beginDelayedTransition(llContenedor)
                        llFormulario.visibility = View.GONE
                        llResultados.visibility = View.VISIBLE
                    } else if (response.code() == 404) {
                        Toast.makeText(this@BuscarDocumentoActivity, "Aún no han reportado tu documento.", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@BuscarDocumentoActivity, "Error en el servidor: Código ${response.code()}", Toast.LENGTH_LONG).show()
                    }
                }
                override fun onFailure(call: Call<BuscarResponse>, t: Throwable) {
                    Toast.makeText(this@BuscarDocumentoActivity, "Problema de red: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
        }

        findViewById<Button>(R.id.btnPlanBasico).setOnClickListener {
            TransitionManager.beginDelayedTransition(llContenedor)
            llPlanes.visibility = View.GONE; secUbicacion.visibility = View.VISIBLE; tvUbi.text = ubicacionEntrega; btnFinalizar.visibility = View.VISIBLE
        }

        findViewById<Button>(R.id.btnPlanEstandar).setOnClickListener {
            TransitionManager.beginDelayedTransition(llContenedor)
            llPlanes.visibility = View.GONE; secUbicacion.visibility = View.VISIBLE; secFotos.visibility = View.VISIBLE
            tvUbi.text = ubicacionEntrega; btnFinalizar.visibility = View.VISIBLE
            cargarFotosServidor(ivFrontal, ivTrasera)
        }

        findViewById<Button>(R.id.btnPlanPremium).setOnClickListener {
            TransitionManager.beginDelayedTransition(llContenedor)
            llPlanes.visibility = View.GONE; secUbicacion.visibility = View.VISIBLE; secFotos.visibility = View.VISIBLE; secEnvio.visibility = View.VISIBLE
            tvUbi.text = ubicacionEntrega; btnFinalizar.visibility = View.VISIBLE
            cargarFotosServidor(ivFrontal, ivTrasera)
        }

        btnFinalizar.setOnClickListener {
            Toast.makeText(this, "Proceso completado exitosamente", Toast.LENGTH_LONG).show()
            finish()
        }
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

    // AQUI OCURRE LA MAGIA DE VERDAD PARA CARGAR LAS FOTOS
    private fun cargarFotosServidor(ivF: ImageView, ivT: ImageView) {
        val id = documentoIdEncontrado ?: return
        val token = "Bearer ${SessionManager.token}"
        Toast.makeText(this, "Descargando evidencia fotográfica...", Toast.LENGTH_SHORT).show()

        RetrofitClient.instance.obtenerFotosDocumento(token, id).enqueue(object : Callback<FotosResponse> {
            override fun onResponse(call: Call<FotosResponse>, response: Response<FotosResponse>) {
                if (response.isSuccessful) {
                    val fotos = response.body()
                    try {
                        val bytesF = Base64.decode(fotos?.imagen_frontal, Base64.DEFAULT)
                        ivF.setImageBitmap(BitmapFactory.decodeByteArray(bytesF, 0, bytesF.size))

                        val bytesT = Base64.decode(fotos?.imagen_trasera, Base64.DEFAULT)
                        ivT.setImageBitmap(BitmapFactory.decodeByteArray(bytesT, 0, bytesT.size))
                    } catch (e: Exception) {
                        Toast.makeText(this@BuscarDocumentoActivity, "Error procesando imágenes", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@BuscarDocumentoActivity, "Error cargando fotos del servidor", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<FotosResponse>, t: Throwable) {
                Toast.makeText(this@BuscarDocumentoActivity, "Error de red al cargar fotos", Toast.LENGTH_SHORT).show()
            }
        })
    }
}