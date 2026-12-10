
package com.example.login.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class TareaDao {

    @Insert
    abstract fun insertarTarea(tarea: TareaEntity)

    @Insert
    abstract fun insertarTareas(tareas: List<TareaEntity>)

    @Query("SELECT * FROM tareas WHERE idUsuario = :idUsuario")
    abstract fun obtenerTareas(idUsuario: Int): List<TareaEntity>

    @Query("DELETE FROM tareas WHERE idUsuario = :idUsuario")
    abstract fun eliminarTareasUsuario(idUsuario: Int)

    @Transaction
    open fun reemplazarTareas(
        idUsuario: Int,
        tareas: List<TareaEntity>
    ) {
        eliminarTareasUsuario(idUsuario)
        insertarTareas(tareas)
    }
}
