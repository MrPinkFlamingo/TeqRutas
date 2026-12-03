package com.example.teqruta.backend.dto

import com.example.teqruta.backend.entity.TrasladoEntity
import com.example.teqruta.backend.model.EstadoSync
import com.example.teqruta.backend.model.EstadoTraslado

data class IniciarTrasladoRequest(
    val tecnicoId: Long,
    val vehiculoId: Long,
    val destinoId: Long,
    val kmSalida: Int,
    val origen: String = "Base TEQMED"
)

data class FinalizarTrasladoRequest(
    val kmLlegada: Int,
    val peajesPagados: List<String> = emptyList(),
    val justificacionDesvio: String = "",
    val coordenadasGps: String? = null,
    val fotoOdometroUrl: String? = null
)

data class AprobarTrasladoRequest(
    val comentario: String = "Aprobado"
)

data class AjustarTrasladoRequest(
    val kmOficial: Int,
    val comentario: String = "Ajustado a Km oficial"
)

data class TrasladoResponseDto(
    val id: Long,
    val tecnicoId: Long,
    val vehiculoId: Long,
    val destinoId: Long,
    val kmSalida: Int,
    val fechaHoraSalida: Long,
    val origen: String,
    val kmLlegada: Int?,
    val fechaHoraLlegada: Long?,
    val peajesPagados: String,
    val justificacionDesvio: String,
    val comentarioJefe: String,
    val kmAprobados: Int?,
    val estado: EstadoTraslado,
    val estadoSync: EstadoSync,
    val costoTotal: Double?,
    val costoCombustible: Double?,
    val costoPeajes: Double?,
    val coordenadasGps: String?,
    val fotoOdometroUrl: String?
) {
    companion object {
        fun fromEntity(e: TrasladoEntity) = TrasladoResponseDto(
            id = e.id,
            tecnicoId = e.tecnicoId,
            vehiculoId = e.vehiculoId,
            destinoId = e.destinoId,
            kmSalida = e.kmSalida,
            fechaHoraSalida = e.fechaHoraSalida,
            origen = e.origen,
            kmLlegada = e.kmLlegada,
            fechaHoraLlegada = e.fechaHoraLlegada,
            peajesPagados = e.peajesPagados,
            justificacionDesvio = e.justificacionDesvio,
            comentarioJefe = e.comentarioJefe,
            kmAprobados = e.kmAprobados,
            estado = e.estado,
            estadoSync = e.estadoSync,
            costoTotal = e.costoTotal,
            costoCombustible = e.costoCombustible,
            costoPeajes = e.costoPeajes,
            coordenadasGps = e.coordenadasGps,
            fotoOdometroUrl = e.fotoOdometroUrl
        )
    }
}

data class SyncBatchRequest(
    val traslados: List<TrasladoResponseDto>
)

data class SyncBatchResponse(
    val sincronizados: Int,
    val total: Int,
    val mensaje: String
)
