package com.example.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.login.core.SessionManager
import com.example.login.network.RetrofitClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class FotoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_foto)

        val txtUsuario = findViewById<TextView>(R.id.txtUsuario)
        val btnRegresar = findViewById<Button>(R.id.btnRegresar)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)

        val sessionManager = SessionManager(this)

        // GET /users/{id}
        lifecycleScope.launch {
            try {
                val idUsuario = sessionManager.userId.first()
                if (idUsuario == null) {
                    txtUsuario.text = "No se encontró la sesión"
                    return@launch
                }

                val resp = RetrofitClient.api.obtenerUsuario(idUsuario)
                Log.d("PERFIL", "GET usuario -> ${resp.code()}")

                when {
                    resp.isSuccessful -> {
                        val usuario = resp.body()
                        txtUsuario.text = "Nombre: ${usuario?.name}\nCorreo: ${usuario?.email}"
                    }
                    resp.code() == 404 -> txtUsuario.text = "No se encontró la cuenta"
                    else -> txtUsuario.text = "Error del servidor (${resp.code()})"
                }
            } catch (e: IOException) {
                Log.e("PERFIL", "Sin conexión", e)
                txtUsuario.text = "No se pudo conectar con el servidor"
            }
        }

        btnRegresar.setOnClickListener {
            finish()
        }

        btnCerrarSesion.setOnClickListener {
            lifecycleScope.launch {
                sessionManager.logout()

                val intent = Intent(this@FotoActivity, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}