package com.example.teqruta.backend.repository

import com.example.teqruta.backend.entity.VehiculoEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface VehiculoRepository : JpaRepository<VehiculoEntity, Long> {
    fun findAllByDisponibleTrueOrderByPatenteAsc(): List<VehiculoEntity>
    fun findAllByOrderByPatenteAsc(): List<VehiculoEntity>
}
