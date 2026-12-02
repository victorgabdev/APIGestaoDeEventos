package com.victorgabriel.eventos.shared.validations;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilsTest {

    @ParameterizedTest
    @ValueSource(strings = {"a@b.com", "nome.sobrenome@dominio.com.br", "user+tag@mail.org"})
    void deveAceitarEmailsValidos(String email) {
        assertTrue(ValidationUtils.validateEmail(email));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "semarroba.com", "@dominio.com", "user@", "user@@dominio.com", "user @dominio.com"})
    void deveRejeitarEmailsInvalidos(String email) {
        assertFalse(ValidationUtils.validateEmail(email));
    }
}
