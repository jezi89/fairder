package me.jvdz.fairder.api.services;

public interface KvkRegistryClient {
    boolean isValidFormat(String kvkNumber);

    boolean existsInRegistry(String kvkNumber);
}
