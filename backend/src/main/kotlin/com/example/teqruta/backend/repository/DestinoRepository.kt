package com.example.teqruta.backend.repository

import com.example.teqruta.backend.entity.DestinoEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface DestinoRepository : JpaRepository<DestinoEntity, Long> {
    fun findAllByActivoTrueOrderByNombreAsc(): List<DestinoEntity>
    fun findAllByOrderByNombreAsc(): List<DestinoEntity>
}
