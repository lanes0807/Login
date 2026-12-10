
package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.login.core.SessionManager
import com.example.login.network.RetrofitClient
import com.example.login.network.UsuarioDto
import kotlinx.coroutines.launch
import java.io.IOException

class CuentaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cuenta)

        val txtNombre = findViewById<EditText>(R.id.txtNombreNuevo)
        val txtCorreo = findViewById<EditText>(R.id.txtCorreoNuevo)
        val txtContrasena = findViewById<EditText>(R.id.txtContrasenaNueva)
        val txtConfirmar = findViewById<EditText>(R.id.txtConfirmar)
        val btnCrear = findViewById<Button>(R.id.btnCrear)

        val sessionManager = SessionManager(this)

        btnCrear.setOnClickListener {

            val nombre = txtNombre.text.toString().trim()
            val correo = txtCorreo.text.toString().trim()
            val contrasena = txtContrasena.text.toString()
            val confirmar = txtConfirmar.text.toString()

            if (nombre.isEmpty() || correo.isEmpty() ||
                contrasena.isEmpty() || confirmar.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Completa todos los campos",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (contrasena != confirmar) {
                Toast.makeText(
                    this,
                    "Las contraseñas no coinciden",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (contrasena.length < 8) {
                Toast.makeText(
                    this,
                    "La contraseña debe tener al menos 8 caracteres",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Toast.makeText(
                    this,
                    "Ingresa un correo válido",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            btnCrear.isEnabled = false

            lifecycleScope.launch {

                try {

                    val respuesta = RetrofitClient.api.registrarUsuario(
                        UsuarioDto(
                            name = nombre,
                            email = correo,
                            password = contrasena
                        )
                    )

                    if (respuesta.isSuccessful) {

                        val usuario = respuesta.body()

                        if (usuario?.id != null) {

                            sessionManager.saveSession(
                                usuario.id,
                                usuario.name
                            )

                            Toast.makeText(
                                this@CuentaActivity,
                                "Cuenta creada correctamente",
                                Toast.LENGTH_SHORT
                            ).show()

                            startActivity(
                                Intent(
                                    this@CuentaActivity,
                                    ListaActivity::class.java
                                )
                            )

                            finish()

                        } else {

                            Toast.makeText(
                                this@CuentaActivity,
                                "Respuesta inesperada del servidor",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    } else if (respuesta.code() == 409) {

                        Toast.makeText(
                            this@CuentaActivity,
                            "Este correo ya está registrado",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else if (respuesta.code() == 400) {

                        Toast.makeText(
                            this@CuentaActivity,
                            "Datos inválidos. Revisa los campos",
                            Toast.LENGTH_LONG
                        ).show()

                    } else {

                        Toast.makeText(
                            this@CuentaActivity,
                            "Error del servidor (${respuesta.code()})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: IOException) {

                    Toast.makeText(
                        this@CuentaActivity,
                        "No se pudo conectar con el servidor",
                        Toast.LENGTH_LONG
                    ).show()

                } catch (e: Exception) {

                    Toast.makeText(
                        this@CuentaActivity,
                        "Ocurrió un error al crear la cuenta",
                        Toast.LENGTH_LONG
                    ).show()

                } finally {

                    btnCrear.isEnabled = true
                }
            }
        }
    }
}
