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
     * Searches all recipes by name.
     *
     * @param name search term; must not be null, blank, or exceed 100 characters
     * @return list of matching recipes
     */
    public List<Recipe> searchRecipesByName(String name) {
        String validated = SearchValidator.process(name);
        return recipeDataAccess.searchRecipesByName(validated);
    }

    /**
     * Searches only favorite recipes by name.
     *
     * @param name search term; must not be null, blank, or exceed 100 characters
     * @return list of matching favorite recipes
     */
    public List<Recipe> searchFavoriteRecipesByName(String name) {
        String validated = SearchValidator.process(name);
        return recipeDataAccess.searchFavoriteRecipesByName(validated);
    }

    public List<Recipe> getAllRecipes() {
        return recipeDataAccess.getAllRecipes();
    }

}

