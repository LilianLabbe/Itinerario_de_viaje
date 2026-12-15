package com.example.itinerario_de_viaje

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        auth = FirebaseAuth.getInstance()

        val etNombreRegistro = findViewById<EditText>(R.id.etNombreRegistro)
        val etCorreoRegistro = findViewById<EditText>(R.id.etCorreoRegistro)
        val etContrasenaRegistro = findViewById<EditText>(R.id.etContrasenaRegistro)
        val etRepetirContrasena = findViewById<EditText>(R.id.etRepetirContrasena)
        val rgTipoViaje = findViewById<RadioGroup>(R.id.rgTipoViaje)
        val chkTerminos = findViewById<CheckBox>(R.id.chkTerminos)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)

        btnRegistrar?.setOnClickListener {
            val nombre = etNombreRegistro?.text?.toString()?.trim().orEmpty()
            val correo = etCorreoRegistro?.text?.toString()?.trim().orEmpty()
            val clave = etContrasenaRegistro?.text?.toString()?.trim().orEmpty()
            val repetirClave = etRepetirContrasena?.text?.toString()?.trim().orEmpty()

            if (nombre.isEmpty()) {
                etNombreRegistro?.error = "Ingrese su nombre completo"
                etNombreRegistro?.requestFocus()
                return@setOnClickListener
            }

            if (correo.isEmpty()) {
                etCorreoRegistro?.error = "Ingrese su correo electrónico"
                etCorreoRegistro?.requestFocus()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                etCorreoRegistro?.error = "Ingrese un correo electrónico válido"
                etCorreoRegistro?.requestFocus()
                return@setOnClickListener
            }

            if (clave.length < 6) {
                etContrasenaRegistro?.error = "La contraseña debe tener al menos 6 caracteres"
                etContrasenaRegistro?.requestFocus()
                return@setOnClickListener
            }

            if (clave != repetirClave) {
                etRepetirContrasena?.error = "Las contraseñas no coinciden"
                etRepetirContrasena?.requestFocus()
                return@setOnClickListener
            }

            if (chkTerminos?.isChecked != true) {
                Toast.makeText(this, "Debe aceptar los términos y políticas para continuar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedRbId = rgTipoViaje?.checkedRadioButtonId ?: -1
            val tipoViaje = if (selectedRbId != -1) {
                findViewById<RadioButton>(selectedRbId)?.text?.toString() ?: "Viaje"
            } else {
                "Viaje"
            }

            auth.createUserWithEmailAndPassword(correo, clave)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "¡Cuenta creada con éxito para $nombre! ($tipoViaje)",
                            Toast.LENGTH_SHORT,
                        ).show()
                        val intent = Intent(this, ListaActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        val exception = task.exception
                        if (exception is FirebaseAuthUserCollisionException) {
                            etCorreoRegistro?.error = "Este correo electrónico ya está registrado"
                            etCorreoRegistro?.requestFocus()
                        } else {
                            Toast.makeText(
                                this,
                                "Error al crear la cuenta: ${exception?.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
        }
    }
}
