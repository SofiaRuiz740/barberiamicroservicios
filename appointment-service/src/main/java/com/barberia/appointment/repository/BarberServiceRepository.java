package com.barberia.appointment.repository;

import com.barberia.appointment.model.BarberService;
import java.util.UUID;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface BarberServiceRepository extends ReactiveCrudRepository<BarberService, UUID> {
}
