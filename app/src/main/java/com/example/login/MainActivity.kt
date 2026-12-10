package com.example.login

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.login.core.SessionManager
import com.example.login.network.RetrofitClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeTime: Long = 0L
    private val shakeThreshold = 25f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Configuración del acelerómetro
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val txtCorreo = findViewById<EditText>(R.id.txtCorreo)
        val txtContrasena = findViewById<EditText>(R.id.txtContrasena)
        val btnIniciar = findViewById<Button>(R.id.btnIniciar)
        val txtCrearCuenta = findViewById<TextView>(R.id.txtCrearCuenta)

        val sessionManager = SessionManager(this)

        // Comprobar si ya existe una sesión
        lifecycleScope.launch {
            if (sessionManager.isLoggedIn.first()) {
                startActivity(Intent(this@MainActivity, ListaActivity::class.java))
                finish()
            }
        }

        // Iniciar sesión (GET /users y búsqueda por correo)
        btnIniciar.setOnClickListener {

            val correo = txtCorreo.text.toString().trim()
            val contrasena = txtContrasena.text.toString()

            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnIniciar.isEnabled = false

            lifecycleScope.launch {
                try {
                    val respuesta = RetrofitClient.api.listarUsuarios()
                    Log.d("LOGIN", "Código HTTP: ${respuesta.code()}")

                    if (respuesta.isSuccessful) {
                        val usuario = respuesta.body().orEmpty()
                            .firstOrNull { it.email.equals(correo, ignoreCase = true) }

                        if (usuario?.id != null) {
                            sessionManager.saveSession(usuario.id, usuario.name)
                            Toast.makeText(this@MainActivity, "Bienvenido", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@MainActivity, ListaActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this@MainActivity, "Usuario no encontrado", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Error del servidor (${respuesta.code()})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: IOException) {
                    Log.e("LOGIN", "Fallo: ${e.javaClass.simpleName}: ${e.message}", e)
                    Toast.makeText(this@MainActivity, "${e.javaClass.simpleName}: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    btnIniciar.isEnabled = true
                }
            }
        }

        // Crear cuenta
        txtCrearCuenta.setOnClickListener {
            startActivity(Intent(this, CuentaActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            val x = it.values[0]
            val y = it.values[1]
            val z = it.values[2]
            val acceleration = sqrt(x * x + y * y + z * z)
            val currentTime = System.currentTimeMillis()

            if (acceleration > shakeThreshold && currentTime - lastShakeTime > 1000) {
                lastShakeTime = currentTime
                showShakeConfirmation()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun showShakeConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Movimiento detectado")
            .setMessage("¿Deseas completar la tarea seleccionada?")
            .setPositiveButton("Completar") { _, _ ->
                // Aquí va la lógica para completar la tarea
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}