package me.jvdz.fairder.api.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

class KeycloakRoleConverterTest {

    private final KeycloakRoleConverter converter = new KeycloakRoleConverter("fairder-api");

    @Test
    void convert_mapsAllowedFairderClientRolesToSpringAuthorities() {
        // Arrange
        Jwt jwt =
                Jwt.withTokenValue("test")
                        .header("alg", "none")
                        .claim(
                                "resource_access",
                                Map.of(
                                        "fairder-api",
                                        Map.of(
                                                "roles",
                                                List.of("WORKER", "EMPLOYER", "ADMIN", "WORKER"))))
                        .build();

        // Act
        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        // Assert
        assertThat(authorities)
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_WORKER", "ROLE_EMPLOYER", "ROLE_ADMIN");
    }

    @Test
    void convert_ignoresRealmRolesOtherClientsAndUnknownRoles() {
        // Arrange
        Jwt jwt =
                Jwt.withTokenValue("test-token")
                        .header("alg", "none")
                        .claim("realm_access", Map.of("roles", List.of("ADMIN", "WORKER")))
                        .claim(
                                "resource_access",
                                Map.of(
                                        "fairder-api",
                                        Map.of("roles", List.of("offline_access", "UNKNOWN_ROLE")),
                                        "other-client",
                                        Map.of("roles", List.of("ADMIN"))))
                        .build();

        // Act
        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        // Assert
        assertThat(authorities).isEmpty();
    }

    @Test
    void convert_returnsEmptyCollectionWhenResourceAccessIsMissing() {
        // Arrange
        Jwt jwt =
                Jwt.withTokenValue("test-token").header("alg", "none").subject("user-123").build();

        // Act
        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        // Assert
        assertThat(authorities).isEmpty();
    }
}
