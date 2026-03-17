package com.barberia.appointment.controller;

import com.barberia.appointment.dto.BarberServiceResponse;
import com.barberia.appointment.dto.BarberServiceUpsertRequest;
import com.barberia.appointment.service.BarberServiceCrudService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/services")
public class BarberServiceController {
    private final BarberServiceCrudService service;

    public BarberServiceController(BarberServiceCrudService service) {
        this.service = service;
    }

    @GetMapping
    public Flux<BarberServiceResponse> list() {
        return service.list();
    }

    @PostMapping
    public Mono<BarberServiceResponse> create(@Valid @RequestBody BarberServiceUpsertRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Mono<BarberServiceResponse> update(@PathVariable UUID id, @Valid @RequestBody BarberServiceUpsertRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable UUID id) {
        return service.delete(id);
    }
}
