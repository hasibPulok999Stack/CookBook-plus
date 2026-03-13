package com.example.cookbook.business;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.validation.RecipeValidator;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.List;

public class RecipeServices {
    private final RecipeDataAccess recipeDataAccess;

    public RecipeServices(RecipeDataAccess recipeDataAccess) {
        if (recipeDataAccess == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_DATA_ACCESS);
        }
        this.recipeDataAccess = recipeDataAccess;
    }

    public List<Recipe> getAllRecipes() {
        return recipeDataAccess.getAllRecipes();
    }

    public Recipe getRecipeById(int id) {
        RecipeValidator.validateId(id);
        return recipeDataAccess.getRecipeById(id);
    }

    public Recipe createRecipe(Recipe recipe) {
        RecipeValidator.validateRecipe(recipe);
        return recipeDataAccess.addRecipe(recipe);
    }

    public Recipe updateRecipe(Recipe recipe) {
        RecipeValidator.validateRecipeForUpdate(recipe);
        return recipeDataAccess.updateRecipe(recipe);
    }

    public Recipe deleteRecipe(int id) {
        Recipe existingRecipe = this.getRecipeById(id);
        return recipeDataAccess.deleteRecipe(existingRecipe);
    }

    public List<Recipe> getSortedRecipes(SortCriteria criteria) {
        return RecipeSorter.sort(getAllRecipes(), criteria);
    }

    public List<Recipe> getFavoriteRecipes() {
        return recipeDataAccess.getFavoriteRecipes();
    }

    public List<Recipe> searchRecipesByName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.SEARCH_NAME_NULL_OR_EMPTY);
        }

        return recipeDataAccess.searchRecipesByName(name.trim());
    }

    public List<Recipe> searchFavoriteRecipesByName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.SEARCH_NAME_NULL_OR_EMPTY);
        }

        return recipeDataAccess.searchFavoriteRecipesByName(name.trim());
    }

    public void toggleFavorite(int id) {
        Recipe recipe = this.getRecipeById(id);
        recipe.setFavorite(!recipe.isFavorite());
        this.updateRecipe(recipe);
    }

}
