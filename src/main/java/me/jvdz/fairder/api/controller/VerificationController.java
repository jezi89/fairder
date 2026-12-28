package me.jvdz.fairder.api.controller;

import jakarta.validation.Valid;

import me.jvdz.fairder.api.dtos.UserResponse;
import me.jvdz.fairder.api.dtos.VerificationSubmitRequest;
import me.jvdz.fairder.api.services.VerificationService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/verification")
public class VerificationController {
    private final VerificationService verificationService;

    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('WORKER')")
    public UserResponse submitVerification(
            @Valid @RequestBody VerificationSubmitRequest request, Authentication authentication) {
        return verificationService.submitVerification(request, authentication);
    }
}
