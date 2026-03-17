package com.barberia.auth.repository;

import com.barberia.auth.model.RefreshToken;
import java.util.UUID;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RefreshTokenRepository extends ReactiveCrudRepository<RefreshToken, UUID> {
    Flux<RefreshToken> findByUserIdAndRevokedFalse(UUID userId);
    Mono<RefreshToken> findByTokenHashAndRevokedFalse(String tokenHash);
}
