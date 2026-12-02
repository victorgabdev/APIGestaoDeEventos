package com.victorgabriel.eventos.shared.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtSecretConfig {

    // HS256 exige chave com no minimo 256 bits (32 bytes)
    private static final int MIN_SECRET_BYTES = 32;

    @Value("${security.jwt.secret}")
    private String secret;

    @PostConstruct
    void init() {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "security.jwt.secret (env JWT_SECRET) must be at least " + MIN_SECRET_BYTES + " bytes long");
        }
        TokenConfig.setSecretKey(secret);
    }
}
