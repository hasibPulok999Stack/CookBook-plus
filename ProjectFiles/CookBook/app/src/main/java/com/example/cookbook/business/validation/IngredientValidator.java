package com.example.cookbook.business.validation;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.Ingredient;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class IngredientValidator {

    private IngredientValidator() {}

    /**
     * Validates a list of ingredients for a recipe.
     * Deep Logic: Ensures no duplicate ingredient names exist within a single recipe.
     */
    public static void validateIngredientList(List<Ingredient> ingredients) {
        if (ingredients == null || ingredients.isEmpty()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.EMPTY_INGREDIENTS);
        }

        Set<String> seenNames = new HashSet<>();

        for (Ingredient ing : ingredients) {
            validateIngredient(ing);

            // Deep Logic: Normalize the name and check for duplicates
            String normalizedName = ing.getName().trim().toLowerCase();
            if (seenNames.contains(normalizedName)) {
                throw new BusinessRuleException(
                        String.format(BusinessExceptionStrings.DUPLICATE_INGREDIENT, ing.getName())
                );
            }
            seenNames.add(normalizedName);
        }
    }

    public static void validateIngredient(Ingredient ingredient) {
        if (ingredient == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_INGREDIENT);
        }
        if (ingredient.getName() == null || ingredient.getName().trim().isEmpty()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.EMPTY_INGREDIENT_NAME);
        }
        if (ingredient.getQuantity() < BusinessRuleConstants.MIN_INGREDIENT_QUANTITY || ingredient.getQuantity() > BusinessRuleConstants.MAX_INGREDIENT_QUANTITY) {
            throw new IllegalArgumentException(BusinessExceptionStrings.INVALID_INGREDIENT_QUANTITY);
        }
    }
}

