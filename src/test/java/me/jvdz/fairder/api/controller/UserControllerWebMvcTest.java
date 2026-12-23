package me.jvdz.fairder.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import me.jvdz.fairder.api.config.SecurityConfig;
import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.entities.UserPrimaryRole;
import me.jvdz.fairder.api.entities.UserStatus;
import me.jvdz.fairder.api.exceptions.GlobalExceptionHandler;
import me.jvdz.fairder.api.mappers.UserMapper;
import me.jvdz.fairder.api.services.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, UserMapper.class})
class UserControllerWebMvcTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private UserService userService;

    @MockitoBean private JwtDecoder jwtDecoder;

    @Test
    void getCurrentUser_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void getCurrentUser_withValidJwt_returns200AndUserResponse() throws Exception {
        // Arrange
        User worker = new User("sub-worker-1", "benny@fairder.nl", "Benny", UserPrimaryRole.WORKER);

        when(userService.findOrCreateCurrentUser(any())).thenReturn(worker);

        // Act & Assert
        mockMvc.perform(
                        get("/api/v1/users/me")
                                .with(
                                        jwt().jwt(j -> j.subject("sub-worker-1"))
                                                .authorities(
                                                        new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keycloakSubject").value("sub-worker-1"))
                .andExpect(jsonPath("$.email").value("benny@fairder.nl"))
                .andExpect(jsonPath("$.primaryRole").value("WORKER"));
    }

    @Test
    void getAllUsers_asWorker_returns403() throws Exception {
        mockMvc.perform(
                        get("/api/v1/users")
                                .with(
                                        jwt().jwt(j -> j.subject("sub-worker-1"))
                                                .authorities(
                                                        new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllUsers_asAdmin_returns200() throws Exception {
        // Arrange
        User admin = new User("sub-admin-1", "admin@fairder.nl", "Admin", UserPrimaryRole.ADMIN);
        when(userService.findAllUsers(any())).thenReturn(List.of(admin));

        // Act & Assert
        mockMvc.perform(
                        get("/api/v1/users")
                                .with(
                                        jwt().jwt(j -> j.subject("sub-admin-1"))
                                                .authorities(
                                                        new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].primaryRole").value("ADMIN"));
    }

    @Test
    void updateStatus_withMissingRequestBody_returns400WithFieldError() throws Exception {
        // Act & Assert
        mockMvc.perform(
                        patch("/api/v1/users/1/status")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                                .with(
                                        jwt().jwt(j -> j.subject("sub-admin-1"))
                                                .authorities(
                                                        new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.status").value("Status is verplicht."));
    }

    @Test
    void updateStatus_withValidBody_returns200() throws Exception {
        // Arrange
        User blocked =
                new User("sub-worker-1", "benny@fairder.nl", "Benny", UserPrimaryRole.WORKER);
        blocked.setStatus(UserStatus.BLOCKED);
        when(userService.updateStatus(eq(1L), eq(UserStatus.BLOCKED), any())).thenReturn(blocked);

        // Act & Assert
        mockMvc.perform(
                        patch("/api/v1/users/1/status")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"status\": \"BLOCKED\"}")
                                .with(
                                        jwt().jwt(j -> j.subject("sub-admin-1"))
                                                .authorities(
                                                        new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }
}
