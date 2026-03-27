package com.example.cookbook.business.validation;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.constants.BusinessRuleConstants;


public class FavoriteValidator {

    public static void validateFavoriteId(int id) {
        RecipeValidator.validateId(id);
    }

    /**
     * Checks if the user is allowed to add another favorite.
     * * @param currentCount how many favorites already exist
     * @throws IllegalStateException if the limit is reached
     */
    public static void validateFavoriteLimit(int currentCount) {
        if (currentCount >= BusinessRuleConstants.MAX_FAVORITES_COUNT) {
            throw new IllegalStateException(String.format(
                    BusinessExceptionStrings.FAVORITE_LIMIT_REACHED,
                    BusinessRuleConstants.MAX_FAVORITES_COUNT));
        }
    }
}
