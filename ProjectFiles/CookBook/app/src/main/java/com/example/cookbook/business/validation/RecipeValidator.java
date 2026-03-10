package com.example.cookbook.business.validation;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.models.Recipe;

public class RecipeValidator {
    private RecipeValidator() {
        // Utility class
    }

    public static void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(BusinessExceptionStrings.INVALID_ID);
        }
    }

    public static void validateRecipeForUpdate(Recipe recipe) {
        validateRecipe(recipe);
        validateId(recipe.getId());
    }

    public static void validateRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_RECIPE);
        }

        if (recipe.getName() == null || recipe.getName().trim().isEmpty()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.EMPTY_NAME);
        }

        if (recipe.getIngredients() == null || recipe.getIngredients().isEmpty()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.EMPTY_INGREDIENTS);
        }

        if (recipe.getInstructions() == null || recipe.getInstructions().trim().isEmpty()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.EMPTY_INSTRUCTIONS);
        }

        if (recipe.getCookingTime() <= 0) {
            throw new IllegalArgumentException(BusinessExceptionStrings.INVALID_COOKING_TIME);
        }

        if (recipe.getServings() <= 0) {
            throw new IllegalArgumentException(BusinessExceptionStrings.INVALID_SERVINGS);
        }
    }
}
