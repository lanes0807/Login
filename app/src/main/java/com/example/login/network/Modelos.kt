package com.example.login.network

// ---------------- USUARIOS ----------------

data class UsuarioDto(
    val id: String? = null,
    val name: String,
    val email: String,
    val password: String? = null,
    val photoUrl: String = "https://example.com/foto.jpg"  // lo exige el servidor; el usuario no lo ve
)

// Para PATCH: solo se envían los campos que no sean null
data class UsuarioPatch(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null
)

// ---------------- TAREAS ----------------

data class TareaDto(
    val id: String? = null,
    val title: String,
    val description: String? = null,
    val completed: Boolean = false,
    val userId: String,
    val groupId: String? = null,
    val assigneeIds: List<String> = emptyList()
)

// Para PATCH
data class TareaPatch(
    val title: String? = null,
    val description: String? = null,
    val completed: Boolean? = null
)

// ---------------- GRUPOS ----------------

data class GrupoDto(
    val id: String? = null,
    val name: String,
    val memberIds: List<String> = emptyList()
)

