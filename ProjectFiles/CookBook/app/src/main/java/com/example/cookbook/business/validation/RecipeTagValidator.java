package com.example.cookbook.business.validation;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.constants.BusinessRuleConstants;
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
     * Validates a RecipeTag object — must not be null, and its name must be valid.
     */
    public static void validateTag(RecipeTag tag) {
        if (tag == null) {
            throw new IllegalArgumentException(
                    BusinessExceptionStrings.NULL_TAG);
        }
        validateTagName(tag.getTagName());
    }

    /**
     * Ensures no existing tag has the same name (case-insensitive).
     */
    public static void validateNoDuplicate(String name, List<RecipeTag> existingTags) {
        for (RecipeTag tag : existingTags) {
            if (tag.getTagName().equalsIgnoreCase(name.trim())) {
                throw new IllegalArgumentException(
                        BusinessExceptionStrings.DUPLICATE_TAG_NAME);
            }
        }
    }

    /**
     * Ensures a recipe does not exceed the maximum allowed number of tags.
     * Called from RecipeValidator when validating a recipe.
     */
    public static void validateTagCount(List<RecipeTag> tags) {
        if (tags != null && tags.size() > BusinessRuleConstants.MAX_TAGS_PER_RECIPE) {
            throw new IllegalArgumentException(
                    BusinessExceptionStrings.TOO_MANY_TAGS);
        }
    }

    /**
     * Ensures the system has not reached the maximum number of allowed tags.
     * Called before adding a new tag in RecipeTagServices.
     */
    public static void validateSystemTagLimit(List<RecipeTag> existingTags) {
        if (existingTags.size() >= BusinessRuleConstants.MAX_SYSTEM_TAGS) {
            throw new IllegalArgumentException(
                    BusinessExceptionStrings.TAG_LIMIT_REACHED);
        }
    }
}
