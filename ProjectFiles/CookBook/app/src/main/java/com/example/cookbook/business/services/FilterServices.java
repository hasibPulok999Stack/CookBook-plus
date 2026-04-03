package com.example.cookbook.business.services;

import com.example.cookbook.business.validation.FilterValidator;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles filtering recipes by tags using a consistent AND-logic approach.
 */
public class FilterServices {

    public FilterServices() {
        //No dependency needed since we only filter provided lists
    }

    public List<Recipe> getRecipesByTagIds(List<Recipe> recipes, List<Integer> tagIds) {
        FilterValidator.validateFilterIds(tagIds);
        return applyStrictAndFilter(recipes, tagIds);
    }

    /**
     * Shared logic for AND-filtering any pool of recipes (Favorites, Search, etc.)
     */
    private List<Recipe> applyStrictAndFilter(List<Recipe> pool, List<Integer> tagIds) {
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
