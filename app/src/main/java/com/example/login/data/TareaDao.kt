package com.example.login.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class TareaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insertarTareas(tareas: List<TareaEntity>)

    @Query("SELECT * FROM tareas WHERE idUsuario = :idUsuario")
    abstract fun obtenerTareas(idUsuario: String): List<TareaEntity>

    @Query("DELETE FROM tareas WHERE idUsuario = :idUsuario")
    abstract fun eliminarTareasUsuario(idUsuario: String)

    @Query("DELETE FROM tareas WHERE id = :id")
    abstract fun eliminarTarea(id: String)

    @Query("UPDATE tareas SET estado = :estado WHERE id = :id")
    abstract fun actualizarEstado(id: String, estado: String)

    @Transaction
    open fun reemplazarTareas(idUsuario: String, tareas: List<TareaEntity>) {
        eliminarTareasUsuario(idUsuario)
        insertarTareas(tareas)
    }
}