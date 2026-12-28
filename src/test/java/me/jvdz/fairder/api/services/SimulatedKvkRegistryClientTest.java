package me.jvdz.fairder.api.services;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class SimulatedKvkRegistryClientTest {

    @Test
    void isValidFormatAndExistsInRegistry() {
        // Arrange
        SimulatedKvkRegistryClient client = new SimulatedKvkRegistryClient();
        // Act && Assert
        assertTrue(client.isValidFormat("12345678"));
        assertTrue(client.existsInRegistry("12345678"));
    }

    @Test
    void isValidFormatAndDoesNotExistInRegistry() {
        // Arrange
        SimulatedKvkRegistryClient client = new SimulatedKvkRegistryClient();
        // Act && Assert
        assertTrue(client.isValidFormat("00001234"));
        assertFalse(client.existsInRegistry("00001234"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1234", "1234567", "1234abcd", "123456789"})
    void invalidKvkNumber(String number) {
        SimulatedKvkRegistryClient client = new SimulatedKvkRegistryClient();

        assertFalse(client.isValidFormat(number));
        assertFalse(client.existsInRegistry(number));
    }

    @Test
    void isUnknownNumberWithLeadingSpace() {
        // Arrange
        SimulatedKvkRegistryClient client = new SimulatedKvkRegistryClient();

        // Act && Assert
        assertTrue(client.isValidFormat(" 00001234"));
        assertFalse(client.existsInRegistry(" 00001234"));
    }
}
