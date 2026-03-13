package com.example.cookbook.presentation.controller;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;

import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.business.SortCriteria;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.presentation.view.RecipeDetailActivity;

import java.util.List;

public class RecipeController {

    private final RecipeServices recipeServices;
    private final RecipeViewModel viewModel;

    public RecipeController(@NonNull RecipeServices recipeServices, @NonNull RecipeViewModel viewModel) {
        this.recipeServices = recipeServices;
        this.viewModel = viewModel;
    }

    public void loadAllRecipes() {
        List<Recipe> recipes = recipeServices.getAllRecipes();
        viewModel.setRecipes(recipes);
    }

    public void loadFavoriteRecipes() {
        List<Recipe> recipes = recipeServices.getFavoriteRecipes();
        viewModel.setRecipes(recipes);
    }

    public void loadRecipesSorted(SortCriteria criteria) {
        List<Recipe> recipes = recipeServices.getSortedRecipes(criteria);
        viewModel.setRecipes(recipes);
    }

    public void loadRecipeById(int id) {
        Recipe recipe = recipeServices.getRecipeById(id);
        viewModel.setSelectedRecipe(recipe);
    }

    public void addRecipe(Recipe recipe) {
        recipeServices.createRecipe(recipe);
        loadAllRecipes();
    }

    public void deleteRecipe(int id) {
        recipeServices.deleteRecipe(id);
        loadAllRecipes();
    }

    public void toggleFavorite(int id) {
        recipeServices.toggleFavorite(id);
        loadRecipeById(id);
    }

    /**
     * Unified search method to maintain MVC.
     * The controller decides which service method to call based on context.
     */
    public void search(String query, boolean favoritesOnly) {
        if (query == null || query.trim().isEmpty()) {
            if (favoritesOnly) {
                loadFavoriteRecipes();
            } else {
                loadAllRecipes();
            }
        } else {
            String searchTerm = query.trim();
            List<Recipe> results;
            if (favoritesOnly) {
                results = recipeServices.searchFavoriteRecipesByName(searchTerm);
            } else {
                results = recipeServices.searchRecipesByName(searchTerm);
            }
            viewModel.setRecipes(results);
        }
    }

    public void searchRecipesByName(String name) {
        search(name, false);
    }

    public void searchFavoriteRecipesByName(String name) {
        search(name, true);
    }

    public void openRecipeDetail(Context context, int recipeId) {
        Intent intent = new Intent(context, RecipeDetailActivity.class);
        intent.putExtra("RECIPE_ID", recipeId);
        context.startActivity(intent);
    }
}
