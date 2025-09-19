package com.sura.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Evento que representa un cliente registrado
 */
public record ClienteRegistradoEvent(
        UUID clienteId,
        String nombre,
        String documento,
        String email,
        LocalDateTime fechaCreacion
) {
}
