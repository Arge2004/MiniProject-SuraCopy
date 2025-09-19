package com.sura.events;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(
    description = "Evento que se publica en RabbitMQ cuando un cliente es registrado exitosamente en el sistema",
    example = """
        {
            "clienteId": "550e8400-e29b-41d4-a716-446655440000",
            "nombre": "Juan Carlos Pérez García",
            "documento": "12345678",
            "email": "juan.perez@email.com",
            "fechaCreacion": "2025-09-16T10:30:00"
        }
        """
)
public record ClienteRegistradoEvent(

    @Schema(
        description = "Identificador único del cliente que fue registrado",
        example = "550e8400-e29b-41d4-a716-446655440000"
    )
    UUID clienteId,

    @Schema(
        description = "Nombre completo del cliente registrado",
        example = "Juan Carlos Pérez García"
    )
    String nombre,

    @Schema(
        description = "Número de documento de identidad del cliente registrado",
        example = "12345678"
    )
    String documento,

    @Schema(
        description = "Dirección de correo electrónico del cliente registrado",
        example = "juan.perez@email.com",
        format = "email"
    )
    String email,

    @Schema(
        description = "Fecha y hora en que se registró el cliente en el sistema",
        example = "2025-09-16T10:30:00",
        type = "string",
        format = "date-time"
    )
    LocalDateTime fechaCreacion
) {}
