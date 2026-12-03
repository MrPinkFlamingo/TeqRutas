package com.example.teqruta.backend.service

import com.example.teqruta.backend.dto.AprobarTrasladoRequest
import com.example.teqruta.backend.dto.FinalizarTrasladoRequest
import com.example.teqruta.backend.dto.IniciarTrasladoRequest
import com.example.teqruta.backend.entity.TrasladoEntity
import com.example.teqruta.backend.model.EstadoTraslado
import com.example.teqruta.backend.repository.DestinoRepository
import com.example.teqruta.backend.repository.TrasladoRepository
import com.example.teqruta.backend.repository.VehiculoRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.web.server.ResponseStatusException
import java.util.*

@ExtendWith(MockitoExtension::class)
class TrasladoServiceTest {

    @Mock
    private lateinit var trasladoRepository: TrasladoRepository

    @Mock
    private lateinit var vehiculoRepository: VehiculoRepository

    @Mock
    private lateinit var destinoRepository: DestinoRepository

    @InjectMocks
    private lateinit var trasladoService: TrasladoService

    @Test
    fun finalizarTraslado_calculaCostosDeCombustibleYPeajes() {
        // Arrange: Viaje que inició en 10.000 km y finaliza en 10.020 km (20 km recorridos) con 1 peaje
        val entidad = TrasladoEntity(
            id = 1,
            tecnicoId = 1,
            vehiculoId = 1,
            destinoId = 1,
            kmSalida = 10000,
            estado = EstadoTraslado.EN_CURSO
        )
        `when`(trasladoRepository.findById(1L)).thenReturn(Optional.of(entidad))
        `when`(trasladoRepository.save(org.mockito.ArgumentMatchers.any(TrasladoEntity::class.java))).thenAnswer { it.arguments[0] }
        `when`(vehiculoRepository.findById(1L)).thenReturn(Optional.empty())

        val request = FinalizarTrasladoRequest(
            kmLlegada = 10020,
            peajesPagados = listOf("Peaje Autopista"),
            justificacionDesvio = "Ruta directa"
        )

        // Act
        val resultado = trasladoService.finalizarTraslado(1L, request)

        // Assert: 20 km * 150 = $3.000 combustible + $2.200 peaje = $5.200 total
        assertEquals(3000.0, resultado.costoCombustible)
        assertEquals(2200.0, resultado.costoPeajes)
        assertEquals(5200.0, resultado.costoTotal)
        assertEquals(EstadoTraslado.PENDIENTE, resultado.estado)
    }

    @Test
    fun finalizarTraslado_kmLlegadaMenorOIgualASalida_lanzaBadRequest() {
        val entidad = TrasladoEntity(
            id = 1,
            kmSalida = 10000,
            estado = EstadoTraslado.EN_CURSO
        )
        `when`(trasladoRepository.findById(1L)).thenReturn(Optional.of(entidad))

        val request = FinalizarTrasladoRequest(
            kmLlegada = 9990 // Odómetro inválido (menor al de salida)
        )

        assertThrows(ResponseStatusException::class.java) {
            trasladoService.finalizarTraslado(1L, request)
        }
    }
}
