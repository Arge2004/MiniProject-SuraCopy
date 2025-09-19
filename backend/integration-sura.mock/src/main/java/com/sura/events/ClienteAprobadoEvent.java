package com.sura.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Evento que representa la aprobación de un cliente por SURA
 */
public record ClienteAprobadoEvent(
        UUID clienteId,
        String nombre,
        String documento,
        String email,
        LocalDateTime fechaAprobacion
) {
}
