package com.barberia.appointment.repository;

import com.barberia.appointment.model.Appointment;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface AppointmentRepository extends ReactiveCrudRepository<Appointment, UUID> {
    Flux<Appointment> findByStartTimeBetween(OffsetDateTime startInclusive, OffsetDateTime endExclusive);
    Flux<Appointment> findByServiceId(UUID serviceId);
}
