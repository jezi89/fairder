package me.jvdz.fairder.api.controller;

import me.jvdz.fairder.api.dtos.DocumentResponse;
import me.jvdz.fairder.api.entities.DocumentType;
import me.jvdz.fairder.api.entities.FileDocument;
import me.jvdz.fairder.api.services.FileDocumentService;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
public class FileDocumentController {

    private final FileDocumentService fileDocumentService;

    public FileDocumentController(FileDocumentService fileDocumentService) {
        this.fileDocumentService = fileDocumentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('WORKER')")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "ANONYMIZED_ID") DocumentType documentType,
            Authentication authentication) {
        DocumentResponse response =
                fileDocumentService.uploadDocument(file, documentType, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('WORKER')")
    public List<DocumentResponse> getOwnDocuments(Authentication authentication) {
        return fileDocumentService.getOwnDocuments(authentication);
    }

    @GetMapping("/{documentId}/download")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadDocument(
            @PathVariable Long documentId, Authentication authentication) {
        FileDocument document = fileDocumentService.downloadDocument(documentId, authentication);
        byte[] content = document.getContent();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentLength(content.length);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(document.getFileName(), StandardCharsets.UTF_8)
                        .build());

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }

    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasRole('WORKER')")
    public ResponseEntity<Void> deleteOwnDocument(
            @PathVariable Long documentId, Authentication authentication) {
        fileDocumentService.deleteOwnDocument(documentId, authentication);
        return ResponseEntity.noContent().build();
    }
}
