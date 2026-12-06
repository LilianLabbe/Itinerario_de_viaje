package com.example.itinerario_de_viaje

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AgregarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)

        val etDestinoAgregar = findViewById<EditText>(R.id.etDestinoAgregar)
        val etFechasAgregar = findViewById<EditText>(R.id.etFechasAgregar)
        val btnGuardarViaje = findViewById<Button>(R.id.btnGuardarViaje)

        btnGuardarViaje?.setOnClickListener {
            val destino = etDestinoAgregar?.text?.toString()?.trim().orEmpty()
            val fechas = etFechasAgregar?.text?.toString()?.trim().orEmpty()

            if (destino.isEmpty()) {
                etDestinoAgregar?.error = "Ingrese el destino principal"
                etDestinoAgregar?.requestFocus()
                return@setOnClickListener
            }

            if (fechas.isEmpty()) {
                etFechasAgregar?.error = "Ingrese las fechas o duración estimada"
                etFechasAgregar?.requestFocus()
                return@setOnClickListener
            }

            Toast.makeText(this, "Itinerario para \"$destino\" guardado con éxito", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}