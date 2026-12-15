package com.example.itinerario_de_viaje

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DetalleActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val tvDetalleDestino = findViewById<TextView>(R.id.tvDetalleDestino)
        val tvDetalleFechas = findViewById<TextView>(R.id.tvDetalleFechas)
        val tvDetalleDescripcion = findViewById<TextView>(R.id.tvDetalleDescripcion)

        val btnMarcarRealizado = findViewById<Button>(R.id.btnMarcarRealizado)
        val btnEditarViaje = findViewById<Button>(R.id.btnEditarViaje)
        val btnEliminarViaje = findViewById<Button>(R.id.btnEliminarViaje)

        // Recepción de Intent Extras enviados desde la lista
        val lugarId = intent.getStringExtra("EXTRA_ID")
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
            Toast.makeText(this, "Usa +1 hora en la lista para ajustar la duración", Toast.LENGTH_SHORT).show()
        }

        btnEliminarViaje?.setOnClickListener {
            val uid = auth.currentUser?.uid
            if (uid == null || lugarId.isNullOrEmpty()) {
                Toast.makeText(this, "No se pudo identificar el itinerario", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnEliminarViaje.isEnabled = false
            db.collection("usuarios")
                .document(uid)
                .collection("lugares")
                .document(lugarId)
                .delete()
                .addOnCompleteListener { task ->
                    btnEliminarViaje.isEnabled = true
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Itinerario eliminado", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            "Error al eliminar: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }
}
