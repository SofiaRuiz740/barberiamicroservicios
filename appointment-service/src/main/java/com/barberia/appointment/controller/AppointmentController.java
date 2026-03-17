package com.barberia.appointment.controller;

import com.barberia.appointment.dto.AppointmentResponse;
import com.barberia.appointment.dto.AppointmentUpsertRequest;
import com.barberia.appointment.dto.AvailableSlotResponse;
import com.barberia.appointment.service.AppointmentCrudService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentCrudService service;

    public AppointmentController(AppointmentCrudService service) {
        this.service = service;
    }

    @GetMapping
    public Flux<AppointmentResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public Mono<AppointmentResponse> get(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PostMapping
    public Mono<AppointmentResponse> create(@Valid @RequestBody AppointmentUpsertRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Mono<AppointmentResponse> update(@PathVariable UUID id, @Valid @RequestBody AppointmentUpsertRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable UUID id) {
        return service.delete(id);
    }

    @GetMapping("/available")
    public Flux<AvailableSlotResponse> available(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return service.available(date);
    }
}
