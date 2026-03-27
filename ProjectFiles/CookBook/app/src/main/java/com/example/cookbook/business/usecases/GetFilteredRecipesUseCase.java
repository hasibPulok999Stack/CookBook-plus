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
    private final FavoriteServices favoriteServices;

    public GetFilteredRecipesUseCase(SearchServices searchServices,
                                     FilterServices filterServices,
                                     FavoriteServices favoriteServices) {
        this.searchServices = searchServices;
        this.filterServices = filterServices;
        this.favoriteServices = favoriteServices;
    }

    public List<Recipe> execute(String query, List<Integer> tagIds, boolean favoritesOnly) {
        List<Recipe> resultPool;

        if (favoritesOnly) {
            // Use the specialized service!
            resultPool = favoriteServices.getFavoriteRecipes();
        } else if (tagIds != null && !tagIds.isEmpty()) {
            // Use the specialized service!
            resultPool = filterServices.getRecipesByTagIds(tagIds);
        } else {
            resultPool = searchServices.searchRecipesByName("");
        }

        return resultPool.stream()
                .filter(recipe -> {
                    boolean matchesTags = (tagIds == null || tagIds.isEmpty()) ||
                            recipe.getRecipeTags().stream().anyMatch(t -> tagIds.contains(t.getTagId()));

                    boolean matchesQuery = (query == null || query.isBlank()) ||
                            recipe.getName().toLowerCase().contains(query.trim().toLowerCase());

                    return matchesTags && matchesQuery;
                })
                .collect(Collectors.toList());
    }
}
