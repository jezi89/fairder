package me.jvdz.fairder.api.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import me.jvdz.fairder.api.entities.VerificationStatus;

public record VerificationReviewRequest(
        @NotNull(message = "Beslissing is verplicht.") VerificationStatus decision,
        @Size(max = 500, message = "Afwijzingsreden mag maximaal 500 tekens bevatten.")
                String reason) {}
