package com.victorgabriel.eventos.shared.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilsTest {

    @Test
    void encodeNaoDeveRetornarSenhaEmTextoPuro() {
        String hash = PasswordUtils.encode("senha123");
        assertNotEquals("senha123", hash);
        assertTrue(hash.startsWith("$2"));
    }

    @Test
    void matchesDeveValidarSenhaCorreta() {
        assertTrue(PasswordUtils.matches("senha123", PasswordUtils.encode("senha123")));
    }

    @Test
    void matchesDeveRejeitarSenhaIncorreta() {
        assertFalse(PasswordUtils.matches("outra", PasswordUtils.encode("senha123")));
    }
}
