package com.victorgabriel.eventos.modules.events.services;

import com.victorgabriel.eventos.modules.events.entities.Event;
import com.victorgabriel.eventos.modules.events.repositories.IEventsRepository;
import com.victorgabriel.eventos.modules.organizers.entities.Organizer;
import com.victorgabriel.eventos.modules.organizers.repositories.IOrganizerRepository;
import com.victorgabriel.eventos.shared.exceptions.CustomException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateEventServiceTest {

    @Mock
    private IEventsRepository eventsRepository;

    @Mock
    private IOrganizerRepository organizerRepository;

    @InjectMocks
    private CreateEventService service;

    @Test
    void deveLancarNotFoundQuandoOrganizerIdForNulo() {
        Event event = new Event();

        CustomException ex = assertThrows(CustomException.class, () -> service.execute(event));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verifyNoInteractions(eventsRepository);
    }

    @Test
    void deveLancarNotFoundQuandoOrganizerNaoExiste() {
        UUID id = UUID.randomUUID();
        Event event = new Event();
        event.setOrganizerId(id);
        when(organizerRepository.findById(id)).thenReturn(Optional.empty());

        CustomException ex = assertThrows(CustomException.class, () -> service.execute(event));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertEquals("Organizer not Exists", ex.getMessage());
        verify(eventsRepository, never()).save(any());
    }

    @Test
    void deveDefinirQuantidadeDisponivelIgualAQuantidadeQuandoZero() {
        UUID id = UUID.randomUUID();
        Event event = new Event();
        event.setOrganizerId(id);
        event.setQuantity(100);
        when(organizerRepository.findById(id)).thenReturn(Optional.of(new Organizer()));
        when(eventsRepository.save(event)).thenReturn(event);

        Event result = service.execute(event);

        assertEquals(100, result.getAvailableQuantity());
    }

    @Test
    void deveManterQuantidadeDisponivelQuandoInformada() {
        UUID id = UUID.randomUUID();
        Event event = new Event();
        event.setOrganizerId(id);
        event.setQuantity(100);
        event.setAvailableQuantity(40);
        when(organizerRepository.findById(id)).thenReturn(Optional.of(new Organizer()));
        when(eventsRepository.save(event)).thenReturn(event);

        assertEquals(40, service.execute(event).getAvailableQuantity());
    }
}
