package com.example.cookbook.business;

import java.util.ArrayList;
import java.util.List;

import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.RecipeDataAccess;

public class Handler {

    private final RecipeDataAccess dataAccess;
    private final Validator validator;

    public Handler(RecipeDataAccess dataAccess, Validator validator) {
        if (dataAccess == null) {
            throw new IllegalArgumentException("dataAccess cannot be null");
        }
        if (validator == null) {
            throw new IllegalArgumentException("validator cannot be null");
        }
        this.dataAccess = dataAccess;
        this.validator = validator;
    }

    public Handler(RecipeDataAccess dataAccess) {
        if (dataAccess == null) {
            throw new IllegalArgumentException("dataAccess cannot be null");
        }
        this.validator = new Validator();
        this.dataAccess = dataAccess;
    }

    public List<Recipe> getAllRecipes() {
        List<Recipe> recipes = dataAccess.getAllRecipes();
        if (recipes == null) {
            throw new IllegalStateException("Recipe list cannot be null");
        }
        return new ArrayList<>(recipes);
    }

    public Recipe getRecipeById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid recipe id: " + id);
        }
        Recipe recipe = dataAccess.getRecipeById(id);
        if (recipe == null) {
            throw new IllegalStateException("Recipe not found with id: " + id);
        }
        return recipe;
    }

    public Recipe addRecipe(Recipe recipe) throws RecipeValidationException {
        validator.validate(recipe);
        Recipe addedRecipe = dataAccess.addRecipe(recipe);
        if (addedRecipe == null) {
            throw new RecipeValidationException("Unable to add recipe");
        }
        return addedRecipe;
    }

    public Recipe updateRecipe(Recipe recipe) throws RecipeValidationException {
        validator.validate(recipe);
        Recipe updatedRecipe = dataAccess.updateRecipe(recipe);
        if (updatedRecipe == null) {
            throw new RecipeValidationException("Recipe not found for update");
        }
        return updatedRecipe;
    }

    public Recipe deleteRecipe(Recipe recipe) throws RecipeValidationException {
        validator.validate(recipe);
        Recipe deletedRecipe = dataAccess.deleteRecipe(recipe);
        if (deletedRecipe == null) {
            throw new RecipeValidationException("Recipe not found for deletion");
        }
        return deletedRecipe;
    }

    public void deleteAllRecipes() {
        List<Recipe> recipes = dataAccess.getAllRecipes();
        if (recipes == null) {
            throw new IllegalStateException("Recipe list cannot be null");
        }

        if (recipes.isEmpty()) {
            throw new IllegalStateException("No recipes to delete");
        }

        dataAccess.deleteAllRecipes();
    }
}
