package com.example.itinerario_de_viaje

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // Si la sesión ya está iniciada, va directamente a ListaActivity
        if (auth.currentUser != null) {
            startActivity(Intent(this, ListaActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        val btnToggleTema = findViewById<ImageButton>(R.id.btnToggleTema)
        val etCorreoLogin = findViewById<EditText>(R.id.etCorreoLogin)
        val etContrasenaLogin = findViewById<EditText>(R.id.etContrasenaLogin)
        val btnIngresar = findViewById<Button>(R.id.btnIngresar)
        val tvIrRegistro = findViewById<TextView>(R.id.tvIrRegistro)

        // Detecta si el tema actual es oscuro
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

        btnIngresar?.setOnClickListener {
            val correo = etCorreoLogin?.text?.toString()?.trim().orEmpty()
            val clave = etContrasenaLogin?.text?.toString()?.trim().orEmpty()

            if (correo.isEmpty()) {
                etCorreoLogin?.error = "Ingrese su correo electrónico"
                etCorreoLogin?.requestFocus()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                etCorreoLogin?.error = "Ingrese un correo electrónico válido"
                etCorreoLogin?.requestFocus()
                return@setOnClickListener
            }

            if (clave.length < 6) {
                etContrasenaLogin?.error = "La contraseña debe tener al menos 6 caracteres"
                etContrasenaLogin?.requestFocus()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(correo, clave)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "¡Bienvenido a RutaPro!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, ListaActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            "Error de inicio de sesión: Verifique sus credenciales",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        tvIrRegistro?.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }
}