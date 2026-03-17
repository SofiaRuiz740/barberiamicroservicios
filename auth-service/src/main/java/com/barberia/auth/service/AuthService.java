package com.barberia.auth.service;

import com.barberia.auth.config.JwtProperties;
import com.barberia.auth.dto.AuthResponse;
import com.barberia.auth.dto.LoginRequest;
import com.barberia.auth.dto.RegisterRequest;
import com.barberia.auth.dto.TokenValidationResponse;
import com.barberia.auth.dto.UserProfileResponse;
import com.barberia.auth.model.RefreshToken;
import com.barberia.auth.model.UserAccount;
import com.barberia.auth.model.UserRole;
import com.barberia.auth.repository.RefreshTokenRepository;
import com.barberia.auth.repository.UserAccountRepository;
import com.barberia.auth.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Service
public class AuthService {
    private final UserAccountRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthService(
            UserAccountRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    public Mono<AuthResponse> register(RegisterRequest request) {
        return userRepository.findByEmail(request.email())
                .flatMap(existing -> Mono.<AuthResponse>error(new ResponseStatusException(HttpStatus.CONFLICT, "Email ya registrado")))
                .switchIfEmpty(Mono.defer(() -> {
                    var user = new UserAccount();
                    user.setName(request.name().trim());
                    user.setEmail(request.email().toLowerCase().trim());
                    user.setPasswordHash(passwordEncoder.encode(request.password()));
                    user.setRole(request.role() == null ? UserRole.CUSTOMER : request.role());
                    user.setCreatedAt(OffsetDateTime.now());
                    return userRepository.save(user).flatMap(this::newTokenPair);
                }));
    }

    public Mono<AuthResponse> login(LoginRequest request) {
        return userRepository.findByEmail(request.email().toLowerCase().trim())
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas")))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
                        return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas"));
                    }
                    return newTokenPair(user);
                });
    }

    public Mono<AuthResponse> refresh(String refreshTokenPlain) {
        var hashed = hashToken(refreshTokenPlain);
        return refreshTokenRepository.findByTokenHashAndRevokedFalse(hashed)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token invalido")))
                .flatMap(token -> {
                    if (token.getExpiresAt().isBefore(OffsetDateTime.now())) {
                        token.setRevoked(true);
                        return refreshTokenRepository.save(token)
                                .then(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expirado")));
                    }
                    return userRepository.findById(token.getUserId())
                            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado")))
                            .flatMap(user -> {
                                token.setRevoked(true);
                                return refreshTokenRepository.save(token).then(newTokenPair(user));
                            });
                });
    }

    public Mono<UserProfileResponse> me(String bearerToken) {
        return Mono.fromSupplier(() -> jwtService.extractUserId(extractToken(bearerToken)))
                .flatMap(userRepository::findById)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token invalido")))
                .map(user -> new UserProfileResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole(),
                        user.getCreatedAt()
                ));
    }

    public Mono<TokenValidationResponse> validate(String bearerToken) {
        return Mono.fromSupplier(() -> {
                    var claims = jwtService.parse(extractToken(bearerToken));
                    return new TokenValidationResponse(
                            true,
                            UUID.fromString(claims.getSubject()),
                            claims.get("email", String.class),
                            claims.get("role", String.class)
                    );
                })
                .onErrorReturn(new TokenValidationResponse(false, null, null, null));
    }

    private Mono<AuthResponse> newTokenPair(UserAccount user) {
        var accessToken = jwtService.generateAccessToken(user);
        var refreshPlain = UUID.randomUUID() + "." + UUID.randomUUID();
        var refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setTokenHash(hashToken(refreshPlain));
        refreshToken.setExpiresAt(OffsetDateTime.now().plusDays(jwtProperties.refreshTokenDays()));
        refreshToken.setCreatedAt(OffsetDateTime.now());
        refreshToken.setRevoked(false);

        return refreshTokenRepository.save(refreshToken)
                .thenReturn(new AuthResponse(accessToken, refreshPlain, "Bearer", jwtService.accessTokenTtlSeconds()));
    }

    private String hashToken(String plain) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            var bytes = digest.digest(plain.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo hashear el token", ex);
        }
    }

    private String extractToken(String bearerToken) {
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authorization Bearer requerido");
        }
        return bearerToken.substring(7);
    }
}
