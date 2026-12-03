package com.example.teqruta.data.remote.dto

import com.example.teqruta.data.model.*
import com.google.gson.annotations.SerializedName

// DTOs de Autenticación
data class LoginRequestDto(
    @SerializedName("credencial") val credencial: String,
    @SerializedName("contrasena") val contrasena: String
)

data class UsuarioDto(
    @SerializedName("id") val id: Int,
    @SerializedName("rut") val rut: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("activo") val activo: Boolean
) {
    fun toEntity(contrasena: String = "1"): Usuario = Usuario(
        id = id,
        rut = rut,
        nombre = nombre,
        apellido = apellido,
        correo = correo,
        contrasena = contrasena,
        rol = Rol.valueOf(rol),
        activo = activo
    )
}

data class LoginResponseDto(
    @SerializedName("usuario") val usuario: UsuarioDto,
    @SerializedName("token") val token: String,
    @SerializedName("mensaje") val mensaje: String? = null
)

// DTOs de Catálogos
data class VehiculoDto(
    @SerializedName("id") val id: Int,
    @SerializedName("patente") val patente: String,
    @SerializedName("marca") val marca: String,
    @SerializedName("modelo") val modelo: String,
    @SerializedName("anio") val anio: Int,
    @SerializedName("kmActual") val kmActual: Int,
    @SerializedName("disponible") val disponible: Boolean
) {
    fun toEntity(): Vehiculo = Vehiculo(
        id = id,
        patente = patente,
        marca = marca,
        modelo = modelo,
        anio = anio,
        kmActual = kmActual,
        disponible = disponible
    )
}

data class DestinoDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("ciudad") val ciudad: String,
    @SerializedName("kmOficial") val kmOficial: Double,
    @SerializedName("peajesDelTramo") val peajesDelTramo: String?,
    @SerializedName("activo") val activo: Boolean
) {
    fun toEntity(): Destino = Destino(
        id = id,
        nombre = nombre,
        direccion = direccion,
        ciudad = ciudad,
        kmOficial = kmOficial,
        peajesDelTramo = peajesDelTramo ?: "",
        activo = activo
    )
}

// DTOs de Traslados
data class IniciarTrasladoDto(
    @SerializedName("tecnicoId") val tecnicoId: Int,
    @SerializedName("vehiculoId") val vehiculoId: Int,
    @SerializedName("destinoId") val destinoId: Int,
    @SerializedName("kmSalida") val kmSalida: Int,
    @SerializedName("origen") val origen: String = "Base TEQMED"
)

data class FinalizarTrasladoDto(
    @SerializedName("kmLlegada") val kmLlegada: Int,
    @SerializedName("peajesPagados") val peajesPagados: List<String>,
    @SerializedName("justificacionDesvio") val justificacionDesvio: String,
    @SerializedName("coordenadasGps") val coordenadasGps: String?,
    @SerializedName("fotoOdometroUrl") val fotoOdometroUrl: String?
)

data class AprobarTrasladoDto(
    @SerializedName("comentario") val comentario: String
)

data class AjustarTrasladoDto(
    @SerializedName("kmOficial") val kmOficial: Int,
    @SerializedName("comentario") val comentario: String
)

data class TrasladoResponseDto(
    @SerializedName("id") val id: Int,
    @SerializedName("tecnicoId") val tecnicoId: Int,
    @SerializedName("vehiculoId") val vehiculoId: Int,
    @SerializedName("destinoId") val destinoId: Int,
    @SerializedName("kmSalida") val kmSalida: Int,
    @SerializedName("fechaHoraSalida") val fechaHoraSalida: Long,
    @SerializedName("origen") val origen: String,
    @SerializedName("kmLlegada") val kmLlegada: Int?,
    @SerializedName("fechaHoraLlegada") val fechaHoraLlegada: Long?,
    @SerializedName("peajesPagados") val peajesPagados: String?,
    @SerializedName("justificacionDesvio") val justificacionDesvio: String?,
    @SerializedName("comentarioJefe") val comentarioJefe: String?,
    @SerializedName("kmAprobados") val kmAprobados: Int?,
    @SerializedName("estado") val estado: String,
    @SerializedName("estadoSync") val estadoSync: String,
    @SerializedName("costoTotal") val costoTotal: Double?,
    @SerializedName("costoCombustible") val costoCombustible: Double?,
    @SerializedName("costoPeajes") val costoPeajes: Double?
) {
    fun toEntity(): Traslado = Traslado(
        id = id,
        tecnicoId = tecnicoId,
        vehiculoId = vehiculoId,
        destinoId = destinoId,
        kmSalida = kmSalida,
        fechaHoraSalida = fechaHoraSalida,
        origen = origen,
        kmLlegada = kmLlegada,
        fechaHoraLlegada = fechaHoraLlegada,
        peajesPagados = peajesPagados ?: "",
        justificacionDesvio = justificacionDesvio ?: "",
        comentarioJefe = comentarioJefe ?: "",
        kmAprobados = kmAprobados,
        estado = EstadoTraslado.valueOf(estado),
        estadoSync = EstadoSync.SINCRONIZADO,
        costoTotal = costoTotal,
        costoCombustible = costoCombustible,
        costoPeajes = costoPeajes
    )
}

data class SyncBatchDto(
    @SerializedName("traslados") val traslados: List<TrasladoResponseDto>
)

data class SyncBatchResponseDto(
    @SerializedName("sincronizados") val sincronizados: Int,
    @SerializedName("total") val total: Int,
    @SerializedName("mensaje") val mensaje: String
)
