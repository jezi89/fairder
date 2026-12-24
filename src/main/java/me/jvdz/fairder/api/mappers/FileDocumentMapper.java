package me.jvdz.fairder.api.mappers;

import me.jvdz.fairder.api.dtos.DocumentResponse;
import me.jvdz.fairder.api.entities.FileDocument;

import org.springframework.stereotype.Component;

@Component
public class FileDocumentMapper {
    public DocumentResponse toResponse(FileDocument document) {
        return new DocumentResponse(
                document.getId(),
                document.getOwner().getId(),
                document.getDocumentType(),
                document.getFileName(),
                document.getContentType(),
                document.getUploadedAt());
    }
}
