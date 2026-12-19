package me.jvdz.fairder.api.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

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
        return createProblem(HttpStatus.BAD_REQUEST, "Ongeldige verzoek", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        ProblemDetail detail = createProblem(
                HttpStatus.BAD_REQUEST,
                "Validatiefout",
                "Één of meer velden zijn ongeldig. Zie de details voor meer informatie."
        );
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        detail.setProperty("fieldErrors", fieldErrors);
        return detail;
    }

    private ProblemDetail createProblem(HttpStatus httpStatus, String title, String message) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(httpStatus, message);
        detail.setTitle(title);
        return detail;
    }
}



