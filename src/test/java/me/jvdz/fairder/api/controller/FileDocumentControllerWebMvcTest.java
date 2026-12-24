package me.jvdz.fairder.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import me.jvdz.fairder.api.config.SecurityConfig;
import me.jvdz.fairder.api.dtos.DocumentResponse;
import me.jvdz.fairder.api.entities.DocumentType;
import me.jvdz.fairder.api.entities.FileDocument;
import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.entities.UserPrimaryRole;
import me.jvdz.fairder.api.exceptions.GlobalExceptionHandler;
import me.jvdz.fairder.api.services.FileDocumentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@WebMvcTest(FileDocumentController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class FileDocumentControllerWebMvcTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private FileDocumentService fileDocumentService;
    @MockitoBean private JwtDecoder jwtDecoder;

    @Test
    void uploadDocument_asWorker_returns201() throws Exception {
        // Arrange
        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "kopie-id.pdf",
                        MediaType.APPLICATION_PDF_VALUE,
                        "%PDF-1.4 test".getBytes());
        DocumentResponse response =
                new DocumentResponse(
                        1L,
                        10L,
                        DocumentType.ANONYMIZED_ID,
                        "kopie-id.pdf",
                        "application/pdf",
                        LocalDateTime.now());
        when(fileDocumentService.uploadDocument(any(), eq(DocumentType.ANONYMIZED_ID), any()))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(
                        multipart("/api/v1/documents")
                                .file(file)
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isCreated()) // 201
                .andExpect(jsonPath("$.fileName").value("kopie-id.pdf"));
    }

    @Test
    void downloadDocument_asAdmin_returns200WithPdfHeaders() throws Exception {
        // Arrange
        User worker = new User("sub-1", "worker@fairder.nl", "Worker", UserPrimaryRole.WORKER);
        byte[] pdfBytes = "%PDF-1.4 content".getBytes(StandardCharsets.UTF_8);
        FileDocument doc =
                new FileDocument(
                        worker,
                        DocumentType.ANONYMIZED_ID,
                        "kopie-id.pdf",
                        "application/pdf",
                        pdfBytes);
        when(fileDocumentService.downloadDocument(eq(5L), any())).thenReturn(doc);

        // Act & Assert
        mockMvc.perform(
                        get("/api/v1/documents/5/download")
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(
                        header().string(
                                        HttpHeaders.CONTENT_DISPOSITION,
                                        org.hamcrest.Matchers.containsString("attachment")))
                .andExpect(content().bytes(pdfBytes)); // exacte bytes terug
    }

    @Test
    void downloadDocument_asWorker_returns403() throws Exception {
        mockMvc.perform(
                        get("/api/v1/documents/5/download")
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteOwnDocument_asWorker_returns204() throws Exception {
        mockMvc.perform(
                        delete("/api/v1/documents/5")
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isNoContent());

        verify(fileDocumentService).deleteOwnDocument(eq(5L), any()); // check de delegatie
    }
}
