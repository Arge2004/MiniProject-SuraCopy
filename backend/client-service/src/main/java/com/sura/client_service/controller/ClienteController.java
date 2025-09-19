package com.sura.client_service.controller;

import com.sura.client_service.dto.ClienteRegistroDTO;
import com.sura.client_service.entity.Cliente;
import com.sura.client_service.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Clientes", description = "API para la gestión de clientes en el sistema SURA")
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    @Operation(
        summary = "Registrar un nuevo cliente",
        description = """
            Registra un nuevo cliente en el sistema. Este endpoint:
            
            1. **Valida** los datos de entrada (nombre, documento, email)
            2. **Verifica** que no exista otro cliente con el mismo documento o email
            3. **Persiste** el cliente en la base de datos PostgreSQL
            4. **Publica** un evento ClienteRegistrado en RabbitMQ
            5. **Retorna** el ID único del cliente creado
            
            ### Validaciones Aplicadas:
            - Nombre: Campo obligatorio, no puede estar vacío
            - Documento: Campo obligatorio, no puede estar vacío, debe ser único
            - Email: Campo obligatorio, formato válido, debe ser único
            - Teléfono: Campo opcional
            
            ### Evento Publicado:
            Al registrar exitosamente un cliente, se publica un evento `ClienteRegistradoEvent` 
            en el exchange `cliente_events_exchange` con routing key `cliente.registrado`.
            """,
        tags = {"Clientes"}
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Cliente registrado exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                    example = """
                        {
                            "id": "550e8400-e29b-41d4-a716-446655440000"
                        }
                        """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Errores de validación o cliente duplicado",
            content = @Content(
                mediaType = "application/json",
                examples = {
                    @ExampleObject(
                        name = "Documento duplicado",
                        summary = "Cliente con documento ya existente",
                        value = """
                            {
                                "timestamp": "2025-01-16T10:30:00",
                                "status": 400,
                                "error": "Bad Request",
                                "message": "Ya existe un cliente con el documento: 12345678"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Email duplicado",
                        summary = "Cliente con email ya existente",
                        value = """
                            {
                                "timestamp": "2025-01-16T10:30:00",
                                "status": 400,
                                "error": "Bad Request",
                                "message": "Ya existe un cliente con el email: juan@email.com"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Errores de validación",
                        summary = "Datos de entrada inválidos",
                        value = """
                            {
                                "timestamp": "2025-01-16T10:30:00",
                                "status": 400,
                                "error": "Validation Failed",
                                "message": "Errores de validación en los campos",
                                "fieldErrors": {
                                    "email": "El email debe tener un formato válido",
                                    "nombre": "El nombre es obligatorio"
                                }
                            }
                            """
                    )
                }
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                    example = """
                        {
                            "timestamp": "2025-01-16T10:30:00",
                            "status": 500,
                            "error": "Internal Server Error",
                            "message": "Error interno del sistema"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<Map<String, UUID>> registrarCliente(
        @Parameter(
            description = "Datos del cliente a registrar",
            required = true,
            content = @Content(
                examples = {
                    @ExampleObject(
                        name = "Cliente completo",
                        summary = "Ejemplo con todos los campos",
                        value = """
                            {
                                "nombre": "Juan Carlos Pérez García",
                                "documento": "12345678",
                                "email": "juan.perez@email.com",
                                "telefono": "3001234567"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Cliente sin teléfono",
                        summary = "Ejemplo sin campo opcional teléfono",
                        value = """
                            {
                                "nombre": "María Elena García López",
                                "documento": "87654321", 
                                "email": "maria.garcia@email.com"
                            }
                            """
                    )
                }
            )
        )
        @Valid @RequestBody ClienteRegistroDTO clienteDto) {

        log.info("Recibida solicitud de registro de cliente: {}", clienteDto.documento());

        try {
            Cliente cliente = clienteService.registrarCliente(clienteDto);
            Map<String, UUID> response = Map.of("id", cliente.getId());

            log.info("Cliente registrado exitosamente con ID: {}", cliente.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RuntimeException e) {
            log.error("Error al registrar cliente: {}", e.getMessage());
            throw e;
        }
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Obtener cliente por ID",
        description = """
            Obtiene la información completa de un cliente mediante su identificador único.
            
            Este endpoint permite consultar todos los datos de un cliente registrado en el sistema,
            incluyendo información de auditoría como la fecha de creación y el estado actual.
            
            ### Información Retornada:
            - ID único del cliente
            - Nombre completo
            - Documento de identidad
            - Email
            - Teléfono (si está disponible)
            - Estado actual
            - Fecha de creación
            """,
        tags = {"Clientes"}
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Cliente encontrado exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Cliente.class),
                examples = @ExampleObject(
                    name = "Cliente encontrado",
                    summary = "Ejemplo de respuesta exitosa",
                    value = """
                        {
                            "id": "550e8400-e29b-41d4-a716-446655440000",
                            "nombre": "Juan Carlos Pérez García",
                            "documento": "12345678",
                            "email": "juan.perez@email.com",
                            "telefono": "3001234567",
                            "estado": "INGRESADO",
                            "fechaCreacion": "2025-01-16T10:30:00"
                        }
                        """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Cliente no encontrado",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Cliente no encontrado",
                    summary = "El ID proporcionado no corresponde a ningún cliente",
                    value = """
                        {
                            "timestamp": "2025-01-16T10:30:00",
                            "status": 404,
                            "error": "Not Found",
                            "message": "Cliente no encontrado con ID: 550e8400-e29b-41d4-a716-446655440000"
                        }
                        """
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "ID inválido",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "ID inválido",
                    summary = "El formato del ID no es válido",
                    value = """
                        {
                            "timestamp": "2025-01-16T10:30:00",
                            "status": 400,
                            "error": "Bad Request",
                            "message": "El formato del ID no es válido"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<Cliente> obtenerClientePorId(
        @Parameter(
            description = "Identificador único del cliente a consultar",
            example = "550e8400-e29b-41d4-a716-446655440000",
            required = true
        )
        @PathVariable UUID id) {

        log.info("Recibida solicitud para obtener cliente con ID: {}", id);

        try {
            Cliente cliente = clienteService.obtenerClientePorId(id);
            log.info("Cliente encontrado: {}", cliente.getDocumento());
            return ResponseEntity.ok(cliente);

        } catch (RuntimeException e) {
            log.error("Error al obtener cliente con ID {}: {}", id, e.getMessage());
            throw e;
        }
    }
}
