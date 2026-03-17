package com.barberia.client.repository;

import com.barberia.client.model.Client;
import java.util.UUID;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface ClientRepository extends ReactiveCrudRepository<Client, UUID> {
}
