package com.example.teqruta.backend.entity

import com.example.teqruta.backend.model.EstadoSync
import com.example.teqruta.backend.model.EstadoTraslado
import jakarta.persistence.*

@Entity
@Table(
    name = "traslados",
    indexes = [
        Index(name = "idx_tecnico_id", columnList = "tecnicoId"),
        Index(name = "idx_vehiculo_id", columnList = "vehiculoId"),
        Index(name = "idx_destino_id", columnList = "destinoId")
    ]
)
class TrasladoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var tecnicoId: Long = 0,

    @Column(nullable = false)
    var vehiculoId: Long = 0,

    @Column(nullable = false)
    var destinoId: Long = 0,

    @Column(nullable = false)
    var kmSalida: Int = 0,

    @Column(nullable = false)
    var fechaHoraSalida: Long = System.currentTimeMillis(),

    @Column(nullable = false)
    var origen: String = "Base TEQMED",

    var kmLlegada: Int? = null,

    var fechaHoraLlegada: Long? = null,

    @Column(nullable = false)
    var peajesPagados: String = "",

    @Column(nullable = false, length = 1000)
    var justificacionDesvio: String = "",

    @Column(nullable = false, length = 1000)
    var comentarioJefe: String = "",

    var kmAprobados: Int? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var estado: EstadoTraslado = EstadoTraslado.EN_CURSO,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var estadoSync: EstadoSync = EstadoSync.SINCRONIZADO,

    var costoTotal: Double? = null,
    var costoCombustible: Double? = null,
    var costoPeajes: Double? = null,

    @Column(length = 255)
    var coordenadasGps: String? = null,

    @Column(length = 500)
    var fotoOdometroUrl: String? = null
)
