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

class ListaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var lugarAdapter: LugarAdapter
    private val listaLugares = mutableListOf<Lugar>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)

        auth = FirebaseAuth.getInstance()

        val btnToggleTema = findViewById<ImageButton>(R.id.btnToggleTema)
        val btnCerrarSesion = findViewById<ImageButton>(R.id.btnCerrarSesion)
        val btnNuevoViaje = findViewById<Button>(R.id.btnNuevoViaje)
        val btnAsistenteIa = findViewById<Button>(R.id.btnAsistenteIa)
        val rvLugares = findViewById<RecyclerView>(R.id.rvLugares)

        // Configuración de tema (Sol / Luna)
        val isNightMode = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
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

        // Carga de datos de ejemplo
        cargarDatosEjemplo()

        // Configuración del RecyclerView
        lugarAdapter = LugarAdapter(listaLugares) { lugar ->
            val intent = Intent(this, DetalleActivity::class.java).apply {
                putExtra("EXTRA_NOMBRE", lugar.nombre)
                putExtra("EXTRA_CIUDAD", lugar.ciudad)
                putExtra("EXTRA_HORAS", lugar.horas)
                putExtra("EXTRA_DESCRIPCION", lugar.descripcion)
            }
            startActivity(intent)
        }

        rvLugares?.layoutManager = LinearLayoutManager(this)
        rvLugares?.adapter = lugarAdapter
    }

    private fun cargarDatosEjemplo() {
        listaLugares.clear()
        listaLugares.add(
            Lugar(
                "1",
                "Escapada a Chiloé",
                "Castro, Dalcahue y Ancud",
                120,
                "Día 1: Llegada a Castro y visita a palafitos.\nDía 2: Feria artesanal de Dalcahue e Isla Quinchao.\nDía 3: Parque Nacional Chiloé en Cucao."
            )
        )
        listaLugares.add(
            Lugar(
                "2",
                "Desierto de Atacama",
                "San Pedro de Atacama",
                72,
                "Día 1: Valle de la Luna y atardecer.\nDía 2: Geysers del Tatio al amanecer.\nDía 3: Lagunas Altiplánicas y Salar de Atacama."
            )
        )
        listaLugares.add(
            Lugar(
                "3",
                "Ruta Carretera Austral",
                "Puerto Varas a Futaleufú",
                168,
                "Día 1: Parque Alerce Andino.\nDía 2: Navegación y Hornopirén.\nDía 3: Rafting en el Río Futaleufú."
            )
        )
        listaLugares.add(
            Lugar(
                "4",
                "Aventura en Pucón",
                "Pucón y Villarrica",
                48,
                "Día 1: Ascenso guiado al Volcán Villarrica.\nDía 2: Relajación en Termas Geométricas y Parque Ojos del Caburgua."
            )
        )
        listaLugares.add(
            Lugar(
                "5",
                "Valparaíso Patrimonio",
                "Valparaíso y Viña del Mar",
                36,
                "Día 1: Recorrido por Cerros Alegre, Concepción y ascensores históricos.\nDía 2: Paseo por la Quinta Vergara y borde costero."
            )
        )
    }
}