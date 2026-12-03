package com.example.teqruta.backend.entity

import jakarta.persistence.*

@Entity
@Table(name = "vehiculos")
class VehiculoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false, unique = true)
    var patente: String = "",

    @Column(nullable = false)
    var marca: String = "",

    @Column(nullable = false)
    var modelo: String = "",

    @Column(nullable = false)
    var anio: Int = 0,

    @Column(nullable = false)
    var kmActual: Int = 0,

    @Column(nullable = false)
    var disponible: Boolean = true
)
