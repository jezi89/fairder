package me.jvdz.fairder.api.exceptions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_returns404ProblemDetail() {
        // Arrange
        ResourceNotFoundException exception =
                new ResourceNotFoundException("Shift 99 niet gevonden");

        // Act
        ProblemDetail result = handler.handleNotFound(exception);

        // Assert
        assertThat(result.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(result.getTitle()).isEqualTo("Niet gevonden");
        assertThat(result.getDetail()).isEqualTo("Shift 99 niet gevonden");
    }

    @Test
    void handleConflict_returns409ProblemDetail() {
        // Arrange
        BusinessRuleConflictException exception =
                new BusinessRuleConflictException("Maximaal 7 open boekingen bereikt");

        // Act
        ProblemDetail result = handler.handleConflict(exception);

        // Assert
        assertThat(result.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(result.getDetail()).isEqualTo("Maximaal 7 open boekingen bereikt");
    }

    @Test
    void handleForbidden_returns403ProblemDetail() {
        // Arrange
        ForbiddenOperationException exception =
                new ForbiddenOperationException("Alleen goedgekeurde flexkrachten mogen boeken");

        // Act
        ProblemDetail result = handler.handleForbidden(exception);

        // Assert
        assertThat(result.getStatus()).isEqualTo(HttpStatus.FORBIDDEN.value());
        assertThat(result.getDetail()).isEqualTo("Alleen goedgekeurde flexkrachten mogen boeken");
    }

    @Test
    void handleBadRequest_returns400ProblemDetail() {
        // Arrange
        BadRequestException exception =
                new BadRequestException("Eindtijd moet na starttijd liggen");

        // Act
        ProblemDetail result = handler.handleBadRequest(exception);

        // Assert
        assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(result.getDetail()).isEqualTo("Eindtijd moet na starttijd liggen");
    }

    @Test
    void handleDataIntegrityViolation_returns409ProblemDetail() {
        // Arrange
        DataIntegrityViolationException exception =
                new DataIntegrityViolationException(
                        "Duplicate key value violates unique constraint");

        // Act
        ProblemDetail result = handler.handleDataIntegrityViolation(exception);

        // Assert
        assertThat(result.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(result.getTitle()).isEqualTo("Conflict");

        //
    }

    @Test
    void handleAccessDeniedException_rethrowsAccessDeniedException() {
        // Arrange
        AccessDeniedException exception = new AccessDeniedException("Forbidden");

        // Act & Assert
        assertThatThrownBy(() -> handler.handleAccessDeniedException(exception))
                .isSameAs(exception);
    }

    @Test
    void handleUnexpected_returns500ProblemDetailWitoutLeakingDetails() {
        // Arrange
        Exception exception = new Exception("sensitive internal SQL error");

        // Act
        ProblemDetail result = handler.handleUnexpected(exception);

        // Assert
        assertThat(result.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(result.getDetail()).isEqualTo("Er is een onverwachte fout opgetreden.");
    }
}
