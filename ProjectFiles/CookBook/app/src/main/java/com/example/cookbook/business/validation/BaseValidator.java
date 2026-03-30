package com.example.cookbook.business.validation;

public final class  BaseValidator {

    private BaseValidator() {
        // Utility class
    }
    public static void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
    }
}
