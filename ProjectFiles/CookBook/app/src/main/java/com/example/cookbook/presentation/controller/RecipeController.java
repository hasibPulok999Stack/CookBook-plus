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

    public void searchRecipesByName(String name) {
        List<Recipe> results = recipeServices.searchRecipesByName(name);
        viewModel.setRecipes(results);
    }

    public void openRecipeDetail(Context context, int recipeId) {
        Intent intent = new Intent(context, RecipeDetailActivity.class);
        intent.putExtra("RECIPE_ID", recipeId);
        context.startActivity(intent);
    }
}
