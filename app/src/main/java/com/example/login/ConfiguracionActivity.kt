
package com.example.login

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.example.login.configuracion.ConfiguracionDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ConfiguracionActivity : AppCompatActivity() {

    private lateinit var configuracion: ConfiguracionDataStore

    private fun aplicarTema(tema: String) {
        if (tema == "Oscuro") {
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
            )
        } else {
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_configuracion)

        configuracion = ConfiguracionDataStore(this)

        val spTema = findViewById<Spinner>(R.id.spTema)
        val swNotificaciones = findViewById<Switch>(R.id.swNotificaciones)
        val spIdioma = findViewById<Spinner>(R.id.spIdioma)
        val btnRestablecer = findViewById<Button>(R.id.btnRestablecer)
        val btnRegresar = findViewById<Button>(R.id.btnRegresar)

        val temas = arrayOf("Claro", "Oscuro")
        val idiomas = arrayOf("Español", "Inglés")

        val adapterTema = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            temas
        )
        adapterTema.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spTema.adapter = adapterTema

        val adapterIdioma = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            idiomas
        )
        adapterIdioma.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spIdioma.adapter = adapterIdioma

        // Cargar preferencias guardadas
        lifecycleScope.launch {
            val temaGuardado = configuracion.tema.first()
            val notificacionesGuardadas =
                configuracion.notificaciones.first()
            val idiomaGuardado = configuracion.idioma.first()

            aplicarTema(temaGuardado)

            spTema.setSelection(temas.indexOf(temaGuardado))
            swNotificaciones.isChecked = notificacionesGuardadas
            spIdioma.setSelection(idiomas.indexOf(idiomaGuardado))
        }

        // Guardar y aplicar tema
        spTema.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    lifecycleScope.launch {
                        configuracion.guardarTema(temas[position])
                        aplicarTema(temas[position])
                    }
                }

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {}
            }

        // Guardar notificaciones
        swNotificaciones.setOnCheckedChangeListener { _, activadas ->
            lifecycleScope.launch {
                configuracion.guardarNotificaciones(activadas)
            }
        }

        // Guardar idioma
        spIdioma.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    lifecycleScope.launch {
                        configuracion.guardarIdioma(idiomas[position])
                    }
                }

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {}
            }

        // Restablecer configuración
        btnRestablecer.setOnClickListener {
            lifecycleScope.launch {
                configuracion.restablecerConfiguracion()

                aplicarTema("Claro")
                spTema.setSelection(0)
                swNotificaciones.isChecked = true
                spIdioma.setSelection(0)

                Toast.makeText(
                    this@ConfiguracionActivity,
                    "Configuración restablecida",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnRegresar.setOnClickListener {
            finish()
        }
    }
}
