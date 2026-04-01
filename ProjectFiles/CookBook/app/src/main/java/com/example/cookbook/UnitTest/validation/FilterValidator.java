package com.example.cookbook.UnitTest.validation;

import com.example.cookbook.UnitTest.constants.BusinessExceptionStrings;
import com.example.cookbook.UnitTest.constants.BusinessRuleConstants;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FilterValidator {

    /**
     * Validates a list of tag IDs for a filter request.
     * Enforces limits and prevents redundant duplicate IDs.
     */
    public static void validateFilterIds(List<Integer> tagIds) {
        if (tagIds == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_TAG_LIST);
        }

        // 1. Deep Logic: Prevent "Denial of Service" style massive filters
        if (tagIds.size() > BusinessRuleConstants.MAX_TAGS_PER_FILTER) {
            throw new IllegalArgumentException(String.format(
                    BusinessExceptionStrings.MAX_TAGS_EXCEEDED,
                    BusinessRuleConstants.MAX_TAGS_PER_FILTER));
        }

        // 2. Structural Logic: Ensure IDs are valid formats
        for (Integer id : tagIds) {
            if (id == null) {
                throw new IllegalArgumentException(BusinessExceptionStrings.NULL_ID_IN_LIST);
            }
            BaseValidator.validateId(id);
        }

        // 3. Logic Check: Are there duplicates?
        // (Searching for Tag 5 AND Tag 5 is redundant and slows the DB)
        Set<Integer> uniqueIds = new HashSet<>(tagIds);
        if (uniqueIds.size() < tagIds.size()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.DUPLICATE_TAGS_DETECTED);
        }
    }
}