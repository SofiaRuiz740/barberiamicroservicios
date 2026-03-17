package com.barberia.appointment.service;

import com.barberia.appointment.dto.BarberServiceResponse;
import com.barberia.appointment.dto.BarberServiceUpsertRequest;
import com.barberia.appointment.model.BarberService;
import com.barberia.appointment.repository.BarberServiceRepository;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class BarberServiceCrudService {
    private final BarberServiceRepository repository;

    public BarberServiceCrudService(BarberServiceRepository repository) {
        this.repository = repository;
    }

    public Flux<BarberServiceResponse> list() {
        return repository.findAll().map(this::toResponse);
    }

    public Mono<BarberServiceResponse> create(BarberServiceUpsertRequest request) {
        var service = new BarberService();
        service.setName(request.name().trim());
        service.setDescription(request.description().trim());
        service.setDurationMinutes(request.durationMinutes());
        service.setPrice(request.price());
        service.setCreatedAt(OffsetDateTime.now());
        return repository.save(service).map(this::toResponse);
    }

    public Mono<BarberServiceResponse> update(UUID id, BarberServiceUpsertRequest request) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado")))
                .flatMap(existing -> {
                    existing.setName(request.name().trim());
                    existing.setDescription(request.description().trim());
                    existing.setDurationMinutes(request.durationMinutes());
                    existing.setPrice(request.price());
                    return repository.save(existing);
                })
                .map(this::toResponse);
    }

    public Mono<Void> delete(UUID id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado")))
                .flatMap(repository::delete);
    }

    private BarberServiceResponse toResponse(BarberService service) {
        return new BarberServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getDurationMinutes(),
                service.getPrice(),
                service.getCreatedAt()
        );
    }
}
