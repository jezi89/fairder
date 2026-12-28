package me.jvdz.fairder.api.services;

import static me.jvdz.fairder.api.entities.VerificationStatus.APPROVED;
import static me.jvdz.fairder.api.entities.VerificationStatus.REJECTED;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import me.jvdz.fairder.api.dtos.UserResponse;
import me.jvdz.fairder.api.dtos.VerificationReviewRequest;
import me.jvdz.fairder.api.dtos.VerificationSubmitRequest;
import me.jvdz.fairder.api.entities.*;
import me.jvdz.fairder.api.exceptions.BadRequestException;
import me.jvdz.fairder.api.exceptions.BusinessRuleConflictException;
import me.jvdz.fairder.api.exceptions.ResourceNotFoundException;
import me.jvdz.fairder.api.mappers.UserMapper;
import me.jvdz.fairder.api.repositories.FileDocumentRepository;
import me.jvdz.fairder.api.repositories.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class VerificationServiceTest {

    @Mock private UserService userService;
    @Mock private UserRepository userRepository;
    @Mock private KvkRegistryClient kvkRegistryClient;
    @Spy private UserMapper userMapper = new UserMapper();
    @Mock private FileDocumentRepository fileDocumentRepository;

    @InjectMocks private VerificationService verificationService;

    private User newWorker() {
        return new User("sub-1", "anna@fairder.nl", "Worker", UserPrimaryRole.WORKER);
    }

    private User newAdmin() {
        return new User("sub-admin", "admin@fairder.nl", "Admin", UserPrimaryRole.ADMIN);
    }

    @Test
    void submitVerification_selfEmployedWithValidKvk_setsPendingAndClearsReason() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        worker.setVerificationStatus(VerificationStatus.REJECTED);
        worker.setVerificationReason("BSN Zichtbaar");

        VerificationSubmitRequest request =
                new VerificationSubmitRequest(EmploymentType.SELF_EMPLOYED, "12345678");

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(worker);
        when(kvkRegistryClient.isValidFormat("12345678")).thenReturn(true);
        when(kvkRegistryClient.existsInRegistry("12345678")).thenReturn(true);
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        UserResponse result = verificationService.submitVerification(request, auth);

        // Assert
        assertThat(result.verificationStatus()).isEqualTo(VerificationStatus.PENDING);
        assertThat(result.employmentType()).isEqualTo(EmploymentType.SELF_EMPLOYED);
        assertThat(result.kvkNumber()).isEqualTo("12345678");
        assertThat(result.verificationReason()).isNull();
        verify(userRepository).save(worker);
    }

    @Test
    void submitVerification_temporaryAgencyWithoutKvk_setsPending() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        worker.setVerificationStatus(VerificationStatus.REJECTED);
        worker.setVerificationReason("BSN Zichtbaar");

        VerificationSubmitRequest request =
                new VerificationSubmitRequest(EmploymentType.TEMPORARY_AGENCY, null);

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(worker);
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        UserResponse result = verificationService.submitVerification(request, auth);

        // Assert
        assertThat(result.verificationStatus()).isEqualTo(VerificationStatus.PENDING);
        assertThat(result.employmentType()).isEqualTo(EmploymentType.TEMPORARY_AGENCY);
        assertThat(result.verificationReason()).isNull();
    }

    @ParameterizedTest
    @EnumSource(
            value = VerificationStatus.class,
            names = {"PENDING", "APPROVED"})
    void submitVerification_withStatusPendingOrApproved_throwsConflict(VerificationStatus status) {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        worker.setVerificationStatus(status);

        VerificationSubmitRequest request =
                new VerificationSubmitRequest(EmploymentType.SELF_EMPLOYED, "12345678");

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(worker);

        // Act & Assert
        assertThatThrownBy(() -> verificationService.submitVerification(request, auth))
                .isInstanceOf(BusinessRuleConflictException.class);
    }

    @Test
    void submitVerification_selfEmployedWithoutKvk_throwsBadRequest() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        VerificationSubmitRequest request =
                new VerificationSubmitRequest(EmploymentType.SELF_EMPLOYED, null);

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(worker);

        // Act & Assert
        assertThatThrownBy(() -> verificationService.submitVerification(request, auth))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Kvk-nummer is verplicht voor zelfstandigen.");
    }

    @Test
    void submitVerification_invalidKvkFormat_throwsBadRequest() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        VerificationSubmitRequest request =
                new VerificationSubmitRequest(EmploymentType.SELF_EMPLOYED, "1234");

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(worker);
        when(kvkRegistryClient.isValidFormat("1234")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> verificationService.submitVerification(request, auth))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(
                        "Kvk-nummer heeft een ongeldig formaat en moet uit exact 8 cijfers bestaan.");
    }

    @Test
    void submitVerification_unknownKvk_throwsBadRequest() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        VerificationSubmitRequest request =
                new VerificationSubmitRequest(EmploymentType.SELF_EMPLOYED, "00001234");

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(worker);
        when(kvkRegistryClient.isValidFormat("00001234")).thenReturn(true);
        when(kvkRegistryClient.existsInRegistry("00001234")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> verificationService.submitVerification(request, auth))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Kvk-nummer bestaat niet in het KvK-register.");
    }

    @Test
    void reviewVerification_approveWithUploadedDocument_setsApprovedAndClearsReason() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User admin = newAdmin();
        User worker = newWorker();
        worker.setVerificationStatus(VerificationStatus.PENDING);
        worker.setVerificationReason("BSN Zichtbaar");

        VerificationReviewRequest request =
                new VerificationReviewRequest(APPROVED, "Alles in orde. Je mag aan de slag!");

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(admin);
        when(userRepository.findById(1L)).thenReturn(Optional.of(worker));
        when(fileDocumentRepository.findByOwnerIdOrderByUploadedAtDesc(1L))
                .thenReturn(List.of(mock(FileDocument.class)));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        UserResponse result = verificationService.reviewVerification(1L, request, auth);

        // Assert
        assertThat(result.verificationStatus()).isEqualTo(APPROVED);
        assertThat(result.verificationReason()).isNull();
        verify(userRepository).save(worker);
    }

    @Test
    void reviewVerification_approveWithoutDocument_throwsConflict() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        worker.setVerificationStatus(VerificationStatus.PENDING);
        VerificationReviewRequest request = new VerificationReviewRequest(APPROVED, null);

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(newAdmin());
        when(userRepository.findById(1L)).thenReturn(Optional.of(worker));
        when(fileDocumentRepository.findByOwnerIdOrderByUploadedAtDesc(1L)).thenReturn(List.of());

        // Act & Assert
        assertThatThrownBy(() -> verificationService.reviewVerification(1L, request, auth))
                .isInstanceOf(BusinessRuleConflictException.class);
        assertThat(worker.getVerificationStatus()).isEqualTo(VerificationStatus.PENDING);
        verify(userRepository, never()).save(any());
    }

    @Test
    void reviewVerification_rejectWithReason_setsRejectedAndStoresReason() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        worker.setVerificationStatus(VerificationStatus.PENDING);
        VerificationReviewRequest request =
                new VerificationReviewRequest(REJECTED, "  BSN zichtbaar  ");

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(newAdmin());
        when(userRepository.findById(1L)).thenReturn(Optional.of(worker));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        UserResponse result = verificationService.reviewVerification(1L, request, auth);

        // Assert
        assertThat(result.verificationStatus()).isEqualTo(REJECTED);
        assertThat(result.verificationReason()).isEqualTo("BSN zichtbaar");
        verify(userRepository).save(worker);
        verifyNoInteractions(fileDocumentRepository);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void reviewVerification_rejectWithoutReason_throwsBadRequest(String reason) {
        // Arrange
        Authentication auth = mock(Authentication.class);
        VerificationReviewRequest request = new VerificationReviewRequest(REJECTED, reason);

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(newAdmin());

        // Act & Assert
        assertThatThrownBy(() -> verificationService.reviewVerification(1L, request, auth))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Een afwijzingsreden is verplicht bij afkeuren.");
        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(
            value = VerificationStatus.class,
            names = {"UNVERIFIED", "APPROVED", "REJECTED"})
    void reviewVerification_whenNotPending_throwsConflict(VerificationStatus status) {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User worker = newWorker();
        worker.setVerificationStatus(status);
        VerificationReviewRequest request = new VerificationReviewRequest(APPROVED, null);

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(newAdmin());
        when(userRepository.findById(1L)).thenReturn(Optional.of(worker));

        // Act & Assert
        assertThatThrownBy(() -> verificationService.reviewVerification(1L, request, auth))
                .isInstanceOf(BusinessRuleConflictException.class)
                .hasMessage("Verificatie kan alleen worden beoordeeld als de status PENDING is.");
        verify(userRepository, never()).save(any());
        verifyNoInteractions(fileDocumentRepository);
    }

    @ParameterizedTest
    @EnumSource(
            value = UserPrimaryRole.class,
            names = {"EMPLOYER", "ADMIN"})
    void reviewVerification_forNonWorker_throwsBadRequest(UserPrimaryRole role) {
        // Arrange
        Authentication auth = mock(Authentication.class);
        User nonWorker = new User("sub-2", "bob@fairder.nl", "Bob", role);
        nonWorker.setVerificationStatus(VerificationStatus.PENDING);
        VerificationReviewRequest request = new VerificationReviewRequest(APPROVED, null);

        when(userService.findOrCreateCurrentUser(auth)).thenReturn(newAdmin());
        when(userRepository.findById(2L)).thenReturn(Optional.of(nonWorker));

        // Act & Assert
        assertThatThrownBy(() -> verificationService.reviewVerification(2L, request, auth))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Alleen flexkrachten kunnen worden goedgekeurd (of afgewezen).");
        verify(userRepository, never()).save(any());
        verifyNoInteractions(fileDocumentRepository);
    }

    @Test
    void reviewVerification_whenUserNotFound_throwsResourceNotFoundException() {
        // Arrange
        Authentication auth = mock(Authentication.class);
        when(userService.findOrCreateCurrentUser(auth)).thenReturn(newAdmin());
        when(userRepository.findById(3L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() ->
                        verificationService.reviewVerification(
                                3L, new VerificationReviewRequest(APPROVED, null), auth))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Gebruiker met id 3 niet gevonden.");
    }

    // TODO Tets voor decision = PENDING / UNVERIFIED → BadRequestException
}
