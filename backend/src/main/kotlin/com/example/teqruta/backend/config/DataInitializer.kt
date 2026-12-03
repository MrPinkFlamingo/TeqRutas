package com.example.teqruta.backend.config

import com.example.teqruta.backend.entity.DestinoEntity
import com.example.teqruta.backend.entity.UsuarioEntity
import com.example.teqruta.backend.entity.VehiculoEntity
import com.example.teqruta.backend.model.Rol
import com.example.teqruta.backend.repository.DestinoRepository
import com.example.teqruta.backend.repository.UsuarioRepository
import com.example.teqruta.backend.repository.VehiculoRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DataInitializer {

    @Bean
    fun initData(
        usuarioRepo: UsuarioRepository,
        vehiculoRepo: VehiculoRepository,
        destinoRepo: DestinoRepository
    ): CommandLineRunner = CommandLineRunner {
        // Inicializar Usuarios de prueba si la base está vacía
        if (usuarioRepo.count() == 0L) {
            usuarioRepo.save(
                UsuarioEntity(
                    rut = "12345678-9",
                    nombre = "Juan",
                    apellido = "Pérez",
                    correo = "tecnico@teqmed.cl",
                    contrasena = "1",
                    rol = Rol.TECNICO
                )
            )
            usuarioRepo.save(
                UsuarioEntity(
                    rut = "98765432-1",
                    nombre = "María",
                    apellido = "González",
                    correo = "jefe@teqmed.cl",
                    contrasena = "1",
                    rol = Rol.JEFE
                )
            )
        }

        // Inicializar Vehículos
        if (vehiculoRepo.count() == 0L) {
            vehiculoRepo.save(
                VehiculoEntity(
                    patente = "ABCD12",
                    marca = "Toyota",
                    modelo = "Hilux",
                    anio = 2022,
                    kmActual = 45230,
                    disponible = true
                )
            )
            vehiculoRepo.save(
                VehiculoEntity(
                    patente = "WXYZ34",
                    marca = "Chevrolet",
                    modelo = "D-Max",
                    anio = 2021,
                    kmActual = 78500,
                    disponible = true
                )
            )
            vehiculoRepo.save(
                VehiculoEntity(
                    patente = "WXYZ35",
                    marca = "Simon",
                    modelo = "Geymer",
                    anio = 2003,
                    kmActual = 3000,
                    disponible = true
                )
            )
        }

        // Inicializar Destinos
        if (destinoRepo.count() == 0L) {
            destinoRepo.save(
                DestinoEntity(
                    nombre = "Hospital Las Higueras",
                    direccion = "Av. Las Higueras 544",
                    ciudad = "Talcahuano",
                    kmOficial = 12.5,
                    peajesDelTramo = "Peaje Autopista Concepción",
                    activo = true
                )
            )
            destinoRepo.save(
                DestinoEntity(
                    nombre = "Clínica Bíobío",
                    direccion = "Av. Los Carrera 1405",
                    ciudad = "Concepción",
                    kmOficial = 8.0,
                    peajesDelTramo = "",
                    activo = true
                )
            )
            destinoRepo.save(
                DestinoEntity(
                    nombre = "Hospital Regional de Concepción",
                    direccion = "San Martín 1436",
                    ciudad = "Concepción",
                    kmOficial = 10.3,
                    peajesDelTramo = "",
                    activo = true
                )
            )
            destinoRepo.save(
                DestinoEntity(
                    nombre = "Duoc",
                    direccion = "Av. Juan Klein",
                    ciudad = "Concepcion",
                    kmOficial = 50.0,
                    peajesDelTramo = "Peaje Autopista Concepción",
                    activo = true
                )
            )
        }
    }
}
