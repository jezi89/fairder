package me.jvdz.fairder.api.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import me.jvdz.fairder.api.dtos.DocumentResponse;
import me.jvdz.fairder.api.entities.*;
import me.jvdz.fairder.api.exceptions.BadRequestException;
import me.jvdz.fairder.api.exceptions.BusinessRuleConflictException;
import me.jvdz.fairder.api.exceptions.ForbiddenOperationException;
import me.jvdz.fairder.api.mappers.FileDocumentMapper;
import me.jvdz.fairder.api.repositories.FileDocumentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class FileDocumentServiceTest {

    @Mock private UserService userService;

    @Mock private FileDocumentRepository fileDocumentRepository;

    @Spy private FileDocumentMapper fileDocumentMapper = new FileDocumentMapper();

    @InjectMocks private FileDocumentService fileDocumentService;

    @Test
    void uploadDocument_withValidPdf_storesDocumentWithNormalizedFileName() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = userWithId(1L);
        byte[] pdfBytes = "%PDF-1.4 sample content".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file =
                new MockMultipartFile(
                        "file", "C:\\Users\\test\\kopie-id.pdf", "application/pdf", pdfBytes);

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(worker);
        when(fileDocumentRepository.save(any(FileDocument.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DocumentResponse result =
                fileDocumentService.uploadDocument(file, DocumentType.ANONYMIZED_ID, auth);

        // Assert
        assertThat(result.fileName()).isEqualTo("kopie-id.pdf");
        assertThat(result.contentType()).isEqualTo("application/pdf");
        assertThat(result.ownerId()).isEqualTo(1L);
        verify(fileDocumentRepository).save(any(FileDocument.class));
    }

    @Test
    void uploadDocument_withFakePdfBytes_throwsBadRequest() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = userWithId(1L);
        MockMultipartFile fakePdf =
                new MockMultipartFile(
                        "file",
                        "nep.pdf",
                        "application/pdf",
                        "dit is geen pdf".getBytes(StandardCharsets.UTF_8));
        when(userService.findOrCreateCurrentUser(auth)).thenReturn(worker);

        // Act & Assert
        assertThatThrownBy(() ->
                        fileDocumentService.uploadDocument(
                                fakePdf, DocumentType.ANONYMIZED_ID, auth))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("geen geldig PDF-bestand");
    }

    @Test
    void deleteOwnDocument_ofAnotherUser_throwsForbidden() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User currentWorker = userWithId(1L);
        User otherWorker = userWithId(2L);
        FileDocument otherDoc =
                new FileDocument(
                        otherWorker,
                        DocumentType.ANONYMIZED_ID,
                        "id.pdf",
                        "application/pdf",
                        "%PDF-1.4".getBytes());

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(currentWorker);
        when(fileDocumentRepository.findById(10L)).thenReturn(Optional.of(otherDoc));

        // Act & Assert
        assertThatThrownBy(() -> fileDocumentService.deleteOwnDocument(10L, auth))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    @Test
    void deleteOwnDocument_whenWorkerAlreadyApproved_throwsConflict() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User approvedWorker = userWithId(1L);
        approvedWorker.setVerificationStatus(VerificationStatus.APPROVED);
        FileDocument ownDoc =
                new FileDocument(
                        approvedWorker,
                        DocumentType.ANONYMIZED_ID,
                        "id.pdf",
                        "application/pdf",
                        "%PDF-1.4".getBytes());

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(approvedWorker);
        when(fileDocumentRepository.findById(10L)).thenReturn(Optional.of(ownDoc));

        // Act & Assert
        assertThatThrownBy(() -> fileDocumentService.deleteOwnDocument(10L, auth))
                .isInstanceOf(BusinessRuleConflictException.class);
    }

    private User userWithId(Long id) {
        User user =
                new User(
                        "sub-" + id,
                        "worker" + id + "@fairder.nl",
                        "Worker " + id,
                        UserPrimaryRole.WORKER);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
