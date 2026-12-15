package com.alejandro.huespedes.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                        .title("API de Huespedes")
                        .version("1.0.0")
                        .description("API para la gestión de huespedes"))
                .servers(List.of(
                                new Server()
                                        .url("http://localhost:8080/api/huespedes")
                                        .description("Servidor de API Gateway"),
                                new Server()
                                        .url("http://localhost:8081")
                                        .description("Servidor de localhost")
                        )

                );
    }
}
