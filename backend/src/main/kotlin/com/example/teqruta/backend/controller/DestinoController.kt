package com.example.teqruta.backend.controller

import com.example.teqruta.backend.entity.DestinoEntity
import com.example.teqruta.backend.repository.DestinoRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/destinos")
@Tag(name = "Destinos", description = "Endpoints para consultar y administrar clínicas, hospitales y distancias")
class DestinoController(
    private val destinoRepository: DestinoRepository
) {

    @PostMapping
    @Operation(summary = "Agregar un nuevo destino (clínica u hospital)")
    fun crear(@RequestBody destino: DestinoEntity): ResponseEntity<DestinoEntity> {
        val guardado = destinoRepository.save(destino)
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado)
    }

    @GetMapping
    @Operation(summary = "Listar todos los destinos")
    fun getTodos(): ResponseEntity<List<DestinoEntity>> {
        return ResponseEntity.ok(destinoRepository.findAllByOrderByNombreAsc())
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar destinos activos")
    fun getActivos(): ResponseEntity<List<DestinoEntity>> {
        return ResponseEntity.ok(destinoRepository.findAllByActivoTrueOrderByNombreAsc())
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener destino por ID")
    fun getById(@PathVariable id: Long): ResponseEntity<DestinoEntity> {
        val destino = destinoRepository.findById(id)
        return if (destino.isPresent) ResponseEntity.ok(destino.get()) else ResponseEntity.notFound().build()
    }
}
