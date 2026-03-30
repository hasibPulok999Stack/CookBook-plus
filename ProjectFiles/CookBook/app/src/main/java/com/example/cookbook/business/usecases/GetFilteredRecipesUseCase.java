package com.example.cookbook.business.usecases;

import com.example.cookbook.business.services.SearchServices;
import com.example.cookbook.business.services.FilterServices;
import com.example.cookbook.business.services.FavoriteServices;
import com.example.cookbook.models.Recipe;

import java.util.List;

/**
 * Use Case: High-level orchestration for finding recipes.
 * It coordinates Search, Filter, and Favorite services to refine results.
 */
public class GetFilteredRecipesUseCase {

    private final SearchServices searchServices;
    private final FilterServices filterServices;
    private final FavoriteServices favoriteServices;

    public GetFilteredRecipesUseCase(SearchServices searchServices,
                                     FilterServices filterServices,
                                     FavoriteServices favoriteServices) {
        this.searchServices = searchServices;
        this.filterServices = filterServices;
        this.favoriteServices = favoriteServices;
    }

    /**
     * Executes the filtered search logic.
     *
     * Rules:
     * 1. If favoritesOnly is true, restricts search/filter to favorite recipes.
     * 2. If favoritesOnly is false, searches/filters among all recipes.
     * 3. Uses AND logic for tags: Recipe must match ALL selected tags.
     */
    public List<Recipe> execute(String query, List<Integer> tagIds, boolean favoritesOnly) {
        boolean isQueryEmpty = (query == null || query.trim().isEmpty());

        if (favoritesOnly) {
            List<Recipe> favoritesPool = isQueryEmpty ?
                    favoriteServices.getFavoriteRecipes() :
                    searchServices.searchFavoriteRecipesByName(query);
            
            return filterServices.applyStrictAndFilter(favoritesPool, tagIds);
        } else {
            if (isQueryEmpty) {
                // IMPORTANT: When query is empty in All Recipes mode, 
                // we call getRecipesByTagIds which uses the efficient DB query.
                return filterServices.getRecipesByTagIds(tagIds);
            } else {
                // If there is a name search, fetch those and refine by tags in-memory.
                List<Recipe> searchPool = searchServices.searchRecipesByName(query);
                return filterServices.applyStrictAndFilter(searchPool, tagIds);
            }
        }
    }
}
