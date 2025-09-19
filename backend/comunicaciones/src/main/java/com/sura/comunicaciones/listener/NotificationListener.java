package com.sura.comunicaciones.listener;

import com.sura.events.ClienteAprobadoEvent;
import com.sura.events.ValidacionSuraFallidaEvent;
import com.sura.comunicaciones.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final EmailService emailService;

    @RabbitListener(queues = "comunicaciones_aprobado_queue")
    public void handleClienteAprobado(ClienteAprobadoEvent event) {
        log.info("Procesando evento de cliente aprobado para: {}", event.email());
        try {
            emailService.sendWelcomeEmail(event.email(), event.clienteId());
        } catch (Exception e) {
            log.error("Error procesando evento de cliente aprobado para {}: {}", event.email(), e.getMessage());
        }
    }

    @RabbitListener(queues = "comunicaciones_fallido_queue")
    public void handleValidacionFallida(ValidacionSuraFallidaEvent event) {
        log.info("Procesando evento de validación fallida para: {}", event.email());
        try {
            emailService.sendValidationFailedEmail(event.email(), event.clienteId());
        } catch (Exception e) {
            log.error("Error procesando evento de validación fallida para {}: {}", event.email(), e.getMessage());
        }
    }
}