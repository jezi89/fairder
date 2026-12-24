package me.jvdz.fairder.api.dtos;

import me.jvdz.fairder.api.entities.DocumentType;

import java.time.LocalDateTime;

public record DocumentResponse(
        Long id,
        Long ownerId,
        DocumentType documentType,
        String fileName,
        String contentType,
        LocalDateTime uploadedAt) {}
