package me.jvdz.fairder.api.services;

import me.jvdz.fairder.api.dtos.DocumentResponse;
import me.jvdz.fairder.api.entities.DocumentType;
import me.jvdz.fairder.api.entities.FileDocument;
import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.entities.VerificationStatus;
import me.jvdz.fairder.api.exceptions.BadRequestException;
import me.jvdz.fairder.api.exceptions.BusinessRuleConflictException;
import me.jvdz.fairder.api.exceptions.ForbiddenOperationException;
import me.jvdz.fairder.api.exceptions.ResourceNotFoundException;
import me.jvdz.fairder.api.mappers.FileDocumentMapper;
import me.jvdz.fairder.api.repositories.FileDocumentRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class FileDocumentService {

    public static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final String PDF_CONTENT_TYPE = "application/pdf";
    private static final byte[] PDF_MAGIC_BYTES = {'%', 'P', 'D', 'F', '-'};

    private final UserService userService;
    private final FileDocumentRepository fileDocumentRepository;
    private final FileDocumentMapper fileDocumentMapper;

    public FileDocumentService(
            UserService userService,
            FileDocumentRepository fileDocumentRepository,
            FileDocumentMapper fileDocumentMapper) {
        this.userService = userService;
        this.fileDocumentRepository = fileDocumentRepository;
        this.fileDocumentMapper = fileDocumentMapper;
    }

    @Transactional
    public DocumentResponse uploadDocument(
            MultipartFile file, DocumentType documentType, Authentication authentication) {
        {
            User owner = userService.findOrCreateCurrentUser(authentication);
            validateFileMetadata(file, documentType);

            byte[] content = readBytes(file);
            if (!startsWithPdfMagicBytes(content)) {
                throw new BadRequestException("Het bestand is geen geldig PDF-bestand.");
            }

            FileDocument document =
                    new FileDocument(
                            owner,
                            documentType,
                            normalizeFileName(file.getOriginalFilename()),
                            PDF_CONTENT_TYPE,
                            content);
            FileDocument saved = fileDocumentRepository.save(document);
            return fileDocumentMapper.toResponse(saved);
        }
    }

    @Transactional
    public List<DocumentResponse> getOwnDocuments(Authentication authentication) {
        User owner = userService.findOrCreateCurrentUser(authentication);
        return fileDocumentRepository.findByOwnerIdOrderByUploadedAtDesc(owner.getId()).stream()
                .map(fileDocumentMapper::toResponse)
                .toList();
    }

    @Transactional
    public FileDocument downloadDocument(Long documentId, Authentication authentication) {
        userService.findOrCreateCurrentUser(authentication);
        return fileDocumentRepository
                .findById(documentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Document met id " + documentId + " niet gevonden."));
    }

    @Transactional
    public void deleteOwnDocument(Long documentId, Authentication authentication) {
        User worker = userService.findOrCreateCurrentUser(authentication);
        FileDocument document =
                fileDocumentRepository
                        .findById(documentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Document met id " + documentId + " niet gevonden."));

        if (!document.getOwner().getId().equals(worker.getId())) {
            throw new ForbiddenOperationException("Je mag alleen je eigen document verwijderen.");
        }
        if (worker.getVerificationStatus() == VerificationStatus.APPROVED) {
            throw new BusinessRuleConflictException(
                    "Een goedgekeurd verificatiedocument kan niet meer worden verwijderd.");
        }

        fileDocumentRepository.delete(document);
    }

    private void validateFileMetadata(MultipartFile file, DocumentType documentType) {
        if (documentType == null) {
            throw new BadRequestException("Documenttype is verplicht.");
        }
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Upload een niet-leeg PDF-bestand.");
        }
        if (!PDF_CONTENT_TYPE.equalsIgnoreCase(file.getContentType())) {
            throw new BadRequestException("Alleen PDF-bestanden zijn toegestaan.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("Bestand mag maximaal 5 MB groot zijn.");
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new BadRequestException("Het bestand kon niet worden gelezen.");
        }
    }

    private boolean startsWithPdfMagicBytes(byte[] content) {
        if (content.length < PDF_MAGIC_BYTES.length) {
            return false;
        }
        for (int i = 0; i < PDF_MAGIC_BYTES.length; i++) {
            if (content[i] != PDF_MAGIC_BYTES[i]) {
                return false;
            }
        }
        return true;
    }

    private String normalizeFileName(String originalFileName) {
        if (originalFileName == null || originalFileName.isBlank()) {
            return "document.pdf";
        }
        String normalized = originalFileName.replace("\\", "/");
        int slashIndex = normalized.lastIndexOf('/');
        String fileName = slashIndex >= 0 ? normalized.substring(slashIndex + 1) : normalized;
        return fileName.isBlank() ? "document.pdf" : fileName;
    }
}
