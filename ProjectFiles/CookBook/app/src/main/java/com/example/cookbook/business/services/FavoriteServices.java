package com.example.cookbook.business.services;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.validation.BaseValidator;
import com.example.cookbook.business.validation.FavoriteValidator;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.List;

/**
 * Handles all favorite-related business logic.
 * Toggling favorites is orchestrated here rather than directly
 * mutating domain objects in RecipeServices.
 */
public class FavoriteServices {

    private final RecipeDataAccess recipeDataAccess;

    public FavoriteServices(RecipeDataAccess recipeDataAccess) {
        if (recipeDataAccess == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_DATA_ACCESS);
        }
        this.recipeDataAccess = recipeDataAccess;
    }

    public List<Recipe> getFavoriteRecipes() {
        return recipeDataAccess.getFavoriteRecipes();
    }

    /**
     * Toggles the favorite status of a recipe.
     * Fetches a fresh copy from persistence, creates an updated copy
     * with the toggled state, then persists it — avoiding direct
     * mutation of the domain object.
     *
     * @param id the ID of the recipe to toggle
     * @return the updated recipe with the new favorite status
     */
    public Recipe toggleFavorite(int id) {
        BaseValidator.validateId(id);
        Recipe current = recipeDataAccess.getRecipeById(id);
        if (current == null) {
            throw new IllegalArgumentException("Recipe not found");
        }
        if (current.isFavorite()) {
            return removeFromFavorites(current);
        } else {
            return markAsFavorite(current);
        }
    }

    /**

     * Explicitly marks a recipe as a favorite.

     *

     * @param currentRecipe the recipe to mark as favorite

     * @return the updated recipe

     */
    public Recipe markAsFavorite(Recipe currentRecipe) {
        if (currentRecipe.isFavorite()) {
            return currentRecipe;
        }
        int currentCount = recipeDataAccess.getFavoriteRecipes().size();
        FavoriteValidator.validateFavoriteLimit(currentCount);

        // Use the specialized constructor for consistency
        Recipe updated = new Recipe(currentRecipe, true);
        return recipeDataAccess.updateRecipe(updated);
    }


    /**

     * Explicitly removes a recipe from favorites.

     *

     * @param currentRecipe the recipe to remove from favorites

     * @return the updated recipe

     */
    public Recipe removeFromFavorites(Recipe currentRecipe) {
        if (!currentRecipe.isFavorite()) {
            return currentRecipe;
        }
        Recipe updated = new Recipe(currentRecipe, false);
        return recipeDataAccess.updateRecipe(updated);
    }
}
