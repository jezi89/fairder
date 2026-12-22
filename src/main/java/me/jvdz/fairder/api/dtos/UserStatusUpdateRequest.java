package me.jvdz.fairder.api.dtos;

import jakarta.validation.constraints.NotNull;

import me.jvdz.fairder.api.entities.UserStatus;

public record UserStatusUpdateRequest(
        @NotNull(message = "Status is verplicht.") UserStatus status) {}
