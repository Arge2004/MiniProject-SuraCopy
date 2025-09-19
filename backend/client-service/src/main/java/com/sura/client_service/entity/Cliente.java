package com.sura.client_service.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "clientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Entidad que representa un cliente en el sistema SURA")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(
        description = "Identificador único del cliente generado automáticamente",
        example = "550e8400-e29b-41d4-a716-446655440000",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private UUID id;

    @Column(nullable = false)
    @Schema(
        description = "Nombre completo del cliente",
        example = "Juan Carlos Pérez García",
        required = true
    )
    private String nombre;

    @Column(nullable = false, unique = true)
    @Schema(
        description = "Número de documento de identidad único del cliente",
        example = "12345678",
        required = true
    )
    private String documento;

    @Column(nullable = false)
    @Schema(
        description = "Dirección de correo electrónico del cliente",
        example = "juan.perez@email.com",
        required = true
    )
    private String email;

    @Schema(
        description = "Número de teléfono del cliente",
        example = "3001234567"
    )
    private String telefono;

    @Column(name = "estado")
    @Schema(
        description = "Estado actual del cliente en el sistema",
        example = "INGRESADO",
        defaultValue = "INGRESADO",
        allowableValues = {"INGRESADO", "ACTIVO", "INACTIVO", "SUSPENDIDO"}
    )
    private String estado = "INGRESADO";

    @Column(name = "fecha_creacion")
    @Schema(
        description = "Fecha y hora de creación del registro",
        example = "2025-01-16T10:30:00",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (estado == null) {
            estado = "INGRESADO";
        }
    }
}
