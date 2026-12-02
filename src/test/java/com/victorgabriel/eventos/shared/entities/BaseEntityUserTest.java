package com.victorgabriel.eventos.shared.entities;

import com.victorgabriel.eventos.modules.customers.entities.Customer;
import com.victorgabriel.eventos.shared.exceptions.CustomException;
import com.victorgabriel.eventos.shared.security.PasswordUtils;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class BaseEntityUserTest {

    @Test
    void setEmailDeveAceitarEmailValido() {
        Customer c = new Customer();
        c.setEmail("a@b.com");
        assertEquals("a@b.com", c.getEmail());
    }

    @Test
    void setEmailDeveLancarUnprocessableEntityParaEmailInvalido() {
        Customer c = new Customer();
        CustomException ex = assertThrows(CustomException.class, () -> c.setEmail("invalido"));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ex.getStatus());
    }

    @Test
    void setPasswordDeveArmazenarHashBCrypt() {
        Customer c = new Customer();
        c.setPassword("senha123");
        assertNotEquals("senha123", c.getPassword());
        assertTrue(PasswordUtils.matches("senha123", c.getPassword()));
    }
}
