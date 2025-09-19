package com.sura.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Evento que representa un fallo en la validación de SURA
 */
public record ValidacionSuraFallidaEvent(
        UUID clienteId,
        String nombre,
        String documento,
        String email,
        String razonFallo,
        LocalDateTime fechaFallo
) {
}
