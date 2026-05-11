package com.example.recoverydocuments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistorialAdapter(private val lista: List<DocumentoResponse>) : RecyclerView.Adapter<HistorialAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTipo: TextView = view.findViewById(R.id.tvItemTipo)
        val tvNumero: TextView = view.findViewById(R.id.tvItemNumero)
        val tvFecha: TextView = view.findViewById(R.id.tvItemFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_historial, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val doc = lista[position]

        // USO DE DATOS SEGURO ANTI-NULOS
        holder.tvTipo.text = doc.tipo_documento ?: "Documento"
        holder.tvNumero.text = "Número: ${doc.numero_documento ?: "N/A"}"

        val fecha = doc.fecha_hallazgo ?: "Fecha no registrada"
        holder.tvFecha.text = if (fecha.length >= 10) "Fecha: ${fecha.take(10)}" else fecha
    }

    override fun getItemCount() = lista.size
}