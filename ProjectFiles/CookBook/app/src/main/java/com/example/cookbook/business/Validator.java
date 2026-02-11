package com.example.cookbook.business;

import com.example.cookbook.models.Recipe;

public class Validator {

    public void validate(Recipe recipe) throws RecipeValidationException {

        if (recipe == null) {
            throw new RecipeValidationException("Recipe cannot be null");
        }

        if (recipe.getName() == null || recipe.getName().trim().isEmpty()) {
            throw new RecipeValidationException("Recipe name cannot be null or empty");

        }
        if (recipe.getIngredients() == null || recipe.getIngredients().trim().isEmpty()) {
            throw new RecipeValidationException("Recipe ingredients cannot be null or empty");
        }

        if (recipe.getInstructions() == null || recipe.getInstructions().trim().isEmpty()) {
            throw new RecipeValidationException("Recipe instructions cannot be null or empty");
        }
        if (recipe.getCookingTime() <= 0) {
            throw new RecipeValidationException("Recipe cooking time must be greater than 0");
        }
    }

}
