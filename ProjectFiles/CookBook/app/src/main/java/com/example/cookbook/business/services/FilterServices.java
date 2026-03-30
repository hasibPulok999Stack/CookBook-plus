package com.example.cookbook.business.services;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.validation.FilterValidator;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles filtering recipes by tags using a consistent AND-logic approach.
 */
public class FilterServices {

    private final RecipeDataAccess recipeDataAccess;

    public FilterServices(RecipeDataAccess recipeDataAccess) {
        if (recipeDataAccess == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_DATA_ACCESS);
        }
        this.recipeDataAccess = recipeDataAccess;
    }

    /**
     * Entry point for pure tag filtering (no search query).
     */
    public List<Recipe> getRecipesByTagIds(List<Integer> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return recipeDataAccess.getAllRecipes();
        }
        FilterValidator.validateFilterIds(tagIds);
        List<Recipe> allRecipes = recipeDataAccess.getAllRecipes();
        return applyStrictAndFilter(allRecipes, tagIds);
    }

    /**
     * Shared logic for AND-filtering any pool of recipes (Favorites, Search, etc.)
     */
    public List<Recipe> applyStrictAndFilter(List<Recipe> pool, List<Integer> tagIds) {
        if (tagIds == null || tagIds.isEmpty() || pool == null) {
            return pool;
        }

        return pool.stream()
                .filter(recipe -> {
                    Set<Integer> recipeTagIds = recipe.getRecipeTags().stream()
                            .map(RecipeTag::getTagId)
                            .collect(Collectors.toSet());
                    return recipeTagIds.containsAll(tagIds);
                })
                .collect(Collectors.toList());
    }
}
