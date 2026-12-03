package com.example.teqruta.backend.controller

import com.example.teqruta.backend.entity.VehiculoEntity
import com.example.teqruta.backend.repository.VehiculoRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/vehiculos")
@Tag(name = "Vehículos", description = "Endpoints para consultar y administrar catálogo de vehículos")
class VehiculoController(
    private val vehiculoRepository: VehiculoRepository
) {

    @PostMapping
    @Operation(summary = "Agregar un nuevo vehículo a la flota")
    fun crear(@RequestBody vehiculo: VehiculoEntity): ResponseEntity<VehiculoEntity> {
        val guardado = vehiculoRepository.save(vehiculo)
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado)
    }

    @GetMapping
    @Operation(summary = "Listar todos los vehículos")
    fun getTodos(): ResponseEntity<List<VehiculoEntity>> {
        return ResponseEntity.ok(vehiculoRepository.findAllByOrderByPatenteAsc())
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Listar solo vehículos disponibles")
    fun getDisponibles(): ResponseEntity<List<VehiculoEntity>> {
        return ResponseEntity.ok(vehiculoRepository.findAllByDisponibleTrueOrderByPatenteAsc())
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener vehículo por ID")
    fun getById(@PathVariable id: Long): ResponseEntity<VehiculoEntity> {
        val vehiculo = vehiculoRepository.findById(id)
        return if (vehiculo.isPresent) ResponseEntity.ok(vehiculo.get()) else ResponseEntity.notFound().build()
    }
}
