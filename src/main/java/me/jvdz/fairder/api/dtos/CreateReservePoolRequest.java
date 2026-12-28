package me.jvdz.fairder.api.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateReservePoolRequest(
        @NotBlank(message = "Naam van de reservepool mag niet leeg zijn.") // TODO Topologie verzinnen
       @Size(max = 100, message = "Naam van de reservepool mag maximaal 100 tekens bevatten.") 
        String name,
        @Size(max = 500, message = "Beschrijving van de reservepool mag maximaal 500 tekens bevatten.") String description
) {}
