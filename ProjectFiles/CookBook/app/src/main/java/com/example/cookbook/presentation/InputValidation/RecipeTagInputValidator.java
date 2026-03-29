package com.example.cookbook.presentation.InputValidation;
import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.presentation.constants.ValidationMessages;

public class RecipeTagInputValidator {

    /**
     * Validates a tag name before it is sent to the Business Layer for creation.
     */
    public static void validate(String tagName) throws IllegalArgumentException {

        // 1. Check for null or empty/whitespace
        if (tagName == null || tagName.trim().isEmpty()) {
            throw new InvalidInputException(ValidationMessages.TAG_EMPTY);
        }

        // 2. Trim the tag to remove accidental leading/trailing spaces
        String cleanTag = tagName.trim();

        // 3. Length check (Prevents UI overflow in Chips/Lists)
        if (cleanTag.length() > 20) {
            throw new InvalidInputException(ValidationMessages.TAG_TOO_LONG);
        }

        // 4. Content check (Alpha-numeric only is usually safest for tags)
        if (!cleanTag.matches(ValidationMessages.REGEX_ALPHA_NUMERIC_SPACE)) {
            throw new InvalidInputException(ValidationMessages.TAG_INVALID_CHARS);
        }
    }
}
