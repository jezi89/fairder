package me.jvdz.fairder.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.entities.UserPrimaryRole;
import me.jvdz.fairder.api.entities.UserStatus;
import me.jvdz.fairder.api.repositories.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UserControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private UserRepository userRepository;

    @Test
    void getCurrentUser_onFirstLogin_createsProfileInDatabase() throws Exception {
        // Act
        mockMvc.perform(
                        get("/api/v1/users/me")
                                .with(
                                        jwt().jwt(j ->
                                                        j.subject("sub-new")
                                                                .claim("email", "Nieuw.fairder.nl"))
                                                .authorities(
                                                        new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nieuw.fairder.nl"));

        // Assert
        assertThat(userRepository.findByKeycloakSubject("sub-new")).isPresent();
    }

    @Test
    void getAllUsers_asBlockedAdmin_returns403() throws Exception {
        // Arrange
        User admin =
                new User("sub-blocked", "blocked@fairder.nl", "Blocked", UserPrimaryRole.ADMIN);
        admin.setStatus(UserStatus.BLOCKED);
        userRepository.save(admin);

        // Act & Assert
        mockMvc.perform(
                        get("/api/v1/users")
                                .with(
                                        jwt().jwt(j -> j.subject("sub-blocked"))
                                                .authorities(
                                                        new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Dit account is geblokkeerd."));
    }
}
