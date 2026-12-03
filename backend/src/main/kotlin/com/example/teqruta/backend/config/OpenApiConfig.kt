package com.example.teqruta.backend.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {
    @Bean
    fun customOpenAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("TeqRuta REST API - TEQMED SpA")
                    .version("1.0.0")
                    .description("API REST para gestión, sincronización y auditoría de traslados en terreno (técnicos y jefes).")
                    .contact(Contact().name("Equipo de Desarrollo TeqRuta"))
            )
    }
}
