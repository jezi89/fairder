package me.jvdz.fairder.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import me.jvdz.fairder.api.config.SecurityConfig;
import me.jvdz.fairder.api.dtos.UserResponse;
import me.jvdz.fairder.api.dtos.VerificationSubmitRequest;
import me.jvdz.fairder.api.entities.EmploymentType;
import me.jvdz.fairder.api.entities.UserPrimaryRole;
import me.jvdz.fairder.api.entities.UserStatus;
import me.jvdz.fairder.api.entities.VerificationStatus;
import me.jvdz.fairder.api.exceptions.GlobalExceptionHandler;
import me.jvdz.fairder.api.services.VerificationService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VerificationController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class VerificationControllerWebMvcTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private VerificationService verificationService;

    @MockitoBean private JwtDecoder jwtDecoder;

    @Test
    void submitVerification_asWorker_returns200() throws Exception {
        // Arrange
        VerificationSubmitRequest request =
                new VerificationSubmitRequest(EmploymentType.SELF_EMPLOYED, "12345678");

        UserResponse response =
                new UserResponse(
                        1L,
                        "sub-worker-1",
                        "worker@example.nl",
                        "Worker",
                        UserPrimaryRole.WORKER,
                        UserStatus.ACTIVE,
                        EmploymentType.SELF_EMPLOYED,
                        "12345678",
                        VerificationStatus.PENDING,
                        null,
                        null,
                        null);

        when(verificationService.submitVerification(eq(request), any(Authentication.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(
                        put("/api/v1/verification/me")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {"employmentType":"SELF_EMPLOYED","kvkNumber":"12345678"}
                                        """)
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationStatus").value("PENDING"))
                .andExpect(jsonPath("$.employmentType").value("SELF_EMPLOYED"))
                .andExpect(jsonPath("$.kvkNumber").value("12345678"));

        verify(verificationService).submitVerification(eq(request), any(Authentication.class));
    }

    @Test
    void submitVerification_asEmployer_returns403() throws Exception {
        mockMvc.perform(
                        put("/api/v1/verification/me")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {"employmentType":"SELF_EMPLOYED","kvkNumber":"12345678"}
                                        """)
                                .with(
                                        jwt().authorities(
                                                        new SimpleGrantedAuthority(
                                                                "ROLE_EMPLOYER"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(verificationService);
    }

    @Test
    void submitVerification_withoutEmploymentType_returns400() throws Exception {
        mockMvc.perform(
                        put("/api/v1/verification/me")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.fieldErrors.employmentType")
                                .value("Contractvorm is verplicht."));

        verifyNoInteractions(verificationService);
    }
}
