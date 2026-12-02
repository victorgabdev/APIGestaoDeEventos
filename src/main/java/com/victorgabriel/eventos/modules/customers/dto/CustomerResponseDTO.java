package com.victorgabriel.eventos.modules.customers.dto;

import com.victorgabriel.eventos.modules.customers.entities.Customer;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CustomerResponseDTO {
    private UUID id;
    private String email;
    private String name;
    private String document;
    private String phone;
    private LocalDateTime createdAt;

    public static CustomerResponseDTO from(Customer customer) {
        return new CustomerResponseDTO(customer.getId(), customer.getEmail(), customer.getName(),
                customer.getDocument(), customer.getPhone(), customer.getCreatedAt());
    }
}
