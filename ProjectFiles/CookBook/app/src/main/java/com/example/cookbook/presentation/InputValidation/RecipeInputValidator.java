package com.example.cookbook.presentation.InputValidation;

import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.presentation.constants.ValidationMessages;

import java.util.List;

public class RecipeInputValidator {

    /**
     * Validates the entire "Add/Edit Recipe" form.
     * Throws IllegalArgumentException with a user-friendly message if any check fails.
     */
    public static void validate(String name,List<RawIngredientData> ingredients, String instructions, String prepTime,
                                String servings) {

        // 1. Validate Recipe Basics
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException(ValidationMessages.RECIPE_NAME_REQUIRED);
        }

        if (instructions == null || instructions.trim().isEmpty()) {
            throw new InvalidInputException(ValidationMessages.INSTRUCTIONS_REQUIRED);
        }

        // 2. Validate Recipe Numbers (Syntactic check)
        validateNumericStrings(prepTime, servings);

        // 3. Validate Ingredients List
        if (ingredients == null || ingredients.isEmpty()) {
            throw new InvalidInputException(ValidationMessages.INGREDIENT_REQUIRED);
        }

        // 4. Delegate to IngredientInputValidator
        for (RawIngredientData rawIngredient : ingredients) {
            IngredientInputValidator.validate(
                    rawIngredient.getNameStr(),
                    rawIngredient.getQuantityStr(),
                    rawIngredient.getUnit()
            );
        }
    }

    private static void validateNumericStrings(String prepTime, String servings) {
        try {
            int time = Integer.parseInt(prepTime);
            if (time < 0) throw new InvalidInputException(ValidationMessages.PREP_TIME_NEGATIVE);

            int serves = Integer.parseInt(servings);
            if (serves <= 0) throw new InvalidInputException(ValidationMessages.SERVINGS_MIN);

        } catch (NumberFormatException e) {
            throw new InvalidInputException(ValidationMessages.NUMERIC_REQUIRED);
        }
    }
}
