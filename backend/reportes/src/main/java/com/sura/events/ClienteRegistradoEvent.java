package com.sura.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClienteRegistradoEvent(
        UUID clienteId,
        String nombre,
        String documento,
        String email,
        LocalDateTime fechaCreacion
) {}
