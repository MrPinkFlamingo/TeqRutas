package com.example.teqruta.backend.service

import com.example.teqruta.backend.dto.LoginRequest
import com.example.teqruta.backend.dto.LoginResponse
import com.example.teqruta.backend.dto.UsuarioDto
import com.example.teqruta.backend.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@Service
class AuthService(
    private val usuarioRepository: UsuarioRepository
) {
    fun login(request: LoginRequest): LoginResponse {
        val credencial = request.credencial.trim()
        val contrasena = request.contrasena.trim()

        if (credencial.isBlank() || contrasena.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes ingresar credenciales y contraseña")
        }

        val usuario = usuarioRepository.login(credencial, contrasena)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "RUT/correo o contraseña incorrectos")

        // Para este entorno generamos un token de sesión UUID simulando JWT
        val token = "Bearer ${UUID.randomUUID()}"

        return LoginResponse(
            usuario = UsuarioDto.fromEntity(usuario),
            token = token
        )
    }

    fun getUsuarioById(id: Long): UsuarioDto {
        val u = usuarioRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado")
        }
        return UsuarioDto.fromEntity(u)
    }

    fun getAllActivos(): List<UsuarioDto> {
        return usuarioRepository.findAllByActivoTrue().map { UsuarioDto.fromEntity(it) }
    }
}
