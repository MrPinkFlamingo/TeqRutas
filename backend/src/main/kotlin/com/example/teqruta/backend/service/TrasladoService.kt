package com.example.teqruta.backend.service

import com.example.teqruta.backend.dto.*
import com.example.teqruta.backend.entity.TrasladoEntity
import com.example.teqruta.backend.model.EstadoSync
import com.example.teqruta.backend.model.EstadoTraslado
import com.example.teqruta.backend.repository.DestinoRepository
import com.example.teqruta.backend.repository.TrasladoRepository
import com.example.teqruta.backend.repository.VehiculoRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
@Transactional
class TrasladoService(
    private val trasladoRepository: TrasladoRepository,
    private val vehiculoRepository: VehiculoRepository,
    private val destinoRepository: DestinoRepository
) {
    companion object {
        const val TARIFA_COMBUSTIBLE_POR_KM = 150.0 // $150 CLP por km
        const val COSTO_POR_PEAJE = 2200.0          // $2.200 CLP por peaje
    }

    fun getTodos(): List<TrasladoResponseDto> =
        trasladoRepository.findAllByOrderByFechaHoraSalidaDesc().map { TrasladoResponseDto.fromEntity(it) }

    fun getById(id: Long): TrasladoResponseDto {
        val traslado = trasladoRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Traslado no encontrado")
        }
        return TrasladoResponseDto.fromEntity(traslado)
    }

    fun getTrasladosDeTecnico(tecnicoId: Long): List<TrasladoResponseDto> =
        trasladoRepository.findByTecnicoIdOrderByFechaHoraSalidaDesc(tecnicoId)
            .map { TrasladoResponseDto.fromEntity(it) }

    fun getTrasladoActivo(tecnicoId: Long): TrasladoResponseDto? {
        val entity = trasladoRepository.findFirstByTecnicoIdAndEstado(tecnicoId, EstadoTraslado.EN_CURSO)
        return entity?.let { TrasladoResponseDto.fromEntity(it) }
    }

    fun getPendientesValidacion(): List<TrasladoResponseDto> =
        trasladoRepository.findByEstadoOrderByFechaHoraLlegadaAsc(EstadoTraslado.PENDIENTE)
            .map { TrasladoResponseDto.fromEntity(it) }

    fun getPendientesConDesviacion(): List<TrasladoResponseDto> =
        trasladoRepository.findPendientesConDesviacion()
            .map { TrasladoResponseDto.fromEntity(it) }

    fun iniciarTraslado(req: IniciarTrasladoRequest): TrasladoResponseDto {
        val activo = trasladoRepository.findFirstByTecnicoIdAndEstado(req.tecnicoId, EstadoTraslado.EN_CURSO)
        if (activo != null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Ya tienes un traslado en curso (#${activo.id})")
        }

        val nuevo = TrasladoEntity(
            tecnicoId = req.tecnicoId,
            vehiculoId = req.vehiculoId,
            destinoId = req.destinoId,
            kmSalida = req.kmSalida,
            origen = req.origen,
            fechaHoraSalida = System.currentTimeMillis(),
            estado = EstadoTraslado.EN_CURSO,
            estadoSync = EstadoSync.SINCRONIZADO
        )

        val guardado = trasladoRepository.save(nuevo)
        return TrasladoResponseDto.fromEntity(guardado)
    }

    fun finalizarTraslado(id: Long, req: FinalizarTrasladoRequest): TrasladoResponseDto {
        val traslado = trasladoRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Traslado no encontrado")
        }

        if (req.kmLlegada <= traslado.kmSalida) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El odómetro de llegada (${req.kmLlegada}) debe ser mayor al de salida (${traslado.kmSalida})"
            )
        }

        val kmRecorridos = req.kmLlegada - traslado.kmSalida
        val peajesTexto = req.peajesPagados.joinToString(",")
        val costoCombustible = kmRecorridos * TARIFA_COMBUSTIBLE_POR_KM
        val costoPeajes = req.peajesPagados.size * COSTO_POR_PEAJE
        val costoTotal = costoCombustible + costoPeajes

        traslado.kmLlegada = req.kmLlegada
        traslado.fechaHoraLlegada = System.currentTimeMillis()
        traslado.peajesPagados = peajesTexto
        traslado.justificacionDesvio = req.justificacionDesvio
        traslado.costoCombustible = costoCombustible
        traslado.costoPeajes = costoPeajes
        traslado.costoTotal = costoTotal
        traslado.coordenadasGps = req.coordenadasGps
        traslado.fotoOdometroUrl = req.fotoOdometroUrl
        traslado.estado = EstadoTraslado.PENDIENTE
        traslado.estadoSync = EstadoSync.SINCRONIZADO

        // Actualizar km del vehículo
        vehiculoRepository.findById(traslado.vehiculoId).ifPresent { vehiculo ->
            vehiculo.kmActual = req.kmLlegada
            vehiculoRepository.save(vehiculo)
        }

        val guardado = trasladoRepository.save(traslado)
        return TrasladoResponseDto.fromEntity(guardado)
    }

    fun aprobarTraslado(id: Long, req: AprobarTrasladoRequest): TrasladoResponseDto {
        val traslado = trasladoRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Traslado no encontrado")
        }

        val kmDeclarados = (traslado.kmLlegada ?: traslado.kmSalida) - traslado.kmSalida
        traslado.estado = EstadoTraslado.APROBADO
        traslado.comentarioJefe = req.comentario
        traslado.kmAprobados = kmDeclarados
        traslado.estadoSync = EstadoSync.SINCRONIZADO

        val guardado = trasladoRepository.save(traslado)
        return TrasladoResponseDto.fromEntity(guardado)
    }

    fun ajustarAKmOficial(id: Long, req: AjustarTrasladoRequest): TrasladoResponseDto {
        val traslado = trasladoRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Traslado no encontrado")
        }

        traslado.estado = EstadoTraslado.AJUSTADO
        traslado.comentarioJefe = req.comentario
        traslado.kmAprobados = req.kmOficial

        // Recalcular costos según km oficial ajustado
        val peajesCount = if (traslado.peajesPagados.isBlank()) 0 else traslado.peajesPagados.split(",").size
        val nuevoCombustible = req.kmOficial * TARIFA_COMBUSTIBLE_POR_KM
        val peajesCosto = peajesCount * COSTO_POR_PEAJE
        traslado.costoCombustible = nuevoCombustible
        traslado.costoPeajes = peajesCosto
        traslado.costoTotal = nuevoCombustible + peajesCosto
        traslado.estadoSync = EstadoSync.SINCRONIZADO

        val guardado = trasladoRepository.save(traslado)
        return TrasladoResponseDto.fromEntity(guardado)
    }

    fun sincronizarLote(req: SyncBatchRequest): SyncBatchResponse {
        var count = 0
        for (item in req.traslados) {
            val entity = if (item.id > 0 && trasladoRepository.existsById(item.id)) {
                trasladoRepository.findById(item.id).get()
            } else {
                TrasladoEntity()
            }

            entity.tecnicoId = item.tecnicoId
            entity.vehiculoId = item.vehiculoId
            entity.destinoId = item.destinoId
            entity.kmSalida = item.kmSalida
            entity.fechaHoraSalida = item.fechaHoraSalida
            entity.origen = item.origen
            entity.kmLlegada = item.kmLlegada
            entity.fechaHoraLlegada = item.fechaHoraLlegada
            entity.peajesPagados = item.peajesPagados
            entity.justificacionDesvio = item.justificacionDesvio
            entity.comentarioJefe = item.comentarioJefe
            entity.kmAprobados = item.kmAprobados
            entity.estado = item.estado
            entity.estadoSync = EstadoSync.SINCRONIZADO
            entity.costoTotal = item.costoTotal
            entity.costoCombustible = item.costoCombustible
            entity.costoPeajes = item.costoPeajes
            entity.coordenadasGps = item.coordenadasGps
            entity.fotoOdometroUrl = item.fotoOdometroUrl

            trasladoRepository.save(entity)
            count++
        }

        return SyncBatchResponse(
            sincronizados = count,
            total = req.traslados.size,
            mensaje = "Sincronización completada exitosamente"
        )
    }
}
