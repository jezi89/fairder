package me.jvdz.fairder.api.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final Set<String> ALLOWED_ROLES = Set.of("WORKER", "EMPLOYER", "ADMIN");

    private final String clientId;

    public KeycloakRoleConverter(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Object resourceAccessObj = jwt.getClaims().get("resource_access");
        if (!(resourceAccessObj instanceof Map<?, ?> resourceAccess)) {
            return List.of();
        }

        Object clientAccessObj = resourceAccess.get(clientId);
        if (!(clientAccessObj instanceof Map<?, ?> clientAccess)) {
            return List.of();
        }

        Object rolesObj = clientAccess.get("roles");
        if (!(rolesObj instanceof List<?> rolesList)) {
            return List.of();
        }
        return rolesList.stream() // zet de lijst op de lopende band
                .filter(String.class::isInstance) // is dit tekst? zo nee: weg
                .map(String.class::cast) // geef het het label String
                .filter(ALLOWED_ROLES::contains) // is het een van mijn drie rollen? zo nee: weg
                .distinct() // dubbelen weg
                .map(role ->
                        (GrantedAuthority)
                                new SimpleGrantedAuthority(
                                        "ROLE_" + role)) // maak er een Spring-recht van
                .toList(); // van de band af, in een vaste lijst
    }
}
