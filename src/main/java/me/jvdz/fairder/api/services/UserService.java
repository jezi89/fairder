package me.jvdz.fairder.api.services;

import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.entities.UserPrimaryRole;
import me.jvdz.fairder.api.entities.UserStatus;
import me.jvdz.fairder.api.exceptions.BusinessRuleConflictException;
import me.jvdz.fairder.api.exceptions.ForbiddenOperationException;
import me.jvdz.fairder.api.exceptions.ResourceNotFoundException;
import me.jvdz.fairder.api.repositories.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User findOrCreateCurrentUser(Authentication authentication) {
        Jwt jwt = extractJwt(authentication);
        String subject = jwt.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new ForbiddenOperationException("Token mist een geldige gebruiker-id (sub).");
        }

        User user =
                userRepository
                        .findByKeycloakSubject(subject)
                        .orElseGet(() -> createUserFromToken(jwt, authentication));

        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new ForbiddenOperationException("Dit account is geblokkeerd.");
        }

        UserPrimaryRole tokenRole = extractPrimaryRole(authentication);
        if (user.getPrimaryRole() != tokenRole) {
            user.setPrimaryRole(tokenRole);
        }
        return user;
    }

    @Transactional
    public List<User> findAllUsers(Authentication authentication) {
        findOrCreateCurrentUser(authentication); // Ensure the current user exists and is valid
        return userRepository.findAll();
    }

    @Transactional
    public User updateStatus(Long userId, UserStatus status, Authentication authentication) {
        User currentUser = findOrCreateCurrentUser(authentication);
        if (currentUser.getId().equals(userId)) {
            throw new BusinessRuleConflictException("Je kunt je eigen status niet wijzigen.");
        }

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Gebruiker met id " + userId + " niet gevonden."));

        user.setStatus(status);
        return userRepository.save(user);
    }

    private User createUserFromToken(Jwt jwt, Authentication authentication) {
        String email = normalizeEmail(jwt.getClaimAsString("email"));
        String displayName = resolveDisplayName(jwt);
        UserPrimaryRole role = extractPrimaryRole(authentication);
        User newUser = new User(jwt.getSubject(), email, displayName, role);
        return userRepository.save(newUser);
    }

    private Jwt extractJwt(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        throw new IllegalStateException("Expected JWT authentication from Keycloak.");
    }

    private String resolveDisplayName(Jwt jwt) {
        String name = jwt.getClaimAsString("name");
        if (name != null && !name.isBlank()) {
            return name;
        }
        return jwt.getClaimAsString("preferred_username");
    }

    private String normalizeEmail(String email) {
        return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private UserPrimaryRole extractPrimaryRole(Authentication authentication) {
        List<String> authorities =
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList();

        if (authorities.contains("ROLE_ADMIN")) {
            return UserPrimaryRole.ADMIN;
        }
        if (authorities.contains("ROLE_EMPLOYER")) {
            return UserPrimaryRole.EMPLOYER;
        }
        if (authorities.contains("ROLE_WORKER")) {
            return UserPrimaryRole.WORKER;
        }
        throw new ForbiddenOperationException("Geen geldige Fairder-rol gevonden in het token.");
    }
}
