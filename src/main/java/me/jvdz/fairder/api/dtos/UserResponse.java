package me.jvdz.fairder.api.dtos;

import me.jvdz.fairder.api.entities.EmploymentType;
import me.jvdz.fairder.api.entities.UserPrimaryRole;
import me.jvdz.fairder.api.entities.UserStatus;
import me.jvdz.fairder.api.entities.VerificationStatus;

import java.time.LocalDateTime;

/**
 * Read-only API representation of a Fairder user profile.
 *
 * <p>This DTO exposes the Keycloak link, profile details, role, employment context, verification
 * state, and audit timestamps. It deliberately contains no credentials because authentication is
 * handled by Keycloak.
 */
public record UserResponse(
        Long id,
        String keycloakSubject,
        String email,
        String displayName,
        UserPrimaryRole primaryRole,
        UserStatus status,
        EmploymentType employmentType,
        String kvkNumber,
        VerificationStatus verificationStatus,
        String verificationReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {}
