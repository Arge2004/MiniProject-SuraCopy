package com.sura.integration_sura.mock.service;

import com.sura.integration_sura.mock.config.RabbitMQConfig;
import com.sura.events.ClienteRegistradoEvent;
import com.sura.events.ValidacionSuraFallidaEvent;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * Servicio principal que maneja únicamente el Circuit Breaker.
 * Los reintentos se delegan al SuraRetryExecutor para evitar problemas de autoinvocación de AOP.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SuraMockService {

    private final SuraRetryExecutor retryExecutor; // Inyecta el componente de reintentos
    private final RabbitTemplate rabbitTemplate;

    /**
     * Método orquestador que maneja el Circuit Breaker.
     * Este es el punto de entrada principal que será llamado desde el listener.
     * Delega la lógica de reintentos al SuraRetryExecutor para que AOP funcione correctamente.
     */
    @CircuitBreaker(name = "suraApi", fallbackMethod = "fallbackValidacion")
    public void iniciarProcesoDeValidacion(ClienteRegistradoEvent event) {
        log.info("Iniciando proceso de validación con Circuit Breaker para cliente: {}", event.clienteId());

        // Llama al método en el OTRO bean. ¡Esto activa el Proxy de Spring AOP!
        retryExecutor.validarClienteConReintentos(event);

        log.info("Proceso de validación completado exitosamente para cliente: {}", event.clienteId());
    }

    /**
     * Método fallback del Circuit Breaker que se ejecuta cuando el circuito está abierto
     * o cuando todos los reintentos han fallado persistentemente.
     */
    public void fallbackValidacion(ClienteRegistradoEvent event, Throwable t) {
        log.warn("Circuit Breaker activado para cliente: {}. Causa: {}",
                event.clienteId(), t.getMessage());

        // Publicar evento de validación fallida
        ValidacionSuraFallidaEvent fallidaEvent = new ValidacionSuraFallidaEvent(
                event.clienteId(),
                event.nombre(),
                event.documento(),
                event.email(),
                "Circuit Breaker activado: " + t.getMessage(),
                java.time.LocalDateTime.now()
        );
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EXCHANGE_NAME,
            RabbitMQConfig.ROUTING_KEY_FALLIDA,
            fallidaEvent
        );

        log.info("Evento ValidacionSuraFallida publicado para cliente: {}", event.clienteId());
    }
}
