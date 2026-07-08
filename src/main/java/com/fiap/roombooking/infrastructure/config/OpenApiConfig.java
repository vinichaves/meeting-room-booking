package com.fiap.roombooking.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("API de Reserva de Salas de Reunião")
                .description("FIAP Tech Challenge Fase 1 — sistema de reserva de salas "
                        + "construído com DDD e Clean Architecture.")
                .version("1.0.0"));
    }
}
