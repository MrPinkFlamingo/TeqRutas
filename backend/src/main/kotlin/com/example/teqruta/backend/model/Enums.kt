package com.example.teqruta.backend.model

enum class Rol {
    TECNICO,
    JEFE
}

enum class EstadoTraslado {
    EN_CURSO,
    FINALIZADO,
    PENDIENTE,
    APROBADO,
    AJUSTADO,
    RECHAZADO
}

enum class EstadoSync {
    SINCRONIZADO,
    PENDIENTE_SYNC,
    ERROR_SYNC
}
