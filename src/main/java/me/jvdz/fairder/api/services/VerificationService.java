package me.jvdz.fairder.api.services;

import me.jvdz.fairder.api.dtos.UserResponse;
import me.jvdz.fairder.api.dtos.VerificationSubmitRequest;
import me.jvdz.fairder.api.entities.EmploymentType;
import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.entities.VerificationStatus;
import me.jvdz.fairder.api.exceptions.BadRequestException;
import me.jvdz.fairder.api.exceptions.BusinessRuleConflictException;
import me.jvdz.fairder.api.mappers.UserMapper;
import me.jvdz.fairder.api.repositories.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VerificationService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final KvkRegistryClient kvkRegistryClient;
    private final UserMapper userMapper;

    public VerificationService(
            UserService userService,
            UserRepository userRepository,
            KvkRegistryClient kvkRegistryClient,
            UserMapper userMapper) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.kvkRegistryClient = kvkRegistryClient;
        this.userMapper = userMapper;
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
}
