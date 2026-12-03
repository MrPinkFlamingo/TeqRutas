package com.example.teqruta.backend.entity

import com.example.teqruta.backend.model.Rol
import jakarta.persistence.*

@Entity
@Table(name = "usuarios")
class UsuarioEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false, unique = true)
    var rut: String = "",

    @Column(nullable = false)
    var nombre: String = "",

    @Column(nullable = false)
    var apellido: String = "",

    @Column(nullable = false, unique = true)
    var correo: String = "",

    @Column(nullable = false)
    var contrasena: String = "",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var rol: Rol = Rol.TECNICO,

    @Column(nullable = false)
    var activo: Boolean = true
)
