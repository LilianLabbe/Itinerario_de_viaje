package com.example.itinerario_de_viaje

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class IaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var etPromptIa: EditText? = null
    private var btnPreguntarIa: Button? = null
    private var tvRespuestaIa: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        etPromptIa = findViewById(R.id.etPromptIa)
        btnPreguntarIa = findViewById(R.id.btnPreguntarIa)
        tvRespuestaIa = findViewById(R.id.tvRespuestaIa)

        btnPreguntarIa?.setOnClickListener {
            val prompt = etPromptIa?.text?.toString()?.trim().orEmpty()
            if (prompt.isEmpty()) {
                etPromptIa?.error = "Ingrese una consulta sobre sus lugares"
                etPromptIa?.requestFocus()
                return@setOnClickListener
            }

            btnPreguntarIa?.isEnabled = false
            tvRespuestaIa?.text = getString(R.string.ia_esperando)
            leerLugaresYConsultarIa(prompt)
        }
    }

    private fun leerLugaresYConsultarIa(promptUsuario: String) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            btnPreguntarIa?.isEnabled = true
            tvRespuestaIa?.text = getString(R.string.ia_error)
            return
        }

        db.collection("usuarios")
            .document(uid)
            .collection("lugares")
            .orderBy("nombre")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val documentos = task.result
                    if (documentos == null || documentos.isEmpty) {
                        btnPreguntarIa?.isEnabled = true
                        tvRespuestaIa?.text = getString(R.string.ia_sin_registros)
                        return@addOnCompleteListener
                    }

                    val listaTexto = documentos.joinToString(separator = "\n") { doc ->
                        val nombre = doc.getString("nombre") ?: ""
                        val ciudad = doc.getString("ciudad") ?: ""
                        val horas = (doc.getLong("horas") ?: 0L).toInt()
                        val descripcion = doc.getString("descripcion") ?: ""
                        if (descripcion.isNotBlank()) {
                            "- $nombre ($ciudad, $horas hrs): $descripcion"
                        } else {
                            "- $nombre ($ciudad, $horas hrs)"
                        }
                    }

                    consultarGemini(promptUsuario, listaTexto)
                } else {
                    btnPreguntarIa?.isEnabled = true
                    tvRespuestaIa?.text = getString(R.string.ia_error)
                }
            }
    }

    private fun consultarGemini(promptUsuario: String, listaTexto: String) {
        val instruccion = getString(R.string.prompt_ia, promptUsuario, listaTexto)
        val modeloNombre = getString(R.string.modelo_ia)

        lifecycleScope.launch {
            try {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(modeloNombre)
                val response = model.generateContent(instruccion)
                tvRespuestaIa?.text = response.text ?: getString(R.string.ia_error)
            } catch (e: Exception) {
                val detalleError = e.localizedMessage?.takeIf { it.isNotBlank() }
                tvRespuestaIa?.text = if (detalleError != null) {
                    "${getString(R.string.ia_error)}\n\n($detalleError)"
                } else {
                    getString(R.string.ia_error)
                }
            } finally {
                btnPreguntarIa?.isEnabled = true
            }
        }
    }
}
