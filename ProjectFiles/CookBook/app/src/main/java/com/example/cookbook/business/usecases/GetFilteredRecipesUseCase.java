package com.example.cookbook.business.usecases;

import com.example.cookbook.business.services.SearchServices;
import com.example.cookbook.business.services.FilterServices;
import com.example.cookbook.business.services.FavoriteServices;
import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Use Case: High-level orchestration for finding recipes.
 * It coordinates Search, Filter, and Favorite services to refine results.
 */
public class GetFilteredRecipesUseCase {

    private final SearchServices searchServices;
    private final FilterServices filterServices;
    private final FavoriteServices favoriteServices;
    private final RecipeServices recipeServices;

    public GetFilteredRecipesUseCase(SearchServices searchServices,
                                     FilterServices filterServices,
                                     FavoriteServices favoriteServices,
                                     RecipeServices recipeServices) {
        this.searchServices = searchServices;
        this.filterServices = filterServices;
        this.favoriteServices = favoriteServices;
        this.recipeServices = recipeServices;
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
        boolean areTagsEmpty = (tagIds == null || tagIds.isEmpty());

        List<Recipe> resultPool;

        // STEP 1: Get the "Source Pool" (All vs Favorites, Searched vs Everything)
        if (favoritesOnly) {
            resultPool = isQueryEmpty ?
                    favoriteServices.getFavoriteRecipes() :
                    searchServices.searchFavoriteRecipesByName(query);
        } else {
            resultPool = isQueryEmpty ?
                    recipeServices.getAllRecipes() :
                    searchServices.searchRecipesByName(query);
        }

        // STEP 2: Apply the "AND" Tag Filter to whatever is in the pool
        // This now works even if search is empty because the pool contains ALL recipes.
        if (!areTagsEmpty) {
            resultPool = applyConsistentTagFilter(resultPool, tagIds);
        }

        return resultPool;
    }

    private List<Recipe> applyConsistentTagFilter(List<Recipe> pool, List<Integer> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) return pool;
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
