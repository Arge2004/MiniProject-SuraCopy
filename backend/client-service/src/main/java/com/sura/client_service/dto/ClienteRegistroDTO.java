package com.sura.client_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(
    description = "Datos necesarios para registrar un nuevo cliente en el sistema",
    example = """
        {
            "nombre": "Juan Carlos Pérez García",
            "documento": "12345678",
            "email": "juan.perez@email.com",
            "telefono": "3001234567"
        }
        """
)
public record ClienteRegistroDTO(

    @Schema(
        description = "Nombre completo del cliente",
        example = "Juan Carlos Pérez García",
        requiredMode = Schema.RequiredMode.REQUIRED,
        minLength = 1,
        maxLength = 255
    )
    @NotBlank(message = "El nombre es obligatorio")
    String nombre,

    @Schema(
        description = "Número de documento de identidad del cliente (debe ser único en el sistema)",
        example = "12345678",
        requiredMode = Schema.RequiredMode.REQUIRED,
        minLength = 1,
        maxLength = 50
    )
    @NotBlank(message = "El documento es obligatorio")
    String documento,

    @Schema(
        description = "Dirección de correo electrónico del cliente (debe ser único en el sistema)",
        example = "juan.perez@email.com",
        requiredMode = Schema.RequiredMode.REQUIRED,
        format = "email"
    )
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    String email,

    @Schema(
        description = "Número de teléfono del cliente (campo opcional)",
        example = "3001234567",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED,
        maxLength = 20
    )
    String telefono

) {}
