package com.example.cookbook.business.validation;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.constants.BusinessRuleConstants;

public class SearchValidator {

    /**
     * THE ORCHESTRATOR: Combines validation and normalization.
     */
    public static String process(String query) {
        validate(query);           // Step 1: Check if it's legal
        return normalize(query);   // Step 2: Clean it up
    }

    /**
     * STEP 1: VALIDATION ONLY
     * Does not change the data, only checks it.
     */
    private static void validate(String query) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.SEARCH_NAME_NULL_OR_EMPTY);
        }

        if (query.trim().length() > BusinessRuleConstants.MAX_SEARCH_LENGTH) {
            throw new IllegalArgumentException(String.format(
                    BusinessExceptionStrings.SEARCH_TERM_TOO_LONG,
                    BusinessRuleConstants.MAX_SEARCH_LENGTH));
        }
    }

    /**
     * STEP 2: NORMALIZATION ONLY
     * Prepares the data for the Database.
     */
    private static String normalize(String query) {
        // We know query is not null because validate() ran first.
        return query.trim();
    }
}
