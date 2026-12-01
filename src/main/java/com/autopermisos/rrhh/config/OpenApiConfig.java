package com.autopermisos.rrhh.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI autopermisosOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Autopermisos RRHH API")
                        .version("v1")
                        .description("API para la gestión de autopermisos del área de Recursos Humanos"));
    }
}
