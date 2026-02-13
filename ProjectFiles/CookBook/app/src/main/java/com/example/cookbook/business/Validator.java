package com.example.cookbook.business;

import com.example.cookbook.models.Recipe;

public class Validator {

    private static final int MIN_COOKING_TIME = 1;

    public void validate(Recipe recipe) throws RecipeValidationException {

        if (recipe == null) {
            throw new RecipeValidationException("Recipe cannot be null");
        }
        validateText(recipe.getName(), "Recipe name");
        validateText(recipe.getIngredients(), "Recipe ingredients");
        validateText(recipe.getInstructions(), "Recipe instructions");

        if (recipe.getCookingTime() < MIN_COOKING_TIME) {
            throw new RecipeValidationException("Recipe cooking time must be greater than 0");
        }
    }

    private void validateText(String value, String fieldName) throws RecipeValidationException {
        if (value == null) {
            throw new RecipeValidationException(fieldName + "cannot be null");
        }
        if (value.isEmpty()) {
            throw new RecipeValidationException(fieldName + "cannot be empty");
        }
    }
}

