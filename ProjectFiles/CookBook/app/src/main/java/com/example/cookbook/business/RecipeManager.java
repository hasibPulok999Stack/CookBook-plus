package com.example.cookbook.business;

import com.example.cookbook.business.services.*;
import com.example.cookbook.business.usecases.*;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;

import java.util.List;

/**
 * The central manager for the CookBook+ business domain.
 * Acts as a Facade that coordinates specialized services and complex use cases.
 */
public class RecipeManager {

    private final RecipeServices recipeServices;
    private final RecipeTagServices tagServices;
    private final FavoriteServices favoriteServices;
    private final SearchServices searchServices;
    private final FilterServices filterServices;

    // Orchestrated Use Cases
    private final GetFilteredRecipesUseCase filteredRecipesUseCase;
    private final CreateRecipeWithTagsUseCase createRecipeWithTagsUseCase;

    /**
     * INTERNAL WIRING: The Manager receives the Data Access interfaces
     * and constructs the entire internal business logic tree.
     */
    public RecipeManager(RecipeDataAccess recipeDB, RecipeTagDataAccess tagDB) {
        // 1. Initialize all Services
        this.recipeServices = new RecipeServices(recipeDB);
        this.tagServices = new RecipeTagServices(tagDB);
        this.favoriteServices = new FavoriteServices(recipeDB);

        // Initialize the missing ones
        this.searchServices = new SearchServices(recipeDB);
        this.filterServices = new FilterServices(recipeDB, tagDB);

        // 2. Wire the Use Cases by passing the services they need
        // This shows "High-Level Orchestration" between concepts.
        this.filteredRecipesUseCase = new GetFilteredRecipesUseCase(searchServices, filterServices, favoriteServices);
        this.createRecipeWithTagsUseCase = new CreateRecipeWithTagsUseCase(recipeServices, tagServices);
    }

    // --- High-Level Orchestrated Use Cases ---

    public List<Recipe> getFilteredResults(String query, List<Integer> tagIds, boolean favsOnly) {
        return filteredRecipesUseCase.execute(query, tagIds, favsOnly);
    }

    public Recipe createRecipeWithTags(Recipe draft, List<String> tagNames) {
        return createRecipeWithTagsUseCase.execute(draft, tagNames);
    }

    public Recipe toggleFavorite(int id) {
        return favoriteServices.toggleFavorite(id);
    }

    // --- Basic Recipe Management (Delegated) ---

    public List<Recipe> getAllRecipes() {
        return recipeServices.getAllRecipes();
    }

    public Recipe getRecipeById(int id) {
        return recipeServices.getRecipeById(id);
    }

    public Recipe saveRecipe(Recipe recipe) {
        if (recipe.getId() <= 0) {
            return recipeServices.createRecipe(recipe);
        } else {
            return recipeServices.updateRecipe(recipe);
        }
    }

    public Recipe deleteRecipe(int id) {
        return recipeServices.deleteRecipe(id);
    }

    // --- Tag Management (Delegated) ---

    public List<RecipeTag> getAvailableTags() {
        return tagServices.getAllTags();
    }

    public RecipeTag createNewTag(String name) {
        return tagServices.createTag(name);
    }
}
