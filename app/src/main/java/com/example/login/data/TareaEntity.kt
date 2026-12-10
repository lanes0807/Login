package com.example.login.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tareas",
    indices = [Index("idUsuario")]
)
data class TareaEntity(

    @PrimaryKey
    val id: String,

    val nombre: String,
    val descripcion: String,
    val prioridad: String,
    val estado: String = "Pendiente",
    val idUsuario: String
)