package com.example.teqruta.data.repository

import com.example.teqruta.data.database.DestinoDao
import com.example.teqruta.data.database.TrasladoDao
import com.example.teqruta.data.database.VehiculoDao
import com.example.teqruta.data.model.EstadoSync
import com.example.teqruta.data.model.EstadoTraslado
import com.example.teqruta.data.model.Traslado
import com.example.teqruta.data.remote.RetrofitClient
import com.example.teqruta.data.remote.dto.*
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio de Traslados (Arquitectura Offline-First).
 * Mantiene la base de datos local Room como Fuente Única de Verdad (SSOT)
 * y sincroniza bidireccionalmente con la API REST (Spring Boot / Docker).
 */
class TrasladoRepository(private val dao: TrasladoDao) {

    private val apiService = RetrofitClient.apiService

    // Consultas reactivas Flow desde Room
    fun getTrasladosDeTecnico(tecnicoId: Int): Flow<List<Traslado>> =
        dao.getByTecnico(tecnicoId)

    fun getPendientesValidacion(): Flow<List<Traslado>> =
        dao.getPendientesValidacion()

    fun getPendientesConDesviacion(): Flow<List<Traslado>> =
        dao.getPendientesConDesviacion()

    fun getTodos(): Flow<List<Traslado>> =
        dao.getAll()

    // Consultas suspendidas
    suspend fun getTrasladoActivo(tecnicoId: Int): Traslado? =
        dao.getTrasladoActivo(tecnicoId)

    suspend fun getById(id: Int): Traslado? =
        dao.getById(id)

    // Sincronización de Catálogos (Destinos y Vehículos)
    suspend fun sincronizarCatalogos(destinoDao: DestinoDao, vehiculoDao: VehiculoDao) {
        try {
            // Descargar destinos de la API y actualizar Room
            val respDestinos = apiService.getDestinosActivos()
            if (respDestinos.isSuccessful && respDestinos.body() != null) {
                respDestinos.body()!!.forEach { dto ->
                    destinoDao.insertar(dto.toEntity())
                }
            }

            // Descargar vehículos de la API y actualizar Room
            val respVehiculos = apiService.getVehiculosDisponibles()
            if (respVehiculos.isSuccessful && respVehiculos.body() != null) {
                respVehiculos.body()!!.forEach { dto ->
                    vehiculoDao.insertar(dto.toEntity())
                }
            }
        } catch (e: Exception) {
            // Sin conexión o API apagada: la app sigue usando los datos guardados en Room
        }
    }

    // Escritura de datos con sincronización a la API

    /** Inicia un nuevo traslado — guarda en Room y envía a la API */
    suspend fun iniciarTraslado(traslado: Traslado): Long {
        // 1. Guardar primero en Room
        val localId = dao.insertar(traslado.copy(
            estado     = EstadoTraslado.EN_CURSO,
            estadoSync = EstadoSync.PENDIENTE_SYNC
        )).toInt()

        // 2. Intentar sincronizar con la API REST
        try {
            val req = IniciarTrasladoDto(
                tecnicoId = traslado.tecnicoId,
                vehiculoId = traslado.vehiculoId,
                destinoId = traslado.destinoId,
                kmSalida = traslado.kmSalida,
                origen = traslado.origen
            )
            val resp = apiService.iniciarTraslado(req)
            if (resp.isSuccessful && resp.body() != null) {
                val trasladoServidor = resp.body()!!.toEntity()
                if (trasladoServidor.id != localId) {
                    dao.getById(localId)?.let { dao.eliminar(it) }
                }
                dao.insertar(trasladoServidor)
                return trasladoServidor.id.toLong()
            } else if (resp.isSuccessful) {
                dao.actualizarSync(localId, EstadoSync.SINCRONIZADO)
            }
        } catch (e: Exception) {
            // Queda en PENDIENTE_SYNC para cuando regrese la conexión
        }

        return localId.toLong()
    }

    /** Finaliza traslado: actualiza en Room y envía a la API */
    suspend fun finalizarTraslado(traslado: Traslado) {
        val trasladoActualizado = traslado.copy(
            estado          = EstadoTraslado.PENDIENTE,
            estadoSync      = EstadoSync.PENDIENTE_SYNC,
            fechaHoraLlegada = System.currentTimeMillis()
        )
        dao.actualizar(trasladoActualizado)

        // Sincronizar con la API
        try {
            val peajesLista = if (traslado.peajesPagados.isBlank()) emptyList() else traslado.peajesPagados.split(",")
            val req = FinalizarTrasladoDto(
                kmLlegada = traslado.kmLlegada ?: traslado.kmSalida,
                peajesPagados = peajesLista,
                justificacionDesvio = traslado.justificacionDesvio,
                coordenadasGps = null,
                fotoOdometroUrl = null
            )
            val resp = apiService.finalizarTraslado(traslado.id, req)
            if (resp.isSuccessful) {
                dao.actualizarSync(traslado.id, EstadoSync.SINCRONIZADO)
            }
        } catch (e: Exception) {
            // Queda guardado localmente en PENDIENTE_SYNC
        }
    }

    /** Jefe aprueba el traslado tal como fue declarado */
    suspend fun aprobarTraslado(id: Int, comentario: String) {
        val traslado = dao.getById(id) ?: return
        dao.actualizar(traslado.copy(
            estado          = EstadoTraslado.APROBADO,
            comentarioJefe  = comentario,
            kmAprobados     = traslado.kmLlegada?.minus(traslado.kmSalida),
            estadoSync      = EstadoSync.PENDIENTE_SYNC
        ))

        try {
            val resp = apiService.aprobarTraslado(id, AprobarTrasladoDto(comentario))
            if (resp.isSuccessful) {
                dao.actualizarSync(id, EstadoSync.SINCRONIZADO)
            }
        } catch (e: Exception) {
            // Servidor offline
        }
    }

    /** Jefe ajusta los km al oficial del tramo por desvío de ruta */
    suspend fun ajustarAKmOficial(id: Int, kmOficial: Int, comentario: String) {
        val traslado = dao.getById(id) ?: return
        dao.actualizar(traslado.copy(
            estado         = EstadoTraslado.AJUSTADO,
            comentarioJefe = comentario,
            kmAprobados    = kmOficial,
            estadoSync     = EstadoSync.PENDIENTE_SYNC
        ))

        try {
            val resp = apiService.ajustarTraslado(id, AjustarTrasladoDto(kmOficial, comentario))
            if (resp.isSuccessful) {
                dao.actualizarSync(id, EstadoSync.SINCRONIZADO)
            }
        } catch (e: Exception) {
            // Servidor offline
        }
    }

    /** Sincroniza hacia la app los traslados remotos registrados en el servidor */
    suspend fun descargarTrasladosRemotos(tecnicoId: Int? = null, esJefe: Boolean = false) {
        try {
            if (esJefe) {
                val resp = apiService.getPendientesValidacion()
                if (resp.isSuccessful && resp.body() != null) {
                    resp.body()!!.forEach { dto ->
                        dao.insertar(dto.toEntity())
                    }
                }
            } else if (tecnicoId != null) {
                val resp = apiService.getTrasladosTecnico(tecnicoId)
                if (resp.isSuccessful && resp.body() != null) {
                    resp.body()!!.forEach { dto ->
                        dao.insertar(dto.toEntity())
                    }
                }
            }
        } catch (e: Exception) {
            // Sin conexión
        }
    }

    suspend fun actualizarSync(id: Int, sync: EstadoSync) =
        dao.actualizarSync(id, sync)

    suspend fun eliminar(traslado: Traslado) =
        dao.eliminar(traslado)

    // Calculo de costos de traslado
    fun calcularCostos(
        kmRecorridos: Int,
        peajesPagados: List<String>,
        tarifaCombustiblePorKm: Double = 150.0,
        costoPorPeaje: Double = 2200.0
    ): Triple<Double, Double, Double> {
        val combustible = kmRecorridos * tarifaCombustiblePorKm
        val peajes      = peajesPagados.size * costoPorPeaje
        val total       = combustible + peajes
        return Triple(total, combustible, peajes)
    }
}
