package me.jvdz.fairder.api.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
// 15 kant-en-klare Spring-handlers cadeau met ResponseEntityExceptionHandler
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException exception) {
        return createProblem(HttpStatus.NOT_FOUND, "Niet gevonden", exception.getMessage());
    }

    @ExceptionHandler(BusinessRuleConflictException.class)
    public ProblemDetail handleConflict(BusinessRuleConflictException exception) {
        return createProblem(HttpStatus.CONFLICT, "Conflict", exception.getMessage());
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ProblemDetail handleForbidden(ForbiddenOperationException exception) {
        return createProblem(HttpStatus.FORBIDDEN, "Niet toegestaan", exception.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequest(BadRequestException exception) {
        return createProblem(HttpStatus.BAD_REQUEST, "Ongeldig verzoek", exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        return createProblem(
                HttpStatus.CONFLICT, "Conflict", "De gegevens botsen met bestaande data.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDeniedException(AccessDeniedException exception) {
        throw exception;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception) {
        log.error("Unexpected error occurred", exception);
        return createProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Interne fout",
                "Er is een onverwachte fout opgetreden.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail detail =
                createProblem(
                        HttpStatus.BAD_REQUEST,
                        "Validatiefout",
                        "Eén of meer velden zijn ongeldig.");
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        detail.setProperty("fieldErrors", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(headers).body(detail);
    }

    private ProblemDetail createProblem(HttpStatus httpStatus, String title, String message) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(httpStatus, message);
        detail.setTitle(title);
        return detail;
    }
}
