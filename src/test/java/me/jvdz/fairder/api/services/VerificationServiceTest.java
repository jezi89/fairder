package me.jvdz.fairder.api.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import me.jvdz.fairder.api.dtos.UserResponse;
import me.jvdz.fairder.api.dtos.VerificationSubmitRequest;
import me.jvdz.fairder.api.entities.EmploymentType;
import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.entities.UserPrimaryRole;
import me.jvdz.fairder.api.entities.VerificationStatus;
import me.jvdz.fairder.api.exceptions.BadRequestException;
import me.jvdz.fairder.api.exceptions.BusinessRuleConflictException;
import me.jvdz.fairder.api.mappers.UserMapper;
import me.jvdz.fairder.api.repositories.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class VerificationServiceTest {

    @Mock private UserService userService;
    @Mock private UserRepository userRepository;
    @Mock private KvkRegistryClient kvkRegistryClient;
    @Spy private UserMapper userMapper = new UserMapper();

    @InjectMocks private VerificationService verificationService;

    private User newWorker() {
        return new User("sub-1", "anna@fairder.nl", "Worker", UserPrimaryRole.WORKER);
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
}
