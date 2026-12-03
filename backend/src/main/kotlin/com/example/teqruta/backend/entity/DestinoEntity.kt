package com.example.teqruta.backend.entity

import jakarta.persistence.*

@Entity
@Table(name = "destinos")
class DestinoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var nombre: String = "",

    @Column(nullable = false)
    var direccion: String = "",

    @Column(nullable = false)
    var ciudad: String = "",

    @Column(nullable = false)
    var kmOficial: Double = 0.0,

    @Column(nullable = false)
    var peajesDelTramo: String = "",

    @Column(nullable = false)
    var activo: Boolean = true
)
