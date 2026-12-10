package com.example.login.core

import android.content.Context

// Datos que el servidor no guarda: prioridad y "En progreso", ligados al id de la tarea
object LocalExtras {

    private fun prefs(c: Context) =
        c.getSharedPreferences("tareas_extras", Context.MODE_PRIVATE)

    fun prioridad(c: Context, id: String): String =
        prefs(c).getString("prio_$id", "Media") ?: "Media"

    fun setPrioridad(c: Context, id: String, valor: String) {
        prefs(c).edit().putString("prio_$id", valor).apply()
    }

    fun enProgreso(c: Context, id: String): Boolean =
        prefs(c).getBoolean("prog_$id", false)

    fun setEnProgreso(c: Context, id: String, valor: Boolean) {
        prefs(c).edit().putBoolean("prog_$id", valor).apply()
    }

    fun borrar(c: Context, id: String) {
        prefs(c).edit().remove("prio_$id").remove("prog_$id").apply()
    }
}