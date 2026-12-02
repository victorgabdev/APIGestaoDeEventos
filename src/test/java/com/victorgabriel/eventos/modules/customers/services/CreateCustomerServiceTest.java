package com.victorgabriel.eventos.modules.customers.services;

import com.victorgabriel.eventos.modules.customers.entities.Customer;
import com.victorgabriel.eventos.modules.customers.repositories.ICustomerRepository;
import com.victorgabriel.eventos.shared.exceptions.CustomException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateCustomerServiceTest {

    @Mock
    private ICustomerRepository customerRepository;

    @InjectMocks
    private CreateCustomerService service;

    private Customer newCustomer() {
        Customer c = new Customer();
        c.setEmail("cliente@email.com");
        c.setPassword("senha123");
        c.setName("Cliente");
        return c;
    }

    @Test
    void deveSalvarCustomerQuandoEmailNaoExiste() {
        Customer customer = newCustomer();
        when(customerRepository.findByEmail("cliente@email.com")).thenReturn(null);
        when(customerRepository.save(customer)).thenReturn(customer);

        Customer result = service.execute(customer);

        assertSame(customer, result);
        verify(customerRepository).save(customer);
    }

    @Test
    void deveLancarConflictQuandoEmailJaExiste() {
        Customer customer = newCustomer();
        when(customerRepository.findByEmail("cliente@email.com")).thenReturn(new Customer());

        CustomException ex = assertThrows(CustomException.class, () -> service.execute(customer));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Customer Already Exists", ex.getMessage());
        verify(customerRepository, never()).save(any());
    }
}
