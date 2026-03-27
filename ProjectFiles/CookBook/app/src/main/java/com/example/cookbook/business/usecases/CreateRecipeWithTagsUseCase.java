package com.example.cookbook.business.usecases;

import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.business.services.RecipeTagServices;
import com.example.cookbook.exceptions.RecipeTagNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;

import java.util.ArrayList;
import java.util.List;

/**
 * Use Case: Orchestrates the creation of a recipe along with its associated tags.
 * Ensures tag integrity by resolving existing tags or creating new ones before saving.
 */
public class CreateRecipeWithTagsUseCase {

    private final RecipeServices recipeServices;
    private final RecipeTagServices tagServices;

    public CreateRecipeWithTagsUseCase(RecipeServices recipeServices, RecipeTagServices tagServices) {
        this.recipeServices = recipeServices;
        this.tagServices = tagServices;
    }

    /**
     * Orchestrates the multi-step process of preparing a recipe for the database.
     */
    public Recipe execute(Recipe draftRecipe, List<String> tagNames) {
        List<RecipeTag> resolvedTags = new ArrayList<>();

        // 1. High-Level Orchestration: Resolve string names to actual RecipeTag objects
        if (tagNames != null) {
            for (String name : tagNames) {
                try {
                    // Try to find if this tag already exists in the system
                    RecipeTag existingTag = tagServices.getTagByName(name);
                    resolvedTags.add(existingTag);
                } catch (RecipeTagNotFoundException e) {
                    // If not found, use the TagService to create a brand new global tag
                    RecipeTag newTag = tagServices.createTag(name);
                    resolvedTags.add(newTag);
                }
            }
        }

        // 2. Create the final Immutable Recipe object
        Recipe recipeToSave = new Recipe(
                0, // ID 0 indicates a new recipe
                draftRecipe.getName(),
                draftRecipe.getIngredients(),
                draftRecipe.getInstructions(),
                draftRecipe.getCookingTime(),
                draftRecipe.getServings(),
                resolvedTags,
                draftRecipe.isFavorite()
        );

        // 3. Delegate the final persistence to RecipeServices
        return recipeServices.createRecipe(recipeToSave);
    }
}