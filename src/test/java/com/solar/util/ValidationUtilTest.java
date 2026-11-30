package com.solar.util;

import com.solar.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying input validation across the application.
 */
class ValidationUtilTest {

    @Test
    @DisplayName("Email validation checks format correctly")
    void testEmailValidation() {
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("admin@solar.local"));
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("user.test+1@example.com"));

        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail("invalid-email"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail(""));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail(null));
    }

    @Test
    @DisplayName("Password strength requires minimum 6 characters")
    void testPasswordValidation() {
        assertDoesNotThrow(() -> ValidationUtil.validatePassword("secret123"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePassword("12345"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePassword(null));
    }

    @Test
    @DisplayName("Device code format requires 3-30 valid characters")
    void testDeviceCodeValidation() {
        assertDoesNotThrow(() -> ValidationUtil.validateDeviceCode("DEV-SP-001"));
        assertDoesNotThrow(() -> ValidationUtil.validateDeviceCode("BATTERY_1"));

        assertThrows(ValidationException.class, () -> ValidationUtil.validateDeviceCode("D!"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateDeviceCode(""));
    }

    @Test
    @DisplayName("Tariff rate validation enforces positive realistic pricing")
    void testTariffRateValidation() {
        assertDoesNotThrow(() -> ValidationUtil.validateTariffRate(0.185));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTariffRate(0.0));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTariffRate(-0.15));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTariffRate(15.0));
    }

    @Test
    @DisplayName("Maintenance ticket code validation")
    void testTicketCodeValidation() {
        assertDoesNotThrow(() -> ValidationUtil.validateTicketCode("TCK-2026-001"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTicketCode("A"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTicketCode(null));
    }
}
