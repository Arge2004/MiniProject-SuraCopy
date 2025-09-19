package com.sura.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClienteAprobadoEvent(
        UUID clienteId,
        String nombre,
        String documento,
        String email,
        LocalDateTime fechaAprobacion
) {
}
