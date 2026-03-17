package com.barberia.appointment.messaging;

import com.barberia.appointment.config.RabbitConfig;
import com.barberia.appointment.model.Appointment;
import java.time.OffsetDateTime;
import java.util.Map;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class AppointmentEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    public AppointmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public Mono<Void> publish(String eventType, Appointment appointment) {
        return Mono.fromRunnable(() -> rabbitTemplate.convertAndSend(
                        RabbitConfig.EXCHANGE,
                        "appointments." + eventType,
                        Map.of(
                                "eventType", eventType,
                                "appointmentId", appointment.getId(),
                                "clientId", appointment.getClientId(),
                                "serviceId", appointment.getServiceId(),
                                "status", appointment.getStatus().name(),
                                "happenedAt", OffsetDateTime.now().toString()
                        )))
                .then();
    }
}
