package com.sura.client_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:client-service}")
    private String applicationName;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Servicio de Clientes - SURA")
                        .description("""
                                ## Microservicio de Gestión de Clientes
                                
                                Este microservicio forma parte del ecosistema SURA y es responsable de:
                                
                                * 📝 **Registro de clientes**: Permite crear nuevos clientes en el sistema
                                * 💾 **Persistencia**: Almacena la información de clientes en PostgreSQL
                                * 📢 **Eventos**: Publica eventos de negocio via RabbitMQ cuando se registran clientes
                                * ✅ **Validación**: Valida la integridad de los datos de entrada
                                
                                ### Tecnologías Utilizadas
                                - Spring Boot 3.5.5
                                - Java 21
                                - PostgreSQL
                                - RabbitMQ
                                - Spring Data JPA
                                - Jakarta Validation
                                
                                ### Eventos Publicados
                                Cuando se registra un cliente exitosamente, se publica un evento `ClienteRegistradoEvent` 
                                en RabbitMQ con exchange `cliente_events_exchange` y routing key `cliente.registrado`.
                                """)
                        .version("1.0.0"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Servidor de Desarrollo")
                ));
    }
}
