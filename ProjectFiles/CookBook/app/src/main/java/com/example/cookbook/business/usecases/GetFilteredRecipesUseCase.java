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

    public GetFilteredRecipesUseCase(SearchServices searchServices,
                                     FilterServices filterServices) {
        this.searchServices = searchServices;
        this.filterServices = filterServices;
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

        List<Recipe> pool = searchServices.searchRecipes(query, favoritesOnly);
        return filterServices.getRecipesByTagIds(pool, tagIds);
    }
}
