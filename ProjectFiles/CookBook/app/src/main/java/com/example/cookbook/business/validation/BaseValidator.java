package com.example.cookbook.business.validation;

import com.example.cookbook.business.constants.BusinessExceptionStrings;

public final class BaseValidator {

    private BaseValidator() {
        // Utility class
    }
    public static void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(BusinessExceptionStrings.INVALID_ID);
        }
    }
}
