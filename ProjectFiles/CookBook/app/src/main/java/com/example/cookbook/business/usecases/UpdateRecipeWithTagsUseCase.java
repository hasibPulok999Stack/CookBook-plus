package com.example.cookbook.business.usecases;

import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.business.services.RecipeTagServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.exceptions.RecipeNotFoundException;

import java.util.ArrayList;
import java.util.List;

public class UpdateRecipeWithTagsUseCase {

    private final RecipeServices recipeServices;
    private final RecipeTagServices tagServices;

    public UpdateRecipeWithTagsUseCase(RecipeServices recipeServices, RecipeTagServices tagServices) {
        this.recipeServices = recipeServices;
        this.tagServices = tagServices;
    }

    public Recipe execute(int recipeId, String name, List<Ingredient> ingredients,
                          String instructions, int prepTime, int serves,
                          List<Integer> tagIds) {

        Recipe existingRecipe = recipeServices.getRecipeById(recipeId);

        // 1. Resolve the new tags from the IDs provided by the UI
        List<RecipeTag> updatedTags = tagServices.getTagsByIds(tagIds);

        // 2. Create the updated Recipe object
        // Note: We keep the original recipeId and isFavorite status
        Recipe updatedRecipe = new Recipe(
                existingRecipe.getId(),
                name,
                ingredients,
                instructions,
                prepTime,
                serves,
                updatedTags,
                existingRecipe.isFavorite()
        );

        // 3. Persist the changes
        return recipeServices.updateRecipe(updatedRecipe);
    }
}
