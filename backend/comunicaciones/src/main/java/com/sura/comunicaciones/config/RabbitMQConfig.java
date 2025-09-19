package com.sura.comunicaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // 1. Define el nombre del Exchange (debe ser el mismo en todos los servicios)
    private static final String EXCHANGE_NAME = "cliente_events_exchange";

    // 2. Define los nombres de las colas para este servicio
    private static final String QUEUE_APROBADO_NAME = "comunicaciones_aprobado_queue";
    private static final String QUEUE_FALLIDO_NAME = "comunicaciones_fallido_queue";

    // 3. Define los routing keys que este servicio va a escuchar
    private static final String ROUTING_KEY_APROBADO = "cliente.aprobado";
    private static final String ROUTING_KEY_FALLIDO = "validacion.fallida";

    // 4. Declara el Bean del Exchange
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    // 5. Declara los Beans de las Queues
    @Bean
    public Queue aprobadoQueue() {
        return new Queue(QUEUE_APROBADO_NAME, true);
    }

    @Bean
    public Queue fallidoQueue() {
        return new Queue(QUEUE_FALLIDO_NAME, true);
    }

    // 6. ¡LA PARTE CLAVE! Crea los Bindings que unen las colas con el exchange
    @Bean
    public Binding bindingAprobado(Queue aprobadoQueue, TopicExchange exchange) {
        return BindingBuilder.bind(aprobadoQueue).to(exchange).with(ROUTING_KEY_APROBADO);
    }

    @Bean
    public Binding bindingFallido(Queue fallidoQueue, TopicExchange exchange) {
        return BindingBuilder.bind(fallidoQueue).to(exchange).with(ROUTING_KEY_FALLIDO);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter jsonConverter = new Jackson2JsonMessageConverter();
        DefaultClassMapper classMapper = new DefaultClassMapper();
        // Le decimos que confíe en cualquier paquete. Es seguro para nuestro prototipo.
        classMapper.setTrustedPackages("*");
        jsonConverter.setClassMapper(classMapper);
        return jsonConverter;
    }

}