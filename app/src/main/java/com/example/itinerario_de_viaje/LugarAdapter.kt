package com.example.itinerario_de_viaje

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LugarAdapter(
    private val listaLugares: MutableList<Lugar>,
    private val onSumarHoraClick: (Lugar, Int) -> Unit,
    private val onFilaClick: (Lugar) -> Unit
) : RecyclerView.Adapter<LugarAdapter.LugarViewHolder>() {

    class LugarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombreLugar: TextView = itemView.findViewById(R.id.tvNombreLugar)
        val tvCiudadLugar: TextView = itemView.findViewById(R.id.tvCiudadLugar)
        val tvHorasLugar: TextView = itemView.findViewById(R.id.tvHorasLugar)
        val btnSumarHora: Button = itemView.findViewById(R.id.btnSumarHora)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LugarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lugar, parent, false)
        return LugarViewHolder(view)
    }

    override fun onBindViewHolder(holder: LugarViewHolder, position: Int) {
        val lugar = listaLugares[position]
        holder.tvNombreLugar.text = lugar.nombre
        holder.tvCiudadLugar.text = lugar.ciudad
        holder.tvHorasLugar.text = "Duración: ${lugar.horas} hrs"

        holder.btnSumarHora.setOnClickListener {
            @Suppress("DEPRECATION")
            val currentPos = holder.adapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                onSumarHoraClick(listaLugares[currentPos], currentPos)
            }
        }

        holder.itemView.setOnClickListener {
            @Suppress("DEPRECATION")
            val currentPos = holder.adapterPosition
            if (currentPos != RecyclerView.NO_POSITION) {
                onFilaClick(listaLugares[currentPos])
            }
        }
    }

    override fun getItemCount(): Int = listaLugares.size
}
