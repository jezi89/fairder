package me.jvdz.fairder.api.controller;

import jakarta.validation.Valid;

import me.jvdz.fairder.api.dtos.UserResponse;
import me.jvdz.fairder.api.dtos.VerificationReviewRequest;
import me.jvdz.fairder.api.dtos.VerificationSubmitRequest;
import me.jvdz.fairder.api.services.VerificationService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getPendingVerifications(Authentication authentication) {
        return verificationService.getPendingVerifications(authentication);
    }

    @PatchMapping("/{workerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse reviewVerification(
            @PathVariable Long workerId,
            @Valid @RequestBody VerificationReviewRequest request,
            Authentication authentication) {
        return verificationService.reviewVerification(workerId, request, authentication);
    }
}
