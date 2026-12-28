package me.jvdz.fairder.api.services;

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

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VerificationService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final KvkRegistryClient kvkRegistryClient;
    private final UserMapper userMapper;
    private final FileDocumentRepository fileDocumentRepository;

    public VerificationService(
            UserService userService,
            UserRepository userRepository,
            KvkRegistryClient kvkRegistryClient,
            UserMapper userMapper,
            FileDocumentRepository fileDocumentRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.kvkRegistryClient = kvkRegistryClient;
        this.userMapper = userMapper;
        this.fileDocumentRepository = fileDocumentRepository;
    }

    @Transactional
    public UserResponse submitVerification(
            VerificationSubmitRequest request, Authentication authentication) {
        User worker = userService.findOrCreateCurrentUser(authentication);

        if (worker.getVerificationStatus() != VerificationStatus.UNVERIFIED
                && worker.getVerificationStatus() != VerificationStatus.REJECTED) {
            throw new BusinessRuleConflictException(
                    "Verificatie kan alleen worden ingediend als de status UNVERIFIED of REJECTED is.");
        }
        String normalizedKvk = normalizeKvkNumber(request.kvkNumber());
        validateKvkForEmploymentType(request.employmentType(), normalizedKvk);

        worker.setEmploymentType(request.employmentType());
        worker.setKvkNumber(normalizedKvk);
        worker.setVerificationReason(null);
        worker.setVerificationStatus(VerificationStatus.PENDING);

        User saved = userRepository.save(worker);
        return userMapper.toResponse(saved);
    }

    private void validateKvkForEmploymentType(EmploymentType employmentType, String kvkNumber) {
        if (employmentType == EmploymentType.SELF_EMPLOYED && kvkNumber == null) {
            throw new BadRequestException("Kvk-nummer is verplicht voor zelfstandigen.");
        }
        if (kvkNumber == null) {
            return;
        }
        if (!kvkRegistryClient.isValidFormat(kvkNumber)) {
            throw new BadRequestException(
                    "Kvk-nummer heeft een ongeldig formaat en moet uit exact 8 cijfers bestaan.");
        }
        if (!kvkRegistryClient.existsInRegistry(kvkNumber)) {
            throw new BadRequestException("Kvk-nummer bestaat niet in het KvK-register.");
        }
    }

    private String normalizeKvkNumber(String kvkNumber) {
        if (kvkNumber == null || kvkNumber.isBlank()) {
            return null;
        }
        return kvkNumber.trim();
    }

    @Transactional
    public List<UserResponse> getPendingVerifications(Authentication authentication) {
        userService.findOrCreateCurrentUser(
                authentication); // Ensure the user exists and is authenticated
        return userRepository
                .findByPrimaryRoleAndVerificationStatus(
                        UserPrimaryRole.WORKER, VerificationStatus.PENDING)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse reviewVerification(
            Long workerId, VerificationReviewRequest request, Authentication authentication) {
        userService.findOrCreateCurrentUser(authentication);
        validateReviewRequest(request);

        User worker =
                userRepository
                        .findById(workerId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Gebruiker met id " + workerId + " niet gevonden."));

        if (worker.getPrimaryRole() != UserPrimaryRole.WORKER) {
            throw new BadRequestException(
                    "Alleen flexkrachten kunnen worden goedgekeurd (of afgewezen).");
        }
        if (worker.getVerificationStatus() != VerificationStatus.PENDING) {
            throw new BusinessRuleConflictException(
                    "Verificatie kan alleen worden beoordeeld als de status PENDING is.");
        }

        if (request.decision() == VerificationStatus.APPROVED
                && fileDocumentRepository.findByOwnerIdOrderByUploadedAtDesc(workerId).isEmpty()) {
            throw new BusinessRuleConflictException(
                    "Kan niet goedkeuren: flexkracht heeft nog geen geanonimiseerde ID-kopie geüpload.");
        }

        worker.setVerificationStatus(request.decision());
        worker.setVerificationReason(
                request.decision() == VerificationStatus.REJECTED ? request.reason().trim() : null);

        User saved = userRepository.save(worker);
        return userMapper.toResponse(saved);
    }

    private void validateReviewRequest(VerificationReviewRequest request) {
        VerificationStatus decision = request.decision();
        if (decision != VerificationStatus.APPROVED && decision != VerificationStatus.REJECTED) {
            throw new BadRequestException("Beslissing moet APPROVED of REJECTED zijn.");
        }
        if (decision == VerificationStatus.REJECTED
                && (request.reason() == null || request.reason().isBlank())) {
            throw new BadRequestException("Een afwijzingsreden is verplicht bij afkeuren.");
        }
    }
}
