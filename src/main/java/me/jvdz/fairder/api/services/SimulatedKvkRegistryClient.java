package me.jvdz.fairder.api.services;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Simulated Chamber of Commerce (KvK) registry client for local development and testing. Accepts
 * any 8-digit number except numbers starting with "0000" so both valid and unknown KvK numbers can
 * be demonstrated deterministically.
 */
@Component
public class SimulatedKvkRegistryClient implements KvkRegistryClient {
    private static final Pattern KVK_FORMAT = Pattern.compile("^\\d{8}$");

    @Override
    public boolean isValidFormat(String kvkNumber) {
        return kvkNumber != null && KVK_FORMAT.matcher(kvkNumber.trim()).matches();
    }

    @Override
    public boolean existsInRegistry(String kvkNumber) {
        if (!isValidFormat(kvkNumber)) {
            return false;
        }
        return !kvkNumber.trim().startsWith("0000");
    }
}
