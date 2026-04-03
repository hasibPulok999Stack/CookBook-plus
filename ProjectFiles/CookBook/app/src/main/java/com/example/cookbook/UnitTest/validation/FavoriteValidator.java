package com.example.cookbook.UnitTest.validation;

import com.example.cookbook.UnitTest.constants.BusinessExceptionStrings;
import com.example.cookbook.UnitTest.constants.BusinessRuleConstants;
import com.example.cookbook.exceptions.BusinessRuleException;


public final class FavoriteValidator {

    private FavoriteValidator() {
        // Utility class
    }
    /**
     * Checks if the user is allowed to add another favorite.
     * * @param currentCount how many favorites already exist
     * @throws IllegalStateException if the limit is reached
     */
    public static void validateFavoriteLimit(int currentCount) {
        if (currentCount >= BusinessRuleConstants.MAX_FAVORITES_COUNT) {
            throw new BusinessRuleException(String.format(
                    BusinessExceptionStrings.FAVORITE_LIMIT_REACHED,
                    BusinessRuleConstants.MAX_FAVORITES_COUNT));
        }
    }
}
