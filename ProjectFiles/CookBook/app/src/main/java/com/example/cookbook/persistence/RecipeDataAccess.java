package com.example.cookbook.persistence;

import java.util.List;
import java.util.ArrayList;
import com.example.cookbook.models.Recipe;

public interface RecipeDataAccess {

    List<Recipe> getAllRecipes();
    Recipe addRecipe(Recipe recipe);
    Recipe deleteRecipe(Recipe recipe);
    Recipe updateRecipe(Recipe oldRecipe, Recipe newRecipe);
    Recipe getRecipeById(int id);
}