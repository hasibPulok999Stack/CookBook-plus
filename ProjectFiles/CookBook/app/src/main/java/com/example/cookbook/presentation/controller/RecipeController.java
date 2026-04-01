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
    private List<RecipeTag> cachedTags;

    public RecipeController(@NonNull RecipeManager recipeManager, @NonNull RecipeViewModel viewModel) {
        this.recipeManager = recipeManager;
        this.viewModel = viewModel;
    }
    public void openManageTags(android.content.Context context) {
        Intent intent = new Intent(context, com.example.cookbook.presentation.view.ManageTagsActivity.class);
        context.startActivity(intent);
    }
    public void deleteTag(int tagId) {
        try {
            // 1. Controller calls Manager
            recipeManager.deleteTag(tagId);
            // 2. Success path
            refreshTags();
        } catch (RecipeTagNotFoundException | DataAccessException | IllegalArgumentException e) {
            // 3. Error path: Send the message to the UI via ViewModel
            viewModel.setErrorMessage(e.getMessage());
        }
    }

    public void refreshTags() {
        List<RecipeTag> freshTags = recipeManager.getAvailableTags();
        viewModel.setAvailableTags(freshTags);
    }

    public void createNewTag(String name) {
        try {
            recipeManager.createNewTag(name);
            refreshTags();
        } catch (IllegalArgumentException | BusinessRuleException | DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        }
    }

    public void search(String query, boolean favoritesOnly, List<Integer> tags) {
        try {
            List<Recipe> filteredRecipes = recipeManager.getFilteredResults(query, tags, favoritesOnly);
            viewModel.setRecipes(filteredRecipes);
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        }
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

    public int getTagIdAt(int position) {
        if (cachedTags != null && position < cachedTags.size()) {
            return cachedTags.get(position).getTagId();
        }
        return -1;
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
