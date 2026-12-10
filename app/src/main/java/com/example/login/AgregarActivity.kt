package com.example.login

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.login.core.LocalExtras
import com.example.login.core.SessionManager
import com.example.login.network.RetrofitClient
import com.example.login.network.TareaDto
import com.example.login.network.TareaPatch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class AgregarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)

        val txtNombreTarea = findViewById<EditText>(R.id.txtNombreTarea)
        val txtDescripcion = findViewById<EditText>(R.id.txtDescripcion)
        val grupoPrioridad = findViewById<RadioGroup>(R.id.grupoPrioridad)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnCancelar = findViewById<Button>(R.id.btnCancelar)

        val tareaId = intent.getStringExtra("tareaId")
        val tareaEditar = ListaActivity.tareas.firstOrNull { it.id == tareaId }

        // Mostrar los datos si estamos editando
        if (tareaEditar != null) {
            txtNombreTarea.setText(tareaEditar.nombre)
            txtDescripcion.setText(tareaEditar.descripcion)

            when (tareaEditar.prioridad) {
                "Alta" -> grupoPrioridad.check(R.id.rbAlta)
                "Media" -> grupoPrioridad.check(R.id.rbMedia)
                "Baja" -> grupoPrioridad.check(R.id.rbBaja)
            }
            btnGuardar.text = "Guardar cambios"
        }

        btnGuardar.setOnClickListener {

            val nombre = txtNombreTarea.text.toString().trim()
            val descripcion = txtDescripcion.text.toString().trim()
            val prioridad = grupoPrioridad.checkedRadioButtonId

            if (nombre.isEmpty() || descripcion.isEmpty() || prioridad == -1) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prioridadTexto = when (prioridad) {
                R.id.rbAlta -> "Alta"
                R.id.rbMedia -> "Media"
                else -> "Baja"
            }

            btnGuardar.isEnabled = false

            lifecycleScope.launch {
                try {
                    if (tareaEditar != null) {
                        // PATCH /tasks/{id}
                        val resp = RetrofitClient.api.actualizarTarea(
                            tareaEditar.id,
                            TareaPatch(title = nombre, description = descripcion)
                        )
                        Log.d("AGREGAR", "PATCH -> ${resp.code()}")

                        when (resp.code()) {
                            200 -> {
                                LocalExtras.setPrioridad(this@AgregarActivity, tareaEditar.id, prioridadTexto)
                                toast("Tarea guardada correctamente")
                                finish()
                            }
                            400 -> toast("Datos inválidos")
                            404 -> toast("La tarea ya no existe")
                            else -> toast("Error del servidor (${resp.code()})")
                        }

                    } else {
                        // POST /tasks
                        val idUsuario = SessionManager(this@AgregarActivity).userId.first()
                        if (idUsuario == null) {
                            toast("No se encontró la sesión")
                            return@launch
                        }

                        val resp = RetrofitClient.api.crearTarea(
                            TareaDto(
                                title = nombre,
                                description = descripcion,
                                userId = idUsuario
                            )
                        )
                        Log.d("AGREGAR", "POST -> ${resp.code()}")

                        when (resp.code()) {
                            201 -> {
                                resp.body()?.id?.let {
                                    LocalExtras.setPrioridad(this@AgregarActivity, it, prioridadTexto)
                                }
                                toast("Tarea creada")
                                finish()
                            }
                            400 -> toast("Datos inválidos")
                            404 -> toast("El usuario no existe en el servidor")
                            else -> toast("Error del servidor (${resp.code()})")
                        }
                    }
                } catch (e: IOException) {
                    Log.e("AGREGAR", "Sin conexión", e)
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