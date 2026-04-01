package com.example.cookbook.business.services;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.validation.SearchValidator;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.List;

/**
 * Handles all recipe search logic.
 * Centralizes search validation and normalization so no other
 * service needs to repeat these rules.
 */
public class SearchServices {

    private final RecipeDataAccess recipeDataAccess;

    public SearchServices(RecipeDataAccess recipeDataAccess) {
        if (recipeDataAccess == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_DATA_ACCESS);
        }
        this.recipeDataAccess = recipeDataAccess;
    }

    /**
     * Unified search method.
     * * @param query         The search term (validated and normalized).
     * @param favoritesOnly If true, filters results to only show favorites.
     * @return A list of matching recipes.
     * @throws IllegalArgumentException if the query fails validation.
     */
    public List<Recipe> searchRecipes(String query, boolean favoritesOnly) {
        // 1. Validation & Normalization (Bubbles up IllegalArgumentException if bad)
        String validatedQuery = SearchValidator.process(query);

        // 2. Orchestration based on the boolean flag
        if (favoritesOnly) {
            return recipeDataAccess.searchFavoriteRecipesByName(validatedQuery);
        } else {
            return recipeDataAccess.searchRecipesByName(validatedQuery);
        }
    }

    // Keep this for the "Initial Load" of the search screen
    public List<Recipe> getAllRecipes() {
        return recipeDataAccess.getAllRecipes();
    }

}

