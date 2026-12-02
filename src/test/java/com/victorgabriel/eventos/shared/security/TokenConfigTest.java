package com.victorgabriel.eventos.shared.security;

import com.victorgabriel.eventos.modules.customers.dto.JWTToken;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.Authentication;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TokenConfigTest {

    @BeforeAll
    static void setup() {
        TokenConfigTestSupport.configure();
    }

    private Date inFuture() {
        return new Date(System.currentTimeMillis() + 60_000);
    }

    private MockHttpServletRequest requestWith(String header) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (header != null) request.addHeader("Authorization", header);
        return request;
    }

    @Test
    void encodeDeveGerarTokenComPrefixoBearer() {
        JWTToken token = TokenConfig.encode(new TokenInfo("a@email.com", inFuture()));
        assertTrue(token.getToken().startsWith("Bearer "));
    }

    @Test
    void decodeDeveRetornarAutenticacaoComEmailComoSubject() {
        JWTToken token = TokenConfig.encode(new TokenInfo("a@email.com", inFuture()));

        Authentication auth = TokenConfig.decode(requestWith(token.getToken()));

        assertNotNull(auth);
        assertEquals("a@email.com", auth.getPrincipal());
    }

    @Test
    void decodeDeveRetornarNuloSemHeader() {
        assertNull(TokenConfig.decode(requestWith(null)));
    }

    @Test
    void decodeDeveRetornarNuloSemPrefixoBearer() {
        assertNull(TokenConfig.decode(requestWith("abc")));
    }

    @Test
    void decodeDeveRetornarNuloParaTokenMalformado() {
        assertNull(TokenConfig.decode(requestWith("Bearer nao-e-um-jwt")));
    }

    @Test
    void decodeDeveRetornarNuloParaTokenExpirado() {
        Date past = new Date(System.currentTimeMillis() - 60_000);
        JWTToken token = TokenConfig.encode(new TokenInfo("a@email.com", past));

        assertNull(TokenConfig.decode(requestWith(token.getToken())));
    }

    @Test
    void decodeDeveRetornarNuloParaAssinaturaDeOutroSegredo() {
        JWTToken token = TokenConfig.encode(new TokenInfo("a@email.com", inFuture()));
        TokenConfig.setSecretKey("another-secret-with-at-least-32-bytes!!!!");
        try {
            assertNull(TokenConfig.decode(requestWith(token.getToken())));
        } finally {
            TokenConfigTestSupport.configure();
        }
    }
}
