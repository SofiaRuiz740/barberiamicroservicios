package com.barberia.client.controller;

import com.barberia.client.dto.ClientResponse;
import com.barberia.client.dto.ClientUpsertRequest;
import com.barberia.client.service.ClientCrudService;
import jakarta.validation.Valid;
import java.util.Map;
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
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientCrudService service;

    public ClientController(ClientCrudService service) {
        this.service = service;
    }

    @GetMapping
    public Flux<ClientResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public Mono<ClientResponse> get(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PostMapping
    public Mono<ClientResponse> create(@Valid @RequestBody ClientUpsertRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Mono<ClientResponse> update(@PathVariable UUID id, @Valid @RequestBody ClientUpsertRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable UUID id) {
        return service.delete(id);
    }

    @GetMapping("/{id}/appointments")
    public Mono<Map<String, Object>> appointments(@PathVariable UUID id) {
        return service.appointments(id);
    }
}
