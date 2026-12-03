package com.example.teqruta.backend.controller

import com.example.teqruta.backend.dto.LoginRequest
import com.example.teqruta.backend.dto.LoginResponse
import com.example.teqruta.backend.dto.UsuarioDto
import com.example.teqruta.backend.entity.UsuarioEntity
import com.example.teqruta.backend.repository.UsuarioRepository
import com.example.teqruta.backend.service.AuthService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Endpoints de login y gestión de usuarios")
class AuthController(
    private val authService: AuthService,
    private val usuarioRepository: UsuarioRepository
) {

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica mediante RUT o correo y contraseña")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val respuesta = authService.login(request)
        return ResponseEntity.ok(respuesta)
    }

    @PostMapping("/usuarios")
    @Operation(summary = "Crear un nuevo usuario (Técnico o Jefe)")
    fun crearUsuario(@RequestBody usuario: UsuarioEntity): ResponseEntity<UsuarioDto> {
        val guardado = usuarioRepository.save(usuario)
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioDto.fromEntity(guardado))
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Listar usuarios activos")
    fun getUsuarios(): ResponseEntity<List<UsuarioDto>> {
        return ResponseEntity.ok(authService.getAllActivos())
    }

    @GetMapping("/usuarios/{id}")
    @Operation(summary = "Obtener usuario por ID")
    fun getUsuarioById(@PathVariable id: Long): ResponseEntity<UsuarioDto> {
        return ResponseEntity.ok(authService.getUsuarioById(id))
    }
}
