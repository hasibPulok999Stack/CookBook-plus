package com.example.cookbook.business.services;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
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
        FavoriteValidator.validateFavoriteId(id);
        Recipe current = recipeDataAccess.getRecipeById(id);

        if (!current.isFavorite()) {
            int currentCount = recipeDataAccess.getFavoriteRecipes().size();
            FavoriteValidator.validateFavoriteLimit(currentCount);
        }

        Recipe updated = new Recipe(current, !current.isFavorite());

        return recipeDataAccess.updateRecipe(updated);
    }

    /**

     * Explicitly marks a recipe as a favorite.

     *

     * @param id the ID of the recipe

     * @return the updated recipe

     */
    public Recipe markAsFavorite(int id) {
        FavoriteValidator.validateFavoriteId(id);
        Recipe current = recipeDataAccess.getRecipeById(id);

        if (current.isFavorite()) {
            return current;
        }

        int currentCount = recipeDataAccess.getFavoriteRecipes().size();
        FavoriteValidator.validateFavoriteLimit(currentCount);

        // Use the specialized constructor for consistency
        Recipe updated = new Recipe(current, true);
        return recipeDataAccess.updateRecipe(updated);
    }


    /**

     * Explicitly removes a recipe from favorites.

     *

     * @param id the ID of the recipe

     * @return the updated recipe

     */
    public Recipe removeFromFavorites(int id) {
        FavoriteValidator.validateFavoriteId(id);
        Recipe current = recipeDataAccess.getRecipeById(id);

        if (!current.isFavorite()) {
            return current;
        }

        // Use the specialized constructor for consistency
        Recipe updated = new Recipe(current, false);
        return recipeDataAccess.updateRecipe(updated);
    }
}
