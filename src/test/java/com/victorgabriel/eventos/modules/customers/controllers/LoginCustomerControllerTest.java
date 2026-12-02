package com.victorgabriel.eventos.modules.customers.controllers;

import com.victorgabriel.eventos.modules.customers.dto.JWTToken;
import com.victorgabriel.eventos.modules.customers.dto.LoginDTO;
import com.victorgabriel.eventos.modules.customers.entities.Customer;
import com.victorgabriel.eventos.modules.customers.repositories.ICustomerRepository;
import com.victorgabriel.eventos.shared.exceptions.CustomException;
import com.victorgabriel.eventos.shared.security.TokenConfigTestSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginCustomerControllerTest {

    @Mock
    private ICustomerRepository customerRepository;

    @InjectMocks
    private LoginCustomerController controller;

    @BeforeAll
    static void configuraSegredo() {
        TokenConfigTestSupport.configure();
    }

    private Customer customer() {
        Customer c = new Customer();
        c.setEmail("cliente@email.com");
        c.setPassword("senha123");
        return c;
    }

    @Test
    void deveRetornarTokenBearerComCredenciaisValidas() {
        when(customerRepository.findByEmail("cliente@email.com")).thenReturn(customer());

        JWTToken token = controller.login(new LoginDTO("cliente@email.com", "senha123"));

        assertTrue(token.getToken().startsWith("Bearer "));
    }

    @Test
    void deveLancarUnauthorizedQuandoEmailNaoExiste() {
        when(customerRepository.findByEmail("x@email.com")).thenReturn(null);

        CustomException ex = assertThrows(CustomException.class,
                () -> controller.login(new LoginDTO("x@email.com", "senha123")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void deveLancarUnauthorizedQuandoSenhaIncorreta() {
        when(customerRepository.findByEmail("cliente@email.com")).thenReturn(customer());

        CustomException ex = assertThrows(CustomException.class,
                () -> controller.login(new LoginDTO("cliente@email.com", "errada")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        assertEquals("Email/password incorrect", ex.getMessage());
    }
}
