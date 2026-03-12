package com.example.cookbook.presentation.controller;

import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.presentation.model.RecipeViewModel;

import java.util.List;

public class AddRecipeController {

    private final RecipeServices services;
    private final RecipeViewModel viewModel;

    public AddRecipeController(RecipeServices services, RecipeViewModel viewModel) {
        this.services = services;
        this.viewModel = viewModel;
    }

    // Add ingredient to current list
    public void addIngredient(List<String> currentIngredients, String ingredient) {
        currentIngredients.add(ingredient);
    }

    // Build Recipe object from user input
    public Recipe buildRecipeFromInput(String name, String instructions,
                                       String prepTimeStr, String servingsStr,
                                       List<String> ingredients) {
        try {
            int prepTime = Integer.parseInt(prepTimeStr);
            int servings = Integer.parseInt(servingsStr);

            if (name.isEmpty() || instructions.isEmpty() || prepTime <= 0 || servings <= 0) {
                return null;
            }

            int newId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
            return new Recipe(newId, name, ingredients, instructions, prepTime, servings, false);

        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Save recipe via service and update ViewModel
    public void saveRecipe(Recipe recipe) {
        services.createRecipe(recipe);
        viewModel.setRecipes(services.getAllRecipes());
    }
}
