package com.example.cookbook.presentation.controller;

import androidx.annotation.NonNull;
import android.content.Intent;

import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.exceptions.DataAccessException;
import com.example.cookbook.exceptions.RecipeTagNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.business.RecipeManager;


import java.util.ArrayList;
import java.util.List;

public class RecipeController {

    private final RecipeManager recipeManager;
    private final RecipeViewModel viewModel;
    private String currentQuery = "";
    private boolean isShowingFavorites = false;
    private List<Integer> currentSelectedTagIds = new ArrayList<>();
    private List<RecipeTag> cachedTags;

    public RecipeController(@NonNull RecipeManager recipeManager, @NonNull RecipeViewModel viewModel) {
        this.recipeManager = recipeManager;
        this.viewModel = viewModel;
    }

    public List<String> getAvailableTagNames() {
        try {
            cachedTags = recipeManager.getAvailableTags();
            List<String> names = new ArrayList<>();
            for (RecipeTag tag : cachedTags) {
                names.add(tag.getTagName());
            }
            return names;
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<String> getCurrentSelectedTagNames() {
        List<String> names = new ArrayList<>();
        if (cachedTags != null) {
            for (RecipeTag tag : cachedTags) {
                if (currentSelectedTagIds.contains(tag.getTagId())) {
                    names.add(tag.getTagName());
                }
            }
        }
        return names;
    }

    public void updateTagFiltersByNames(List<String> names) {
        // 1. Convert names to IDs using the Manager/Database
        List<Integer> ids = recipeManager.getTagIdsFromNames(names);

        // 2. Update the local selectedTags list
        this.currentSelectedTagIds = ids;

        // 3. Trigger the search automatically
        search(currentQuery, isShowingFavorites, currentSelectedTagIds);
    }

    public void search(String query, boolean favoritesOnly, List<Integer> tags) {
        // Update the Controller's memory so it knows the latest state
        this.currentQuery = query;
        this.isShowingFavorites = favoritesOnly;
        if (tags != null) {
            this.currentSelectedTagIds = tags;
        }
        performSearch();
    }

    private void performSearch() {
        try {
            List<Recipe> filteredRecipes = recipeManager.getFilteredResults(
                    currentQuery,
                    currentSelectedTagIds,
                    isShowingFavorites
            );
            viewModel.setRecipes(filteredRecipes);
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        }
    }

    public void loadAllRecipes() {
        try {
            List<Recipe> recipes = recipeManager.getAllRecipes();
            viewModel.setRecipes(recipes);
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        }

    }

    public void openRecipeDetail(android.content.Context context, int recipeId) {
        Intent intent = new Intent(context, com.example.cookbook.presentation.view.RecipeDetailActivity.class);
        intent.putExtra("RECIPE_ID", recipeId);
        context.startActivity(intent);
    }

    public void loadRecipeById(int id) {
        try {
            Recipe recipe = recipeManager.getRecipeById(id);
            viewModel.setSelectedRecipe(recipe);
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        }
    }

    public void deleteRecipe(int id) {
        try {
            recipeManager.deleteRecipe(id);
            loadAllRecipes();
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        }
    }

    public void toggleFavorite(int id) {
        try {
            recipeManager.toggleFavorite(id);
            loadRecipeById(id);

        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        }
    }
}
