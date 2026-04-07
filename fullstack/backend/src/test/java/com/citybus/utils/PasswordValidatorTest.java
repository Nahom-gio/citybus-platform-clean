package com.citybus.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordValidatorTest {

    @Test
    void rejectsShortPasswords() {
        assertThrows(IllegalArgumentException.class, () -> PasswordValidator.validate("short"));
    }

    @Test
    void acceptsValidPassword() {
        PasswordValidator.validate("Password123");
    }
}
