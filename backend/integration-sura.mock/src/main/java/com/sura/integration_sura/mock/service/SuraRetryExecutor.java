package com.sura.integration_sura.mock.service;

import com.sura.integration_sura.mock.config.RabbitMQConfig;
import com.sura.events.ClienteAprobadoEvent;
import com.sura.events.ClienteRegistradoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * Componente dedicado exclusivamente a manejar los reintentos de validación.
 * Esta separación es necesaria para que Spring AOP pueda interceptar correctamente
 * las llamadas con @Retryable cuando se invoca desde otro componente.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SuraRetryExecutor {

    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    /**
     * Método que ejecuta la validación con reintentos automáticos.
     * Se ejecutará hasta 3 veces (1 original + 2 reintentos) con delays de 1 segundo.
     *
     * Este método DEBE ser llamado desde otro componente para que Spring AOP
     * pueda crear el proxy necesario para los reintentos.
     */
    @Retryable(
        value = { RuntimeException.class }, // Reintenta solo en esta excepción
        maxAttempts = 3,                    // Inténtalo un máximo de 3 veces (1 original + 2 reintentos)
        backoff = @Backoff(delay = 1000)    // Espera 1 segundo (1000 ms) entre cada intento
    )
    public void validarClienteConReintentos(ClienteRegistradoEvent event) {
        log.info("Ejecutando validación (con reintentos) para cliente: {}", event.clienteId());

        // Simulación de fallo aleatorio
        double randomValue = random.nextDouble();

        if (randomValue <= 0.5) {
            log.warn("Simulación de fallo en intento de validación de SURA para cliente: {} (valor aleatorio: {})",
                    event.clienteId(), randomValue);
            throw new RuntimeException("Fallo transitorio en la validación de SURA!");
        }

        log.info("Validación exitosa para cliente: {}", event.clienteId());

        // Publicar evento de aprobación
        ClienteAprobadoEvent aprobadoEvent = new ClienteAprobadoEvent(
                event.clienteId(),
                event.nombre(),
                event.documento(),
                event.email(),
                java.time.LocalDateTime.now()
        );
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EXCHANGE_NAME,
            RabbitMQConfig.ROUTING_KEY_APROBADO,
            aprobadoEvent
        );

        log.info("Evento ClienteAprobado publicado para cliente: {}", event.clienteId());
    }

    /**
     * Método de recuperación que se ejecuta cuando todos los reintentos han fallado.
     * Re-lanza la excepción para que el Circuit Breaker (en el otro componente)
     * la contabilice como UN solo fallo.
     */
    @Recover
    public void recoverFromRetry(RuntimeException e, ClienteRegistradoEvent event) {
        log.error("Todos los reintentos para validar al cliente {} han fallado. Causa: {}",
                event.clienteId(), e.getMessage());

        // Re-lanzamos la excepción para que el Circuit Breaker la vea como UN fallo
        // (no como múltiples fallos individuales)
        throw e;
    }
}
