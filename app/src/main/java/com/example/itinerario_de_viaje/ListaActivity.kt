package com.example.itinerario_de_viaje

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var lugarAdapter: LugarAdapter
    private val listaLugares = mutableListOf<Lugar>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (auth.currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_lista)

        val btnToggleTema = findViewById<ImageButton>(R.id.btnToggleTema)
        val btnCerrarSesion = findViewById<ImageButton>(R.id.btnCerrarSesion)
        val btnNuevoViaje = findViewById<Button>(R.id.btnNuevoViaje)
        val btnAsistenteIa = findViewById<Button>(R.id.btnAsistenteIa)
        val rvLugares = findViewById<RecyclerView>(R.id.rvLugares)

        // Configuración de tema (Sol / Luna)
        val isNightMode =
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        if (isNightMode) {
            btnToggleTema?.setImageResource(R.drawable.ic_modo_sol)
        } else {
            btnToggleTema?.setImageResource(R.drawable.ic_modo_luna)
        }

        btnToggleTema?.setOnClickListener {
            if (isNightMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }

        // Cierre de Sesión con Firebase
        btnCerrarSesion?.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        btnNuevoViaje?.setOnClickListener {
            startActivity(Intent(this, AgregarActivity::class.java))
        }

        btnAsistenteIa?.setOnClickListener {
            startActivity(Intent(this, IaActivity::class.java))
        }

        // Configuración del RecyclerView
        lugarAdapter = LugarAdapter(
            listaLugares = listaLugares,
            onSumarHoraClick = { lugar, position ->
                sumarHoraEnFirestore(lugar, position)
            },
            onFilaClick = { lugar ->
                val intent = Intent(this, DetalleActivity::class.java).apply {
                    putExtra("EXTRA_ID", lugar.id)
                    putExtra("EXTRA_NOMBRE", lugar.nombre)
                    putExtra("EXTRA_CIUDAD", lugar.ciudad)
                    putExtra("EXTRA_HORAS", lugar.horas)
                    putExtra("EXTRA_DESCRIPCION", lugar.descripcion)
                }
                startActivity(intent)
            }
        )

        rvLugares?.layoutManager = LinearLayoutManager(this)
        rvLugares?.adapter = lugarAdapter
    }

    override fun onResume() {
        super.onResume()
        cargarLugaresDesdeFirestore()
    }

    private fun cargarLugaresDesdeFirestore() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("usuarios")
            .document(uid)
            .collection("lugares")
            .orderBy("nombre")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    listaLugares.clear()
                    val result = task.result
                    if (result != null) {
                        for (doc in result) {
                            val lugar = Lugar(
                                id = doc.id,
                                nombre = doc.getString("nombre") ?: "",
                                ciudad = doc.getString("ciudad") ?: "",
                                horas = (doc.getLong("horas") ?: 0L).toInt(),
                                descripcion = doc.getString("descripcion") ?: ""
                            )
                            listaLugares.add(lugar)
                        }
                    }
                    lugarAdapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(
                        this,
                        "Error al cargar lugares: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun sumarHoraEnFirestore(lugar: Lugar, position: Int) {
        val uid = auth.currentUser?.uid ?: return
        val nuevasHoras = lugar.horas + 1

        db.collection("usuarios")
            .document(uid)
            .collection("lugares")
            .document(lugar.id)
            .update("horas", nuevasHoras)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    lugar.horas = nuevasHoras
                    lugarAdapter.notifyItemChanged(position)
                } else {
                    Toast.makeText(
                        this,
                        "Error al actualizar horas: ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}
