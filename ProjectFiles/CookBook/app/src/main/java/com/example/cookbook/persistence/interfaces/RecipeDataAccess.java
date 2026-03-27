package com.example.cookbook.persistence.interfaces;

import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import java.util.List;

/**
 * Interface for accessing recipe data from a data source (e.g., database, file,
 * etc.).
 * Defines the operations that can be performed on recipes.
 */

public interface RecipeDataAccess {
    // Retrieves all recipes from the data source.
    List<Recipe> getAllRecipes();

    // Adds a new recipe to the data source and returns the added recipe with its
    Recipe addRecipe(Recipe recipe);

    // Deletes the specified recipe from the data source and returns the deleted
    Recipe deleteRecipe(Recipe recipe);

    // Updates the specified recipe in the data source and returns the updated
    Recipe updateRecipe(Recipe recipe);

    // Retrieves a recipe by its unique identifier. Throws RecipeNotFoundException
    // if the recipe is not found.
    Recipe getRecipeById(int id);

    // Retrieves all recipes that are marked as favorites from the data source.
    List<Recipe> getFavoriteRecipes();

    // Retrieves recipes whose names match or contain the given search term
    List<Recipe> searchRecipesByName(String name);

    // Retrieves favorite recipes whose names match or contain the given search term
    List<Recipe> searchFavoriteRecipesByName(String name);

    // Retrieves recipes that have at least one of the specified tags.
    List<Recipe> getRecipesByTags(List<RecipeTag> tags);
}
