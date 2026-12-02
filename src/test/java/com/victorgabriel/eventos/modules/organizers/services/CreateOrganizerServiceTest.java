package com.victorgabriel.eventos.modules.organizers.services;

import com.victorgabriel.eventos.modules.organizers.entities.Organizer;
import com.victorgabriel.eventos.modules.organizers.repositories.IOrganizerRepository;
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
class CreateOrganizerServiceTest {

    @Mock
    private IOrganizerRepository organizerRepository;

    @InjectMocks
    private CreateOrganizerService service;

    private Organizer newOrganizer() {
        Organizer o = new Organizer();
        o.setEmail("org@email.com");
        o.setPassword("senha123");
        return o;
    }

    @Test
    void deveSalvarOrganizerQuandoEmailNaoExiste() {
        Organizer organizer = newOrganizer();
        when(organizerRepository.findByEmail("org@email.com")).thenReturn(null);
        when(organizerRepository.save(organizer)).thenReturn(organizer);

        assertSame(organizer, service.execute(organizer));
        verify(organizerRepository).save(organizer);
    }

    @Test
    void deveLancarConflictQuandoEmailJaExiste() {
        Organizer organizer = newOrganizer();
        when(organizerRepository.findByEmail("org@email.com")).thenReturn(new Organizer());

        CustomException ex = assertThrows(CustomException.class, () -> service.execute(organizer));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("Organizer Already Exists", ex.getMessage());
        verify(organizerRepository, never()).save(any());
    }
}
