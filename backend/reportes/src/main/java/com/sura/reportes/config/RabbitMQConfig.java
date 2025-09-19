package com.sura.reportes.config;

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

    // 1. Nombre del Exchange (DEBE SER IDÉNTICO EN TODOS LOS SERVICIOS)
    private static final String EXCHANGE_NAME = "cliente_events_exchange";

    // Colas para el servicio de reportes
    private static final String REGISTRADO_QUEUE = "reportes_registrado_queue";
    private static final String APROBADO_QUEUE = "reportes_aprobado_queue";
    private static final String FALLIDO_QUEUE = "reportes_fallido_queue";

    // Routing keys (DEBEN SER IDÉNTICOS A LOS USADOS AL PUBLICAR)
    private static final String REGISTRADO_ROUTING_KEY = "cliente.registrado";
    private static final String APROBADO_ROUTING_KEY = "cliente.aprobado";
    private static final String FALLIDO_ROUTING_KEY = "validacion.fallida";


    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    // --- Beans para las Queues ---
    @Bean
    public Queue reportesRegistradoQueue() {
        return new Queue(REGISTRADO_QUEUE, true);
    }
    @Bean
    public Queue reportesAprobadoQueue() {
        return new Queue(APROBADO_QUEUE, true);
    }
    @Bean
    public Queue reportesFallidoQueue() {
        return new Queue(FALLIDO_QUEUE, true);
    }

    // --- Beans para los Bindings ---
    @Bean
    public Binding bindingRegistrado(Queue reportesRegistradoQueue, TopicExchange exchange) {
        return BindingBuilder.bind(reportesRegistradoQueue).to(exchange).with(REGISTRADO_ROUTING_KEY);
    }
    @Bean
    public Binding bindingAprobado(Queue reportesAprobadoQueue, TopicExchange exchange) {
        return BindingBuilder.bind(reportesAprobadoQueue).to(exchange).with(APROBADO_ROUTING_KEY);
    }
    @Bean
    public Binding bindingFallido(Queue reportesFallidoQueue, TopicExchange exchange) {
        return BindingBuilder.bind(reportesFallidoQueue).to(exchange).with(FALLIDO_ROUTING_KEY);
    }

    // 2. PIEZA QUE FALTABA: El convertidor para manejar JSON
    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter jsonConverter = new Jackson2JsonMessageConverter();
        DefaultClassMapper classMapper = new DefaultClassMapper();
        classMapper.setTrustedPackages("*"); // Confía en todos los paquetes
        jsonConverter.setClassMapper(classMapper);
        return jsonConverter;
    }
}