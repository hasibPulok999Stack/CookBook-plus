package com.example.cookbook.persistence.interfaces;

import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import java.util.List;

/**
 * Interface for accessing recipe data from a data source.
 */
public interface RecipeDataAccess {
    List<Recipe> getAllRecipes();
    Recipe addRecipe(Recipe recipe);
    Recipe deleteRecipe(Recipe recipe);
    Recipe updateRecipe(Recipe recipe);
    Recipe getRecipeById(int id);
    List<Recipe> getFavoriteRecipes();
    List<Recipe> searchRecipesByName(String name);
    List<Recipe> searchFavoriteRecipesByName(String name);

}
