package com.example.itinerario_de_viaje

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AgregarActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etNombreAgregar = findViewById<EditText>(R.id.etNombreAgregar)
        val etCiudadAgregar = findViewById<EditText>(R.id.etCiudadAgregar)
        val etHorasAgregar = findViewById<EditText>(R.id.etHorasAgregar)
        val etDescripcionAgregar = findViewById<EditText>(R.id.etDescripcionAgregar)
        val btnGuardarViaje = findViewById<Button>(R.id.btnGuardarViaje)

        btnGuardarViaje?.setOnClickListener {
            val nombre = etNombreAgregar?.text?.toString()?.trim().orEmpty()
            val ciudad = etCiudadAgregar?.text?.toString()?.trim().orEmpty()
            val horasTexto = etHorasAgregar?.text?.toString()?.trim().orEmpty()
            val descripcion = etDescripcionAgregar?.text?.toString()?.trim().orEmpty()

            if (nombre.isEmpty()) {
                etNombreAgregar?.error = "Ingrese el nombre del lugar o itinerario"
                etNombreAgregar?.requestFocus()
                return@setOnClickListener
            }

            if (ciudad.isEmpty()) {
                etCiudadAgregar?.error = "Ingrese la ciudad o zona"
                etCiudadAgregar?.requestFocus()
                return@setOnClickListener
            }

            if (horasTexto.isEmpty()) {
                etHorasAgregar?.error = "Ingrese la duración en horas"
                etHorasAgregar?.requestFocus()
                return@setOnClickListener
            }

            val horas = horasTexto.toIntOrNull()
            if (horas == null || horas <= 0) {
                etHorasAgregar?.error = "Ingrese un número entero válido mayor a 0"
                etHorasAgregar?.requestFocus()
                return@setOnClickListener
            }

            if (descripcion.isEmpty()) {
                etDescripcionAgregar?.error = "Ingrese las actividades o descripción"
                etDescripcionAgregar?.requestFocus()
                return@setOnClickListener
            }

            val uid = auth.currentUser?.uid
            if (uid == null) {
                Toast.makeText(this, "Sesión no iniciada", Toast.LENGTH_SHORT).show()
                finish()
                return@setOnClickListener
            }

            val datos = hashMapOf(
                "nombre" to nombre,
                "ciudad" to ciudad,
                "horas" to horas,
                "descripcion" to descripcion
            )

            btnGuardarViaje.isEnabled = false
            db.collection("usuarios")
                .document(uid)
                .collection("lugares")
                .add(datos)
                .addOnCompleteListener { task ->
                    btnGuardarViaje.isEnabled = true
                    if (task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "Itinerario \"$nombre\" guardado con éxito",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            "Error al guardar: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }
}
