package com.example.cookbook.presentation.controller;

import androidx.annotation.NonNull;
import android.content.Intent;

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
        recipeManager.deleteTag(tagId);
        refreshTags();
    }

    public void refreshTags() {
        List<RecipeTag> freshTags = recipeManager.getAvailableTags();
        viewModel.setAvailableTags(freshTags);
    }

    public void createNewTag(String name) {
        recipeManager.createNewTag(name);
        refreshTags();
    }

    public void search(String query, boolean favoritesOnly, List<Integer> tags) {
        List<Recipe> filteredRecipes = recipeManager.getFilteredResults(query, tags, favoritesOnly);
        viewModel.setRecipes(filteredRecipes);
    }

    public List<String> getAvailableTagNames() {
        cachedTags = recipeManager.getAvailableTags();
        List<String> names = new ArrayList<>();
        for (RecipeTag tag : cachedTags) {
            names.add(tag.getTagName());
        }
        return names;
    }

    public int getTagIdAt(int position) {
        if (cachedTags != null && position < cachedTags.size()) {
            return cachedTags.get(position).getTagId();
        }
        return -1;
    }

    public void loadAllRecipes() {
        List<Recipe> recipes = recipeManager.getAllRecipes();
        viewModel.setRecipes(recipes);
    }

    public void openRecipeDetail(android.content.Context context, int recipeId) {
        Intent intent = new Intent(context, com.example.cookbook.presentation.view.RecipeDetailActivity.class);
        intent.putExtra("RECIPE_ID", recipeId);
        context.startActivity(intent);
    }

    public void loadRecipeById(int id) {
        Recipe recipe = recipeManager.getRecipeById(id);
        viewModel.setSelectedRecipe(recipe);
    }

    public void deleteRecipe(int id) {
        recipeManager.deleteRecipe(id);
        loadAllRecipes();
    }

    public void toggleFavorite(int id) {
        recipeManager.toggleFavorite(id);
        loadRecipeById(id);
    }

}
