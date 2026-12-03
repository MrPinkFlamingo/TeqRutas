package com.example.teqruta.backend.dto

import com.example.teqruta.backend.entity.UsuarioEntity
import com.example.teqruta.backend.model.Rol

data class LoginRequest(
    val credencial: String,
    val contrasena: String
)

data class UsuarioDto(
    val id: Long,
    val rut: String,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val rol: Rol,
    val activo: Boolean
) {
    companion object {
        fun fromEntity(entity: UsuarioEntity) = UsuarioDto(
            id = entity.id,
            rut = entity.rut,
            nombre = entity.nombre,
            apellido = entity.apellido,
            correo = entity.correo,
            rol = entity.rol,
            activo = entity.activo
        )
    }
}

data class LoginResponse(
    val usuario: UsuarioDto,
    val token: String,
    val mensaje: String = "Login exitoso"
)
