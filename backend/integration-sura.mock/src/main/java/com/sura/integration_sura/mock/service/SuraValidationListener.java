package com.sura.integration_sura.mock.service;

import com.sura.integration_sura.mock.config.RabbitMQConfig;
import com.sura.events.ClienteRegistradoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SuraValidationListener {

    private final SuraMockService suraMockService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void handleClienteRegistrado(ClienteRegistradoEvent event) {
        log.info("Recibido evento ClienteRegistrado: {}", event);

        try {
            // Cambio: ahora llamamos al método orquestador que maneja Circuit Breaker
            suraMockService.iniciarProcesoDeValidacion(event);
        } catch (Exception e) {
            log.error("Error procesando evento ClienteRegistrado: {}", e.getMessage(), e);
        }
    }
}
