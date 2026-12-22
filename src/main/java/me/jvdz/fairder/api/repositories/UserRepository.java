package me.jvdz.fairder.api.repositories;

import me.jvdz.fairder.api.entities.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByKeycloakSubject(String keycloakSubject);

    Optional<User> findByEmailIgnoreCase(String email);
}
