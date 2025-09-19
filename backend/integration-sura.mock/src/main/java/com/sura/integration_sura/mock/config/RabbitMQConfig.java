package com.sura.integration_sura.mock.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "cliente_events_exchange";
    public static final String QUEUE_NAME = "sura_validation_queue";
    public static final String ROUTING_KEY_REGISTRADO = "cliente.registrado";
    public static final String ROUTING_KEY_APROBADO = "cliente.aprobado";
    public static final String ROUTING_KEY_FALLIDA = "validacion.fallida";

    @Bean
    public TopicExchange clienteEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue suraValidationQueue() {
        return QueueBuilder.durable(QUEUE_NAME).build();
    }

    @Bean
    public Binding bindingClienteRegistrado() {
        return BindingBuilder
                .bind(suraValidationQueue())
                .to(clienteEventsExchange())
                .with(ROUTING_KEY_REGISTRADO);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
