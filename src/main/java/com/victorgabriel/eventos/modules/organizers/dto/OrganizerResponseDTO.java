package com.victorgabriel.eventos.modules.organizers.dto;

import com.victorgabriel.eventos.modules.organizers.entities.Organizer;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class OrganizerResponseDTO {
    private UUID id;
    private String email;
    private String address;
    private String responsible;
    private LocalDateTime createdAt;

    public static OrganizerResponseDTO from(Organizer organizer) {
        return new OrganizerResponseDTO(organizer.getId(), organizer.getEmail(), organizer.getAddress(),
                organizer.getResponsible(), organizer.getCreatedAt());
    }
}
