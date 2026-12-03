package com.example.teqruta.backend.repository

import com.example.teqruta.backend.entity.TrasladoEntity
import com.example.teqruta.backend.model.EstadoTraslado
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface TrasladoRepository : JpaRepository<TrasladoEntity, Long> {
    fun findByTecnicoIdOrderByFechaHoraSalidaDesc(tecnicoId: Long): List<TrasladoEntity>

    fun findFirstByTecnicoIdAndEstado(tecnicoId: Long, estado: EstadoTraslado): TrasladoEntity?

    fun findByEstadoOrderByFechaHoraLlegadaAsc(estado: EstadoTraslado): List<TrasladoEntity>

    @Query("SELECT t FROM TrasladoEntity t WHERE t.estado = com.example.teqruta.backend.model.EstadoTraslado.PENDIENTE AND t.justificacionDesvio != '' ORDER BY t.fechaHoraLlegada ASC")
    fun findPendientesConDesviacion(): List<TrasladoEntity>

    fun findAllByOrderByFechaHoraSalidaDesc(): List<TrasladoEntity>
}
