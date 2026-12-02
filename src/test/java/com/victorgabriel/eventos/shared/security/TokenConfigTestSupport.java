package com.victorgabriel.eventos.shared.security;

/** Expoe o setter package-private de TokenConfig para os testes. */
public class TokenConfigTestSupport {
    public static final String SECRET = "test-secret-with-at-least-32-bytes-long!!";

    public static void configure() {
        TokenConfig.setSecretKey(SECRET);
    }
}
