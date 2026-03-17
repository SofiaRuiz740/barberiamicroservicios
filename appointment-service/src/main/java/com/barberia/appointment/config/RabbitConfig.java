package com.barberia.appointment.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "barberia.events";
    public static final String APPOINTMENTS_QUEUE = "appointments.events";

    @Bean
    TopicExchange eventExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    Queue appointmentsQueue() {
        return new Queue(APPOINTMENTS_QUEUE, true);
    }

    @Bean
    Binding appointmentsBinding(Queue appointmentsQueue, TopicExchange eventExchange) {
        return BindingBuilder.bind(appointmentsQueue).to(eventExchange).with("appointments.*");
    }
}
