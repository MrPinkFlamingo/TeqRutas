package com.example.teqruta.backend.controller

import com.example.teqruta.backend.dto.*
import com.example.teqruta.backend.service.TrasladoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/traslados")
@Tag(name = "Traslados", description = "Ciclo de vida de traslados: inicio, finalización, auditoría y sincronización")
class TrasladoController(
    private val trasladoService: TrasladoService
) {

    @GetMapping
    @Operation(summary = "Listar todos los traslados")
    fun getTodos(): ResponseEntity<List<TrasladoResponseDto>> {
        return ResponseEntity.ok(trasladoService.getTodos())
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener traslado por ID")
    fun getById(@PathVariable id: Long): ResponseEntity<TrasladoResponseDto> {
        return ResponseEntity.ok(trasladoService.getById(id))
    }

    @GetMapping("/tecnico/{tecnicoId}")
    @Operation(summary = "Listar traslados de un técnico específico")
    fun getPorTecnico(@PathVariable tecnicoId: Long): ResponseEntity<List<TrasladoResponseDto>> {
        return ResponseEntity.ok(trasladoService.getTrasladosDeTecnico(tecnicoId))
    }

    @GetMapping("/tecnico/{tecnicoId}/activo")
    @Operation(summary = "Consultar si el técnico tiene un traslado activo en curso")
    fun getActivo(@PathVariable tecnicoId: Long): ResponseEntity<TrasladoResponseDto> {
        val activo = trasladoService.getTrasladoActivo(tecnicoId)
        return if (activo != null) ResponseEntity.ok(activo) else ResponseEntity.noContent().build()
    }

    @GetMapping("/pendientes")
    @Operation(summary = "Bandeja del Jefe: Listar todos los traslados pendientes de validación")
    fun getPendientes(): ResponseEntity<List<TrasladoResponseDto>> {
        return ResponseEntity.ok(trasladoService.getPendientesValidacion())
    }

    @GetMapping("/desviaciones")
    @Operation(summary = "Bandeja del Jefe: Listar traslados pendientes con justificación de desvío")
    fun getDesviaciones(): ResponseEntity<List<TrasladoResponseDto>> {
        return ResponseEntity.ok(trasladoService.getPendientesConDesviacion())
    }

    @PostMapping
    @Operation(summary = "Técnico: Iniciar un nuevo traslado")
    fun iniciarTraslado(@RequestBody request: IniciarTrasladoRequest): ResponseEntity<TrasladoResponseDto> {
        val iniciado = trasladoService.iniciarTraslado(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(iniciado)
    }

    @PutMapping("/{id}/finalizar")
    @Operation(summary = "Técnico: Finalizar traslado con odómetro de llegada, peajes y evidencia")
    fun finalizarTraslado(
        @PathVariable id: Long,
        @RequestBody request: FinalizarTrasladoRequest
    ): ResponseEntity<TrasladoResponseDto> {
        val finalizado = trasladoService.finalizarTraslado(id, request)
        return ResponseEntity.ok(finalizado)
    }

    @PutMapping("/{id}/aprobar")
    @Operation(summary = "Jefe: Aprobar traslado tal como fue declarado")
    fun aprobarTraslado(
        @PathVariable id: Long,
        @RequestBody request: AprobarTrasladoRequest
    ): ResponseEntity<TrasladoResponseDto> {
        val aprobado = trasladoService.aprobarTraslado(id, request)
        return ResponseEntity.ok(aprobado)
    }

    @PutMapping("/{id}/ajustar")
    @Operation(summary = "Jefe: Ajustar traslado a los kilómetros oficiales del tramo")
    fun ajustarTraslado(
        @PathVariable id: Long,
        @RequestBody request: AjustarTrasladoRequest
    ): ResponseEntity<TrasladoResponseDto> {
        val ajustado = trasladoService.ajustarAKmOficial(id, request)
        return ResponseEntity.ok(ajustado)
    }

    @PostMapping("/sync")
    @Operation(summary = "Offline-First: Sincronizar un lote de traslados guardados localmente")
    fun sincronizarLote(@RequestBody request: SyncBatchRequest): ResponseEntity<SyncBatchResponse> {
        val resultado = trasladoService.sincronizarLote(request)
        return ResponseEntity.ok(resultado)
    }
}
