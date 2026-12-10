package com.example.login

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.login.core.SessionManager
import com.example.login.network.RetrofitClient
import com.example.login.network.UsuarioPatch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class ModificarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_modificar)

        val txtCorreo = findViewById<EditText>(R.id.txtNuevoCorreo)
        val txtContrasena = findViewById<EditText>(R.id.txtNuevaContrasena)
        val txtConfirmar = findViewById<EditText>(R.id.txtConfirmarContrasena)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarCambios)
        val btnCancelar = findViewById<Button>(R.id.btnCancelarCambios)

        val sessionManager = SessionManager(this)

        btnGuardar.setOnClickListener {

            val correo = txtCorreo.text.toString().trim()
            val contrasena = txtContrasena.text.toString()
            val confirmar = txtConfirmar.text.toString()

            if (correo.isEmpty() || contrasena.isEmpty() || confirmar.isEmpty()) {
                toast("Completa todos los campos")
                return@setOnClickListener
            }
            if (contrasena != confirmar) {
                toast("Las contraseñas no coinciden")
                return@setOnClickListener
            }
            if (contrasena.length < 8) {
                toast("La contraseña debe tener al menos 8 caracteres")
                return@setOnClickListener
            }

            btnGuardar.isEnabled = false

            lifecycleScope.launch {
                try {
                    val idUsuario = sessionManager.userId.first()
                    if (idUsuario == null) {
                        toast("No se encontró la sesión")
                        return@launch
                    }

                    val resp = RetrofitClient.api.actualizarUsuario(
                        idUsuario,
                        UsuarioPatch(email = correo, password = contrasena)
                    )
                    Log.d("MODIFICAR", "PATCH usuario -> ${resp.code()}")

                    when (resp.code()) {
                        200 -> {
                            toast("Datos actualizados")
                            finish()
                        }
                        400 -> toast("Datos inválidos")
                        404 -> toast("No se encontró la cuenta")
                        409 -> toast("Este correo ya está registrado")
                        else -> toast("Error del servidor (${resp.code()})")
                    }
                } catch (e: IOException) {
                    Log.e("MODIFICAR", "Sin conexión", e)
                    toast("No se pudo conectar con el servidor")
                } finally {
                    btnGuardar.isEnabled = true
                }
            }
        }

        btnCancelar.setOnClickListener { finish() }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}