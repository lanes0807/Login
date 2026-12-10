package com.example.login

import com.example.login.data.AppDatabase
import com.example.login.data.TareaEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.login.core.LocalExtras
import com.example.login.core.SessionManager
import com.example.login.network.RetrofitClient
import com.example.login.network.TareaPatch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class ListaActivity : AppCompatActivity() {

    data class Tarea(
        val id: String,
        var nombre: String,
        var descripcion: String,
        var prioridad: String,
        var estado: String
    )

    companion object {
        val tareas = ArrayList<Tarea>()
    }

    private var filtroSeleccionado = "Todas"
    private var ordenSeleccionado = "Sin ordenar"
    private var primeraVez = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)

        val btnConfiguracion = findViewById<Button>(R.id.btnConfiguracion)
        val btnAgregar = findViewById<Button>(R.id.btnAgregar)
        val btnMiCuenta = findViewById<Button>(R.id.btnMiCuenta)
        val btnMiPerfil = findViewById<Button>(R.id.btnMiPerfil)

        val txtBuscar = findViewById<EditText>(R.id.txtBuscar)
        val spFiltro = findViewById<Spinner>(R.id.spFiltro)
        val spOrden = findViewById<Spinner>(R.id.spOrden)

        btnConfiguracion.setOnClickListener {
            startActivity(Intent(this, ConfiguracionActivity::class.java))
        }
        btnAgregar.setOnClickListener {
            startActivity(Intent(this, AgregarActivity::class.java))
        }
        btnMiCuenta.setOnClickListener {
            startActivity(Intent(this, ModificarActivity::class.java))
        }
        btnMiPerfil.setOnClickListener {
            startActivity(Intent(this, FotoActivity::class.java))
        }

        // Filtro de tareas
        val filtros = arrayOf("Todas", "Pendiente", "En progreso", "Completada")
        val adaptadorFiltro = ArrayAdapter(this, android.R.layout.simple_spinner_item, filtros)
        adaptadorFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFiltro.adapter = adaptadorFiltro

        spFiltro.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, posicion: Int, id: Long) {
                filtroSeleccionado = filtros[posicion]
                mostrarTareas()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Orden de tareas
        val ordenes = arrayOf("Sin ordenar", "Prioridad alta a baja", "Prioridad baja a alta")
        val adaptadorOrden = ArrayAdapter(this, android.R.layout.simple_spinner_item, ordenes)
        adaptadorOrden.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spOrden.adapter = adaptadorOrden

        spOrden.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, posicion: Int, id: Long) {
                ordenSeleccionado = ordenes[posicion]
                mostrarTareas()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Buscador
        txtBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(t: CharSequence?, i: Int, c: Int, d: Int) {}
            override fun onTextChanged(t: CharSequence?, i: Int, a: Int, c: Int) {
                mostrarTareas()
            }
            override fun afterTextChanged(t: Editable?) {}
        })

        cargarTareas()
    }

    override fun onResume() {
        super.onResume()
        if (primeraVez) primeraVez = false else cargarTareas()
    }

    // GET /users/{id}/tasks  -> guarda en Room; si falla la red, usa Room
    private fun cargarTareas() {
        lifecycleScope.launch {
            val idUsuario = SessionManager(this@ListaActivity).userId.first()
            if (idUsuario == null) {
                toast("No se encontró la sesión")
                return@launch
            }
            val dao = AppDatabase.getInstance(this@ListaActivity).tareaDao()

            try {
                val resp = RetrofitClient.api.obtenerTareasDeUsuario(idUsuario)
                Log.d("LISTA", "GET tareas -> ${resp.code()}")

                if (resp.isSuccessful) {
                    val entidades = resp.body().orEmpty().mapNotNull { dto ->
                        val id = dto.id ?: return@mapNotNull null
                        val estado = when {
                            dto.completed -> "Completada"
                            LocalExtras.enProgreso(this@ListaActivity, id) -> "En progreso"
                            else -> "Pendiente"
                        }
                        TareaEntity(
                            id = id,
                            nombre = dto.title,
                            descripcion = dto.description ?: "",
                            prioridad = LocalExtras.prioridad(this@ListaActivity, id),
                            estado = estado,
                            idUsuario = idUsuario
                        )
                    }
                    withContext(Dispatchers.IO) { dao.reemplazarTareas(idUsuario, entidades) }
                    mostrarDesdeRoom(idUsuario)
                } else {
                    toast("Error del servidor (${resp.code()}). Mostrando datos guardados")
                    mostrarDesdeRoom(idUsuario)
                }
            } catch (e: IOException) {
                Log.e("LISTA", "Sin conexión", e)
                toast("Sin conexión. Mostrando datos guardados")
                mostrarDesdeRoom(idUsuario)
            }
        }
    }

    private suspend fun mostrarDesdeRoom(idUsuario: String) {
        val dao = AppDatabase.getInstance(this).tareaDao()
        val locales = withContext(Dispatchers.IO) { dao.obtenerTareas(idUsuario) }
        tareas.clear()
        locales.forEach {
            tareas.add(Tarea(it.id, it.nombre, it.descripcion, it.prioridad, it.estado))
        }
        mostrarTareas()
    }

    private fun mostrarTareas() {
        val contenedor = findViewById<LinearLayout>(R.id.contenedorTareas)
        val txtBuscar = findViewById<EditText>(R.id.txtBuscar)

        contenedor.removeAllViews()

        val busqueda = txtBuscar.text.toString().lowercase()

        val listaMostrar = tareas.filter { tarea ->
            val coincideNombre = tarea.nombre.lowercase().contains(busqueda)
            val coincideEstado = filtroSeleccionado == "Todas" || tarea.estado == filtroSeleccionado
            coincideNombre && coincideEstado
        }.toMutableList()

        if (ordenSeleccionado == "Prioridad alta a baja") {
            listaMostrar.sortBy { valorPrioridad(it.prioridad) }
        } else if (ordenSeleccionado == "Prioridad baja a alta") {
            listaMostrar.sortByDescending { valorPrioridad(it.prioridad) }
        }

        for (tarea in listaMostrar) {

            val tarjeta = LinearLayout(this)
            tarjeta.orientation = LinearLayout.VERTICAL
            tarjeta.setBackgroundResource(R.drawable.fondo_tarea)
            tarjeta.setPadding(20, 15, 20, 15)

            val txtNombre = TextView(this)
            txtNombre.text = tarea.nombre
            txtNombre.textSize = 18f
            txtNombre.setTextColor(getColor(R.color.texto))
            txtNombre.setTypeface(null, android.graphics.Typeface.BOLD)

            val txtDescripcion = TextView(this)
            txtDescripcion.text = tarea.descripcion
            txtDescripcion.textSize = 14f
            txtDescripcion.setTextColor(getColor(R.color.texto_secundario))
            txtDescripcion.setPadding(0, 5, 0, 5)

            val txtPrioridad = TextView(this)
            txtPrioridad.text = "Prioridad: " + tarea.prioridad
            txtPrioridad.textSize = 14f
            txtPrioridad.setTextColor(getColor(R.color.texto))

            val txtEstado = TextView(this)
            txtEstado.text = "Estado: " + tarea.estado
            txtEstado.textSize = 14f
            txtEstado.setTextColor(getColor(R.color.texto))
            txtEstado.setPadding(0, 5, 0, 5)

            // Cambiar estado (PATCH /tasks/{id})
            val spinnerEstado = Spinner(this)
            val estados = arrayOf("Pendiente", "En progreso", "Completada")
            val adaptadorEstado = ArrayAdapter(this, android.R.layout.simple_spinner_item, estados)
            adaptadorEstado.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerEstado.adapter = adaptadorEstado

            val posicionEstado = estados.indexOf(tarea.estado)
            spinnerEstado.setSelection(if (posicionEstado >= 0) posicionEstado else 0)

            spinnerEstado.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, posicion: Int, id: Long) {
                    val nuevo = estados[posicion]
                    if (tarea.estado != nuevo) {
                        cambiarEstado(tarea, nuevo, txtEstado)
                    }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

            val btnEditar = Button(this)
            btnEditar.text = "Editar"
            btnEditar.setOnClickListener {
                val intent = Intent(this, AgregarActivity::class.java)
                intent.putExtra("tareaId", tarea.id)
                startActivity(intent)
            }

            // DELETE /tasks/{id}
            val btnEliminar = Button(this)
            btnEliminar.text = "Eliminar"
            btnEliminar.setOnClickListener {
                eliminarTarea(tarea)
            }

            tarjeta.addView(txtNombre)
            tarjeta.addView(txtDescripcion)
            tarjeta.addView(txtPrioridad)
            tarjeta.addView(txtEstado)
            tarjeta.addView(spinnerEstado)
            tarjeta.addView(btnEditar)
            tarjeta.addView(btnEliminar)

            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            parametros.setMargins(0, 0, 0, 15)
            tarjeta.layoutParams = parametros

            contenedor.addView(tarjeta)
        }

        actualizarCantidad()
    }

    private fun cambiarEstado(tarea: Tarea, nuevo: String, txtEstado: TextView) {
        lifecycleScope.launch {
            try {
                val completada = nuevo == "Completada"
                val resp = RetrofitClient.api.actualizarTarea(tarea.id, TareaPatch(completed = completada))
                Log.d("LISTA", "PATCH tarea -> ${resp.code()}")

                if (resp.isSuccessful) {
                    LocalExtras.setEnProgreso(this@ListaActivity, tarea.id, nuevo == "En progreso")
                    tarea.estado = nuevo
                    withContext(Dispatchers.IO) {
                        AppDatabase.getInstance(this@ListaActivity).tareaDao().actualizarEstado(tarea.id, nuevo)
                    }
                    txtEstado.text = "Estado: $nuevo"
                    actualizarCantidad()
                } else {
                    toast("No se pudo actualizar (${resp.code()})")
                    mostrarTareas()
                }
            } catch (e: IOException) {
                toast("No se pudo conectar con el servidor")
                mostrarTareas()
            }
        }
    }

    private fun eliminarTarea(tarea: Tarea) {
        lifecycleScope.launch {
            try {
                val resp = RetrofitClient.api.eliminarTarea(tarea.id)
                Log.d("LISTA", "DELETE tarea -> ${resp.code()}")

                if (resp.code() == 204 || resp.code() == 404) {
                    LocalExtras.borrar(this@ListaActivity, tarea.id)
                    tareas.remove(tarea)
                    withContext(Dispatchers.IO) {
                        AppDatabase.getInstance(this@ListaActivity).tareaDao().eliminarTarea(tarea.id)
                    }
                    mostrarTareas()
                    toast("Tarea eliminada")
                } else {
                    toast("No se pudo eliminar (${resp.code()})")
                }
            } catch (e: IOException) {
                toast("No se pudo conectar con el servidor")
            }
        }
    }

    private fun valorPrioridad(p: String) = when (p) {
        "Alta" -> 1
        "Media" -> 2
        else -> 3
    }

    private fun actualizarCantidad() {
        val txtCantidad = findViewById<TextView>(R.id.txtCantidad)
        val pendientes = tareas.count { it.estado == "Pendiente" }
        txtCantidad.text = "Tareas pendientes: $pendientes"
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}