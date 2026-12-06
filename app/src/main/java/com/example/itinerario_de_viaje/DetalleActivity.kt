package com.example.itinerario_de_viaje

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DetalleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        val tvDetalleDestino = findViewById<TextView>(R.id.tvDetalleDestino)
        val tvDetalleFechas = findViewById<TextView>(R.id.tvDetalleFechas)
        val tvDetalleDescripcion = findViewById<TextView>(R.id.tvDetalleDescripcion)

        val btnMarcarRealizado = findViewById<Button>(R.id.btnMarcarRealizado)
        val btnEditarViaje = findViewById<Button>(R.id.btnEditarViaje)
        val btnEliminarViaje = findViewById<Button>(R.id.btnEliminarViaje)

        // Recepción de Intent Extras enviados desde la lista
        val nombre = intent.getStringExtra("EXTRA_NOMBRE")
        val ciudad = intent.getStringExtra("EXTRA_CIUDAD")
        val horas = intent.getIntExtra("EXTRA_HORAS", 0)
        val descripcion = intent.getStringExtra("EXTRA_DESCRIPCION")

        if (!nombre.isNullOrEmpty()) {
            tvDetalleDestino?.text = nombre
        }
        if (!ciudad.isNullOrEmpty()) {
            tvDetalleFechas?.text = "Ubicación: $ciudad • $horas hrs estimadas"
        }
        if (!descripcion.isNullOrEmpty()) {
            tvDetalleDescripcion?.text = descripcion
        }

        btnMarcarRealizado?.setOnClickListener {
            Toast.makeText(this, "Itinerario marcado como realizado", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnEditarViaje?.setOnClickListener {
            Toast.makeText(this, "Modo edición de itinerario", Toast.LENGTH_SHORT).show()
        }

        btnEliminarViaje?.setOnClickListener {
            Toast.makeText(this, "Itinerario eliminado", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}