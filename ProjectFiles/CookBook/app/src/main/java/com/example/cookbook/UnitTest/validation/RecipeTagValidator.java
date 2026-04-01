package com.example.cookbook.UnitTest.validation;

import com.example.cookbook.UnitTest.constants.BusinessExceptionStrings;
import com.example.cookbook.UnitTest.constants.BusinessRuleConstants;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.RecipeTag;

import java.util.List;

public final class RecipeTagValidator {

    private RecipeTagValidator() {
        // Utility class
    }

    /**
     * Validates a tag name:
     * - must not be null or blank
     * - must not exceed 30 characters
     * - must contain at least one letter
     */
    public static void validateTagName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    BusinessExceptionStrings.EMPTY_TAG_NAME);
        }
        if (name.trim().length() > BusinessRuleConstants.MAX_TAG_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    BusinessExceptionStrings.TAG_NAME_TOO_LONG);
        }
        if (!name.trim().matches(".*[a-zA-Z].*")) {
            throw new IllegalArgumentException(
                    BusinessExceptionStrings.TAG_NAME_INVALID_FORMAT);
        }
    }

    /**
     * Ensures no existing tag has the same name (case-insensitive).
     */
    public static void validateNoDuplicate(String name, List<RecipeTag> existingTags) {
        for (RecipeTag tag : existingTags) {
            if (tag.getTagName().equalsIgnoreCase(name.trim())) {
                throw new BusinessRuleException(
                        BusinessExceptionStrings.DUPLICATE_TAG_NAME);
            }
        }
    }

    /**
     * Ensures the system has not reached the maximum number of allowed tags.
     * Called before adding a new tag in RecipeTagServices.
     */
    public static void validateSystemTagLimit(List<RecipeTag> existingTags) {
        if (existingTags.size() >= BusinessRuleConstants.MAX_SYSTEM_TAGS) {
            throw new BusinessRuleException(
                    BusinessExceptionStrings.TAG_LIMIT_REACHED);
        }
    }
}
