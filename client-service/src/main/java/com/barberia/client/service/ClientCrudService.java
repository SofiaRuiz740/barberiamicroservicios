package com.barberia.client.service;

import com.barberia.client.dto.ClientResponse;
import com.barberia.client.dto.ClientUpsertRequest;
import com.barberia.client.model.Client;
import com.barberia.client.repository.ClientRepository;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ClientCrudService {
    private final ClientRepository clientRepository;

    public ClientCrudService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Flux<ClientResponse> list() {
        return clientRepository.findAll().map(this::toResponse);
    }

    public Mono<ClientResponse> getById(UUID id) {
        return clientRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado")))
                .map(this::toResponse);
    }

    public Mono<ClientResponse> create(ClientUpsertRequest request) {
        var client = new Client();
        client.setName(request.name().trim());
        client.setEmail(request.email().trim().toLowerCase());
        client.setPhone(request.phone().trim());
        client.setCreatedAt(OffsetDateTime.now());
        return clientRepository.save(client).map(this::toResponse);
    }

    public Mono<ClientResponse> update(UUID id, ClientUpsertRequest request) {
        return clientRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado")))
                .flatMap(client -> {
                    client.setName(request.name().trim());
                    client.setEmail(request.email().trim().toLowerCase());
                    client.setPhone(request.phone().trim());
                    return clientRepository.save(client);
                })
                .map(this::toResponse);
    }

    public Mono<Void> delete(UUID id) {
        return clientRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado")))
                .flatMap(clientRepository::delete);
    }

    public Mono<Map<String, Object>> appointments(UUID id) {
        return clientRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado")))
                .map(client -> Map.of(
                        "clientId", client.getId(),
                        "clientName", client.getName(),
                        "message", "Historial gestionado por appointment-service via API Gateway"
                ));
    }

    private ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getName(),
                client.getEmail(),
                client.getPhone(),
                client.getCreatedAt()
        );
    }
}
