package com.example.teqruta.backend.repository

import com.example.teqruta.backend.entity.UsuarioEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface UsuarioRepository : JpaRepository<UsuarioEntity, Long> {
    fun findByRut(rut: String): UsuarioEntity?
    fun findByCorreo(correo: String): UsuarioEntity?

    @Query("SELECT u FROM UsuarioEntity u WHERE (u.rut = :credencial OR u.correo = :credencial) AND u.contrasena = :contrasena AND u.activo = true")
    fun login(credencial: String, contrasena: String): UsuarioEntity?

    fun findAllByActivoTrue(): List<UsuarioEntity>
}
