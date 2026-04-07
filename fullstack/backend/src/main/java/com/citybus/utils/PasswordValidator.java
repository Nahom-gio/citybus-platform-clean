package com.citybus.utils;

public final class PasswordValidator {
    private PasswordValidator() {}

    public static void validate(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}
