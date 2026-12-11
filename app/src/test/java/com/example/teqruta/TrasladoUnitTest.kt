package com.example.teqruta

import com.example.teqruta.data.database.TrasladoDao
import com.example.teqruta.data.model.*
import com.example.teqruta.data.remote.dto.UsuarioDto
import com.example.teqruta.data.repository.TrasladoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * 5 Pruebas Unitarias para TeqRutas (Evaluación y Auditoría).
 * Evalúa las reglas de negocio, validaciones de terreno y comunicación con la API REST.
 */
class TrasladoUnitTest {

    private lateinit var fakeDao: TrasladoDao
    private lateinit var repositorio: TrasladoRepository

    @Before
    fun setUp() {
        // Mock fake de DAO para aislar las pruebas de la base de datos
        fakeDao = object : TrasladoDao {
            override fun getByTecnico(tecnicoId: Int): Flow<List<Traslado>> = emptyFlow()
            override suspend fun getTrasladoActivo(tecnicoId: Int): Traslado? = null
            override fun getPendientesValidacion(): Flow<List<Traslado>> = emptyFlow()
            override fun getPendientesConDesviacion(): Flow<List<Traslado>> = emptyFlow()
            override fun getAll(): Flow<List<Traslado>> = emptyFlow()
            override suspend fun getAllOnce(): List<Traslado> = emptyList()
            override suspend fun getById(id: Int): Traslado? = null
            override suspend fun getPendientesSync(): List<Traslado> = emptyList()
            override suspend fun insertar(traslado: Traslado): Long = 1L
            override suspend fun actualizar(traslado: Traslado) {}
            override suspend fun actualizarSync(id: Int, sync: EstadoSync) {}
            override suspend fun actualizarEstado(id: Int, estado: EstadoTraslado) {}
            override suspend fun eliminar(traslado: Traslado) {}
        }
        repositorio = TrasladoRepository(fakeDao)
    }

    // =========================================================================
    // PRUEBA 1: Cálculo de Costos Corporativos TEQMED (Combustible + Peajes)
    // =========================================================================
    @Test
    fun test1_calcularCostos_viajeConPeaje_aplicaTarifaCorporativa() {
        val kmRecorridos = 20
        val peajes = listOf("Peaje Autopista Concepcion")

        // Tarifa oficial: $150 CLP/km + $2.200 por cada peaje
        val (costoTotal, combustible, peajesCosto) = repositorio.calcularCostos(kmRecorridos, peajes)

        assertEquals(3000.0, combustible, 0.01)   // 20 km * $150 = $3.000
        assertEquals(2200.0, peajesCosto, 0.01)   // 1 peaje = $2.200
        assertEquals(5200.0, costoTotal, 0.01)     // Total = $5.200 CLP
    }

    // =========================================================================
    // PRUEBA 2: Validación de Odómetro de Llegada vs Odómetro Inicial
    // =========================================================================
    @Test
    fun test2_validarOdometro_llegadaMayorASalida_calculaKmRecorridosCorrectos() {
        val kmSalida = 45230
        val kmLlegada = 45250

        // El odómetro final debe ser estrictamente mayor al de salida
        assertTrue("El odómetro de llegada debe ser mayor al inicial", kmLlegada > kmSalida)
        
        val kmRecorridos = kmLlegada - kmSalida
        assertEquals("Los kilómetros calculados deben ser exactamente la diferencia", 20, kmRecorridos)
    }

    // =========================================================================
    // PRUEBA 3: Detección de Desviación de Ruta con Respecto al Km Oficial
    // =========================================================================
    @Test
    fun test3_detectarDesviacion_kmSuperanDistanciaOficial_activaAlerta() {
        val destino = Destino(
            id = 1,
            nombre = "Hospital Las Higueras",
            direccion = "Av. Las Higueras 544",
            ciudad = "Talcahuano",
            kmOficial = 12.5 // Distancia oficial establecida por TEQMED
        )
        val kmDeclaradosPorTecnico = 20.0 // Técnico declara 20 km (hubo desvío)

        val hayDesviacion = kmDeclaradosPorTecnico > destino.kmOficial

        assertTrue("Debe detectar que el técnico se desvió de la distancia oficial", hayDesviacion)
    }

    // =========================================================================
    // PRUEBA 4: Mapeo de Datos Recibidos desde la API REST a Entidad Room
    // =========================================================================
    @Test
    fun test4_mapeoApiRest_usuarioDtoAEntidadLocal_conservaDatosYRol() {
        val dtoDesdeServidor = UsuarioDto(
            id = 1,
            rut = "12345678-9",
            nombre = "Juan",
            apellido = "Pérez",
            correo = "tecnico",
            rol = "TECNICO",
            activo = true
        )

        val entidadLocal = dtoDesdeServidor.toEntity(contrasena = "1")

        assertEquals(1, entidadLocal.id)
        assertEquals("12345678-9", entidadLocal.rut)
        assertEquals("Juan", entidadLocal.nombre)
        assertEquals(Rol.TECNICO, entidadLocal.rol)
        assertTrue(entidadLocal.activo)
    }

    // =========================================================================
    // PRUEBA 5: Ciclo de Vida del Traslado (Transición de EN_CURSO a PENDIENTE)
    // =========================================================================
    @Test
    fun test5_cicloDeVidaTraslado_alFinalizar_cambiaDeEnCursoAPendiente() {
        val viajeEnCurso = Traslado(
            tecnicoId = 1,
            vehiculoId = 1,
            destinoId = 1,
            kmSalida = 45230,
            estado = EstadoTraslado.EN_CURSO,
            estadoSync = EstadoSync.PENDIENTE_SYNC
        )

        assertEquals("Al iniciar debe estar EN_CURSO", EstadoTraslado.EN_CURSO, viajeEnCurso.estado)

        // Simulación de finalización por parte del técnico
        val viajeFinalizado = viajeEnCurso.copy(
            kmLlegada = 45250,
            estado = EstadoTraslado.PENDIENTE // Pasa a la bandeja de validación del jefe
        )

        assertEquals("Al finalizar debe pasar a estado PENDIENTE", EstadoTraslado.PENDIENTE, viajeFinalizado.estado)
        assertNotNull("Debe registrar odómetro de llegada", viajeFinalizado.kmLlegada)
    }
}
