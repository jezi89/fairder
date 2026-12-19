package me.jvdz.fairder.api.exceptions;

public class BusinessRuleConflictException extends RuntimeException {
    public BusinessRuleConflictException(String message) {
        super(message);
    }
}
