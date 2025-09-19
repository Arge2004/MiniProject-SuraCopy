package com.sura.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record ValidacionSuraFallidaEvent(
        UUID clienteId,
        String nombre,
        String documento,
        String email,
        String razonFallo,
        LocalDateTime fechaFallo
) {
}
