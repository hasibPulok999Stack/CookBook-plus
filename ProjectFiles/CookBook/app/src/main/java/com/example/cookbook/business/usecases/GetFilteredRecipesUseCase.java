package com.example.cookbook.business.usecases;

import com.example.cookbook.business.services.SearchServices;
import com.example.cookbook.business.services.FilterServices;
import com.example.cookbook.business.services.FavoriteServices;
import com.example.cookbook.models.Recipe;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Use Case: High-level orchestration for finding recipes.
 * It coordinates Search, Filter, and Favorite services to refine results.
 */
public class GetFilteredRecipesUseCase {

    private final SearchServices searchServices;
    private final FilterServices filterServices;
    private final FavoriteServices favoriteServices; // Added

    public GetFilteredRecipesUseCase(SearchServices searchServices,
                                     FilterServices filterServices,
                                     FavoriteServices favoriteServices) {
        this.searchServices = searchServices;
        this.filterServices = filterServices;
        this.favoriteServices = favoriteServices;
    }

    public List<Recipe> execute(String query, List<Integer> tagIds, boolean favoritesOnly) {
        List<Recipe> resultPool;

        // 1. High-Level Orchestration: Decide the starting data source
        if (favoritesOnly) {
            // Use FavoriteServices to get only the favorites
            resultPool = favoriteServices.getFavoriteRecipes();
        } else if (tagIds != null && !tagIds.isEmpty()) {
            // Use FilterServices to get recipes by tags
            resultPool = filterServices.getRecipesByTagIds(tagIds);
        } else {
            // Use SearchServices with empty string to get everything
            resultPool = searchServices.searchRecipesByName("");
        }

        // 2. Business Rule: Refine the chosen pool by the search query
        String normalizedQuery = query.trim().toLowerCase();

        return resultPool.stream()
                .filter(recipe -> recipe.getName().toLowerCase().contains(normalizedQuery))
                .collect(Collectors.toList());
    }
}
