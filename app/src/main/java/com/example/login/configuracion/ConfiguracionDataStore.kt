
package com.example.login.configuracion

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.configuracionDataStore by preferencesDataStore(
    name = "configuracion"
)

class ConfiguracionDataStore(private val context: Context) {

    companion object {
        private val TEMA = stringPreferencesKey("tema")
        private val NOTIFICACIONES = booleanPreferencesKey("notificaciones")
        private val IDIOMA = stringPreferencesKey("idioma")
    }

    val tema: Flow<String> = context.configuracionDataStore.data.map {
        it[TEMA] ?: "Claro"
    }

    val notificaciones: Flow<Boolean> =
        context.configuracionDataStore.data.map {
            it[NOTIFICACIONES] ?: true
        }

    val idioma: Flow<String> = context.configuracionDataStore.data.map {
        it[IDIOMA] ?: "Español"
    }

    suspend fun guardarTema(valor: String) {
        context.configuracionDataStore.edit {
            it[TEMA] = valor
        }
    }

    suspend fun guardarNotificaciones(valor: Boolean) {
        context.configuracionDataStore.edit {
            it[NOTIFICACIONES] = valor
        }
    }

    suspend fun guardarIdioma(valor: String) {
        context.configuracionDataStore.edit {
            it[IDIOMA] = valor
        }
    }

    suspend fun restablecerConfiguracion() {
        context.configuracionDataStore.edit {
            it[TEMA] = "Claro"
            it[NOTIFICACIONES] = true
            it[IDIOMA] = "Español"
        }
    }
}
