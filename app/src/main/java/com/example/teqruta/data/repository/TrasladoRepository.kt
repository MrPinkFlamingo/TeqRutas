package com.example.teqruta.data.repository

import com.example.teqruta.data.database.DestinoDao
import com.example.teqruta.data.database.TrasladoDao
import com.example.teqruta.data.database.UsuarioDao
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

    /**
     * Sincroniza catálogos completos (usuarios, destinos y vehículos) desde la API REST hacia Room.
     * Usa @Upsert en los DAOs para no violar restricciones de ForeignKey.RESTRICT.
     */
    suspend fun sincronizarCatalogos(
        destinoDao: DestinoDao,
        vehiculoDao: VehiculoDao,
        usuarioDao: UsuarioDao? = null
    ): Boolean {
        var huboExito = false

        if (usuarioDao != null) {
            try {
                val respUsuarios = apiService.getUsuarios()
                if (respUsuarios.isSuccessful && respUsuarios.body() != null) {
                    respUsuarios.body()!!.forEach { dto ->
                        val claveLocal = usuarioDao.getById(dto.id)?.contrasena ?: "1"
                        usuarioDao.insertar(dto.toEntity(contrasena = claveLocal))
                    }
                    huboExito = true
                }
            } catch (_: Exception) { }
        }

        try {
            val respDestinos = apiService.getTodosLosDestinos()
            if (respDestinos.isSuccessful && respDestinos.body() != null) {
                val remotos = respDestinos.body()!!
                val idsRemotos = remotos.map { it.id }.toSet()
                remotos.forEach { destinoDao.insertar(it.toEntity()) }
                destinoDao.getAllOnce()
                    .filter { it.id !in idsRemotos && it.activo }
                    .forEach { destinoDao.actualizar(it.copy(activo = false)) }
                huboExito = true
            }
        } catch (_: Exception) { }

        try {
            val respVehiculos = apiService.getTodosLosVehiculos()
            if (respVehiculos.isSuccessful && respVehiculos.body() != null) {
                val remotos = respVehiculos.body()!!
                val idsRemotos = remotos.map { it.id }.toSet()
                remotos.forEach { vehiculoDao.insertar(it.toEntity()) }
                vehiculoDao.getAllOnce()
                    .filter { it.id !in idsRemotos && it.disponible }
                    .forEach { vehiculoDao.actualizar(it.copy(disponible = false)) }
                huboExito = true
            }
        } catch (_: Exception) { }

        return huboExito
    }

    // Escritura de datos con sincronización a la API

    /** Inicia un nuevo traslado — guarda en Room y envía a la API */
    suspend fun iniciarTraslado(traslado: Traslado): Long {
        val localId = dao.insertar(
            traslado.copy(
                estado = EstadoTraslado.EN_CURSO,
                estadoSync = EstadoSync.PENDIENTE_SYNC
            )
        ).toInt()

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
        } catch (_: Exception) {
            // Queda en PENDIENTE_SYNC para cuando regrese la conexión
        }

        return localId.toLong()
    }

    /** Finaliza traslado: actualiza en Room y envía a la API */
    suspend fun finalizarTraslado(traslado: Traslado, coordenadasGps: String? = null) {
        val trasladoActualizado = traslado.copy(
            estado = EstadoTraslado.PENDIENTE,
            estadoSync = EstadoSync.PENDIENTE_SYNC,
            fechaHoraLlegada = System.currentTimeMillis()
        )
        dao.actualizar(trasladoActualizado)

        try {
            val peajesLista = if (traslado.peajesPagados.isBlank()) emptyList() else traslado.peajesPagados.split(",")
            val req = FinalizarTrasladoDto(
                kmLlegada = traslado.kmLlegada ?: traslado.kmSalida,
                peajesPagados = peajesLista,
                justificacionDesvio = traslado.justificacionDesvio,
                coordenadasGps = coordenadasGps,
                fotoOdometroUrl = null
            )
            val resp = apiService.finalizarTraslado(traslado.id, req)
            if (resp.isSuccessful && resp.body() != null) {
                dao.insertar(resp.body()!!.toEntity())
            } else if (resp.isSuccessful) {
                dao.actualizarSync(traslado.id, EstadoSync.SINCRONIZADO)
            }
        } catch (_: Exception) {
            // Queda guardado localmente en PENDIENTE_SYNC
        }
    }

    /** Jefe aprueba el traslado tal como fue declarado */
    suspend fun aprobarTraslado(id: Int, comentario: String) {
        val traslado = dao.getById(id) ?: return
        dao.actualizar(
            traslado.copy(
                estado = EstadoTraslado.APROBADO,
                comentarioJefe = comentario,
                kmAprobados = traslado.kmLlegada?.minus(traslado.kmSalida),
                estadoSync = EstadoSync.PENDIENTE_SYNC
            )
        )

        try {
            val resp = apiService.aprobarTraslado(id, AprobarTrasladoDto(comentario))
            if (resp.isSuccessful && resp.body() != null) {
                dao.insertar(resp.body()!!.toEntity())
            } else if (resp.isSuccessful) {
                dao.actualizarSync(id, EstadoSync.SINCRONIZADO)
            }
        } catch (_: Exception) {
            // Servidor offline
        }
    }

    /** Jefe ajusta los km al oficial del tramo por desvío de ruta */
    suspend fun ajustarAKmOficial(id: Int, kmOficial: Int, comentario: String) {
        val traslado = dao.getById(id) ?: return
        dao.actualizar(
            traslado.copy(
                estado = EstadoTraslado.AJUSTADO,
                comentarioJefe = comentario,
                kmAprobados = kmOficial,
                estadoSync = EstadoSync.PENDIENTE_SYNC
            )
        )

        try {
            val resp = apiService.ajustarTraslado(id, AjustarTrasladoDto(kmOficial, comentario))
            if (resp.isSuccessful && resp.body() != null) {
                dao.insertar(resp.body()!!.toEntity())
            } else if (resp.isSuccessful) {
                dao.actualizarSync(id, EstadoSync.SINCRONIZADO)
            }
        } catch (_: Exception) {
            // Servidor offline
        }
    }

    /** Sincroniza hacia la app los traslados remotos registrados en el servidor */
    suspend fun descargarTrasladosRemotos(tecnicoId: Int? = null, esJefe: Boolean = false): Boolean {
        return try {
            val resp = when {
                esJefe -> apiService.getTodosLosTraslados()
                tecnicoId != null -> apiService.getTrasladosTecnico(tecnicoId)
                else -> return false
            }

            if (resp.isSuccessful && resp.body() != null) {
                val remotos = resp.body()!!
                val idsRemotos = remotos.map { it.id }.toSet()
                remotos.forEach { dao.insertar(it.toEntity()) }

                // Eliminar localmente traslados previamente sincronizados que ya no existen en el servidor
                dao.getAllOnce()
                    .filter { local ->
                        val perteneceAlAmbito = esJefe || local.tecnicoId == tecnicoId
                        perteneceAlAmbito &&
                            local.estadoSync == EstadoSync.SINCRONIZADO &&
                            local.id !in idsRemotos
                    }
                    .forEach { dao.eliminar(it) }
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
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
        val peajes = peajesPagados.size * costoPorPeaje
        val total = combustible + peajes
        return Triple(total, combustible, peajes)
    }
}
