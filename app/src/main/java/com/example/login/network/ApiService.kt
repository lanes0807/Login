package com.example.login.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    // Estado del servidor
    @GET("health")
    suspend fun health(): Response<Map<String, String>>

    // =============== USUARIOS ===============

    @POST("users")
    suspend fun registrarUsuario(@Body usuario: UsuarioDto): Response<UsuarioDto>

    @GET("users")
    suspend fun listarUsuarios(): Response<List<UsuarioDto>>

    @GET("users/{id}")
    suspend fun obtenerUsuario(@Path("id") id: String): Response<UsuarioDto>

    @PATCH("users/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: String,
        @Body cambios: UsuarioPatch
    ): Response<UsuarioDto>

    @DELETE("users/{id}")
    suspend fun eliminarUsuario(@Path("id") id: String): Response<Unit>

    // =============== TAREAS ===============

    @POST("tasks")
    suspend fun crearTarea(@Body tarea: TareaDto): Response<TareaDto>

    @GET("users/{id}/tasks")
    suspend fun obtenerTareasDeUsuario(@Path("id") idUsuario: String): Response<List<TareaDto>>

    @GET("tasks/{id}")
    suspend fun obtenerTarea(@Path("id") id: String): Response<TareaDto>

    @PATCH("tasks/{id}")
    suspend fun actualizarTarea(
        @Path("id") id: String,
        @Body cambios: TareaPatch
    ): Response<TareaDto>

    @DELETE("tasks/{id}")
    suspend fun eliminarTarea(@Path("id") id: String): Response<Unit>

    // =============== GRUPOS (opcional) ===============

    @GET("users/{id}/groups")
    suspend fun obtenerGruposDeUsuario(@Path("id") idUsuario: String): Response<List<GrupoDto>>
}