package me.jvdz.fairder.api.dtos;

import jakarta.validation.constraints.NotNull;

import me.jvdz.fairder.api.entities.EmploymentType;

public record VerificationSubmitRequest(
        @NotNull(message = "Contractvorm is verplicht.") EmploymentType employmentType,
        String kvkNumber) {}
